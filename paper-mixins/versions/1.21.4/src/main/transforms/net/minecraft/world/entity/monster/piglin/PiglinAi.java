package io.papermc.paper.transforms.net.minecraft.world.entity.monster.piglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PiglinAi implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Vec3", """
        // CraftBukkit start
        import java.util.stream.Collectors;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.entity.EntityRemoveEvent;
        import org.bukkit.event.entity.PiglinBarterEvent;
        // CraftBukkit end
        """);
        source.replace("PiglinAi/pickUpItem(ServerLevel, Piglin, ItemEntity)/call is", """
                // CraftBukkit start
                // Paper start - EntityPickupItemEvent fixes; fix event firing twice
                if (itemEntity.getItem().is(Items.GOLD_NUGGET)) { // Paper
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(piglin, itemEntity, 0, false).isCancelled()) return;
                    piglin.onItemPickup(itemEntity); // Paper - moved from Piglin#pickUpItem - call prior to item entity modification
                    // Paper end
        """);
        source.replace("before PiglinAi/pickUpItem(ServerLevel, Piglin, ItemEntity)/call discard", "before PiglinAi/pickUpItem(ServerLevel, Piglin, ItemEntity)/int_literal", """
                    itemEntity.discard(EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
                } else if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(piglin, itemEntity, itemEntity.getItem().getCount() - 1, false).isCancelled()) {
                    piglin.onItemPickup(itemEntity); // Paper - EntityPickupItemEvent fixes; moved from Piglin#pickUpItem - call prior to item entity modification
        """);
        source.insert("after PiglinAi/pickUpItem(ServerLevel, Piglin, ItemEntity)/use removeOneItemFromItemEntity", """
                } else {
                    return;
                    // CraftBukkit end
        """);
        source.replace("PiglinAi/pickUpItem(ServerLevel, Piglin, ItemEntity)/use isLovedItem", """
                if (isLovedItem(item, piglin)) { // CraftBukkit - Changes to allow for custom payment in bartering
        """);
        source.replace("PiglinAi/pickUpItem(ServerLevel, Piglin, ItemEntity)/flag", """
                    boolean flag = !piglin.equipItemIfPossible(level, item, null).equals(ItemStack.EMPTY); // CraftBukkit // Paper - pass null item entity to prevent duplicate pickup item event call - called above.
        """);
        source.insert("before PiglinAi/holdInOffhand(ServerLevel, Piglin, ItemStack)/use level", """
                    piglin.forceDrops = true; // Paper - Add missing forceDrop toggles
        """);
        source.insert("after PiglinAi/holdInOffhand(ServerLevel, Piglin, ItemStack)/use level", """
                    piglin.forceDrops = false; // Paper - Add missing forceDrop toggles
        """);
        source.replace("PiglinAi/removeOneItemFromItemEntity(ItemEntity)/call discard", """
                    itemEntity.discard(EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("PiglinAi/stopHoldingOffHandItem(ServerLevel, Piglin, boolean)/call isBarterCurrency", """
                    boolean isBarterCurrency = isBarterCurrency(itemInHand, piglin); // CraftBukkit - Changes to allow custom payment for bartering
        """);
        source.replace("PiglinAi/stopHoldingOffHandItem(ServerLevel, Piglin, boolean)/use getBarterResponseItems", """
                        // CraftBukkit start
                        PiglinBarterEvent event = CraftEventFactory.callPiglinBarterEvent(piglin, getBarterResponseItems(piglin), itemInHand);
                        if (!event.isCancelled()) {
                            throwItems(piglin, event.getOutcome().stream().map(CraftItemStack::asNMSCopy).collect(Collectors.toList()));
                        }
                        // CraftBukkit end
        """);
        source.replace("PiglinAi/stopHoldingOffHandItem(ServerLevel, Piglin, boolean)/use isLovedItem", """
                        if (isLovedItem(mainHandItem, piglin)) { // CraftBukkit - Changes to allow for custom payment in bartering
        """);
        source.insert("before PiglinAi/cancelAdmiring(ServerLevel, Piglin)/use level", """
                    piglin.forceDrops = true; // Paper - Add missing forceDrop toggles
        """);
        source.insert("before PiglinAi/cancelAdmiring(ServerLevel, Piglin)/access EMPTY", """
                    piglin.forceDrops = false; // Paper - Add missing forceDrop toggles
        """);
        source.replace("PiglinAi/wantsToPickup(Piglin, ItemStack)/use isBarterCurrency", """
                } else if (isBarterCurrency(stack, piglin)) { // CraftBukkit
        """);
        source.replace("PiglinAi/wantsToPickup(Piglin, ItemStack)/use isLovedItem", """
                        return !isLovedItem(stack, piglin) ? piglin.canReplaceCurrentItem(stack) : isNotHoldingLovedItemInOffHand(piglin) && canAddToInventory; // Paper - upstream missed isLovedItem check
        """);
        source.insert("before PiglinAi/isLovedItem(ItemStack)", """
            // CraftBukkit start - Added method to allow checking for custom payment items
            protected static boolean isLovedItem(ItemStack item, Piglin piglin) {
                return PiglinAi.isLovedItem(item) || (piglin.interestItems.contains(item.getItem()) || piglin.allowedBarterItems.contains(item.getItem()));
            }
            // CraftBukkit end
        """);
        source.insert("head PiglinAi/angerNearbyPiglins(ServerLevel, Player, boolean)", """
                if (!player.level().paperConfig().entities.behavior.piglinsGuardChests) return; // Paper - Config option for Piglins guarding chests
        """);
        source.replace("head PiglinAi/canAdmire(Piglin, ItemStack)", "tail PiglinAi/canAdmire(Piglin, ItemStack)", """
                return !isAdmiringDisabled(piglin) && !isAdmiringItem(piglin) && piglin.isAdult() && isBarterCurrency(stack, piglin); // CraftBukkit
        """);
        source.insert("before PiglinAi/isBarterCurrency(ItemStack)", """
            // CraftBukkit start - Changes to allow custom payment for bartering
            private static boolean isBarterCurrency(ItemStack item, Piglin piglin) {
                return PiglinAi.isBarterCurrency(item) || piglin.allowedBarterItems.contains(item.getItem());
            }
            // CraftBukkit end
        """);
        source.replace("head PiglinAi/isNotHoldingLovedItemInOffHand(Piglin)", "tail PiglinAi/isNotHoldingLovedItemInOffHand(Piglin)", """
                return piglin.getOffhandItem().isEmpty() || !isLovedItem(piglin.getOffhandItem(), piglin); // CraftBukkit - Changes to allow custom payment for bartering
        """);
    }
}
