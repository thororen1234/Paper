package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerInventory implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import java.util.ArrayList;
        import java.util.List;
        import org.bukkit.Location;

        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        // CraftBukkit end
        """);
        source.insert("before PlayerInventory/<init>(EntityHuman)", """
            // CraftBukkit start - add fields and methods
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            private int maxStack = MAX_STACK;

            public List<ItemStack> getContents() {
                List<ItemStack> combined = new ArrayList<ItemStack>(items.size() + armor.size() + extraSlots.size());
                for (List<net.minecraft.server.ItemStack> sub : this.g) {
                    combined.addAll(sub);
                }

                return combined;
            }

            public List<ItemStack> getArmorContents() {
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
        source.replace("PlayerInventory/<init>(EntityHuman)/new_array", """
                this.g = (List) Arrays.asList(new NonNullList[] { this.items, this.armor, this.extraSlots}); // CraftBukkit - decompile error
        """);
        source.insert("after PlayerInventory/b(ItemStack, ItemStack)", """

            // CraftBukkit start - Watch method above! :D
            public int canHold(ItemStack itemstack) {
                int remains = itemstack.getCount();
                for (int i = 0; i < this.items.size(); ++i) {
                    ItemStack itemstack1 = this.getItem(i);
                    if (itemstack1.isEmpty()) return itemstack.getCount();

                    // Taken from firstPartial(ItemStack)
                    if (!itemstack1.isEmpty() && itemstack1.getItem() == itemstack.getItem() && itemstack1.isStackable() && itemstack1.getCount() < itemstack1.getMaxStackSize() && itemstack1.getCount() < this.getMaxStackSize() && (!itemstack1.usesData() || itemstack1.getData() == itemstack.getData()) && ItemStack.equals(itemstack1, itemstack)) {
                        remains -= (itemstack1.getMaxStackSize() < this.getMaxStackSize() ? itemstack1.getMaxStackSize() : this.getMaxStackSize()) - itemstack1.getCount();
                    }
                    if (remains <= 0) return itemstack.getCount();
                }
                return itemstack.getCount() - remains;
            }
            // CraftBukkit end
        """);
        source.replace("head PlayerInventory/getMaxStackSize()", "tail PlayerInventory/getMaxStackSize()", """
                return maxStack; // CraftBukkit
        """);
        source.insert("head PlayerInventory/getCarried()", """
                // CraftBukkit start
                if (this.carried.isEmpty()) {
                    this.setCarried(ItemStack.a);
                }
                // CraftBukkit end
        """);
    }
}
