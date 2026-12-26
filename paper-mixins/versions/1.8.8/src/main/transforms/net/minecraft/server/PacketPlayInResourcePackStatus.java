package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayInResourcePackStatus implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PacketPlayInResourcePackStatus/a", "after PacketPlayInResourcePackStatus/b", """
            public PacketPlayInResourcePackStatus.EnumResourcePackStatus b; // PAIL: private -> public, rename: status
        """);
        source.replace("before PacketPlayInResourcePackStatus/a(PacketListener)", "before PacketPlayInResourcePackStatus/EnumResourcePackStatus", "");
    }
}
