package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CraftingManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CraftingManager", """
        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit

        """);
        source.insert("after CraftingManager/recipes", """
            // CraftBukkit start
            public IRecipe lastRecipe;
            public org.bukkit.inventory.InventoryView lastCraftView;
            // CraftBukkit end
        """);
        source.replace("before CraftingManager/<init>()/call sort", "head CraftingManager/<init>()/anonymous", """
                sort();
            }

            // CraftBukkit start
            public void sort() {
               Collections.sort(this.recipes, new Comparator() {
        """);
        source.insert("after CraftingManager/craft(InventoryCrafting, World)/call hasNext", """
                        inventorycrafting.currentRecipe = null; // CraftBukkit - Clear recipe when no recipe is found
        """);
        source.replace("before CraftingManager/craft(InventoryCrafting, World)/call craftItem", "tail CraftingManager/craft(InventoryCrafting, World)", """
                // CraftBukkit start - INVENTORY_PRE_CRAFT event
                inventorycrafting.currentRecipe = irecipe;
                ItemStack result = irecipe.craftItem(inventorycrafting);
                return CraftEventFactory.callPreCraftEvent(inventorycrafting, result, lastCraftView, false);
                // CraftBukkit end
        """);
    }
}
