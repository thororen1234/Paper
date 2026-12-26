package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SmithingTransformRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SmithingTransformRecipe/result", """
            final boolean copyDataComponents; // Paper - Option to prevent data components copy
        """);
        source.insert("head SmithingTransformRecipe/<init>(Ingredient, Ingredient, Ingredient, ItemStack)", """
                // Paper start - Option to prevent data components copy
                this(template, base, addition, result, true);
            }
            public SmithingTransformRecipe(Ingredient template, Ingredient base, Ingredient addition, ItemStack result, boolean copyDataComponents) {
                this.copyDataComponents = copyDataComponents;
                // Paper end - Option to prevent data components copy
        """);
        source.insert(
            //? if >= 1.21.1 {
            "before SmithingTransformRecipe/assemble(SmithingRecipeInput, HolderLookup.Provider)/expression_statement",
            //?} else {
            /*"before SmithingTransformRecipe/assemble(Container, HolderLookup.Provider)/expression_statement",
            *///?}
            """
                if (this.copyDataComponents) { // Paper - Option to prevent data components copy
        """);
        source.insert(
            //? if >= 1.21.1 {
            "before SmithingTransformRecipe/assemble(SmithingRecipeInput, HolderLookup.Provider)/return",
            //?} else {
            /*"before SmithingTransformRecipe/assemble(Container, HolderLookup.Provider)/return",
            *///?}
            """
                } // Paper - Option to prevent data components copy
        """);
        source.replace("SmithingTransformRecipe/toBukkitRecipe(NamespacedKey)/recipe", """
                CraftSmithingTransformRecipe recipe = new CraftSmithingTransformRecipe(id, result, CraftRecipe.toBukkit(this.template), CraftRecipe.toBukkit(this.base), CraftRecipe.toBukkit(this.addition), this.copyDataComponents); // Paper - Option to prevent data components copy
        """);
    }
}
