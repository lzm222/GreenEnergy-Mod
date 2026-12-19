package io.github.lzm222.mc.greenenergy.fluid;

import java.util.List;

/** A block entity that exposes one or more fluid ports to pipes and buckets. */
public interface FluidHolder {
    List<FluidPort> fluidPorts();
}
