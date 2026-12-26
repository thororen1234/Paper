package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemFireball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemFireball/a(EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/plus", """
                            // CraftBukkit start - fire BlockIgniteEvent
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), org.bukkit.event.block.BlockIgniteEvent.IgniteCause.FIREBALL, entityhuman).isCancelled()) {
                                if (!entityhuman.abilities.canInstantlyBuild) {
                                    itemstack.subtract(1);
                                }
                                return EnumInteractionResult.PASS;
                            }
                            // CraftBukkit end
        """);
    }
}
