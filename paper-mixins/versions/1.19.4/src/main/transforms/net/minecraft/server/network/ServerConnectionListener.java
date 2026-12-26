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
            // Paper start - prevent blocking on adding a new network manager while the server is ticking
            private final java.util.Queue<Connection> pending = new java.util.concurrent.ConcurrentLinkedQueue<>();
            private static final boolean disableFlushConsolidation = Boolean.getBoolean("Paper.disableFlushConsolidate"); // Paper
            private final void addPending() {
                Connection manager = null;
                while ((manager = pending.poll()) != null) {
                    connections.add(manager);
                    manager.isPending = false;
                }
            }
            // Paper end
        """);
        source.insert("before ServerConnectionListener/startTcpServerListener(InetAddress, int)", """
            // Paper start
        """);
        source.insert("head ServerConnectionListener/startTcpServerListener(InetAddress, int)", """
                bind(new java.net.InetSocketAddress(address, port));
            }
            public void bind(java.net.SocketAddress address) throws IOException {
            // Paper end
        """);
        source.insert("after ServerConnectionListener/startTcpServerListener(InetAddress, int)/conditional_and", """
                        if (address instanceof io.netty.channel.unix.DomainSocketAddress) {
                            oclass = io.netty.channel.epoll.EpollServerDomainSocketChannel.class;
                        } else {
        """);
        source.insert("after ServerConnectionListener/startTcpServerListener(InetAddress, int)/use EpollServerSocketChannel", """
                        }
        """);
        source.insert("after ServerConnectionListener/startTcpServerListener(InetAddress, int)/if", """

                    // Paper start - indicate Velocity natives in use
                    ServerConnectionListener.LOGGER.info("Paper: Using " + com.velocitypowered.natives.util.Natives.compress.getLoadedVariant() + " compression from Velocity.");
                    ServerConnectionListener.LOGGER.info("Paper: Using " + com.velocitypowered.natives.util.Natives.cipher.getLoadedVariant() + " cipher from Velocity.");
                    // Paper end

                    // Paper start - indicate Proxy Protocol usage
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.proxyProtocol) {
                        ServerConnectionListener.LOGGER.info("Paper: Using Proxy Protocol");
                    }
                    // Paper end
        """);
        source.insert("before ServerConnectionListener/startTcpServerListener(InetAddress, int)/anonymous/initChannel(Channel)/call pipeline", """
                            if (!disableFlushConsolidation) channel.pipeline().addFirst(new io.netty.handler.flush.FlushConsolidationHandler()); // Paper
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
                                            }
                                        } else {
                                            super.channelRead(ctx, msg);
                                        }
                                    }
                                });
                            }
                            // Paper end

                            //ServerConnectionListener.this.connections.add(object);
                            pending.add(object); // Paper
        """);
        source.insert("tail ServerConnectionListener/startTcpServerListener(InetAddress, int)/anonymous/initChannel(Channel)", """
                            io.papermc.paper.network.ChannelInitializeListenerHolder.callListeners(channel); // Paper
        """);
        source.replace("tail ServerConnectionListener/startTcpServerListener(InetAddress, int)/anonymous", "after ServerConnectionListener/startTcpServerListener(InetAddress, int)/call add", """
                    }).group((EventLoopGroup) lazyinitvar.get()).localAddress(address)).option(ChannelOption.AUTO_READ, false).bind().syncUninterruptibly()); // CraftBukkit // Paper
        """);
        source.replace("head ServerConnectionListener/tick()/block [2/11]", "before ServerConnectionListener/tick()/equal_to", """
                    // Spigot Start
                    this.addPending(); // Paper
                    // This prevents players from 'gaming' the server, and strategically relogging to increase their position in the tick order
        """);
        source.replace("ServerConnectionListener/tick()/call warn", """
                                    ServerConnectionListener.LOGGER.warn("Failed to handle packet for {}", io.papermc.paper.configuration.GlobalConfiguration.get().logging.logPlayerIpAddresses ? String.valueOf(networkmanager.getRemoteAddress()) : "<ip address withheld>", exception); // Paper
        """);
    }
}
