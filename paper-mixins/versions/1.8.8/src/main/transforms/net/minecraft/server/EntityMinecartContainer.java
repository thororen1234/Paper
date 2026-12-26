package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityMinecartContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import java.util.List;

        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.inventory.InventoryHolder;
        // CraftBukkit end
        """);
        source.replace("before EntityMinecartContainer/items", "before EntityMinecartContainer/b", """
            private ItemStack[] items = new ItemStack[27]; // CraftBukkit - 36 -> 27
        """);
        source.insert("after EntityMinecartContainer/b", """

            // CraftBukkit start
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            private int maxStack = MAX_STACK;

            public ItemStack[] getContents() {
                return this.items;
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

            public InventoryHolder getOwner() {
                org.bukkit.entity.Entity cart = getBukkitEntity();
                if(cart instanceof InventoryHolder) return (InventoryHolder) cart;
                return null;
            }

            public void setMaxStackSize(int size) {
                maxStack = size;
            }
            // CraftBukkit end
        """);
        source.replace("head EntityMinecartContainer/getMaxStackSize()", "tail EntityMinecartContainer/getMaxStackSize()", """
                return maxStack; // CraftBukkit
        """);
        source.insert("head EntityMinecartContainer/c(int)", """
                // Spigot Start
                for ( HumanEntity human : new java.util.ArrayList<HumanEntity>( transaction ) )
                {
                    human.closeInventory();
                }
                // Spigot End
        """);
    }
}
