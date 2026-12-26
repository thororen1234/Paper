package io.papermc.paper.transforms.net.minecraft.world.entity.monster.piglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PiglinAi implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PiglinAi/pickUpItem(Piglin, ItemEntity)/call is", """
                // Paper start - EntityPickupItemEvent fixes; fix event firing twice
                if (drop.getItem().is(Items.GOLD_NUGGET) /* && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(piglin, drop, 0, false).isCancelled() */) {
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(piglin, drop, 0, false).isCancelled()) return;
                    piglin.onItemPickup(drop); // Paper - moved from Piglin#pickUpItem - call prior to item entity modification
                    // Paper end - EntityPickupItemEvent fixes
        """);
        source.insert("after PiglinAi/pickUpItem(Piglin, ItemEntity)/minus", """
                    piglin.onItemPickup(drop); // Paper - EntityPickupItemEvent fixes; moved from Piglin#pickUpItem - call prior to item entity modification
        """);
        //? if >= 1.21.1 {
        source.replace("PiglinAi/pickUpItem(Piglin, ItemEntity)/flag", """
                    boolean flag = !piglin.equipItemIfPossible(itemstack, null).equals(ItemStack.EMPTY); // CraftBukkit // Paper - pass null item entity to prevent duplicate pickup item event call - called above.
        """);
        //?}
        source.insert("after PiglinAi/holdInOffhand(Piglin, ItemStack)/parenthesized", """
                    piglin.forceDrops = true; // Paper - Add missing forceDrop toggles
        """);
        source.insert("after PiglinAi/holdInOffhand(Piglin, ItemStack)/call getItemInHand", """
                    piglin.forceDrops = false; // Paper - Add missing forceDrop toggles
        """);
        source.insert("after PiglinAi/cancelAdmiring(Piglin)/call isEmpty", """
                    piglin.forceDrops = true; // Paper - Add missing forceDrop toggles
        """);
        source.insert("before PiglinAi/cancelAdmiring(Piglin)/call setItemInHand", """
                    piglin.forceDrops = false; // Paper - Add missing forceDrop toggles
        """);
        source.replace("PiglinAi/wantsToPickup(Piglin, ItemStack)/call isFood", """
                    return stack.is(Items.GOLD_NUGGET) ? flag : (PiglinAi.isFood(stack) ? !PiglinAi.hasEatenRecently(piglin) && flag : (!PiglinAi.isLovedItem(stack, piglin) ? piglin.canReplaceCurrentItem(stack) : PiglinAi.isNotHoldingLovedItemInOffHand(piglin) && flag)); // Paper - upstream missed isLovedItem check
        """);
        source.insert("head PiglinAi/angerNearbyPiglins(Player, boolean)", """
                if (!player.level().paperConfig().entities.behavior.piglinsGuardChests) return; // Paper - Config option for Piglins guarding chests
        """);
    }
}
