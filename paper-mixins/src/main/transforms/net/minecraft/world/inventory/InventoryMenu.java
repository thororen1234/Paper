package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InventoryMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after InventoryMenu/owner", """
            private org.bukkit.craftbukkit.inventory.@org.jspecify.annotations.Nullable CraftInventoryView view = null; // CraftBukkit
        """);
        source.replace("InventoryMenu/<init>(Inventory, boolean, Player)/call super", """
                // CraftBukkit start
                super(null, 0, 2, 2, inventory); // CraftBukkit
                this.setTitle(net.minecraft.network.chat.Component.translatable("container.crafting")); // SPIGOT-4722: Allocate title for player inventory
                // CraftBukkit end
        """);
        source.insert("after InventoryMenu/owner()", """

            // CraftBukkit start
            @Override
            public org.bukkit.craftbukkit.inventory.CraftInventoryView getBukkitView() {
                if (this.view != null) {
                    return this.view;
                }

                org.bukkit.craftbukkit.inventory.CraftInventoryCrafting inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryCrafting(this.craftSlots, this.resultSlots);
                this.view = new org.bukkit.craftbukkit.inventory.CraftInventoryView(this.owner.getBukkitEntity(), inventory, this);
                return this.view;
            }

            @Override
            public void forceHeldSlot(final net.minecraft.world.InteractionHand hand) {
                // If ever needed, a config option for instead synchronizing the full inventory can be added here to call this.sendAllDataToRemote();
                // Otherwise, only resync the hand slot
                final int slot = hand == net.minecraft.world.InteractionHand.MAIN_HAND ? this.owner.getInventory().getSelectedSlot() : Inventory.SLOT_OFFHAND;
                this.forceSlot(this.owner.getInventory(), slot);
            }

            @Override
            public void forceHeldSlotAndArmor(final net.minecraft.world.InteractionHand hand) {
                this.forceHeldSlot(hand);

                final int size = net.minecraft.world.entity.player.Inventory.INVENTORY_SIZE;
                final net.minecraft.world.entity.player.Inventory inventory = this.owner.getInventory();
                this.forceSlot(inventory, net.minecraft.world.entity.EquipmentSlot.FEET.getIndex(size));
                this.forceSlot(inventory, net.minecraft.world.entity.EquipmentSlot.LEGS.getIndex(size));
                this.forceSlot(inventory, net.minecraft.world.entity.EquipmentSlot.CHEST.getIndex(size));
                this.forceSlot(inventory, net.minecraft.world.entity.EquipmentSlot.HEAD.getIndex(size));
            }

            // CraftBukkit end

            // Paper start - utility methods for synchronizing slots usually not synchronized by the container menus
            public void broadcastNonContainerSlotChanges() {
                for (int i = RESULT_SLOT; i < ARMOR_SLOT_END; i++) {
                    this.broadcastSlotChange(i);
                }
                this.broadcastSlotChange(SHIELD_SLOT);
            }

            private void broadcastSlotChange(int slot) {
                ItemStack item = this.slots.get(slot).getItem();
                java.util.function.Supplier<net.minecraft.world.item.ItemStack> supplier = com.google.common.base.Suppliers.memoize(item::copy);
                this.triggerSlotListeners(slot, item, supplier);
                this.synchronizeSlotToRemote(slot, item, supplier);
            }
            // Paper end - utility methods for synchronizing slots usually not synchronized by the container menus
        """);
    }
}
