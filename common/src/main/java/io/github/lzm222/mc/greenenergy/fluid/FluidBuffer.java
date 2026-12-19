package io.github.lzm222.mc.greenenergy.fluid;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.Objects;

/**
 * Single-fluid buffer. Amounts are in Fabric droplets (81 droplets = 1 mB,
 * 81000 droplets = 1 bucket); NeoForge adapters convert at the boundary.
 */
public final class FluidBuffer {
    private final long capacity;
    private final Fluid allowed;
    private final Runnable onChange;
    private Fluid fluid = Fluids.EMPTY;
    private long amount;

    public FluidBuffer(long capacity, Fluid allowed, Runnable onChange) {
        this.capacity = capacity;
        this.allowed = allowed;
        this.onChange = Objects.requireNonNull(onChange);
    }

    public long getCapacity() {
        return capacity;
    }

    public long getAmount() {
        return amount;
    }

    public Fluid getFluid() {
        return fluid;
    }

    public boolean isEmpty() {
        return fluid == Fluids.EMPTY || amount <= 0;
    }

    public boolean accepts(Fluid candidate) {
        return candidate == allowed;
    }

    public boolean holdsAllowedFluid() {
        return fluid == allowed && amount > 0;
    }

    public long insert(Fluid candidate, long maxAmount) {
        if (candidate != allowed) {
            return 0;
        }

        long inserted = Math.min(maxAmount, capacity - amount);
        if (inserted > 0) {
            fluid = allowed;
            amount += inserted;
            onChange.run();
        }
        return inserted;
    }

    public long extract(Fluid requested, long maxAmount) {
        if (fluid != requested || amount <= 0) {
            return 0;
        }

        long extracted = Math.min(maxAmount, amount);
        if (extracted > 0) {
            amount -= extracted;
            if (amount == 0) {
                fluid = Fluids.EMPTY;
            }
            onChange.run();
        }
        return extracted;
    }

    public long addInternal(long maxAmount) {
        long added = Math.min(maxAmount, capacity - amount);
        if (added > 0) {
            fluid = allowed;
            amount += added;
            onChange.run();
        }
        return added;
    }

    public long removeInternal(long maxAmount) {
        long removed = Math.min(maxAmount, amount);
        if (removed > 0) {
            amount -= removed;
            if (amount == 0) {
                fluid = Fluids.EMPTY;
            }
            onChange.run();
        }
        return removed;
    }

    /** Restores a snapshot without notifying persistence; used by transaction rollback. */
    public void restoreState(Fluid fluid, long amount) {
        this.fluid = fluid;
        this.amount = Math.max(0L, Math.min(capacity, amount));
    }

    public void markChanged() {
        onChange.run();
    }

    public CompoundTag writeToTag() {
        CompoundTag tag = new CompoundTag();
        if (!isEmpty()) {
            tag.putString("fluid", BuiltInRegistries.FLUID.getKey(fluid).toString());
            tag.putLong("amount", amount);
        }
        return tag;
    }

    public void readFromTag(CompoundTag tag) {
        if (!tag.contains("fluid")) {
            restoreState(Fluids.EMPTY, 0);
            return;
        }

        ResourceLocation id = ResourceLocation.tryParse(tag.getString("fluid"));
        Fluid loaded = id == null ? Fluids.EMPTY : BuiltInRegistries.FLUID.get(id);
        long loadedAmount = tag.getLong("amount");
        if (loaded == allowed && loadedAmount > 0) {
            restoreState(loaded, loadedAmount);
        } else {
            restoreState(Fluids.EMPTY, 0);
        }
    }
}
