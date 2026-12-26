package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundContainerSetContentPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ClientboundContainerSetContentPacket/write(RegistryFriendlyByteBuf)", """
            // Paper start - Handle large packets disconnecting client
            @Override
            public boolean hasLargePacketFallback() {
                return true;
            }

            @Override
            public boolean packetTooLarge(net.minecraft.network.Connection manager) {
                for (int i = 0 ; i < this.items.size() ; i++) {
                    manager.send(new ClientboundContainerSetSlotPacket(this.containerId, this.stateId, i, this.items.get(i)));
                }
                return true;
            }
            // Paper end - Handle large packets disconnecting client

        """);
    }
}
