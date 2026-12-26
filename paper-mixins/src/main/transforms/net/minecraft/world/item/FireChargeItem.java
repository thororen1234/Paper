package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FireChargeItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FireChargeItem/useOn(UseOnContext)/call canBePlacedAt", """
                        // CraftBukkit start - fire BlockIgniteEvent
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, pos, org.bukkit.event.block.BlockIgniteEvent.IgniteCause.FIREBALL, context.getPlayer()).isCancelled()) {
                            if (!context.getPlayer().getAbilities().instabuild) {
                                context.getItemInHand().shrink(1);
                            }
                            return InteractionResult.PASS;
                        }
                        // CraftBukkit end
        """);
        source.insert("before FireChargeItem/useOn(UseOnContext)/call playSound [2/2]", """
                    // CraftBukkit start - fire BlockIgniteEvent
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, pos, org.bukkit.event.block.BlockIgniteEvent.IgniteCause.FIREBALL, context.getPlayer()).isCancelled()) {
                        if (!context.getPlayer().getAbilities().instabuild) {
                            context.getItemInHand().shrink(1);
                        }
                        return InteractionResult.PASS;
                    }
                    // CraftBukkit end
        """);
    }
}
