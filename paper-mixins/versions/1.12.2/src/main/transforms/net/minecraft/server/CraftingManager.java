package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CraftingManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CraftingManager/init()/new RecipeArmorDye", """
                    CraftingManager.c = 0; // Reset recipe ID count
        """);
        source.insert("before CraftingManager/a(MinecraftKey, IRecipe)/call a", """
                    irecipe.setKey(minecraftkey); // CraftBukkit
        """);
        source.insert("after CraftingManager/craft(InventoryCrafting, World)/call hasNext", """
                        inventorycrafting.currentRecipe = null; // CraftBukkit - Clear recipe when no recipe is found
        """);
        source.insert("before CraftingManager/craft(InventoryCrafting, World)/call craftItem", """
                inventorycrafting.currentRecipe = irecipe; // CraftBukkit
        """);
        source.insert("after CraftingManager/b(InventoryCrafting, World)/call hasNext", """
                        inventorycrafting.currentRecipe = null; // CraftBukkit - Clear recipe when no recipe is found
        """);
        source.insert("before CraftingManager/b(InventoryCrafting, World)/return [2/2]", """
                inventorycrafting.currentRecipe = irecipe; // CraftBukkit
        """);
        source.replace("head CraftingManager/a(IRecipe)", "tail CraftingManager/a(IRecipe)", """
                return CraftingManager.recipes.a(irecipe); // CraftBukkit - decompile error
        """);
    }
}
