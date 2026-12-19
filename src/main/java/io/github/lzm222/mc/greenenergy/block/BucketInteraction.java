package io.github.lzm222.mc.greenenergy.block;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorageUtil;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.Level;

/**
 * Lets players move fluids with buckets by right-clicking a block's fluid storage.
 * Client-side prediction only consumes the click for bucket items so that the
 * bucket's own item use cannot place fluid into the world on the client.
 */
final class BucketInteraction {
    static InteractionResult useFluidContainer(
            Level level,
            Player player,
            InteractionHand hand,
            Storage<FluidVariant> fluidStorage
    ) {
        if (level.isClientSide()) {
            return player.getItemInHand(hand).getItem() instanceof BucketItem
                    ? InteractionResult.SUCCESS
                    : InteractionResult.PASS;
        }

        return FluidStorageUtil.interactWithFluidStorage(fluidStorage, player, hand)
                ? InteractionResult.CONSUME
                : InteractionResult.PASS;
    }

    private BucketInteraction() {
    }
}
