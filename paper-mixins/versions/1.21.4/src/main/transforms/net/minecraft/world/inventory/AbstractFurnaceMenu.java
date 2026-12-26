package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractFurnaceMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AbstractFurnaceMenu/recipeBookType", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.view.CraftFurnaceView bukkitEntity = null;
            private Inventory player;

            @Override
            public org.bukkit.craftbukkit.inventory.view.CraftFurnaceView getBukkitView() {
                if (this.bukkitEntity != null) {
                    return this.bukkitEntity;
                }

                org.bukkit.craftbukkit.inventory.CraftInventoryFurnace inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryFurnace((net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity) this.container);
                this.bukkitEntity = new org.bukkit.craftbukkit.inventory.view.CraftFurnaceView(this.player.player.getBukkitEntity(), inventory, this);
                return this.bukkitEntity;
            }
            // CraftBukkit end
        """);
        source.insert("before AbstractFurnaceMenu/<init>(MenuType<?>, RecipeType<? extends AbstractCookingRecipe>, ResourceKey<RecipePropertySet>, RecipeBookType, int, Inventory, Container, ContainerData)/call addStandardInventorySlots", """
                this.player = inventory; // CraftBukkit - save player
        """);
        source.insert("head AbstractFurnaceMenu/stillValid(Player)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
    }
}
