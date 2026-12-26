package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractMinecartContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head AbstractMinecartContainer", "after AbstractMinecartContainer/itemStacks", """
            private NonNullList<ItemStack> itemStacks = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY); // CraftBukkit - SPIGOT-3513
        """);
        source.insert("after AbstractMinecartContainer/lootTableSeed", """
            private final com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData = new com.destroystokyo.paper.loottable.PaperLootableInventoryData(); // Paper - LootTable API
        """);
        source.insert("before AbstractMinecartContainer/remove(Entity.RemovalReason)/if", """
                // CraftBukkit start - add Bukkit remove cause
                this.remove(reason, null);
            }

            @Override
            public void remove(Entity.RemovalReason reason, org.bukkit.event.entity.EntityRemoveEvent.Cause cause) {
                // CraftBukkit end  - add Bukkit remove cause
        """);
        source.replace("before AbstractMinecartContainer/remove(Entity.RemovalReason)/use super", "tail AbstractMinecartContainer/remove(Entity.RemovalReason)", """
                super.remove(reason, cause); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("tail AbstractMinecartContainer", """

            // Paper start - LootTable API
            @Override
            public com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData() {
                return this.lootableData;
            }
            // Paper end - LootTable API

            // CraftBukkit start
            public java.util.List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();
            private int maxStack = MAX_STACK;

            public java.util.List<net.minecraft.world.item.ItemStack> getContents() {
                return this.itemStacks;
            }

            public void onOpen(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.add(player);
            }

            public void onClose(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.remove(player);
            }

            public java.util.List<org.bukkit.entity.HumanEntity> getViewers() {
                return this.transaction;
            }

            public org.bukkit.inventory.InventoryHolder getOwner() {
                return this.getBukkitEntity() instanceof final org.bukkit.inventory.InventoryHolder inventoryHolder ? inventoryHolder : null;
            }

            @Override
            public int getMaxStackSize() {
                return this.maxStack;
            }

            public void setMaxStackSize(int size) {
                this.maxStack = size;
            }

            @Override
            public org.bukkit.Location getLocation() {
                return this.getBukkitEntity().getLocation();
            }
            // CraftBukkit end
        """);
    }
}
