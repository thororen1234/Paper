package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InventoryCraftResult implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.12.2 {
            "after use javax",
            //?} else {
            /*"after use java",
            *///?}
            """
        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.12.2 {
            "after InventoryCraftResult/b",
            //?} else {
            /*"after InventoryCraftResult/items",
            *///?}
            """

            // CraftBukkit start
            private int maxStack = MAX_STACK;

            public java.util.List<ItemStack> getContents() {
                return this.items;
            }

            public org.bukkit.inventory.InventoryHolder getOwner() {
                return null; // Result slots don't get an owner
            }

            // Don't need a transaction; the InventoryCrafting keeps track of it for us
            public void onOpen(CraftHumanEntity who) {}
            public void onClose(CraftHumanEntity who) {}
            public java.util.List<HumanEntity> getViewers() {
                return new java.util.ArrayList<HumanEntity>();
            }

            public void setMaxStackSize(int size) {
                maxStack = size;
            }

            @Override
            public Location getLocation() {
                return null;
            }
            // CraftBukkit end
        """);
        source.replace("head InventoryCraftResult/getMaxStackSize()", "tail InventoryCraftResult/getMaxStackSize()", """
                return maxStack; // CraftBukkit
        """);
    }
}
