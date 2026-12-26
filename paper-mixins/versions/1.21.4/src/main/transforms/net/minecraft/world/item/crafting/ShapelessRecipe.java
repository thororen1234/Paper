package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShapelessRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ShapelessRecipe/getSerializer()", """
            // CraftBukkit start
            @Override
            public org.bukkit.inventory.ShapelessRecipe toBukkitRecipe(org.bukkit.NamespacedKey id) {
                org.bukkit.craftbukkit.inventory.CraftItemStack result = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(this.result);
                org.bukkit.craftbukkit.inventory.CraftShapelessRecipe recipe = new org.bukkit.craftbukkit.inventory.CraftShapelessRecipe(id, result, this);
                recipe.setGroup(this.group);
                recipe.setCategory(org.bukkit.craftbukkit.inventory.CraftRecipe.getCategory(this.category()));

                for (Ingredient list : this.ingredients) {
                    recipe.addIngredient(org.bukkit.craftbukkit.inventory.CraftRecipe.toBukkit(list));
                }
                return recipe;
            }
            // CraftBukkit end

        """);
        source.insert("before ShapelessRecipe/matches(CraftingInput, Level)/if", """
                // Paper start - Improve exact choice recipe ingredients & unwrap ternary
        """);
        source.replace("after ShapelessRecipe/matches(CraftingInput, Level)/boolean_literal", "after ShapelessRecipe/matches(CraftingInput, Level)/null_literal", "");
        source.insert("tail ShapelessRecipe/matches(CraftingInput, Level)", """
                if (input.size() == 1 && this.ingredients.size() == 1) {
                    return this.ingredients.getFirst().test(input.getItem(0));
                }
                input.stackedContents().initializeExtras(this, input);
                boolean canCraft = input.stackedContents().canCraft(this, null);
                input.stackedContents().resetExtras();
                return canCraft;
                // Paper end - Improve exact choice recipe ingredients & unwrap ternary
        """);
    }
}
