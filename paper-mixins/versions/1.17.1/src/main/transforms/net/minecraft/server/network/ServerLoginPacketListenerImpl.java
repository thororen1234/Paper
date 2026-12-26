package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerLoginPacketListenerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access GameProfile", """
        import com.destroystokyo.paper.profile.CraftPlayerProfile;
        import com.destroystokyo.paper.profile.PlayerProfile;
        """);
        source.insert("after access Connection", """
        import net.minecraft.network.FriendlyByteBuf;
        """);
        source.insert("after access Logger", """
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        import org.bukkit.Bukkit;
        """);
        source.replace("after access PlayerPreLoginEvent", "before ServerLoginPacketListenerImpl", """
        // CraftBukkit end
        import io.netty.buffer.Unpooled; // Paper

        """);
        source.replace("before ServerLoginPacketListenerImpl/use GameProfile", "before ServerLoginPacketListenerImpl/serverId", """
            GameProfile gameProfile; @Deprecated private void setGameProfile(final GameProfile profile) { this.gameProfile = profile; } @Deprecated public GameProfile getGameProfile() { return this.gameProfile; } // Paper - OBFHELPER
        """);
        source.insert("after ServerLoginPacketListenerImpl/hostname", """
            private int velocityLoginMessageId = -1; // Paper - Velocity support
        """);
        source.insert("head ServerLoginPacketListenerImpl/tick()", """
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
        source.replace("ServerLoginPacketListenerImpl/tick()/call getId", """
                    ServerPlayer entityplayer = this.server.getPlayerList().getActivePlayer(this.gameProfile.getId()); // Paper
        """);
        source.replace("after ServerLoginPacketListenerImpl/disconnect(String)/s", "tail ServerLoginPacketListenerImpl/disconnect(String)", """
                disconnect(org.bukkit.craftbukkit.util.CraftChatMessage.fromString(s, true)[0]); // Paper - Fix hex colors not working in some kick messages
        """);
        source.replace("after ServerLoginPacketListenerImpl/disconnect(Component)", "before ServerLoginPacketListenerImpl/initUUID()", """

            // Paper start - Cache authenticator threads
            private static final AtomicInteger threadId = new AtomicInteger(0);
            private static final java.util.concurrent.ExecutorService authenticatorPool = java.util.concurrent.Executors.newCachedThreadPool(
                    r -> {
                        Thread ret = new Thread(r, "User Authenticator #" + threadId.incrementAndGet());

                        ret.setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER));

                        return ret;
                    }
            );
            // Paper end
            // Spigot start
        """);
        source.replace("ServerLoginPacketListenerImpl/handleAcceptedLogin()/call getId", """
                    ServerPlayer entityplayer = this.server.getPlayerList().getActivePlayer(this.gameProfile.getId()); // Paper
        """);
        source.insert("after ServerLoginPacketListenerImpl/handleAcceptedLogin()/chatmessage", """
                        // Paper start
                        if (MinecraftServer.getServer().isDebugging()) {
                            exception.printStackTrace();
                        }
                        // Paper end
        """);
        source.replace("head ServerLoginPacketListenerImpl/getUserName()", "tail ServerLoginPacketListenerImpl/getUserName()", """
                // Paper start
                String ip = com.destroystokyo.paper.PaperConfig.logPlayerIpAddresses ? String.valueOf(this.connection.getRemoteAddress()) : "<ip address withheld>";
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
        source.insert("before ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/if", """
                // Paper start - validate usernames
                if (com.destroystokyo.paper.PaperConfig.isProxyOnlineMode() && com.destroystokyo.paper.PaperConfig.performUsernameValidation) {
                    if (!validateUsername(this.gameProfile.getName())) {
                        ServerLoginPacketListenerImpl.this.disconnect("Failed to verify username!");
                        return;
                    }
                }
                // Paper end - validate usernames
        """);
        source.insert("head ServerLoginPacketListenerImpl/handleHello(ServerboundHelloPacket)/block [3/3]", """
                    // Paper start - Velocity support
                    if (com.destroystokyo.paper.PaperConfig.velocitySupport) {
                        this.velocityLoginMessageId = java.util.concurrent.ThreadLocalRandom.current().nextInt();
                        net.minecraft.network.protocol.login.ClientboundCustomQueryPacket packet1 = new net.minecraft.network.protocol.login.ClientboundCustomQueryPacket(this.velocityLoginMessageId, com.destroystokyo.paper.proxy.VelocityProxy.PLAYER_INFO_CHANNEL, new FriendlyByteBuf(Unpooled.EMPTY_BUFFER));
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
        source.insert("head ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous/run()/block [9/10]", """
                                    // Paper start
                                    if (com.destroystokyo.paper.PaperConfig.authenticationServersDownKickMessage != null) {
                                        ServerLoginPacketListenerImpl.this.disconnect(new TextComponent(com.destroystokyo.paper.PaperConfig.authenticationServersDownKickMessage));
                                    } else // Paper end
        """);
        source.replace("tail ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)/anonymous", "tail ServerLoginPacketListenerImpl/handleKey(ServerboundKeyPacket)", """
                });
                // Paper end
        """);
        source.insert("head ServerLoginPacketListenerImpl/LoginHandler/fireEvents()", """
                                    // Paper start - Velocity support
                                    if (ServerLoginPacketListenerImpl.this.velocityLoginMessageId == -1 && com.destroystokyo.paper.PaperConfig.velocitySupport) {
                                        disconnect("This server requires you to connect with Velocity.");
                                        return;
                                    }
                                    // Paper end
        """);
        source.insert("after ServerLoginPacketListenerImpl/LoginHandler/fireEvents()/address", """
                                java.net.InetAddress rawAddress = ((java.net.InetSocketAddress) connection.getRawAddress()).getAddress(); // Paper
        """);
        source.replace("ServerLoginPacketListenerImpl/LoginHandler/fireEvents()/asyncEvent", """
                                    // Paper start
                                    PlayerProfile profile = CraftPlayerProfile.asBukkitMirror(ServerLoginPacketListenerImpl.this.gameProfile);
                                    AsyncPlayerPreLoginEvent asyncEvent = new AsyncPlayerPreLoginEvent(playerName, address, rawAddress, uniqueId, profile);
        """);
        source.insert("after ServerLoginPacketListenerImpl/LoginHandler/fireEvents()/call callEvent", """
                                    profile = asyncEvent.getPlayerProfile();
                                    profile.complete(true);
                                    ServerLoginPacketListenerImpl.this.gameProfile = CraftPlayerProfile.asAuthlib(profile);
                                    playerName = gameProfile.getName();
                                    uniqueId = gameProfile.getId();
                                    // Paper end
        """);
        source.replace("ServerLoginPacketListenerImpl/LoginHandler/fireEvents()/call disallow", """
                                        event.disallow(asyncEvent.getResult(), asyncEvent.kickMessage()); // Paper - Adventure
        """);
        source.replace("after ServerLoginPacketListenerImpl/LoginHandler/fireEvents()/call get", "before ServerLoginPacketListenerImpl/LoginHandler/fireEvents()/return [1/2]", """
                                        ServerLoginPacketListenerImpl.this.disconnect(PaperAdventure.asVanilla(event.kickMessage())); // Paper - Adventure
        """);
        source.replace("after ServerLoginPacketListenerImpl/LoginHandler/fireEvents()/call getLoginResult", "before ServerLoginPacketListenerImpl/LoginHandler/fireEvents()/return [2/2]", """
                                        ServerLoginPacketListenerImpl.this.disconnect(PaperAdventure.asVanilla(asyncEvent.kickMessage())); // Paper - Adventure
        """);
        source.insert("head ServerLoginPacketListenerImpl/handleCustomQueryPacket(ServerboundCustomQueryPacket)", """
                // Paper start - Velocity support
                if (com.destroystokyo.paper.PaperConfig.velocitySupport && packet.getTransactionId() == this.velocityLoginMessageId) {
                    FriendlyByteBuf buf = packet.getData();
                    if (buf == null) {
                        this.disconnect("This server requires you to connect with Velocity.");
                        return;
                    }

                    if (!com.destroystokyo.paper.proxy.VelocityProxy.checkIntegrity(buf)) {
                        this.disconnect("Unable to verify player details");
                        return;
                    }

                    java.net.SocketAddress listening = this.connection.getRemoteAddress();
                    int port = 0;
                    if (listening instanceof java.net.InetSocketAddress) {
                        port = ((java.net.InetSocketAddress) listening).getPort();
                    }
                    this.connection.address = new java.net.InetSocketAddress(com.destroystokyo.paper.proxy.VelocityProxy.readAddress(buf), port);

                    this.gameProfile = com.destroystokyo.paper.proxy.VelocityProxy.createProfile(buf);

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
