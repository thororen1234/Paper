package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CraftingManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after CraftingManager/b", "before CraftingManager/e", """
            public it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap<MinecraftKey, IRecipe> recipes = new it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap<>(); // CraftBukkit
        """);
        source.insert("head CraftingManager/a(IRecipe)", """
                org.spigotmc.AsyncCatcher.catchOp("Recipe Add"); // Spigot
        """);
        source.replace("CraftingManager/a(IRecipe)/call put", """
                    this.recipes.putAndMoveToFirst(irecipe.getKey(), irecipe); // CraftBukkit - SPIGOT-4638: last recipe gets priority
        """);
        source.insert("after CraftingManager/craft(IInventory, World)/call hasNext", """
                        iinventory.setCurrentRecipe(null); // CraftBukkit - Clear recipe when no recipe is found
        """);
        source.insert("before CraftingManager/craft(IInventory, World)/call craftItem", """
                iinventory.setCurrentRecipe(irecipe); // CraftBukkit
        """);
        source.insert("after CraftingManager/b(IInventory, World)/call hasNext", """
                        iinventory.setCurrentRecipe(null); // CraftBukkit - Clear recipe when no recipe is found
        """);
        source.insert("before CraftingManager/b(IInventory, World)/return [2/2]", """
                iinventory.setCurrentRecipe(irecipe); // CraftBukkit
        """);
    }
}
