package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChestBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ChestBlockEntity/anonymous/onOpen(Level, BlockPos, BlockState)", """
                // Paper start - delay close callbacks
                @Override
                public boolean delayCallbacks() {
                    return true;
                }
                // Paper end - delay close callbacks

        """);
        source.insert("before ChestBlockEntity/<init>(BlockEntityType<?>, BlockPos, BlockState)", """
            // CraftBukkit start - add fields and methods
            public java.util.List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();
            private int maxStack = MAX_STACK;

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
            public int getMaxStackSize() {
                return this.maxStack;
            }

            public void setMaxStackSize(int size) {
                this.maxStack = size;
            }
            // CraftBukkit end

        """);
        source.insert("before ChestBlockEntity/startOpen(ContainerUser)/call isSpectator", """
                if (!this.real) return; // Paper - don't broadcast for fake block entities
        """);
        source.insert("before ChestBlockEntity/stopOpen(ContainerUser)/call isSpectator", """
                if (!this.real) return; // Paper - don't broadcast for fake block entities
        """);
    }
}
