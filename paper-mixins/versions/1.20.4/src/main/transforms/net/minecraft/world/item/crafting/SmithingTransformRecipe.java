package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SmithingTransformRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SmithingTransformRecipe/result", """
            final boolean copyNBT; // Paper - Option to prevent NBT copy
        """);
        source.insert("head SmithingTransformRecipe/<init>(Ingredient, Ingredient, Ingredient, ItemStack)", """
                // Paper start - Option to prevent NBT copy
                this(template, base, addition, result, true);
            }
            public SmithingTransformRecipe(Ingredient template, Ingredient base, Ingredient addition, ItemStack result, boolean copyNBT) {
                this.copyNBT = copyNBT;
                // Paper end - Option to prevent NBT copy
        """);
        source.insert("after SmithingTransformRecipe/assemble(Container, RegistryAccess)/itemstack", """
                if (this.copyNBT) { // Paper - Option to prevent NBT copy
        """);
        source.insert("after SmithingTransformRecipe/assemble(Container, RegistryAccess)/if", """
                } // Paper - Option to prevent NBT copy
        """);
        source.replace("SmithingTransformRecipe/toBukkitRecipe(NamespacedKey)/recipe", """
                CraftSmithingTransformRecipe recipe = new CraftSmithingTransformRecipe(id, result, CraftRecipe.toBukkit(this.template), CraftRecipe.toBukkit(this.base), CraftRecipe.toBukkit(this.addition), this.copyNBT); // Paper - Option to prevent NBT copy
        """);
    }
}
