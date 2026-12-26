package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerConnection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ServerConnection/g", """
            // Paper start - prevent blocking on adding a new network manager while the server is ticking
            private final List<NetworkManager> pending = Collections.synchronizedList(Lists.<NetworkManager>newArrayList());
            private void addPending() {
                synchronized (pending) {
                    this.g.addAll(pending); // Paper - OBFHELPER - List of network managers
                    pending.clear();
                }
            }
            // Paper end
        """);
        source.replace("ServerConnection/a(InetAddress, int)/anonymous/initChannel(Channel)/call add", """
                            pending.add(networkmanager); // Paper
        """);
        source.replace("ServerConnection/a(InetAddress, int)/call a", """
                    }).group((EventLoopGroup) lazyinitvar.a()).localAddress(inetaddress, i)).option(ChannelOption.AUTO_READ, false).bind().syncUninterruptibly()); // CraftBukkit
        """);
        source.insert("after ServerConnection/a(InetAddress, int)", """

            // CraftBukkit start
            public void acceptConnections() {
                synchronized (this.f) { // PAIL: listeningChannels
                    for (ChannelFuture f : this.f) {
                        f.channel().config().setAutoRead(true);
                    }
                }
            }
            // CraftBukkit end
        """);
        source.insert("before ServerConnection/c()/iterator", """
                    // Spigot Start
                    addPending(); // Paper
                    // This prevents players from 'gaming' the server, and strategically relogging to increase their position in the tick order
                    if ( org.spigotmc.SpigotConfig.playerShuffle > 0 && MinecraftServer.currentTick % org.spigotmc.SpigotConfig.playerShuffle == 0 )
                    {
                        Collections.shuffle( this.g );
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
