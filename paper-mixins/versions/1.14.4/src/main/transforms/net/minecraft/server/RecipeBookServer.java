package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeBookServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """
        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("before RecipeBookServer/a(Collection<IRecipe<?>>, EntityPlayer)/if", "after RecipeBookServer/a(Collection<IRecipe<?>>, EntityPlayer)/call contains", """
                    if (!this.a.contains(minecraftkey) && !irecipe.isComplex() && CraftEventFactory.handlePlayerRecipeListUpdateEvent(entityplayer, minecraftkey)) { // CraftBukkit
        """);
        source.insert("head RecipeBookServer/a(PacketPlayOutRecipes.Action, EntityPlayer, List<MinecraftKey>)", """
                if (entityplayer.playerConnection == null) return; // SPIGOT-4478 during PlayerLoginEvent
        """);
        source.insert("after RecipeBookServer/save()/minecraftkey", """
                    // Paper start - ignore missing recipes
                    final Optional<? extends IRecipe<?>> recipe = this.l.a(minecraftkey);
                    if (!recipe.isPresent()) continue;
                    // Paper end
        """);
        source.insert("after RecipeBookServer/save()/minecraftkey1", """
                    // Paper start - ignore missing recipes
                    final Optional<? extends IRecipe<?>> recipe = this.l.a(minecraftkey1);
                    if (!recipe.isPresent()) continue;
                    // Paper end
        """);
    }
}
