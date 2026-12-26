package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FurnaceRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access JsonObject", """
        // CraftBukkit start
        import java.util.ArrayList;
        import java.util.List;
        import org.bukkit.craftbukkit.inventory.CraftFurnaceRecipe;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.craftbukkit.inventory.CraftRecipe;
        import org.bukkit.craftbukkit.util.CraftMagicNumbers;
        import org.bukkit.craftbukkit.util.CraftNamespacedKey;
        import org.bukkit.inventory.Recipe;
        // CraftBukkit end
        """);
        source.insert("before FurnaceRecipe/a", """
            @Override
            public Recipe toBukkitRecipe() {
                CraftItemStack result = CraftItemStack.asCraftMirror(this.result);

                CraftFurnaceRecipe recipe = new CraftFurnaceRecipe(CraftNamespacedKey.fromMinecraft(this.key), result, CraftRecipe.toBukkit(this.ingredient), this.experience, this.cookingTime);
                recipe.setGroup(this.group);

                return recipe;
            }

        """);
    }
}
