package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityShulkerBox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TileEntityShulkerBox", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        // CraftBukkit end

        """);
        source.insert("after TileEntityShulkerBox/m", """

            // CraftBukkit start - add fields and methods
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            private int maxStack = MAX_STACK;
            public boolean opened;

            public List<ItemStack> getContents() {
                return this.contents;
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

            @Override
            public int getMaxStackSize() {
                return maxStack;
            }

            public void setMaxStackSize(int size) {
                maxStack = size;
            }
            // CraftBukkit end
        """);
        source.insert("before TileEntityShulkerBox/startOpen(EntityHuman)/call getBlock", """
                    if (opened) return; // CraftBukkit - only animate if the ShulkerBox hasn't been forced open already by an API call.
        """);
        source.insert("before TileEntityShulkerBox/closeContainer(EntityHuman)/call getBlock", """
                    if (opened) return; // CraftBukkit - only animate if the ShulkerBox hasn't been forced open already by an API call.
        """);
    }
}
