package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LegacyQueryHandler implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/equal_to", "after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call alloc [1/2]", """
                                LOGGER.debug("Ping: (<1.3.x) from {}", net.minecraft.server.MinecraftServer.getServer().logIPs() ? socket : "<ip address withheld>"); // Paper - Respect logIPs option
                                // Paper start - Call PaperServerListPingEvent
                                final String body = createVersion0Response(socket);
                                if (body == null) {
                                    ctx.close();
                                } else {
                                    sendFlushAndClose(ctx, createLegacyDisconnectPacket(ctx.alloc(), body));
                                }
                                // Paper end - Call PaperServerListPingEvent
            """);
            source.replace("LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call readCustomPayloadPacket", """
                                    // Paper start - Make legacy ping handler more reliable
                                    // Only check the packet ID, the rest might not have arrived yet.
                                    // Only checking the ID means losing the virtual host and real protocol version in the event, "downgrading" to 1.4-1.5 behavior
                                    if (in.readUnsignedByte() != LegacyProtocolUtils.CUSTOM_PAYLOAD_PACKET_ID) {
                                        // Paper end - Make legacy ping handler more reliable
            """);
            source.replace("LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call debug [2/3]", """
                                    LOGGER.debug("Ping: (1.6) from {}", net.minecraft.server.MinecraftServer.getServer().logIPs() ? socket : "<ip address withheld>"); // Paper - Respect logIPs option
            """);
        } else {
            source.replace("LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call debug [1/3]", """
                                LOGGER.debug("Ping: (<1.3.x) from {}", net.minecraft.server.MinecraftServer.getServer().logIPs() ? socket : "<ip address withheld>"); // Paper - Respect logIPs option
            """);
            source.replace("before LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call createVersion0Response", "after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call alloc [1/2]", """
                                    // Paper start - Call PaperServerListPingEvent
                                    final String body = createVersion0Response(socket);
                                    if (body == null) {
                                        ctx.close();
                                    } else {
                                        sendFlushAndClose(ctx, createLegacyDisconnectPacket(ctx.alloc(), body));
                                    }
                                    // Paper end - Call PaperServerListPingEvent
            """);
            source.replace("before LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call readCustomPayloadPacket", "after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/null_literal", """
                                    // Paper start - Make legacy ping handler more reliable
                                    // Only check the packet ID, the rest might not have arrived yet.
                                    // Only checking the ID means losing the virtual host and real protocol version in the event, "downgrading" to 1.4-1.5 behavior
                                    if (in.readUnsignedByte() != LegacyProtocolUtils.CUSTOM_PAYLOAD_PACKET_ID) {
                                        // Paper end - Make legacy ping handler more reliable
            """);
            source.replace("LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call debug [2/3]", """
                                    LOGGER.debug("Ping: (1.6) from {}", net.minecraft.server.MinecraftServer.getServer().logIPs() ? socket : "<ip address withheld>"); // Paper - Respect logIPs option
                                    connectionDetails = UNKNOWN_SERVER_DETAILS; // Paper - Make legacy ping handler more reliable
            """);
        }
        source.replace("LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call debug [3/3]", """
                                LOGGER.debug("Ping: (1.4-1.5.x) from {}", net.minecraft.server.MinecraftServer.getServer().logIPs() ? socket : "<ip address withheld>"); // Paper - Respect logIPs option
        """);
        if (source.version().equals("26.3")) {
            source.replace("before LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call createVersion1Response", "after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call alloc [2/2]", """
                                // Paper start - Call PaperServerListPingEvent
                                String body = createVersion1Response(this.server, socket);
                                if (body == null) {
                                    ctx.close();
                                } else {
                                    sendFlushAndClose(ctx, createLegacyDisconnectPacket(ctx.alloc(), body));
                                }
                                // Paper end - Call PaperServerListPingEvent
            """);
        } else {
            source.replace("before LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call createVersion1Response", "after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call alloc [2/2]", """
                                    // Paper start - Call PaperServerListPingEvent
                                    String body = createVersion1Response(this.server, socket);
                                    if (body == null) {
                                        ctx.close();
                                    } else {
                                        sendFlushAndClose(ctx, createLegacyDisconnectPacket(ctx.alloc(), body));
                                    }
                                    // Paper end - Call PaperServerListPingEvent
            """);
        }
        source.replace("before LegacyQueryHandler/createVersion0Response(ServerInfo)", "after LegacyQueryHandler/createVersion0Response(ServerInfo)/call format", """
            // Paper start - Call PaperServerListPingEvent and use results
            private static @org.jspecify.annotations.Nullable String createVersion0Response(final SocketAddress socket) {
                com.destroystokyo.paper.event.server.PaperServerListPingEvent event = com.destroystokyo.paper.network.PaperLegacyStatusClient.processRequest(net.minecraft.server.MinecraftServer.getServer(), socket, 39, null);
                if (event == null) {
                    return null;
                }
                return String.format(Locale.ROOT, "%s§%d§%d", com.destroystokyo.paper.network.PaperLegacyStatusClient.getUnformattedMotd(event), event.getNumPlayers(), event.getMaxPlayers());
        """);
        source.replace("LegacyQueryHandler/createVersion1Response(ServerInfo)/server", """
            private static @org.jspecify.annotations.Nullable String createVersion1Response(final ServerInfo server, final SocketAddress socket) {
                com.destroystokyo.paper.event.server.PaperServerListPingEvent event = com.destroystokyo.paper.network.PaperLegacyStatusClient.processRequest(net.minecraft.server.MinecraftServer.getServer(), socket, LegacyProtocolUtils.FAKE_PROTOCOL_VERSION, null);
                if (event == null) {
                    return null;
                }
        """);
        source.replace("before LegacyQueryHandler/createVersion1Response(ServerInfo)/int_literal", "after LegacyQueryHandler/createVersion1Response(ServerInfo)/call getMaxPlayers", """
                    event.getProtocolVersion(),
                    event.getVersion(),
                    com.destroystokyo.paper.network.PaperLegacyStatusClient.getMotd(event),
                    event.getNumPlayers(),
                    event.getMaxPlayers()
        """);
        source.insert("after LegacyQueryHandler/createVersion1Response(ServerInfo)/call format", "        // Paper end - Call PaperServerListPingEvent\n");
    }
}
