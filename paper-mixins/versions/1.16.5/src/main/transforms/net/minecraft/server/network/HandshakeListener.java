package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HandshakeListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before HandshakeListener", """
        // CraftBukkit start
        import java.net.InetAddress;
        import java.util.HashMap;
        // CraftBukkit end

        """);
        source.insert("before HandshakeListener/a", """
            // Spigot start
            private static final com.google.gson.Gson gson = new com.google.gson.Gson();
            static final java.util.regex.Pattern HOST_PATTERN = java.util.regex.Pattern.compile("[0-9a-f\\\\.:]{0,45}");
            static final java.util.regex.Pattern PROP_PATTERN = java.util.regex.Pattern.compile("\\\\w{0,16}");
            // Spigot end
            // CraftBukkit start - add fields
            private static final HashMap<InetAddress, Long> throttleTracker = new HashMap<InetAddress, Long>();
            private static int throttleCounter = 0;
            // CraftBukkit end
        """);
        source.replace("after HandshakeListener/b", "after HandshakeListener/c", """
            private final NetworkManager c; final NetworkManager getNetworkManager() { return this.c; } // Paper - OBFHELPER
            private static final boolean BYPASS_HOSTCHECK = Boolean.getBoolean("Paper.bypassHostCheck"); // Paper
        """);
        source.insert("before HandshakeListener/a(PacketHandshakingInSetProtocol)/not_equal_to", """
                        // CraftBukkit start - Connection throttle
                        try {
                            if (!(this.c.channel.localAddress() instanceof io.netty.channel.unix.DomainSocketAddress)) { // Paper - the connection throttle is useless when you have a Unix domain socket
                            long currentTime = System.currentTimeMillis();
                            long connectionThrottle = this.b.server.getConnectionThrottle();
                            InetAddress address = ((java.net.InetSocketAddress) this.c.getSocketAddress()).getAddress();

                            synchronized (throttleTracker) {
                                if (throttleTracker.containsKey(address) && !"127.0.0.1".equals(address.getHostAddress()) && currentTime - throttleTracker.get(address) < connectionThrottle) {
                                    throttleTracker.put(address, currentTime);
                                    IChatBaseComponent chatmessage = org.bukkit.craftbukkit.util.CraftChatMessage.fromString(com.destroystokyo.paper.PaperConfig.connectionThrottleKickMessage, true)[0]; // Paper - Configurable connection throttle kick message // Paper - Fix hex colors not working in some kick messages
                                    this.c.sendPacket(new PacketLoginOutDisconnect(chatmessage));
                                    this.c.close(chatmessage);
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
                            } // Paper - add closing bracket for if check above
                        } catch (Throwable t) {
                            org.apache.logging.log4j.LogManager.getLogger().debug("Failed to check connection throttle", t);
                        }
                        // CraftBukkit end
        """);
        source.replace("after HandshakeListener/a(PacketHandshakingInSetProtocol)/not_equal_to", "after HandshakeListener/a(PacketHandshakingInSetProtocol)/chatmessage", """
                            IChatBaseComponent chatmessage; // Paper - Fix hex colors not working in some kick messages
        """);
        source.replace("after HandshakeListener/a(PacketHandshakingInSetProtocol)/less_than", "tail HandshakeListener/a(PacketHandshakingInSetProtocol)/block [3/7]", """
                                chatmessage = org.bukkit.craftbukkit.util.CraftChatMessage.fromString( java.text.MessageFormat.format( org.spigotmc.SpigotConfig.outdatedClientMessage.replaceAll("'", "''"), SharedConstants.getGameVersion().getName() ) , true )[0]; // Spigot // Paper - Fix hex colors not working in some kick messages
        """);
        source.replace("head HandshakeListener/a(PacketHandshakingInSetProtocol)/block [4/7]", "tail HandshakeListener/a(PacketHandshakingInSetProtocol)/block [4/7]", """
                                chatmessage = org.bukkit.craftbukkit.util.CraftChatMessage.fromString( java.text.MessageFormat.format( org.spigotmc.SpigotConfig.outdatedServerMessage.replaceAll("'", "''"), SharedConstants.getGameVersion().getName() ) , true )[0]; // Spigot // Paper - Fix hex colors not working in some kick messages
        """);
        source.insert("after HandshakeListener/a(PacketHandshakingInSetProtocol)/new LoginListener", """
                        // Paper start - handshake event
                        boolean proxyLogicEnabled = org.spigotmc.SpigotConfig.bungee;
                        boolean handledByEvent = false;
                        // Try and handle the handshake through the event
                        if (com.destroystokyo.paper.event.player.PlayerHandshakeEvent.getHandlerList().getRegisteredListeners().length != 0) { // Hello? Can you hear me?
                            java.net.SocketAddress socketAddress = this.getNetworkManager().socketAddress;
                            String hostnameOfRemote = socketAddress instanceof java.net.InetSocketAddress ? ((java.net.InetSocketAddress) socketAddress).getHostString() : InetAddress.getLoopbackAddress().getHostAddress();
                            com.destroystokyo.paper.event.player.PlayerHandshakeEvent event = new com.destroystokyo.paper.event.player.PlayerHandshakeEvent(packethandshakinginsetprotocol.hostname, hostnameOfRemote, !proxyLogicEnabled);
                            if (event.callEvent()) {
                                // If we've failed somehow, let the client know so and go no further.
                                if (event.isFailed()) {
                                    IChatBaseComponent chatmessage = org.bukkit.craftbukkit.util.CraftChatMessage.fromString(event.getFailMessage(), true)[0]; // Paper - Fix hex colors not working in some kick messages
                                    this.getNetworkManager().sendPacket(new PacketLoginOutDisconnect(chatmessage));
                                    this.getNetworkManager().close(chatmessage);
                                    return;
                                }

                                if (event.getServerHostname() != null) packethandshakinginsetprotocol.hostname = event.getServerHostname();
                                if (event.getSocketAddressHostname() != null) this.getNetworkManager().socketAddress = new java.net.InetSocketAddress(event.getSocketAddressHostname(), socketAddress instanceof java.net.InetSocketAddress ? ((java.net.InetSocketAddress) socketAddress).getPort() : 0);
                                this.getNetworkManager().spoofedUUID = event.getUniqueId();
                                this.getNetworkManager().spoofedProfile = gson.fromJson(event.getPropertiesJson(), com.mojang.authlib.properties.Property[].class);
                                handledByEvent = true; // Hooray, we did it!
                            }
                        }
                        // Don't try and handle default logic if it's been handled by the event.
                        if (!handledByEvent && proxyLogicEnabled) {
                        // Paper end
                            // Spigot Start
                        //if (org.spigotmc.SpigotConfig.bungee) { // Paper - comment out, we check above!
                                String[] split = packethandshakinginsetprotocol.hostname.split("\\00");
                                if ( ( split.length == 3 || split.length == 4 ) && ( BYPASS_HOSTCHECK || HOST_PATTERN.matcher( split[1] ).matches() ) ) { // Paper
                                    // Paper start - Unix domain socket support
                                    java.net.SocketAddress socketAddress = c.getSocketAddress();
                                    packethandshakinginsetprotocol.hostname = split[0];
                                    c.socketAddress = new java.net.InetSocketAddress(split[1], socketAddress instanceof java.net.InetSocketAddress ? ((java.net.InetSocketAddress) socketAddress).getPort() : 0);
                                    // Paper end
                                    c.spoofedUUID = com.mojang.util.UUIDTypeAdapter.fromString( split[2] );
                                } else
                                {
                                    ChatMessage chatmessage = new ChatMessage("If you wish to use IP forwarding, please enable it in your BungeeCord config as well!");
                                    this.c.sendPacket(new PacketLoginOutDisconnect(chatmessage));
                                    this.c.close(chatmessage);
                                    return;
                                }
                                if ( split.length == 4 )
                                {
                                    c.spoofedProfile = gson.fromJson(split[3], com.mojang.authlib.properties.Property[].class);
                                }
                            }
                            // Spigot End
                            ((LoginListener) this.c.j()).hostname = packethandshakinginsetprotocol.hostname + ":" + packethandshakinginsetprotocol.port; // CraftBukkit - set hostname
        """);
        source.insert("tail HandshakeListener/a(PacketHandshakingInSetProtocol)", """
                // Paper start - NetworkClient implementation
                this.getNetworkManager().protocolVersion = packethandshakinginsetprotocol.getProtocolVersion();
                this.getNetworkManager().virtualHost = com.destroystokyo.paper.network.PaperNetworkClient.prepareVirtualHost(packethandshakinginsetprotocol.hostname, packethandshakinginsetprotocol.port);
                // Paper end
        """);
    }
}
