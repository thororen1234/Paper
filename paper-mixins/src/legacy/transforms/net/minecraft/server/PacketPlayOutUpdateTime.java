package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutUpdateTime implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PacketPlayOutUpdateTime/a", """
            // World Age in ticks
            // Not changed by server commands
            // World Age must not be negative
        """);
        source.insert("after PacketPlayOutUpdateTime/a", """
            // Time of Day in ticks
            // If negative the sun will stop moving at the Math.abs of the time
            // Displayed in the debug screen (F3)
        """);
        source.insert("tail PacketPlayOutUpdateTime/<init>(long, long, boolean)", """
                // Paper start
                this.a = this.a % 192000;
                // Paper end
        """);
    }
}
