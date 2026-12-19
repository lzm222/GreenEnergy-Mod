package io.github.lzm222.mc.greenenergy.registry;

import io.github.lzm222.mc.greenenergy.GreenEnergy;
import io.github.lzm222.mc.greenenergy.platform.Registrar;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

public final class ModItems {
    public static final BlockItem SOLAR_PANEL = new BlockItem(ModBlocks.SOLAR_PANEL, new Item.Properties());
    public static final BlockItem SOLAR_ARRAY_CONTROLLER =
            new BlockItem(ModBlocks.SOLAR_ARRAY_CONTROLLER, new Item.Properties());
    public static final BlockItem HYDROGEN_TANK = new BlockItem(ModBlocks.HYDROGEN_TANK, new Item.Properties());
    public static final BlockItem ELECTROLYZER = new BlockItem(ModBlocks.ELECTROLYZER, new Item.Properties());
    public static final BlockItem HYDROGEN_GENERATOR =
            new BlockItem(ModBlocks.HYDROGEN_GENERATOR, new Item.Properties());

    public static void register(Registrar registrar) {
        registrar.register(Registries.ITEM, GreenEnergy.id("solar_panel"), SOLAR_PANEL);
        registrar.register(Registries.ITEM, GreenEnergy.id("solar_array_controller"), SOLAR_ARRAY_CONTROLLER);
        registrar.register(Registries.ITEM, GreenEnergy.id("hydrogen_tank"), HYDROGEN_TANK);
        registrar.register(Registries.ITEM, GreenEnergy.id("electrolyzer"), ELECTROLYZER);
        registrar.register(Registries.ITEM, GreenEnergy.id("hydrogen_generator"), HYDROGEN_GENERATOR);
        registrar.register(Registries.ITEM, GreenEnergy.id("hydrogen_bucket"), ModFluids.hydrogenBucket());
    }

    private ModItems() {
    }
}
