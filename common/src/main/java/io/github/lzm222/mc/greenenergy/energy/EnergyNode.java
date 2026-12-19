package io.github.lzm222.mc.greenenergy.energy;

/**
 * Loader-independent view of an energy buffer. External energy systems adapt to
 * this interface; machines use the internal add/remove helpers on the server.
 */
public interface EnergyNode {
    long getAmount();

    long getCapacity();

    long getMaxInsert();

    long getMaxExtract();

    boolean supportsInsertion();

    boolean supportsExtraction();

    /** Raw state change used by transactional adapters for rollback. Does not notify persistence. */
    void setAmountRaw(long amount);

    /** Called after a committed change. */
    void markChanged();

    default long addInternal(long maxAmount) {
        long added = Math.min(maxAmount, Math.max(0L, getCapacity() - getAmount()));
        if (added > 0) {
            setAmountRaw(getAmount() + added);
            markChanged();
        }
        return added;
    }

    default long removeInternal(long maxAmount) {
        long removed = Math.min(maxAmount, getAmount());
        if (removed > 0) {
            setAmountRaw(getAmount() - removed);
            markChanged();
        }
        return removed;
    }
}
