package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerLoginPacketListenerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerLoginPacketListenerImpl/RANDOM", """
            private static final RandomSource RANDOM = new org.bukkit.craftbukkit.util.RandomSourceWrapper(new java.util.Random()); // Paper - This is called across threads, make safe
        """);
        source.insert("after ServerLoginPacketListenerImpl/delayedAcceptPlayer", """
            public boolean iKnowThisMayNotBeTheBestIdeaButPleaseDisableUsernameValidation = false; // Paper - username validation overriding
            private int velocityLoginMessageId = -1; // Paper - Velocity support
        """);
        source.insert("after ServerLoginPacketListenerImpl/tick()/modifiers", """
                // Paper start - Do not allow logins while the server is shutting down
                if (!MinecraftServer.getServer().isRunning()) {
                    this.disconnect(org.bukkit.craftbukkit.util.CraftChatMessage.fromString(org.spigotmc.SpigotConfig.restartMessage)[0]);
                    return;
                }
                // Paper end
        """);
        source.replace("ServerLoginPacketListenerImpl/tick()/call handleAcceptedLogin", """
                    // Paper start - prevent logins to be processed even though disconnect was called
                    if (connection.isConnected()) {
                        this.handleAcceptedLogin();
                    }
                    // Paper end
        """);
        source.replace("after ServerLoginPacketListenerImpl/disconnect(String)/s", "tail ServerLoginPacketListenerImpl/disconnect(String)", """
                this.disconnect(org.bukkit.craftbukkit.util.CraftChatMessage.fromString(s, true)[0]); // Paper - Fix hex colors not working in some kick messages
        """);
        source.insert("after ServerLoginPacketListenerImpl/disconnect(Component)", """

            private static final java.util.concurrent.ExecutorService authenticatorPool = java.util.concurrent.Executors.newCachedThreadPool(new com.google.common.util.concurrent.ThreadFactoryBuilder().setNameFormat("User Authenticator #%d").setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER)).build()); // Paper - Cache authenticator threads
        """);
        source.insert("after ServerLoginPacketListenerImpl/handleAcceptedLogin()/call translatable", """
                        // Paper start
                        if (MinecraftServer.getServer().isDebugging()) {
                            io.papermc.paper.util.TraceUtil.printStackTrace(exception);
                        }
                        // Paper end
        """);
        source.replace("head ServerLoginPacketListenerImpl/getUserName()", "tail ServerLoginPacketListenerImpl/getUserName()", """
                // Paper start
                String ip = io.papermc.paper.configuration.GlobalConfiguration.get().logging.logPlayerIpAddresses ? String.valueOf(this.connection.getRemoteAddress()) : "<ip address withheld>";
                return this.gameProfile != null ? this.gameProfile + " (" + ip + ")" : String.valueOf(ip);
                // Paper end
        """);
        source.insert("after ServerLoginPacketListenerImpl/getUserName()", """

            // Paper start - validate usernames
            public static boolean validateUsername(String in) {
                if (in == null || in.isEmpty() || in.length() > 16) {
                    return false;
                }

                for (int i = 0, len = in.length(); i < len; ++i) {
                    char c = in.charAt(i);

                    if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || (c == '_' || c == '.')) {
                        continue;
                    }

                    return false;
                }

                return true;
            }
            // Paper end - validate usernames
        """);
        source.insert("before ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/gameprofile", """
                // Paper start - validate usernames
                if (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.isProxyOnlineMode() && io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.performUsernameValidation) {
                    if (!this.iKnowThisMayNotBeTheBestIdeaButPleaseDisableUsernameValidation && !validateUsername(packet.name())) {
                        ServerLoginPacketListenerImpl.this.disconnect("Failed to verify username!");
                        return;
                    }
                }
                // Paper end - validate usernames
        """);
        source.insert("head ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/block [5/5]", """
                        // Paper start - Velocity support
                        if (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled) {
                            this.velocityLoginMessageId = java.util.concurrent.ThreadLocalRandom.current().nextInt();
                            net.minecraft.network.FriendlyByteBuf buf = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
                            buf.writeByte(com.destroystokyo.paper.proxy.VelocityProxy.MAX_SUPPORTED_FORWARDING_VERSION);
                            net.minecraft.network.protocol.login.ClientboundCustomQueryPacket packet1 = new net.minecraft.network.protocol.login.ClientboundCustomQueryPacket(this.velocityLoginMessageId, com.destroystokyo.paper.proxy.VelocityProxy.PLAYER_INFO_CHANNEL, buf);
                            this.connection.send(packet1);
                            return;
                        }
                        // Paper end
        """);
        source.replace("before ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/plus", "before ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/anonymous/run()", """
                    // Paper start - Cache authenticator threads
                    authenticatorPool.execute(new Runnable() {
        """);
        source.replace("tail ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/anonymous", "after ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/anonymous", """
                    });
                    // Paper end
        """);
        source.replace("before ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/cipher", "after ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/cipher1", """
                    // Paper start
        //            Cipher cipher = Crypt.getCipher(2, secretkey);
        //            Cipher cipher1 = Crypt.getCipher(1, secretkey);
                    // Paper end
        """);
        source.replace("before ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/call setEncryptionKey", "before ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/catch", """
                    this.connection.setupEncryption(secretkey); // Paper
        """);
        source.replace("ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/plus", """
                // Paper start - Cache authenticator threads
                authenticatorPool.execute(new Runnable() {
        """);
        source.replace("head ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/block [9/10]", "before ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/call error [2/2]", """
                                ServerLoginPacketListenerImpl.this.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(io.papermc.paper.configuration.GlobalConfiguration.get().messages.kick.authenticationServersDown)); // Paper
        """);
        source.replace("tail ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous", "tail ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)", """
                });
                // Paper end
        """);
        source.insert("head ServerLoginPacketListenerImpl/LoginHandler/fireEvents()", """
                                // Paper start - Velocity support
                                if (ServerLoginPacketListenerImpl.this.velocityLoginMessageId == -1 && io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled) {
                                    disconnect("This server requires you to connect with Velocity.");
                                    return;
                                }
                                // Paper end
        """);
        source.insert("after ServerLoginPacketListenerImpl/LoginHandler/fireEvents()/address", """
                                java.net.InetAddress rawAddress = ((java.net.InetSocketAddress) connection.channel.remoteAddress()).getAddress(); // Paper
        """);
        source.replace("ServerLoginPacketListenerImpl/LoginHandler/fireEvents()/asyncEvent", """
                                // Paper start
                                com.destroystokyo.paper.profile.PlayerProfile profile = com.destroystokyo.paper.profile.CraftPlayerProfile.asBukkitMirror(ServerLoginPacketListenerImpl.this.gameProfile);
                                AsyncPlayerPreLoginEvent asyncEvent = new AsyncPlayerPreLoginEvent(playerName, address, rawAddress, uniqueId, profile, ServerLoginPacketListenerImpl.this.connection.hostname); // Paper - add rawAddress & hostname
        """);
        source.insert("after ServerLoginPacketListenerImpl/LoginHandler/fireEvents()/call callEvent", """
                                profile = asyncEvent.getPlayerProfile();
                                profile.complete(true); // Paper - setPlayerProfileAPI
                                gameProfile = com.destroystokyo.paper.profile.CraftPlayerProfile.asAuthlibCopy(profile);
                                playerName = gameProfile.getName();
                                uniqueId = gameProfile.getId();
                                // Paper end
        """);
        source.replace("ServerLoginPacketListenerImpl/LoginHandler/fireEvents()/call disallow", """
                                        event.disallow(asyncEvent.getResult(), asyncEvent.kickMessage()); // Paper - Adventure
        """);
        source.replace("after ServerLoginPacketListenerImpl/LoginHandler/fireEvents()/call get", "before ServerLoginPacketListenerImpl/LoginHandler/fireEvents()/return [1/2]", """
                                        ServerLoginPacketListenerImpl.this.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.kickMessage())); // Paper - Adventure
        """);
        source.replace("after ServerLoginPacketListenerImpl/LoginHandler/fireEvents()/call getLoginResult", "before ServerLoginPacketListenerImpl/LoginHandler/fireEvents()/return [2/2]", """
                                        ServerLoginPacketListenerImpl.this.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(asyncEvent.kickMessage())); // Paper - Adventure
        """);
        source.insert("head ServerLoginPacketListenerImpl/handleCustomQueryPacket(ServerboundCustomQueryPacket)", """
                // Paper start - Velocity support
                if (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled && packet.getTransactionId() == this.velocityLoginMessageId) {
                    net.minecraft.network.FriendlyByteBuf buf = packet.getData();
                    if (buf == null) {
                        this.disconnect("This server requires you to connect with Velocity.");
                        return;
                    }

                    if (!com.destroystokyo.paper.proxy.VelocityProxy.checkIntegrity(buf)) {
                        this.disconnect("Unable to verify player details");
                        return;
                    }

                    int version = buf.readVarInt();
                    if (version > com.destroystokyo.paper.proxy.VelocityProxy.MAX_SUPPORTED_FORWARDING_VERSION) {
                        throw new IllegalStateException("Unsupported forwarding version " + version + ", wanted upto " + com.destroystokyo.paper.proxy.VelocityProxy.MAX_SUPPORTED_FORWARDING_VERSION);
                    }

                    java.net.SocketAddress listening = this.connection.getRemoteAddress();
                    int port = 0;
                    if (listening instanceof java.net.InetSocketAddress) {
                        port = ((java.net.InetSocketAddress) listening).getPort();
                    }
                    this.connection.address = new java.net.InetSocketAddress(com.destroystokyo.paper.proxy.VelocityProxy.readAddress(buf), port);

                    this.gameProfile = com.destroystokyo.paper.proxy.VelocityProxy.createProfile(buf);

                    //TODO Update handling for lazy sessions, might not even have to do anything?

                    // Proceed with login
                    authenticatorPool.execute(() -> {
                        try {
                            new LoginHandler().fireEvents();
                        } catch (Exception ex) {
                            disconnect("Failed to verify username!");
                            server.server.getLogger().log(java.util.logging.Level.WARNING, "Exception verifying " + gameProfile.getName(), ex);
                        }
                    });
                    return;
                }
                // Paper end
        """);
    }
}
