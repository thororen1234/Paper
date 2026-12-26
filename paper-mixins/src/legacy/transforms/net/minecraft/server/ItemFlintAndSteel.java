package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemFlintAndSteel implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.11.2 {
            "before ItemFlintAndSteel/a(EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/plus",
            //?} else {
            /*"before ItemFlintAndSteel/a(ItemStack, EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/plus",
            *///?}
            """
                        // CraftBukkit start - Store the clicked block
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), org.bukkit.event.block.BlockIgniteEvent.IgniteCause.FLINT_AND_STEEL, entityhuman).isCancelled()) {
                            itemstack.damage(1, entityhuman);
                            return EnumInteractionResult.PASS;
                        }
                        // CraftBukkit end
        """);
    }
}
