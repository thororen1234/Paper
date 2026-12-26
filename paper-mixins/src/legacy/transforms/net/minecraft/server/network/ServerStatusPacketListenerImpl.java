package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerStatusPacketListenerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "after ServerStatusPacketListenerImpl/handleStatusRequest(ServerboundStatusRequestPacket)/use this [3/4]",
            //?} else {
            /*"after ServerStatusPacketListenerImpl/handleStatusRequest(ServerboundStatusRequestPacket)/assignment [1/2]",
            *///?}
            """
                    // Paper start - Replace everything
                    /*
        """);
        source.replace("head ServerStatusPacketListenerImpl/handleStatusRequest(ServerboundStatusRequestPacket)/ServerListPingEvent/<init>()", "tail ServerStatusPacketListenerImpl/handleStatusRequest(ServerboundStatusRequestPacket)/ServerListPingEvent/<init>()",
        //? if >= 1.20.4 {
            """
                            super(ServerStatusPacketListenerImpl.this.connection.hostname, ((InetSocketAddress) ServerStatusPacketListenerImpl.this.connection.getRemoteAddress()).getAddress(), server.server.motd(), server.getPlayerList().getMaxPlayers()); // Paper - Adventure
        """);
        //?} else {
        /*    """
                            super(connection.hostname, ((InetSocketAddress) ServerStatusPacketListenerImpl.this.connection.getRemoteAddress()).getAddress(), server.server.motd(), server.getPlayerList().getMaxPlayers()); // Paper - Adventure
        """);
        *///?}
        source.insert("tail ServerStatusPacketListenerImpl/handleStatusRequest(ServerboundStatusRequestPacket)/block [3/8]", """
                    */
                    com.destroystokyo.paper.network.StandardPaperServerListPingEventImpl.processRequest(MinecraftServer.getServer(), this.connection);
                    // Paper end
        """);
    }
}
