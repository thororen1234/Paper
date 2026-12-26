package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerConnectionListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerConnectionListener/new NioEventLoopGroup", """
                () -> new NioEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Server IO #%d").setDaemon(true).setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(LOGGER)).build()) // Paper
        """);
        source.replace("ServerConnectionListener/new EpollEventLoopGroup", """
                () -> new EpollEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Epoll Server IO #%d").setDaemon(true).setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(LOGGER)).build()) // Paper
        """);
        source.insert("before ServerConnectionListener/startTcpServerListener(InetAddress, int)", """
            // Paper start - prevent blocking on adding a new connection while the server is ticking
            private final java.util.Queue<Connection> pending = new java.util.concurrent.ConcurrentLinkedQueue<>();
            private static final boolean disableFlushConsolidation = Boolean.getBoolean("Paper.disableFlushConsolidate"); // Paper - Optimize network

            private final void addPending() {
                Connection connection;
                while ((connection = this.pending.poll()) != null) {
                    this.connections.add(connection);
                    connection.isPending = false; // Paper - Optimize network
                }
            }
            // Paper end - prevent blocking on adding a new connection while the server is ticking

        """);
        source.insert("head ServerConnectionListener/startTcpServerListener(InetAddress, int)", """
                // Paper start - Unix domain socket support
                this.startTcpServerListener(new java.net.InetSocketAddress(address, port));
            }

            public void startTcpServerListener(SocketAddress address) throws IOException {
                // Paper end - Unix domain socket support
        """);
        source.replace("ServerConnectionListener/startTcpServerListener(InetAddress, int)/clazz", """
                    Class<? extends io.netty.channel.ServerChannel> clazz; // Paper - Unix domain socket support
        """);
        source.insert("before ServerConnectionListener/startTcpServerListener(InetAddress, int)/use EpollServerSocketChannel", """
                        // Paper start - Unix domain socket support
                        if (address instanceof io.netty.channel.unix.DomainSocketAddress) {
                            clazz = io.netty.channel.epoll.EpollServerDomainSocketChannel.class;
                        } else {
        """);
        source.insert("before ServerConnectionListener/startTcpServerListener(InetAddress, int)/use SERVER_EPOLL_EVENT_GROUP", """
                        }
                        // Paper end - Unix domain socket support
        """);
        source.insert("before ServerConnectionListener/startTcpServerListener(InetAddress, int)/call add", """
                    // Paper start - Warn people with console access that HAProxy is in use.
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.proxyProtocol) {
                        LOGGER.warn("Using HAProxy, please ensure the server port is adequately firewalled.");
                    }
                    // Paper end - Warn people with console access that HAProxy is in use.
                    // Paper start - Use Velocity cipher
                    ServerConnectionListener.LOGGER.info("Paper: Using " + com.velocitypowered.natives.util.Natives.compress.getLoadedVariant() + " compression from Velocity.");
                    ServerConnectionListener.LOGGER.info("Paper: Using " + com.velocitypowered.natives.util.Natives.cipher.getLoadedVariant() + " cipher from Velocity.");
                    // Paper end - Use Velocity cipher

        """);
        source.insert("before ServerConnectionListener/startTcpServerListener(InetAddress, int)/anonymous/initChannel(Channel)/call pipeline", """
                                            if (!disableFlushConsolidation) channel.pipeline().addFirst(new io.netty.handler.flush.FlushConsolidationHandler()); // Paper - Optimize network
        """);
        source.replace("ServerConnectionListener/startTcpServerListener(InetAddress, int)/anonymous/initChannel(Channel)/call add", """
                                            // Paper start - Add support for Proxy Protocol
                                            if (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.proxyProtocol) {
                                                channel.pipeline().addAfter("timeout", "haproxy-decoder", new io.netty.handler.codec.haproxy.HAProxyMessageDecoder());
                                                channel.pipeline().addAfter("haproxy-decoder", "haproxy-handler", new ChannelInboundHandlerAdapter() {
                                                    @Override
                                                    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
                                                        if (msg instanceof io.netty.handler.codec.haproxy.HAProxyMessage message) {
                                                            if (message.command() == io.netty.handler.codec.haproxy.HAProxyCommand.PROXY) {
                                                                String realaddress = message.sourceAddress();
                                                                int realport = message.sourcePort();

                                                                SocketAddress socketaddr = new java.net.InetSocketAddress(realaddress, realport);

                                                                Connection connection = (Connection) channel.pipeline().get("packet_handler");
                                                                connection.address = socketaddr;
                                                                // Paper start - Add API to get player's proxy address
                                                                final String proxyAddress = message.destinationAddress();
                                                                final int proxyPort = message.destinationPort();

                                                                connection.haProxyAddress = new java.net.InetSocketAddress(proxyAddress, proxyPort);
                                                                // Paper end - Add API to get player's proxy address
                                                            }
                                                        } else {
                                                            super.channelRead(ctx, msg);
                                                        }
                                                    }
                                                });
                                            }
                                            // Paper end - Add support for proxy protocol
                                            // ServerConnectionListener.this.connections.add(connection); // Paper - prevent blocking on adding a new connection while the server is ticking
                                            ServerConnectionListener.this.pending.add(connection); // Paper - prevent blocking on adding a new connection while the server is ticking
        """);
        source.insert("tail ServerConnectionListener/startTcpServerListener(InetAddress, int)/anonymous/initChannel(Channel)", """
                                            io.papermc.paper.network.ChannelInitializeListenerHolder.callListeners(channel); // Paper - Add Channel initialization listeners
        """);
        source.replace("ServerConnectionListener/startTcpServerListener(InetAddress, int)/use port", """
                                .localAddress(address) // Paper - Unix domain socket support
                                .option(ChannelOption.AUTO_READ, false) // CraftBukkit
        """);
        source.insert("before ServerConnectionListener/startMemoryChannel()", """
            // CraftBukkit start
            public void acceptConnections() {
                synchronized (this.channels) {
                    for (ChannelFuture future : this.channels) {
                        future.channel().config().setAutoRead(true);
                    }
                }
            }
            // CraftBukkit end

        """);
        source.insert("before ServerConnectionListener/tick()/iterator", """
                    // Spigot start
                    this.addPending(); // Paper - prevent blocking on adding a new connection while the server is ticking
                    // This prevents players from 'gaming' the server, and strategically relogging to increase their position in the tick order
                    if (org.spigotmc.SpigotConfig.playerShuffle > 0 && MinecraftServer.currentTick % org.spigotmc.SpigotConfig.playerShuffle == 0) {
                        Collections.shuffle(this.connections);
                    }
                    // Spigot end
        """);
        source.insert("before ServerConnectionListener/tick()/call remove", """
                                if (connection.preparing) continue; // Spigot - Fix a race condition where a NetworkManager could be unregistered just before connection
        """);
    }
}
