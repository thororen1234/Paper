package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerInventory implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PlayerInventory", """
        // CraftBukkit start
        import java.util.ArrayList;
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        // CraftBukkit end

        """);
        source.replace("PlayerInventory/f", """
            private final List<NonNullList<ItemStack>> f;List<NonNullList<ItemStack>> getComponents() { return f; } // Paper - OBFHELPER
        """);
        source.insert("after PlayerInventory/h", """

            // CraftBukkit start - add fields and methods
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            private int maxStack = MAX_STACK;

            public List<ItemStack> getContents() {
                List<ItemStack> combined = new ArrayList<ItemStack>(items.size() + armor.size() + extraSlots.size());
                for (List<net.minecraft.server.ItemStack> sub : this.f) {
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

            @Override
            public int getMaxStackSize() {
                return maxStack;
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
        source.insert("after PlayerInventory/b(ItemStack, ItemStack)",
        //? if >= 1.15.2 {
            """

            // CraftBukkit start - Watch method above! :D
            public int canHold(ItemStack itemstack) {
                int remains = itemstack.getCount();
                for (int i = 0; i < this.items.size(); ++i) {
                    ItemStack itemstack1 = this.getItem(i);
                    if (itemstack1.isEmpty()) return itemstack.getCount();

                    if (this.isSimilarAndNotFull(itemstack1, itemstack)) {
                        remains -= (itemstack1.getMaxStackSize() < this.getMaxStackSize() ? itemstack1.getMaxStackSize() : this.getMaxStackSize()) - itemstack1.getCount();
                    }
                    if (remains <= 0) return itemstack.getCount();
                }
                ItemStack offhandItemStack = this.getItem(this.items.size() + this.armor.size());
                if (this.isSimilarAndNotFull(offhandItemStack, itemstack)) {
                    remains -= (offhandItemStack.getMaxStackSize() < this.getMaxStackSize() ? offhandItemStack.getMaxStackSize() : this.getMaxStackSize()) - offhandItemStack.getCount();
                }
                if (remains <= 0) return itemstack.getCount();

                return itemstack.getCount() - remains;
            }
            // CraftBukkit end
        """);
        //?} else {
        /*    """

            // CraftBukkit start - Watch method above! :D
            public int canHold(ItemStack itemstack) {
                int remains = itemstack.getCount();
                for (int i = 0; i < this.items.size(); ++i) {
                    ItemStack itemstack1 = this.getItem(i);
                    if (itemstack1.isEmpty()) return itemstack.getCount();

                    if (this.a(itemstack1, itemstack)) { // PAIL rename isSimilarAndNotFull
                        remains -= (itemstack1.getMaxStackSize() < this.getMaxStackSize() ? itemstack1.getMaxStackSize() : this.getMaxStackSize()) - itemstack1.getCount();
                    }
                    if (remains <= 0) return itemstack.getCount();
                }
                ItemStack offhandItemStack = this.getItem(this.items.size() + this.armor.size());
                if (this.a(offhandItemStack, itemstack)) {
                    remains -= (offhandItemStack.getMaxStackSize() < this.getMaxStackSize() ? offhandItemStack.getMaxStackSize() : this.getMaxStackSize()) - offhandItemStack.getCount();
                }
                if (remains <= 0) return itemstack.getCount();

                return itemstack.getCount() - remains;
            }
            // CraftBukkit end
        """);
        *///?}
        source.insert("after PlayerInventory/a(float)/instance_of", """
                            int finalI = i; // CraftBukkit - decompile error
        """);
        //? if >= 1.15.2 {
        source.replace("PlayerInventory/a(float)/call a", """
                                entityhuman.broadcastItemBreak(EnumItemSlot.a(EnumItemSlot.Function.ARMOR, finalI)); // CraftBukkit - decompile error
        """);
        //?} else {
        /*source.replace("PlayerInventory/a(float)/call c", """
                                entityhuman.c(EnumItemSlot.a(EnumItemSlot.Function.ARMOR, finalI)); // CraftBukkit - decompile error
        """);
        *///?}
        source.insert("head PlayerInventory/getCarried()", """
                // CraftBukkit start
                if (this.carried.isEmpty()) {
                    this.setCarried(ItemStack.a);
                }
                // CraftBukkit end
        """);
    }
}
