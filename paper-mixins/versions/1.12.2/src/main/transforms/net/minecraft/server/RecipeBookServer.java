package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeBookServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RecipeBookServer/c()/use irecipe", """
                    // Paper start - ignore missing recipes
                    MinecraftKey key = CraftingManager.recipes.b(irecipe);
                    if (key == null) continue;
                    nbttaglist.add(new NBTTagString(key.toString()));
                    // Paper end
        """);
        source.replace("RecipeBookServer/c()/irecipe1", """
                    // Paper start - ignore missing recipes
                    IRecipe irecipe = (IRecipe) iterator1.next();
        """);
        source.replace("RecipeBookServer/c()/use irecipe1", """
                    MinecraftKey key = CraftingManager.recipes.b(irecipe);
                    if (key == null) continue;
                    nbttaglist1.add(new NBTTagString(key.toString()));
                    // Paper end
        """);
    }
}
