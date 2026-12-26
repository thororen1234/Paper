package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Shearable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head Shearable", """
            default void shear(ServerLevel world, SoundSource soundCategory, ItemStack shears, java.util.List<net.minecraft.world.item.ItemStack> drops) { this.shear(world, soundCategory, shears); } // Paper - Add drops to shear events
        """);
        source.insert("tail Shearable", """
            net.minecraft.world.level.Level level(); // Shearable API - expose default level needed for shearing.

            // Paper start - custom shear drops; ensure all implementing entities override this
            default java.util.List<net.minecraft.world.item.ItemStack> generateDefaultDrops(final ServerLevel serverLevel, final ItemStack shears) {
                return java.util.Collections.emptyList();
            }
            // Paper end - custom shear drops
        """);
    }
}
