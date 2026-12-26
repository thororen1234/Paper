package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerConnection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.12.2 {
        source.insert("after ServerConnection/h", """
            // Paper start - prevent blocking on adding a new network manager while the server is ticking
            private final List<NetworkManager> pending = Collections.synchronizedList(Lists.<NetworkManager>newArrayList());
            private void addPending() {
                synchronized (pending) {
                    this.h.addAll(pending); // Paper - OBFHELPER - List of network managers
                    pending.clear();
                }
            }
            // Paper end
        """);
        //?} else {
        /*source.replace("after ServerConnection/d", "after ServerConnection/h", """
            private final List<ChannelFuture> g = Collections.synchronizedList(Lists.<ChannelFuture>newArrayList());
            private final List<NetworkManager> h = Collections.synchronizedList(Lists.<NetworkManager>newArrayList());
            // Paper start - prevent blocking on adding a new network manager while the server is ticking
            private final List<NetworkManager> pending = Collections.synchronizedList(Lists.<NetworkManager>newArrayList());
            private void addPending() {
                synchronized (pending) {
                    this.h.addAll(pending); // Paper - OBFHELPER - List of network managers
                    pending.clear();
                }
            }
            // Paper end
        """);
        *///?}
        source.replace("ServerConnection/a(InetAddress, int)/anonymous/initChannel(Channel)/call add", """
                            pending.add(networkmanager); // Paper
        """);
        source.insert("before ServerConnection/c()/iterator", """
                    // Spigot Start
                    addPending(); // Paper
                    // This prevents players from 'gaming' the server, and strategically relogging to increase their position in the tick order
                    if ( org.spigotmc.SpigotConfig.playerShuffle > 0 && MinecraftServer.currentTick % org.spigotmc.SpigotConfig.playerShuffle == 0 )
                    {
                        Collections.shuffle( this.h );
                    }
                    // Spigot End
        """);
        source.replace("after ServerConnection/c()/new PacketPlayOutKickDisconnect", "head ServerConnection/c()/anonymous/operationComplete(Future<? super Void>)", """
                                        public void operationComplete(Future future) throws Exception {
        """);
        source.insert("before ServerConnection/c()/call remove", """
                                // Spigot Start
                                // Fix a race condition where a NetworkManager could be unregistered just before connection.
                                if (networkmanager.preparing) continue;
                                // Spigot End
        """);
    }
}
