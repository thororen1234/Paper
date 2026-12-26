package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShapelessRecipes implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ShapelessRecipes", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.craftbukkit.inventory.CraftShapelessRecipe;
        // CraftBukkit end

        """);
        source.replace("ShapelessRecipes/result", """
            public final ItemStack result; // Spigot
        """);
        source.insert("after ShapelessRecipes/<init>(ItemStack, List<ItemStack>)", """

            // CraftBukkit start
            @SuppressWarnings("unchecked")
            public org.bukkit.inventory.ShapelessRecipe toBukkitRecipe() {
                CraftItemStack result = CraftItemStack.asCraftMirror(this.result);
                CraftShapelessRecipe recipe = new CraftShapelessRecipe(result, this);
                for (ItemStack stack : (List<ItemStack>) this.ingredients) {
                    if (stack != null) {
                        recipe.addIngredient(org.bukkit.craftbukkit.util.CraftMagicNumbers.getMaterial(stack.getItem()), stack.getData());
                    }
                }
                return recipe;
            }
            // CraftBukkit end
        """);
        source.insert("tail ShapelessRecipes", """

            // Spigot start
            public java.util.List<ItemStack> getIngredients()
            {
                return java.util.Collections.unmodifiableList( ingredients );
            }
            // Spigot end
        """);
    }
}
