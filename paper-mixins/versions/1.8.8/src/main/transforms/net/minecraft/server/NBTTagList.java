package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NBTTagList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after NBTTagList/load(DataInput, int, NBTReadLimiter)/j", """
                    nbtreadlimiter.a(j * 8); // CraftBukkit
        """);
    }
}
