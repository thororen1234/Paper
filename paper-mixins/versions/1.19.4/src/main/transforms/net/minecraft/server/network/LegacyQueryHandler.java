package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LegacyQueryHandler implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LegacyQueryHandler/serverConnectionListener", """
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
        source.replace("after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/s", "after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/event", """
                    //org.bukkit.event.server.ServerListPingEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callServerListPingEvent(minecraftserver.server, inetsocketaddress.getAddress(), minecraftserver.getMotd(), minecraftserver.getPlayerCount(), minecraftserver.getMaxPlayers()); // CraftBukkit // Paper
                    com.destroystokyo.paper.event.server.PaperServerListPingEvent event; // Paper
        """);
        source.replace("after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call debug [1/3]", "after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/assignment [1/3]", """
                            // Paper start - Call PaperServerListPingEvent and use results
                            event = com.destroystokyo.paper.network.PaperLegacyStatusClient.processRequest(minecraftserver, inetsocketaddress, 39, null);
                            if (event == null) {
                                channelhandlercontext.close();
                                break;
                            }
                            s = String.format(Locale.ROOT, "%s\\u00a7%d\\u00a7%d", com.destroystokyo.paper.network.PaperLegacyStatusClient.getUnformattedMotd(event), event.getNumPlayers(), event.getMaxPlayers());
        """);
        source.insert("before LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/break [1/2]", """
                            // Paper end
        """);
        source.replace("after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/call debug [2/3]", "after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/assignment [2/3]", """
                            // Paper start - Call PaperServerListPingEvent and use results
                            event = com.destroystokyo.paper.network.PaperLegacyStatusClient.processRequest(minecraftserver, inetsocketaddress, 127, null); // Paper
                            if (event == null) {
                                channelhandlercontext.close();
                                break;
                            }
                            s = String.format(Locale.ROOT, "\\u00a71\\u0000%d\\u0000%s\\u0000%s\\u0000%d\\u0000%d", new Object[] { event.getProtocolVersion(), minecraftserver.getServerVersion(), event.getMotd(), event.getNumPlayers(), event.getMaxPlayers()}); // CraftBukkit
                            // Paper end
        """);
        source.insert("before LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/flag1", """
                        // Paper start - Replace with improved version below
                        if (bytebuf.readUnsignedByte() != 0x01 || bytebuf.readUnsignedByte() != 0xFA) return;
                        readLegacy1_6(channelhandlercontext, bytebuf);
                        /*
        """);
        source.insert("after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)/try [2/2]", """
                        */ // Paper end - Replace with improved version below
        """);
        source.insert("after LegacyQueryHandler/channelRead(ChannelHandlerContext, Object)", """

            // Paper start
            private static String readLegacyString(ByteBuf buf) {
                int size = buf.readShort() * Character.BYTES;
                if (!buf.isReadable(size)) {
                    return null;
                }

                String result = buf.toString(buf.readerIndex(), size, StandardCharsets.UTF_16BE);
                buf.skipBytes(size); // toString doesn't increase readerIndex automatically
                return result;
            }

            private void readLegacy1_6(ChannelHandlerContext ctx, ByteBuf part) {
                ByteBuf buf = this.buf;

                if (buf == null) {
                    this.buf = buf = ctx.alloc().buffer();
                    buf.markReaderIndex();
                } else {
                    buf.resetReaderIndex();
                }

                buf.writeBytes(part);

                if (!buf.isReadable(Short.BYTES + Short.BYTES + Byte.BYTES + Short.BYTES + Integer.BYTES)) {
                    return;
                }

                String s = readLegacyString(buf);
                if (s == null) {
                    return;
                }

                if (!s.equals("MC|PingHost")) {
                    removeHandler(ctx);
                    return;
                }

                if (!buf.isReadable(Short.BYTES) || !buf.isReadable(buf.readShort())) {
                    return;
                }

                MinecraftServer server = this.serverConnectionListener.getServer();
                int protocolVersion = buf.readByte();
                String host = readLegacyString(buf);
                if (host == null) {
                    removeHandler(ctx);
                    return;
                }
                int port = buf.readInt();

                if (buf.isReadable()) {
                    removeHandler(ctx);
                    return;
                }

                buf.release();
                this.buf = null;

                LOGGER.debug("Ping: (1.6) from {}", io.papermc.paper.configuration.GlobalConfiguration.get().logging.logPlayerIpAddresses ? ctx.channel().remoteAddress() : "<ip address withheld>"); // Paper

                InetSocketAddress virtualHost = com.destroystokyo.paper.network.PaperNetworkClient.prepareVirtualHost(host, port);
                com.destroystokyo.paper.event.server.PaperServerListPingEvent event = com.destroystokyo.paper.network.PaperLegacyStatusClient.processRequest(
                        server, (InetSocketAddress) ctx.channel().remoteAddress(), protocolVersion, virtualHost);
                if (event == null) {
                    ctx.close();
                    return;
                }

                String response = String.format("\\u00a71\\u0000%d\\u0000%s\\u0000%s\\u0000%d\\u0000%d", event.getProtocolVersion(), event.getVersion(),
                    com.destroystokyo.paper.network.PaperLegacyStatusClient.getMotd(event), event.getNumPlayers(), event.getMaxPlayers());
                this.sendFlushAndClose(ctx, this.createReply(response));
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
        """);
    }
}
