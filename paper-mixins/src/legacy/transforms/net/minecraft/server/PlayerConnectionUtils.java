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
        source.replace("before PlayerConnectionUtils/ensureMainThread(Packet<T>, T, IAsyncTaskHandler)", "head PlayerConnectionUtils/ensureMainThread(Packet<T>, T, IAsyncTaskHandler)", """
            // Paper start, fix decompile and add timings
            public static <T extends PacketListener> void ensureMainThread(final Packet<T> packet, final T listener, IAsyncTaskHandler iasynctaskhandler) throws CancelledPacketHandleException {
        """);
        source.replace("before PlayerConnectionUtils/ensureMainThread(Packet<T>, T, IAsyncTaskHandler)/anonymous", "tail PlayerConnectionUtils/ensureMainThread(Packet<T>, T, IAsyncTaskHandler)/anonymous/run()", """
                    Timing timing = MinecraftTimings.getPacketTiming(packet);
                    iasynctaskhandler.postToMainThread(() -> {
                        try (Timing ignored = timing.startTiming()) {
                            packet.a(listener);
        """);
        source.insert("tail PlayerConnectionUtils", """
            // Paper end
        """);
    }
}
