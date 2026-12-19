package io.github.lzm222.mc.greenenergy.platform;

import io.github.lzm222.mc.greenenergy.energy.EnergyNode;
import io.github.lzm222.mc.greenenergy.fluid.FluidHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Loader services used by common code. The loader entrypoint installs an
 * implementation during mod initialization.
 */
public final class Platform {
    public interface Hooks {
        boolean useFluidContainer(Level level, Player player, InteractionHand hand, FluidHolder holder);

        long pushEnergy(Level level, BlockPos pos, EnergyNode source);
    }

    private static Hooks hooks;

    public static void init(Hooks implementation) {
        hooks = implementation;
    }

    private static Hooks hooks() {
        if (hooks == null) {
            throw new IllegalStateException("Green Energy platform hooks were not initialized");
        }
        return hooks;
    }

    public static boolean useFluidContainer(Level level, Player player, InteractionHand hand, FluidHolder holder) {
        return hooks().useFluidContainer(level, player, hand, holder);
    }

    public static long pushEnergy(Level level, BlockPos pos, EnergyNode source) {
        return hooks().pushEnergy(level, pos, source);
    }

    private Platform() {
    }
}
