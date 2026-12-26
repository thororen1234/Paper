package io.papermc.paper.transforms.net.minecraft.server.rcon.thread;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RemoteControlListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RemoteControlListener/a(IMinecraftServer)/s", """
                String s = dedicatedserverproperties.rconIp; // Paper - Configurable rcon ip
        """);
    }
}
