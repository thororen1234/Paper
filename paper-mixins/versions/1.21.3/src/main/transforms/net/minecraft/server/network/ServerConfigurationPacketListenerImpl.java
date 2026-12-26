package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerConfigurationPacketListenerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head ServerConfigurationPacketListenerImpl/onDisconnect(DisconnectionDetails)/block", """
                // Paper start - Debugging
                if (net.minecraft.server.MinecraftServer.getServer().isDebugging()) {
                    ServerConfigurationPacketListenerImpl.LOGGER.info("{} lost connection: {}, while in configuration phase {}", this.gameProfile, info.reason().getString(), currentTask != null ? currentTask.type().id() : "null");
                } else // Paper end
        """);
        source.insert("tail ServerConfigurationPacketListenerImpl/handleClientInformation(ServerboundClientInformationPacket)", """
                this.connection.channel.attr(io.papermc.paper.adventure.PaperAdventure.LOCALE_ATTRIBUTE).set(net.kyori.adventure.translation.Translator.parseLocale(packet.information().language())); // Paper
        """);
        source.insert("before ServerConfigurationPacketListenerImpl/handleConfigurationFinished(ServerboundFinishConfigurationPacket)/call send", """
                    // Paper start - Debugging
                    if (MinecraftServer.getServer().isDebugging()) {
                        exception.printStackTrace();
                    }
                    // Paper end - Debugging
        """);
    }
}
