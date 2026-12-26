package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShapelessRecipes implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Iterator", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.craftbukkit.inventory.CraftShapelessRecipe;
        // CraftBukkit end
        """);
        source.insert("after ShapelessRecipes/c", """
            // CraftBukkit start
            public MinecraftKey key;

            @Override
            public void setKey(MinecraftKey key) {
                this.key = key;
            }
            // CraftBukkit end
        """);
        source.insert("after ShapelessRecipes/<init>(String, ItemStack, NonNullList<RecipeItemStack>)", """

            // CraftBukkit start
            @SuppressWarnings("unchecked")
            public org.bukkit.inventory.ShapelessRecipe toBukkitRecipe() {
                CraftItemStack result = CraftItemStack.asCraftMirror(this.result);
                CraftShapelessRecipe recipe = new CraftShapelessRecipe(result, this);
                for (RecipeItemStack list : this.ingredients) {
                    if (list != null) {
                        net.minecraft.server.ItemStack stack = list.choices[0];
                        recipe.addIngredient(org.bukkit.craftbukkit.util.CraftMagicNumbers.getMaterial(stack.getItem()), (list.choices.length) > 1 ? 32767 : stack.getData());
                    }
                }
                return recipe;
            }
            // CraftBukkit end
        """);
    }
}
