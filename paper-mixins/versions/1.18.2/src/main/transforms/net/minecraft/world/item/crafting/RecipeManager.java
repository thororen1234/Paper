package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after RecipeManager/apply(Map<ResourceLocation, JsonElement>, ResourceManager, ProfilerFiller)/entry1", "after RecipeManager/apply(Map<ResourceLocation, JsonElement>, ResourceManager, ProfilerFiller)/use entry1", """
                    return entry1.getValue(); // CraftBukkit // Paper - decompile fix - *shrugs internally* // todo: is this needed anymore?
        """);
        source.replace("before RecipeManager/replaceRecipes(Iterable<Recipe<?>>)/map1", "before RecipeManager/replaceRecipes(Iterable<Recipe<?>>)/return", """
                    Map<ResourceLocation, Recipe<?>> map1 = (Map) map.computeIfAbsent(irecipe.getType(), (recipes_) -> { // Paper - remap fix
        """);
    }
}
