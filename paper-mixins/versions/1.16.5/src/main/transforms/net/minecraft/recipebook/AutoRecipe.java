package io.papermc.paper.transforms.net.minecraft.recipebook;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AutoRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after AutoRecipe/a(int)/if [2/3]", "before AutoRecipe/a(int)/itemstack1", """
                        // Paper start
                        if (j == -1) {
                            this.c.player.drop(itemstack.cloneItemStack(), false);
                            break;
                        }
                        // Paper end
        """);
    }
}
