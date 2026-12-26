package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ResultSlot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ResultSlot/onQuickCraft(ItemStack, int)/call checkTakeAchievements", """
                // Paper start - add ItemCraftedEvent
                if (!picked.isEmpty()) {
                    new io.papermc.paper.event.inventory.ItemCraftedEvent((org.bukkit.entity.Player) this.player.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(picked)).callEvent();
                }
                // Paper end - add ItemCraftedEvent
        """);
        source.replace("ResultSlot/getRemainingItems(CraftingInput, Level)/use RecipeType", """
                        .getRecipeFor(RecipeType.CRAFTING, input, serverLevel, this.craftSlots.getCurrentRecipe()) // Paper - Perf: Improve mass crafting; check last recipe used first
        """);
        source.replace("ResultSlot/getRemainingItems(CraftingInput, Level)/call copyAllInputItems", """
                        .orElseGet(() -> CraftingRecipe.defaultCraftingReminder(input)) // Paper - Fix #1822: Return default remainder when recipe is null
        """);
        source.insert("before ResultSlot/onTake(Player, ItemStack)/call checkTakeAchievements", """
                // Paper start - add ItemCraftedEvent
                if (!carried.isEmpty()) {
                    new io.papermc.paper.event.inventory.ItemCraftedEvent((org.bukkit.entity.Player) player.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(carried)).callEvent();
                }
                // Paper end - add ItemCraftedEvent
        """);
    }
}
