package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ByteArrayTag implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ByteArrayTag/anonymous/readAccounted(DataInput, NbtAccounter)/_int", """
                    com.google.common.base.Preconditions.checkArgument(_int < 1 << 24); // Spigot
        """);
    }
}
