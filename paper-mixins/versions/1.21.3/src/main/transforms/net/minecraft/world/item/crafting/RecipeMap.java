package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeMap/removeRecipe(ResourceKey<Recipe<?>>)", "after RecipeMap/removeRecipe(ResourceKey<Recipe<?>>)/access byKey", """
            // public boolean removeRecipe(ResourceKey<Recipe<?>> mcKey) {
            //     boolean removed = false;
            //     Iterator<RecipeHolder<?>> iter = this.byType.values().iterator();
            //     while (iter.hasNext()) {
            //         RecipeHolder<?> recipe = iter.next();
            //         if (recipe.id().equals(mcKey)) {
            //             iter.remove();
            //             removed = true;
            //         }
            //     }
            //     removed |= this.byKey.remove(mcKey) != null;
            //
            //     return removed;
            // }
            // CraftBukkit end

        """);
        source.replace("before RecipeMap/removeRecipe(ResourceKey<Recipe<?>>)/return", "tail RecipeMap/removeRecipe(ResourceKey<Recipe<?>>)", """
            // Paper start - replace removeRecipe implementation
            public <T extends RecipeInput> boolean removeRecipe(ResourceKey<Recipe<T>> mcKey) {
                //noinspection unchecked
                final RecipeHolder<Recipe<T>> remove = (RecipeHolder<Recipe<T>>) this.byKey.remove(mcKey);
                if (remove == null) {
                    return false;
                }
                final Collection<? extends RecipeHolder<? extends Recipe<T>>> recipes = this.byType(remove.value().getType());
                if (recipes.remove(remove)) {
                    return true;
                }
                return false;
                // Paper end - why are you using a loop???
        """);
        source.replace("after RecipeMap/removeRecipe(ResourceKey<Recipe<?>>)", "before RecipeMap/byType(RecipeType<T>)", """
            // Paper end - replace removeRecipe implementation

        """);
    }
}
