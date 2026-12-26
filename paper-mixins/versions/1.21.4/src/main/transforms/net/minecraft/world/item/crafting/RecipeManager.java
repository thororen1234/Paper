package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before RecipeManager/finalizeRecipeLoading(FeatureFlagSet)", """
            // CraftBukkit start
            public void addRecipe(RecipeHolder<?> holder) {
                org.spigotmc.AsyncCatcher.catchOp("Recipe Add"); // Spigot
                this.recipes.addRecipe(holder);
                this.finalizeRecipeLoading();
            }

            private FeatureFlagSet featureflagset;

            public void finalizeRecipeLoading() {
                if (this.featureflagset != null) {
                    this.finalizeRecipeLoading(this.featureflagset);

                    net.minecraft.server.MinecraftServer.getServer().getPlayerList().reloadRecipes();
                }
            }

        """);
        source.insert("head RecipeManager/finalizeRecipeLoading(FeatureFlagSet)", """
                this.featureflagset = enabledFeatures;
                // CraftBukkit end
        """);
        source.replace("head RecipeManager/getRecipeFor(RecipeType<T>, I, Level)", "tail RecipeManager/getRecipeFor(RecipeType<T>, I, Level)", """
                // CraftBukkit start
                List<RecipeHolder<T>> list = this.recipes.getRecipesFor(recipeType, input, level).toList();
                return (list.isEmpty()) ? Optional.empty() : Optional.of(list.getLast()); // CraftBukkit - SPIGOT-4638: last recipe gets priority
                // CraftBukkit end
        """);
        source.insert("before RecipeManager/createCheck(RecipeType<T>)", """
            // CraftBukkit start
            public boolean removeRecipe(ResourceKey<Recipe<?>> mcKey) {
                boolean removed = this.recipes.removeRecipe((ResourceKey<Recipe<RecipeInput>>) (ResourceKey) mcKey); // Paper - generic fix
                if (removed) {
                    this.finalizeRecipeLoading();
                }

                return removed;
            }

            public void clearRecipes() {
                this.recipes = RecipeMap.create(java.util.Collections.emptyList());
                this.finalizeRecipeLoading();
            }
            // CraftBukkit end

        """);
    }
}
