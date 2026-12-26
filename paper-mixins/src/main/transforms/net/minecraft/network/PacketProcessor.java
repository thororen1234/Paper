package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketProcessor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PacketProcessor/isSameThread()", """
            // Paper start - improve tick loop
            public final boolean executeSinglePacket() {
                if (this.closed) {
                    return false;
                }

                final PacketProcessor.ListenerAndPacket<?> task = this.packetsToBeHandled.poll();
                if (task == null) {
                    return false;
                }

                task.handle();
                return true;
            }
            // Paper end - improve tick loop

        """);
        if (source.version().equals("26.3")) {
            source.replace("PacketProcessor/scheduleIfPossible(T, Packet<T>)/throw", """
                        throw new io.papermc.paper.util.ServerStopRejectedExecutionException("Server already shutting down"); // Paper - do not prematurely disconnect players on stop
            """);
            source.replace("after PacketProcessor/scheduleIfPossible(T, Packet<T>)/if", "after PacketProcessor/scheduleIfPossible(T, Packet<T>)/call add", """
                    // Paper start - improve tick loop
                    // wake up main thread inbetween ticks to process packets
                    final boolean isEmpty = this.packetsToBeHandled.isEmpty();
                    final ListenerAndPacket<T> toAdd = new PacketProcessor.ListenerAndPacket<>(listener, packet);
                    this.packetsToBeHandled.add(toAdd);
                    if (isEmpty || this.packetsToBeHandled.peek() == toAdd) {
                        // only unpark if we are the first packet OR are at the head of the queue
                        // we unpark if we are at the head in case the main thread emptied the queue
                        // immediately before we added but after checking isEmpty
                        java.util.concurrent.locks.LockSupport.unpark(this.runningThread);
                    }
                    // Paper end - improve tick loop
            """);
            source.insert("before PacketProcessor/ListenerAndPacket", """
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
        } else {
            source.replace("PacketProcessor/scheduleIfPossible(T, Packet<? super T>)/throw", """
                        throw new io.papermc.paper.util.ServerStopRejectedExecutionException("Server already shutting down"); // Paper - do not prematurely disconnect players on stop
            """);
            source.replace("after PacketProcessor/scheduleIfPossible(T, Packet<? super T>)/if", "after PacketProcessor/scheduleIfPossible(T, Packet<? super T>)/call add", """
                    // Paper start - improve tick loop
                    // wake up main thread inbetween ticks to process packets
                    final boolean isEmpty = this.packetsToBeHandled.isEmpty();
                    final ListenerAndPacket<T> toAdd = new PacketProcessor.ListenerAndPacket<>(listener, packet);
                    this.packetsToBeHandled.add(toAdd);
                    if (isEmpty || this.packetsToBeHandled.peek() == toAdd) {
                        // only unpark if we are the first packet OR are at the head of the queue
                        // we unpark if we are at the head in case the main thread emptied the queue
                        // immediately before we added but after checking isEmpty
                        java.util.concurrent.locks.LockSupport.unpark(this.runningThread);
                    }
                    // Paper end - improve tick loop
            """);
            source.insert("before PacketProcessor/Handler", """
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
        source.insert("before PacketProcessor/ListenerAndPacket/handle()/call shouldHandleMessage", """
                    packetProcessing.push(this.listener); // Paper - detailed watchdog information
                    try { // Paper - detailed watchdog information
        """);
        source.insert("tail PacketProcessor/ListenerAndPacket/handle()", """
                    // Paper start - detailed watchdog information
                    } finally {
                        totalMainThreadPacketsProcessed.getAndIncrement();
                        packetProcessing.pop();
                    }
                    // Paper end - detailed watchdog information
        """);
    }
}
