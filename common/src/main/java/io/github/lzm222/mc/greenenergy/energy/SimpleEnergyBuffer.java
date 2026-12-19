package io.github.lzm222.mc.greenenergy.energy;

import java.util.Objects;

/**
 * Fixed-size energy buffer. Capacity, insert cap, and extract cap map directly
 * onto the loader energy adapters.
 */
public final class SimpleEnergyBuffer implements EnergyNode {
    private final long capacity;
    private final long maxInsert;
    private final long maxExtract;
    private final Runnable onChange;
    private long amount;

    public SimpleEnergyBuffer(long capacity, long maxInsert, long maxExtract, Runnable onChange) {
        this.capacity = capacity;
        this.maxInsert = maxInsert;
        this.maxExtract = maxExtract;
        this.onChange = Objects.requireNonNull(onChange);
    }

    @Override
    public long getAmount() {
        return amount;
    }

    @Override
    public long getCapacity() {
        return capacity;
    }

    @Override
    public long getMaxInsert() {
        return maxInsert;
    }

    @Override
    public long getMaxExtract() {
        return maxExtract;
    }

    @Override
    public boolean supportsInsertion() {
        return maxInsert > 0;
    }

    @Override
    public boolean supportsExtraction() {
        return maxExtract > 0;
    }

    @Override
    public void setAmountRaw(long amount) {
        this.amount = Math.max(0L, Math.min(capacity, amount));
    }

    @Override
    public void markChanged() {
        onChange.run();
    }
}
