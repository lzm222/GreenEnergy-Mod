package io.github.lzm222.mc.greenenergy.block.entity;

import io.github.lzm222.mc.greenenergy.fluid.FluidBuffer;
import io.github.lzm222.mc.greenenergy.fluid.FluidHolder;
import io.github.lzm222.mc.greenenergy.fluid.FluidPort;
import io.github.lzm222.mc.greenenergy.fluid.FluidUnits;
import io.github.lzm222.mc.greenenergy.registry.ModBlockEntities;
import io.github.lzm222.mc.greenenergy.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public final class HydrogenTankBlockEntity extends BlockEntity implements FluidHolder {
    public static final long CAPACITY = 8 * FluidUnits.BUCKET;

    public final FluidBuffer fluidStorage = new FluidBuffer(CAPACITY, ModFluids.hydrogen(), this::setChanged);
    private final List<FluidPort> ports = List.of(new FluidPort(fluidStorage, true, true));

    public HydrogenTankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HYDROGEN_TANK, pos, state);
    }

    @Override
    public List<FluidPort> fluidPorts() {
        return ports;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("tank", fluidStorage.writeToTag());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        fluidStorage.readFromTag(tag.getCompound("tank"));
    }
}
