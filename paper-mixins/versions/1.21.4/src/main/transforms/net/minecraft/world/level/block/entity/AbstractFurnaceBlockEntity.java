package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractFurnaceBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AbstractFurnaceBlockEntity/quickCheck", """
            public final RecipeType<? extends AbstractCookingRecipe> recipeType; // Paper - cook speed multiplier API
            public double cookSpeedMultiplier = 1.0; // Paper - cook speed multiplier API
        """);
        source.insert("tail AbstractFurnaceBlockEntity/<init>(BlockEntityType<?>, BlockPos, BlockState, RecipeType<? extends AbstractCookingRecipe>)", """
                this.recipeType = recipeType; // Paper - cook speed multiplier API
        """);
        source.insert("before AbstractFurnaceBlockEntity/isLit()", """
            // CraftBukkit start - add fields and methods
            private int maxStack = MAX_STACK;
            public List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();

            public List<ItemStack> getContents() {
                return this.items;
            }

            public void onOpen(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.add(player);
            }

            public void onClose(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.remove(player);
            }

            public List<org.bukkit.entity.HumanEntity> getViewers() {
                return this.transaction;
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
        source.replace("AbstractFurnaceBlockEntity/loadAdditional(CompoundTag, HolderLookup.Provider)/call put", """
                    // Paper start - Validate ResourceLocation
                    final ResourceLocation resourceLocation = ResourceLocation.tryParse(string);
                    if (resourceLocation != null) {
                        this.recipesUsed.put(ResourceKey.create(Registries.RECIPE, resourceLocation), tag.getInt(string));
                    }
                    // Paper end - Validate ResourceLocation
                }

                // Paper start - cook speed multiplier API
                if (tag.contains("Paper.CookSpeedMultiplier")) {
                    this.cookSpeedMultiplier = tag.getDouble("Paper.CookSpeedMultiplier");
        """);
        source.insert("tail AbstractFurnaceBlockEntity/loadAdditional(CompoundTag, HolderLookup.Provider)", """
                // Paper end - cook speed multiplier API
        """);
        source.insert("before AbstractFurnaceBlockEntity/saveAdditional(CompoundTag, HolderLookup.Provider)/access items", """
                tag.putDouble("Paper.CookSpeedMultiplier", this.cookSpeedMultiplier); // Paper - cook speed multiplier API
        """);
        source.replace("AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/call fuelValues", """
                        // CraftBukkit start
                        org.bukkit.craftbukkit.inventory.CraftItemStack fuel = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack);

                        org.bukkit.event.inventory.FurnaceBurnEvent furnaceBurnEvent = new org.bukkit.event.inventory.FurnaceBurnEvent(
                            org.bukkit.craftbukkit.block.CraftBlock.at(level, pos),
                            fuel,
                            furnace.getBurnDuration(level.fuelValues(), itemStack)
                        );
                        if (!furnaceBurnEvent.callEvent()) return;
                        // CraftBukkit end

                        furnace.litTimeRemaining = furnaceBurnEvent.getBurnTime(); // CraftBukkit - respect event output
        """);
        source.replace("after AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/access litTotalTime", "after AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/call isLit [5/9]", """
                        if (furnace.isLit() && furnaceBurnEvent.isBurning()) { // CraftBukkit - respect event output
        """);
        source.replace("before AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/if [6/13]", "before AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/item", """
                            if (flag2 && furnaceBurnEvent.willConsumeFuel()) { // Paper - add consumeFuel to FurnaceBurnEvent
        """);
        source.insert("before AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/postfix_increment", """
                        // CraftBukkit start
                        if (recipeHolder != null && furnace.cookingTimer == 0) {
                            org.bukkit.craftbukkit.inventory.CraftItemStack source = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(furnace.items.get(0));
                            org.bukkit.inventory.CookingRecipe<?> recipe = (org.bukkit.inventory.CookingRecipe<?>) recipeHolder.toBukkitRecipe();

                            org.bukkit.event.inventory.FurnaceStartSmeltEvent event = new org.bukkit.event.inventory.FurnaceStartSmeltEvent(
                                org.bukkit.craftbukkit.block.CraftBlock.at(level, pos),
                                source,
                                recipe,
                                getTotalCookTime(level, furnace, furnace.recipeType, furnace.cookSpeedMultiplier) // Paper - cook speed multiplier API
                            );
                            event.callEvent();

                            furnace.cookingTotalTime = event.getTotalCookTime();
                        }
                        // CraftBukkit end

        """);
        source.replace("AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/equal_to", """
                        if (furnace.cookingTimer >= furnace.cookingTotalTime) { // Paper - cook speed multiplier API
        """);
        source.replace("before AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/use getTotalCookTime", "after AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/use burn", """
                            furnace.cookingTotalTime = getTotalCookTime(level, furnace, furnace.recipeType, furnace.cookSpeedMultiplier); // Paper - cook speed multiplier API
                            if (burn(level.registryAccess(), recipeHolder, singleRecipeInput, furnace.items, maxStackSize, level, furnace.worldPosition)) { // CraftBukkit
        """);
        source.replace("AbstractFurnaceBlockEntity/burn(RegistryAccess, RecipeHolder<? extends AbstractCookingRecipe>, SingleRecipeInput, NonNullList<ItemStack>, int)/maxStackSize", """
                int maxStackSize,
                net.minecraft.world.level.Level level, // CraftBukkit
                BlockPos blockPos // CraftBukkit
        """);
        source.replace("before AbstractFurnaceBlockEntity/burn(RegistryAccess, RecipeHolder<? extends AbstractCookingRecipe>, SingleRecipeInput, NonNullList<ItemStack>, int)/itemStack", "after AbstractFurnaceBlockEntity/burn(RegistryAccess, RecipeHolder<? extends AbstractCookingRecipe>, SingleRecipeInput, NonNullList<ItemStack>, int)/itemStack2", """
                    ItemStack itemStack = items.get(0); final ItemStack ingredient = itemStack; // Paper - OBFHELPER
                    ItemStack itemStack1 = recipe.value().assemble(recipeInput, registryAccess); ItemStack result = itemStack1; // Paper - OBFHELPER
                    ItemStack itemStack2 = items.get(2); final ItemStack existingResults = itemStack2; // Paper - OBFHELPER
                    // CraftBukkit start - fire FurnaceSmeltEvent
                    org.bukkit.craftbukkit.inventory.CraftItemStack apiIngredient = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(ingredient);
                    org.bukkit.inventory.ItemStack apiResult = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(result);

                    org.bukkit.event.inventory.FurnaceSmeltEvent furnaceSmeltEvent = new org.bukkit.event.inventory.FurnaceSmeltEvent(
                        org.bukkit.craftbukkit.block.CraftBlock.at(level, blockPos),
                        apiIngredient,
                        apiResult,
                        (org.bukkit.inventory.CookingRecipe<?>) recipe.toBukkitRecipe() // Paper - Add recipe to cook events
                    );
                    if (!furnaceSmeltEvent.callEvent()) return false;

                    apiResult = furnaceSmeltEvent.getResult();
                    itemStack1 = result = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(apiResult);

                    if (!result.isEmpty()) {
                        if (existingResults.isEmpty()) {
                            items.set(2, result.copy());
                        } else if (org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(existingResults).isSimilar(apiResult)) {
                            existingResults.grow(result.getCount());
                        } else {
                            return false;
                        }
                    }

                    /*
        """);
        source.insert("after AbstractFurnaceBlockEntity/burn(RegistryAccess, RecipeHolder<? extends AbstractCookingRecipe>, SingleRecipeInput, NonNullList<ItemStack>, int)/if [2/3]", """
                    */
                    // CraftBukkit end
        """);
        source.replace("before AbstractFurnaceBlockEntity/getTotalCookTime(ServerLevel, AbstractFurnaceBlockEntity)", "after AbstractFurnaceBlockEntity/getTotalCookTime(ServerLevel, AbstractFurnaceBlockEntity)/level", """
            public static int getTotalCookTime(@Nullable ServerLevel level, AbstractFurnaceBlockEntity furnace, RecipeType<? extends AbstractCookingRecipe> recipeType, double cookSpeedMultiplier) { // Paper - cook speed multiplier API
        """);
        source.replace("before AbstractFurnaceBlockEntity/getTotalCookTime(ServerLevel, AbstractFurnaceBlockEntity)/recipe", "tail AbstractFurnaceBlockEntity/getTotalCookTime(ServerLevel, AbstractFurnaceBlockEntity)", """
                // Paper start - cook speed multiplier API
                /* Scale the recipe's cooking time to the current cookSpeedMultiplier */
                int cookTime = level != null
                    ? furnace.quickCheck.getRecipeFor(singleRecipeInput, level).map(holder -> holder.value().cookingTime()).orElse(200)
                    /* passing a null level here is safe. world is only used for map extending recipes which won't happen here */
                    : (net.minecraft.server.MinecraftServer.getServer().getRecipeManager().getRecipeFor(recipeType, singleRecipeInput, level).map(holder -> holder.value().cookingTime()).orElse(200));
                return (int) Math.ceil (cookTime / cookSpeedMultiplier);
                // Paper end - cook speed multiplier API
        """);
        source.replace("AbstractFurnaceBlockEntity/setItem(int, ItemStack)/use serverLevel", """
                    this.cookingTotalTime = getTotalCookTime(serverLevel, this, this.recipeType, this.cookSpeedMultiplier); // Paper - cook speed multiplier API
        """);
        source.replace("before AbstractFurnaceBlockEntity/awardUsedRecipesAndPopExperience(ServerPlayer)", "after AbstractFurnaceBlockEntity/awardUsedRecipesAndPopExperience(ServerPlayer)/use List", """
            public void awardUsedRecipesAndPopExperience(ServerPlayer player, ItemStack itemstack, int amount) { // CraftBukkit
                List<RecipeHolder<?>> recipesToAwardAndPopExperience = this.getRecipesToAwardAndPopExperience(player.serverLevel(), player.position(), this.worldPosition, player, itemstack, amount); // CraftBukkit - overload for exp spawn events
        """);
        source.insert("head AbstractFurnaceBlockEntity/getRecipesToAwardAndPopExperience(ServerLevel, Vec3)", """
            // CraftBukkit start
                return this.getRecipesToAwardAndPopExperience(level, popVec, this.worldPosition, null, null, 0);
            }
            public List<RecipeHolder<?>> getRecipesToAwardAndPopExperience(ServerLevel level, Vec3 popVec, BlockPos blockPos, ServerPlayer serverPlayer, ItemStack itemStack, int amount) {
            // CraftBukkit end
        """);
        source.insert("before AbstractFurnaceBlockEntity/getRecipesToAwardAndPopExperience(ServerLevel, Vec3)/call add", """
                        if (!(recipe.value() instanceof AbstractCookingRecipe)) return; // Paper - don't process non-cooking recipes
        """);
        source.replace("AbstractFurnaceBlockEntity/getRecipesToAwardAndPopExperience(ServerLevel, Vec3)/call value", """
                        createExperience(level, popVec, entry.getIntValue(), ((AbstractCookingRecipe)recipe.value()).experience(), blockPos, serverPlayer, itemStack, amount);
        """);
        source.replace("before AbstractFurnaceBlockEntity/createExperience(ServerLevel, Vec3, int, float)", "after AbstractFurnaceBlockEntity/createExperience(ServerLevel, Vec3, int, float)/level", """
            private static void createExperience(ServerLevel level, Vec3 popVec, int recipeIndex, float experience, BlockPos blockPos, ServerPlayer serverPlayer, ItemStack itemStack, int amount) { // CraftBukkit
        """);
        source.replace("before AbstractFurnaceBlockEntity/createExperience(ServerLevel, Vec3, int, float)/use level", "tail AbstractFurnaceBlockEntity/createExperience(ServerLevel, Vec3, int, float)", """
                // CraftBukkit start - fire FurnaceExtractEvent / BlockExpEvent
                org.bukkit.event.block.BlockExpEvent event;
                if (amount != 0) {
                    event = new org.bukkit.event.inventory.FurnaceExtractEvent(
                        serverPlayer.getBukkitEntity(),
                        org.bukkit.craftbukkit.block.CraftBlock.at(level, blockPos),
                        org.bukkit.craftbukkit.inventory.CraftItemType.minecraftToBukkit(itemStack.getItem()),
                        amount,
                        floor
                    );
                } else {
                    event = new org.bukkit.event.block.BlockExpEvent(
                        org.bukkit.craftbukkit.block.CraftBlock.at(level, blockPos),
                        floor
                    );
                }
                event.callEvent();
                floor = event.getExpToDrop();
                // CraftBukkit end

                ExperienceOrb.award(level, popVec, floor, org.bukkit.entity.ExperienceOrb.SpawnReason.FURNACE, serverPlayer); // Paper
        """);
        source.insert("before AbstractFurnaceBlockEntity/fillStackedContents(StackedItemContents)/use this", """
                // Paper start - don't account fuel stack (fixes MC-243057)
                stackedContents.accountStack(this.items.get(SLOT_INPUT));
                stackedContents.accountStack(this.items.get(SLOT_RESULT));
                // Paper end - don't account fuel stack (fixes MC-243057)
        """);
    }
}
