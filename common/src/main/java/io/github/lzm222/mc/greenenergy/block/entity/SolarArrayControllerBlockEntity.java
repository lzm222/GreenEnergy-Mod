package io.github.lzm222.mc.greenenergy.block.entity;

import io.github.lzm222.mc.greenenergy.energy.EnergyNode;
import io.github.lzm222.mc.greenenergy.platform.Platform;
import io.github.lzm222.mc.greenenergy.registry.ModBlockEntities;
import io.github.lzm222.mc.greenenergy.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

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

    public EnergyNode getEnergyStorage() {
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
        if (generated > 0) {
            energyStorage.addInternal(generated);
        }

        Platform.pushEnergy(level, pos, energyStorage);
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

        long capacity = energyStorage.getCapacity();
        long newAmount = Math.min(capacity, energyStorage.getAmount() + carriedEnergy);
        if (newAmount != energyStorage.getAmount()) {
            energyStorage.setAmountRaw(newAmount);
            setChanged();
        }
    }

    private static boolean isChunkLoaded(Level level, BlockPos pos) {
        return level.getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4);
    }

    @Override
    public void setRemoved() {
        // Never touch the level here: this runs while the chunk is being unloaded,
        // and any level access can synchronously load the chunk again, deadlocking
        // the server thread. Panels drop stale controller links from their own tick.
        panels.clear();
        effectivePanels = 0.0;
        super.setRemoved();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLong("energy", energyStorage.amount);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energyStorage.amount = tag.getLong("energy");
        effectivePanels = 0.0;
        scanCooldown = 0;
    }

    private final class ArrayEnergyStorage implements EnergyNode {
        private long amount;

        @Override
        public long getAmount() {
            return amount;
        }

        @Override
        public long getCapacity() {
            return panels.size() * CAPACITY_PER_PANEL;
        }

        @Override
        public long getMaxInsert() {
            return 0L;
        }

        @Override
        public long getMaxExtract() {
            return panels.size() * OUTPUT_PER_PANEL;
        }

        @Override
        public boolean supportsInsertion() {
            return false;
        }

        @Override
        public boolean supportsExtraction() {
            return !panels.isEmpty();
        }

        @Override
        public void setAmountRaw(long amount) {
            this.amount = Math.max(0L, Math.min(getCapacity(), amount));
        }

        @Override
        public void markChanged() {
            setChanged();
        }
    }
}
