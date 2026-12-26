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

            private FeatureFlagSet enabledFlags;

            public void finalizeRecipeLoading() {
                this.learnableRecipes = this.recipes.values().stream().filter(r -> !r.value().isSpecial()).toList(); // Paper - refresh learnable recipes after runtime recipe changes
                if (this.enabledFlags != null) {
                    this.finalizeRecipeLoading(this.enabledFlags);

                    net.minecraft.server.MinecraftServer.getServer().getPlayerList().reloadResources();
                }
            }

        """);
        source.insert("before RecipeManager/finalizeRecipeLoading(FeatureFlagSet)/new ArrayList<>", """
                this.enabledFlags = enabledFlags;
                // CraftBukkit end
        """);
        source.replace("RecipeManager/getRecipeFor(RecipeType<T>, I, Level)/call findFirst", """
                return this.recipes.getRecipesFor(type, input, level).reduce((first, second) -> second.runtimeAddedRecipe() ? second : first); // Paper - prioritize runtime added recipes and prioritize these by insertion order.
        """);
        source.insert("before RecipeManager/createCheck(RecipeType<T>)", """
            // CraftBukkit start
            public boolean removeRecipe(ResourceKey<Recipe<?>> id) {
                boolean removed = this.recipes.removeRecipe(id);
                if (removed) {
                    this.finalizeRecipeLoading();
                }

                return removed;
            }

            public void clearRecipes() {
                this.recipes = RecipeMap.createEmpty();
                this.finalizeRecipeLoading();
            }
            // CraftBukkit end

        """);
        if (source.version().equals("26.4.1")) {
            source.insert("after RecipeManager/createCheck(RecipeType<T>)/anonymous/lastRecipe", """
                        // Paper start - track last input for correct cache invalidation
                        private @Nullable I lastInput;
                        public boolean recipeInputEqual(final I first, final I second) {
                            if (first == null) return second == null;
                            if (first.size() != second.size()) return false;
                            for (int slot = 0; slot < first.size(); slot++) {
                                if (!net.minecraft.world.item.ItemStack.isSameItemSameComponents(first.getItem(slot), second.getItem(slot))) return false;
                            }
                            return true;
                        }
                        // Paper end - track last input for correct cache invalidation
            """);
            source.replace("RecipeManager/createCheck(RecipeType<T>)/anonymous/getRecipeFor(I, ServerLevel)/call getRecipeFor", """
                            Optional<RecipeHolder<T>> result = recipeManager.getRecipeFor(type, input, level, recipeInputEqual(this.lastInput, input) ? this.lastRecipe : null); // Paper - only provide cached recipe if cache key matches
            """);
            source.insert("before RecipeManager/createCheck(RecipeType<T>)/anonymous/getRecipeFor(I, ServerLevel)/call of", """
                                this.lastInput = input; // Paper - track last input for correct cache invalidation
            """);
        }
    }
}
