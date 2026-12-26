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
        //? if < 1.14.4 {
        /*source.replace("TagsServer/b(PacketDataSerializer)/call c", """
                    this.c().put(minecraftkey, (Tag<T>) Tag.a.a().a((Collection) list).b(minecraftkey)); // CraftBukkit - decompile error
        """);
        *///?}
    }
}
