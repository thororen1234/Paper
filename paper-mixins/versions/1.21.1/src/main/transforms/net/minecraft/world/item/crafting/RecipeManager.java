package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeManager/apply(Map<ResourceLocation, JsonElement>, ResourceManager, ProfilerFiller)/call info", "tail RecipeManager/apply(Map<ResourceLocation, JsonElement>, ResourceManager, ProfilerFiller)", """
                RecipeManager.LOGGER.info("Loaded {} recipes", this.byName.size()); // Paper - Improve logging and errors; log correct number of recipes
        """);
        source.replace("head RecipeManager/getRecipeFor(RecipeType<T>, I, Level, RecipeHolder<T>)", "tail RecipeManager/getRecipeFor(RecipeType<T>, I, Level, RecipeHolder<T>)", """
                // Paper start - fix upstream's complete screw up of checking last used recipe
                if (input.isEmpty()) {
                    return Optional.empty();
                } else if (recipe != null && recipe.value().matches(input, world)) {
                    return Optional.of(recipe);
                } else {
                    // CraftBukkit start
                    List<RecipeHolder<T>> list = this.byType(type).stream().filter((recipeholder1) -> {
                        return recipeholder1.value().matches(input, world);
                    }).toList();
                    return list.isEmpty() ? Optional.empty() : Optional.of(list.getLast()); // CraftBukkit - SPIGOT-4638: last recipe gets priority
                    // CraftBukkit end
                }
                // Paper end
        """);
        source.replace("head RecipeManager/getRemainingItemsFor(RecipeType<T>, I, Level)", "after RecipeManager/getRemainingItemsFor(RecipeType<T>, I, Level)/optional", """
                // Paper start - Perf: improve performance of mass crafts
                return this.getRemainingItemsFor(type, input, world, null);
            }
            public <I extends RecipeInput, T extends Recipe<I>> NonNullList<ItemStack> getRemainingItemsFor(RecipeType<T> type, I input, Level world, @Nullable RecipeHolder<T> previousRecipe) {
                Optional<RecipeHolder<T>> optional = this.getRecipeFor(type, input, world, previousRecipe);
                // Paper end - Perf: improve performance of mass crafts
        """);
    }
}
