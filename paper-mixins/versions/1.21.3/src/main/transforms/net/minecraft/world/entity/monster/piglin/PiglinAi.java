package io.papermc.paper.transforms.net.minecraft.world.entity.monster.piglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PiglinAi implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PiglinAi/pickUpItem(ServerLevel, Piglin, ItemEntity)/call is", """
                // Paper start - EntityPickupItemEvent fixes; fix event firing twice
                if (itemEntity.getItem().is(Items.GOLD_NUGGET)/* && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(piglin, itemEntity, 0, false).isCancelled()*/) { // Paper
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(piglin, itemEntity, 0, false).isCancelled()) return;
                    piglin.onItemPickup(itemEntity); // Paper - moved from Piglin#pickUpItem - call prior to item entity modification
                    // Paper end
        """);
        source.insert("after PiglinAi/pickUpItem(ServerLevel, Piglin, ItemEntity)/minus", """
                    piglin.onItemPickup(itemEntity); // Paper - EntityPickupItemEvent fixes; moved from Piglin#pickUpItem - call prior to item entity modification
        """);
        source.replace("PiglinAi/pickUpItem(ServerLevel, Piglin, ItemEntity)/flag", """
                    boolean flag = !piglin.equipItemIfPossible(world, itemstack, null).equals(ItemStack.EMPTY); // CraftBukkit // Paper - pass null item entity to prevent duplicate pickup item event call - called above.
        """);
        source.insert("before PiglinAi/holdInOffhand(ServerLevel, Piglin, ItemStack)/use world", """
                    piglin.forceDrops = true; // Paper - Add missing forceDrop toggles
        """);
        source.insert("after PiglinAi/holdInOffhand(ServerLevel, Piglin, ItemStack)/use world", """
                    piglin.forceDrops = false; // Paper - Add missing forceDrop toggles
        """);
        source.insert("before PiglinAi/cancelAdmiring(ServerLevel, Piglin)/use world", """
                    piglin.forceDrops = true; // Paper - Add missing forceDrop toggles
        """);
        source.insert("before PiglinAi/cancelAdmiring(ServerLevel, Piglin)/access EMPTY", """
                    piglin.forceDrops = false; // Paper - Add missing forceDrop toggles
        """);
        source.replace("PiglinAi/wantsToPickup(Piglin, ItemStack)/use flag", """
                    return stack.is(Items.GOLD_NUGGET) ? flag : (PiglinAi.isFood(stack) ? !PiglinAi.hasEatenRecently(piglin) && flag : (!PiglinAi.isLovedItem(stack, piglin) ? piglin.canReplaceCurrentItem(stack) : PiglinAi.isNotHoldingLovedItemInOffHand(piglin) && flag)); // Paper - upstream missed isLovedItem check
        """);
        source.insert("head PiglinAi/angerNearbyPiglins(ServerLevel, Player, boolean)", """
                if (!player.level().paperConfig().entities.behavior.piglinsGuardChests) return; // Paper - Config option for Piglins guarding chests
        """);
    }
}
