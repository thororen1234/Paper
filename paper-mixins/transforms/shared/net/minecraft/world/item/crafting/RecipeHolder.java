package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeHolder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RecipeHolder/id", """
        // Paper start - track runtime added recipe holders
        // This includes any recipe holder added to the server via the added net.minecraft.world.item.crafting.RecipeMap#addRecipe
        // method.
        // As vanilla recipes cannot be re-registered, no vanilla recipe holder should ever show up in the recipe manager with
        // the runtimeAddedRecipe flag marked.
        public record RecipeHolder<T extends Recipe<?>>(ResourceKey<Recipe<?>> id, T value, boolean runtimeAddedRecipe) {
            public RecipeHolder<T> asRuntimeAddedRecipe() {
                return new RecipeHolder<>(id, value, true);
            }
            public RecipeHolder(final net.minecraft.resources.ResourceKey<net.minecraft.world.item.crafting.Recipe<?>> id, final T value) {
                this(id, value, false);
            }
        // Paper end - track runtime added recipe holders

        """);
        source.insert("before RecipeHolder/equals(Object)", """
            // CraftBukkit start
            public org.bukkit.inventory.Recipe toBukkitRecipe() {
                return this.value.toBukkitRecipe(org.bukkit.craftbukkit.util.CraftNamespacedKey.fromMinecraft(this.id.identifier()));
            }
            // CraftBukkit end

        """);
    }
}
