package io.papermc.paper.transforms.net.minecraft.stats;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerRecipeBook implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerRecipeBook/addRecipes(Collection<RecipeHolder<?>>, ServerPlayer)/access known", """
                    if (!this.known.contains(resourceKey) && !recipeHolder.value().isSpecial() && org.bukkit.craftbukkit.event.CraftEventFactory.handlePlayerRecipeListUpdateEvent(player, resourceKey.location())) { // CraftBukkit
        """);
        source.replace("ServerRecipeBook/addRecipes(Collection<RecipeHolder<?>>, ServerPlayer)/call isEmpty", """
                if (!list.isEmpty() && player.connection != null) { // SPIGOT-4478 during PlayerLoginEvent
        """);
        source.replace("ServerRecipeBook/removeRecipes(Collection<RecipeHolder<?>>, ServerPlayer)/call isEmpty", """
                if (!list.isEmpty() && player.connection != null) { // SPIGOT-4478 during PlayerLoginEvent
        """);
    }
}
