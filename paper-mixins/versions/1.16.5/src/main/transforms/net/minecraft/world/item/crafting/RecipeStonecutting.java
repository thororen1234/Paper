package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeStonecutting implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access World", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.craftbukkit.inventory.CraftRecipe;
        import org.bukkit.craftbukkit.inventory.CraftStonecuttingRecipe;
        import org.bukkit.craftbukkit.util.CraftNamespacedKey;
        import org.bukkit.inventory.Recipe;
        // CraftBukkit end
        """);
        source.insert("tail RecipeStonecutting", """

            // CraftBukkit start
            @Override
            public Recipe toBukkitRecipe() {
                CraftItemStack result = CraftItemStack.asCraftMirror(this.result);

                CraftStonecuttingRecipe recipe = new CraftStonecuttingRecipe(CraftNamespacedKey.fromMinecraft(this.key), result, CraftRecipe.toBukkit(this.ingredient));
                recipe.setGroup(this.group);

                return recipe;
            }
            // CraftBukkit end
        """);
    }
}
