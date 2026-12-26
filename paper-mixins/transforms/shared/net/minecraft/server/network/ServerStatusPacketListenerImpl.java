package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerStatusPacketListenerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerStatusPacketListenerImpl/handleStatusRequest(ServerboundStatusRequestPacket)/call send", """
                    // this.connection.send(new ClientboundStatusResponsePacket(this.status)); // Paper
                    com.destroystokyo.paper.network.StandardPaperServerListPingEventImpl.processRequest(net.minecraft.server.MinecraftServer.getServer(), this.connection); // Paper - handle status request
        """);
    }
}
