package io.github.lzm222.mc.greenenergy.fabric;

import io.github.lzm222.mc.greenenergy.energy.EnergyNode;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import team.reborn.energy.api.EnergyStorage;

/**
 * Transactional RebornEnergy view of a common {@link EnergyNode}.
 */
public final class FabricEnergyStorage extends SnapshotParticipant<Long> implements EnergyStorage {
    private final EnergyNode node;

    public FabricEnergyStorage(EnergyNode node) {
        this.node = node;
    }

    @Override
    public boolean supportsInsertion() {
        return node.supportsInsertion();
    }

    @Override
    public long insert(long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notNegative(maxAmount);
        if (!node.supportsInsertion()) {
            return 0;
        }

        long inserted = Math.min(
                Math.min(maxAmount, node.getMaxInsert()),
                Math.max(0L, node.getCapacity() - node.getAmount())
        );
        if (inserted > 0) {
            updateSnapshots(transaction);
            node.setAmountRaw(node.getAmount() + inserted);
        }
        return inserted;
    }

    @Override
    public boolean supportsExtraction() {
        return node.supportsExtraction();
    }

    @Override
    public long extract(long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notNegative(maxAmount);
        if (!node.supportsExtraction()) {
            return 0;
        }

        long extracted = Math.min(Math.min(maxAmount, node.getMaxExtract()), node.getAmount());
        if (extracted > 0) {
            updateSnapshots(transaction);
            node.setAmountRaw(node.getAmount() - extracted);
        }
        return extracted;
    }

    @Override
    public long getAmount() {
        return node.getAmount();
    }

    @Override
    public long getCapacity() {
        return node.getCapacity();
    }

    @Override
    protected Long createSnapshot() {
        return node.getAmount();
    }

    @Override
    protected void readSnapshot(Long snapshot) {
        node.setAmountRaw(snapshot);
    }

    @Override
    protected void onFinalCommit() {
        node.markChanged();
    }
}
