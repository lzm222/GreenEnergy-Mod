package io.github.lzm222.mc.greenenergy;

import io.github.lzm222.mc.greenenergy.platform.Platform;
import io.github.lzm222.mc.greenenergy.platform.Registrar;
import io.github.lzm222.mc.greenenergy.registry.ModBlockEntities;
import io.github.lzm222.mc.greenenergy.registry.ModBlocks;
import io.github.lzm222.mc.greenenergy.registry.ModFluids;
import io.github.lzm222.mc.greenenergy.registry.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GreenEnergy {
    public static final String MOD_ID = "greenenergy";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void init(Platform.Hooks hooks, Registrar registrar) {
        initPlatform(hooks);
        registerContent(registrar);
    }

    public static void initPlatform(Platform.Hooks hooks) {
        Platform.init(hooks);
    }

    public static void registerContent(Registrar registrar) {
        registrar.register(Registries.FLUID, id("hydrogen"), ModFluids.hydrogen());
        ModBlocks.register(registrar);
        ModItems.register(registrar);
        ModBlockEntities.register(registrar);
        LOGGER.info("Green Energy initialized");
    }

    private GreenEnergy() {
    }
}
