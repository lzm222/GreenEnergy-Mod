package io.github.lzm222.mc.greenenergy.gametest;

import io.github.lzm222.mc.greenenergy.registry.ModBlocks;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;

/**
 * Exposure is read from {@code LightLayer.SKY}, so block light must not make a
 * covered panel generate, and torches must not make panels work at night.
 */
public final class SolarSkyLightGameTest {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "c_skylight", timeoutTicks = 800)
    public void blockLightDoesNotCountAsSkyLight(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        level.setDayTime(1_000L);
        level.setWeatherParameters(100_000, 100_000, false, false);

        // A sealed pocket around the sampled "above" block, lit only by a torch.
        BlockPos roofedPanel = new BlockPos(1, 5, 1);
        BlockPos pocket = roofedPanel.above();
        BlockPos torchPos = new BlockPos(2, 6, 1);

        helper.setBlock(roofedPanel, ModBlocks.SOLAR_PANEL);
        helper.setBlock(new BlockPos(1, 7, 1), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 7, 1), Blocks.STONE);
        helper.setBlock(new BlockPos(0, 6, 1), Blocks.STONE);
        helper.setBlock(new BlockPos(1, 6, 0), Blocks.STONE);
        helper.setBlock(new BlockPos(1, 6, 2), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 6, 0), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 6, 2), Blocks.STONE);
        helper.setBlock(new BlockPos(3, 6, 1), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 5, 1), Blocks.STONE);
        helper.setBlock(torchPos, Blocks.TORCH);

        BlockPos openPanel = new BlockPos(5, 5, 1);
        helper.setBlock(openPanel, ModBlocks.SOLAR_PANEL);

        BlockPos nightPanel = new BlockPos(5, 3, 1);
        BlockPos nightTorch = new BlockPos(6, 3, 1);
        helper.setBlock(nightPanel, ModBlocks.SOLAR_PANEL);
        helper.setBlock(nightTorch, Blocks.TORCH);

        TestSupport.waitUntil(helper, () -> !level.isRaining() && !level.isThundering(), 200, () ->
                helper.runAfterDelay(40, () -> {
                    int roofedSky = TestSupport.skyLightAbove(helper, roofedPanel);
                    int roofedBlock = level.getBrightness(LightLayer.BLOCK, helper.absolutePos(pocket));
                    int openSky = TestSupport.skyLightAbove(helper, openPanel);

                    helper.assertTrue(roofedSky == 0, "sky light above the roofed panel should be 0, got " + roofedSky);
                    helper.assertTrue(roofedBlock > 0, "the torch should light the pocket, got " + roofedBlock);
                    helper.assertTrue(openSky == 15, "sky light above the open panel should be 15, got " + openSky);

                    TestSupport.measurePanelGeneration(helper, roofedPanel, 0L, 0L, "roofed panel with torch light", () ->
                            TestSupport.measurePanelGeneration(helper, openPanel, 340L, 460L, "sky-exposed panel", () -> {
                                level.setDayTime(18_000L);
                                helper.runAfterDelay(2, () ->
                                        TestSupport.measurePanelGeneration(helper, nightPanel, 0L, 0L, "night with torch", helper::succeed));
                            }));
                }));
    }

    public SolarSkyLightGameTest() {
    }
}
