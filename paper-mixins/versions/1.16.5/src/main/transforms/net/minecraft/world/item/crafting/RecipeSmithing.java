package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeSmithing implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access World", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.craftbukkit.inventory.CraftRecipe;
        import org.bukkit.craftbukkit.inventory.CraftSmithingRecipe;
        import org.bukkit.craftbukkit.util.CraftNamespacedKey;
        import org.bukkit.inventory.Recipe;
        // CraftBukkit end
        """);
        source.insert("before RecipeSmithing/a/modifiers", """
            // CraftBukkit start
            @Override
            public Recipe toBukkitRecipe() {
                CraftItemStack result = CraftItemStack.asCraftMirror(this.c);

                CraftSmithingRecipe recipe = new CraftSmithingRecipe(CraftNamespacedKey.fromMinecraft(this.d), result, CraftRecipe.toBukkit(this.a), CraftRecipe.toBukkit(this.b));

                return recipe;
            }
            // CraftBukkit end

        """);
    }
}
