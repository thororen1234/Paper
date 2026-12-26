package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LeadItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LeadItem/useOn(UseOnContext)/call bindPlayerMobs", """
                        return bindPlayerMobs(player, level, pos, context.getHand()); // CraftBukkit - Pass hand
        """);
        source.replace("LeadItem/bindPlayerMobs(Player, Level, BlockPos)/pos", """
            public static InteractionResult bindPlayerMobs(final Player player, final Level level, final BlockPos pos, final net.minecraft.world.InteractionHand hand) { // CraftBukkit - Add InteractionHand
        """);
        source.insert("before LeadItem/bindPlayerMobs(Player, Level, BlockPos)/anyLeashed", """
                // CraftBukkit start - fire HangingPlaceEvent
                if (existingKnot.isEmpty()) {
                    org.bukkit.inventory.EquipmentSlot handSlot = org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand);
                    org.bukkit.event.hanging.HangingPlaceEvent event = new org.bukkit.event.hanging.HangingPlaceEvent((org.bukkit.entity.Hanging) activeKnot.getBukkitEntity(), player != null ? (org.bukkit.entity.Player) player.getBukkitEntity() : null, org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), org.bukkit.block.BlockFace.SELF, handSlot);
                    level.getCraftServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        activeKnot.discard();
                        return InteractionResult.PASS;
                    }
                }
                // CraftBukkit end
        """);
        source.replace("LeadItem/bindPlayerMobs(Player, Level, BlockPos)/call canHaveALeashAttachedTo", """
                    if (leashable.canHaveALeashAttachedTo(activeKnot) && org.bukkit.craftbukkit.event.CraftEventFactory.handlePlayerLeashEntityEvent(leashable, activeKnot, player, hand)) { // Paper - leash event
        """);
        source.insert("after LeadItem/bindPlayerMobs(Player, Level, BlockPos)", """

            // CraftBukkit start
            public static InteractionResult bindPlayerMobs(Player player, Level world, BlockPos pos) {
                return LeadItem.bindPlayerMobs(player, world, pos, net.minecraft.world.InteractionHand.MAIN_HAND);
            }
            // CraftBukkit end
        """);
    }
}
