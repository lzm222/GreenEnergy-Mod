package io.github.lzm222.mc.greenenergy.gametest;

import io.github.lzm222.mc.greenenergy.registry.ModBlocks;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;

/**
 * Generation uses world time plus explicit weather checks, not {@code Level.isDay()}:
 * clear day 100%, rain 50%, thunder 0%, night 0%.
 */
public final class SolarWeatherGameTest {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "z_weather", timeoutTicks = 800)
    public void generationFollowsDaylightAndWeather(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos panelPos = new BlockPos(2, 6, 2);

        helper.setBlock(panelPos, ModBlocks.SOLAR_PANEL);
        level.setDayTime(1_000L);
        level.setWeatherParameters(100_000, 100_000, false, false);

        TestSupport.waitUntil(helper, () -> !level.isRaining() && !level.isThundering(), 200, () ->
                TestSupport.waitUntil(helper, () -> TestSupport.skyLightAbove(helper, panelPos) == 15, 60, () ->
                        TestSupport.measurePanelGeneration(helper, panelPos, 340L, 460L, "clear daytime", () -> {
                            level.setWeatherParameters(0, 100_000, true, false);
                            TestSupport.waitUntil(helper, level::isRaining, 120, () ->
                                    TestSupport.measurePanelGeneration(helper, panelPos, 150L, 250L, "rain", () -> {
                                        level.setWeatherParameters(0, 100_000, true, true);
                                        TestSupport.waitUntil(helper, level::isThundering, 120, () ->
                                                TestSupport.measurePanelGeneration(helper, panelPos, 0L, 0L, "thunder", () -> {
                                                    level.setDayTime(18_000L);
                                                    helper.runAfterDelay(2, () ->
                                                            TestSupport.measurePanelGeneration(helper, panelPos, 0L, 0L, "night", helper::succeed));
                                                }));
                                    }));
                        })));
    }

    public SolarWeatherGameTest() {
    }
}
