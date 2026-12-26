package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerLoginPacketListenerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before ServerLoginPacketListenerImpl", """
            // CraftBukkit start
            import org.bukkit.craftbukkit.entity.CraftPlayer;
            import org.bukkit.craftbukkit.util.Waitable;
            import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
            import org.bukkit.event.player.PlayerPreLoginEvent;

            """);
        } else {
            source.replace("ServerLoginPacketListenerImpl/use TickablePacketListener", """
            // CraftBukkit start
            import org.bukkit.craftbukkit.entity.CraftPlayer;
            import org.bukkit.craftbukkit.util.Waitable;
            import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
            import org.bukkit.event.player.PlayerPreLoginEvent;

            public class ServerLoginPacketListenerImpl implements ServerLoginPacketListener, TickablePacketListener, net.minecraft.network.PacketProcessor.Handler { // Paper - mark as packet processor
            """);
        }
        source.insert("before ServerLoginPacketListenerImpl/MAX_TICKS_BEFORE_LOGIN", """
            private static final java.util.concurrent.ExecutorService authenticatorPool = java.util.concurrent.Executors.newThreadPerTaskExecutor(Thread.ofVirtual().name("User Authenticator #", 0).uncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER)).factory()); // Paper - Virtual authenticator threads
        """);
        source.replace("ServerLoginPacketListenerImpl/requestedUsername", "    public @Nullable String requestedUsername; // Paper - public\n");
        source.replace("ServerLoginPacketListenerImpl/transferred", """
            public final boolean transferred; // Paper
            public boolean iKnowThisMayNotBeTheBestIdeaButPleaseDisableUsernameValidation = false; // Paper - username validation overriding
            private int velocityLoginMessageId = -1; // Paper - Add Velocity IP Forwarding Support
            public java.util.@Nullable UUID requestedUuid; // Paper
            private final io.papermc.paper.connection.PaperPlayerLoginConnection paperLoginConnection; // Paper - Config API
        """);
        if (source.version().equals("26.3")) {
            source.insert("after ServerLoginPacketListenerImpl/<init>(MinecraftServer, Connection, boolean)/use transferred", """
                    this.paperLoginConnection = new io.papermc.paper.connection.PaperPlayerLoginConnection(this); // Paper
            """);
        } else {
            source.insert("after ServerLoginPacketListenerImpl/<init>(MinecraftServer, Connection, boolean)/call empty", """
                    this.paperLoginConnection = new io.papermc.paper.connection.PaperPlayerLoginConnection(this); // Paper
            """);
        }
        source.insert("before ServerLoginPacketListenerImpl/tick()/access VERIFYING", """
                // Paper start - login cookie API
                // Don't block the connection
                if (this.paperLoginConnection.isAwaitingCookies()) {
                    this.tickTimeout(); // Ensure we tick timeout logic
                    return;
                }
                // Paper end - login cookie API

        """);
        source.insert("before ServerLoginPacketListenerImpl/tick()/postfix_increment", """
            // Paper start - login cookie API
                this.tickTimeout();
            }
            public void tickTimeout() {
            // Paper end - login cookie API
        """);
        source.replace("ServerLoginPacketListenerImpl/tick()/call disconnect", """
                    this.disconnectAsync(Component.translatable("multiplayer.disconnect.slow_login")); // Paper
        """);
        source.insert("before ServerLoginPacketListenerImpl/isAcceptingMessages()", """
            // CraftBukkit start
            @Deprecated
            public void disconnect(String reason) {
                this.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(reason))); // Paper - Fix hex colors not working in some kick messages
            }
            // CraftBukkit end

        """);
        if (source.version().equals("26.3")) {
            source.insert("before ServerLoginPacketListenerImpl/disconnect(Component)", """
                // Paper start
                public void disconnectAsync(Component reason) {
                    try {
                        LOGGER.info("Disconnecting {}: {}", this.getUserName(), reason.getString());
                        this.connection.send(new ClientboundLoginDisconnectPacket(reason), PacketSendListener.thenRun(() -> this.connection.disconnect(reason)));
                        this.connection.handleConnectionDisconnectOnNextTick = true;
                    } catch (Exception var3) {
                        LOGGER.error("Error whilst disconnecting player", (Throwable)var3);
                    }
                }
                // Paper end
            """);
        } else {
            source.insert("before ServerLoginPacketListenerImpl/disconnect(Component)", """
                // Paper start
                public void disconnectAsync(Component reason) {
                    try {
                        LOGGER.info("Disconnecting {}: {}", this.getUserName(), reason.getString());
                        this.connection.send(new ClientboundLoginDisconnectPacket(reason), net.minecraft.network.PacketSendListener.thenRun(() -> this.connection.disconnect(reason)));
                        this.connection.handleConnectionDisconnectOnNextTick = true;
                    } catch (Exception var3) {
                        LOGGER.error("Error whilst disconnecting player", (Throwable)var3);
                    }
                }
                // Paper end
            """);
        }
        source.replace("ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/call isValidPlayerName", """
                // Paper start - Validate usernames
                if (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.isProxyOnlineMode()
                    && io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.performUsernameValidation
                    && !this.iKnowThisMayNotBeTheBestIdeaButPleaseDisableUsernameValidation) {
                    Validate.validState(StringUtil.isReasonablePlayerName(packet.name()), "Invalid characters in username");
                }
                this.requestedUuid = packet.profileId();
                // Paper end - Validate usernames
        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/call createOfflineProfile", """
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
                            // Paper start - Virtual authenticator threads
                            authenticatorPool.execute(() -> {
                                try {
                                    GameProfile gameprofile = ServerLoginPacketListenerImpl.this.createOfflineProfile(ServerLoginPacketListenerImpl.this.requestedUsername); // Spigot

                                    gameprofile = ServerLoginPacketListenerImpl.this.callPlayerPreLoginEvents(gameprofile); // Paper - Add more fields to AsyncPlayerPreLoginEvent
                                    ServerLoginPacketListenerImpl.LOGGER.info("UUID of player {} is {}", gameprofile.name(), gameprofile.id());
                                    ServerLoginPacketListenerImpl.this.startClientVerification(gameprofile);
                                } catch (Exception ex) {
                                    ServerLoginPacketListenerImpl.this.disconnect("Failed to verify username!");
                                    ServerLoginPacketListenerImpl.this.server.server.getLogger().log(java.util.logging.Level.WARNING, "Exception verifying " + ServerLoginPacketListenerImpl.this.requestedUsername, ex);
                                }
                            });
                            // Paper end - Virtual authenticator threads
            """);
        } else {
            source.replace("ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/call protocolVersion", """
                            int protocolVersion = Objects.requireNonNullElse(this.connection.channel.attr(io.papermc.paper.network.ChannelAttributes.KEY_EXCHANGE_PROTOCOL_VERSION).get(), SharedConstants.getCurrentVersion().protocolVersion()); // Paper - Allow overriding the key exchange protocol version
            """);
            source.replace("ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/call createOfflineProfile", """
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
                            // Paper start - Virtual authenticator threads
                            authenticatorPool.execute(() -> {
                                try {
                                    GameProfile gameprofile = ServerLoginPacketListenerImpl.this.createOfflineProfile(this.requestedUsername);

                                    gameprofile = ServerLoginPacketListenerImpl.this.callPlayerPreLoginEvents(gameprofile); // Paper - Add more fields to AsyncPlayerPreLoginEvent
                                    ServerLoginPacketListenerImpl.LOGGER.info("UUID of player {} is {}", gameprofile.name(), gameprofile.id());
                                    this.startOfflineClientVerification(gameprofile);
                                } catch (Exception ex) {
                                    ServerLoginPacketListenerImpl.this.disconnect("Failed to verify username!");
                                    ServerLoginPacketListenerImpl.this.server.server.getLogger().log(java.util.logging.Level.WARNING, "Exception verifying " + ServerLoginPacketListenerImpl.this.requestedUsername, ex);
                                }
                            });
                            // Paper end - Virtual authenticator threads
            """);
        }
        source.replace("ServerLoginPacketListenerImpl/verifyLoginAndFinishConnectionSetup(GameProfile)/call canPlayerLogin", """
                Component error = org.bukkit.craftbukkit.event.CraftEventFactory.handleLoginResult(playerList.canPlayerLogin(this.connection.getRemoteAddress(), new NameAndId(profile)), this.paperLoginConnection, this.connection, profile, this.server, true); // Paper
        """);
        source.replace("ServerLoginPacketListenerImpl/verifyLoginAndFinishConnectionSetup(GameProfile)/call disconnect", """
                    this.disconnectAsync(error); // Paper
        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerLoginPacketListenerImpl/verifyLoginAndFinishConnectionSetup(GameProfile)/call send", """
                            // Paper start - Keep compression packet write and setup in the same Netty task
                            final int compressionThreshold = this.server.getCompressionThreshold();
                            this.connection.sendPacketAndScheduleNettyTask(
                                new ClientboundLoginCompressionPacket(compressionThreshold), true,
                                () -> {
                                    this.connection.setupCompression(compressionThreshold, true);
                                }
                            );
                            // Paper end - Keep compression packet write and setup in the same Netty task
            """);
        }
        source.replace("ServerLoginPacketListenerImpl/verifyLoginAndFinishConnectionSetup(GameProfile)/call id", """
                    boolean waitForDisconnection = playerList.disconnectAllPlayersWithProfile(profile); // Paper - validate usernames
        """);
        source.insert("after ServerLoginPacketListenerImpl/finishLoginAndWaitForClient(GameProfile)/call send", """
                this.server.services().paper().filledProfileCache().add(gameProfile); // Paper - update profile cache
        """);
        if (source.version().equals("26.3")) {
            source.replace("before ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/decryptCipher", "after ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/call setEncryptionKey", """
                        this.connection.setEncryptionKey(secretKey); // Paper - Use Velocity cipher
            """);
        }
        source.replace("ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/call incrementAndGet", """
                // Paper start - Virtual authenticator threads
                authenticatorPool.execute(new Runnable() {
        """);
        source.insert("before ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/call id", """
                                // CraftBukkit start - fire PlayerPreLoginEvent
                                if (!ServerLoginPacketListenerImpl.this.connection.isConnected()) {
                                    return;
                                }
                                profile = ServerLoginPacketListenerImpl.this.callPlayerPreLoginEvents(profile); // Paper - Add more fields to AsyncPlayerPreLoginEvent
                                // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/call createOfflineProfile [1/2]", """
                                    ServerLoginPacketListenerImpl.this.startClientVerification(ServerLoginPacketListenerImpl.this.createOfflineProfile(name)); // Spigot
            """);
            source.replace("ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/call createOfflineProfile [2/2]", """
                                    ServerLoginPacketListenerImpl.this.startClientVerification(ServerLoginPacketListenerImpl.this.createOfflineProfile(name)); // Spigot
            """);
        } else {
            source.replace("ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/call createOfflineProfile [1/2]", """
                                    ServerLoginPacketListenerImpl.this.applyConnectionEncryption(ServerLoginPacketListenerImpl.this.createOfflineProfile(clientName), sessionKeys); // Spigot
            """);
            source.replace("ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/call createOfflineProfile [2/2]", """
                                    ServerLoginPacketListenerImpl.this.applyConnectionEncryption(ServerLoginPacketListenerImpl.this.createOfflineProfile(clientName), sessionKeys); // Spigot
            """);
        }
        source.replace("ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/call disconnect [2/2]", """
                                ServerLoginPacketListenerImpl.this.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(io.papermc.paper.configuration.GlobalConfiguration.get().messages.kick.authenticationServersDown)); // Paper - Configurable kick message
        """);
        if (source.version().equals("26.3")) {
            source.insert("after ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/if [2/2]", """
                                // CraftBukkit start - catch all exceptions
                            } catch (Exception ex) {
                                ServerLoginPacketListenerImpl.this.disconnect("Failed to verify username!");
                                ServerLoginPacketListenerImpl.LOGGER.warn("Exception verifying {}", name, ex);
                                // CraftBukkit end
            """);
            source.replace("after ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/getAddress()", "after ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/call start", """
                    });
                    // Paper end - Virtual authenticator threads
                }

                // CraftBukkit start
                private GameProfile callPlayerPreLoginEvents(GameProfile gameprofile) throws Exception { // Paper - Add more fields to AsyncPlayerPreLoginEvent
                    // Paper start - Add Velocity IP Forwarding Support
                    if (ServerLoginPacketListenerImpl.this.velocityLoginMessageId == -1 && io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled) {
                        this.disconnect("This server requires you to connect with Velocity.");
                        return gameprofile;
                    }
                    // Paper end - Add Velocity IP Forwarding Support
                    String playerName = gameprofile.name();
                    java.net.InetAddress address = ((java.net.InetSocketAddress) this.connection.getRemoteAddress()).getAddress();
                    java.util.UUID uniqueId = gameprofile.id();
                    final org.bukkit.craftbukkit.CraftServer server = ServerLoginPacketListenerImpl.this.server.server;

                    // Paper start - Add more fields to AsyncPlayerPreLoginEvent
                    final java.net.SocketAddress rawAddress = this.connection.channel.remoteAddress();
                    com.destroystokyo.paper.profile.PlayerProfile profile = com.destroystokyo.paper.profile.CraftPlayerProfile.asBukkitCopy(gameprofile); // Paper - setPlayerProfileAPI
                    AsyncPlayerPreLoginEvent asyncEvent = new AsyncPlayerPreLoginEvent(playerName, address, rawAddress, uniqueId, this.transferred, profile, this.connection.hostname, this.paperLoginConnection); // Paper
                    server.getPluginManager().callEvent(asyncEvent);
                    profile = asyncEvent.getPlayerProfile();
                    profile.complete(true); // Paper - setPlayerProfileAPI
                    gameprofile = com.destroystokyo.paper.profile.CraftPlayerProfile.asAuthlibCopy(profile);
                    playerName = gameprofile.name();
                    uniqueId = gameprofile.id();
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
            """);
            source.insert("after ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)", "    // CraftBukkit end\n");
            source.insert("before ServerLoginPacketListenerImpl/handleCustomQueryPacket(ServerboundCustomQueryAnswerPacket)/call disconnect", """
                    // Paper start - Add Velocity IP Forwarding Support
                    try {
                        this.handleCustomQueryPacket0(packet);
                    } finally {
                        ServerboundCustomQueryAnswerPacket.QueryAnswerPayload payload = (ServerboundCustomQueryAnswerPacket.QueryAnswerPayload) packet.payload();
                        if (payload != null) {
                            payload.buffer.release();
                        }
                    }
                }
                private void handleCustomQueryPacket0(final ServerboundCustomQueryAnswerPacket packet) {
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
                                ServerLoginPacketListenerImpl.LOGGER.info("UUID of player {} is {}", gameprofile.name(), gameprofile.id());
                                ServerLoginPacketListenerImpl.this.startClientVerification(gameprofile);
                            } catch (Exception ex) {
                                disconnect("Failed to verify username!");
                                server.server.getLogger().log(java.util.logging.Level.WARNING, "Exception verifying " + this.authenticatedProfile.name(), ex);
                            }
                        });
                        return;
                    }
                    // Paper end - Add Velocity IP Forwarding Support
            """);
            source.insert("before ServerLoginPacketListenerImpl/handleLoginAcknowledgement(ServerboundLoginAcknowledgedPacket)/call validState", """
                    net.minecraft.network.protocol.PacketUtils.ensureRunningOnSameThread(packet, this, this.server.packetProcessor()); // CraftBukkit
            """);
        } else {
            source.insert("after ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/if [2/2]", """
                                // CraftBukkit start - catch all exceptions
                            } catch (Exception ex) {
                                ServerLoginPacketListenerImpl.this.disconnect("Failed to verify username!");
                                ServerLoginPacketListenerImpl.LOGGER.warn("Exception verifying {}", clientName, ex);
                                // CraftBukkit end
            """);
            source.replace("after ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/getAddress()", "after ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/call start", """
                    });
                    // Paper end - Virtual authenticator threads
            """);
            source.insert("before ServerLoginPacketListenerImpl/applyConnectionEncryption(GameProfile, SessionKeys)", """
                // CraftBukkit start
                private GameProfile callPlayerPreLoginEvents(GameProfile gameprofile) throws Exception { // Paper - Add more fields to AsyncPlayerPreLoginEvent
                    // Paper start - Add Velocity IP Forwarding Support
                    if (ServerLoginPacketListenerImpl.this.velocityLoginMessageId == -1 && io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled) {
                        this.disconnect("This server requires you to connect with Velocity.");
                        return gameprofile;
                    }
                    // Paper end - Add Velocity IP Forwarding Support
                    String playerName = gameprofile.name();
                    java.net.InetAddress address = ((java.net.InetSocketAddress) this.connection.getRemoteAddress()).getAddress();
                    java.util.UUID uniqueId = gameprofile.id();
                    final org.bukkit.craftbukkit.CraftServer server = ServerLoginPacketListenerImpl.this.server.server;

                    // Paper start - Add more fields to AsyncPlayerPreLoginEvent
                    final java.net.SocketAddress rawAddress = this.connection.channel.remoteAddress();
                    com.destroystokyo.paper.profile.PlayerProfile profile = com.destroystokyo.paper.profile.CraftPlayerProfile.asBukkitCopy(gameprofile); // Paper - setPlayerProfileAPI
                    AsyncPlayerPreLoginEvent asyncEvent = new AsyncPlayerPreLoginEvent(playerName, address, rawAddress, uniqueId, this.transferred, profile, this.connection.hostname, this.paperLoginConnection); // Paper
                    server.getPluginManager().callEvent(asyncEvent);
                    profile = asyncEvent.getPlayerProfile();
                    profile.complete(true); // Paper - setPlayerProfileAPI
                    gameprofile = com.destroystokyo.paper.profile.CraftPlayerProfile.asAuthlibCopy(profile);
                    playerName = gameprofile.name();
                    uniqueId = gameprofile.id();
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
            source.replace("before ServerLoginPacketListenerImpl/applyConnectionOptions(byte)/call clientToServer", "after ServerLoginPacketListenerImpl/applyConnectionOptions(byte)/call setEncryptionKey", """
                            this.connection.setEncryptionKey(inboundKey, ivs.clientToServer(), outboundKey, ivs.serverToClient()); // Paper - Use crumple cipher
            """);
            source.insert("before ServerLoginPacketListenerImpl/handleCustomQueryPacket(ServerboundCustomQueryAnswerPacket)/call disconnect", """
                    // Paper start - Add Velocity IP Forwarding Support
                    try {
                        this.handleCustomQueryPacket0(packet);
                    } finally {
                        ServerboundCustomQueryAnswerPacket.QueryAnswerPayload payload = (ServerboundCustomQueryAnswerPacket.QueryAnswerPayload) packet.payload();
                        if (payload != null) {
                            payload.buffer.release();
                        }
                    }
                }
                private void handleCustomQueryPacket0(final ServerboundCustomQueryAnswerPacket packet) {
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

                        this.resolvedUserProfile = com.destroystokyo.paper.proxy.VelocityProxy.createProfile(buf);

                        //TODO Update handling for lazy sessions, might not even have to do anything?

                        // Proceed with login
                        authenticatorPool.execute(() -> {
                            try {
                                final GameProfile gameprofile = this.callPlayerPreLoginEvents(this.resolvedUserProfile);
                                ServerLoginPacketListenerImpl.LOGGER.info("UUID of player {} is {}", gameprofile.name(), gameprofile.id());
                                ServerLoginPacketListenerImpl.this.startOfflineClientVerification(gameprofile);
                            } catch (Exception ex) {
                                disconnect("Failed to verify username!");
                                server.server.getLogger().log(java.util.logging.Level.WARNING, "Exception verifying " + this.resolvedUserProfile.name(), ex);
                            }
                        });
                        return;
                    }
                    // Paper end - Add Velocity IP Forwarding Support
            """);
            source.insert("before ServerLoginPacketListenerImpl/handleLoginAcknowledgement(ServerboundLoginAcknowledgedPacket)", """
                private final java.util.concurrent.atomic.AtomicBoolean hasAppliedCompression = new java.util.concurrent.atomic.AtomicBoolean(false); // Paper - only configure compression once but prior to main thread handoff

            """);
            source.replace("ServerLoginPacketListenerImpl/handleLoginAcknowledgement(ServerboundLoginAcknowledgedPacket)/call applyConnectionOptions", """
                    Validate.validState(this.state == ServerLoginPacketListenerImpl.State.PROTOCOL_SWITCHING, "Unexpected login acknowledgement packet"); // Paper - validate before handing off to main
                    if (!hasAppliedCompression.getAndSet(true)) this.applyConnectionOptions(this.loginFinishedPacketEnableOptions()); // Paper - only configure compression once but prior to main thread handoff
                    net.minecraft.network.protocol.PacketUtils.ensureRunningOnSameThread(packet, this, this.server.packetProcessor()); // CraftBukkit
            """);
        }
        source.insert("before ServerLoginPacketListenerImpl/handleCookieResponse(ServerboundCookieResponsePacket)/call disconnect", """
                if (this.paperLoginConnection.handleCookieResponse(packet)) return; // Paper
        """);
        if (source.version().equals("26.3")) {
            source.insert("before ServerLoginPacketListenerImpl/State", """
                // Spigot start
                protected GameProfile createOfflineProfile(String s) {
                    java.util.UUID uuid;
                    if (this.connection.spoofedUUID != null) {
                        uuid = this.connection.spoofedUUID;
                    } else {
                        uuid = UUIDUtil.createOfflinePlayerUUID(s);
                    }

                    final var props = com.google.common.collect.ImmutableMultimap.<String, com.mojang.authlib.properties.Property>builder();

                    if (this.connection.spoofedProfile != null) {
                        for (com.mojang.authlib.properties.Property property : this.connection.spoofedProfile) {
                            if (!ServerHandshakePacketListenerImpl.PROP_PATTERN.matcher(property.name()).matches()) continue;
                            props.put(property.name(), property);
                        }
                    }

                    return new GameProfile(uuid, s, new com.mojang.authlib.properties.PropertyMap(props.build()));
                }
                // Spigot end

            """);
        } else {
            source.insert("before ServerLoginPacketListenerImpl/State", """
                // Spigot start
                protected GameProfile createOfflineProfile(String s) {
                    java.util.UUID uuid;
                    if (this.connection.spoofedUUID != null) {
                        uuid = this.connection.spoofedUUID;
                    } else {
                        uuid = UUIDUtil.createOfflinePlayerUUID(s);
                    }

                    final var props = com.google.common.collect.ImmutableMultimap.<String, com.mojang.authlib.properties.Property>builder();

                    if (this.connection.spoofedProfile != null) {
                        for (com.mojang.authlib.properties.Property property : this.connection.spoofedProfile) {
                            if (!ServerHandshakePacketListenerImpl.PROP_PATTERN.matcher(property.name()).matches()) continue;
                            props.put(property.name(), property);
                        }
                    }

                    return new GameProfile(uuid, s, new com.mojang.authlib.properties.PropertyMap(props.build()));
                }
                // Spigot end

                // Paper start - mark as packet processor
                @Override
                public void onPacketError(final net.minecraft.network.protocol.Packet<?> packet, final Exception e) throws net.minecraft.ReportedException {
                    LOGGER.error("Failed to handle packet {}, suppressing error", packet.type(), e);
                    this.disconnectAsync(Connection.PACKET_HANDLER_ERROR_DISCONNECT_REASON); // Don't block main on the event loop
                }
                // Paper end - mark as packet processor

            """);
        }
    }
}
