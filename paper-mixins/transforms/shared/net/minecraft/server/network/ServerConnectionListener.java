package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerConnectionListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ServerConnectionListener/call getLogger", """
            private static final boolean disableFlushConsolidation = Boolean.getBoolean("Paper.disableFlushConsolidate"); // Paper - Optimize network
        """);
        source.insert("before ServerConnectionListener/startTcpServerListener(InetAddress, int)/synchronized", """
                // Paper start - Unix domain socket support
                this.startTcpServerListener(new java.net.InetSocketAddress(address, port));
            }

            public void startTcpServerListener(SocketAddress address) throws IOException {
                // Paper end - Unix domain socket support
        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerConnectionListener/startTcpServerListener(InetAddress, int)/call remote", """
                        EventLoopGroupHolder eventLoopGroupHolder = EventLoopGroupHolder.remote(address, this.server.useNativeTransport()); // Paper - Unix domain socket support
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
        } else {
            source.replace("ServerConnectionListener/startTcpServerListener(InetAddress, int)/call remote", """
                        EventLoopGroupHolder eventLoopGroupHolder = EventLoopGroupHolder.remote(address, this.server.useNativeTransport()); // Paper - Unix domain socket support
                        // Paper start - Warn people with console access that HAProxy is in use.
                        if (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.proxyProtocol) {
                            LOGGER.warn("Using HAProxy, please ensure the server port is adequately firewalled.");
                        }
                        // Paper end - Warn people with console access that HAProxy is in use.
                        // Paper start - Use crumple cipher
                        ServerConnectionListener.LOGGER.info("Paper: Using " + io.papermc.crumple.Crumple.compress().name() + " compression from crumple.");
                        ServerConnectionListener.LOGGER.info("Paper: Using " + io.papermc.crumple.Crumple.cipher().name() + " cipher from crumple.");
                        // Paper end - Use crumple cipher
            """);
        }
        source.insert("after ServerConnectionListener/startTcpServerListener(InetAddress, int)/call channel", """
                                .childAttr(io.papermc.paper.adventure.PaperAdventure.LOCALE_ATTRIBUTE, java.util.Locale.US) // Paper - adventure
        """);
        source.insert("before ServerConnectionListener/startTcpServerListener(InetAddress, int)/anonymous/initChannel(Channel)/call pipeline", """
                                            if (!disableFlushConsolidation) channel.pipeline().addFirst(new io.netty.handler.flush.FlushConsolidationHandler()); // Paper - Optimize network
        """);
        source.insert("before ServerConnectionListener/startTcpServerListener(InetAddress, int)/anonymous/initChannel(Channel)/call add", """
                                            // Paper start - Add support for Proxy Protocol
                                            if (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.proxyProtocol) {
                                                channel.pipeline().addAfter(HandlerNames.TIMEOUT, "haproxy-decoder", new io.netty.handler.codec.haproxy.HAProxyMessageDecoder());
                                                channel.pipeline().addAfter("haproxy-decoder", "haproxy-handler", new ChannelInboundHandlerAdapter() {
                                                    @Override
                                                    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
                                                        if (msg instanceof io.netty.handler.codec.haproxy.HAProxyMessage message) {
                                                            if (message.command() == io.netty.handler.codec.haproxy.HAProxyCommand.PROXY) {
                                                                String realAddress = message.sourceAddress();
                                                                int realPort = message.sourcePort();

                                                                SocketAddress socketAddr = new java.net.InetSocketAddress(realAddress, realPort);

                                                                Connection connection = (Connection) channel.pipeline().get(HandlerNames.PACKET_HANDLER);
                                                                connection.address = socketAddr;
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
        """);
        source.insert("after ServerConnectionListener/startTcpServerListener(InetAddress, int)/anonymous/initChannel(Channel)/call setListenerForServerboundHandshake", """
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
        source.insert("before ServerConnectionListener/stop()/channel", """
                // Paper start - Add maximum time to wait for channels to close
                for (final ChannelFuture channel : this.channels) {
                    channel.channel().close();
                }

                final long startTime = System.nanoTime();
                // Paper end - Add maximum time to wait for channels to close
        """);
        source.replace("ServerConnectionListener/stop()/call sync", """
                        // Paper start - Add maximum time to wait for channels to close
                        final ChannelFuture closeFuture = channel.channel().closeFuture();
                        if (!closeFuture.await(TimeUnit.SECONDS.toNanos(30) - (System.nanoTime() - startTime), TimeUnit.NANOSECONDS)) {
                            LOGGER.error("Timed out whilst waiting for channel to close");
                        }

                        // Need to manually throw to match how ChannelFuture#sync throws
                        if (closeFuture.state() == ChannelFuture.State.FAILED) {
                            com.destroystokyo.paper.util.SneakyThrow.sneaky(closeFuture.exceptionNow());
                        }
                        // Paper end - Add maximum time to wait for channels to close
        """);
        if (source.version().equals("26.3")) {
            source.insert("before ServerConnectionListener/tick()/call iterator", """
                        // Spigot start
                        // This prevents players from 'gaming' the server, and strategically relogging to increase their position in the tick order
                        if (org.spigotmc.SpigotConfig.playerShuffle > 0 && MinecraftServer.currentTick % org.spigotmc.SpigotConfig.playerShuffle == 0) {
                            Collections.shuffle(this.connections);
                        }
                        // Spigot end
            """);
        } else {
            source.insert("before ServerConnectionListener/tick()/call iterator", """
                        // Spigot start
                        // This prevents players from 'gaming' the server, and strategically relogging to increase their position in the tick order
                        if (io.papermc.paper.configuration.GlobalConfiguration.get().players.connectionShuffleInterval > 0 && MinecraftServer.currentTick % io.papermc.paper.configuration.GlobalConfiguration.get().players.connectionShuffleInterval == 0) {
                            Collections.shuffle(this.connections);
                        }
                        // Spigot end
            """);
        }
        source.insert("before ServerConnectionListener/tick()/try", """
                                // Paper start - Force kill connection ticking
                                // also call this multiple times, doesnt matter
                                // See MC-307764
                                if (connection.handleConnectionDisconnectOnNextTick) {
                                    continue;
                                }
                                // Paper end - Force kill connection ticking
        """);
        source.insert("before ServerConnectionListener/tick()/call remove", """
                                if (connection.preparing) continue; // Spigot - Fix a race condition where a Connection could be unregistered just before connection
        """);
        source.insert("after ServerConnectionListener/tick()", """
            // Paper start
            public void handleAllDisconnections() {
                synchronized (this.connections) {
                    // Paper start - Add maximum time to wait for channels to close
                    for (final Connection connection : this.connections) {
                        connection.channel.close();
                    }

                    final long startTime = System.nanoTime();
                    for (final Connection connection : this.connections) {
                        final ChannelFuture closeFuture = connection.channel.closeFuture();

                        if (closeFuture.awaitUninterruptibly(TimeUnit.SECONDS.toNanos(30) - (System.nanoTime() - startTime), TimeUnit.NANOSECONDS)) {
                            connection.handleDisconnection();
                        } else {
                            LOGGER.error("Timed out whilst waiting for player connection channel to close");
                        }
                    }
                    // Paper end - Add maximum time to wait for channels to close
                }
            }
            // Paper end
        """);
        source.insert("after ServerConnectionListener/addPendingConnections()/call add", "            connection.isPending = false; // Paper - Optimize network\n");
    }
}
