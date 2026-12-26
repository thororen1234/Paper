package io.papermc.paper.transforms.net.minecraft.world.entity.monster.piglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PiglinAi implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PiglinAi/pickUpItem(Piglin, ItemEntity)/call is", """
                // Paper start - fix event firing twice
                if (drop.getItem().is(Items.GOLD_NUGGET) /* && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(piglin, drop, 0, false).isCancelled() */) {
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(piglin, drop, 0, false).isCancelled()) return;
                    // Paper end
        """);
        source.insert("after PiglinAi/pickUpItem(Piglin, ItemEntity)/if [1/3]", """
                piglin.onItemPickup(drop); // Paper - moved from Piglin#pickUpItem
        """);
        source.insert("after PiglinAi/holdInOffhand(Piglin, ItemStack)/parenthesized", """
                    piglin.forceDrops = true; // Paper
        """);
        source.insert("after PiglinAi/holdInOffhand(Piglin, ItemStack)/call getItemInHand", """
                    piglin.forceDrops = false; // Paper
        """);
        source.insert("after PiglinAi/cancelAdmiring(Piglin)/call isEmpty", """
                    piglin.forceDrops = true; // Paper
        """);
        source.insert("before PiglinAi/cancelAdmiring(Piglin)/call setItemInHand", """
                    piglin.forceDrops = false; // Paper
        """);
        source.replace("PiglinAi/wantsToPickup(Piglin, ItemStack)/call isFood", """
                    return stack.is(Items.GOLD_NUGGET) ? flag : (PiglinAi.isFood(stack) ? !PiglinAi.hasEatenRecently(piglin) && flag : (!PiglinAi.isLovedItem(stack, piglin) ? piglin.canReplaceCurrentItem(stack) : PiglinAi.isNotHoldingLovedItemInOffHand(piglin) && flag)); // Paper - upstream missed isLovedItem check
        """);
        source.insert("head PiglinAi/angerNearbyPiglins(Player, boolean)", """
                if (!player.level.paperConfig().entities.behavior.piglinsGuardChests) return; // Paper
        """);
    }
}
