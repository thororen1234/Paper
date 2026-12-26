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
        source.replace("head SmithingTrimRecipe/assemble(SmithingRecipeInput, HolderLookup.Provider)/block", "tail SmithingTrimRecipe/assemble(SmithingRecipeInput, HolderLookup.Provider)", """
                return applyTrim(registries, input.base(), input.addition(), input.template(), this.copyDataComponents); // Paper - Option to prevent data components copy
        """);
        source.insert("head SmithingTrimRecipe/applyTrim(HolderLookup.Provider, ItemStack, ItemStack, ItemStack)", """
                // Paper start - Option to prevent data components copy
                return applyTrim(registries, base, addition, template, true);
            }
            public static ItemStack applyTrim(HolderLookup.Provider registries, ItemStack base, ItemStack addition, ItemStack template, boolean copyDataComponents) {
                // Paper end - Option to prevent data components copy
        """);
        source.replace("SmithingTrimRecipe/applyTrim(HolderLookup.Provider, ItemStack, ItemStack, ItemStack)/itemStack", """
                        ItemStack itemStack = copyDataComponents ? base.copyWithCount(1) : new ItemStack(base.getItem(), 1); // Paper - Option to prevent data components copy
        """);
        source.insert("before SmithingTrimRecipe/Serializer", """
            // CraftBukkit start
            @Override
            public org.bukkit.inventory.Recipe toBukkitRecipe(org.bukkit.NamespacedKey id) {
                return new org.bukkit.craftbukkit.inventory.CraftSmithingTrimRecipe(id, org.bukkit.craftbukkit.inventory.CraftRecipe.toBukkit(this.template), org.bukkit.craftbukkit.inventory.CraftRecipe.toBukkit(this.base), org.bukkit.craftbukkit.inventory.CraftRecipe.toBukkit(this.addition), this.copyDataComponents); // Paper - Option to prevent data components copy
            }
            // CraftBukkit end

        """);
    }
}
