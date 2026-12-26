package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerConnection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access timeout", """
        import io.netty.handler.flush.FlushConsolidationHandler; // Paper
        """);
        source.insert("after ServerConnection/connectedChannels", """
            // Paper start - prevent blocking on adding a new network manager while the server is ticking
            private final java.util.Queue<NetworkManager> pending = new java.util.concurrent.ConcurrentLinkedQueue<>();
            private static final boolean disableFlushConsolidation = Boolean.getBoolean("Paper.disableFlushConsolidate"); // Paper
            private void addPending() {
                NetworkManager manager = null;
                while ((manager = pending.poll()) != null) {
                    connectedChannels.add(manager);
                    manager.isPending = false;
                }
            }
            // Paper end
        """);
        source.insert("before ServerConnection/a(InetAddress, int)", """
            // Paper start
        """);
        source.insert("head ServerConnection/a(InetAddress, int)", """
                bind(new java.net.InetSocketAddress(inetaddress, i));
            }
            public void bind(java.net.SocketAddress address) throws IOException {
            // Paper end
        """);
        source.insert("after ServerConnection/a(InetAddress, int)/call l", """
                        if (address instanceof io.netty.channel.unix.DomainSocketAddress) {
                            oclass = io.netty.channel.epoll.EpollServerDomainSocketChannel.class;
                        } else {
        """);
        source.insert("before ServerConnection/a(InetAddress, int)/access b", """
                        }
        """);
        source.insert("before ServerConnection/a(InetAddress, int)/anonymous/initChannel(Channel)/new PacketDecoder", """
                            if (!disableFlushConsolidation) channel.pipeline().addFirst(new FlushConsolidationHandler()); // Paper
        """);
        source.replace("ServerConnection/a(InetAddress, int)/anonymous/initChannel(Channel)/call add", """
                            //ServerConnection.this.connectedChannels.add((NetworkManager) object); // CraftBukkit - decompile error
                            pending.add((NetworkManager) object); // Paper
        """);
        source.insert("tail ServerConnection/a(InetAddress, int)/anonymous/initChannel(Channel)", """
                            io.papermc.paper.network.ChannelInitializeListenerHolder.callListeners(channel); // Paper
        """);
        source.replace("ServerConnection/a(InetAddress, int)/call a", """
                    }).group((EventLoopGroup) lazyinitvar.a()).localAddress(address)).option(ChannelOption.AUTO_READ, false).bind().syncUninterruptibly()); // CraftBukkit // Paper
        """);
        source.insert("after ServerConnection/a(InetAddress, int)", """

            // CraftBukkit start
            public void acceptConnections() {
                synchronized (this.listeningChannels) {
                    for (ChannelFuture future : this.listeningChannels) {
                        future.channel().config().setAutoRead(true);
                    }
                }
            }
            // CraftBukkit end
        """);
        source.insert("before ServerConnection/c()/iterator", """
                    // Spigot Start
                    this.addPending(); // Paper
                    // This prevents players from 'gaming' the server, and strategically relogging to increase their position in the tick order
                    if ( org.spigotmc.SpigotConfig.playerShuffle > 0 && MinecraftServer.currentTick % org.spigotmc.SpigotConfig.playerShuffle == 0 )
                    {
                        Collections.shuffle( this.connectedChannels );
                    }
                    // Spigot End
        """);
        source.insert("before ServerConnection/c()/call remove", """
                                // Spigot Start
                                // Fix a race condition where a NetworkManager could be unregistered just before connection.
                                if (networkmanager.preparing) continue;
                                // Spigot End
        """);
    }
}
