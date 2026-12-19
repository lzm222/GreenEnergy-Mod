package io.github.lzm222.mc.greenenergy.block;

import io.github.lzm222.mc.greenenergy.fluid.FluidHolder;
import io.github.lzm222.mc.greenenergy.platform.Platform;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Lets players move fluids with buckets by right-clicking a block's fluid ports.
 * Client-side prediction only consumes the click for bucket items so that the
 * bucket's own item use cannot place fluid into the world on the client.
 */
final class BucketInteraction {
    static ItemInteractionResult useItemOn(
            ItemStack stack,
            Level level,
            Player player,
            InteractionHand hand,
            FluidHolder holder
    ) {
        if (level.isClientSide()) {
            return stack.getItem() instanceof BucketItem
                    ? ItemInteractionResult.SUCCESS
                    : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        return Platform.useFluidContainer(level, player, hand, holder)
                ? ItemInteractionResult.CONSUME
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private BucketInteraction() {
    }
}
