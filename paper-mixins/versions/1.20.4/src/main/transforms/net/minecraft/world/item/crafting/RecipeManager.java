package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after RecipeManager/apply(Map<ResourceLocation, JsonElement>, ResourceManager, ProfilerFiller)/entry1", "after RecipeManager/apply(Map<ResourceLocation, JsonElement>, ResourceManager, ProfilerFiller)/use entry1", """
                    return entry1.getValue(); // CraftBukkit // Paper - decompile fix - *shrugs internally* // todo: is this needed anymore?
        """);
        source.replace("after RecipeManager/apply(Map<ResourceLocation, JsonElement>, ResourceManager, ProfilerFiller)/call build", "tail RecipeManager/apply(Map<ResourceLocation, JsonElement>, ResourceManager, ProfilerFiller)", """
                RecipeManager.LOGGER.info("Loaded {} recipes", this.byName.size()); // Paper - Improve logging and errors; log correct number of recipes
        """);
        source.insert("after RecipeManager/getRecipeFor(RecipeType<T>, C, Level, ResourceLocation)/conditional_and", """
                        inventory.setCurrentRecipe(recipeholder); // Paper - Perf: Improve mass crafting
        """);
        source.insert("before RecipeManager/getRecipeFor(RecipeType<T>, C, Level, ResourceLocation)/call map", """
                inventory.setCurrentRecipe(null); // Paper - Perf: Improve mass crafting;; clear before it might be set again
        """);
        source.insert("after RecipeManager/getRecipeFor(RecipeType<T>, C, Level, ResourceLocation)/call filter", """
                    inventory.setCurrentRecipe(entry.getValue()); // Paper - Perf: Improve mass crafting
        """);
        source.replace("head RecipeManager/getRemainingItemsFor(RecipeType<T>, C, Level)", "after RecipeManager/getRemainingItemsFor(RecipeType<T>, C, Level)/optional", """
                // Paper start - Perf: Improve mass crafting;; check last recipe used first
                return this.getRemainingItemsFor(type, inventory, world, null);
            }
            public <C extends Container, T extends Recipe<C>> NonNullList<ItemStack> getRemainingItemsFor(RecipeType<T> type, C inventory, Level world, @Nullable ResourceLocation firstToCheck) {
                Optional<RecipeHolder<T>> optional = firstToCheck == null ? this.getRecipeFor(type, inventory, world) : this.getRecipeFor(type, inventory, world, firstToCheck).map(Pair::getSecond);
                // Paper end - Perf: Improve mass crafting
        """);
        source.replace("before RecipeManager/replaceRecipes(Iterable<RecipeHolder<?>>)/map1", "before RecipeManager/replaceRecipes(Iterable<RecipeHolder<?>>)/return", """
                    Map<ResourceLocation, RecipeHolder<?>> map1 = (Map) map.computeIfAbsent(recipeholder.value().getType(), (recipes_) -> { // Paper - remap fix
        """);
    }
}
