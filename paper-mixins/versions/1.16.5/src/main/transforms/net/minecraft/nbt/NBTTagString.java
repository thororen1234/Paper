package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NBTTagString implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before NBTTagString/a(String)", """
            public static NBTTagString create(final String value) { return a(value); } // Paper - OBFHELPER
        """);
    }
}
