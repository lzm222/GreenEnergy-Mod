package io.github.lzm222.mc.greenenergy;

import io.github.lzm222.mc.greenenergy.registry.ModFluids;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.minecraft.resources.ResourceLocation;

public final class GreenEnergyClient implements ClientModInitializer {
    private static final int HYDROGEN_TINT = 0xFF8FE3FF;

    @Override
    public void onInitializeClient() {
        FluidRenderHandlerRegistry.INSTANCE.register(
                ModFluids.HYDROGEN,
                new SimpleFluidRenderHandler(
                        new ResourceLocation(GreenEnergy.MOD_ID, "block/hydrogen_still"),
                        new ResourceLocation(GreenEnergy.MOD_ID, "block/hydrogen_flow"),
                        HYDROGEN_TINT
                )
        );
    }
}
