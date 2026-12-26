package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerStonecutter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ContainerStonecutter", """
        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.inventory.CraftInventoryStonecutter;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        import org.bukkit.entity.Player;
        // CraftBukkit end
        import io.papermc.paper.event.player.PlayerStonecutterRecipeSelectEvent; // Paper

        """);
        source.replace("ContainerStonecutter/i", """
            private List<RecipeStonecutting> i; public final List<RecipeStonecutting> getRecipes() { return this.i; } // Paper - OBFHELPER
        """);
        source.insert("after ContainerStonecutter/resultInventory", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private Player player;

            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                CraftInventoryStonecutter inventory = new CraftInventoryStonecutter(this.inventory, this.resultInventory);
                bukkitEntity = new CraftInventoryView(this.player, inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
        source.replace("after ContainerStonecutter/<init>(int, PlayerInventory, ContainerAccess)/call super", "before ContainerStonecutter/<init>(int, PlayerInventory, ContainerAccess)/call newArrayList", """
                this.containerProperty = addDataSlot(ContainerProperty.shared(new int[1], 0)); // Paper - allow replication
        """);
        source.insert("after ContainerStonecutter/<init>(int, PlayerInventory, ContainerAccess)/anonymous/update()", """

                    // CraftBukkit start
                    @Override
                    public Location getLocation() {
                        return containeraccess.getLocation();
                    }
                    // CraftBukkit end
        """);
        source.insert("tail ContainerStonecutter/<init>(int, PlayerInventory, ContainerAccess)", """
                player = (Player) playerinventory.player.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("head ContainerStonecutter/canUse(EntityHuman)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.replace("after ContainerStonecutter/a(EntityHuman, int)/call d", "before ContainerStonecutter/a(EntityHuman, int)/call i", """
                    // Paper start
                    int recipeIndex = i;
                    this.containerProperty.set(recipeIndex);
                    this.containerProperty.checkAndClearUpdateFlag(); // mark as changed
                    if (this.isValidRecipeIndex(i)) {
                        PlayerStonecutterRecipeSelectEvent event = new PlayerStonecutterRecipeSelectEvent((Player) entityhuman.getBukkitEntity(), (org.bukkit.inventory.StonecutterInventory) getBukkitView().getTopInventory(), (org.bukkit.inventory.StonecuttingRecipe) this.getRecipes().get(i).toBukkitRecipe());
                        if (!event.callEvent()) {
                            ((Player) entityhuman.getBukkitEntity()).updateInventory();
                            return false;
                        }
                        int newRecipeIndex;
                        if (!this.getRecipes().get(recipeIndex).getKey().equals(org.bukkit.craftbukkit.util.CraftNamespacedKey.toMinecraft(event.getStonecuttingRecipe().getKey()))) { // If the recipe did NOT stay the same
                            for (newRecipeIndex = 0; newRecipeIndex < this.getRecipes().size(); newRecipeIndex++) {
                                if (this.getRecipes().get(newRecipeIndex).getKey().equals(org.bukkit.craftbukkit.util.CraftNamespacedKey.toMinecraft(event.getStonecuttingRecipe().getKey()))) {
                                    recipeIndex = newRecipeIndex;
                                    break;
                                }
                            }
                        }
                    }
                    ((Player) entityhuman.getBukkitEntity()).updateInventory();
                    this.containerProperty.set(recipeIndex); // set new index, so that listeners can read it
                    // Paper end
        """);
        source.insert("before ContainerStonecutter/d(int)", """
            private boolean isValidRecipeIndex(int index) { return this.d(index); } // Paper - OBFHELPER
        """);
        source.insert("tail ContainerStonecutter/a(IInventory)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, 1); // Paper
        """);
    }
}
