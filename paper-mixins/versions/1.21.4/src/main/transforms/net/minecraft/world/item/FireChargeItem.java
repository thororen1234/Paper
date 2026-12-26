package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FireChargeItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FireChargeItem/useOn(UseOnContext)/call canBePlacedAt", """
                        // CraftBukkit start - fire BlockIgniteEvent
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, clickedPos, org.bukkit.event.block.BlockIgniteEvent.IgniteCause.FIREBALL, context.getPlayer()).isCancelled()) {
                            if (!context.getPlayer().getAbilities().instabuild) {
                                context.getItemInHand().shrink(1);
                            }
                            return InteractionResult.PASS;
                        }
                        // CraftBukkit end
        """);
        source.insert("head FireChargeItem/useOn(UseOnContext)/block [4/6]", """
                    // CraftBukkit start - fire BlockIgniteEvent
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, clickedPos, org.bukkit.event.block.BlockIgniteEvent.IgniteCause.FIREBALL, context.getPlayer()).isCancelled()) {
                        if (!context.getPlayer().getAbilities().instabuild) {
                            context.getItemInHand().shrink(1);
                        }
                        return InteractionResult.PASS;
                    }
                    // CraftBukkit end
        """);
    }
}
