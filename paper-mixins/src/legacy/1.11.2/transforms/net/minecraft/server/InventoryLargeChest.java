package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InventoryLargeChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.13.2 {
        source.insert("after use javax", """
        // CraftBukkit start
        import java.util.ArrayList;
        import java.util.List;
        import org.bukkit.Location;

        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        // CraftBukkit end
        """);
        //?} else {
        /*source.insert("after package", """

        // CraftBukkit start
        import java.util.ArrayList;
        import java.util.List;
        import org.bukkit.Location;

        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        // CraftBukkit end
        """);
        *///?}
        source.insert("after InventoryLargeChest/right", """

            // CraftBukkit start - add fields and methods
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();

            public List<ItemStack> getContents() {
                List<ItemStack> result = new ArrayList<ItemStack>(this.getSize());
                for (int i = 0; i < this.getSize(); i++) {
                    result.add(this.getItem(i));
                }
                return result;
            }

            public void onOpen(CraftHumanEntity who) {
                this.left.onOpen(who);
                this.right.onOpen(who);
                transaction.add(who);
            }

            public void onClose(CraftHumanEntity who) {
                this.left.onClose(who);
                this.right.onClose(who);
                transaction.remove(who);
            }

            public List<HumanEntity> getViewers() {
                return transaction;
            }

            public org.bukkit.inventory.InventoryHolder getOwner() {
                return null; // This method won't be called since CraftInventoryDoubleChest doesn't defer to here
            }

            public void setMaxStackSize(int size) {
                this.left.setMaxStackSize(size);
                this.right.setMaxStackSize(size);
            }

            @Override
            public Location getLocation() {
                return left.getLocation(); // TODO: right?
            }
            // CraftBukkit end
        """);
        source.replace("head InventoryLargeChest/getMaxStackSize()", "tail InventoryLargeChest/getMaxStackSize()", """
                return Math.min(this.left.getMaxStackSize(), this.right.getMaxStackSize()); // CraftBukkit - check both sides
        """);
    }
}
