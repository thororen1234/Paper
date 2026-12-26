package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SmithingTrimRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SmithingTrimRecipe/placementInfo", """
            final boolean copyDataComponents; // Paper - Option to prevent data components copy
        """);
        source.insert("head SmithingTrimRecipe/<init>(Optional<Ingredient>, Optional<Ingredient>, Optional<Ingredient>)", """
                // Paper start - Option to prevent data components copy
                this(template, base, addition, true);
            }
            public SmithingTrimRecipe(Optional<Ingredient> template, Optional<Ingredient> base, Optional<Ingredient> addition, boolean copyDataComponents) {
                this.copyDataComponents = copyDataComponents;
                // Paper end - Option to prevent data components copy
        """);
        source.replace("head SmithingTrimRecipe/assemble(SmithingRecipeInput, HolderLookup.Provider)", "tail SmithingTrimRecipe/assemble(SmithingRecipeInput, HolderLookup.Provider)", """
                return SmithingTrimRecipe.applyTrim(registries, input.base(), input.addition(), input.template(), this.copyDataComponents);
        """);
        source.insert("head SmithingTrimRecipe/applyTrim(HolderLookup.Provider, ItemStack, ItemStack, ItemStack)", """
                return applyTrim(registries, base, addition, template, true);
            }
            public static ItemStack applyTrim(HolderLookup.Provider registries, ItemStack base, ItemStack addition, ItemStack template, boolean copyDataComponents) {
        """);
        source.replace("SmithingTrimRecipe/applyTrim(HolderLookup.Provider, ItemStack, ItemStack, ItemStack)/itemstack3", """
                        ItemStack itemstack3 = copyDataComponents ? base.copyWithCount(1) : new ItemStack(base.getItem(), 1); // Paper - Option to prevent data components copy
        """);
        source.replace("head SmithingTrimRecipe/toBukkitRecipe(NamespacedKey)/block", "tail SmithingTrimRecipe/toBukkitRecipe(NamespacedKey)", """
                return new CraftSmithingTrimRecipe(id, CraftRecipe.toBukkit(this.template), CraftRecipe.toBukkit(this.base), CraftRecipe.toBukkit(this.addition), this.copyDataComponents); // Paper - Option to prevent data components copy
        """);
    }
}
