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

            @Override
            public List<ItemStack> getContents() {
                return this.itemStacks;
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
            public List<org.bukkit.entity.HumanEntity> getViewers() {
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
        source.insert("before ShulkerBoxBlockEntity/startOpen(ContainerUser)/call getBlock", """
                    if (this.opened || !this.real) return; // CraftBukkit - only animate if the ShulkerBox hasn't been forced open already by an API call // Paper - don't animate fake block entities
        """);
        source.insert("before ShulkerBoxBlockEntity/stopOpen(ContainerUser)/call getBlock", """
                    if (this.opened || !this.real) return; // CraftBukkit - only animate if the ShulkerBox hasn't been forced open already by an API call. // Paper - don't animate fake block entities
        """);
    }
}
