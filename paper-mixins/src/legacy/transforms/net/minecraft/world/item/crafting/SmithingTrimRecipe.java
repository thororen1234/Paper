package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SmithingTrimRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SmithingTrimRecipe/addition", """
            final boolean copyDataComponents; // Paper - Option to prevent data components copy
        """);
        source.insert("head SmithingTrimRecipe/<init>(Ingredient, Ingredient, Ingredient)", """
                // Paper start - Option to prevent data components copy
                this(template, base, addition, true);
            }
            public SmithingTrimRecipe(Ingredient template, Ingredient base, Ingredient addition, boolean copyDataComponents) {
                this.copyDataComponents = copyDataComponents;
                // Paper end - Option to prevent data components copy
        """);
        source.replace(
            //? if >= 1.21.1 {
            "SmithingTrimRecipe/assemble(SmithingRecipeInput, HolderLookup.Provider)/itemstack1",
            //?} else {
            /*"SmithingTrimRecipe/assemble(Container, HolderLookup.Provider)/itemstack1",
            *///?}
            """
                        ItemStack itemstack1 = this.copyDataComponents ? itemstack.copyWithCount(1) : new ItemStack(itemstack.getItem(), 1); // Paper - Option to prevent data components copy
        """);
        source.replace("after SmithingTrimRecipe/toBukkitRecipe(NamespacedKey)/id", "tail SmithingTrimRecipe/toBukkitRecipe(NamespacedKey)", """
                return new CraftSmithingTrimRecipe(id, CraftRecipe.toBukkit(this.template), CraftRecipe.toBukkit(this.base), CraftRecipe.toBukkit(this.addition), this.copyDataComponents); // Paper - Option to prevent data components copy
        """);
    }
}
