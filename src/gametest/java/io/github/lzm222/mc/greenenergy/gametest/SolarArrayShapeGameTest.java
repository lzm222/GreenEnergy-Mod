package io.github.lzm222.mc.greenenergy.gametest;

import io.github.lzm222.mc.greenenergy.registry.ModBlocks;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;

import java.util.List;

/**
 * Solar arrays only scan the four horizontal directions on the controller's Y level.
 * A panel stacked above the controller must stay standalone.
 */
public final class SolarArrayShapeGameTest {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "b_array", timeoutTicks = 800)
    public void onlyHorizontalPanelsJoinArray(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        level.setDayTime(1_000L);
        level.setWeatherParameters(100_000, 100_000, false, false);

        BlockPos controllerPos = new BlockPos(3, 1, 3);
        List<BlockPos> horizontalPanels = List.of(
                new BlockPos(2, 1, 3),
                new BlockPos(4, 1, 3),
                new BlockPos(3, 1, 2),
                new BlockPos(3, 1, 4)
        );
        BlockPos verticalPanel = new BlockPos(3, 2, 3);

        helper.setBlock(controllerPos, ModBlocks.SOLAR_ARRAY_CONTROLLER);
        for (BlockPos panelPos : horizontalPanels) {
            helper.setBlock(panelPos, ModBlocks.SOLAR_PANEL);
        }
        helper.setBlock(verticalPanel, ModBlocks.SOLAR_PANEL);

        TestSupport.waitUntil(helper, () -> !level.isRaining() && !level.isThundering(), 200, () ->
                TestSupport.waitUntil(helper, () -> TestSupport.skyLightAbove(helper, horizontalPanels.get(0)) == 15, 60, () ->
                        helper.runAfterDelay(30, () -> {
                            for (BlockPos panelPos : horizontalPanels) {
                                helper.assertTrue(
                                        TestSupport.hasController(helper, panelPos),
                                        "panel at " + panelPos + " should be managed by the controller"
                                );
                            }
                            helper.assertFalse(
                                    TestSupport.hasController(helper, verticalPanel),
                                    "panel above the controller must stay standalone"
                            );

                            TestSupport.measureControllerGeneration(helper, controllerPos, 1_200L, 2_000L, "four horizontal panels", () -> {
                                helper.destroyBlock(controllerPos);

                                helper.runAfterDelay(10, () -> {
                                    for (BlockPos panelPos : horizontalPanels) {
                                        helper.assertFalse(
                                                TestSupport.hasController(helper, panelPos),
                                                "panel at " + panelPos + " should drop its controller reference"
                                        );
                                    }

                                    TestSupport.measurePanelGeneration(
                                            helper,
                                            horizontalPanels.get(0),
                                            340L,
                                            460L,
                                            "panel back to standalone",
                                            helper::succeed
                                    );
                                });
                            });
                        })));
    }

    public SolarArrayShapeGameTest() {
    }
}
