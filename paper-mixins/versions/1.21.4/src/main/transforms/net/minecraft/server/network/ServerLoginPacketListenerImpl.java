package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerLoginPacketListenerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access slf4j", """
        // CraftBukkit start
        import net.minecraft.network.protocol.Packet;
        import net.minecraft.network.protocol.PacketUtils;
        import org.bukkit.craftbukkit.entity.CraftPlayer;
        import org.bukkit.craftbukkit.util.Waitable;
        import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
        import org.bukkit.event.player.PlayerPreLoginEvent;
        """);
        source.replace("before ServerLoginPacketListenerImpl", "after ServerLoginPacketListenerImpl/use TickablePacketListener", """
        public class ServerLoginPacketListenerImpl implements ServerLoginPacketListener, TickablePacketListener, CraftPlayer.TransferCookieConnection {
            // CraftBukkit end
        """);
        source.insert("before ServerLoginPacketListenerImpl/MAX_TICKS_BEFORE_LOGIN", """
            private static final java.util.concurrent.ExecutorService authenticatorPool = java.util.concurrent.Executors.newCachedThreadPool(new com.google.common.util.concurrent.ThreadFactoryBuilder().setNameFormat("User Authenticator #%d").setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER)).build()); // Paper - Cache authenticator threads
        """);
        source.insert("after ServerLoginPacketListenerImpl/transferred", """
            private net.minecraft.server.level.ServerPlayer player; // CraftBukkit
            public boolean iKnowThisMayNotBeTheBestIdeaButPleaseDisableUsernameValidation = false; // Paper - username validation overriding
            private int velocityLoginMessageId = -1; // Paper - Add Velocity IP Forwarding Support
        """);
        source.insert("before ServerLoginPacketListenerImpl/tick()", """
            // CraftBukkit start
            @Override
            public boolean isTransferred() {
                return this.transferred;
            }

            @Override
            public net.minecraft.network.ConnectionProtocol getProtocol() {
                return net.minecraft.network.ConnectionProtocol.LOGIN;
            }

            @Override
            public void sendPacket(Packet<?> packet) {
                this.connection.send(packet);
            }

            @Override
            public void kickPlayer(Component reason, org.bukkit.event.player.PlayerKickEvent.Cause cause) { // Paper - kick event causes - during login, no event can be called.
                this.disconnect(reason);
            }
            // CraftBukkit end

        """);
        source.insert("before ServerLoginPacketListenerImpl/tick()/access VERIFYING", """
                // Paper start - Do not allow logins while the server is shutting down
                if (!this.server.isRunning()) {
                    this.disconnect(org.bukkit.craftbukkit.util.CraftChatMessage.fromString(org.spigotmc.SpigotConfig.restartMessage)[0]);
                    return;
                }
                // Paper end - Do not allow logins while the server is shutting down

        """);
        source.insert("before ServerLoginPacketListenerImpl/tick()/call verifyLoginAndFinishConnectionSetup", """
                    if (this.connection.isConnected()) { // Paper - prevent logins to be processed even though disconnect was called
        """);
        source.insert("after ServerLoginPacketListenerImpl/tick()/call verifyLoginAndFinishConnectionSetup", """
                    } // Paper - prevent logins to be processed even though disconnect was called
                }

                // CraftBukkit start
                if (this.state == ServerLoginPacketListenerImpl.State.WAITING_FOR_COOKIES && !this.player.getBukkitEntity().isAwaitingCookies()) {
                    this.postCookies(this.authenticatedProfile);
        """);
        source.insert("after ServerLoginPacketListenerImpl/tick()/if [1/3]", """
                // CraftBukkit end
        """);
        source.insert("before ServerLoginPacketListenerImpl/isAcceptingMessages()", """
            // CraftBukkit start
            @Deprecated
            public void disconnect(String reason) {
                this.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(reason))); // Paper - Fix hex colors not working in some kick messages
            }
            // CraftBukkit end

        """);
        source.replace("ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/use StringUtil", """
                // Paper start - Validate usernames
                if (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.isProxyOnlineMode()
                    && io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.performUsernameValidation
                    && !this.iKnowThisMayNotBeTheBestIdeaButPleaseDisableUsernameValidation) {
                    Validate.validState(StringUtil.isReasonablePlayerName(packet.name()), "Invalid characters in username");
                }
                // Paper end - Validate usernames
        """);
        source.replace("ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/use UUIDUtil", """
                        // Paper start - Add Velocity IP Forwarding Support
                        if (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled) {
                            this.velocityLoginMessageId = java.util.concurrent.ThreadLocalRandom.current().nextInt();
                            net.minecraft.network.FriendlyByteBuf buf = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
                            buf.writeByte(com.destroystokyo.paper.proxy.VelocityProxy.MAX_SUPPORTED_FORWARDING_VERSION);
                            net.minecraft.network.protocol.login.ClientboundCustomQueryPacket packet1 = new net.minecraft.network.protocol.login.ClientboundCustomQueryPacket(this.velocityLoginMessageId, new net.minecraft.network.protocol.login.ClientboundCustomQueryPacket.PlayerInfoChannelPayload(com.destroystokyo.paper.proxy.VelocityProxy.PLAYER_INFO_CHANNEL, buf));
                            this.connection.send(packet1);
                            return;
                        }
                        // Paper end - Add Velocity IP Forwarding Support
                        // CraftBukkit start
                        // Paper start - Cache authenticator threads
                        authenticatorPool.execute(() -> {
                            try {
                                GameProfile gameprofile = ServerLoginPacketListenerImpl.this.createOfflineProfile(ServerLoginPacketListenerImpl.this.requestedUsername); // Spigot

                                gameprofile = ServerLoginPacketListenerImpl.this.callPlayerPreLoginEvents(gameprofile); // Paper - Add more fields to AsyncPlayerPreLoginEvent
                                ServerLoginPacketListenerImpl.LOGGER.info("UUID of player {} is {}", gameprofile.getName(), gameprofile.getId());
                                ServerLoginPacketListenerImpl.this.startClientVerification(gameprofile);
                            } catch (Exception ex) {
                                ServerLoginPacketListenerImpl.this.disconnect("Failed to verify username!");
                                ServerLoginPacketListenerImpl.this.server.server.getLogger().log(java.util.logging.Level.WARNING, "Exception verifying " + ServerLoginPacketListenerImpl.this.requestedUsername, ex);
                            }
                        });
                        // Paper end - Cache authenticator threads
                        // CraftBukkit end
        """);
        source.replace("before ServerLoginPacketListenerImpl/verifyLoginAndFinishConnectionSetup(GameProfile)/component", "after ServerLoginPacketListenerImpl/verifyLoginAndFinishConnectionSetup(GameProfile)/call disconnect", """
                // CraftBukkit start - fire PlayerLoginEvent
                this.player = playerList.canPlayerLogin(this, profile); // CraftBukkit
                if (this.player != null) {
                    if (this.player.getBukkitEntity().isAwaitingCookies()) {
                        this.state = ServerLoginPacketListenerImpl.State.WAITING_FOR_COOKIES;
                    } else {
                        this.postCookies(profile);
                    }
                }
            }

            private void postCookies(GameProfile profile) {
                PlayerList playerList = this.server.getPlayerList();

                if (this.player == null) {
                    // this.disconnect(component);
                    // CraftBukkit end
        """);
        source.replace("ServerLoginPacketListenerImpl/verifyLoginAndFinishConnectionSetup(GameProfile)/flag", """
                    boolean flag = playerList.disconnectAllPlayersWithProfile(profile, this.player); // CraftBukkit - add player reference
        """);
        source.replace("before ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/cipher", "after ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/cipher1", "");
        source.replace("ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/use cipher", """
                    this.connection.setEncryptionKey(secretKey); // Paper - Use Velocity cipher
        """);
        source.replace("ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/plus", """
                // Paper start - Cache authenticator threads
                authenticatorPool.execute(new Runnable() {
        """);
        source.insert("before ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/call info", """
                                // CraftBukkit start - fire PlayerPreLoginEvent
                                if (!ServerLoginPacketListenerImpl.this.connection.isConnected()) {
                                    return;
                                }
                                gameProfile = ServerLoginPacketListenerImpl.this.callPlayerPreLoginEvents(gameProfile); // Paper - Add more fields to AsyncPlayerPreLoginEvent
                                // CraftBukkit end
        """);
        source.replace("before ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/access this [5/9]", "tail ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/block [4/8]", """
                                ServerLoginPacketListenerImpl.this.startClientVerification(ServerLoginPacketListenerImpl.this.createOfflineProfile(string1)); // Spigot
        """);
        source.replace("before ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/access this [8/9]", "tail ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/block [7/8]", """
                                ServerLoginPacketListenerImpl.this.startClientVerification(ServerLoginPacketListenerImpl.this.createOfflineProfile(string1)); // Spigot
        """);
        source.replace("head ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/block [8/8]", "after ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/access this [9/9]", """
                                ServerLoginPacketListenerImpl.this.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(io.papermc.paper.configuration.GlobalConfiguration.get().messages.kick.authenticationServersDown)); // Paper - Configurable kick message
        """);
        source.insert("tail ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/block [6/8]", """
                            // CraftBukkit start - catch all exceptions
                        } catch (Exception ex) {
                            ServerLoginPacketListenerImpl.this.disconnect("Failed to verify username!");
                            ServerLoginPacketListenerImpl.LOGGER.warn("Exception verifying {}", string1, ex);
                            // CraftBukkit end
        """);
        source.replace("tail ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous", "tail ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)", """
                });
                // Paper end - Cache authenticator threads
        """);
        source.insert("before ServerLoginPacketListenerImpl/handleCustomQueryPacket(ServerboundCustomQueryAnswerPacket)", """
            // CraftBukkit start
            private GameProfile callPlayerPreLoginEvents(GameProfile gameprofile) throws Exception { // Paper - Add more fields to AsyncPlayerPreLoginEvent
                // Paper start - Add Velocity IP Forwarding Support
                if (ServerLoginPacketListenerImpl.this.velocityLoginMessageId == -1 && io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled) {
                    this.disconnect("This server requires you to connect with Velocity.");
                    return gameprofile;
                }
                // Paper end - Add Velocity IP Forwarding Support
                String playerName = gameprofile.getName();
                java.net.InetAddress address = ((java.net.InetSocketAddress) this.connection.getRemoteAddress()).getAddress();
                java.util.UUID uniqueId = gameprofile.getId();
                final org.bukkit.craftbukkit.CraftServer server = ServerLoginPacketListenerImpl.this.server.server;

                // Paper start - Add more fields to AsyncPlayerPreLoginEvent
                final InetAddress rawAddress = ((InetSocketAddress) this.connection.channel.remoteAddress()).getAddress();
                com.destroystokyo.paper.profile.PlayerProfile profile = com.destroystokyo.paper.profile.CraftPlayerProfile.asBukkitMirror(gameprofile); // Paper - setPlayerProfileAPI
                AsyncPlayerPreLoginEvent asyncEvent = new AsyncPlayerPreLoginEvent(playerName, address, rawAddress, uniqueId, this.transferred, profile, this.connection.hostname);
                server.getPluginManager().callEvent(asyncEvent);
                profile = asyncEvent.getPlayerProfile();
                profile.complete(true); // Paper - setPlayerProfileAPI
                gameprofile = com.destroystokyo.paper.profile.CraftPlayerProfile.asAuthlibCopy(profile);
                playerName = gameprofile.getName();
                uniqueId = gameprofile.getId();
                // Paper end - Add more fields to AsyncPlayerPreLoginEvent

                if (PlayerPreLoginEvent.getHandlerList().getRegisteredListeners().length != 0) {
                    final PlayerPreLoginEvent event = new PlayerPreLoginEvent(playerName, address, uniqueId);
                    if (asyncEvent.getResult() != PlayerPreLoginEvent.Result.ALLOWED) {
                        event.disallow(asyncEvent.getResult(), asyncEvent.kickMessage()); // Paper - Adventure
                    }
                    Waitable<PlayerPreLoginEvent.Result> waitable = new Waitable<>() {
                        @Override
                        protected PlayerPreLoginEvent.Result evaluate() {
                            server.getPluginManager().callEvent(event);
                            return event.getResult();
                        }
                    };

                    ServerLoginPacketListenerImpl.this.server.processQueue.add(waitable);
                    if (waitable.get() != PlayerPreLoginEvent.Result.ALLOWED) {
                        this.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.kickMessage())); // Paper - Adventure
                    }
                } else {
                    if (asyncEvent.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) {
                        this.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(asyncEvent.kickMessage())); // Paper - Adventure
                    }
                }
                return gameprofile; // Paper - Add more fields to AsyncPlayerPreLoginEvent
            }
            // CraftBukkit end

        """);
        source.insert("head ServerLoginPacketListenerImpl/handleCustomQueryPacket(ServerboundCustomQueryAnswerPacket)/block", """
                // Paper start - Add Velocity IP Forwarding Support
                if (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled && packet.transactionId() == this.velocityLoginMessageId) {
                    ServerboundCustomQueryAnswerPacket.QueryAnswerPayload payload = (ServerboundCustomQueryAnswerPacket.QueryAnswerPayload)packet.payload();
                    if (payload == null) {
                        this.disconnect("This server requires you to connect with Velocity.");
                        return;
                    }

                    net.minecraft.network.FriendlyByteBuf buf = payload.buffer;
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

                    this.authenticatedProfile = com.destroystokyo.paper.proxy.VelocityProxy.createProfile(buf);

                    //TODO Update handling for lazy sessions, might not even have to do anything?

                    // Proceed with login
                    authenticatorPool.execute(() -> {
                        try {
                            final GameProfile gameprofile = this.callPlayerPreLoginEvents(this.authenticatedProfile);
                            ServerLoginPacketListenerImpl.LOGGER.info("UUID of player {} is {}", gameprofile.getName(), gameprofile.getId());
                            ServerLoginPacketListenerImpl.this.startClientVerification(gameprofile);
                        } catch (Exception ex) {
                            disconnect("Failed to verify username!");
                            server.server.getLogger().log(java.util.logging.Level.WARNING, "Exception verifying " + this.authenticatedProfile.getName(), ex);
                        }
                    });
                    return;
                }
                // Paper end - Add Velocity IP Forwarding Support
        """);
        source.insert("head ServerLoginPacketListenerImpl/handleLoginAcknowledgement(ServerboundLoginAcknowledgedPacket)/block", """
                PacketUtils.ensureRunningOnSameThread(packet, this, this.server); // CraftBukkit
        """);
        source.replace("ServerLoginPacketListenerImpl/handleLoginAcknowledgement(ServerboundLoginAcknowledgedPacket)/access server", """
                    this.server, this.connection, commonListenerCookie, this.player // CraftBukkit
        """);
        source.insert("before ServerLoginPacketListenerImpl/handleLoginAcknowledgement(ServerboundLoginAcknowledgedPacket)/access SERVERBOUND", "\n");
        source.insert("head ServerLoginPacketListenerImpl/handleCookieResponse(ServerboundCookieResponsePacket)/block", """
                // CraftBukkit start
                PacketUtils.ensureRunningOnSameThread(packet, this, this.server);
                if (this.player != null && this.player.getBukkitEntity().handleCookieResponse(packet)) {
                    return;
                }
                // CraftBukkit end
        """);
        source.insert("before ServerLoginPacketListenerImpl/State", """
            // Spigot start
            protected GameProfile createOfflineProfile(String s) {
                java.util.UUID uuid;
                if (this.connection.spoofedUUID != null) {
                    uuid = this.connection.spoofedUUID;
                } else {
                    uuid = UUIDUtil.createOfflinePlayerUUID(s);
                }

                GameProfile gameProfile = new GameProfile(uuid, s);

                if (this.connection.spoofedProfile != null) {
                    for (com.mojang.authlib.properties.Property property : this.connection.spoofedProfile) {
                        if (!ServerHandshakePacketListenerImpl.PROP_PATTERN.matcher(property.name()).matches()) continue;
                        gameProfile.getProperties().put(property.name(), property);
                    }
                }

                return gameProfile;
            }
            // Spigot end

        """);
        source.insert("before ServerLoginPacketListenerImpl/State/WAITING_FOR_DUPE_DISCONNECT", """
                WAITING_FOR_COOKIES, // CraftBukkit
        """);
    }
}
