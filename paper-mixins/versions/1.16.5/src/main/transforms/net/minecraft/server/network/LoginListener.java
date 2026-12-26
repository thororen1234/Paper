package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LoginListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access GameProfile", """
        import com.destroystokyo.paper.profile.CraftPlayerProfile;
        import com.destroystokyo.paper.profile.PlayerProfile;
        """);
        source.insert("before access ChatMessage", """
        import net.minecraft.network.PacketDataSerializer;
        """);
        source.insert("after access PacketLoginInStart", """
        import net.minecraft.network.protocol.login.PacketLoginOutCustomPayload;
        """);
        source.insert("before LoginListener", """
        // CraftBukkit start
        import net.minecraft.network.chat.ChatComponentText;
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.util.Waitable;
        import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
        import org.bukkit.event.player.PlayerPreLoginEvent;
        // CraftBukkit end
        import io.netty.buffer.Unpooled; // Paper

        """);
        source.replace("LoginListener/g", """
            private LoginListener.EnumProtocolState g; public final LoginListener.EnumProtocolState getLoginState() { return this.g; }; // Paper - OBFHELPER
        """);
        source.replace("after LoginListener/h", "after LoginListener/i", """
            private GameProfile i; private void setGameProfile(final GameProfile profile) { this.i = profile; } public GameProfile getGameProfile() { return this.i; } // Paper - OBFHELPER
        """);
        source.insert("after LoginListener/l", """
            public String hostname = ""; // CraftBukkit - add field
            private int velocityLoginMessageId = -1; // Paper - Velocity support
        """);
        source.insert("head LoginListener/tick()", """
                // Paper start - Do not allow logins while the server is shutting down
                if (!MinecraftServer.getServer().isRunning()) {
                    this.disconnect(org.bukkit.craftbukkit.util.CraftChatMessage.fromString(org.spigotmc.SpigotConfig.restartMessage)[0]);
                    return;
                }
                // Paper end
        """);
        source.replace("LoginListener/tick()/call c", """
                    // Paper start - prevent logins to be processed even though disconnect was called
                    if (networkManager.isConnected()) {
                        this.c();
                    }
                    // Paper end
        """);
        source.replace("LoginListener/tick()/call getId", """
                    EntityPlayer entityplayer = this.server.getPlayerList().getActivePlayer(this.i.getId()); // Paper
        """);
        source.insert("after LoginListener/tick()", """

            // CraftBukkit start
            @Deprecated
            public void disconnect(String s) {
                disconnect(org.bukkit.craftbukkit.util.CraftChatMessage.fromString(s, true)[0]); // Paper - Fix hex colors not working in some kick messages
            }
            // CraftBukkit end
        """);
        source.insert("before LoginListener/c()", """
            // Paper start - Cache authenticator threads
            private static final AtomicInteger threadId = new AtomicInteger(0);
            private static final java.util.concurrent.ExecutorService authenticatorPool = java.util.concurrent.Executors.newCachedThreadPool(
                    r -> new Thread(r, "User Authenticator #" + threadId.incrementAndGet())
            );
            // Paper end
            // Spigot start
            public void initUUID()
            {
                UUID uuid;
                if ( networkManager.spoofedUUID != null )
                {
                    uuid = networkManager.spoofedUUID;
                } else
                {
                    uuid = EntityHuman.getOfflineUUID( this.i.getName() );
                }

                this.i = new GameProfile( uuid, this.i.getName() );

                if (networkManager.spoofedProfile != null)
                {
                    for ( com.mojang.authlib.properties.Property property : networkManager.spoofedProfile )
                    {
                        if ( !HandshakeListener.PROP_PATTERN.matcher( property.getName() ).matches() ) continue;
                        this.i.getProperties().put( property.getName(), property );
                    }
                }
            }
            // Spigot end

        """);
        source.insert("head LoginListener/c()", """
                // Spigot start - Moved to initUUID
                /*
        """);
        source.insert("after LoginListener/c()/if [1/4]", """
                */
                // Spigot end
        """);
        source.replace("LoginListener/c()/call attemptLogin", """
                // CraftBukkit start - fire PlayerLoginEvent
                EntityPlayer s = this.server.getPlayerList().attemptLogin(this, this.i, hostname);
        """);
        source.replace("before LoginListener/c()/if [2/4]", "after LoginListener/c()/call disconnect", """
                if (s == null) {
                    // this.disconnect(ichatbasecomponent);
                    // CraftBukkit end
        """);
        source.replace("LoginListener/c()/call getId", """
                    EntityPlayer entityplayer = this.server.getPlayerList().getActivePlayer(this.i.getId()); // Paper
        """);
        source.replace("LoginListener/c()/access l", """
                        this.l = this.server.getPlayerList().processLogin(this.i, s); // CraftBukkit - add player reference
        """);
        source.replace("head LoginListener/c()/block [8/8]", "tail LoginListener/c()/block [8/8]", """
                        this.server.getPlayerList().a(this.networkManager, this.server.getPlayerList().processLogin(this.i, s)); // CraftBukkit - add player reference
        """);
        source.replace("LoginListener/a(PacketLoginInStart)/access READY_TO_ACCEPT", """
                    // Paper start - Velocity support
                    if (com.destroystokyo.paper.PaperConfig.velocitySupport) {
                        this.velocityLoginMessageId = java.util.concurrent.ThreadLocalRandom.current().nextInt();
                        PacketLoginOutCustomPayload packet = new PacketLoginOutCustomPayload(this.velocityLoginMessageId, com.destroystokyo.paper.proxy.VelocityProxy.PLAYER_INFO_CHANNEL, new PacketDataSerializer(Unpooled.EMPTY_BUFFER));
                        this.networkManager.sendPacket(packet);
                        return;
                    }
                    // Paper end
                    // Spigot start
                    // Paper start - Cache authenticator threads
                    authenticatorPool.execute(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                initUUID();
                                new LoginHandler().fireEvents();
                            } catch (Exception ex) {
                                disconnect("Failed to verify username!");
                                server.server.getLogger().log(java.util.logging.Level.WARNING, "Exception verifying " + i.getName(), ex);
                            }
                        }
                    });
                    // Paper end
                    // Spigot end
        """);
        source.replace("LoginListener/a(PacketLoginInEncryptionBegin)/plus", """
                // Paper start - Cache authenticator threads
                authenticatorPool.execute(new Runnable() {
        """);
        source.replace("before LoginListener/a(PacketLoginInEncryptionBegin)/anonymous/run()/call info", "before LoginListener/a(PacketLoginInEncryptionBegin)/anonymous/run()/if [2/3]", """
                                // CraftBukkit start - fire PlayerPreLoginEvent
                                if (!networkManager.isConnected()) {
                                    return;
                                }

                                new LoginHandler().fireEvents();
        """);
        source.insert("head LoginListener/a(PacketLoginInEncryptionBegin)/anonymous/run()/block [8/8]", """
                                    // Paper start
                                    if (com.destroystokyo.paper.PaperConfig.authenticationServersDownKickMessage != null) {
                                        LoginListener.this.disconnect(new ChatComponentText(com.destroystokyo.paper.PaperConfig.authenticationServersDownKickMessage));
                                    } else // Paper end
        """);
        source.insert("after LoginListener/a(PacketLoginInEncryptionBegin)/anonymous/run()/if [2/2]", """
                            // CraftBukkit start - catch all exceptions
                        } catch (Exception exception) {
                            disconnect("Failed to verify username!");
                            server.server.getLogger().log(java.util.logging.Level.WARNING, "Exception verifying " + gameprofile.getName(), exception);
                            // CraftBukkit end
        """);
        source.replace("tail LoginListener/a(PacketLoginInEncryptionBegin)/anonymous", "tail LoginListener/a(PacketLoginInEncryptionBegin)", """
                });
                // Paper end
        """);
        source.replace("before LoginListener/a(PacketLoginInCustomPayload)", "head LoginListener/a(PacketLoginInCustomPayload)", """
            // Spigot start
            public class LoginHandler {

                public void fireEvents() throws Exception {
                                // Paper start - Velocity support
                                if (LoginListener.this.velocityLoginMessageId == -1 && com.destroystokyo.paper.PaperConfig.velocitySupport) {
                                    disconnect("This server requires you to connect with Velocity.");
                                    return;
                                }
                                // Paper end
                                String playerName = i.getName();
                                java.net.InetAddress address = ((java.net.InetSocketAddress) networkManager.getSocketAddress()).getAddress();
                                java.net.InetAddress rawAddress = ((java.net.InetSocketAddress) networkManager.getRawAddress()).getAddress(); // Paper
                                java.util.UUID uniqueId = i.getId();
                                final org.bukkit.craftbukkit.CraftServer server = LoginListener.this.server.server;

                                    // Paper start
                                    PlayerProfile profile = CraftPlayerProfile.asBukkitMirror(getGameProfile());
                                    AsyncPlayerPreLoginEvent asyncEvent = new AsyncPlayerPreLoginEvent(playerName, address, rawAddress, uniqueId, profile);
                                server.getPluginManager().callEvent(asyncEvent);
                                    profile = asyncEvent.getPlayerProfile();
                                    profile.complete(true);
                                    setGameProfile(CraftPlayerProfile.asAuthlib(profile));
                                    playerName = i.getName();
                                    uniqueId = i.getId();
                                    // Paper end

                                if (PlayerPreLoginEvent.getHandlerList().getRegisteredListeners().length != 0) {
                                    final PlayerPreLoginEvent event = new PlayerPreLoginEvent(playerName, address, uniqueId);
                                    if (asyncEvent.getResult() != PlayerPreLoginEvent.Result.ALLOWED) {
                                        event.disallow(asyncEvent.getResult(), asyncEvent.kickMessage()); // Paper - Adventure
                                    }
                                    Waitable<PlayerPreLoginEvent.Result> waitable = new Waitable<PlayerPreLoginEvent.Result>() {
                                        @Override
                                        protected PlayerPreLoginEvent.Result evaluate() {
                                            server.getPluginManager().callEvent(event);
                                            return event.getResult();
                                        }};

                                    LoginListener.this.server.processQueue.add(waitable);
                                    if (waitable.get() != PlayerPreLoginEvent.Result.ALLOWED) {
                                        disconnect(PaperAdventure.asVanilla(event.kickMessage())); // Paper - Adventure
                                        return;
                                    }
                                } else {
                                    if (asyncEvent.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) {
                                        disconnect(PaperAdventure.asVanilla(asyncEvent.kickMessage())); // Paper - Adventure
                                        return;
                                    }
                                }
                                // CraftBukkit end
                                LoginListener.LOGGER.info("UUID of player {} is {}", LoginListener.this.i.getName(), LoginListener.this.i.getId());
                                LoginListener.this.g = LoginListener.EnumProtocolState.READY_TO_ACCEPT;
                }
            }
            // Spigot end

        """);
        source.insert("head LoginListener/a(PacketLoginInCustomPayload)/block", """
                // Paper start - Velocity support
                if (com.destroystokyo.paper.PaperConfig.velocitySupport && packetloginincustompayload.getId() == this.velocityLoginMessageId) {
                    PacketDataSerializer buf = packetloginincustompayload.getBuf();
                    if (buf == null) {
                        this.disconnect("This server requires you to connect with Velocity.");
                        return;
                    }

                    if (!com.destroystokyo.paper.proxy.VelocityProxy.checkIntegrity(buf)) {
                        this.disconnect("Unable to verify player details");
                        return;
                    }

                    java.net.SocketAddress listening = this.networkManager.getSocketAddress();
                    int port = 0;
                    if (listening instanceof java.net.InetSocketAddress) {
                        port = ((java.net.InetSocketAddress) listening).getPort();
                    }
                    this.networkManager.socketAddress = new java.net.InetSocketAddress(com.destroystokyo.paper.proxy.VelocityProxy.readAddress(buf), port);

                    this.setGameProfile(com.destroystokyo.paper.proxy.VelocityProxy.createProfile(buf));

                    // Proceed with login
                    authenticatorPool.execute(() -> {
                        try {
                            new LoginHandler().fireEvents();
                        } catch (Exception ex) {
                            disconnect("Failed to verify username!");
                            server.server.getLogger().log(java.util.logging.Level.WARNING, "Exception verifying " + i.getName(), ex);
                        }
                    });
                    return;
                }
                // Paper end
        """);
        source.replace("before LoginListener/EnumProtocolState", "head LoginListener/EnumProtocolState", """
            public enum EnumProtocolState { // Paper - package private -> public
        """);
    }
}
