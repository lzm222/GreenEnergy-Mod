package io.github.lzm222.mc.greenenergy.block.entity;

import io.github.lzm222.mc.greenenergy.energy.SimpleEnergyBuffer;
import io.github.lzm222.mc.greenenergy.fluid.FluidBuffer;
import io.github.lzm222.mc.greenenergy.fluid.FluidHolder;
import io.github.lzm222.mc.greenenergy.fluid.FluidPort;
import io.github.lzm222.mc.greenenergy.fluid.FluidUnits;
import io.github.lzm222.mc.greenenergy.platform.Platform;
import io.github.lzm222.mc.greenenergy.registry.ModBlockEntities;
import io.github.lzm222.mc.greenenergy.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Burns hydrogen for energy: one bucket of hydrogen becomes 3000 E over 100
 * ticks, so the electrolyzer to generator loop loses 25% of its input energy.
 */
public final class HydrogenGeneratorBlockEntity extends BlockEntity implements FluidHolder {
    public static final long PROCESS_TICKS = 100;
    public static final long GENERATION_PER_BUCKET = 3_000L;
    public static final long GENERATION_PER_TICK = GENERATION_PER_BUCKET / PROCESS_TICKS;
    public static final long HYDROGEN_PER_TICK = FluidUnits.BUCKET / PROCESS_TICKS;
    public static final long ENERGY_CAPACITY = 10_000L;
    public static final long MAX_EXTRACT = 100L;
    public static final long TANK_CAPACITY = FluidUnits.BUCKET;

    public final SimpleEnergyBuffer energyStorage =
            new SimpleEnergyBuffer(ENERGY_CAPACITY, 0L, MAX_EXTRACT, this::setChanged);

    private final FluidBuffer hydrogenTank =
            new FluidBuffer(TANK_CAPACITY, ModFluids.hydrogen(), this::setChanged);
    private final List<FluidPort> ports = List.of(new FluidPort(hydrogenTank, true, false));

    public HydrogenGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HYDROGEN_GENERATOR, pos, state);
    }

    @Override
    public List<FluidPort> fluidPorts() {
        return ports;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, HydrogenGeneratorBlockEntity blockEntity) {
        if (level.isClientSide()) {
            return;
        }

        blockEntity.serverTick(level, pos);
    }

    private void serverTick(Level level, BlockPos pos) {
        if (hydrogenTank.holdsAllowedFluid()
                && hydrogenTank.getAmount() >= HYDROGEN_PER_TICK
                && energyStorage.getAmount() + GENERATION_PER_TICK <= ENERGY_CAPACITY) {
            hydrogenTank.removeInternal(HYDROGEN_PER_TICK);
            energyStorage.addInternal(GENERATION_PER_TICK);
        }

        Platform.pushEnergy(level, pos, energyStorage);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLong("energy", energyStorage.getAmount());
        tag.put("hydrogen_tank", hydrogenTank.writeToTag());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energyStorage.setAmountRaw(tag.getLong("energy"));
        hydrogenTank.readFromTag(tag.getCompound("hydrogen_tank"));
    }
}
