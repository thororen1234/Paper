package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CraftingManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CraftingManager", """
        import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap; // CraftBukkit

        """);
        source.replace("after CraftingManager/LOGGER", "before CraftingManager/d", """
            public Map<Recipes<?>, Object2ObjectLinkedOpenHashMap<MinecraftKey, IRecipe<?>>> recipes = ImmutableMap.of(); // CraftBukkit
        """);
        source.replace("CraftingManager/a(Map<MinecraftKey, JsonElement>, IResourceManager, GameProfilerFiller)/map1", """
                // CraftBukkit start - SPIGOT-5667 make sure all types are populated and mutable
                Map<Recipes<?>, Object2ObjectLinkedOpenHashMap<MinecraftKey, IRecipe<?>>> map1 = Maps.newHashMap();
                for (Recipes<?> recipeType : IRegistry.RECIPE_TYPE) {
                    map1.put(recipeType, new Object2ObjectLinkedOpenHashMap<>());
                }
                // CraftBukkit end
        """);
        source.replace("before CraftingManager/a(Map<MinecraftKey, JsonElement>, IResourceManager, GameProfilerFiller)/call g", "before CraftingManager/a(Map<MinecraftKey, JsonElement>, IResourceManager, GameProfilerFiller)/catch", """
                        // CraftBukkit start - SPIGOT-4638: last recipe gets priority
                        (map1.computeIfAbsent(irecipe.g(), (recipes) -> {
                            return new Object2ObjectLinkedOpenHashMap<>();
                        })).putAndMoveToFirst(minecraftkey, irecipe);
                        // CraftBukkit end
        """);
        source.replace("after CraftingManager/a(Map<MinecraftKey, JsonElement>, IResourceManager, GameProfilerFiller)/entry1", "after CraftingManager/a(Map<MinecraftKey, JsonElement>, IResourceManager, GameProfilerFiller)/call build", """
                    return entry1.getValue(); // CraftBukkit // Paper - decompile fix - *shrugs internally*
        """);
        source.insert("before CraftingManager/craft(Recipes<T>, C, World)", """
            // CraftBukkit start
            public void addRecipe(IRecipe<?> irecipe) {
                org.spigotmc.AsyncCatcher.catchOp("Recipe Add"); // Spigot
                Object2ObjectLinkedOpenHashMap<MinecraftKey, IRecipe<?>> map = this.recipes.get(irecipe.g()); // CraftBukkit

                if (map.containsKey(irecipe.getKey())) {
                    throw new IllegalStateException("Duplicate recipe ignored with ID " + irecipe.getKey());
                } else {
                    map.putAndMoveToFirst(irecipe.getKey(), irecipe); // CraftBukkit - SPIGOT-4638: last recipe gets priority
                }
            }
            // CraftBukkit end

        """);
        source.replace("head CraftingManager/craft(Recipes<T>, C, World)", "after CraftingManager/craft(Recipes<T>, C, World)/call b", """
                // CraftBukkit start
                Optional<T> recipe = this.b(recipes).values().stream().flatMap((irecipe) -> {
        """);
        source.insert("tail CraftingManager/craft(Recipes<T>, C, World)", """
                c0.setCurrentRecipe(recipe.orElse(null)); // CraftBukkit - Clear recipe when no recipe is found
                // CraftBukkit end
                return recipe;
        """);
        source.replace("head CraftingManager/b(Recipes<T>)", "tail CraftingManager/b(Recipes<T>)", """
                return (Map) this.recipes.getOrDefault(recipes, new Object2ObjectLinkedOpenHashMap<>()); // CraftBukkit
        """);
        source.replace("after CraftingManager/getRecipe(MinecraftKey)/map", "after CraftingManager/getRecipe(MinecraftKey)/call get", """
                    return map.get(minecraftkey); // CraftBukkit - decompile error
        """);
        source.insert("tail CraftingManager", """

            // CraftBukkit start
            public void clearRecipes() {
                this.recipes = Maps.newHashMap();

                for (Recipes<?> recipeType : IRegistry.RECIPE_TYPE) {
                    this.recipes.put(recipeType, new Object2ObjectLinkedOpenHashMap<>());
                }
            }
            // CraftBukkit end
        """);
    }
}
