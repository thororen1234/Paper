package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CrafterBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CrafterBlockEntity/<init>(BlockPos, BlockState)", """
            // CraftBukkit start - add fields and methods
            public java.util.List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();
            private net.minecraft.world.item.crafting.@org.jspecify.annotations.Nullable RecipeHolder<net.minecraft.world.item.crafting.CraftingRecipe> currentRecipe;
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
            public org.bukkit.@org.jspecify.annotations.Nullable Location getLocation() {
                if (this.level == null) return null;
                return org.bukkit.craftbukkit.util.CraftLocation.toBukkit(this.worldPosition, this.level);
            }

            @Override
            public net.minecraft.world.item.crafting.@org.jspecify.annotations.Nullable RecipeHolder<net.minecraft.world.item.crafting.CraftingRecipe> getCurrentRecipe() {
                return this.currentRecipe;
            }

            @Override
            public void setCurrentRecipe(net.minecraft.world.item.crafting.@org.jspecify.annotations.Nullable RecipeHolder<net.minecraft.world.item.crafting.CraftingRecipe> currentRecipe) {
                this.currentRecipe = currentRecipe;
            }
            // CraftBukkit end

        """);
    }
}
