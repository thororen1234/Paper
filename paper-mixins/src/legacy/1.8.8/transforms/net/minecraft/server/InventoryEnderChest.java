package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InventoryEnderChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import java.util.List;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        // CraftBukkit end
        """);
        source.insert("after InventoryEnderChest/a", """

            // CraftBukkit start - add fields and methods
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            public org.bukkit.entity.Player player;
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

            public org.bukkit.inventory.InventoryHolder getOwner() {
                return this.player;
            }

            public void setMaxStackSize(int size) {
                maxStack = size;
            }

            public int getMaxStackSize() {
                return maxStack;
            }
            // CraftBukkit end
        """);
    }
}
