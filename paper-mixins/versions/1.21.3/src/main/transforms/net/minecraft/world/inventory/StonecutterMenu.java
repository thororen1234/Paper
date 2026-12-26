package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StonecutterMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StonecutterMenu/<init>(int, Inventory, ContainerLevelAccess)/use DataSlot", """
                this.selectedRecipeIndex = DataSlot.shared(new int[1], 0); // Paper - Add PlayerStonecutterRecipeSelectEvent
        """);
        source.replace("before StonecutterMenu/<init>(int, Inventory, ContainerLevelAccess)/new SimpleContainer", "after StonecutterMenu/<init>(int, Inventory, ContainerLevelAccess)/use SimpleContainer", """
                this.container = new SimpleContainer(this.createBlockHolder(context), 1) { // Paper - Add missing InventoryHolders
        """);
        source.replace("StonecutterMenu/<init>(int, Inventory, ContainerLevelAccess)/new ResultContainer", """
                this.resultContainer = new ResultContainer(this.createBlockHolder(context)); // Paper - Add missing InventoryHolders
        """);
        source.replace("before StonecutterMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/call set", "after StonecutterMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/call setupResultSlot", """
                    // Paper start - Add PlayerStonecutterRecipeSelectEvent
                    int recipeIndex = id;
                    this.selectedRecipeIndex.set(recipeIndex);
                    this.selectedRecipeIndex.checkAndClearUpdateFlag(); // mark as changed
                    paperEventBlock: if (this.isValidRecipeIndex(id)) {
                        final Optional<RecipeHolder<StonecutterRecipe>> recipe = this.recipesForInput.entries().get(id).recipe().recipe();
                        if (recipe.isEmpty()) break paperEventBlock; // The recipe selected does not have an actual server recipe (presumably its the empty one). Cannot call the event, just break.

                        io.papermc.paper.event.player.PlayerStonecutterRecipeSelectEvent event = new io.papermc.paper.event.player.PlayerStonecutterRecipeSelectEvent((Player) player.getBukkitEntity(), getBukkitView().getTopInventory(), (org.bukkit.inventory.StonecuttingRecipe) recipe.get().toBukkitRecipe());
                        if (!event.callEvent()) {
                            player.containerMenu.sendAllDataToRemote();
                            return false;
                        }

                        net.minecraft.resources.ResourceLocation key = org.bukkit.craftbukkit.util.CraftNamespacedKey.toMinecraft(event.getStonecuttingRecipe().getKey());
                        if (!recipe.get().id().location().equals(key)) { // If the recipe did NOT stay the same
                            for (int newRecipeIndex = 0; newRecipeIndex < this.recipesForInput.entries().size(); newRecipeIndex++) {
                                if (this.recipesForInput.entries().get(newRecipeIndex).recipe().recipe().filter(r -> r.id().location().equals(key)).isPresent()) {
                                    recipeIndex = newRecipeIndex;
                                    break;
                                }
                            }
                        }
                    }
                    player.containerMenu.sendAllDataToRemote();
                    this.selectedRecipeIndex.set(recipeIndex); // set new index, so that listeners can read it
                    this.setupResultSlot(recipeIndex);
                    // Paper end - Add PlayerStonecutterRecipeSelectEvent
        """);
        source.insert("tail StonecutterMenu/slotsChanged(Container)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, RESULT_SLOT); // Paper - Add PrepareResultEvent
        """);
    }
}
