package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TransientCraftingContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TransientCraftingContainer/<init>(AbstractContainerMenu, int, int)", """
            // CraftBukkit start - add fields
            public List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();
            private net.minecraft.world.item.crafting.@org.jspecify.annotations.Nullable RecipeHolder<net.minecraft.world.item.crafting.CraftingRecipe> currentRecipe;
            public net.minecraft.world.Container resultInventory;
            private Player owner;
            private int maxStack = MAX_STACK;

            @Override
            public List<ItemStack> getContents() {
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
            public List<org.bukkit.entity.HumanEntity> getViewers() {
                return this.transaction;
            }

            @Override
            public org.bukkit.inventory.@org.jspecify.annotations.Nullable InventoryHolder getOwner() {
                return (this.owner == null) ? null : this.owner.getBukkitEntity();
            }

            @Override
            public int getMaxStackSize() {
                return this.maxStack;
            }

            @Override
            public void setMaxStackSize(int size) {
                this.maxStack = size;
                this.resultInventory.setMaxStackSize(size);
            }

            @Override
            public org.bukkit.Location getLocation() {
                return this.menu instanceof CraftingMenu ? ((CraftingMenu) this.menu).access.getLocation() : this.owner.getBukkitEntity().getLocation();
            }

            @Override
            public net.minecraft.world.item.crafting.@org.jspecify.annotations.Nullable RecipeHolder<net.minecraft.world.item.crafting.CraftingRecipe> getCurrentRecipe() {
                return this.currentRecipe;
            }

            @Override
            public void setCurrentRecipe(net.minecraft.world.item.crafting.@org.jspecify.annotations.Nullable RecipeHolder<net.minecraft.world.item.crafting.CraftingRecipe> currentRecipe) {
                this.currentRecipe = currentRecipe;
            }

            public TransientCraftingContainer(AbstractContainerMenu menu, int width, int height, Player player) {
                this(menu, width, height);
                this.owner = player;
            }
            // CraftBukkit end

        """);
    }
}
