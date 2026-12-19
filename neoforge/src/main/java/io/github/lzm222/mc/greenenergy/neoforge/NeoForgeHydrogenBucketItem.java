package io.github.lzm222.mc.greenenergy.neoforge;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Hydrogen has no world block, so a hydrogen bucket is only a container for
 * moving fluid between fluid storages (right-click a tank or machine).
 */
public final class NeoForgeHydrogenBucketItem extends BucketItem {
    public NeoForgeHydrogenBucketItem(Fluid fluid, Item.Properties properties) {
        super(fluid, properties);
    }

    @Override
    public boolean emptyContents(Player player, Level level, BlockPos pos, BlockHitResult hitResult) {
        return false;
    }

    @Override
    public boolean emptyContents(Player player, Level level, BlockPos pos, BlockHitResult hitResult, ItemStack stack) {
        return false;
    }
}
