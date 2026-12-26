package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerStatusPacketListenerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ServerStatusPacketListenerImpl/handleStatusRequest(ServerboundStatusRequestPacket)/assignment [1/2]", """
                    // Paper start - Replace everything
                    /*
        """);
        source.replace("head ServerStatusPacketListenerImpl/handleStatusRequest(ServerboundStatusRequestPacket)/ServerListPingEvent/<init>()", "tail ServerStatusPacketListenerImpl/handleStatusRequest(ServerboundStatusRequestPacket)/ServerListPingEvent/<init>()", """
                            super(((InetSocketAddress) ServerStatusPacketListenerImpl.this.connection.getRemoteAddress()).getAddress(), ServerStatusPacketListenerImpl.this.server.server.getMotd(), ServerStatusPacketListenerImpl.this.server.getPlayerList().getMaxPlayers()); // Paper - Adventure
        """);
        source.insert(
            //? if >= 1.18.2 {
            "tail ServerStatusPacketListenerImpl/handleStatusRequest(ServerboundStatusRequestPacket)/block [3/9]",
            //?} else {
            /*"after ServerStatusPacketListenerImpl/handleStatusRequest(ServerboundStatusRequestPacket)/call send",
            *///?}
            """
                    */
                    com.destroystokyo.paper.network.StandardPaperServerListPingEventImpl.processRequest(this.server, this.connection);
                    // Paper end
        """);
    }
}
