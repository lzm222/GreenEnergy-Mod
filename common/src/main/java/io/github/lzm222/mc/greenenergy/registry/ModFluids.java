package io.github.lzm222.mc.greenenergy.registry;

import net.minecraft.world.level.material.Fluid;

/**
 * The hydrogen fluid and bucket item are created by the loader modules (custom
 * fluids need loader-specific setup) and published here before content runs.
 */
public final class ModFluids {
    private static Fluid hydrogen;
    private static net.minecraft.world.item.Item hydrogenBucket;

    public static void setHydrogen(Fluid fluid, net.minecraft.world.item.Item bucket) {
        hydrogen = fluid;
        hydrogenBucket = bucket;
    }

    public static Fluid hydrogen() {
        if (hydrogen == null) {
            throw new IllegalStateException("Hydrogen fluid has not been registered yet");
        }
        return hydrogen;
    }

    public static net.minecraft.world.item.Item hydrogenBucket() {
        if (hydrogenBucket == null) {
            throw new IllegalStateException("Hydrogen bucket has not been registered yet");
        }
        return hydrogenBucket;
    }

    private ModFluids() {
    }
}
