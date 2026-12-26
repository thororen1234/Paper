package io.papermc.paper.transforms.net.minecraft.stats;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeBookServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before RecipeBookServer", """
        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit

        """);
        source.replace("before RecipeBookServer/a(Collection<IRecipe<?>>, EntityPlayer)/if", "after RecipeBookServer/a(Collection<IRecipe<?>>, EntityPlayer)/call contains", """
                    if (!this.recipes.contains(minecraftkey) && !irecipe.isComplex() && CraftEventFactory.handlePlayerRecipeListUpdateEvent(entityplayer, minecraftkey)) { // CraftBukkit
        """);
        source.insert("head RecipeBookServer/a(PacketPlayOutRecipes.Action, EntityPlayer, List<MinecraftKey>)", """
                if (entityplayer.playerConnection == null) return; // SPIGOT-4478 during PlayerLoginEvent
        """);
    }
}
