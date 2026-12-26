package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractCraftingMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AbstractCraftingMenu/craftSlots", """
            public final TransientCraftingContainer craftSlots; // CraftBukkit
        """);
        source.replace("before AbstractCraftingMenu/<init>(MenuType<?>, int, int, int)", "after AbstractCraftingMenu/<init>(MenuType<?>, int, int, int)/width", """
            public AbstractCraftingMenu(MenuType<?> menuType, int containerId, int width, int height, Inventory playerInventory) { // CraftBukkit
        """);
        source.replace("before AbstractCraftingMenu/<init>(MenuType<?>, int, int, int)/access craftSlots", "tail AbstractCraftingMenu/<init>(MenuType<?>, int, int, int)", """
                // CraftBukkit start
                this.craftSlots = new TransientCraftingContainer(this, width, height, playerInventory.player); // CraftBukkit - pass player
                this.craftSlots.resultInventory = this.resultSlots; // CraftBukkit - let InventoryCrafting know about its result slot
                // CraftBukkit end
        """);
    }
}
