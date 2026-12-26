package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RemoteControlCommandListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after RemoteControlCommandListener/getScoreboardDisplayName()", """

            // CraftBukkit start - Send a String
            public void sendMessage(String message) {
                this.b.append(message);
            }
            // CraftBukkit end
        """);
    }
}
