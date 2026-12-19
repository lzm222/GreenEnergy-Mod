package io.github.lzm222.mc.greenenergy.fluid;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.minecraft.nbt.CompoundTag;

/**
 * A single-tank buffer that only accepts one fluid variant. External pipes go
 * through the standard storage API; machine logic uses {@link #addInternal} and
 * {@link #removeInternal} to bypass transactions on the server thread.
 */
public final class FluidBuffer extends SingleFluidStorage {
    private final long capacity;
    private final FluidVariant allowed;
    private final Runnable onChange;

    public FluidBuffer(long capacity, FluidVariant allowed, Runnable onChange) {
        this.capacity = capacity;
        this.allowed = allowed;
        this.onChange = onChange;
    }

    public FluidVariant getAllowed() {
        return allowed;
    }

    public boolean holdsAllowedFluid() {
        return allowed.equals(variant) && amount > 0;
    }

    @Override
    protected long getCapacity(FluidVariant variant) {
        return capacity;
    }

    @Override
    protected boolean canInsert(FluidVariant variant) {
        return allowed.equals(variant);
    }

    @Override
    protected void onFinalCommit() {
        onChange.run();
    }

    public long addInternal(long maxAmount) {
        long added = Math.min(maxAmount, capacity - amount);
        if (added <= 0) {
            return 0;
        }

        if (variant.isBlank()) {
            variant = allowed;
        }

        amount += added;
        onChange.run();
        return added;
    }

    public long removeInternal(long maxAmount) {
        long removed = Math.min(maxAmount, amount);
        if (removed <= 0) {
            return 0;
        }

        amount -= removed;
        if (amount == 0) {
            variant = FluidVariant.blank();
        }

        onChange.run();
        return removed;
    }

    public CompoundTag writeToTag() {
        CompoundTag tag = new CompoundTag();
        writeNbt(tag);
        return tag;
    }

    public void readFromTag(CompoundTag tag) {
        readNbt(tag);
    }
}
