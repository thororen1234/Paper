package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShelfBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ShelfBlockEntity/<init>(BlockPos, BlockState)", """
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

            @Override
            public void setMaxStackSize(int size) {
                this.maxStack = size;
            }

            @Override
            public org.bukkit.@Nullable Location getLocation() {
                if (this.level == null) return null;
                return org.bukkit.craftbukkit.util.CraftLocation.toBukkit(this.worldPosition, this.level);
            }
            // CraftBukkit end

        """);
        if (source.version().equals("26.3")) {
            source.insert("before ShelfBlockEntity/getUpdateTag(HolderLookup.Provider)/call saveAllItems", """
                        try (io.papermc.paper.util.sanitizer.ItemObfuscationSession _ = io.papermc.paper.util.sanitizer.ItemObfuscationSession.start(io.papermc.paper.configuration.GlobalConfiguration.get().anticheat.obfuscation.items.binding.level)) { // Paper - data sanitization
            """);
            source.insert("before ShelfBlockEntity/getUpdateTag(HolderLookup.Provider)/call putBoolean", "            } // Paper - data sanitization\n");
        } else {
            source.insert("before ShelfBlockEntity/getUpdateTag(HolderGetter.Provider)/call saveAllItems", """
                        try (io.papermc.paper.util.sanitizer.ItemObfuscationSession _ = io.papermc.paper.util.sanitizer.ItemObfuscationSession.start(io.papermc.paper.configuration.GlobalConfiguration.get().anticheat.obfuscation.items.binding.level)) { // Paper - data sanitization
            """);
            source.insert("before ShelfBlockEntity/getUpdateTag(HolderGetter.Provider)/call putBoolean", "            } // Paper - data sanitization\n");
        }
    }
}
