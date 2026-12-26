package io.papermc.paper.transforms.net.minecraft.network.protocol;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;
import io.papermc.paper.structural.shared.PacketUtilsEdits;

public final class PacketUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        PacketUtilsEdits.addWatchdogDetails(source);
        source.insert("before PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/return", """
                        packetProcessing.push(listener); // Paper - detailed watchdog information
                        try { // Paper - detailed watchdog information
        """);
        //? if < 1.21.3 {
        /*source.replace("before PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/try", "before PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/call handle", """
                            co.aikar.timings.Timing timing = co.aikar.timings.MinecraftTimings.getPacketTiming(packet); // Paper - timings
                            try (co.aikar.timings.Timing ignored = timing.startTiming()) { // Paper - timings
        """);
        *///?}
        source.insert("after PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/if [3/5]", """
                        // Paper start - detailed watchdog information
                        } finally {
                            totalMainThreadPacketsProcessed.getAndIncrement();
                            packetProcessing.pop();
                        }
                        // Paper end - detailed watchdog information
        """);
    }
}
