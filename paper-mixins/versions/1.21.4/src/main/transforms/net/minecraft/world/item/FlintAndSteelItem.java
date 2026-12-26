package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FlintAndSteelItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FlintAndSteelItem/useOn(UseOnContext)/call canBePlacedAt", """
                        // CraftBukkit start - Store the clicked block
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, blockPos, org.bukkit.event.block.BlockIgniteEvent.IgniteCause.FLINT_AND_STEEL, player).isCancelled()) {
                            context.getItemInHand().hurtAndBreak(1, player, LivingEntity.getSlotForHand(context.getHand()));
                            return InteractionResult.PASS;
                        }
                        // CraftBukkit end
        """);
        source.insert("head FlintAndSteelItem/useOn(UseOnContext)/block [6/7]", """
                    // CraftBukkit start - Store the clicked block
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, clickedPos, org.bukkit.event.block.BlockIgniteEvent.IgniteCause.FLINT_AND_STEEL, player).isCancelled()) {
                        context.getItemInHand().hurtAndBreak(1, player, LivingEntity.getSlotForHand(context.getHand()));
                        return InteractionResult.PASS;
                    }
                    // CraftBukkit end
        """);
    }
}
