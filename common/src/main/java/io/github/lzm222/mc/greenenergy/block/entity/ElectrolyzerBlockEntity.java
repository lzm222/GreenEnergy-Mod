package io.github.lzm222.mc.greenenergy.block.entity;

import io.github.lzm222.mc.greenenergy.energy.SimpleEnergyBuffer;
import io.github.lzm222.mc.greenenergy.fluid.FluidBuffer;
import io.github.lzm222.mc.greenenergy.fluid.FluidHolder;
import io.github.lzm222.mc.greenenergy.fluid.FluidPort;
import io.github.lzm222.mc.greenenergy.fluid.FluidUnits;
import io.github.lzm222.mc.greenenergy.registry.ModBlockEntities;
import io.github.lzm222.mc.greenenergy.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

import java.util.List;

/**
 * Splits water into hydrogen using energy:
 * one bucket of water + 4000 E becomes one bucket of hydrogen over 100 ticks.
 */
public final class ElectrolyzerBlockEntity extends BlockEntity implements FluidHolder {
    public static final long PROCESS_TICKS = 100;
    public static final long ENERGY_PER_BUCKET = 4_000L;
    public static final long ENERGY_PER_TICK = ENERGY_PER_BUCKET / PROCESS_TICKS;
    public static final long FLUID_PER_TICK = FluidUnits.BUCKET / PROCESS_TICKS;
    public static final long ENERGY_CAPACITY = ENERGY_PER_BUCKET;
    public static final long TANK_CAPACITY = FluidUnits.BUCKET;

    public final SimpleEnergyBuffer energyStorage =
            new SimpleEnergyBuffer(ENERGY_CAPACITY, ENERGY_CAPACITY, 0L, this::setChanged);

    private final FluidBuffer waterTank = new FluidBuffer(TANK_CAPACITY, Fluids.WATER, this::setChanged);
    private final FluidBuffer hydrogenTank =
            new FluidBuffer(TANK_CAPACITY, ModFluids.hydrogen(), this::setChanged);

    /**
     * External view: pipes and buckets may insert water and extract hydrogen,
     * never the other way around.
     */
    private final List<FluidPort> ports = List.of(
            new FluidPort(waterTank, true, false),
            new FluidPort(hydrogenTank, false, true)
    );

    public ElectrolyzerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELECTROLYZER, pos, state);
    }

    @Override
    public List<FluidPort> fluidPorts() {
        return ports;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ElectrolyzerBlockEntity blockEntity) {
        if (level.isClientSide()) {
            return;
        }

        blockEntity.serverTick();
    }

    private void serverTick() {
        if (energyStorage.getAmount() < ENERGY_PER_TICK
                || !waterTank.holdsAllowedFluid()
                || waterTank.getAmount() < FLUID_PER_TICK
                || hydrogenTank.getAmount() + FLUID_PER_TICK > TANK_CAPACITY) {
            return;
        }

        energyStorage.removeInternal(ENERGY_PER_TICK);
        waterTank.removeInternal(FLUID_PER_TICK);
        hydrogenTank.addInternal(FLUID_PER_TICK);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLong("energy", energyStorage.getAmount());
        tag.put("water_tank", waterTank.writeToTag());
        tag.put("hydrogen_tank", hydrogenTank.writeToTag());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energyStorage.setAmountRaw(tag.getLong("energy"));
        waterTank.readFromTag(tag.getCompound("water_tank"));
        hydrogenTank.readFromTag(tag.getCompound("hydrogen_tank"));
    }
}
