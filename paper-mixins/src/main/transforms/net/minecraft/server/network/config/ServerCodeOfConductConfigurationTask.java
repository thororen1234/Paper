package io.papermc.paper.transforms.net.minecraft.server.network.config;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerCodeOfConductConfigurationTask implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerCodeOfConductConfigurationTask/start(Consumer<Packet<?>>)/call get", """
                // Paper start - Code of Conduct event
                // Null code of conduct cancels the send
                // See ServerConfigurationPacketListenerImpl section where the task is immediately completed when a null is sent here
                String codeOC = this.codeOfConduct.get();
                if (codeOC == null) {
                    return;
                }
                connection.accept(new ClientboundCodeOfConductPacket(codeOC));
                // Paper end - Code of Conduct event
        """);
    }
}
