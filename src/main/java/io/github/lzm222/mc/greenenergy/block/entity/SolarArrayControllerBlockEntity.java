package io.github.lzm222.mc.greenenergy.block.entity;

import io.github.lzm222.mc.greenenergy.registry.ModBlockEntities;
import io.github.lzm222.mc.greenenergy.registry.ModBlocks;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import team.reborn.energy.api.EnergyStorage;
import team.reborn.energy.api.EnergyStorageUtil;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

public final class SolarArrayControllerBlockEntity extends BlockEntity {
    public static final int MAX_PANELS = 64;
    public static final int SCAN_INTERVAL = 20;

    private static final long CAPACITY_PER_PANEL = SolarPanelBlockEntity.CAPACITY;
    private static final long GENERATION_PER_PANEL = SolarPanelBlockEntity.GENERATION_PER_TICK;
    private static final long OUTPUT_PER_PANEL = SolarPanelBlockEntity.MAX_EXTRACT;

    private final Set<BlockPos> panels = new HashSet<>();
    private final ArrayEnergyStorage energyStorage = new ArrayEnergyStorage();
    private double effectivePanels;
    private int scanCooldown;

    public SolarArrayControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOLAR_ARRAY_CONTROLLER, pos, state);
    }

    public EnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public boolean isManaging(BlockPos panelPos) {
        return panels.contains(panelPos);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, SolarArrayControllerBlockEntity blockEntity) {
        if (level.isClientSide()) {
            return;
        }

        blockEntity.serverTick(level, pos);
    }

    private void serverTick(Level level, BlockPos pos) {
        if (--scanCooldown <= 0) {
            scan(level, pos);
            scanCooldown = SCAN_INTERVAL;
        }

        long generated = SolarPanelBlockEntity.generationPerTick(level, effectivePanels, GENERATION_PER_PANEL);
        if (generated > 0 && energyStorage.amount < energyStorage.getCapacity()) {
            energyStorage.amount = Math.min(
                    energyStorage.getCapacity(),
                    energyStorage.amount + generated
            );
            setChanged();
        }

        distributeEnergy(level, pos);
    }

    private void scan(Level level, BlockPos controllerPos) {
        Set<BlockPos> found = new HashSet<>();
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos panelPos = controllerPos.relative(direction);
            if (isChunkLoaded(level, panelPos) && level.getBlockState(panelPos).is(ModBlocks.SOLAR_PANEL)) {
                queue.add(panelPos.immutable());
            }
        }

        while (!queue.isEmpty() && found.size() < MAX_PANELS) {
            BlockPos panelPos = queue.poll();
            if (!visited.add(panelPos) || !isChunkLoaded(level, panelPos)) {
                continue;
            }

            if (!level.getBlockState(panelPos).is(ModBlocks.SOLAR_PANEL)) {
                continue;
            }

            if (!(level.getBlockEntity(panelPos) instanceof SolarPanelBlockEntity panel)
                    || !panel.trySetController(controllerPos)) {
                continue;
            }

            found.add(panelPos);
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos next = panelPos.relative(direction).immutable();
                if (!visited.contains(next)) {
                    queue.add(next);
                }
            }
        }

        long carriedEnergy = 0;
        double foundEffectivePanels = 0.0;
        for (BlockPos panelPos : found) {
            if (level.getBlockEntity(panelPos) instanceof SolarPanelBlockEntity panel) {
                carriedEnergy += panel.drainStoredEnergy();
                foundEffectivePanels += SolarPanelBlockEntity.skyExposure(level, panelPos);
            }
        }

        for (BlockPos oldPanel : panels) {
            if (!found.contains(oldPanel) && level.getBlockEntity(oldPanel) instanceof SolarPanelBlockEntity panel) {
                panel.clearController(controllerPos);
            }
        }

        panels.clear();
        panels.addAll(found);
        effectivePanels = foundEffectivePanels;

        long newAmount = Math.min(energyStorage.getCapacity(), energyStorage.amount + carriedEnergy);
        if (newAmount != energyStorage.amount) {
            energyStorage.amount = newAmount;
            setChanged();
        }
    }

    private static boolean isChunkLoaded(Level level, BlockPos pos) {
        return level.getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4);
    }

    private void distributeEnergy(Level level, BlockPos pos) {
        long remaining = panels.size() * OUTPUT_PER_PANEL;
        if (remaining <= 0 || energyStorage.amount <= 0) {
            return;
        }

        for (Direction direction : Direction.values()) {
            if (remaining <= 0 || energyStorage.amount <= 0) {
                return;
            }

            EnergyStorage target = EnergyStorage.SIDED.find(
                    level,
                    pos.relative(direction),
                    direction.getOpposite()
            );

            if (target == null || target == energyStorage) {
                continue;
            }

            long moved = EnergyStorageUtil.move(energyStorage, target, remaining, null);
            if (moved > 0) {
                remaining -= moved;
            }
        }
    }

    @Override
    public void setRemoved() {
        if (level != null && !level.isClientSide()
                && !level.getBlockState(worldPosition).is(ModBlocks.SOLAR_ARRAY_CONTROLLER)) {
            for (BlockPos panelPos : panels) {
                if (level.getBlockEntity(panelPos) instanceof SolarPanelBlockEntity panel) {
                    panel.clearController(worldPosition);
                }
            }
        }

        panels.clear();
        effectivePanels = 0.0;
        super.setRemoved();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("energy", energyStorage.amount);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        energyStorage.amount = tag.getLong("energy");
        effectivePanels = 0.0;
        scanCooldown = 0;
    }

    private final class ArrayEnergyStorage extends SnapshotParticipant<Long> implements EnergyStorage {
        private long amount;

        @Override
        protected Long createSnapshot() {
            return amount;
        }

        @Override
        protected void readSnapshot(Long snapshot) {
            amount = snapshot;
        }

        @Override
        protected void onFinalCommit() {
            setChanged();
        }

        @Override
        public boolean supportsInsertion() {
            return false;
        }

        @Override
        public long insert(long maxAmount, TransactionContext transaction) {
            return 0;
        }

        @Override
        public boolean supportsExtraction() {
            return !panels.isEmpty();
        }

        @Override
        public long extract(long maxAmount, TransactionContext transaction) {
            StoragePreconditions.notNegative(maxAmount);

            long extracted = Math.min(maxAmount, Math.min(maxExtract(), amount));
            if (extracted > 0) {
                updateSnapshots(transaction);
                amount -= extracted;
            }

            return extracted;
        }

        @Override
        public long getAmount() {
            return amount;
        }

        @Override
        public long getCapacity() {
            return panels.size() * CAPACITY_PER_PANEL;
        }

        private long maxExtract() {
            return panels.size() * OUTPUT_PER_PANEL;
        }
    }
}
