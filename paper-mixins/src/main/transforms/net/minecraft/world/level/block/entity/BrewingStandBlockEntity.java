package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BrewingStandBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BrewingStandBlockEntity/call createCheck", """
            // CraftBukkit start - add fields and methods
            public java.util.List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();
            private int maxStack = MAX_STACK;

            @Override
            public void onOpen(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.add(player);
            }

            @Override
            public void onClose(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.remove(player);
            }

            @Override
            public java.util.List<org.bukkit.entity.HumanEntity> getViewers() {
                return this.transaction;
            }

            @Override
            public java.util.List<net.minecraft.world.item.ItemStack> getContents() {
                return this.items;
            }

            @Override
            public int getMaxStackSize() {
                return this.maxStack;
            }

            @Override
            public void setMaxStackSize(int size) {
                this.maxStack = size;
            }
            // CraftBukkit end
        """);
        source.replace("BrewingStandBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, BrewingStandBlockEntity)/call getUses", """
                    // Paper start - call BrewingStandFuelEvent
                    org.bukkit.event.inventory.BrewingStandFuelEvent event = new org.bukkit.event.inventory.BrewingStandFuelEvent(
                        org.bukkit.craftbukkit.block.CraftBlock.at(level, pos),
                        org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(fuel),
                        entity.getUses(level, brewingFuel)
                    );
                    if (!event.callEvent()) {
                        return;
                    }
                    entity.fuel = event.getFuelPower();
                    // Paper end - call BrewingStandFuelEvent
        """);
        source.insert("before BrewingStandBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, BrewingStandBlockEntity)/call shrink", """
                    if (entity.fuel > 0 && event.isConsuming()) { // Paper - call BrewingStandFuelEvent
        """);
        source.insert("after BrewingStandBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, BrewingStandBlockEntity)/if [2/8]", """
                    } // Paper - call BrewingStandFuelEvent
        """);
        source.replace("before BrewingStandBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, BrewingStandBlockEntity)/call ceil", "after BrewingStandBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, BrewingStandBlockEntity)/access totalBrewTime", """
                    // Paper start - call BrewingStartEvent
                    org.bukkit.event.block.BrewingStartEvent event = new org.bukkit.event.block.BrewingStartEvent(
                        org.bukkit.craftbukkit.block.CraftBlock.at(level, pos),
                        org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(ingredient),
                        (int)Math.ceil(400.0F / speedMutliplier)
                    );
                    event.callEvent();
                    entity.brewTime = event.getBrewingTime();
                    entity.totalBrewTime = event.getRecipeBrewTime();
                    // Paper end - call BrewingStartEvent
        """);
        source.insert("before BrewingStandBlockEntity/doBrew(ServerLevel, BlockPos, BrewingStandBlockEntity)/dest", """
                // Paper start - call BrewEvent
                org.bukkit.inventory.InventoryHolder owner = entity.getOwner();
                java.util.List<org.bukkit.inventory.ItemStack> brewResults = new java.util.ArrayList<>(3);
                // Paper end - call BrewEvent
        """);
        source.replace("BrewingStandBlockEntity/doBrew(ServerLevel, BlockPos, BrewingStandBlockEntity)/call value", """
                    brewResults.add(dest, org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(recipe.isPresent() ? recipe.get().value().assemble(input) : container)); // Paper - call BrewEvent - store results in map first.
                }

                // Paper start - call BrewEvent
                if (owner != null) {
                    org.bukkit.event.inventory.BrewEvent event = new org.bukkit.event.inventory.BrewEvent(
                        org.bukkit.craftbukkit.block.CraftBlock.at(level, pos),
                        (org.bukkit.inventory.BrewerInventory) owner.getInventory(),
                        brewResults,
                        entity.fuel
                    );
                    if (!event.callEvent()) {
                        return;
                    }

                    for (int dest = 0; dest < 3; dest++) {
                        if (dest < brewResults.size()) {
                            items.set(dest, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(brewResults.get(dest)));
                        } else {
                            items.set(dest, ItemStack.EMPTY);
                        }
                    }
        """);
        source.insert("after BrewingStandBlockEntity/doBrew(ServerLevel, BlockPos, BrewingStandBlockEntity)/for_loop", "        // Paper end - call BrewEvent\n");
    }
}
