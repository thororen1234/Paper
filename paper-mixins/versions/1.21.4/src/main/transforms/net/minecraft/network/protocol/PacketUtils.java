package io.papermc.paper.transforms.net.minecraft.network.protocol;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/call shouldHandleMessage", """
                        packetProcessing.push(processor); // Paper - detailed watchdog information
                        try { // Paper - detailed watchdog information
                        if (processor instanceof net.minecraft.server.network.ServerCommonPacketListenerImpl serverCommonPacketListener && serverCommonPacketListener.processedDisconnect) return; // Paper - Don't handle sync packets for kicked players
        """);
        source.insert("tail PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/block [3/8]", """
                        // Paper start - detailed watchdog information
                        } finally {
                            totalMainThreadPacketsProcessed.getAndIncrement();
                            packetProcessing.pop();
                        }
                        // Paper end - detailed watchdog information
        """);
        source.insert("tail PacketUtils", """

            // Paper start - detailed watchdog information
            public static final java.util.concurrent.ConcurrentLinkedDeque<PacketListener> packetProcessing = new java.util.concurrent.ConcurrentLinkedDeque<>();
            static final java.util.concurrent.atomic.AtomicLong totalMainThreadPacketsProcessed = new java.util.concurrent.atomic.AtomicLong();

            public static long getTotalProcessedPackets() {
                return totalMainThreadPacketsProcessed.get();
            }

            public static java.util.List<PacketListener> getCurrentPacketProcessors() {
                java.util.List<PacketListener> listeners = new java.util.ArrayList<>(4);
                for (PacketListener listener : packetProcessing) {
                    listeners.add(listener);
                }

                return listeners;
            }
            // Paper end - detailed watchdog information
        """);
    }
}
