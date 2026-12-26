package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerConnection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ServerConnection/d", "after ServerConnection/h", """
            private final List<ChannelFuture> g = Collections.synchronizedList(Lists.<ChannelFuture>newArrayList());
            private final List<NetworkManager> h = Collections.synchronizedList(Lists.<NetworkManager>newArrayList());
        """);
        source.insert("before ServerConnection/c()/iterator", """
                    // Spigot Start
                    // This prevents players from 'gaming' the server, and strategically relogging to increase their position in the tick order
                    if ( org.spigotmc.SpigotConfig.playerShuffle > 0 && MinecraftServer.currentTick % org.spigotmc.SpigotConfig.playerShuffle == 0 )
                    {
                        Collections.shuffle( this.h );
                    }
                    // Spigot End
        """);
        source.insert("after ServerConnection/c()/call g", """
                                // Spigot Start
                                // Fix a race condition where a NetworkManager could be unregistered just before connection.
                                if (networkmanager.preparing) continue;
                                // Spigot End
        """);
        source.replace("after ServerConnection/c()/new PacketPlayOutKickDisconnect", "head ServerConnection/c()/anonymous/operationComplete(Future<? super Void>)", """
                                        public void operationComplete(Future future) throws Exception {
        """);
    }
}
