package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractFurnaceBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AbstractFurnaceBlockEntity/cookingProgress", """
            public double cookSpeedMultiplier = 1.0; // Paper - cook speed multiplier API
        """);
        source.insert("after AbstractFurnaceBlockEntity/quickCheck", """
            public final RecipeType<? extends AbstractCookingRecipe> recipeType; // Paper - cook speed multiplier API
        """);
        source.insert("tail AbstractFurnaceBlockEntity/<init>(BlockEntityType<?>, BlockPos, BlockState, RecipeType<? extends AbstractCookingRecipe>)", """
                this.recipeType = recipeType; // Paper - cook speed multiplier API
        """);
        source.replace("AbstractFurnaceBlockEntity/loadAdditional(CompoundTag, HolderLookup.Provider)/use s", """
                    // Paper start - Validate ResourceLocation
                    final ResourceLocation resourceLocation = ResourceLocation.tryParse(s);
                    if (resourceLocation != null) {
                        this.recipesUsed.put(ResourceKey.create(Registries.RECIPE, resourceLocation), nbttagcompound1.getInt(s));
                    }
        """);
        source.insert("tail AbstractFurnaceBlockEntity/loadAdditional(CompoundTag, HolderLookup.Provider)", """
                // Paper start - cook speed multiplier API
                if (nbt.contains("Paper.CookSpeedMultiplier")) {
                    this.cookSpeedMultiplier = nbt.getDouble("Paper.CookSpeedMultiplier");
                }
                // Paper end - cook speed multiplier API
        """);
        source.insert("before AbstractFurnaceBlockEntity/saveAdditional(CompoundTag, HolderLookup.Provider)/access items", """
                nbt.putDouble("Paper.CookSpeedMultiplier", this.cookSpeedMultiplier); // Paper - cook speed multiplier API
        """);
        source.replace("before AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/if [9/16]", "before AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/item", """
                            if (flag3 && furnaceBurnEvent.willConsumeFuel()) { // Paper - add consumeFuel to FurnaceBurnEvent
        """);
        source.replace("AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/event", """
                            FurnaceStartSmeltEvent event = new FurnaceStartSmeltEvent(CraftBlock.at(world, pos), source, recipe, AbstractFurnaceBlockEntity.getTotalCookTime(world, blockEntity, blockEntity.recipeType, blockEntity.cookSpeedMultiplier)); // Paper - cook speed multiplier API
        """);
        source.replace("after AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/prefix_increment", "after AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/equal_to [3/3]", """
                        if (blockEntity.cookingProgress >= blockEntity.cookingTotalTime) { // Paper - cook speed multiplier API
        """);
        source.replace("before AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/use world [9/12]", "before AbstractFurnaceBlockEntity/serverTick(ServerLevel, BlockPos, BlockState, AbstractFurnaceBlockEntity)/call burn", """
                            blockEntity.cookingTotalTime = AbstractFurnaceBlockEntity.getTotalCookTime(world, blockEntity, blockEntity.recipeType, blockEntity.cookSpeedMultiplier); // Paper - cook speed multiplier API
        """);
        source.replace("AbstractFurnaceBlockEntity/burn(Level, BlockPos, RegistryAccess, RecipeHolder<? extends AbstractCookingRecipe>, SingleRecipeInput, NonNullList<ItemStack>, int)/call at", """
                    FurnaceSmeltEvent furnaceSmeltEvent = new FurnaceSmeltEvent(CraftBlock.at(world, blockposition), source, result, (org.bukkit.inventory.CookingRecipe<?>) recipeholder.toBukkitRecipe()); // Paper - Add recipe to cook events
        """);
        source.replace("before AbstractFurnaceBlockEntity/getTotalCookTime(ServerLevel, AbstractFurnaceBlockEntity)", "after AbstractFurnaceBlockEntity/getTotalCookTime(ServerLevel, AbstractFurnaceBlockEntity)/if", """
            public static int getTotalCookTime(@Nullable ServerLevel world, AbstractFurnaceBlockEntity furnace, RecipeType<? extends AbstractCookingRecipe> recipeType, double cookSpeedMultiplier) { // Paper - cook speed multiplier API
        """);
        source.replace("before AbstractFurnaceBlockEntity/getTotalCookTime(ServerLevel, AbstractFurnaceBlockEntity)/call map", "tail AbstractFurnaceBlockEntity/getTotalCookTime(ServerLevel, AbstractFurnaceBlockEntity)", """
                // Paper start - cook speed multiplier API
                /* Scale the recipe's cooking time to the current cookSpeedMultiplier */
                int cookTime = world != null ? furnace.quickCheck.getRecipeFor(singlerecipeinput, world).map(holder -> holder.value().cookingTime()).orElse(200) : (net.minecraft.server.MinecraftServer.getServer().getRecipeManager().getRecipeFor(recipeType, singlerecipeinput, world /* passing a null level here is safe. world is only used for map extending recipes which won't happen here */).map(holder -> holder.value().cookingTime()).orElse(200));
                return (int) Math.ceil (cookTime / cookSpeedMultiplier);
                // Paper end - cook speed multiplier API
        """);
        source.replace("AbstractFurnaceBlockEntity/setItem(int, ItemStack)/use worldserver", """
                        this.cookingTotalTime = AbstractFurnaceBlockEntity.getTotalCookTime(worldserver, this, this.recipeType, this.cookSpeedMultiplier); // Paper - cook speed multiplier API
        """);
        source.replace("after AbstractFurnaceBlockEntity/setItem(int, ItemStack)/if [1/2]", "tail AbstractFurnaceBlockEntity/setItem(int, ItemStack)", "");
        source.insert("before AbstractFurnaceBlockEntity/getRecipesToAwardAndPopExperience(ServerLevel, Vec3, BlockPos, ServerPlayer, ItemStack, int)/call add", """
                        if (!(recipeholder.value() instanceof AbstractCookingRecipe)) return; // Paper - don't process non-cooking recipes
        """);
        source.replace("before AbstractFurnaceBlockEntity/createExperience(ServerLevel, Vec3, int, float, BlockPos, net.minecraft.world.entity.player.Player, ItemStack, int)/use vec3d", "tail AbstractFurnaceBlockEntity/createExperience(ServerLevel, Vec3, int, float, BlockPos, net.minecraft.world.entity.player.Player, ItemStack, int)", """
                ExperienceOrb.award(worldserver, vec3d, j, org.bukkit.entity.ExperienceOrb.SpawnReason.FURNACE, entityhuman); // Paper
        """);
        source.replace("before AbstractFurnaceBlockEntity/fillStackedContents(StackedItemContents)/iterator", "after AbstractFurnaceBlockEntity/fillStackedContents(StackedItemContents)/while_loop", """
                // Paper start - don't account fuel stack (fixes MC-243057)
                finder.accountStack(this.items.get(SLOT_INPUT));
                finder.accountStack(this.items.get(SLOT_RESULT));
                // Paper end
        """);
    }
}
