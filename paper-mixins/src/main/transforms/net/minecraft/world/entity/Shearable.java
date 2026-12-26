package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Shearable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Shearable/shear(ServerLevel, SoundSource, ItemStack)", """
            default void shear(ServerLevel level, SoundSource soundSource, ItemStack tool, java.util.List<net.minecraft.world.item.ItemStack> drops) { this.shear(level, soundSource, tool); } // Paper - Add drops to shear events
        """);
        source.insert("after Shearable/readyForShearing()", """

            net.minecraft.world.level.Level level(); // Shearable API - expose default level needed for shearing.

            // Paper start - custom shear drops; ensure all implementing entities override this
            default java.util.List<net.minecraft.world.item.ItemStack> generateDefaultDrops(final ServerLevel level, final ItemStack tool) {
                return java.util.Collections.emptyList();
            }
            // Paper end - custom shear drops
        """);
    }
}
