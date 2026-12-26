package io.papermc.paper.transforms.net.minecraft.world;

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

            // Paper start
            public void setContents(List<ItemStack> items) {
                this.items.clear();
                for(int i = 0; i < items.size(); i++) {
                    this.items.set(i, items.get(i));
                }
                this.update();
            }
            // Paper end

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

            public InventorySubcontainer(InventorySubcontainer original) {
                this(original.a);
                for (int slot = 0; slot < original.a; slot++) {
                    this.items.set(slot, original.items.get(slot).cloneItemStack());
                }
            }

        """);
        source.insert("head InventorySubcontainer/<init>(int)", """
                this(i, null);
            }

            public InventorySubcontainer(int i, org.bukkit.inventory.InventoryHolder owner) {
                this.bukkitOwner = owner;
                // CraftBukkit end
        """);
        source.insert("before InventorySubcontainer/a(ItemStack)", """
            public ItemStack addItem(ItemStack itemstack) { return a(itemstack); } // Paper - OBFHELPER
        """);
    }
}
