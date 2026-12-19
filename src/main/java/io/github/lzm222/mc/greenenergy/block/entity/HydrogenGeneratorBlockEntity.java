package io.github.lzm222.mc.greenenergy.block.entity;

import io.github.lzm222.mc.greenenergy.fluid.FluidBuffer;
import io.github.lzm222.mc.greenenergy.registry.ModBlockEntities;
import io.github.lzm222.mc.greenenergy.registry.ModFluids;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.FilteringStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import team.reborn.energy.api.EnergyStorage;
import team.reborn.energy.api.EnergyStorageUtil;
import team.reborn.energy.api.base.SimpleEnergyStorage;

/**
 * Burns hydrogen for energy: one bucket of hydrogen becomes 3000 E over 100
 * ticks, so the electrolyzer to generator loop loses 25% of its input energy.
 */
public final class HydrogenGeneratorBlockEntity extends BlockEntity {
    public static final long PROCESS_TICKS = 100;
    public static final long GENERATION_PER_BUCKET = 3_000L;
    public static final long GENERATION_PER_TICK = GENERATION_PER_BUCKET / PROCESS_TICKS;
    public static final long HYDROGEN_PER_TICK = FluidConstants.BUCKET / PROCESS_TICKS;
    public static final long ENERGY_CAPACITY = 10_000L;
    public static final long MAX_EXTRACT = 100L;
    public static final long TANK_CAPACITY = FluidConstants.BUCKET;

    public final SimpleEnergyStorage energyStorage = new SimpleEnergyStorage(ENERGY_CAPACITY, 0L, MAX_EXTRACT) {
        @Override
        protected void onFinalCommit() {
            setChanged();
        }
    };

    private final FluidBuffer hydrogenTank =
            new FluidBuffer(TANK_CAPACITY, ModFluids.HYDROGEN_VARIANT, this::setChanged);

    public final Storage<FluidVariant> exposedFluidStorage = FilteringStorage.insertOnlyOf(hydrogenTank);

    public HydrogenGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HYDROGEN_GENERATOR, pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, HydrogenGeneratorBlockEntity blockEntity) {
        if (level.isClientSide()) {
            return;
        }

        blockEntity.serverTick(level, pos);
    }

    private void serverTick(Level level, BlockPos pos) {
        if (hydrogenTank.holdsAllowedFluid()
                && hydrogenTank.amount >= HYDROGEN_PER_TICK
                && energyStorage.amount + GENERATION_PER_TICK <= ENERGY_CAPACITY) {
            hydrogenTank.removeInternal(HYDROGEN_PER_TICK);
            energyStorage.amount += GENERATION_PER_TICK;
            setChanged();
        }

        distributeEnergy(level, pos);
    }

    private void distributeEnergy(Level level, BlockPos pos) {
        long remaining = MAX_EXTRACT;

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
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("energy", energyStorage.amount);
        tag.put("hydrogen_tank", hydrogenTank.writeToTag());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        energyStorage.amount = tag.getLong("energy");
        hydrogenTank.readFromTag(tag.getCompound("hydrogen_tank"));
    }
}
