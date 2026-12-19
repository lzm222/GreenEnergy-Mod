package io.github.lzm222.mc.greenenergy.gametest;

import io.github.lzm222.mc.greenenergy.GreenEnergy;
import io.github.lzm222.mc.greenenergy.registry.ModFluids;
import io.github.lzm222.mc.greenenergy.registry.ModItems;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * The hydrogen chain ships recipes, recipe advancements, and block loot tables
 * that must actually load on a dedicated server.
 */
public final class HydrogenContentGameTest {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "h_content", timeoutTicks = 100)
    public void hydrogenContentIsLoaded(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        if (server == null) {
            helper.fail("dedicated server unavailable");
            return;
        }

        assertContent(helper, server, "hydrogen_tank", ModItems.HYDROGEN_TANK.getDefaultInstance());
        assertContent(helper, server, "electrolyzer", ModItems.ELECTROLYZER.getDefaultInstance());
        assertContent(helper, server, "hydrogen_generator", ModItems.HYDROGEN_GENERATOR.getDefaultInstance());

        ResourceLocation fluidId = BuiltInRegistries.FLUID.getKey(ModFluids.HYDROGEN);
        helper.assertTrue(
                GreenEnergy.id("hydrogen").equals(fluidId),
                "hydrogen fluid id: expected greenenergy:hydrogen, got " + fluidId
        );
        helper.succeed();
    }

    private static void assertContent(GameTestHelper helper, MinecraftServer server, String path, ItemStack expectedResult) {
        ResourceLocation id = GreenEnergy.id(path);
        Recipe<?> recipe = server.getRecipeManager().byKey(id).orElse(null);
        if (recipe == null) {
            helper.fail("missing recipe " + id);
            return;
        }

        ItemStack result = recipe.getResultItem(server.registryAccess());
        helper.assertTrue(
                ItemStack.isSameItemSameTags(result, expectedResult),
                "recipe " + id + " result mismatch: " + result
        );
        helper.assertTrue(
                server.getAdvancements().getAdvancement(GreenEnergy.id("recipes/" + path)) != null,
                "missing recipe advancement for " + id
        );
        LootTable table = server.getLootData().getLootTable(GreenEnergy.id("blocks/" + path));
        helper.assertTrue(table != LootTable.EMPTY, "missing loot table for " + id);
    }

    public HydrogenContentGameTest() {
    }
}
