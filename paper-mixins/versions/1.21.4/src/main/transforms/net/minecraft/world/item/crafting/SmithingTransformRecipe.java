package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SmithingTransformRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SmithingTransformRecipe/placementInfo", """
            final boolean copyDataComponents; // Paper - Option to prevent data components copy
        """);
        source.insert("head SmithingTransformRecipe/<init>(Optional<Ingredient>, Optional<Ingredient>, Optional<Ingredient>, ItemStack)", """
                // Paper start - Option to prevent data components copy
                this(template, base, addition, result, true);
            }
            public SmithingTransformRecipe(Optional<Ingredient> template, Optional<Ingredient> base, Optional<Ingredient> addition, ItemStack result, boolean copyDataComponents) {
                this.copyDataComponents = copyDataComponents;
                // Paper end - Option to prevent data components copy
        """);
        source.insert("before SmithingTransformRecipe/assemble(SmithingRecipeInput, HolderLookup.Provider)/call applyComponents", """
                if (this.copyDataComponents) { // Paper - Option to prevent data components copy
        """);
        source.insert("before SmithingTransformRecipe/assemble(SmithingRecipeInput, HolderLookup.Provider)/return", """
                } // Paper - Option to prevent data components copy
        """);
        source.insert("before SmithingTransformRecipe/Serializer", """
            // CraftBukkit start
            @Override
            public org.bukkit.inventory.Recipe toBukkitRecipe(org.bukkit.NamespacedKey id) {
                org.bukkit.craftbukkit.inventory.CraftItemStack result = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(this.result);

                org.bukkit.craftbukkit.inventory.CraftSmithingTransformRecipe recipe = new org.bukkit.craftbukkit.inventory.CraftSmithingTransformRecipe(id, result, org.bukkit.craftbukkit.inventory.CraftRecipe.toBukkit(this.template), org.bukkit.craftbukkit.inventory.CraftRecipe.toBukkit(this.base), org.bukkit.craftbukkit.inventory.CraftRecipe.toBukkit(this.addition), this.copyDataComponents); // Paper - Option to prevent data components copy

                return recipe;
            }
            // CraftBukkit end

        """);
    }
}
