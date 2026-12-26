package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerFurnace implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ContainerFurnace", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventoryFurnace;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end

        """);
        source.insert("after ContainerFurnace/g", """

            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private PlayerInventory player;

            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                CraftInventoryFurnace inventory = new CraftInventoryFurnace((TileEntityFurnace) this.furnace);
                bukkitEntity = new CraftInventoryView(this.player.player.getBukkitEntity(), inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
        source.insert("after ContainerFurnace/<init>(Containers<?>, Recipes<? extends RecipeCooking>, RecipeBookType, int, PlayerInventory, IInventory, IContainerProperties)/new SlotFurnaceResult", """
                this.player = playerinventory; // CraftBukkit - save player
        """);
        source.replace("head ContainerFurnace/a(boolean, IRecipe<?>, EntityPlayer)", "head ContainerFurnace/a(IRecipe<? super IInventory>)", "");
        source.insert("head ContainerFurnace/canUse(EntityHuman)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.replace("head ContainerFurnace/a(ItemStack)", "tail ContainerFurnace/a(ItemStack)", """
                return this.c.getCraftingManager().craft((Recipes<RecipeCooking>) this.f, new InventorySubcontainer(new ItemStack[]{itemstack}), this.c).isPresent(); // Eclipse fail
        """);
    }
}
