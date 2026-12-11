package io.github.lzm222.mc.greenenergy.registry;

import io.github.lzm222.mc.greenenergy.GreenEnergy;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

public final class ModItems {
    public static final BlockItem SOLAR_PANEL = new BlockItem(ModBlocks.SOLAR_PANEL, new Item.Properties());
    public static final BlockItem SOLAR_ARRAY_CONTROLLER =
            new BlockItem(ModBlocks.SOLAR_ARRAY_CONTROLLER, new Item.Properties());

    public static void register() {
        Registry.register(BuiltInRegistries.ITEM, GreenEnergy.id("solar_panel"), SOLAR_PANEL);
        Registry.register(BuiltInRegistries.ITEM, GreenEnergy.id("solar_array_controller"), SOLAR_ARRAY_CONTROLLER);
    }

    private ModItems() {
    }
}
