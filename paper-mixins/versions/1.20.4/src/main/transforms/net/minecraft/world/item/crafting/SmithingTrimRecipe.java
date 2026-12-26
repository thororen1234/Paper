package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SmithingTrimRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SmithingTrimRecipe/addition", """
            final boolean copyNbt; // Paper - Option to prevent NBT copy
        """);
        source.insert("head SmithingTrimRecipe/<init>(Ingredient, Ingredient, Ingredient)", """
                // Paper start - Option to prevent NBT copy
                this(template, base, addition, true);
            }
            public SmithingTrimRecipe(Ingredient template, Ingredient base, Ingredient addition, boolean copyNbt) {
                this.copyNbt = copyNbt;
                // Paper end - Option to prevent NBT copy
        """);
        source.replace("SmithingTrimRecipe/assemble(Container, RegistryAccess)/call copy", """
                        ItemStack itemstack1 = this.copyNbt ? itemstack.copy() : new ItemStack(itemstack.getItem(), itemstack.getCount()); // Paper - Option to prevent NBT copy
        """);
        source.replace("after SmithingTrimRecipe/toBukkitRecipe(NamespacedKey)/id", "tail SmithingTrimRecipe/toBukkitRecipe(NamespacedKey)", """
                return new CraftSmithingTrimRecipe(id, CraftRecipe.toBukkit(this.template), CraftRecipe.toBukkit(this.base), CraftRecipe.toBukkit(this.addition), this.copyNbt); // Paper - Option to prevent NBT copy
        """);
    }
}
