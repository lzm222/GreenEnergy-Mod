package io.github.lzm222.mc.greenenergy.neoforge;

import io.github.lzm222.mc.greenenergy.fluid.FluidBuffer;
import io.github.lzm222.mc.greenenergy.fluid.FluidHolder;
import io.github.lzm222.mc.greenenergy.fluid.FluidPort;
import io.github.lzm222.mc.greenenergy.fluid.FluidUnits;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

/**
 * NeoForge fluid capability view of a common {@link FluidHolder}. Common
 * amounts are droplets; NeoForge works in millibuckets (81 droplets = 1 mB).
 */
final class NeoForgeFluidHandler implements IFluidHandler {
    private final FluidHolder holder;

    NeoForgeFluidHandler(FluidHolder holder) {
        this.holder = holder;
    }

    private List<FluidPort> ports() {
        return holder.fluidPorts();
    }

    private static int toMb(long droplets) {
        return (int) (droplets / FluidUnits.DROPLETS_PER_MB);
    }

    private static long toDroplets(int mb) {
        return (long) mb * FluidUnits.DROPLETS_PER_MB;
    }

    @Override
    public int getTanks() {
        return ports().size();
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        FluidBuffer buffer = ports().get(tank).buffer();
        if (buffer.isEmpty()) {
            return FluidStack.EMPTY;
        }
        return new FluidStack(buffer.getFluid(), toMb(buffer.getAmount()));
    }

    @Override
    public int getTankCapacity(int tank) {
        return toMb(ports().get(tank).buffer().getCapacity());
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        FluidPort port = ports().get(tank);
        return port.canInsert() && !stack.isEmpty() && port.buffer().accepts(stack.getFluid());
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || resource.getAmount() <= 0) {
            return 0;
        }

        Fluid fluid = resource.getFluid();
        int remainingMb = resource.getAmount();
        int filledMb = 0;
        for (FluidPort port : ports()) {
            if (remainingMb <= 0) {
                break;
            }
            if (!port.canInsert() || !port.buffer().accepts(fluid)) {
                continue;
            }

            FluidBuffer buffer = port.buffer();
            int roomMb = toMb(buffer.getCapacity() - buffer.getAmount());
            int toFill = Math.min(remainingMb, roomMb);
            if (toFill <= 0) {
                continue;
            }

            if (action.execute()) {
                buffer.insert(fluid, toDroplets(toFill));
            }
            filledMb += toFill;
            remainingMb -= toFill;
        }
        return filledMb;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || resource.getAmount() <= 0) {
            return FluidStack.EMPTY;
        }

        Fluid fluid = resource.getFluid();
        int remainingMb = resource.getAmount();
        int drainedMb = 0;
        for (FluidPort port : ports()) {
            if (remainingMb <= 0) {
                break;
            }
            if (!port.canExtract()) {
                continue;
            }

            FluidBuffer buffer = port.buffer();
            if (buffer.isEmpty() || buffer.getFluid() != fluid) {
                continue;
            }

            int availableMb = toMb(buffer.getAmount());
            int toDrain = Math.min(remainingMb, availableMb);
            if (toDrain <= 0) {
                continue;
            }

            if (action.execute()) {
                buffer.extract(fluid, toDroplets(toDrain));
            }
            drainedMb += toDrain;
            remainingMb -= toDrain;
        }
        return drainedMb <= 0 ? FluidStack.EMPTY : new FluidStack(fluid, drainedMb);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        if (maxDrain <= 0) {
            return FluidStack.EMPTY;
        }

        int remainingMb = maxDrain;
        int drainedMb = 0;
        Fluid drainedFluid = null;
        for (FluidPort port : ports()) {
            if (remainingMb <= 0) {
                break;
            }
            if (!port.canExtract()) {
                continue;
            }

            FluidBuffer buffer = port.buffer();
            if (buffer.isEmpty()) {
                continue;
            }

            Fluid fluid = buffer.getFluid();
            if (drainedFluid != null && drainedFluid != fluid) {
                continue;
            }

            int availableMb = toMb(buffer.getAmount());
            int toDrain = Math.min(remainingMb, availableMb);
            if (toDrain <= 0) {
                continue;
            }

            if (action.execute()) {
                buffer.extract(fluid, toDroplets(toDrain));
            }
            drainedFluid = fluid;
            drainedMb += toDrain;
            remainingMb -= toDrain;
        }
        return drainedFluid == null || drainedMb <= 0 ? FluidStack.EMPTY : new FluidStack(drainedFluid, drainedMb);
    }
}
