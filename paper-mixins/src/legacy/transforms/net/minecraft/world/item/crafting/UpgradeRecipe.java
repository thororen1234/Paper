package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class UpgradeRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after UpgradeRecipe/id", """
            final boolean copyNbt; // Paper
        """);
        source.insert("head UpgradeRecipe/<init>(ResourceLocation, Ingredient, Ingredient, ItemStack)", """
                // Paper start
                this(id, base, addition, result, true);
            }
            public UpgradeRecipe(ResourceLocation id, Ingredient base, Ingredient addition, ItemStack result, boolean copyNbt) {
                this.copyNbt = copyNbt;
                // Paper end
        """);
        source.insert("after UpgradeRecipe/assemble(Container)/itemstack", """
                if (copyNbt) { // Paper - copy nbt conditionally
        """);
        source.insert("after UpgradeRecipe/assemble(Container)/if", """
                } // Paper
        """);
        source.replace("UpgradeRecipe/toBukkitRecipe()/recipe", """
                CraftSmithingRecipe recipe = new CraftSmithingRecipe(CraftNamespacedKey.fromMinecraft(this.id), result, CraftRecipe.toBukkit(this.base), CraftRecipe.toBukkit(this.addition), this.copyNbt); // Paper
        """);
    }
}
