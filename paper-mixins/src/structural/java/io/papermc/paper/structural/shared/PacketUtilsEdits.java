package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class PacketUtilsEdits {

    private PacketUtilsEdits() {
    }

    public static void addWatchdogDetails(final Source source) {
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
    }
}
