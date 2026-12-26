package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerLoginPacketListenerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.1 {
        source.replace("head ServerLoginPacketListenerImpl/kickPlayer(Component)", "head ServerLoginPacketListenerImpl/kickPlayer(Component)/block", """
            public void kickPlayer(Component reason, org.bukkit.event.player.PlayerKickEvent.Cause cause) { // Paper - kick event causes - during login, no event can be called.
        """);
        //?}
        source.insert("after ServerLoginPacketListenerImpl/LOGGER", """
            private static final java.util.concurrent.ExecutorService authenticatorPool = java.util.concurrent.Executors.newCachedThreadPool(new com.google.common.util.concurrent.ThreadFactoryBuilder().setNameFormat("User Authenticator #%d").setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER)).build()); // Paper - Cache authenticator threads
        """);
        source.replace("before ServerLoginPacketListenerImpl/use GameProfile", "before ServerLoginPacketListenerImpl/serverId", """
            public GameProfile authenticatedProfile; // Paper - public
        """);
        source.insert("after ServerLoginPacketListenerImpl/player", """
            public boolean iKnowThisMayNotBeTheBestIdeaButPleaseDisableUsernameValidation = false; // Paper - username validation overriding
            private int velocityLoginMessageId = -1; // Paper - Add Velocity IP Forwarding Support
        """);
        source.insert("after ServerLoginPacketListenerImpl/tick()/modifiers", """
                // Paper start - Do not allow logins while the server is shutting down
                if (!MinecraftServer.getServer().isRunning()) {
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
        """);
        source.replace("after ServerLoginPacketListenerImpl/disconnect(String)/s", "tail ServerLoginPacketListenerImpl/disconnect(String)", """
                this.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(s))); // Paper - Fix hex colors not working in some kick messages
        """);
        //? if >= 1.20.6 {
        source.replace("after ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/equal_to", "after ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/call isValidPlayerName", """
                // Paper start - Validate usernames
                if (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.isProxyOnlineMode()
                    && io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.performUsernameValidation
                    && !this.iKnowThisMayNotBeTheBestIdeaButPleaseDisableUsernameValidation) {
                    Validate.validState(StringUtil.isReasonablePlayerName(packet.name()), "Invalid characters in username", new Object[0]);
                }
                // Paper end - Validate usernames
        """);
        //?} else {
        /*source.replace("after ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/equal_to", "after ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/call isValidUsername", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.isProxyOnlineMode() && io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.performUsernameValidation && !this.iKnowThisMayNotBeTheBestIdeaButPleaseDisableUsernameValidation) Validate.validState(Player.isValidUsername(packet.name()), "Invalid characters in username", new Object[0]); // Paper - config username validation
        """);
        *///?}
        source.insert("head ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/block [5/5]", """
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
        """);
        source.replace("ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/plus", """
                        // Paper start - Cache authenticator threads
                        authenticatorPool.execute(new Runnable() {
        """);
        source.replace("before ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/anonymous/run()/call callPlayerPreLoginEvents", "before ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/anonymous/run()/call info", """
                                    gameprofile = ServerLoginPacketListenerImpl.this.callPlayerPreLoginEvents(gameprofile); // Paper - Add more fields to AsyncPlayerPreLoginEvent
        """);
        source.replace("tail ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/anonymous", "after ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/call start", """
                        });
                        // Paper end - Cache authenticator threads
        """);
        source.replace("before ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/cipher", "after ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/cipher1", """
                    // Paper start - Use Velocity cipher
        //            Cipher cipher = Crypt.getCipher(2, secretkey);
        //            Cipher cipher1 = Crypt.getCipher(1, secretkey);
                    // Paper end - Use Velocity cipher
        """);
        source.replace("before ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/call setEncryptionKey", "before ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/catch", """
                    this.connection.setupEncryption(secretkey); // Paper - Use Velocity cipher
        """);
        source.replace("ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/plus", """
                // Paper start - Cache authenticator threads
                authenticatorPool.execute(new Runnable() {
        """);
        source.replace("ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/call callPlayerPreLoginEvents", """
                                gameprofile = ServerLoginPacketListenerImpl.this.callPlayerPreLoginEvents(gameprofile); // Paper - Add more fields to AsyncPlayerPreLoginEvent
        """);
        source.replace("head ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/block [9/10]", "before ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/call error [2/2]", """
                                ServerLoginPacketListenerImpl.this.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(io.papermc.paper.configuration.GlobalConfiguration.get().messages.kick.authenticationServersDown)); // Paper - Configurable kick message
        """);
        source.replace("tail ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous", "tail ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)", """
                });
                // Paper end - Cache authenticator threads
        """);
        source.replace("before ServerLoginPacketListenerImpl/callPlayerPreLoginEvents(GameProfile)", "head ServerLoginPacketListenerImpl/callPlayerPreLoginEvents(GameProfile)", """
            private GameProfile callPlayerPreLoginEvents(GameProfile gameprofile) throws Exception { // Paper - Add more fields to AsyncPlayerPreLoginEvent
                // Paper start - Add Velocity IP Forwarding Support
                if (ServerLoginPacketListenerImpl.this.velocityLoginMessageId == -1 && io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled) {
                    disconnect("This server requires you to connect with Velocity.");
                    return gameprofile;
                }
                // Paper end - Add Velocity IP Forwarding Support
        """);
        source.replace("ServerLoginPacketListenerImpl/callPlayerPreLoginEvents(GameProfile)/asyncEvent",
        //? if >= 1.20.6 {
            """
                // Paper start - Add more fields to AsyncPlayerPreLoginEvent
                final InetAddress rawAddress = ((InetSocketAddress) this.connection.channel.remoteAddress()).getAddress();
                com.destroystokyo.paper.profile.PlayerProfile profile = com.destroystokyo.paper.profile.CraftPlayerProfile.asBukkitMirror(gameprofile); // Paper - setPlayerProfileAPI
                AsyncPlayerPreLoginEvent asyncEvent = new AsyncPlayerPreLoginEvent(playerName, address, rawAddress, uniqueId, this.transferred, profile, this.connection.hostname);
        """);
        //?} else {
        /*    """
                // Paper start - Add more fields to AsyncPlayerPreLoginEvent
                final InetAddress rawAddress = ((InetSocketAddress) this.connection.channel.remoteAddress()).getAddress();
                com.destroystokyo.paper.profile.PlayerProfile profile = com.destroystokyo.paper.profile.CraftPlayerProfile.asBukkitMirror(gameprofile); // Paper - setPlayerProfileAPI
                AsyncPlayerPreLoginEvent asyncEvent = new AsyncPlayerPreLoginEvent(playerName, address, rawAddress, uniqueId, profile, this.connection.hostname);
        """);
        *///?}
        source.insert("after ServerLoginPacketListenerImpl/callPlayerPreLoginEvents(GameProfile)/call callEvent", """
                profile = asyncEvent.getPlayerProfile();
                profile.complete(true); // Paper - setPlayerProfileAPI
                gameprofile = com.destroystokyo.paper.profile.CraftPlayerProfile.asAuthlibCopy(profile);
                playerName = gameprofile.getName();
                uniqueId = gameprofile.getId();
                // Paper end - Add more fields to AsyncPlayerPreLoginEvent
        """);
        source.replace("ServerLoginPacketListenerImpl/callPlayerPreLoginEvents(GameProfile)/call disallow", """
                        event.disallow(asyncEvent.getResult(), asyncEvent.kickMessage()); // Paper - Adventure
        """);
        source.replace("after ServerLoginPacketListenerImpl/callPlayerPreLoginEvents(GameProfile)/call get", "tail ServerLoginPacketListenerImpl/callPlayerPreLoginEvents(GameProfile)/block [4/6]", """
                        this.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.kickMessage())); // Paper - Adventure
        """);
        source.replace("after ServerLoginPacketListenerImpl/callPlayerPreLoginEvents(GameProfile)/call getLoginResult", "tail ServerLoginPacketListenerImpl/callPlayerPreLoginEvents(GameProfile)/block [6/6]", """
                        this.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(asyncEvent.kickMessage())); // Paper - Adventure
        """);
        source.insert("tail ServerLoginPacketListenerImpl/callPlayerPreLoginEvents(GameProfile)", """
                return gameprofile; // Paper - Add more fields to AsyncPlayerPreLoginEvent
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
    }
}
