package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerConnectionUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import co.aikar.timings.MinecraftTimings; // Paper
        import co.aikar.timings.Timing; // Paper
        """);
        source.insert("after PlayerConnectionUtils/ensureMainThread(Packet<T>, T, IAsyncTaskHandler)/parenthesized", """
                    Timing timing = MinecraftTimings.getPacketTiming(packet); // Paper

        """);
        source.insert("before PlayerConnectionUtils/ensureMainThread(Packet<T>, T, IAsyncTaskHandler)/call a", """
                        if (t0 instanceof PlayerConnection && ((PlayerConnection) t0).processedDisconnect) return; // CraftBukkit
                        try (Timing ignored = timing.startTiming()) { // Paper
        """);
        source.insert("after PlayerConnectionUtils/ensureMainThread(Packet<T>, T, IAsyncTaskHandler)/call a", """
                    } // Paper - timings
        """);
    }
}
