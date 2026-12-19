package io.github.lzm222.mc.greenenergy.neoforge;

import io.github.lzm222.mc.greenenergy.energy.EnergyNode;
import net.neoforged.neoforge.energy.IEnergyStorage;

final class NeoForgeEnergyStorage implements IEnergyStorage {
    private final EnergyNode node;

    NeoForgeEnergyStorage(EnergyNode node) {
        this.node = node;
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        if (!node.supportsInsertion() || maxReceive <= 0) {
            return 0;
        }

        long accepted = Math.min(
                Math.min((long) maxReceive, node.getMaxInsert()),
                Math.max(0L, node.getCapacity() - node.getAmount())
        );
        accepted = Math.min(accepted, Integer.MAX_VALUE);
        if (accepted > 0 && !simulate) {
            node.addInternal(accepted);
        }
        return (int) accepted;
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        if (!node.supportsExtraction() || maxExtract <= 0) {
            return 0;
        }

        long extracted = Math.min(Math.min((long) maxExtract, node.getMaxExtract()), node.getAmount());
        extracted = Math.min(extracted, Integer.MAX_VALUE);
        if (extracted > 0 && !simulate) {
            node.removeInternal(extracted);
        }
        return (int) extracted;
    }

    @Override
    public int getEnergyStored() {
        return (int) Math.min(node.getAmount(), Integer.MAX_VALUE);
    }

    @Override
    public int getMaxEnergyStored() {
        return (int) Math.min(node.getCapacity(), Integer.MAX_VALUE);
    }

    @Override
    public boolean canExtract() {
        return node.supportsExtraction();
    }

    @Override
    public boolean canReceive() {
        return node.supportsInsertion();
    }
}
