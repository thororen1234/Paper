package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LegacyUpgradeRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LegacyUpgradeRecipe/id", """
            final boolean copyNBT; // Paper
        """);
        source.insert("head LegacyUpgradeRecipe/<init>(ResourceLocation, Ingredient, Ingredient, ItemStack)", """
                // Paper start
                this(id, base, addition, result, true);
            }
            public LegacyUpgradeRecipe(ResourceLocation id, Ingredient base, Ingredient addition, ItemStack result, boolean copyNBT) {
                this.copyNBT = copyNBT;
                // Paper end
        """);
        source.insert("after LegacyUpgradeRecipe/assemble(Container, RegistryAccess)/itemstack", """
                if (this.copyNBT) { // Paper - copy nbt conditionally
        """);
        source.insert("after LegacyUpgradeRecipe/assemble(Container, RegistryAccess)/if", """
                } // Paper
        """);
        source.replace("LegacyUpgradeRecipe/toBukkitRecipe()/recipe", """
                CraftSmithingRecipe recipe = new CraftSmithingRecipe(CraftNamespacedKey.fromMinecraft(this.id), result, CraftRecipe.toBukkit(this.base), CraftRecipe.toBukkit(this.addition), this.copyNBT); // Paper
        """);
    }
}
