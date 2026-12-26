package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HandshakeListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import java.net.InetAddress;
        import java.util.HashMap;
        // CraftBukkit end
        """);
        source.insert("before HandshakeListener/a", """
            private static final com.google.gson.Gson gson = new com.google.gson.Gson(); // Spigot
            // CraftBukkit start - add fields
            private static final HashMap<InetAddress, Long> throttleTracker = new HashMap<InetAddress, Long>();
            private static int throttleCounter = 0;
            // CraftBukkit end

        """);
        source.insert("after HandshakeListener/b", """
            private NetworkManager getNetworkManager() { return b; } // Paper - OBFHELPER
        """);
        source.insert("before HandshakeListener/a(PacketHandshakingInSetProtocol)/greater_than", """
                        // CraftBukkit start - Connection throttle
                        try {
                            long currentTime = System.currentTimeMillis();
                            long connectionThrottle = MinecraftServer.getServer().server.getConnectionThrottle();
                            InetAddress address = ((java.net.InetSocketAddress) this.b.getSocketAddress()).getAddress();

                            synchronized (throttleTracker) {
                                if (throttleTracker.containsKey(address) && !"127.0.0.1".equals(address.getHostAddress()) && currentTime - throttleTracker.get(address) < connectionThrottle) {
                                    throttleTracker.put(address, currentTime);
                                chatmessage = new ChatMessage(com.destroystokyo.paper.PaperConfig.connectionThrottleKickMessage); // Paper - Configurable connection throttle kick message
                                    this.b.sendPacket(new PacketLoginOutDisconnect(chatmessage));
                                    this.b.close(chatmessage);
                                    return;
                                }

                                throttleTracker.put(address, currentTime);
                                throttleCounter++;
                                if (throttleCounter > 200) {
                                    throttleCounter = 0;

                                    // Cleanup stale entries
                                    java.util.Iterator iter = throttleTracker.entrySet().iterator();
                                    while (iter.hasNext()) {
                                        java.util.Map.Entry<InetAddress, Long> entry = (java.util.Map.Entry) iter.next();
                                        if (entry.getValue() > connectionThrottle) {
                                            iter.remove();
                                        }
                                    }
                                }
                            }
                        } catch (Throwable t) {
                            org.apache.logging.log4j.LogManager.getLogger().debug("Failed to check connection throttle", t);
                        }
                        // CraftBukkit end

        """);
        //? if >= 1.15.2 {
        source.replace("after HandshakeListener/a(PacketHandshakingInSetProtocol)/greater_than", "after HandshakeListener/a(PacketHandshakingInSetProtocol)/new_array [1/2]", """
                            chatmessage = new ChatMessage( java.text.MessageFormat.format( org.spigotmc.SpigotConfig.outdatedServerMessage.replaceAll("'", "''"), SharedConstants.getGameVersion().getName() ) ); // Spigot
        """);
        source.replace("after HandshakeListener/a(PacketHandshakingInSetProtocol)/less_than", "after HandshakeListener/a(PacketHandshakingInSetProtocol)/new_array [2/2]", """
                            chatmessage = new ChatMessage( java.text.MessageFormat.format( org.spigotmc.SpigotConfig.outdatedClientMessage.replaceAll("'", "''"), SharedConstants.getGameVersion().getName() ) ); // Spigot
        """);
        //?} else {
        /*source.replace("after HandshakeListener/a(PacketHandshakingInSetProtocol)/greater_than", "after HandshakeListener/a(PacketHandshakingInSetProtocol)/call a [2/4]", """
                            chatmessage = new ChatMessage( java.text.MessageFormat.format( org.spigotmc.SpigotConfig.outdatedServerMessage.replaceAll("'", "''"), SharedConstants.a().getName() ) ); // Spigot
        """);
        source.replace("after HandshakeListener/a(PacketHandshakingInSetProtocol)/less_than", "after HandshakeListener/a(PacketHandshakingInSetProtocol)/call a [4/4]", """
                            chatmessage = new ChatMessage( java.text.MessageFormat.format( org.spigotmc.SpigotConfig.outdatedClientMessage.replaceAll("'", "''"), SharedConstants.a().getName() ) ); // Spigot
        """);
        *///?}
        source.insert("after HandshakeListener/a(PacketHandshakingInSetProtocol)/new LoginListener", """
                        // Paper start - handshake event
                        boolean proxyLogicEnabled = org.spigotmc.SpigotConfig.bungee;
                        boolean handledByEvent = false;
                        // Try and handle the handshake through the event
                        if (com.destroystokyo.paper.event.player.PlayerHandshakeEvent.getHandlerList().getRegisteredListeners().length != 0) { // Hello? Can you hear me?
                            com.destroystokyo.paper.event.player.PlayerHandshakeEvent event = new com.destroystokyo.paper.event.player.PlayerHandshakeEvent(packethandshakinginsetprotocol.hostname, !proxyLogicEnabled);
                            if (event.callEvent()) {
                                // If we've failed somehow, let the client know so and go no further.
                                if (event.isFailed()) {
                                    chatmessage = new ChatMessage(event.getFailMessage());
                                    this.b.sendPacket(new PacketLoginOutDisconnect(chatmessage));
                                    this.b.close(chatmessage);
                                    return;
                                }

                                packethandshakinginsetprotocol.hostname = event.getServerHostname();
                                this.b.socketAddress = new java.net.InetSocketAddress(event.getSocketAddressHostname(), ((java.net.InetSocketAddress) this.b.getSocketAddress()).getPort());
                                this.b.spoofedUUID = event.getUniqueId();
                                this.b.spoofedProfile = gson.fromJson(event.getPropertiesJson(), com.mojang.authlib.properties.Property[].class);
                                handledByEvent = true; // Hooray, we did it!
                            }
                        }
                        // Don't try and handle default logic if it's been handled by the event.
                        if (!handledByEvent && proxyLogicEnabled) {
                        // Paper end
                            // Spigot Start
                        //if (org.spigotmc.SpigotConfig.bungee) { // Paper - comment out, we check above!
                                String[] split = packethandshakinginsetprotocol.hostname.split("\\00");
                                if ( split.length == 3 || split.length == 4 ) {
                                    packethandshakinginsetprotocol.hostname = split[0];
                                    b.socketAddress = new java.net.InetSocketAddress(split[1], ((java.net.InetSocketAddress) b.getSocketAddress()).getPort());
                                    b.spoofedUUID = com.mojang.util.UUIDTypeAdapter.fromString( split[2] );
                                } else
                                {
                                    chatmessage = new ChatMessage("If you wish to use IP forwarding, please enable it in your BungeeCord config as well!");
                                    this.b.sendPacket(new PacketLoginOutDisconnect(chatmessage));
                                    this.b.close(chatmessage);
                                    return;
                                }
                                if ( split.length == 4 )
                                {
                                    b.spoofedProfile = gson.fromJson(split[3], com.mojang.authlib.properties.Property[].class);
                                }
                            }
                            // Spigot End
                            ((LoginListener) this.b.i()).hostname = packethandshakinginsetprotocol.hostname + ":" + packethandshakinginsetprotocol.port; // CraftBukkit - set hostname
        """);
        source.insert("tail HandshakeListener/a(PacketHandshakingInSetProtocol)", """
                // Paper start - NetworkClient implementation
                this.getNetworkManager().protocolVersion = packethandshakinginsetprotocol.getProtocolVersion();
                this.getNetworkManager().virtualHost = com.destroystokyo.paper.network.PaperNetworkClient.prepareVirtualHost(packethandshakinginsetprotocol.hostname, packethandshakinginsetprotocol.port);
                // Paper end
        """);
    }
}
