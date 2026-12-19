package io.github.lzm222.mc.greenenergy.block.entity;

import io.github.lzm222.mc.greenenergy.fluid.FluidBuffer;
import io.github.lzm222.mc.greenenergy.registry.ModBlockEntities;
import io.github.lzm222.mc.greenenergy.registry.ModFluids;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class HydrogenTankBlockEntity extends BlockEntity {
    public static final long CAPACITY = 8 * FluidConstants.BUCKET;

    public final FluidBuffer fluidStorage = new FluidBuffer(CAPACITY, ModFluids.HYDROGEN_VARIANT, this::setChanged);

    public HydrogenTankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HYDROGEN_TANK, pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("tank", fluidStorage.writeToTag());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        fluidStorage.readFromTag(tag.getCompound("tank"));
    }
}
