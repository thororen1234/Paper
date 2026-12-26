package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Recipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail Recipe", """

            // Paper start - improved exact choice recipes
            default boolean hasExactIngredients() {
                return false;
            }
            // Paper end
        """);
    }
}
