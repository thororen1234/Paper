package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShulkerBoxBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ShulkerBoxBlockEntity/<init>(DyeColor, BlockPos, BlockState)", """
            // CraftBukkit start - add fields and methods
            public List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();
            private int maxStack = MAX_STACK;
            public boolean opened;

            public List<ItemStack> getContents() {
                return this.itemStacks;
            }

            public void onOpen(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.add(player);
            }

            public void onClose(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.remove(player);
            }

            public List<org.bukkit.entity.HumanEntity> getViewers() {
                return this.transaction;
            }

            @Override
            public int getMaxStackSize() {
                return this.maxStack;
            }

            public void setMaxStackSize(int size) {
                this.maxStack = size;
            }
            // CraftBukkit end

        """);
        source.insert("before ShulkerBoxBlockEntity/startOpen(Player)/call getBlock", """
                    if (this.opened) return; // CraftBukkit - only animate if the ShulkerBox hasn't been forced open already by an API call
        """);
        source.insert("before ShulkerBoxBlockEntity/stopOpen(Player)/call getBlock", """
                    if (this.opened) return; // CraftBukkit - only animate if the ShulkerBox hasn't been forced open already by an API call.
        """);
    }
}
