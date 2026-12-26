package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FireworkRocketRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head FireworkRocketRecipe/getResultItem(HolderLookup.Provider)/block", "tail FireworkRocketRecipe/getResultItem(HolderLookup.Provider)", """
                return new ItemStack(Items.FIREWORK_ROCKET, 3); // Paper - Fix incorrect crafting result amount
        """);
    }
}
