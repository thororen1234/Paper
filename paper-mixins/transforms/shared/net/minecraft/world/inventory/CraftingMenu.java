package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CraftingMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CraftingMenu/placingRecipe", "    private org.bukkit.craftbukkit.inventory.@Nullable CraftInventoryView view = null; // CraftBukkit\n");
        source.replace("CraftingMenu/<init>(int, Inventory, ContainerLevelAccess)/call super", """
                super(MenuType.CRAFTING, containerId, 3, 3, inventory); // CraftBukkit - pass player
        """);
        source.replace("CraftingMenu/slotChangedCraftingGrid(AbstractContainerMenu, ServerLevel, Player, CraftingContainer, ResultContainer, RecipeHolder<CraftingRecipe>)/recipeHint", """
                @Nullable RecipeHolder<CraftingRecipe> recipeHint // Paper - Perf: Improve mass crafting; check last recipe used first
        """);
        source.insert("before CraftingMenu/slotChangedCraftingGrid(AbstractContainerMenu, ServerLevel, Player, CraftingContainer, ResultContainer, RecipeHolder<CraftingRecipe>)/call getServer", """
                // Paper start - Perf: Improve mass crafting; check last recipe used first
                /*
                When the server crafts all available items in CraftingMenu or InventoryMenu the game
                checks either 4 or 9 times for each individual craft for a matching recipe for that container.
                This check can be expensive if 64 total crafts are being performed with the recipe matching logic
                being run 64 * 9 + 64 times. A breakdown of those times is below. This caches the last matching
                recipe so that it is checked first and only if it doesn't match does the rest of the matching logic run.

                Shift-click crafts are processed one at a time, so shift clicking on an item in the result of a iron block craft
                where all the 9 inputs are full stacks of iron will run 64 iron block crafts. For each of those crafts, the
                'remaining' blocks are calculated. This is due to recipes that have leftover items like buckets. This is done
                for each craft, and done once to get the full 9 leftover items which are usually air. Then 1 item is removed
                from each of the 9 inputs and each time that happens, logic is triggered to update the result itemstack. So
                for each craft, that logic is run 9 times (hence the 64 * 9). The + 64 is from the 64 checks for remaining items.

                After this change, the full iteration over all recipes checking for a match should run once for a full craft to find the
                initial recipe match. Then that recipe will be checked first for all future recipe match checks.

                See also: ResultSlot class
                 */
                if (recipeHint == null) {
                    recipeHint = container.getCurrentRecipe();
                }
                // Paper end - Perf: Improve mass crafting; check last recipe used first
        """);
        source.insert("before CraftingMenu/slotChangedCraftingGrid(AbstractContainerMenu, ServerLevel, Player, CraftingContainer, ResultContainer, RecipeHolder<CraftingRecipe>)/call isPresent", """
                container.setCurrentRecipe(maybeRecipe.orElse(null)); // CraftBukkit
        """);
        source.insert("after CraftingMenu/slotChangedCraftingGrid(AbstractContainerMenu, ServerLevel, Player, CraftingContainer, ResultContainer, RecipeHolder<CraftingRecipe>)/if [1/3]", """
                result = org.bukkit.craftbukkit.event.CraftEventFactory.callPreCraftEvent(container, resultSlots, result, menu.getBukkitView(), maybeRecipe.map(RecipeHolder::value).orElse(null) instanceof net.minecraft.world.item.crafting.RepairItemRecipe); // CraftBukkit
        """);
        source.insert("before CraftingMenu/stillValid(Player)/call stillValid", "        if (!this.checkReachable) return true; // CraftBukkit\n");
        source.insert("after CraftingMenu/owner()", """

            // CraftBukkit start
            @Override
            public org.bukkit.craftbukkit.inventory.CraftInventoryView getBukkitView() {
                if (this.view != null) {
                    return this.view;
                }

                org.bukkit.craftbukkit.inventory.CraftInventoryCrafting inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryCrafting(this.craftSlots, this.resultSlots);
                this.view = new org.bukkit.craftbukkit.inventory.CraftInventoryView(this.player.getBukkitEntity(), inventory, this);
                return this.view;
            }
            // CraftBukkit end
        """);
    }
}
