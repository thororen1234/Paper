package io.papermc.paper.transforms.net.minecraft.world.entity.player;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Inventory implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Inventory/<init>(Player)", """
            // CraftBukkit start - add fields and methods
            public List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();
            private int maxStack = MAX_STACK;

            public List<ItemStack> getContents() {
                List<ItemStack> combined = new java.util.ArrayList<>(this.items.size() + this.armor.size() + this.offhand.size());
                for (List<ItemStack> sub : this.compartments) {
                    combined.addAll(sub);
                }

                return combined;
            }

            public List<ItemStack> getArmorContents() {
                return this.armor;
            }

            public void onOpen(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.add(player);
            }

            public void onClose(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.remove(player);
            }

            public List<org.bukkit.entity.HumanEntity> getViewers() {
                return this.transaction;
            }

            public org.bukkit.inventory.InventoryHolder getOwner() {
                return this.player.getBukkitEntity();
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
                return this.player.getBukkitEntity().getLocation();
            }
            // CraftBukkit end

        """);
        source.replace("Inventory/hasRemainingSpaceForItem(ItemStack, ItemStack)/use origin", "");
        source.replace("before Inventory/hasRemainingSpaceForItem(ItemStack, ItemStack)/use this", "tail Inventory/hasRemainingSpaceForItem(ItemStack, ItemStack)", """
                    && destination.getCount() < this.getMaxStackSize(destination)
                    && ItemStack.isSameItemSameComponents(destination, origin); // Paper - check if itemstack is stackable first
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

                ItemStack itemInOffhand = this.getItem(this.items.size() + this.armor.size());
                if (this.hasRemainingSpaceForItem(itemInOffhand, itemStack)) {
                    remains -= (itemInOffhand.getMaxStackSize() < this.getMaxStackSize() ? itemInOffhand.getMaxStackSize() : this.getMaxStackSize()) - itemInOffhand.getCount();
                }
                if (remains <= 0) {
                    return itemStack.getCount();
                }

                return itemStack.getCount() - remains;
        """);
        source.insert("after Inventory/hasRemainingSpaceForItem(ItemStack, ItemStack)", """
            // CraftBukkit end
        """);
        source.replace("before Inventory/addAndPickItem(ItemStack)", "after Inventory/addAndPickItem(ItemStack)/stack", """
            // Paper start - Add PlayerPickItemEvent
            public void addAndPickItem(ItemStack stack, final int targetSlot) {
                this.selected = targetSlot;
                // Paper end - Add PlayerPickItemEvent
        """);
        source.replace("before Inventory/pickSlot(int)", "after Inventory/pickSlot(int)/index", """
            // Paper start - Add PlayerPickItemEvent
            public void pickSlot(int index, final int targetSlot) {
                this.selected = targetSlot;
                // Paper end - Add PlayerPickItemEvent
        """);
        source.replace("before Inventory/findSlotMatchingCraftingIngredient(Holder<Item>, ItemStack)", "after Inventory/findSlotMatchingCraftingIngredient(Holder<Item>, ItemStack)/item", """
            public int findSlotMatchingCraftingIngredient(io.papermc.paper.inventory.recipe.ItemOrExact item, ItemStack stack) { // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("before Inventory/findSlotMatchingCraftingIngredient(Holder<Item>, ItemStack)/call is", "after Inventory/findSlotMatchingCraftingIngredient(Holder<Item>, ItemStack)/use isUsableForCrafting", """
                        && item.matches(itemStack) // Paper - Improve exact choice recipe ingredients
                        && (!(item instanceof io.papermc.paper.inventory.recipe.ItemOrExact.Item) || Inventory.isUsableForCrafting(itemStack)) // Paper - Improve exact choice recipe ingredients
        """);
    }
}
