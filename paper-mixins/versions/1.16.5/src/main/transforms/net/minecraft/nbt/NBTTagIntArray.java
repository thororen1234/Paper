package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NBTTagIntArray implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before package", """
        // mc-dev import
        """);
        source.insert("after NBTTagIntArray/anonymous/b(DataInput, int, NBTReadLimiter)/j", """
                    com.google.common.base.Preconditions.checkArgument( j < 1 << 24); // Spigot
        """);
    }
}
