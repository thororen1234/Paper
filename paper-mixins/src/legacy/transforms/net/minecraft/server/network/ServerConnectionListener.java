package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerConnectionListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerConnectionListener/new NioEventLoopGroup", """
                return new NioEventLoopGroup(0, (new ThreadFactoryBuilder()).setNameFormat("Netty Server IO #%d").setDaemon(true).setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(LOGGER)).build()); // Paper
        """);
        source.replace("ServerConnectionListener/new EpollEventLoopGroup", """
                return new EpollEventLoopGroup(0, (new ThreadFactoryBuilder()).setNameFormat("Netty Epoll Server IO #%d").setDaemon(true).setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(LOGGER)).build()); // Paper
        """);
        source.insert("after ServerConnectionListener/connections", """
            // Paper start - prevent blocking on adding a new connection while the server is ticking
            private final java.util.Queue<Connection> pending = new java.util.concurrent.ConcurrentLinkedQueue<>();
            private static final boolean disableFlushConsolidation = Boolean.getBoolean("Paper.disableFlushConsolidate"); // Paper - Optimize network
            private final void addPending() {
                Connection connection;
                while ((connection = pending.poll()) != null) {
                    connections.add(connection);
                    connection.isPending = false; // Paper - Optimize network
                }
            }
            // Paper end - prevent blocking on adding a new connection while the server is ticking
        """);
        source.insert("before ServerConnectionListener/startTcpServerListener(InetAddress, int)", """
            // Paper start - Unix domain socket support
        """);
        source.insert("head ServerConnectionListener/startTcpServerListener(InetAddress, int)", """
                bind(new java.net.InetSocketAddress(address, port));
            }
            public void bind(java.net.SocketAddress address) throws IOException {
            // Paper end - Unix domain socket support
        """);
        source.insert(
            //? if >= 1.21.3 {
            "before ServerConnectionListener/startTcpServerListener(InetAddress, int)/use EpollServerSocketChannel",
            //?} else {
            /*"after ServerConnectionListener/startTcpServerListener(InetAddress, int)/conditional_and",
            *///?}
            """
                        // Paper start - Unix domain socket support
                        if (address instanceof io.netty.channel.unix.DomainSocketAddress) {
                            oclass = io.netty.channel.epoll.EpollServerDomainSocketChannel.class;
                        } else {
        """);
        source.insert(
            //? if >= 1.21.3 {
            "before ServerConnectionListener/startTcpServerListener(InetAddress, int)/access SERVER_EPOLL_EVENT_GROUP",
            //?} else {
            /*"after ServerConnectionListener/startTcpServerListener(InetAddress, int)/use EpollServerSocketChannel",
            *///?}
            """
                        }
                        // Paper end - Unix domain socket support
        """);
        //? if >= 1.21.3 {
        source.insert("before ServerConnectionListener/startTcpServerListener(InetAddress, int)/call add", """
                    // Paper start - Warn people with console access that HAProxy is in use.
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.proxyProtocol) {
                        ServerConnectionListener.LOGGER.warn("Using HAProxy, please ensure the server port is adequately firewalled.");
                    }
                    // Paper end - Warn people with console access that HAProxy is in use.

                    // Paper start - Use Velocity cipher
                    ServerConnectionListener.LOGGER.info("Paper: Using " + com.velocitypowered.natives.util.Natives.compress.getLoadedVariant() + " compression from Velocity.");
                    ServerConnectionListener.LOGGER.info("Paper: Using " + com.velocitypowered.natives.util.Natives.cipher.getLoadedVariant() + " cipher from Velocity.");
                    // Paper end - Use Velocity cipher

        """);
        //?} else if >= 1.21.1 {
        /*source.insert("after ServerConnectionListener/startTcpServerListener(InetAddress, int)/if", """

                    // Paper start - Warn people with console access that HAProxy is in use.
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.proxyProtocol) {
                        ServerConnectionListener.LOGGER.warn("Using HAProxy, please ensure the server port is adequately firewalled.");
                    }
                    // Paper end - Warn people with console access that HAProxy is in use.

                    // Paper start - Use Velocity cipher
                    ServerConnectionListener.LOGGER.info("Paper: Using " + com.velocitypowered.natives.util.Natives.compress.getLoadedVariant() + " compression from Velocity.");
                    ServerConnectionListener.LOGGER.info("Paper: Using " + com.velocitypowered.natives.util.Natives.cipher.getLoadedVariant() + " cipher from Velocity.");
                    // Paper end - Use Velocity cipher
        """);
        *///?} else {
        /*source.insert("after ServerConnectionListener/startTcpServerListener(InetAddress, int)/if", """

                    // Paper start - Use Velocity cipher
                    ServerConnectionListener.LOGGER.info("Paper: Using " + com.velocitypowered.natives.util.Natives.compress.getLoadedVariant() + " compression from Velocity.");
                    ServerConnectionListener.LOGGER.info("Paper: Using " + com.velocitypowered.natives.util.Natives.cipher.getLoadedVariant() + " cipher from Velocity.");
                    // Paper end - Use Velocity cipher
        """);
        *///?}
        source.insert("before ServerConnectionListener/startTcpServerListener(InetAddress, int)/anonymous/initChannel(Channel)/call pipeline", """
                            if (!disableFlushConsolidation) channel.pipeline().addFirst(new io.netty.handler.flush.FlushConsolidationHandler()); // Paper - Optimize network
        """);
        source.replace("ServerConnectionListener/startTcpServerListener(InetAddress, int)/anonymous/initChannel(Channel)/call add", """
                            //ServerConnectionListener.this.connections.add(object); // Paper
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
                            pending.add(object); // Paper - prevent blocking on adding a new connection while the server is ticking
        """);
        source.insert("tail ServerConnectionListener/startTcpServerListener(InetAddress, int)/anonymous/initChannel(Channel)", """
                            io.papermc.paper.network.ChannelInitializeListenerHolder.callListeners(channel); // Paper - Add Channel initialization listeners
        """);
        source.replace("tail ServerConnectionListener/startTcpServerListener(InetAddress, int)/anonymous", "after ServerConnectionListener/startTcpServerListener(InetAddress, int)/call add", """
                    }).group(eventloopgroup).localAddress(address)).option(ChannelOption.AUTO_READ, false).bind().syncUninterruptibly()); // CraftBukkit // Paper - Unix domain socket support
        """);
        source.replace(
            //? if >= 1.21.3 {
            "head ServerConnectionListener/tick()/block [2/11]", "before ServerConnectionListener/tick()/use org",
            //?} else {
            /*"head ServerConnectionListener/tick()/block [2/11]", "before ServerConnectionListener/tick()/equal_to",
            *///?}
            """
                    // Spigot Start
                    this.addPending(); // Paper - prevent blocking on adding a new connection while the server is ticking
                    // This prevents players from 'gaming' the server, and strategically relogging to increase their position in the tick order
        """);
    }
}
