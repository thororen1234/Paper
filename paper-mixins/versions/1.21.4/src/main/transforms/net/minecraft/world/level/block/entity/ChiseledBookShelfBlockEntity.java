package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChiseledBookShelfBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ChiseledBookShelfBlockEntity/<init>(BlockPos, BlockState)", """
            // CraftBukkit start - add fields and methods
            public java.util.List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();
            private int maxStack = 1;

            @Override
            public java.util.List<net.minecraft.world.item.ItemStack> getContents() {
                return this.items;
            }

            @Override
            public void onOpen(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.add(player);
            }

            @Override
            public void onClose(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.remove(player);
            }

            @Override
            public java.util.List<org.bukkit.entity.HumanEntity> getViewers() {
                return this.transaction;
            }

            @Override
            public void setMaxStackSize(int size) {
                this.maxStack = size;
            }

            @Override
            public org.bukkit.Location getLocation() {
                if (this.level == null) return null;
                return io.papermc.paper.util.MCUtil.toLocation(this.level, this.worldPosition);
            }
            // CraftBukkit end

        """);
        source.replace("ChiseledBookShelfBlockEntity/removeItem(int, int)/call updateState", """
                    if (this.level != null) this.updateState(slot); // CraftBukkit - SPIGOT-7381: check for null world
        """);
        source.replace("ChiseledBookShelfBlockEntity/setItem(int, ItemStack)/call updateState", """
                    if (this.level != null) this.updateState(slot); // CraftBukkit - SPIGOT-7381: check for null world
        """);
        source.replace("head ChiseledBookShelfBlockEntity/getMaxStackSize()/block", "tail ChiseledBookShelfBlockEntity/getMaxStackSize()", """
                return this.maxStack; // CraftBukkit
        """);
    }
}
