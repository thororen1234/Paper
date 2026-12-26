package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BarrelBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BarrelBlockEntity/call translatable", """
            // CraftBukkit start - add fields and methods
            public java.util.List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();
            private int maxStack = MAX_STACK;

            @Override
            public java.util.List<ItemStack> getContents() {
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
            public int getMaxStackSize() {
                return this.maxStack;
            }

            @Override
            public void setMaxStackSize(int size) {
                this.maxStack = size;
            }
            // CraftBukkit end
        """);
        source.insert("before BarrelBlockEntity/anonymous/onOpen(Level, BlockPos, BlockState)", """
                // Paper start - delay close callbacks
                @Override
                public boolean delayCallbacks() {
                    return true;
                }
                // Paper end - delay close callbacks

        """);
    }
}
