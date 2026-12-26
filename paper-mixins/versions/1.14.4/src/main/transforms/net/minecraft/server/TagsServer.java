package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TagsServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after TagsServer/a", """
            public int version; // CraftBukkit
        """);
        source.replace("TagsServer/a(PacketDataSerializer)/t0", """
                        T t0 = (T) iterator1.next(); // CraftBukkit - decompile error
        """);
    }
}
