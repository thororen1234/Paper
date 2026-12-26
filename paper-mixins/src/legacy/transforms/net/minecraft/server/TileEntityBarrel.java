package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityBarrel implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.15.2 {
        source.insert("after package", """

        // CraftBukkit start
        import java.util.ArrayList;
        import java.util.Arrays;
        import java.util.List;
        import org.bukkit.Location;
        import org.bukkit.block.Barrel;
        import org.bukkit.block.Lectern;
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.inventory.InventoryHolder;
        // CraftBukkit end
        """);
        //?} else {
        /*source.insert("before TileEntityBarrel", """
        // CraftBukkit start
        import java.util.ArrayList;
        import java.util.Arrays;
        import java.util.List;
        import org.bukkit.Location;
        import org.bukkit.block.Barrel;
        import org.bukkit.block.Lectern;
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.inventory.InventoryHolder;
        // CraftBukkit end

        """);
        *///?}
        source.insert("before TileEntityBarrel/items", """
            // CraftBukkit start - add fields and methods
            public List<HumanEntity> transaction = new ArrayList<>();
            private int maxStack = MAX_STACK;

            @Override
            public List<ItemStack> getContents() {
                return this.items;
            }

            @Override
            public void onOpen(CraftHumanEntity who) {
                transaction.add(who);
            }

            @Override
            public void onClose(CraftHumanEntity who) {
                transaction.remove(who);
            }

            @Override
            public List<HumanEntity> getViewers() {
                return transaction;
            }

            @Override
            public int getMaxStackSize() {
               return maxStack;
            }

            @Override
            public void setMaxStackSize(int i) {
                maxStack = i;
            }
            // CraftBukkit end
        """);
    }
}
