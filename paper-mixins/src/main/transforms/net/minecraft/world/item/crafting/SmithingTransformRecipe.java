package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SmithingTransformRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SmithingTransformRecipe/result", "    private final boolean copyDataComponents; // Paper - Option to prevent data components copy\n");
        source.insert("before SmithingTransformRecipe/<init>(Recipe.CommonInfo, Optional<Ingredient>, Ingredient, Optional<Ingredient>, ItemStackTemplate)/block", """
            ) {
            // Paper start - Option to prevent data components copy
                this(commonInfo, template, base, addition, result, true);
            }

            public SmithingTransformRecipe(
                final Recipe.CommonInfo commonInfo,
                final Optional<Ingredient> template,
                final Ingredient base,
                final Optional<Ingredient> addition,
                final ItemStackTemplate result,
                final boolean copyDataComponents
        """);
        source.insert("before SmithingTransformRecipe/<init>(Recipe.CommonInfo, Optional<Ingredient>, Ingredient, Optional<Ingredient>, ItemStackTemplate)/use template", """
                this.copyDataComponents = copyDataComponents;
            // Paper end - Option to prevent data components copy
        """);
        source.replace("SmithingTransformRecipe/assemble(SmithingRecipeInput)/call base", """
                return this.copyDataComponents ? TransmuteRecipe.createWithOriginalComponents(this.result, input.base()) : this.result.create(); // Paper - Option to prevent data components copy
        """);
        source.insert("after SmithingTransformRecipe/display()", """

            // CraftBukkit start
            @Override
            public org.bukkit.inventory.Recipe toBukkitRecipe(org.bukkit.NamespacedKey id) {
                org.bukkit.inventory.ItemStack result = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(this.result);

                return new org.bukkit.craftbukkit.inventory.CraftSmithingTransformRecipe(id, result, org.bukkit.craftbukkit.inventory.CraftRecipe.toChoice(this.template), org.bukkit.craftbukkit.inventory.CraftRecipe.toChoice(this.base), org.bukkit.craftbukkit.inventory.CraftRecipe.toChoice(this.addition), this.copyDataComponents);
            }
            // CraftBukkit end
        """);
    }
}
