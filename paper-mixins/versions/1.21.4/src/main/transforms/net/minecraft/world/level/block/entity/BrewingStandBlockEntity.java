package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BrewingStandBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BrewingStandBlockEntity/lastPotionCount", """
            public int recipeBrewTime = 400; // Paper - Add recipeBrewTime
        """);
        source.insert("before BrewingStandBlockEntity/anonymous/get(int)/default_case_label", """
                        case 2 -> BrewingStandBlockEntity.this.recipeBrewTime; // Paper - Add recipeBrewTime
        """);
        source.insert("after BrewingStandBlockEntity/anonymous/set(int, int)/access fuel", """
                        // Paper start - Add recipeBrewTime
                            break;
                        case 2:
                            BrewingStandBlockEntity.this.recipeBrewTime = value;
                            break;
                        // Paper end - Add recipeBrewTime
        """);
        source.replace("head BrewingStandBlockEntity/anonymous/getCount()/block", "tail BrewingStandBlockEntity/anonymous/getCount()", """
                    return 3; // Paper - Add recipeBrewTime
        """);
        source.insert("after BrewingStandBlockEntity/anonymous", """
            // CraftBukkit start - add fields and methods
            public java.util.List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();
            private int maxStack = MAX_STACK;

            public void onOpen(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.add(player);
            }

            public void onClose(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.remove(player);
            }

            public java.util.List<org.bukkit.entity.HumanEntity> getViewers() {
                return this.transaction;
            }

            public java.util.List<net.minecraft.world.item.ItemStack> getContents() {
                return this.items;
            }

            @Override
            public int getMaxStackSize() {
                return this.maxStack;
            }

            public void setMaxStackSize(int size) {
                this.maxStack = size;
            }
            // CraftBukkit end
        """);
        source.replace("after BrewingStandBlockEntity/serverTick(Level, BlockPos, BlockState, BrewingStandBlockEntity)/use ItemTags", "after BrewingStandBlockEntity/serverTick(Level, BlockPos, BlockState, BrewingStandBlockEntity)/call shrink", """
                    // CraftBukkit start
                    org.bukkit.event.inventory.BrewingStandFuelEvent event = new org.bukkit.event.inventory.BrewingStandFuelEvent(
                        org.bukkit.craftbukkit.block.CraftBlock.at(level, pos),
                        org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack),
                        20
                    );
                    if (!event.callEvent()) {
                        return;
                    }

                    blockEntity.fuel = event.getFuelPower();
                    if (blockEntity.fuel > 0 && event.isConsuming()) {
                        itemStack.shrink(1);
                    }
                    // CraftBukkit end
        """);
        source.replace("BrewingStandBlockEntity/serverTick(Level, BlockPos, BlockState, BrewingStandBlockEntity)/use doBrew", """
                        doBrew(level, pos, blockEntity.items, blockEntity); // CraftBukkit
        """);
        source.insert("before BrewingStandBlockEntity/serverTick(Level, BlockPos, BlockState, BrewingStandBlockEntity)/call getItem", """
                    // CraftBukkit start
                    org.bukkit.event.block.BrewingStartEvent event = new org.bukkit.event.block.BrewingStartEvent(
                        org.bukkit.craftbukkit.block.CraftBlock.at(level, pos),
                        org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack1), 400);
                    event.callEvent();
                    blockEntity.recipeBrewTime = event.getRecipeBrewTime(); // Paper - use recipe brew time from event
                    blockEntity.brewTime = event.getBrewingTime(); // 400 -> event.getTotalBrewTime() // Paper - use brewing time from event
                    // CraftBukkit end
        """);
        source.replace("before BrewingStandBlockEntity/doBrew(Level, BlockPos, NonNullList<ItemStack>)", "after BrewingStandBlockEntity/doBrew(Level, BlockPos, NonNullList<ItemStack>)/pos", """
            private static void doBrew(Level level, BlockPos pos, NonNullList<ItemStack> items, BrewingStandBlockEntity brewingStandBlockEntity) { // CraftBukkit
        """);
        source.insert("before BrewingStandBlockEntity/doBrew(Level, BlockPos, NonNullList<ItemStack>)/i", """
                // CraftBukkit start
                org.bukkit.inventory.InventoryHolder owner = brewingStandBlockEntity.getOwner();
                java.util.List<org.bukkit.inventory.ItemStack> brewResults = new java.util.ArrayList<>(3);
        """);
        source.replace("BrewingStandBlockEntity/doBrew(Level, BlockPos, NonNullList<ItemStack>)/call mix", """
                    brewResults.add(i, org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(potionBrewing.mix(itemStack, items.get(i))));
                }

                if (owner != null) {
                    org.bukkit.event.inventory.BrewEvent event = new org.bukkit.event.inventory.BrewEvent(
                        org.bukkit.craftbukkit.block.CraftBlock.at(level, pos),
                        (org.bukkit.inventory.BrewerInventory) owner.getInventory(),
                        brewResults,
                        brewingStandBlockEntity.fuel
                    );
                    if (!event.callEvent()) {
                        return;
                    }

                    for (int i = 0; i < 3; i++) {
                        if (i < brewResults.size()) {
                            items.set(i, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(brewResults.get(i)));
                        } else {
                            items.set(i, ItemStack.EMPTY);
                        }
                    }
        """);
        source.insert("after BrewingStandBlockEntity/doBrew(Level, BlockPos, NonNullList<ItemStack>)/for_loop", """
                // CraftBukkit end
        """);
        source.insert("before BrewingStandBlockEntity/canPlaceItem(int, ItemStack)/if", """
                PotionBrewing potionBrewing = this.level != null ? this.level.potionBrewing() : PotionBrewing.EMPTY; // Paper - move up
        """);
        source.replace("BrewingStandBlockEntity/canPlaceItem(int, ItemStack)/access EMPTY", "");
        source.replace("BrewingStandBlockEntity/canPlaceItem(int, ItemStack)/use Items", """
                        : (stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION) || stack.is(Items.GLASS_BOTTLE) || potionBrewing.isCustomInput(stack)) // Paper - Custom Potion Mixes
        """);
    }
}
