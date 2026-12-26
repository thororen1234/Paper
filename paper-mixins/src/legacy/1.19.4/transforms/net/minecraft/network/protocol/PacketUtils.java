package io.papermc.paper.transforms.net.minecraft.network.protocol;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;
import io.papermc.paper.structural.shared.PacketUtilsEdits;

public final class PacketUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        PacketUtilsEdits.addWatchdogDetails(source);
        //? if >= 1.20.4 {
        source.insert("before PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/conditional_and", """
                        packetProcessing.push(listener); // Paper - detailed watchdog information
                        try { // Paper - detailed watchdog information
        """);
        //?} else {
        /*source.replace("after PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/call isSameThread", "before PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/return", """
                    engine.execute(() -> { // Paper - Fix preemptive player kick on a server shutdown.
                        packetProcessing.push(listener); // Paper - detailed watchdog information
                        try { // Paper - detailed watchdog information
        """);
        *///?}
        source.replace("before PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/try", "before PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/call handle", """
                            co.aikar.timings.Timing timing = co.aikar.timings.MinecraftTimings.getPacketTiming(packet); // Paper - timings
                            try (co.aikar.timings.Timing ignored = timing.startTiming()) { // Paper - timings
        """);
        source.insert(
            //? if >= 1.20.4 {
            "after PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/if [3/7]",
            //?} else {
            /*"after PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/if [3/5]",
            *///?}
            """
                        // Paper start - detailed watchdog information
                        } finally {
                            totalMainThreadPacketsProcessed.getAndIncrement();
                            packetProcessing.pop();
                        }
                        // Paper end - detailed watchdog information
        """);
    }
}
