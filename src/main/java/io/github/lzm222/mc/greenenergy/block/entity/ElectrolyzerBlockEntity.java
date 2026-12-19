package io.github.lzm222.mc.greenenergy.block.entity;

import io.github.lzm222.mc.greenenergy.fluid.FluidBuffer;
import io.github.lzm222.mc.greenenergy.registry.ModBlockEntities;
import io.github.lzm222.mc.greenenergy.registry.ModFluids;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.FilteringStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import team.reborn.energy.api.base.SimpleEnergyStorage;

import java.util.List;

/**
 * Splits water into hydrogen using energy:
 * one bucket of water + 4000 E becomes one bucket of hydrogen over 100 ticks.
 */
public final class ElectrolyzerBlockEntity extends BlockEntity {
    public static final long PROCESS_TICKS = 100;
    public static final long ENERGY_PER_BUCKET = 4_000L;
    public static final long ENERGY_PER_TICK = ENERGY_PER_BUCKET / PROCESS_TICKS;
    public static final long FLUID_PER_TICK = FluidConstants.BUCKET / PROCESS_TICKS;
    public static final long ENERGY_CAPACITY = ENERGY_PER_BUCKET;
    public static final long TANK_CAPACITY = FluidConstants.BUCKET;

    private static final FluidVariant WATER = FluidVariant.of(Fluids.WATER);

    public final SimpleEnergyStorage energyStorage = new SimpleEnergyStorage(ENERGY_CAPACITY, ENERGY_CAPACITY, 0L) {
        @Override
        protected void onFinalCommit() {
            setChanged();
        }
    };

    private final FluidBuffer waterTank = new FluidBuffer(TANK_CAPACITY, WATER, this::setChanged);
    private final FluidBuffer hydrogenTank =
            new FluidBuffer(TANK_CAPACITY, ModFluids.HYDROGEN_VARIANT, this::setChanged);

    /**
     * External view: pipes and buckets may insert water and extract hydrogen,
     * never the other way around.
     */
    public final Storage<FluidVariant> exposedFluidStorage = new CombinedStorage<>(List.of(
            FilteringStorage.insertOnlyOf(waterTank),
            FilteringStorage.extractOnlyOf(hydrogenTank)
    ));

    public ElectrolyzerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELECTROLYZER, pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ElectrolyzerBlockEntity blockEntity) {
        if (level.isClientSide()) {
            return;
        }

        blockEntity.serverTick();
    }

    private void serverTick() {
        if (energyStorage.amount < ENERGY_PER_TICK
                || !waterTank.holdsAllowedFluid()
                || waterTank.amount < FLUID_PER_TICK
                || hydrogenTank.amount + FLUID_PER_TICK > TANK_CAPACITY) {
            return;
        }

        energyStorage.amount -= ENERGY_PER_TICK;
        waterTank.removeInternal(FLUID_PER_TICK);
        hydrogenTank.addInternal(FLUID_PER_TICK);
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("energy", energyStorage.amount);
        tag.put("water_tank", waterTank.writeToTag());
        tag.put("hydrogen_tank", hydrogenTank.writeToTag());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        energyStorage.amount = tag.getLong("energy");
        waterTank.readFromTag(tag.getCompound("water_tank"));
        hydrogenTank.readFromTag(tag.getCompound("hydrogen_tank"));
    }
}
