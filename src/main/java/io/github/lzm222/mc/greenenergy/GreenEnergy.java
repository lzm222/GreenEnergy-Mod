package io.github.lzm222.mc.greenenergy;

import io.github.lzm222.mc.greenenergy.registry.ModBlockEntities;
import io.github.lzm222.mc.greenenergy.registry.ModBlocks;
import io.github.lzm222.mc.greenenergy.registry.ModFluids;
import io.github.lzm222.mc.greenenergy.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GreenEnergy implements ModInitializer {
    public static final String MOD_ID = "greenenergy";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModFluids.register();
        ModBlocks.register();
        ModItems.register();
        ModBlockEntities.register();

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.REDSTONE_BLOCKS)
                .register(entries -> {
                    entries.accept(ModItems.SOLAR_PANEL);
                    entries.accept(ModItems.SOLAR_ARRAY_CONTROLLER);
                    entries.accept(ModItems.HYDROGEN_TANK);
                    entries.accept(ModItems.ELECTROLYZER);
                    entries.accept(ModItems.HYDROGEN_GENERATOR);
                    entries.accept(ModItems.HYDROGEN_BUCKET);
                });

        LOGGER.info("Green Energy initialized");
    }
}
