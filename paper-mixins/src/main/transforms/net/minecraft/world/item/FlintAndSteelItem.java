package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FlintAndSteelItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("after FlintAndSteelItem/useOn(UseOnContext)/call canBePlacedAt", """
                            // CraftBukkit start - Store the clicked block
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, relativePos, org.bukkit.event.block.BlockIgniteEvent.IgniteCause.FLINT_AND_STEEL, player).isCancelled()) {
                                context.getItemInHand().hurtAndBreak(1, player, context.getHand().asEquipmentSlot());
                                return InteractionResult.PASS;
                            }
                            // CraftBukkit end
            """);
            source.insert("before FlintAndSteelItem/useOn(UseOnContext)/call playSound [2/2]", """
                        // CraftBukkit start - Store the clicked block
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, pos, org.bukkit.event.block.BlockIgniteEvent.IgniteCause.FLINT_AND_STEEL, player).isCancelled()) {
                            context.getItemInHand().hurtAndBreak(1, player, context.getHand().asEquipmentSlot());
                            return InteractionResult.PASS;
                        }
                        // CraftBukkit end
            """);
        } else {
            source.insert("before FlintAndSteelItem/useOn(UseOnContext)/call getState", """
                            // CraftBukkit start - Store the clicked block
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, relativePos, org.bukkit.event.block.BlockIgniteEvent.IgniteCause.FLINT_AND_STEEL, player).isCancelled()) {
                                context.getItemInHand().hurtAndBreak(1, player, context.getHand().asEquipmentSlot());
                                return InteractionResult.PASS;
                            }
                            // CraftBukkit end
            """);
            source.insert("before FlintAndSteelItem/useOn(UseOnContext)/call isClientSide", """
                        // CraftBukkit start - Store the clicked block
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, pos, org.bukkit.event.block.BlockIgniteEvent.IgniteCause.FLINT_AND_STEEL, player).isCancelled()) {
                            context.getItemInHand().hurtAndBreak(1, player, context.getHand().asEquipmentSlot());
                            return InteractionResult.PASS;
                        }
                        // CraftBukkit end
            """);
        }
    }
}
