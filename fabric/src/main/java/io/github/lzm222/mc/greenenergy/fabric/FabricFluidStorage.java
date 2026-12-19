package io.github.lzm222.mc.greenenergy.fabric;

import io.github.lzm222.mc.greenenergy.fluid.FluidBuffer;
import io.github.lzm222.mc.greenenergy.fluid.FluidHolder;
import io.github.lzm222.mc.greenenergy.fluid.FluidPort;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.ArrayList;
import java.util.List;

/**
 * Transactional Transfer API view of one common {@link FluidBuffer} port.
 */
final class FabricFluidStorage extends SnapshotParticipant<FabricFluidStorage.Snapshot>
        implements SingleSlotStorage<FluidVariant> {
    record Snapshot(Fluid fluid, long amount) {
    }

    private final FluidBuffer buffer;
    private final boolean canInsert;
    private final boolean canExtract;

    private FabricFluidStorage(FluidPort port) {
        this.buffer = port.buffer();
        this.canInsert = port.canInsert();
        this.canExtract = port.canExtract();
    }

    static Storage<FluidVariant> of(FluidHolder holder) {
        List<Storage<FluidVariant>> parts = new ArrayList<>();
        for (FluidPort port : holder.fluidPorts()) {
            parts.add(new FabricFluidStorage(port));
        }
        if (parts.size() == 1) {
            return parts.get(0);
        }
        return new CombinedStorage<>(parts);
    }

    @Override
    public long insert(FluidVariant inserted, long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(inserted, maxAmount);
        if (!canInsert || !buffer.accepts(inserted.getFluid())) {
            return 0;
        }

        long accepted = Math.min(maxAmount, buffer.getCapacity() - buffer.getAmount());
        if (accepted > 0) {
            updateSnapshots(transaction);
            buffer.restoreState(inserted.getFluid(), buffer.getAmount() + accepted);
        }
        return accepted;
    }

    @Override
    public long extract(FluidVariant extracted, long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(extracted, maxAmount);
        if (!canExtract || !extracted.equals(getResource())) {
            return 0;
        }

        long accepted = Math.min(maxAmount, buffer.getAmount());
        if (accepted > 0) {
            updateSnapshots(transaction);
            long remaining = buffer.getAmount() - accepted;
            buffer.restoreState(remaining == 0 ? Fluids.EMPTY : buffer.getFluid(), remaining);
        }
        return accepted;
    }

    @Override
    public boolean isResourceBlank() {
        return buffer.isEmpty();
    }

    @Override
    public FluidVariant getResource() {
        return buffer.isEmpty() ? FluidVariant.blank() : FluidVariant.of(buffer.getFluid());
    }

    @Override
    public long getAmount() {
        return buffer.getAmount();
    }

    @Override
    public long getCapacity() {
        return buffer.getCapacity();
    }

    @Override
    public boolean supportsInsertion() {
        return canInsert;
    }

    @Override
    public boolean supportsExtraction() {
        return canExtract;
    }

    @Override
    protected Snapshot createSnapshot() {
        return new Snapshot(buffer.getFluid(), buffer.getAmount());
    }

    @Override
    protected void readSnapshot(Snapshot snapshot) {
        buffer.restoreState(snapshot.fluid(), snapshot.amount());
    }

    @Override
    protected void onFinalCommit() {
        buffer.markChanged();
    }
}
