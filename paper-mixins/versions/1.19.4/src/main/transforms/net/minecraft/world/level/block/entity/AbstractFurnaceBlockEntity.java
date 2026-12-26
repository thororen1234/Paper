package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractFurnaceBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AbstractFurnaceBlockEntity/litDuration", """
            public double cookSpeedMultiplier = 1.0; // Paper - cook speed multiplier API
        """);
        source.insert("after AbstractFurnaceBlockEntity/quickCheck", """
            public final RecipeType<? extends AbstractCookingRecipe> recipeType; // Paper
        """);
        source.insert("tail AbstractFurnaceBlockEntity/<init>(BlockEntityType<?>, BlockPos, BlockState, RecipeType<? extends AbstractCookingRecipe>)", """
                this.recipeType = recipeType; // Paper
        """);
        source.insert("before AbstractFurnaceBlockEntity/getFuel()", """
            private static Map<Item, Integer> cachedBurnDurations = null; // Paper - cache burn durations
        """);
        source.insert("head AbstractFurnaceBlockEntity/getFuel()", """
                // Paper start - cache burn durations
                if(cachedBurnDurations != null) {
                    return cachedBurnDurations;
                }
                // Paper end
        """);
        source.replace("before AbstractFurnaceBlockEntity/getFuel()/return", "tail AbstractFurnaceBlockEntity/getFuel()", """
                // Paper start - cache burn durations
                cachedBurnDurations = com.google.common.collect.ImmutableMap.copyOf(map);
                return cachedBurnDurations;
                // Paper end
        """);
        source.insert("tail AbstractFurnaceBlockEntity/load(CompoundTag)", """
                // Paper start - cook speed API
                if (nbt.contains("Paper.CookSpeedMultiplier")) {
                    this.cookSpeedMultiplier = nbt.getDouble("Paper.CookSpeedMultiplier");
                }
                // Paper end
        """);
        source.insert("before AbstractFurnaceBlockEntity/saveAdditional(CompoundTag)/call saveAllItems", """
                nbt.putDouble("Paper.CookSpeedMultiplier", this.cookSpeedMultiplier); // Paper - cook speed multiplier API
        """);
        source.replace("before AbstractFurnaceBlockEntity/serverTick(Level, BlockPos, BlockState, AbstractFurnaceBlockEntity)/if [8/15]", "before AbstractFurnaceBlockEntity/serverTick(Level, BlockPos, BlockState, AbstractFurnaceBlockEntity)/item", """
                            if (flag3 && furnaceBurnEvent.willConsumeFuel()) { // Paper
        """);
        source.replace("AbstractFurnaceBlockEntity/serverTick(Level, BlockPos, BlockState, AbstractFurnaceBlockEntity)/event", """
                            FurnaceStartSmeltEvent event = new FurnaceStartSmeltEvent(CraftBlock.at(world, pos), source, recipe, AbstractFurnaceBlockEntity.getTotalCookTime(world, blockEntity.recipeType, blockEntity, blockEntity.cookSpeedMultiplier)); // Paper - cook speed multiplier API
        """);
        source.replace("after AbstractFurnaceBlockEntity/serverTick(Level, BlockPos, BlockState, AbstractFurnaceBlockEntity)/prefix_increment", "head AbstractFurnaceBlockEntity/serverTick(Level, BlockPos, BlockState, AbstractFurnaceBlockEntity)/block [15/19]", """
                        if (blockEntity.cookingProgress >= blockEntity.cookingTotalTime) { // Paper - cook speed multiplier API
        """);
        source.replace("after AbstractFurnaceBlockEntity/serverTick(Level, BlockPos, BlockState, AbstractFurnaceBlockEntity)/assignment [8/13]", "before AbstractFurnaceBlockEntity/serverTick(Level, BlockPos, BlockState, AbstractFurnaceBlockEntity)/call burn", """
                            blockEntity.cookingTotalTime = AbstractFurnaceBlockEntity.getTotalCookTime(world, blockEntity.recipeType, blockEntity, blockEntity.cookSpeedMultiplier); // Paper
        """);
        source.replace("AbstractFurnaceBlockEntity/burn(Level, BlockPos, RegistryAccess, Recipe<?>, NonNullList<ItemStack>, int)/call at", """
                    FurnaceSmeltEvent furnaceSmeltEvent = new FurnaceSmeltEvent(CraftBlock.at(world, blockposition), source, result, (org.bukkit.inventory.CookingRecipe<?>) irecipe.toBukkitRecipe()); // Paper
        """);
        source.replace("before AbstractFurnaceBlockEntity/getTotalCookTime(Level, AbstractFurnaceBlockEntity)", "tail AbstractFurnaceBlockEntity/getTotalCookTime(Level, AbstractFurnaceBlockEntity)", """
            // Paper start
            public static int getTotalCookTime(@Nullable Level world, RecipeType<? extends AbstractCookingRecipe> recipeType, AbstractFurnaceBlockEntity furnace, double cookSpeedMultiplier) {
                /* Scale the recipe's cooking time to the current cookSpeedMultiplier */
                int cookTime = world != null ? furnace.quickCheck.getRecipeFor(furnace, world).map(AbstractCookingRecipe::getCookingTime).orElse(200) : (net.minecraft.server.MinecraftServer.getServer().getRecipeManager().getRecipeFor(recipeType, furnace, world /* passing a null level here is safe. world is only used for map extending recipes which won't happen here */).map(AbstractCookingRecipe::getCookingTime).orElse(200));
                return (int) Math.ceil (cookTime / cookSpeedMultiplier);
        """);
        source.insert("after AbstractFurnaceBlockEntity/getTotalCookTime(Level, AbstractFurnaceBlockEntity)", """
            // Paper end
        """);
        source.replace("after AbstractFurnaceBlockEntity/setItem(int, ItemStack)/equal_to", "after AbstractFurnaceBlockEntity/setItem(int, ItemStack)/call getTotalCookTime", """
                    this.cookingTotalTime = AbstractFurnaceBlockEntity.getTotalCookTime(this.level, this.recipeType, this, this.cookSpeedMultiplier); // Paper
        """);
        source.insert("after AbstractFurnaceBlockEntity/getRecipesToAwardAndPopExperience(ServerLevel, Vec3, BlockPos, ServerPlayer, ItemStack, int)/irecipe", """
                        if (!(irecipe instanceof AbstractCookingRecipe)) return; // Paper - don't process non-cooking recipes
        """);
        source.replace("before AbstractFurnaceBlockEntity/createExperience(ServerLevel, Vec3, int, float, BlockPos, net.minecraft.world.entity.player.Player, ItemStack, int)/call award", "tail AbstractFurnaceBlockEntity/createExperience(ServerLevel, Vec3, int, float, BlockPos, net.minecraft.world.entity.player.Player, ItemStack, int)", """
                ExperienceOrb.award(worldserver, vec3d, j, org.bukkit.entity.ExperienceOrb.SpawnReason.FURNACE, entityhuman); // Paper
        """);
        source.replace("after AbstractFurnaceBlockEntity/fillStackedContents(StackedContents)/finder", "after AbstractFurnaceBlockEntity/fillStackedContents(StackedContents)/while_loop", """
                // Paper start - don't account fuel stack (fixes MC-243057)
                finder.accountStack(this.items.get(SLOT_INPUT));
                finder.accountStack(this.items.get(SLOT_RESULT));
                // Paper end
        """);
    }
}
