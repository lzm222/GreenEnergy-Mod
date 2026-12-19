package io.github.lzm222.mc.greenenergy.fluid;

/** One externally visible tank of a {@link FluidHolder}. */
public record FluidPort(FluidBuffer buffer, boolean canInsert, boolean canExtract) {
}
