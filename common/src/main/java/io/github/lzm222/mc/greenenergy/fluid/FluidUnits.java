package io.github.lzm222.mc.greenenergy.fluid;

/**
 * Common fluid unit: one bucket is 81000 droplets (Fabric Transfer API units).
 * NeoForge adapters convert 81 droplets to 1 mB at the capability boundary.
 */
public final class FluidUnits {
    public static final long BUCKET = 81_000L;
    public static final long DROPLETS_PER_MB = 81L;

    private FluidUnits() {
    }
}
