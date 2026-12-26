package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle.boat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractChestBoat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AbstractChestBoat/remove(Entity.RemovalReason)/reason", """
            public void remove(final Entity.RemovalReason reason, org.bukkit.event.entity.EntityRemoveEvent.@Nullable Cause cause) { // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("AbstractChestBoat/remove(Entity.RemovalReason)/call remove", "        super.remove(reason, cause); // CraftBukkit - add Bukkit remove cause\n");
        source.replace("before AbstractChestBoat/openCustomInventoryScreen(Player)/call openMenu", "after AbstractChestBoat/openCustomInventoryScreen(Player)/call level", """
                // Paper - fix inventory open cancel - moved into below if
                if (player.level() instanceof ServerLevel level && player.openMenu(this).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        source.replace("AbstractChestBoat/createMenu(int, Inventory, Player)/call isSpectator", """
                if (this.lootTable != null && player.isSpectator()) { // Paper - LootTable API (TODO spectators can open chests that aren't ready to be re-generated but this doesn't support that)
        """);
        source.insert("after AbstractChestBoat/stopOpen(ContainerUser)", """

            // Paper start - LootTable API
            final com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData = new com.destroystokyo.paper.loottable.PaperLootableInventoryData();

            @Override
            public com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData() {
                return this.lootableData;
            }
            // Paper end - LootTable API
            // CraftBukkit start
            public java.util.List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();
            private int maxStack = MAX_STACK;

            @Override
            public java.util.List<net.minecraft.world.item.ItemStack> getContents() {
                return this.itemStacks;
            }

            @Override
            public void onOpen(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.add(player);
            }

            @Override
            public void onClose(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.remove(player);
            }

            @Override
            public java.util.List<org.bukkit.entity.HumanEntity> getViewers() {
                return this.transaction;
            }

            @Override
            public org.bukkit.inventory.@Nullable InventoryHolder getOwner() {
                org.bukkit.entity.Entity entity = this.getBukkitEntity();
                return entity instanceof final org.bukkit.inventory.InventoryHolder inventoryHolder ? inventoryHolder : null;
            }

            @Override
            public int getMaxStackSize() {
                return this.maxStack;
            }

            @Override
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
