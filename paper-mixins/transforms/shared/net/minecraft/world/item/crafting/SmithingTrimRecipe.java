package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SmithingTrimRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SmithingTrimRecipe/pattern", "    final boolean copyDataComponents; // Paper - Option to prevent data components copy\n");
        source.insert("before SmithingTrimRecipe/<init>(Recipe.CommonInfo, Ingredient, Ingredient, Ingredient, Holder<TrimPattern>)/call super", """
                // Paper start - Option to prevent data components copy
                this(commonInfo, template, base, addition, pattern, true);
            }
            public SmithingTrimRecipe(
                final Recipe.CommonInfo commonInfo, final Ingredient template, final Ingredient base, final Ingredient addition, final Holder<TrimPattern> pattern, final boolean copyDataComponents
            ) {
                // Paper end - Option to prevent data components copy
        """);
        source.insert("before SmithingTrimRecipe/<init>(Recipe.CommonInfo, Ingredient, Ingredient, Ingredient, Holder<TrimPattern>)/use template", """
                this.copyDataComponents = copyDataComponents; // Paper
        """);
        source.replace("SmithingTrimRecipe/assemble(SmithingRecipeInput)/call base", """
                return applyTrim(input.base(), input.addition(), this.pattern, this.copyDataComponents); // Paper start - Option to prevent data components copy
        """);
        source.insert("before SmithingTrimRecipe/applyTrim(ItemStack, ItemStack, Holder<TrimPattern>)/material", """
                // Paper start - Option to prevent data components copy
                return applyTrim(baseItem, materialItem, pattern, true);
            }
            public static ItemStack applyTrim(final ItemStack baseItem, final ItemStack materialItem, final Holder<TrimPattern> pattern, final boolean copyDataComponents) {
                // Paper end - Option to prevent data components copy
        """);
        source.replace("SmithingTrimRecipe/applyTrim(ItemStack, ItemStack, Holder<TrimPattern>)/call copyWithCount", """
                    ItemStack trimmedItem = copyDataComponents ? baseItem.copyWithCount(1) : new ItemStack(baseItem.getItem(), 1); // Paper - Option to prevent data components copy
        """);
        source.insert("after SmithingTrimRecipe/display()", """
            // CraftBukkit start
            @Override
            public org.bukkit.inventory.Recipe toBukkitRecipe(org.bukkit.NamespacedKey id) {
                return new org.bukkit.craftbukkit.inventory.CraftSmithingTrimRecipe(id, org.bukkit.craftbukkit.inventory.CraftRecipe.toChoice(this.template), org.bukkit.craftbukkit.inventory.CraftRecipe.toChoice(this.base), org.bukkit.craftbukkit.inventory.CraftRecipe.toChoice(this.addition), org.bukkit.craftbukkit.inventory.trim.CraftTrimPattern.minecraftHolderToBukkit(this.pattern), this.copyDataComponents); // Paper - Option to prevent data components copy
            }
            // CraftBukkit end
        """);
    }
}
