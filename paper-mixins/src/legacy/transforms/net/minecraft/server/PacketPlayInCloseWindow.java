package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayInCloseWindow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head PacketPlayInCloseWindow/<init>()", """

            // CraftBukkit start
            public PacketPlayInCloseWindow(int id) {
                this.id = id;
            }
            // CraftBukkit end
        """);
        //? if < 1.9.4 {
        /*source.replace("after PacketPlayInCloseWindow/b(PacketDataSerializer)", "tail PacketPlayInCloseWindow", "");
        *///?}
    }
}
