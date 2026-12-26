package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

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
        source.insert("after ShapedRecipes/<init>(int, int, ItemStack[], ItemStack)", """

            // CraftBukkit start
            public org.bukkit.inventory.ShapedRecipe toBukkitRecipe() {
                CraftItemStack result = CraftItemStack.asCraftMirror(this.result);
                CraftShapedRecipe recipe = new CraftShapedRecipe(result, this);
                switch (this.height) {
                case 1:
                    switch (this.width) {
                    case 1:
                        recipe.shape("a");
                        break;
                    case 2:
                        recipe.shape("ab");
                        break;
                    case 3:
                        recipe.shape("abc");
                        break;
                    }
                    break;
                case 2:
                    switch (this.width) {
                    case 1:
                        recipe.shape("a","b");
                        break;
                    case 2:
                        recipe.shape("ab","cd");
                        break;
                    case 3:
                        recipe.shape("abc","def");
                        break;
                    }
                    break;
                case 3:
                    switch (this.width) {
                    case 1:
                        recipe.shape("a","b","c");
                        break;
                    case 2:
                        recipe.shape("ab","cd","ef");
                        break;
                    case 3:
                        recipe.shape("abc","def","ghi");
                        break;
                    }
                    break;
                }
                char c = 'a';
                for (ItemStack stack : this.items) {
                    if (stack != null) {
                        recipe.setIngredient(c, org.bukkit.craftbukkit.util.CraftMagicNumbers.getMaterial(stack.getItem()), stack.getData());
                    }
                    c++;
                }
                return recipe;
            }
            // CraftBukkit end
        """);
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
