package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LeadItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LeadItem/useOn(UseOnContext)/use bindPlayerMobs", """
                        return bindPlayerMobs(player, level, clickedPos, context.getHand()); // CraftBukkit - Pass hand
        """);
        source.replace("before LeadItem/bindPlayerMobs(Player, Level, BlockPos)", "after LeadItem/bindPlayerMobs(Player, Level, BlockPos)/pos", """
            public static InteractionResult bindPlayerMobs(Player player, Level level, BlockPos pos, net.minecraft.world.InteractionHand interactionHand) { // CraftBukkit - Add InteractionHand
        """);
        source.replace("LeadItem/bindPlayerMobs(Player, Level, BlockPos)/leashable", """
                for (java.util.Iterator<Leashable> iterator = list.iterator(); iterator.hasNext();) { // Paper - use iterator to remove
                    Leashable leashable = iterator.next(); // Paper - use iterator to remove
        """);
        source.insert("before LeadItem/bindPlayerMobs(Player, Level, BlockPos)/call playPlacementSound", """
                        // CraftBukkit start - fire HangingPlaceEvent
                        org.bukkit.inventory.EquipmentSlot hand = org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(interactionHand);
                        org.bukkit.event.hanging.HangingPlaceEvent event = new org.bukkit.event.hanging.HangingPlaceEvent((org.bukkit.entity.Hanging) leashFenceKnotEntity.getBukkitEntity(), player != null ? (org.bukkit.entity.Player) player.getBukkitEntity() : null, org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), org.bukkit.block.BlockFace.SELF, hand);
                        level.getCraftServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            leashFenceKnotEntity.discard(null); // CraftBukkit - add Bukkit remove cause
                            return InteractionResult.PASS;
                        }
                        // CraftBukkit end
        """);
        source.insert("before LeadItem/bindPlayerMobs(Player, Level, BlockPos)/use leashable", """
                    // CraftBukkit start
                    if (leashable instanceof Entity leashed) {
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerLeashEntityEvent(leashed, leashFenceKnotEntity, player, interactionHand).isCancelled()) {
                            iterator.remove();
                            continue;
                        }
                    }
                    // CraftBukkit end

        """);
        source.insert("before LeadItem/bindPlayerMobs(Player, Level, BlockPos)/access PASS", """
                    // CraftBukkit start - remove leash if we do not leash any entity because of the cancelled event
                    if (leashFenceKnotEntity != null) {
                        leashFenceKnotEntity.discard(null);
                    }
                    // CraftBukkit end
        """);
        source.insert("before LeadItem/leashableInArea(Level, BlockPos, Predicate<Leashable>)", """
            // CraftBukkit start
            public static InteractionResult bindPlayerMobs(Player player, Level world, BlockPos pos) {
                return LeadItem.bindPlayerMobs(player, world, pos, net.minecraft.world.InteractionHand.MAIN_HAND);
            }
            // CraftBukkit end

        """);
    }
}
