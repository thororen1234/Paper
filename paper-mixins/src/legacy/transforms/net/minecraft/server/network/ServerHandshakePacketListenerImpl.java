package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerHandshakePacketListenerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ServerHandshakePacketListenerImpl/connection", """
            private static final boolean BYPASS_HOSTCHECK = Boolean.getBoolean("Paper.bypassHostCheck"); // Paper
        """);
        source.insert("tail ServerHandshakePacketListenerImpl/handleIntention(ClientIntentionPacket)", """
                // Paper start - NetworkClient implementation
                this.connection.protocolVersion = packet.protocolVersion();
                this.connection.virtualHost = com.destroystokyo.paper.network.PaperNetworkClient.prepareVirtualHost(packet.hostName(), packet.port());
                // Paper end
        """);
        source.insert(
            //? if >= 1.21.3 {
            "before ServerHandshakePacketListenerImpl/beginLogin(ClientIntentionPacket, boolean)/use System",
            //?} else {
            /*"before ServerHandshakePacketListenerImpl/beginLogin(ClientIntentionPacket, boolean)/currentTime",
            *///?}
            """
                    if (!(this.connection.channel.localAddress() instanceof io.netty.channel.unix.DomainSocketAddress)) { // Paper - Unix domain socket support; the connection throttle is useless when you have a Unix domain socket
        """);
        source.replace(
            //? if >= 1.21.3 {
            "ServerHandshakePacketListenerImpl/beginLogin(ClientIntentionPacket, boolean)/chatmessage [1/3]",
            //?} else {
            /*"after ServerHandshakePacketListenerImpl/beginLogin(ClientIntentionPacket, boolean)/call put [1/2]", "before ServerHandshakePacketListenerImpl/beginLogin(ClientIntentionPacket, boolean)/call send [1/4]",
            *///?}
            """
                                    Component chatmessage = io.papermc.paper.adventure.PaperAdventure.asVanilla(io.papermc.paper.configuration.GlobalConfiguration.get().messages.kick.connectionThrottle); // Paper - Configurable connection throttle kick message
        """);
        source.insert("before ServerHandshakePacketListenerImpl/beginLogin(ClientIntentionPacket, boolean)/t", """
                    } // Paper - Unix domain socket support
        """);
        source.replace(
            //? if >= 1.21.3 {
            "ServerHandshakePacketListenerImpl/beginLogin(ClientIntentionPacket, boolean)/ichatmutablecomponent",
            //?} else {
            /*"after ServerHandshakePacketListenerImpl/beginLogin(ClientIntentionPacket, boolean)/not_equal_to", "after ServerHandshakePacketListenerImpl/beginLogin(ClientIntentionPacket, boolean)/ichatmutablecomponent",
            *///?}
            """
                            net.kyori.adventure.text.Component adventureComponent; // Paper - Fix hex colors not working in some kick messages
        """);
        source.replace("ServerHandshakePacketListenerImpl/beginLogin(ClientIntentionPacket, boolean)/access outdatedClientMessage", """
                                adventureComponent = net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(java.text.MessageFormat.format(org.spigotmc.SpigotConfig.outdatedClientMessage.replaceAll("'", "''"), SharedConstants.getCurrentVersion().getName())); // Spigot // Paper - Fix hex colors not working in some kick messages
        """);
        source.replace("ServerHandshakePacketListenerImpl/beginLogin(ClientIntentionPacket, boolean)/access outdatedServerMessage", """
                                adventureComponent = net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(java.text.MessageFormat.format(org.spigotmc.SpigotConfig.outdatedServerMessage.replaceAll("'", "''"), SharedConstants.getCurrentVersion().getName())); // Spigot // Paper - Fix hex colors not working in some kick messages
        """);
        //? if >= 1.21.3 {
        source.insert("before ServerHandshakePacketListenerImpl/beginLogin(ClientIntentionPacket, boolean)/call send [2/4]", """
                            Component ichatmutablecomponent = io.papermc.paper.adventure.PaperAdventure.asVanilla(adventureComponent); // Paper - Fix hex colors not working in some kick messages

        """);
        source.insert("after ServerHandshakePacketListenerImpl/beginLogin(ClientIntentionPacket, boolean)/use transfer",
        //?} else {
        /*source.insert("after ServerHandshakePacketListenerImpl/beginLogin(ClientIntentionPacket, boolean)/if [5/9]", """

                            Component ichatmutablecomponent = io.papermc.paper.adventure.PaperAdventure.asVanilla(adventureComponent); // Paper - Fix hex colors not working in some kick messages
        """);
        source.insert("after ServerHandshakePacketListenerImpl/beginLogin(ClientIntentionPacket, boolean)/call setupInboundProtocol",
        *///?}
            """
                    // Paper start - PlayerHandshakeEvent
                    boolean proxyLogicEnabled = org.spigotmc.SpigotConfig.bungee;
                    boolean handledByEvent = false;
                    // Try and handle the handshake through the event
                    if (com.destroystokyo.paper.event.player.PlayerHandshakeEvent.getHandlerList().getRegisteredListeners().length != 0) { // Hello? Can you hear me?
                        java.net.SocketAddress socketAddress = this.connection.address;
                        String hostnameOfRemote = socketAddress instanceof java.net.InetSocketAddress ? ((java.net.InetSocketAddress) socketAddress).getHostString() : InetAddress.getLoopbackAddress().getHostAddress();
                        com.destroystokyo.paper.event.player.PlayerHandshakeEvent event = new com.destroystokyo.paper.event.player.PlayerHandshakeEvent(packet.hostName(), hostnameOfRemote, !proxyLogicEnabled);
                        if (event.callEvent()) {
                            // If we've failed somehow, let the client know so and go no further.
                            if (event.isFailed()) {
                                Component component = io.papermc.paper.adventure.PaperAdventure.asVanilla(event.failMessage());
                                this.connection.send(new ClientboundLoginDisconnectPacket(component));
                                this.connection.disconnect(component);
                                return;
                            }

                            if (event.getServerHostname() != null) {
                                // change hostname
                                packet = new ClientIntentionPacket(
                                    packet.protocolVersion(),
                                    event.getServerHostname(),
                                    packet.port(),
                                    packet.intention()
                                );
                            }
                            if (event.getSocketAddressHostname() != null) this.connection.address = new java.net.InetSocketAddress(event.getSocketAddressHostname(), socketAddress instanceof java.net.InetSocketAddress ? ((java.net.InetSocketAddress) socketAddress).getPort() : 0);
                            this.connection.spoofedUUID = event.getUniqueId();
                            this.connection.spoofedProfile = gson.fromJson(event.getPropertiesJson(), com.mojang.authlib.properties.Property[].class);
                            handledByEvent = true; // Hooray, we did it!
                        }
                    }
                    // Paper end
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before ServerHandshakePacketListenerImpl/beginLogin(ClientIntentionPacket, boolean)/access bungee", "before ServerHandshakePacketListenerImpl/beginLogin(ClientIntentionPacket, boolean)/access hostname",
            //?} else {
            /*"after ServerHandshakePacketListenerImpl/beginLogin(ClientIntentionPacket, boolean)/split", "before ServerHandshakePacketListenerImpl/beginLogin(ClientIntentionPacket, boolean)/access hostname",
            *///?}
            """
                    if (!handledByEvent && proxyLogicEnabled) { // Paper
                        // if (org.spigotmc.SpigotConfig.bungee) { // Paper - comment out, we check above!
                        if ( ( split.length == 3 || split.length == 4 ) && ( ServerHandshakePacketListenerImpl.BYPASS_HOSTCHECK || ServerHandshakePacketListenerImpl.HOST_PATTERN.matcher( split[1] ).matches() ) ) { // Paper - Add bypass host check
                            // Paper start - Unix domain socket support
                            java.net.SocketAddress socketAddress = this.connection.getRemoteAddress();
        """);
        source.replace("ServerHandshakePacketListenerImpl/beginLogin(ClientIntentionPacket, boolean)/call getPort", """
                            this.connection.address = new java.net.InetSocketAddress(split[1], socketAddress instanceof java.net.InetSocketAddress ? ((java.net.InetSocketAddress) socketAddress).getPort() : 0);
                            // Paper end - Unix domain socket support
        """);
    }
}
