package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractFurnaceBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AbstractFurnaceBlockEntity/quickCheck", "    public double cookSpeedMultiplier = 1.0; // Paper - cook speed multiplier API\n");
        source.insert("before AbstractFurnaceBlockEntity/loadAdditional(ValueInput)", """
            // CraftBukkit start - add fields and methods
            private int maxStack = MAX_STACK;
            public List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();

            @Override
            public List<ItemStack> getContents() {
                return this.items;
            }

            @Override
            public void onOpen(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.add(player);
            }

            @Override
            public void onClose(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.remove(player);
            }

            @Override
            public List<org.bukkit.entity.HumanEntity> getViewers() {
                return this.transaction;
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
        source.insert("after AbstractFurnaceBlockEntity/loadAdditional(ValueInput)/call of", """
                this.cookSpeedMultiplier = input.getDoubleOr("Paper.CookSpeedMultiplier", 1); // Paper - cook speed multiplier API
        """);
        source.insert("after AbstractFurnaceBlockEntity/saveAdditional(ValueOutput)/call store", """
                output.putDouble("Paper.CookSpeedMultiplier", this.cookSpeedMultiplier); // Paper - cook speed multiplier API
        """);
        source.insert("before AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/call getSpeedMultiplier", """
                                    // CraftBukkit start
                                    org.bukkit.event.inventory.FurnaceBurnEvent burnEvent = new org.bukkit.event.inventory.FurnaceBurnEvent(
                                        org.bukkit.craftbukkit.block.CraftBlock.at(level, pos),
                                        org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(fuel),
                                        newLitTime
                                    );
                                    if (!burnEvent.callEvent()) return;
                                    newLitTime = burnEvent.getBurnTime();
                                    // CraftBukkit end
        """);
        source.replace("AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/greater_than [4/5]", """
                                    if (newLitTime > 0 && burnEvent.isBurning()) { // CraftBukkit - respect event output
                                        if (burnEvent.willConsumeFuel()) { // Paper - add consumeFuel to FurnaceBurnEvent
        """);
        source.insert("after AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/call consumeFuel", """
                                        } // Paper - add consumeFuel to FurnaceBurnEvent
        """);
        source.insert("before AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/postfix_increment", """
                                    // CraftBukkit start
                                    if (entity.cookingTimer == 0) {
                                        org.bukkit.event.inventory.FurnaceStartSmeltEvent smeltEvent = new org.bukkit.event.inventory.FurnaceStartSmeltEvent(
                                            org.bukkit.craftbukkit.block.CraftBlock.at(level, pos),
                                            org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(ingredient),
                                            (org.bukkit.inventory.CookingRecipe<?>) recipe.toBukkitRecipe(),
                                            getTotalCookTime(level, entity)
                                        );
                                        smeltEvent.callEvent();

                                        entity.cookingTotalTime = smeltEvent.getTotalCookTime();
                                    }
                                    // CraftBukkit end
        """);
        source.replace("AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/call burn", """
                                        if (burn(entity.items, ingredient, burnResult, recipe, level, entity.worldPosition)) { // CraftBukkit - add level & pos // Paper - make burn return a boolean again, add recipe
        """);
        source.insert("after AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/call setRecipeUsed", """
                                        } // Paper
        """);
        source.replace("AbstractFurnaceBlockEntity/burn(NonNullList<ItemStack>, ItemStack, ItemStack)/items", """
            private static boolean burn(final NonNullList<ItemStack> items, final ItemStack inputItemStack, ItemStack result, RecipeHolder<? extends AbstractCookingRecipe> recipe, final net.minecraft.world.level.Level level, final BlockPos blockPos) { // CraftBukkit
        """);
        source.insert("after AbstractFurnaceBlockEntity/burn(NonNullList<ItemStack>, ItemStack, ItemStack)/resultItemStack", """
                // CraftBukkit start - fire FurnaceSmeltEvent
                org.bukkit.inventory.ItemStack apiIngredient = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(inputItemStack);
                org.bukkit.inventory.ItemStack apiResult = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(result);

                org.bukkit.event.inventory.FurnaceSmeltEvent furnaceSmeltEvent = new org.bukkit.event.inventory.FurnaceSmeltEvent(
                    org.bukkit.craftbukkit.block.CraftBlock.at(level, blockPos),
                    apiIngredient,
                    apiResult,
                    (org.bukkit.inventory.CookingRecipe<?>) recipe.toBukkitRecipe() // Paper - Add recipe to cook events
                );
                if (!furnaceSmeltEvent.callEvent()) return false;

                apiResult = furnaceSmeltEvent.getResult();
                result = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(apiResult);

                if (!result.isEmpty()) {
                    if (resultItemStack.isEmpty()) {
                        items.set(SLOT_RESULT, result.copy());
                    } else if (org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(resultItemStack).isSimilar(apiResult)) {
                        resultItemStack.grow(result.getCount());
                    } else {
                        return false;
                    }
                }
                /*
        """);
        source.insert("after AbstractFurnaceBlockEntity/burn(NonNullList<ItemStack>, ItemStack, ItemStack)/if [1/2]", """
                */
                // CraftBukkit end
        """);
        source.insert("after AbstractFurnaceBlockEntity/burn(NonNullList<ItemStack>, ItemStack, ItemStack)/call shrink", """
                return true; // Paper - make burn return a boolean again
        """);
        source.insert("before AbstractFurnaceBlockEntity/getTotalCookTime(RecipeHolder<? extends AbstractCookingRecipe>, AbstractFurnaceBlockEntity)/call value", """
            // Paper start - cook speed multiplier API
                return entity.cookSpeedMultiplier != 1.0d ? (int) Math.ceil(getTotalCookTimeVanilla(recipe, entity) / entity.cookSpeedMultiplier) : getTotalCookTimeVanilla(recipe, entity);
            }
            private static int getTotalCookTimeVanilla(final RecipeHolder<? extends AbstractCookingRecipe> recipe, final AbstractFurnaceBlockEntity entity) {
            // Paper end - cook speed multiplier API
        """);
        source.replace("before AbstractFurnaceBlockEntity/awardUsedRecipesAndPopExperience(ServerPlayer)", "after AbstractFurnaceBlockEntity/awardUsedRecipesAndPopExperience(ServerPlayer)/call level", """
            public void awardUsedRecipesAndPopExperience(final ServerPlayer player, final ItemStack itemStack, final int amount) { // CraftBukkit
                List<RecipeHolder<?>> recipesToAward = this.getRecipesToAwardAndPopExperience(player.level(), player.position(), this.worldPosition, player, itemStack, amount); // CraftBukkit - overload for exp spawn events
        """);
        if (source.version().equals("26.3")) {
            source.insert("before AbstractFurnaceBlockEntity/getRecipesToAwardAndPopExperience(ServerLevel, Vec3)/call newArrayList", """
                    // CraftBukkit start
                    return this.getRecipesToAwardAndPopExperience(level, position, this.worldPosition, null, null, 0);
                }
                public List<RecipeHolder<?>> getRecipesToAwardAndPopExperience(final ServerLevel level, final Vec3 position, final BlockPos blockPos, final @Nullable ServerPlayer serverPlayer, final @Nullable ItemStack itemStack, final int amount) {
                    // CraftBukkit end
            """);
            source.insert("before AbstractFurnaceBlockEntity/getRecipesToAwardAndPopExperience(ServerLevel, Vec3)/call add", """
                            if (!(recipe.value() instanceof AbstractCookingRecipe)) return; // Paper - don't process non-cooking recipes
            """);
            source.replace("AbstractFurnaceBlockEntity/getRecipesToAwardAndPopExperience(ServerLevel, Vec3)/call value", """
                            createExperience(level, position, entry.getIntValue(), ((AbstractCookingRecipe)recipe.value()).experience(), blockPos, serverPlayer, itemStack, amount); // Paper - don't process non-cooking recipes
            """);
        } else {
            source.insert("before AbstractFurnaceBlockEntity/getRecipesToAwardAndPopExperience(ServerLevel, Vec3)/recipesToAward", """
                    // CraftBukkit start
                    return this.getRecipesToAwardAndPopExperience(level, position, this.worldPosition, null, null, 0);
                }
                public List<RecipeHolder<?>> getRecipesToAwardAndPopExperience(final ServerLevel level, final Vec3 position, final BlockPos blockPos, final @Nullable ServerPlayer serverPlayer, final @Nullable ItemStack itemStack, final int amount) {
                    // CraftBukkit end
            """);
            source.replace("AbstractFurnaceBlockEntity/getRecipesToAwardAndPopExperience(ServerLevel, Vec3)/call experience", """
                                createExperience(level, position, entry.getIntValue(), cookingRecipe.experience(), blockPos, serverPlayer, itemStack, amount); // Paper - furnace events
            """);
        }
        source.replace("AbstractFurnaceBlockEntity/createExperience(ServerLevel, Vec3, int, float)/level", """
            private static void createExperience(final ServerLevel level, final Vec3 position, final int amount, final float value, final BlockPos blockPos, final ServerPlayer player, final ItemStack itemStack, final int removeCount) {
        """);
        source.replace("AbstractFurnaceBlockEntity/createExperience(ServerLevel, Vec3, int, float)/call award", """
                // CraftBukkit start - fire FurnaceExtractEvent / BlockExpEvent
                org.bukkit.event.block.BlockExpEvent event;
                if (removeCount != 0) {
                    event = new org.bukkit.event.inventory.FurnaceExtractEvent(
                        player.getBukkitEntity(),
                        org.bukkit.craftbukkit.block.CraftBlock.at(level, blockPos),
                        org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemStack),
                        removeCount,
                        xpReward
                    );
                } else {
                    event = new org.bukkit.event.block.BlockExpEvent(
                        org.bukkit.craftbukkit.block.CraftBlock.at(level, blockPos),
                        xpReward
                    );
                }
                event.callEvent();
                xpReward = event.getExpToDrop();
                // CraftBukkit end

                ExperienceOrb.awardWithDirection(level, position, net.minecraft.world.phys.Vec3.ZERO, xpReward, org.bukkit.entity.ExperienceOrb.SpawnReason.FURNACE, player, null); // Paper
        """);
        source.replace("AbstractFurnaceBlockEntity/fillStackedContents(StackedItemContents)/enhanced_for_loop", """
                // Paper start - don't account fuel stack (fixes MC-243057)
                contents.accountStack(this.items.get(SLOT_INPUT));
                contents.accountStack(this.items.get(SLOT_RESULT));
                // Paper end - don't account fuel stack (fixes MC-243057)
        """);
    }
}
