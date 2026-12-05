package io.github.lzm222.mc.greenenergy.block.entity;

import io.github.lzm222.mc.greenenergy.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import team.reborn.energy.api.base.SimpleEnergyStorage;

public final class SolarPanelBlockEntity extends BlockEntity {
    public static final long CAPACITY = 10_000L;
    public static final long MAX_EXTRACT = 100L;
    public static final long GENERATION_PER_TICK = 20L;

    public final SimpleEnergyStorage energyStorage = new SimpleEnergyStorage(CAPACITY, 0L, MAX_EXTRACT) {
        @Override
        protected void onFinalCommit() {
            setChanged();
        }
    };

    public SolarPanelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOLAR_PANEL, pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, SolarPanelBlockEntity blockEntity) {
        if (level.isClientSide()) {
            return;
        }

        if (level.isDay()
                && level.canSeeSky(pos.above())
                && blockEntity.energyStorage.amount < blockEntity.energyStorage.capacity) {
            blockEntity.energyStorage.amount = Math.min(
                    blockEntity.energyStorage.capacity,
                    blockEntity.energyStorage.amount + GENERATION_PER_TICK
            );
            blockEntity.setChanged();
        }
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
    }
}
