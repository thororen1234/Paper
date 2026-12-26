package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StonecutterMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after StonecutterMenu/<init>(int, Inventory, ContainerLevelAccess)/call super", "after StonecutterMenu/<init>(int, Inventory, ContainerLevelAccess)/call standalone", """
                this.selectedRecipeIndex = DataSlot.shared(new int[1], 0); // Paper - Add PlayerStonecutterRecipeSelectEvent
        """);
        source.replace("after StonecutterMenu/<init>(int, Inventory, ContainerLevelAccess)/lambda_expression", "before StonecutterMenu/<init>(int, Inventory, ContainerLevelAccess)/anonymous/setChanged()", """
                this.container = new SimpleContainer(this.createBlockHolder(context), 1) { // Paper - Add missing InventoryHolders
        """);
        source.replace("after StonecutterMenu/<init>(int, Inventory, ContainerLevelAccess)/new SimpleContainer", "after StonecutterMenu/<init>(int, Inventory, ContainerLevelAccess)/new ResultContainer", """
                this.resultContainer = new ResultContainer(this.createBlockHolder(context)); // Paper - Add missing InventoryHolders
        """);
        source.replace("StonecutterMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/call set", """
                    // Paper start - Add PlayerStonecutterRecipeSelectEvent
                    int recipeIndex = id;
                    this.selectedRecipeIndex.set(recipeIndex);
                    this.selectedRecipeIndex.checkAndClearUpdateFlag(); // mark as changed
                    if (this.isValidRecipeIndex(id)) {
                        io.papermc.paper.event.player.PlayerStonecutterRecipeSelectEvent event = new io.papermc.paper.event.player.PlayerStonecutterRecipeSelectEvent((Player) player.getBukkitEntity(), (org.bukkit.inventory.StonecutterInventory) getBukkitView().getTopInventory(), (org.bukkit.inventory.StonecuttingRecipe) this.getRecipes().get(id).toBukkitRecipe());
                        if (!event.callEvent()) {
                            player.containerMenu.sendAllDataToRemote();
                            return false;
                        }

                        net.minecraft.resources.ResourceLocation key = org.bukkit.craftbukkit.util.CraftNamespacedKey.toMinecraft(event.getStonecuttingRecipe().getKey());
                        if (!this.getRecipes().get(recipeIndex).id().equals(key)) { // If the recipe did NOT stay the same
                            for (int newRecipeIndex = 0; newRecipeIndex < this.getRecipes().size(); newRecipeIndex++) {
                                if (this.getRecipes().get(newRecipeIndex).id().equals(key)) {
                                    recipeIndex = newRecipeIndex;
                                    break;
                                }
                            }
                        }
                    }
                    player.containerMenu.sendAllDataToRemote();
                    this.selectedRecipeIndex.set(recipeIndex); // set new index, so that listeners can read it
                    // Paper end - Add PlayerStonecutterRecipeSelectEvent
        """);
        source.insert("tail StonecutterMenu/slotsChanged(Container)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, RESULT_SLOT); // Paper - Add PrepareResultEvent
        """);
    }
}
