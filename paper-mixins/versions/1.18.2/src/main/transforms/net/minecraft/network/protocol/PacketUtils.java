package io.papermc.paper.transforms.net.minecraft.network.protocol;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail PacketUtils/<init>()", """
            // Paper start - detailed watchdog information
            public static final java.util.concurrent.ConcurrentLinkedDeque<PacketListener> packetProcessing = new java.util.concurrent.ConcurrentLinkedDeque<>();
            static final java.util.concurrent.atomic.AtomicLong totalMainThreadPacketsProcessed = new java.util.concurrent.atomic.AtomicLong();

            public static long getTotalProcessedPackets() {
                return totalMainThreadPacketsProcessed.get();
            }

            public static java.util.List<PacketListener> getCurrentPacketProcessors() {
                java.util.List<PacketListener> ret = new java.util.ArrayList<>(4);
                for (PacketListener listener : packetProcessing) {
                    ret.add(listener);
                }

                return ret;
            }
            // Paper end - detailed watchdog information

        """);
        source.insert("before PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/return", """
                        packetProcessing.push(listener); // Paper - detailed watchdog information
                        try { // Paper - detailed watchdog information
        """);
        source.replace("before PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/try", "before PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/call handle", """
                            co.aikar.timings.Timing timing = co.aikar.timings.MinecraftTimings.getPacketTiming(packet); // Paper - timings
                            try (co.aikar.timings.Timing ignored = timing.startTiming()) { // Paper - timings
        """);
        source.replace("after PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/exception", "tail PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/block [7/9]", """
                                net.minecraft.network.Connection networkmanager = listener.getConnection();
                                String playerIP = com.destroystokyo.paper.PaperConfig.logPlayerIpAddresses ? String.valueOf(networkmanager.getRemoteAddress()) : "<ip address withheld>"; // Paper
                                if (networkmanager.getPlayer() != null) {
                                    LOGGER.error("Error whilst processing packet {} for {}[{}]", packet, networkmanager.getPlayer().getScoreboardName(), playerIP, exception); // Paper
                                } else {
                                    LOGGER.error("Error whilst processing packet {} for connection from {}", packet, playerIP, exception); // Paper
        """);
        source.replace("after PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/if [4/5]", "after PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/call error", """
                                net.minecraft.network.chat.TextComponent error = new net.minecraft.network.chat.TextComponent("Packet processing error");
                                networkmanager.send(new net.minecraft.network.protocol.game.ClientboundDisconnectPacket(error), (future) -> {
                                    networkmanager.disconnect(error);
                                });
                                networkmanager.setReadOnly();
        """);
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
