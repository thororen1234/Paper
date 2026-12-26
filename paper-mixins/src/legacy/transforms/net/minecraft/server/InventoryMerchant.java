package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InventoryMerchant implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import java.util.List;
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.craftbukkit.entity.CraftVillager;
        import org.bukkit.entity.HumanEntity;
        // CraftBukkit end
        """);
        source.insert("after InventoryMerchant/selectedIndex", """

            // CraftBukkit start - add fields and methods
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            private int maxStack = MAX_STACK;

            public ItemStack[] getContents() {
                return this.itemsInSlots;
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

            public void setMaxStackSize(int i) {
                maxStack = i;
            }

            public org.bukkit.inventory.InventoryHolder getOwner() {
                return (CraftVillager) ((EntityVillager) this.merchant).getBukkitEntity();
            }

            @Override
            public Location getLocation() {
                return ((EntityVillager) this.merchant).getBukkitEntity().getLocation();
            }
            // CraftBukkit end
        """);
        source.replace("head InventoryMerchant/getMaxStackSize()", "tail InventoryMerchant/getMaxStackSize()", """
                return maxStack; // CraftBukkit
        """);
    }
}
