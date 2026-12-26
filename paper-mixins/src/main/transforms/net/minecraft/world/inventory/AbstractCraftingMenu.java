package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractCraftingMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AbstractCraftingMenu/craftSlots", "    public final TransientCraftingContainer craftSlots; // CraftBukkit\n");
        source.replace("AbstractCraftingMenu/<init>(MenuType<?>, int, int, int)/width", """
            public AbstractCraftingMenu(final MenuType<?> menuType, final int containerId, final int width, final int height, Inventory playerInventory) { // CraftBukkit
        """);
        source.replace("AbstractCraftingMenu/<init>(MenuType<?>, int, int, int)/new TransientCraftingContainer", """
                // CraftBukkit start
                this.craftSlots = new TransientCraftingContainer(this, width, height, playerInventory.player);
                this.craftSlots.resultInventory = this.resultSlots; // let CraftingContainer know about its result slot
                // CraftBukkit end
        """);
    }
}
