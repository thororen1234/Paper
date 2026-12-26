package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;
import io.papermc.paper.structural.shared.ShapedRecipesEdits;

public final class ShapedRecipes implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.craftbukkit.inventory.CraftShapedRecipe;
        // CraftBukkit end
        """);
        source.replace("after ShapedRecipes/items", "before ShapedRecipes/e", """
            public ItemStack result; // Spigot
        """);
        ShapedRecipesEdits.convertToBukkit(source);
        source.insert("tail ShapedRecipes", """

            // Spigot start
            public java.util.List<ItemStack> getIngredients()
            {
                return java.util.Arrays.asList( items );
            }
            // Spigot end
        """);
    }
}
