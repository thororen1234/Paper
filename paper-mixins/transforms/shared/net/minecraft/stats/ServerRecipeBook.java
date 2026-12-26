package io.papermc.paper.transforms.net.minecraft.stats;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerRecipeBook implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ServerRecipeBook/addRecipes(Collection<RecipeHolder<?>>, ServerPlayer)/call contains", """
                        // Paper start - PlayerRecipeDiscoverEvent event
                        final org.bukkit.event.player.PlayerRecipeDiscoverEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerRecipeListUpdateEvent(player, recipe);
                        if (event.isCancelled()) continue;
                        // Paper end - PlayerRecipeDiscoverEvent event
        """);
        source.replace("ServerRecipeBook/addRecipes(Collection<RecipeHolder<?>>, ServerPlayer)/call showNotification", """
                                id, display -> recipesToAdd.add(new ClientboundRecipeBookAddPacket.Entry(display, event.shouldShowNotification(), true)) // Paper - set notification from the event
        """);
        source.replace("ServerRecipeBook/addRecipes(Collection<RecipeHolder<?>>, ServerPlayer)/call isEmpty", """
                if (!recipesToAdd.isEmpty() && player.connection != null) { // SPIGOT-4478 during PlayerLoginEvent
        """);
        source.replace("ServerRecipeBook/removeRecipes(Collection<RecipeHolder<?>>, ServerPlayer)/call isEmpty", """
                if (!recipesToRemove.isEmpty() && player.connection != null) { // SPIGOT-4478 during PlayerLoginEvent
        """);
    }
}
