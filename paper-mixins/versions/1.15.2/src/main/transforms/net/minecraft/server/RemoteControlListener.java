package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RemoteControlListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RemoteControlListener/<init>(IMinecraftServer)/call e_", "before RemoteControlListener/<init>(IMinecraftServer)/if", """
                this.i = dedicatedserverproperties.rconIp; // Paper - Configurable rcon ip
        """);
    }
}
