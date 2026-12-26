package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Shearable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head Shearable", """
            default void shear(SoundSource soundCategory, java.util.List<net.minecraft.world.item.ItemStack> drops) { this.shear(soundCategory); } // Paper - Add drops to shear events
        """);
        source.insert("tail Shearable", """
            // Paper start - custom shear drops; ensure all implementing entities override this
            default java.util.List<net.minecraft.world.item.ItemStack> generateDefaultDrops() {
                return java.util.Collections.emptyList();
            }
            // Paper end - custom shear drops
        """);
    }
}
