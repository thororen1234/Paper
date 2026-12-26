package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerHandshakePacketListenerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ServerHandshakePacketListenerImpl/connection", """
            private static final boolean BYPASS_HOSTCHECK = Boolean.getBoolean("Paper.bypassHostCheck"); // Paper
        """);
        source.insert("before ServerHandshakePacketListenerImpl/handleIntention(ClientIntentionPacket)/currentTime", """
                            if (!(this.connection.channel.localAddress() instanceof io.netty.channel.unix.DomainSocketAddress)) { // Paper - the connection throttle is useless when you have a Unix domain socket
        """);
        source.replace("after ServerHandshakePacketListenerImpl/handleIntention(ClientIntentionPacket)/call put [1/2]", "before ServerHandshakePacketListenerImpl/handleIntention(ClientIntentionPacket)/call send [1/4]",
        //? if >= 1.19.4 {
            """
                                    Component chatmessage = io.papermc.paper.adventure.PaperAdventure.asVanilla(io.papermc.paper.configuration.GlobalConfiguration.get().messages.kick.connectionThrottle); // Paper - Configurable connection throttle kick message
        """);
        //?} else {
        /*    """
                                    Component chatmessage = org.bukkit.craftbukkit.util.CraftChatMessage.fromString(com.destroystokyo.paper.PaperConfig.connectionThrottleKickMessage, true)[0]; // Paper - Configurable connection throttle kick message // Paper - Fix hex colors not working in some kick messages
        """);
        *///?}
        source.insert("before ServerHandshakePacketListenerImpl/handleIntention(ClientIntentionPacket)/t", """
                            } // Paper - add closing bracket for if check above
        """);
        //? if >= 1.19.4 {
        source.replace("ServerHandshakePacketListenerImpl/handleIntention(ClientIntentionPacket)/ichatmutablecomponent", """
                            Component ichatmutablecomponent; // Paper - Fix hex colors not working in some kick messages
        """);
        //?} else {
        /*source.replace("after ServerHandshakePacketListenerImpl/handleIntention(ClientIntentionPacket)/not_equal_to", "after ServerHandshakePacketListenerImpl/handleIntention(ClientIntentionPacket)/chatmessage [2/4]", """
                            Component chatmessage; // Paper - Fix hex colors not working in some kick messages
        """);
        *///?}
        source.replace("before ServerHandshakePacketListenerImpl/handleIntention(ClientIntentionPacket)/if [5/10]", "after ServerHandshakePacketListenerImpl/handleIntention(ClientIntentionPacket)/access outdatedClientMessage",
        //? if >= 1.19.4 {
            """
                            if (packet.getProtocolVersion() < SharedConstants.getCurrentVersion().getProtocolVersion()) { // Paper - Fix incorrect message for outdated clients
                                ichatmutablecomponent = org.bukkit.craftbukkit.util.CraftChatMessage.fromString( java.text.MessageFormat.format( org.spigotmc.SpigotConfig.outdatedClientMessage.replaceAll("'", "''"), SharedConstants.getCurrentVersion().getName() ) , true )[0]; // Spigot // Paper - Fix hex colors not working in some kick messages
        """);
        //?} else {
        /*    """
                            if (packet.getProtocolVersion() < SharedConstants.getCurrentVersion().getProtocolVersion()) { // Paper - Fix incorrect message for outdated clients
                                chatmessage = org.bukkit.craftbukkit.util.CraftChatMessage.fromString( java.text.MessageFormat.format( org.spigotmc.SpigotConfig.outdatedClientMessage.replaceAll("'", "''"), SharedConstants.getCurrentVersion().getName() ) , true )[0]; // Spigot // Paper - Fix hex colors not working in some kick messages
        """);
        *///?}
        source.replace("ServerHandshakePacketListenerImpl/handleIntention(ClientIntentionPacket)/access outdatedServerMessage",
        //? if >= 1.19.4 {
            """
                                ichatmutablecomponent = org.bukkit.craftbukkit.util.CraftChatMessage.fromString( java.text.MessageFormat.format( org.spigotmc.SpigotConfig.outdatedServerMessage.replaceAll("'", "''"), SharedConstants.getCurrentVersion().getName() ) , true )[0]; // Spigot // Paper - Fix hex colors not working in some kick messages
        """);
        //?} else {
        /*    """
                                chatmessage = org.bukkit.craftbukkit.util.CraftChatMessage.fromString( java.text.MessageFormat.format( org.spigotmc.SpigotConfig.outdatedServerMessage.replaceAll("'", "''"), SharedConstants.getCurrentVersion().getName() ) , true )[0]; // Spigot // Paper - Fix hex colors not working in some kick messages
        """);
        *///?}
        source.insert("after ServerHandshakePacketListenerImpl/handleIntention(ClientIntentionPacket)/new ServerLoginPacketListenerImpl", """
                        // Paper start - handshake event
                        boolean proxyLogicEnabled = org.spigotmc.SpigotConfig.bungee;
                        boolean handledByEvent = false;
                        // Try and handle the handshake through the event
                        if (com.destroystokyo.paper.event.player.PlayerHandshakeEvent.getHandlerList().getRegisteredListeners().length != 0) { // Hello? Can you hear me?
                            java.net.SocketAddress socketAddress = this.connection.address;
                            String hostnameOfRemote = socketAddress instanceof java.net.InetSocketAddress ? ((java.net.InetSocketAddress) socketAddress).getHostString() : InetAddress.getLoopbackAddress().getHostAddress();
                            com.destroystokyo.paper.event.player.PlayerHandshakeEvent event = new com.destroystokyo.paper.event.player.PlayerHandshakeEvent(packet.hostName, hostnameOfRemote, !proxyLogicEnabled);
                            if (event.callEvent()) {
                                // If we've failed somehow, let the client know so and go no further.
                                if (event.isFailed()) {
                                    Component component = io.papermc.paper.adventure.PaperAdventure.asVanilla(event.failMessage());
                                    this.connection.send(new ClientboundLoginDisconnectPacket(component));
                                    this.connection.disconnect(component);
                                    return;
                                }

                                if (event.getServerHostname() != null) packet.hostName = event.getServerHostname();
                                if (event.getSocketAddressHostname() != null) this.connection.address = new java.net.InetSocketAddress(event.getSocketAddressHostname(), socketAddress instanceof java.net.InetSocketAddress ? ((java.net.InetSocketAddress) socketAddress).getPort() : 0);
                                this.connection.spoofedUUID = event.getUniqueId();
                                this.connection.spoofedProfile = gson.fromJson(event.getPropertiesJson(), com.mojang.authlib.properties.Property[].class);
                                handledByEvent = true; // Hooray, we did it!
                            }
                        }
        """);
        source.replace("after ServerHandshakePacketListenerImpl/handleIntention(ClientIntentionPacket)/split", "head ServerHandshakePacketListenerImpl/handleIntention(ClientIntentionPacket)/block [14/19]", """
                            // Don't try and handle default logic if it's been handled by the event.
                            if (!handledByEvent && proxyLogicEnabled) {
                                // Paper end
                            // if (org.spigotmc.SpigotConfig.bungee) { // Paper - comment out, we check above!
                                if ( ( split.length == 3 || split.length == 4 ) && ( ServerHandshakePacketListenerImpl.BYPASS_HOSTCHECK || ServerHandshakePacketListenerImpl.HOST_PATTERN.matcher( split[1] ).matches() ) ) { // Paper
                                    // Paper start - Unix domain socket support
                                    java.net.SocketAddress socketAddress = connection.getRemoteAddress();
        """);
        source.replace("ServerHandshakePacketListenerImpl/handleIntention(ClientIntentionPacket)/call getPort", """
                                    connection.address = new java.net.InetSocketAddress(split[1], socketAddress instanceof java.net.InetSocketAddress ? ((java.net.InetSocketAddress) socketAddress).getPort() : 0);
                                    // Paper end
        """);
        source.insert("tail ServerHandshakePacketListenerImpl/handleIntention(ClientIntentionPacket)", """
                // Paper start - NetworkClient implementation
                this.connection.protocolVersion = packet.getProtocolVersion();
                this.connection.virtualHost = com.destroystokyo.paper.network.PaperNetworkClient.prepareVirtualHost(packet.hostName, packet.port);
                // Paper end
        """);
    }
}
