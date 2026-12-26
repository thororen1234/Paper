package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemFireball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ItemFireball/a(ItemActionContext)/call get", """
                            // CraftBukkit start - fire BlockIgniteEvent
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(world, blockposition, org.bukkit.event.block.BlockIgniteEvent.IgniteCause.FIREBALL, itemactioncontext.getEntity()).isCancelled()) {
                                if (!itemactioncontext.getEntity().abilities.canInstantlyBuild) {
                                    itemactioncontext.getItemStack().subtract(1);
                                }
                                return EnumInteractionResult.PASS;
                            }
                            // CraftBukkit end
        """);
        source.insert("after ItemFireball/a(ItemActionContext)/call isAir", """
                            // CraftBukkit start - fire BlockIgniteEvent
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(world, blockposition, org.bukkit.event.block.BlockIgniteEvent.IgniteCause.FIREBALL, itemactioncontext.getEntity()).isCancelled()) {
                                if (!itemactioncontext.getEntity().abilities.canInstantlyBuild) {
                                    itemactioncontext.getItemStack().subtract(1);
                                }
                                return EnumInteractionResult.PASS;
                            }
                            // CraftBukkit end
        """);
    }
}
