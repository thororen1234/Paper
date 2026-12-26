package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeMap/create(Iterable<RecipeHolder<?>>)/return", "tail RecipeMap/create(Iterable<RecipeHolder<?>>)", """
                // CraftBukkit start - mutable
                return new RecipeMap(com.google.common.collect.LinkedHashMultimap.create(builder.build()), com.google.common.collect.Maps.newLinkedHashMap(builder1.build()));
        """);
        source.insert("before RecipeMap/byType(RecipeType<T>)", """
            public void addRecipe(RecipeHolder<?> holder) {
                Collection<RecipeHolder<?>> recipes = this.byType.get(holder.value().getType());

                if (this.byKey.containsKey(holder.id())) {
                    throw new IllegalStateException("Duplicate recipe ignored with ID " + holder.id());
                } else {
                    recipes.add(holder);
                    this.byKey.put(holder.id(), holder);
                }
            }
            // CraftBukkit end

            // Paper start - replace removeRecipe implementation
            public <T extends RecipeInput> boolean removeRecipe(ResourceKey<Recipe<T>> mcKey) {
                //noinspection unchecked
                final RecipeHolder<Recipe<T>> remove = (RecipeHolder<Recipe<T>>) this.byKey.remove(mcKey);
                if (remove == null) {
                    return false;
                }
                final Collection<? extends RecipeHolder<? extends Recipe<T>>> recipes = this.byType(remove.value().getType());
                return recipes.remove(remove);
                // Paper end - why are you using a loop???
            }
            // Paper end - replace removeRecipe implementation

        """);
    }
}
