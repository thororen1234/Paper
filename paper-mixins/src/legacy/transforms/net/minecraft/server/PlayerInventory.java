package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerInventory implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import java.util.List;
        import org.bukkit.Location;

        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        // CraftBukkit end
        """);
        source.insert("after PlayerInventory/f", """

            // CraftBukkit start - add fields and methods
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            private int maxStack = MAX_STACK;

            public ItemStack[] getContents() {
                ItemStack[] combined = new ItemStack[items.length + armor.length + extraSlots.length];
                System.arraycopy(items, 0, combined, 0, items.length);
                System.arraycopy(armor, 0, combined, items.length, armor.length);
                System.arraycopy(extraSlots, 0, combined, items.length + armor.length, extraSlots.length);
                return combined;
            }

            public ItemStack[] getArmorContents() {
                return this.armor;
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

            public org.bukkit.inventory.InventoryHolder getOwner() {
                return this.player.getBukkitEntity();
            }

            public void setMaxStackSize(int size) {
                maxStack = size;
            }

            @Override
            public Location getLocation() {
                return player.getBukkitEntity().getLocation();
            }
            // CraftBukkit end
        """);
        source.insert("after PlayerInventory/b(ItemStack, ItemStack)", """

            // CraftBukkit start - Watch method above! :D
            public int canHold(ItemStack itemstack) {
                int remains = itemstack.count;
                for (int i = 0; i < this.items.length; ++i) {
                    if (this.items[i] == null) return itemstack.count;

                    // Taken from firstPartial(ItemStack)
                    if (this.items[i] != null && this.items[i].getItem() == itemstack.getItem() && this.items[i].isStackable() && this.items[i].count < this.items[i].getMaxStackSize() && this.items[i].count < this.getMaxStackSize() && (!this.items[i].usesData() || this.items[i].getData() == itemstack.getData()) && ItemStack.equals(this.items[i], itemstack)) {
                        remains -= (this.items[i].getMaxStackSize() < this.getMaxStackSize() ? this.items[i].getMaxStackSize() : this.getMaxStackSize()) - this.items[i].count;
                    }
                    if (remains <= 0) return itemstack.count;
                }
                return itemstack.count - remains;
            }
            // CraftBukkit end
        """);
        source.replace("head PlayerInventory/getMaxStackSize()", "tail PlayerInventory/getMaxStackSize()", """
                return maxStack; // CraftBukkit
        """);
        source.insert("head PlayerInventory/getCarried()/block", """
                // CraftBukkit start
                if (this.carried != null && this.carried.count == 0) {
                    this.setCarried(null);
                }
                // CraftBukkit end
        """);
    }
}
