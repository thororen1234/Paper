package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerFurnace implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventoryFurnace;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end
        """);
        source.insert("after ContainerFurnace/f", """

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
        source.insert("after ContainerFurnace/<init>(Containers<?>, Recipes<? extends RecipeCooking>, int, PlayerInventory, IInventory, IContainerProperties)/new SlotFurnaceResult", """
                this.player = playerinventory; // CraftBukkit - save player
        """);
        source.replace("after ContainerFurnace/a(boolean, IRecipe<?>, EntityPlayer)/flag", "tail ContainerFurnace/a(boolean, IRecipe<?>, EntityPlayer)", """
                (new AutoRecipeFurnace(this)).a(entityplayer, irecipe, flag); // CraftBukkit - decompile error
        """);
        source.insert("head ContainerFurnace/canUse(EntityHuman)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.replace("head ContainerFurnace/a(ItemStack)", "tail ContainerFurnace/a(ItemStack)", """
                return this.c.getCraftingManager().craft((Recipes<RecipeCooking>) this.f, new InventorySubcontainer(new ItemStack[]{itemstack}), this.c).isPresent(); // Eclipse fail
        """);
    }
}
