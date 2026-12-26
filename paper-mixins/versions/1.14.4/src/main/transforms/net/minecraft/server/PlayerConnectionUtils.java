package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerConnectionUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """
        import co.aikar.timings.MinecraftTimings; // Paper
        import co.aikar.timings.Timing; // Paper
        """);
        source.insert("before PlayerConnectionUtils/ensureMainThread(Packet<T>, T, IAsyncTaskHandler<?>)/call execute", """
                    Timing timing = MinecraftTimings.getPacketTiming(packet); // Paper - timings
        """);
        source.insert("before PlayerConnectionUtils/ensureMainThread(Packet<T>, T, IAsyncTaskHandler<?>)/call isConnected", """
                        if (MinecraftServer.getServer().hasStopped() || (t0 instanceof PlayerConnection && ((PlayerConnection) t0).processedDisconnect)) return; // CraftBukkit, MC-142590
        """);
        source.insert("after PlayerConnectionUtils/ensureMainThread(Packet<T>, T, IAsyncTaskHandler<?>)/call isConnected", """
                            try (Timing ignored = timing.startTiming()) { // Paper - timings
        """);
        source.insert("tail PlayerConnectionUtils/ensureMainThread(Packet<T>, T, IAsyncTaskHandler<?>)/block [4/5]", """
                            } // Paper - timings
        """);
    }
}
