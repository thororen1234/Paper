package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DecoratedPotBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head DecoratedPotBlockEntity", """

            // CraftBukkit start - add fields and methods
            public List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();
            private int maxStack = MAX_STACK;

            @Override
            public List<ItemStack> getContents() {
                return java.util.List.of(this.item);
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
            public int getMaxStackSize() {
                return this.maxStack;
            }

            @Override
            public void setMaxStackSize(int i) {
                this.maxStack = i;
            }

            @Override
            public org.bukkit.Location getLocation() {
                if (this.level == null) return null;
                return org.bukkit.craftbukkit.util.CraftLocation.toBukkit(this.worldPosition, this.level.getWorld());
            }
            // CraftBukkit end

        """);
    }
}
