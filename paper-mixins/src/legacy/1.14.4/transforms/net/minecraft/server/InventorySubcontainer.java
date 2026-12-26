package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InventorySubcontainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before InventorySubcontainer", """
        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        // CraftBukkit end

        """);
        source.insert("before InventorySubcontainer/<init>(int)", """
            // CraftBukkit start - add fields and methods
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            private int maxStack = MAX_STACK;
            protected org.bukkit.inventory.InventoryHolder bukkitOwner;

            public List<ItemStack> getContents() {
                return this.items;
            }

            public void onOpen(CraftHumanEntity who) {
                transaction.add(who);
            }

            public void onClose(CraftHumanEntity who) {
                transaction.remove(who);
            }

            public List<HumanEntity> getViewers() {
                return transaction;
            }

            @Override
            public int getMaxStackSize() {
                return maxStack;
            }

            public void setMaxStackSize(int i) {
                maxStack = i;
            }

            public org.bukkit.inventory.InventoryHolder getOwner() {
                return bukkitOwner;
            }

            @Override
            public Location getLocation() {
                return null;
            }

        """);
        source.insert("head InventorySubcontainer/<init>(int)", """
                this(i, null);
            }

            public InventorySubcontainer(int i, org.bukkit.inventory.InventoryHolder owner) {
                this.bukkitOwner = owner;
                // CraftBukkit end
        """);
    }
}
