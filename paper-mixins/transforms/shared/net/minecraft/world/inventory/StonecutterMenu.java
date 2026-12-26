package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StonecutterMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StonecutterMenu/call standalone", """
            private final DataSlot selectedRecipeIndex = DataSlot.shared(new int[1], 0); // Paper - Add PlayerStonecutterRecipeSelectEvent
        """);
        source.replace("before StonecutterMenu/container", "after StonecutterMenu/anonymous/setChanged()/call run", """
            public final Container container; // Paper - Add missing InventoryHolders - move down
            private final ResultContainer resultContainer; // Paper - Add missing InventoryHolders - move down
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.view.@org.jspecify.annotations.Nullable CraftStonecutterView view = null;
            private final org.bukkit.entity.Player player;

            @Override
            public org.bukkit.craftbukkit.inventory.view.CraftStonecutterView getBukkitView() {
                if (this.view != null) {
                    return this.view;
        """);
        source.replace("after StonecutterMenu/anonymous/setChanged()", "after StonecutterMenu/resultContainer", """

                org.bukkit.craftbukkit.inventory.CraftInventoryStonecutter inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryStonecutter(this.container, this.resultContainer);
                this.view = new org.bukkit.craftbukkit.inventory.view.CraftStonecutterView(this.player, inventory, this);
                return this.view;
            }
            // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.insert("before StonecutterMenu/<init>(int, Inventory, ContainerLevelAccess)/access inputSlot", """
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
        } else {
            source.insert("before StonecutterMenu/<init>(int, Inventory, ContainerLevelAccess)/access INPUT", """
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
        }
        source.insert("after StonecutterMenu/<init>(int, Inventory, ContainerLevelAccess)/call addDataSlot", """
                this.player = (org.bukkit.entity.Player) inventory.player.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("before StonecutterMenu/stillValid(Player)/call stillValid", "        if (!this.checkReachable) return true; // CraftBukkit\n");
        source.replace("before StonecutterMenu/clickMenuButton(Player, int)/call set", "after StonecutterMenu/clickMenuButton(Player, int)/call setupResultSlot", """
                    // Paper start - Add PlayerStonecutterRecipeSelectEvent
                    int recipeIndex = buttonId;
                    this.selectedRecipeIndex.set(recipeIndex);
                    this.selectedRecipeIndex.checkAndClearUpdateFlag(); // mark as changed
                    paperEventBlock: if (this.isValidRecipeIndex(buttonId)) {
                        final Optional<RecipeHolder<StonecutterRecipe>> recipe = this.recipesForInput.entries().get(buttonId).recipe().recipe();
                        if (recipe.isEmpty()) break paperEventBlock; // The recipe selected does not have an actual server recipe (presumably its the empty one). Cannot call the event, just break.

                        io.papermc.paper.event.player.PlayerStonecutterRecipeSelectEvent event = new io.papermc.paper.event.player.PlayerStonecutterRecipeSelectEvent((org.bukkit.entity.Player) player.getBukkitEntity(), getBukkitView().getTopInventory(), (org.bukkit.inventory.StonecuttingRecipe) recipe.get().toBukkitRecipe());
                        if (!event.callEvent()) {
                            player.containerMenu.sendAllDataToRemote();
                            return false;
                        }

                        net.minecraft.resources.Identifier key = org.bukkit.craftbukkit.util.CraftNamespacedKey.toMinecraft(event.getStonecuttingRecipe().getKey());
                        if (!recipe.get().id().identifier().equals(key)) { // If the recipe did NOT stay the same
                            for (int newRecipeIndex = 0; newRecipeIndex < this.recipesForInput.entries().size(); newRecipeIndex++) {
                                if (this.recipesForInput.entries().get(newRecipeIndex).recipe().recipe().filter(r -> r.id().identifier().equals(key)).isPresent()) {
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
        source.insert("after StonecutterMenu/slotsChanged(Container)/if", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, RESULT_SLOT); // Paper - Add PrepareResultEvent
        """);
    }
}
