package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RecipeMap/create(HolderLookup<Recipe<?>>)/call build", """
                // CraftBukkit start - mutable
                return new RecipeMap(com.google.common.collect.LinkedHashMultimap.create(byType.build()), com.google.common.collect.Maps.newLinkedHashMap(byKey.build()));
        """);
        source.insert("before RecipeMap/byType(RecipeType<T>)", """
            public static RecipeMap createEmpty() {
                return new RecipeMap(com.google.common.collect.LinkedHashMultimap.create(), com.google.common.collect.Maps.newLinkedHashMap());
            }

            public void addRecipe(RecipeHolder<?> holder) {
                holder = holder.asRuntimeAddedRecipe(); // Mark recipes holder as added during runtime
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
            public boolean removeRecipe(ResourceKey<Recipe<?>> id) {
                final RecipeHolder<?> remove = this.byKey.remove(id);
                if (remove == null) {
                    return false;
                }
                final Collection<? extends RecipeHolder<?>> recipes = this.byType(remove.value().getType());
                return recipes.remove(remove);
            }
            // Paper end - replace removeRecipe implementation

        """);
    }
}
