package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RemoteControlListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RemoteControlListener/<init>(IMinecraftServer)/call d_", """
                this.j = iminecraftserver.a("rcon.ip", iminecraftserver.d_()); // Paper
        """);
    }
}
