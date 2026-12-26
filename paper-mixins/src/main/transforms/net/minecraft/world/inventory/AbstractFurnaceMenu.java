package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractFurnaceMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AbstractFurnaceMenu/recipeBookType", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.view.@org.jspecify.annotations.Nullable CraftFurnaceView view = null;
            private final Inventory inventory;

            @Override
            public org.bukkit.craftbukkit.inventory.view.CraftFurnaceView getBukkitView() {
                if (this.view != null) {
                    return this.view;
                }

                org.bukkit.craftbukkit.inventory.CraftInventoryFurnace inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryFurnace((net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity) this.container);
                this.view = new org.bukkit.craftbukkit.inventory.view.CraftFurnaceView(this.inventory.player.getBukkitEntity(), inventory, this);
                return this.view;
            }
            // CraftBukkit end
        """);
        source.insert("before AbstractFurnaceMenu/<init>(MenuType<?>, ResourceKey<RecipePropertySet>, RecipeBookType, int, Inventory, Container, ContainerData)/call addStandardInventorySlots", """
                this.inventory = inventory; // CraftBukkit
        """);
        source.insert("before AbstractFurnaceMenu/stillValid(Player)/call stillValid", "        if (!this.checkReachable) return true; // CraftBukkit\n");
    }
}
