package io.papermc.paper.transforms.net.minecraft.world.entity.monster.piglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PiglinAi implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PiglinAi/pickUpItem(ServerLevel, Piglin, ItemEntity)/call is", """
                if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(body, itemEntity, itemEntity.getItem().is(Items.GOLD_NUGGET) ? 0 : itemEntity.getItem().getCount() - 1).isCancelled()) return; // Paper
                body.onItemPickup(itemEntity); // Paper - moved from Piglin#pickUpItem - call prior to item entity modification
        """);
        source.replace("PiglinAi/pickUpItem(ServerLevel, Piglin, ItemEntity)/call discard", """
                    itemEntity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("PiglinAi/pickUpItem(ServerLevel, Piglin, ItemEntity)/call isLovedItem", """
                if (isLovedItem(taken, body)) { // CraftBukkit - Changes to allow for custom payment in bartering
        """);
        source.replace("PiglinAi/removeOneItemFromItemEntity(ItemEntity)/call discard", """
                    itemEntity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("PiglinAi/stopHoldingOffHandItem(ServerLevel, Piglin, boolean)/call isBarterCurrency", """
                    boolean barterCurrency = isBarterCurrency(itemStack, body); // CraftBukkit - Changes to allow custom payment for bartering
        """);
        source.replace("PiglinAi/stopHoldingOffHandItem(ServerLevel, Piglin, boolean)/call getBarterResponseItems", """
                        // CraftBukkit start
                        org.bukkit.event.entity.PiglinBarterEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPiglinBarterEvent(body, getBarterResponseItems(body), itemStack);
                        if (!event.isCancelled()) {
                            throwItems(body, event.getOutcome().stream().map(org.bukkit.craftbukkit.inventory.CraftItemStack::asNMSCopy).collect(java.util.stream.Collectors.toList()));
                        }
                        // CraftBukkit end
        """);
        source.replace("PiglinAi/stopHoldingOffHandItem(ServerLevel, Piglin, boolean)/call isLovedItem", """
                        if (isLovedItem(mainHandItem, body)) { // CraftBukkit - Changes to allow for custom payment in bartering
        """);
        source.replace("PiglinAi/wantsToPickup(Piglin, ItemStack)/call isBarterCurrency", "        } else if (isBarterCurrency(itemStack, body)) { // CraftBukkit\n");
        source.replace("PiglinAi/wantsToPickup(Piglin, ItemStack)/call isLovedItem", """
                        return !isLovedItem(itemStack, body) ? body.canReplaceCurrentItem(itemStack) : isNotHoldingLovedItemInOffHand(body) && hasSpace; // Paper - upstream missed isLovedItem check
        """);
        source.insert("before PiglinAi/isLovedItem(ItemStack)", """
            // CraftBukkit start - Added method to allow checking for custom payment items
            protected static boolean isLovedItem(final ItemStack itemStack, final Piglin body) {
                return PiglinAi.isLovedItem(itemStack) || (body.interestItems.contains(itemStack.getItem()) || body.allowedBarterItems.contains(itemStack.getItem()));
            }
            // CraftBukkit end
        """);
        source.insert("before PiglinAi/angerNearbyPiglins(ServerLevel, Player, boolean)/call level", """
                if (!player.level().paperConfig().entities.behavior.piglinsGuardChests) return; // Paper - Config option for Piglins guarding chests
        """);
        source.replace("PiglinAi/canAdmire(Piglin, ItemStack)/call isAdult", """
                return !isAdmiringDisabled(body) && !isAdmiringItem(body) && body.isAdult() && isBarterCurrency(playerHeldItemStack, body); // CraftBukkit
        """);
        source.insert("before PiglinAi/isBarterCurrency(ItemStack)", """
            // CraftBukkit start - Changes to allow custom payment for bartering
            private static boolean isBarterCurrency(final ItemStack itemStack, final Piglin body) {
                return PiglinAi.isBarterCurrency(itemStack) || body.allowedBarterItems.contains(itemStack.getItem());
            }
            // CraftBukkit end
        """);
        source.replace("PiglinAi/isNotHoldingLovedItemInOffHand(Piglin)/call isEmpty", """
                return body.getOffhandItem().isEmpty() || !isLovedItem(body.getOffhandItem(), body); // CraftBukkit - Changes to allow custom payment for bartering
        """);
    }
}
