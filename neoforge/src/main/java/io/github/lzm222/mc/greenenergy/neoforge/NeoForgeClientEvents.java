package io.github.lzm222.mc.greenenergy.neoforge;

import io.github.lzm222.mc.greenenergy.GreenEnergy;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = GreenEnergy.MOD_ID, value = Dist.CLIENT)
public final class NeoForgeClientEvents {
    private static final int HYDROGEN_TINT = 0xFF8FE3FF;

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return GreenEnergy.id("block/hydrogen_still");
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return GreenEnergy.id("block/hydrogen_flow");
            }

            @Override
            public int getTintColor() {
                return HYDROGEN_TINT;
            }
        }, NeoForgeFluids.hydrogenType());
    }

    private NeoForgeClientEvents() {
    }
}
