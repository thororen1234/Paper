package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StonecutterMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after StonecutterMenu/<init>(int, Inventory, ContainerLevelAccess)/call super", "after StonecutterMenu/<init>(int, Inventory, ContainerLevelAccess)/call standalone", """
                this.selectedRecipeIndex = DataSlot.shared(new int[1], 0); // Paper - allow replication
        """);
        source.replace("StonecutterMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/call set", """
                    // Paper start
                    int recipeIndex = id;
                    this.selectedRecipeIndex.set(recipeIndex);
                    this.selectedRecipeIndex.checkAndClearUpdateFlag(); // mark as changed
                    if (this.isValidRecipeIndex(id)) {
                        io.papermc.paper.event.player.PlayerStonecutterRecipeSelectEvent event = new io.papermc.paper.event.player.PlayerStonecutterRecipeSelectEvent((Player) player.getBukkitEntity(), (org.bukkit.inventory.StonecutterInventory) getBukkitView().getTopInventory(), (org.bukkit.inventory.StonecuttingRecipe) this.getRecipes().get(id).toBukkitRecipe());
                        if (!event.callEvent()) {
                            ((Player) player.getBukkitEntity()).updateInventory();
                            return false;
                        }
                        int newRecipeIndex;
                        if (!this.getRecipes().get(recipeIndex).getId().equals(org.bukkit.craftbukkit.util.CraftNamespacedKey.toMinecraft(event.getStonecuttingRecipe().getKey()))) { // If the recipe did NOT stay the same
                            for (newRecipeIndex = 0; newRecipeIndex < this.getRecipes().size(); newRecipeIndex++) {
                                if (this.getRecipes().get(newRecipeIndex).getId().equals(org.bukkit.craftbukkit.util.CraftNamespacedKey.toMinecraft(event.getStonecuttingRecipe().getKey()))) {
                                    recipeIndex = newRecipeIndex;
                                    break;
                                }
                            }
                        }
                    }
                    ((Player) player.getBukkitEntity()).updateInventory();
                    this.selectedRecipeIndex.set(recipeIndex); // set new index, so that listeners can read it
                    // Paper end
        """);
        source.insert("tail StonecutterMenu/slotsChanged(Container)",
        //? if >= 1.19.4 {
            """
                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, RESULT_SLOT); // Paper
        """);
        //?} else {
        /*    """
                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, 1); // Paper
        """);
        *///?}
    }
}
