package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StonecutterMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StonecutterMenu/use DataSlot", """
            final DataSlot selectedRecipeIndex = DataSlot.shared(new int[1], 0); // Paper - Add PlayerStonecutterRecipeSelectEvent
        """);
        source.replace("head StonecutterMenu/block", "tail StonecutterMenu/anonymous/setChanged()", """
            public final Container container; // Paper - Add missing InventoryHolders - move down
            final ResultContainer resultContainer; // Paper - Add missing InventoryHolders - move down
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.view.CraftStonecutterView bukkitEntity = null;
            private final org.bukkit.entity.Player player;

            @Override
            public org.bukkit.craftbukkit.inventory.view.CraftStonecutterView getBukkitView() {
                if (this.bukkitEntity != null) {
                    return this.bukkitEntity;
        """);
        source.replace("tail StonecutterMenu/anonymous", "after StonecutterMenu/resultContainer", """

                org.bukkit.craftbukkit.inventory.CraftInventoryStonecutter inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryStonecutter(this.container, this.resultContainer);
                this.bukkitEntity = new org.bukkit.craftbukkit.inventory.view.CraftStonecutterView(this.player, inventory, this);
                return this.bukkitEntity;
            }
            // CraftBukkit end
        """);
        source.insert("before StonecutterMenu/<init>(int, Inventory, ContainerLevelAccess)/access container", """
                // Paper start
                this.container = new SimpleContainer(this.createBlockHolder(access), 1) { // Paper - Add missing InventoryHolders
                    @Override
                    public void setChanged() {
                        super.setChanged();
                        StonecutterMenu.this.slotsChanged(this);
                        StonecutterMenu.this.slotUpdateListener.run();
                    }
                    // CraftBukkit start
                    @Override
                    public org.bukkit.Location getLocation() {
                        return access.getLocation();
                    }
                    // CraftBukkit end
                };
                this.resultContainer = new ResultContainer(this.createBlockHolder(access)); // Paper - Add missing InventoryHolders
                // Paper end
        """);
        source.insert("tail StonecutterMenu/<init>(int, Inventory, ContainerLevelAccess)", """
                this.player = (org.bukkit.entity.Player) playerInventory.player.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("head StonecutterMenu/stillValid(Player)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.replace("before StonecutterMenu/clickMenuButton(Player, int)/call set", "after StonecutterMenu/clickMenuButton(Player, int)/call setupResultSlot", """
                        // Paper start - Add PlayerStonecutterRecipeSelectEvent
                        int recipeIndex = id;
                        this.selectedRecipeIndex.set(recipeIndex);
                        this.selectedRecipeIndex.checkAndClearUpdateFlag(); // mark as changed
                        paperEventBlock: if (this.isValidRecipeIndex(id)) {
                            final Optional<RecipeHolder<StonecutterRecipe>> recipe = this.recipesForInput.entries().get(id).recipe().recipe();
                            if (recipe.isEmpty()) break paperEventBlock; // The recipe selected does not have an actual server recipe (presumably its the empty one). Cannot call the event, just break.

                            io.papermc.paper.event.player.PlayerStonecutterRecipeSelectEvent event = new io.papermc.paper.event.player.PlayerStonecutterRecipeSelectEvent((org.bukkit.entity.Player) player.getBukkitEntity(), getBukkitView().getTopInventory(), (org.bukkit.inventory.StonecuttingRecipe) recipe.get().toBukkitRecipe());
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
