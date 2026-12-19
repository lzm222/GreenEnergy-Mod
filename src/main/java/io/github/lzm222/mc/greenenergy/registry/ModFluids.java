package io.github.lzm222.mc.greenenergy.registry;

import io.github.lzm222.mc.greenenergy.GreenEnergy;
import io.github.lzm222.mc.greenenergy.fluid.HydrogenFluid;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;

public final class ModFluids {
    public static final Fluid HYDROGEN = new HydrogenFluid();
    public static final FluidVariant HYDROGEN_VARIANT = FluidVariant.of(HYDROGEN);

    public static void register() {
        Registry.register(BuiltInRegistries.FLUID, GreenEnergy.id("hydrogen"), HYDROGEN);
    }

    private ModFluids() {
    }
}
