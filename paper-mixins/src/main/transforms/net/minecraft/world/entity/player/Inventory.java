package io.papermc.paper.transforms.net.minecraft.world.entity.player;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Inventory implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Inventory/timesChanged", """
            // Paper start - add fields and methods
            public static final EquipmentSlot[] EQUIPMENT_SLOTS_SORTED_BY_INDEX = EQUIPMENT_SLOT_MAPPING.int2ObjectEntrySet()
                .stream()
                .sorted(java.util.Comparator.comparingInt(it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry::getIntKey))
                .map(java.util.Map.Entry::getValue).toArray(EquipmentSlot[]::new);
            public java.util.List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();
            private int maxStack = MAX_STACK;

            @Override
            public java.util.List<ItemStack> getContents() {
                java.util.List<ItemStack> combined = new java.util.ArrayList<>(this.items.size() + EQUIPMENT_SLOT_MAPPING.size());
                combined.addAll(this.items);
                for (EquipmentSlot equipmentSlot : EQUIPMENT_SLOTS_SORTED_BY_INDEX) {
                    ItemStack itemStack = this.equipment.get(equipmentSlot);
                    combined.add(itemStack); // Include empty items
                };
                return combined;
            }

            public java.util.List<ItemStack> getArmorContents() {
                java.util.List<ItemStack> items = new java.util.ArrayList<>(4);
                for (EquipmentSlot equipmentSlot : EQUIPMENT_SLOTS_SORTED_BY_INDEX) {
                    if (equipmentSlot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                        items.add(this.equipment.get(equipmentSlot));
                    }
                }
                return items;
            }

            public java.util.List<ItemStack> getExtraContent() {
                java.util.List<ItemStack> items = new java.util.ArrayList<>();
                for (EquipmentSlot equipmentSlot : EQUIPMENT_SLOTS_SORTED_BY_INDEX) {
                    if (equipmentSlot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) { // Non humanoid armor is considered extra
                        items.add(this.equipment.get(equipmentSlot));
                    }
                }
                return items;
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
            public org.bukkit.inventory.InventoryHolder getOwner() {
                return this.player.getBukkitEntity();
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
                return this.player.getBukkitEntity().getLocation();
            }
            // Paper end - add fields and methods
        """);
        source.replace("Inventory/hasRemainingSpaceForItem(ItemStack, ItemStack)/call isSameItemSameComponents", "");
        source.replace("Inventory/hasRemainingSpaceForItem(ItemStack, ItemStack)/call getCount", """
                    && slotItemStack.getCount() < this.getMaxStackSize(slotItemStack)
                    && ItemStack.isSameItemSameComponents(slotItemStack, newItemStack); // Paper - check if itemstack is stackable first
            }

            // CraftBukkit start - Watch method above! :D
            public int canHold(ItemStack itemStack) {
                int remains = itemStack.getCount();
                for (int slot = 0; slot < this.items.size(); ++slot) {
                    ItemStack itemInSlot = this.getItem(slot);
                    if (itemInSlot.isEmpty()) {
                        return itemStack.getCount();
                    }

                    if (this.hasRemainingSpaceForItem(itemInSlot, itemStack)) {
                        remains -= (itemInSlot.getMaxStackSize() < this.getMaxStackSize() ? itemInSlot.getMaxStackSize() : this.getMaxStackSize()) - itemInSlot.getCount();
                    }
                    if (remains <= 0) {
                        return itemStack.getCount();
                    }
                }

                ItemStack itemInOffhand = this.equipment.get(EquipmentSlot.OFFHAND);
                if (this.hasRemainingSpaceForItem(itemInOffhand, itemStack)) {
                    remains -= (itemInOffhand.getMaxStackSize() < this.getMaxStackSize() ? itemInOffhand.getMaxStackSize() : this.getMaxStackSize()) - itemInOffhand.getCount();
                }
                if (remains <= 0) {
                    return itemStack.getCount();
                }

                return itemStack.getCount() - remains;
        """);
        source.insert("after Inventory/hasRemainingSpaceForItem(ItemStack, ItemStack)", "    // CraftBukkit end\n");
        source.replace("before Inventory/addAndPickItem(ItemStack)", "after Inventory/addAndPickItem(ItemStack)/call setSelectedSlot", """
            // Paper start - Add PlayerPickItemEvent
            public void addAndPickItem(final ItemStack itemStack, final int targetSlot) {
                this.setSelectedSlot(targetSlot);
                // Paper end - Add PlayerPickItemEvent
        """);
        source.replace("before Inventory/pickSlot(int)", "after Inventory/pickSlot(int)/call setSelectedSlot", """
            // Paper start - Add PlayerPickItemEvent
            public void pickSlot(final int slot, final int targetSlot) {
                this.setSelectedSlot(targetSlot);
            // Paper end - Add PlayerPickItemEvent
        """);
        source.replace("Inventory/findSlotMatchingCraftingIngredient(Holder<Item>, ItemStack)/item", """
            public int findSlotMatchingCraftingIngredient(final io.papermc.paper.inventory.recipe.ItemOrExact item, final ItemStack existingItem) { // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("before Inventory/findSlotMatchingCraftingIngredient(Holder<Item>, ItemStack)/call is", "after Inventory/findSlotMatchingCraftingIngredient(Holder<Item>, ItemStack)/call isUsableForCrafting", """
                        && item.matches(inventoryItemStack) // Paper - Improve exact choice recipe ingredients
                        && (!(item instanceof io.papermc.paper.inventory.recipe.ItemOrExact.Item) || Inventory.isUsableForCrafting(inventoryItemStack)) // Paper - Improve exact choice recipe ingredients
        """);
    }
}
