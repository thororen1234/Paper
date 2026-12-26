package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LegacyQueryHandler implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LegacyQueryHandler/server", """
            private ByteBuf buf; // Paper
        """);
        source.insert("before LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call markReaderIndex", """
                // Paper start - Make legacy ping handler more reliable
                if (this.buf != null) {
                    try {
                        readLegacy1_6(channelhandlercontext, bytebuf);
                    } finally {
                        bytebuf.release();
                    }
                    return;
                }
                // Paper end
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/s", "after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/event",
            //?} else {
            /*"after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/i", "after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/event",
            *///?}
            """
                        String s = null; // Paper
                        // org.bukkit.event.server.ServerListPingEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callServerListPingEvent(socketaddress, this.server.getMotd(), this.server.getPlayerCount(), this.server.getMaxPlayers()); // CraftBukkit // Paper
                        com.destroystokyo.paper.event.server.PaperServerListPingEvent event; // Paper
        """);
        source.replace(
            //? if >= 1.21.3 {
            "after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/use i", "after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call createVersion0Response",
            //?} else {
            /*"after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/equal_to", "after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call createVersion0Response",
            *///?}
            """
                            LegacyQueryHandler.LOGGER.debug("Ping: (<1.3.x) from {}", net.minecraft.server.MinecraftServer.getServer().logIPs() ? socketaddress: "<ip address withheld>"); // Paper - Respect logIPs option

                            // Paper start - Call PaperServerListPingEvent and use results
                            event = com.destroystokyo.paper.network.PaperLegacyStatusClient.processRequest(net.minecraft.server.MinecraftServer.getServer(), (java.net.InetSocketAddress) socketaddress, 39, null);
                            if (event == null) {
                                channelhandlercontext.close();
                                bytebuf.release();
                                flag = false;
                                return;
                            }
                            s = String.format(Locale.ROOT, "%s\\u00a7%d\\u00a7%d", com.destroystokyo.paper.network.PaperLegacyStatusClient.getUnformattedMotd(event), event.getNumPlayers(), event.getMaxPlayers());
                            // Paper end
        """);
        //? if >= 1.21.3 {
        source.replace("before LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/logical_complement", "tail LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/block [9/13]", """
                                // Paper start - Replace with improved version below
                                if (bytebuf.readUnsignedByte() != 250) {
                                    s = this.readLegacy1_6(channelhandlercontext, bytebuf);
                                    if (s == null) {
                                        return;
                                    }
        """);
        source.replace("after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/if [5/6]", "tail LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/block [8/13]", """
                                // if (!LegacyQueryHandler.readCustomPayloadPacket(bytebuf)) {
                                //     return;
                                // }
                                //
                                // LegacyQueryHandler.LOGGER.debug("Ping: (1.6) from {}", socketaddress);
                                // Paper end
        """);
        source.replace("head LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/block [10/13]", "tail LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/block [10/13]", """
                                LegacyQueryHandler.LOGGER.debug("Ping: (1.4-1.5.x) from {}", net.minecraft.server.MinecraftServer.getServer().logIPs() ? socketaddress: "<ip address withheld>"); // Paper - Respect logIPs option
        """);
        source.replace("LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call createVersion1Response", """
                            if (s == null) {
                                // Paper start - Call PaperServerListPingEvent and use results
                                event = com.destroystokyo.paper.network.PaperLegacyStatusClient.processRequest(net.minecraft.server.MinecraftServer.getServer(), (java.net.InetSocketAddress) socketaddress, 127, null); // Paper
                                if (event == null) {
                                    channelhandlercontext.close();
                                    bytebuf.release();
                                    flag = false;
                                    return;
                                }
                                s = String.format(Locale.ROOT, "\\u00a71\\u0000%d\\u0000%s\\u0000%s\\u0000%d\\u0000%d", new Object[] { event.getProtocolVersion(), this.server.getServerVersion(), event.getMotd(), event.getNumPlayers(), event.getMaxPlayers()}); // CraftBukkit
                                // Paper end
                            }
        """);
        //?} else {
        /*source.replace("after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call isReadable", "after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/logical_complement", """
                                // Paper start - Replace with improved version below
                                if (bytebuf.readUnsignedByte() != 250) {
                                    s = this.readLegacy1_6(channelhandlercontext, bytebuf);
                                    if (s == null) {
                                        return;
                                    }
                                }
                                // if (!LegacyQueryHandler.readCustomPayloadPacket(bytebuf)) {
                                //     return;
                                // }
                                //
                                // LegacyQueryHandler.LOGGER.debug("Ping: (1.6) from {}", socketaddress);
                                // Paper end
                            } else {
                                LegacyQueryHandler.LOGGER.debug("Ping: (1.4-1.5.x) from {}", net.minecraft.server.MinecraftServer.getServer().logIPs() ? socketaddress: "<ip address withheld>"); // Paper - Respect logIPs option
                            }

                            if (s == null) {
                                // Paper start - Call PaperServerListPingEvent and use results
                                event = com.destroystokyo.paper.network.PaperLegacyStatusClient.processRequest(net.minecraft.server.MinecraftServer.getServer(), (java.net.InetSocketAddress) socketaddress, 127, null); // Paper
                                if (event == null) {
                                    channelhandlercontext.close();
                                    bytebuf.release();
                                    flag = false;
        """);
        source.replace("after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/if [5/6]", "tail LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/block [10/13]", """
                                s = String.format(Locale.ROOT, "\\u00a71\\u0000%d\\u0000%s\\u0000%s\\u0000%d\\u0000%d", new Object[] { event.getProtocolVersion(), this.server.getServerVersion(), event.getMotd(), event.getNumPlayers(), event.getMaxPlayers()}); // CraftBukkit
                                // Paper end
        """);
        source.replace("after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/if [4/6]", "after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call createVersion1Response", "");
        *///?}
        source.replace("after LegacyQueryHandler/readCustomPayloadPacket(ByteBuf)", "before LegacyQueryHandler/createVersion0Response(ServerInfo, org.bukkit.event.server.ServerListPingEvent)", """

            // Paper start
            private static String readLegacyString(ByteBuf buf) {
                int size = buf.readShort() * Character.BYTES;
                if (!buf.isReadable(size)) {
                    return null;
                }

                String result = buf.toString(buf.readerIndex(), size, java.nio.charset.StandardCharsets.UTF_16BE);
                buf.skipBytes(size); // toString doesn't increase readerIndex automatically
                return result;
            }

            private String readLegacy1_6(ChannelHandlerContext ctx, ByteBuf part) {
                ByteBuf buf = this.buf;

                if (buf == null) {
                    this.buf = buf = ctx.alloc().buffer();
                    buf.markReaderIndex();
                } else {
                    buf.resetReaderIndex();
                }

                buf.writeBytes(part);

                if (!buf.isReadable(Short.BYTES + Short.BYTES + Byte.BYTES + Short.BYTES + Integer.BYTES)) {
                    return null;
                }

                String s = readLegacyString(buf);
                if (s == null) {
                    return null;
                }

                if (!s.equals("MC|PingHost")) {
                    removeHandler(ctx);
                    return null;
                }

                if (!buf.isReadable(Short.BYTES) || !buf.isReadable(buf.readShort())) {
                    return null;
                }

                net.minecraft.server.MinecraftServer server = net.minecraft.server.MinecraftServer.getServer();
                int protocolVersion = buf.readByte();
                String host = readLegacyString(buf);
                if (host == null) {
                    removeHandler(ctx);
                    return null;
                }
                int port = buf.readInt();

                if (buf.isReadable()) {
                    removeHandler(ctx);
                    return null;
                }

                buf.release();
                this.buf = null;

                LOGGER.debug("Ping: (1.6) from {}", net.minecraft.server.MinecraftServer.getServer().logIPs() ? ctx.channel().remoteAddress(): "<ip address withheld>"); // Paper - Respect logIPs option

                java.net.InetSocketAddress virtualHost = com.destroystokyo.paper.network.PaperNetworkClient.prepareVirtualHost(host, port);
                com.destroystokyo.paper.event.server.PaperServerListPingEvent event = com.destroystokyo.paper.network.PaperLegacyStatusClient.processRequest(
                        server, (java.net.InetSocketAddress) ctx.channel().remoteAddress(), protocolVersion, virtualHost);
                if (event == null) {
                    ctx.close();
                    return null;
                }

                String response = String.format("\\u00a71\\u0000%d\\u0000%s\\u0000%s\\u0000%d\\u0000%d", event.getProtocolVersion(), event.getVersion(),
                    com.destroystokyo.paper.network.PaperLegacyStatusClient.getMotd(event), event.getNumPlayers(), event.getMaxPlayers());
                return response;
            }

            private void removeHandler(ChannelHandlerContext ctx) {
                ByteBuf buf = this.buf;
                this.buf = null;

                buf.resetReaderIndex();
                ctx.pipeline().remove(this);
                ctx.fireChannelRead(buf);
            }

            @Override
            public void handlerRemoved(ChannelHandlerContext ctx) {
                if (this.buf != null) {
                    this.buf.release();
                    this.buf = null;
                }
            }
            // Paper end

            // CraftBukkit start
        """);
    }
}
