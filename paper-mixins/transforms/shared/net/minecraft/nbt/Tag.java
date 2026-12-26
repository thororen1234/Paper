package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Tag implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Tag/use EndTag", """
        public sealed interface Tag extends ca.spottedleaf.moonrise.patches.nbt_rw.FastNBTWrite permits CompoundTag, CollectionTag, PrimitiveTag, EndTag { // Paper - Optimize NBT reading/writing
        """);
    }
}
