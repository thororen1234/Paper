package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerConfigurationPacketListenerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ServerConfigurationPacketListenerImpl/prepareSpawnTask", """
            public io.papermc.paper.connection.PaperPlayerConfigurationConnection paperConnection; // Paper
        """);
        source.insert("after ServerConfigurationPacketListenerImpl/<init>(MinecraftServer, Connection, CommonListenerCookie)/call clientInformation", """
                this.paperConnection = new io.papermc.paper.connection.PaperPlayerConfigurationConnection(this); // Paper
        """);
        source.insert("before ServerConfigurationPacketListenerImpl/playerProfile()", """
            // Paper start - configuration phase API
            @Override
            public io.papermc.paper.connection.PlayerCommonConnection getApiConnection() {
                return this.paperConnection;
            }

            @Override
            public net.kyori.adventure.audience.Audience getAudience() {
                return this.paperConnection.getAudience();
            }
            // Paper end - configuration phase API

        """);
        source.insert("before ServerConfigurationPacketListenerImpl/onDisconnect(DisconnectionDetails)/call id", """
                // Paper start - Debugging
                if (this.server.isDebugging()) {
                    ServerConfigurationPacketListenerImpl.LOGGER.info("{} ({}) lost connection: {}, while in configuration phase {}", this.gameProfile.name(), this.gameProfile.id(), details.reason().getString(), this.currentTask != null ? this.currentTask.type().id() : "null");
                } else
                // Paper end
        """);
        source.insert("before ServerConfigurationPacketListenerImpl/startConfiguration()/call getServerModName", """
                new io.papermc.paper.event.connection.configuration.PlayerConnectionInitialConfigureEvent(this.paperConnection).callEvent(); // Paper
        """);
        if (source.version().equals("26.4.1")) {
            source.insert("before ServerConfigurationPacketListenerImpl/startConfiguration()/call serverLinks", """
                    this.paperConnection.sendSupportedChannels(); // Paper - send supported plugin channels during configuration
            """);
        }
        source.replace("before ServerConfigurationPacketListenerImpl/startConfiguration()/call isEmpty", "after ServerConfigurationPacketListenerImpl/startConfiguration()/call untrust", """
                // Paper start
                org.bukkit.craftbukkit.CraftServerLinks links = new org.bukkit.craftbukkit.CraftServerLinks(serverLinks);
                new org.bukkit.event.player.PlayerLinksSendEvent(this.paperConnection, links).callEvent();
                if (!links.getServerLinks().isEmpty()) {
                    this.send(new ClientboundServerLinksPacket(links.getServerLinks().untrust()));
                // Paper end
        """);
        source.insert("before ServerConfigurationPacketListenerImpl/startConfiguration()/call returnToWorld", """
                this.configurationTasks.add(new io.papermc.paper.connection.PaperConfigurationTask(this)); // Paper
        """);
        source.replace("ServerConfigurationPacketListenerImpl/returnToWorld()/new NameAndId", """
                this.prepareSpawnTask = new PrepareSpawnTask(this.server, this.gameProfile, this); // Paper - pass full GameProfile & listener for events
        """);
        source.replace("ServerConfigurationPacketListenerImpl/addOptionalTasks()/call isEmpty", """
                if (io.papermc.paper.event.connection.configuration.PlayerCodeOfConductSendEvent.getHandlerList().getRegisteredListeners().length > 0 || !codeOfConducts.isEmpty()) { // Paper - Code of Conduct event - Fire even if empty, if there are event listeners to potentially send one
        """);
        source.replace("ServerConfigurationPacketListenerImpl/addOptionalTasks()/equal_to [2/2]", """
                        if (codeOfConduct == null && !codeOfConducts.isEmpty()) { // Paper - Code of Conduct event - Only if there are any - needed because we make this lambda run even if it's empty
        """);
        source.insert("before ServerConfigurationPacketListenerImpl/addOptionalTasks()/return", """
                        // Paper start - Code of Conduct event
                        io.papermc.paper.event.connection.configuration.PlayerCodeOfConductSendEvent event = new io.papermc.paper.event.connection.configuration.PlayerCodeOfConductSendEvent(this.paperConnection, codeOfConduct);
                        event.callEvent();
                        codeOfConduct = event.getCodeOfConduct();
                        if (codeOfConduct == null) {
                            // Immediately bail out of this task. On MC updates, double check it's still okay to finish task within startNextTask.
                            this.finishCurrentTask(ServerCodeOfConductConfigurationTask.TYPE);
                        }
                        // Paper end - Code of Conduct event
        """);
        source.insert("after ServerConfigurationPacketListenerImpl/handleClientInformation(ServerboundClientInformationPacket)/call information", """
                this.connection.channel.attr(io.papermc.paper.adventure.PaperAdventure.LOCALE_ATTRIBUTE).set(net.kyori.adventure.translation.Translator.parseLocale(packet.information().language())); // Paper
        """);
        source.replace("ServerConfigurationPacketListenerImpl/handleResourcePackResponse(ServerboundResourcePackPacket)/call action", """
                this.connection.resourcePackStatus = org.bukkit.event.player.PlayerResourcePackStatusEvent.Status.values()[packet.action().ordinal()]; // Paper
                if (packet.action().isTerminal() && packet.id().equals(this.server.getServerResourcePack().map(MinecraftServer.ServerResourcePackInfo::id).orElse(null))) { // Paper - Ignore resource pack requests that are not vanilla
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("ServerConfigurationPacketListenerImpl/handleSelectKnownPacks(ServerboundSelectKnownPacks)/equal_to", """
                    if (this.synchronizeRegistriesTask == null || this.currentTask != this.synchronizeRegistriesTask) {  // Paper - validate before sending
            """);
        }
        source.replace("ServerConfigurationPacketListenerImpl/handleConfigurationFinished(ServerboundFinishConfigurationPacket)/call canPlayerLogin", """
                    Component loginError = org.bukkit.craftbukkit.event.CraftEventFactory.handleLoginResult(playerList.canPlayerLogin(this.connection.getRemoteAddress(), new NameAndId(this.gameProfile)), this.paperConnection, this.connection, this.gameProfile, this.server, false); // Paper - Login event logic
        """);
        source.insert("after ServerConfigurationPacketListenerImpl/finishCurrentTask(ConfigurationTask.Type)", """

            // Paper start
            @Override
            public void disconnectAsync(final net.minecraft.network.DisconnectionDetails disconnectionInfo) {
                if (this.cserver.isPrimaryThread()) {
                    this.disconnect(disconnectionInfo);
                    return;
                }

                this.connection.setReadOnly();
                this.server.scheduleOnMain(() -> {
                    this.disconnect(disconnectionInfo); // Currently you cannot cancel disconnect during the config stage
                });
            }

            @Override
            public void handleCustomPayload(net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket packet) {
                super.handleCustomPayload(packet);
            }

            @Override
            public io.papermc.paper.connection.PaperPlayerConfigurationConnection paperConnection() {
                return paperConnection;
            }
            // Paper end
        """);
    }
}
