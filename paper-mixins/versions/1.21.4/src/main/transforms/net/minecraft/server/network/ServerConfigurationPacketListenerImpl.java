package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerConfigurationPacketListenerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ServerConfigurationPacketListenerImpl/<init>(MinecraftServer, Connection, CommonListenerCookie)", "after ServerConfigurationPacketListenerImpl/<init>(MinecraftServer, Connection, CommonListenerCookie)/use super", """
            // CraftBukkit start
            public ServerConfigurationPacketListenerImpl(MinecraftServer server, Connection connection, CommonListenerCookie cookie, ServerPlayer player) {
                super(server, connection, cookie, player);
                // CraftBukkit end
        """);
        source.insert("head ServerConfigurationPacketListenerImpl/onDisconnect(DisconnectionDetails)/block", """
                // Paper start - Debugging
                if (this.server.isDebugging()) {
                    ServerConfigurationPacketListenerImpl.LOGGER.info("{} lost connection: {}, while in configuration phase {}", this.gameProfile, details.reason().getString(), this.currentTask != null ? this.currentTask.type().id() : "null");
                } else
                // Paper end
        """);
        source.insert("before ServerConfigurationPacketListenerImpl/startConfiguration()/if", """
                // CraftBukkit start
                org.bukkit.craftbukkit.CraftServerLinks wrapper = new org.bukkit.craftbukkit.CraftServerLinks(serverLinks);
                org.bukkit.event.player.PlayerLinksSendEvent event = new org.bukkit.event.player.PlayerLinksSendEvent(this.player.getBukkitEntity(), wrapper);
                this.cserver.getPluginManager().callEvent(event);
                serverLinks = wrapper.getServerLinks();
                // CraftBukkit end
        """);
        source.insert("tail ServerConfigurationPacketListenerImpl/handleClientInformation(ServerboundClientInformationPacket)", """
                this.connection.channel.attr(io.papermc.paper.adventure.PaperAdventure.LOCALE_ATTRIBUTE).set(net.kyori.adventure.translation.Translator.parseLocale(packet.information().language())); // Paper
        """);
        source.replace("ServerConfigurationPacketListenerImpl/handleConfigurationFinished(ServerboundFinishConfigurationPacket)/component", """
                    Component component = null; // CraftBukkit - login checks already completed
        """);
        source.replace("ServerConfigurationPacketListenerImpl/handleConfigurationFinished(ServerboundFinishConfigurationPacket)/playerForLogin", """
                    ServerPlayer playerForLogin = playerList.getPlayerForLogin(this.gameProfile, this.clientInformation, this.player); // CraftBukkit
        """);
        source.insert("before ServerConfigurationPacketListenerImpl/handleConfigurationFinished(ServerboundFinishConfigurationPacket)/call send", """
                    // Paper start - Debugging
                    if (this.server.isDebugging()) {
                        var5.printStackTrace();
                    }
                    // Paper end - Debugging
        """);
    }
}
