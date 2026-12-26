package io.papermc.paper.transforms.net.minecraft.network.protocol;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;
import io.papermc.paper.structural.shared.PacketUtilsEdits;

public final class PacketUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access PacketListener", """
        import net.minecraft.network.Connection;
        """);
        source.insert("before access LogManager", """
        import net.minecraft.network.chat.TextComponent;
        import net.minecraft.network.protocol.game.ClientboundDisconnectPacket;
        """);
        source.insert("after access Logger", """
        import co.aikar.timings.MinecraftTimings; // Paper
        import co.aikar.timings.Timing; // Paper
        """);
        PacketUtilsEdits.addWatchdogDetails(source);
        source.insert("before PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/call execute", """
                    Timing timing = MinecraftTimings.getPacketTiming(packet); // Paper - timings
        """);
        source.insert("before PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/return", """
                        packetProcessing.push(listener); // Paper - detailed watchdog information
                        try { // Paper - detailed watchdog information
        """);
        source.insert("before PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/call handle", """
                            try (Timing ignored = timing.startTiming()) { // Paper - timings
        """);
        source.insert("after PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/call handle", """
                            } // Paper - timings
                            // Paper start
                            catch (Exception e) {
                                Connection networkmanager = listener.getConnection();
                                String playerIP = com.destroystokyo.paper.PaperConfig.logPlayerIpAddresses ? String.valueOf(networkmanager.getRemoteAddress()) : "<ip address withheld>"; // Paper
                                if (networkmanager.getPlayer() != null) {
                                    LOGGER.error("Error whilst processing packet {} for {}[{}]", packet, networkmanager.getPlayer().getScoreboardName(), playerIP, e); // Paper
                                } else {
                                    LOGGER.error("Error whilst processing packet {} for connection from {}", packet, playerIP, e); // Paper
                                }
                                TextComponent error = new TextComponent("Packet processing error");
                                networkmanager.send(new ClientboundDisconnectPacket(error), (future) -> {
                                    networkmanager.disconnect(error);
                                });
                                networkmanager.setReadOnly();
                            }
                            // Paper end
        """);
        source.insert("after PacketUtils/ensureRunningOnSameThread(Packet<T>, T, BlockableEventLoop<?>)/if [3/4]", """
                        // Paper start - detailed watchdog information
                        } finally {
                            totalMainThreadPacketsProcessed.getAndIncrement();
                            packetProcessing.pop();
                        }
                        // Paper end - detailed watchdog information
        """);
    }
}
