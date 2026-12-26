package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LoginListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access GameProfile", """
        import com.destroystokyo.paper.profile.CraftPlayerProfile;
        import com.destroystokyo.paper.profile.PlayerProfile;
        """);
        source.insert("before LoginListener", """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.util.Waitable;
        import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
        import org.bukkit.event.player.PlayerPreLoginEvent;
        // CraftBukkit end

        """);
        source.replace("after LoginListener/h", "after LoginListener/i", """
            private GameProfile i; private void setGameProfile(GameProfile profile) { i = profile; } private GameProfile getGameProfile() { return i; } // Paper - OBFHELPER
        """);
        source.insert("after LoginListener/l", """
            public String hostname = ""; // CraftBukkit - add field
        """);
        source.insert("head LoginListener/e()", """
                // Paper start - Do not allow logins while the server is shutting down
                if (!MinecraftServer.getServer().isRunning()) {
                    this.disconnect(new ChatMessage(org.spigotmc.SpigotConfig.restartMessage));
                    return;
                }
                // Paper end
        """);
        source.replace("LoginListener/e()/call b", """
                    // Paper start - prevent logins to be processed even though disconnect was called
                    if (networkManager.isConnected()) {
                        this.b();
                    }
                    // Paper end
        """);
        source.insert("before LoginListener/disconnect(IChatBaseComponent)", """
            // CraftBukkit start
            @Deprecated
            public void disconnect(String s) {
                try {
                    IChatBaseComponent ichatbasecomponent = new ChatComponentText(s);
                    LoginListener.c.info("Disconnecting {}: {}", this.c(), s);
                    this.networkManager.sendPacket(new PacketLoginOutDisconnect(ichatbasecomponent));
                    this.networkManager.close(ichatbasecomponent);
                } catch (Exception exception) {
                    LoginListener.c.error("Error whilst disconnecting player", exception);
                }
            }
            // CraftBukkit end

        """);
        source.insert("before LoginListener/b()", """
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
                    uuid = UUID.nameUUIDFromBytes( ( "OfflinePlayer:" + this.i.getName() ).getBytes( StandardCharsets.UTF_8 ) );
                }

                this.i = new GameProfile( uuid, this.i.getName() );

                if (networkManager.spoofedProfile != null)
                {
                    for ( com.mojang.authlib.properties.Property property : networkManager.spoofedProfile )
                    {
                        this.i.getProperties().put( property.getName(), property );
                    }
                }
            }
            // Spigot end

        """);
        source.insert("head LoginListener/b()", """
                // Spigot start - Moved to initUUID
                /*
        """);
        source.insert("after LoginListener/b()/if [1/4]", """
                */
                // Spigot end
        """);
        source.replace("LoginListener/b()/s", """
                // CraftBukkit start - fire PlayerLoginEvent
                EntityPlayer s = this.server.getPlayerList().attemptLogin(this, this.i, hostname);
        """);
        source.replace("before LoginListener/b()/if [2/4]", "after LoginListener/b()/call disconnect", """
                if (s == null) {
                    // this.disconnect(new ChatMessage(s, new Object[0]));
                    // CraftBukkit end
        """);
        source.replace("before LoginListener/b()/anonymous/operationComplete(Future)", "head LoginListener/b()/anonymous/operationComplete(Future)", """
                            public void operationComplete(ChannelFuture future) throws Exception { // CraftBukkit - fix decompile error
        """);
        source.replace("LoginListener/b()/access l", """
                        this.l = this.server.getPlayerList().processLogin(this.i, s); // CraftBukkit - add player reference
        """);
        source.replace("head LoginListener/b()/block [7/7]", "tail LoginListener/b()/block [7/7]", """
                        this.server.getPlayerList().a(this.networkManager, this.server.getPlayerList().processLogin(this.i, s)); // CraftBukkit - add player reference
        """);
        source.replace("LoginListener/a(PacketLoginInStart)/access READY_TO_ACCEPT", """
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
        source.replace("tail LoginListener/a(PacketLoginInEncryptionBegin)/anonymous", "after LoginListener/a(PacketLoginInEncryptionBegin)/anonymous", """
                    });
                    // Paper end
        """);
        source.insert("after LoginListener/a(PacketLoginInEncryptionBegin)", """

            // Spigot start
            public class LoginHandler {

                public void fireEvents() throws Exception {
                                    String playerName = i.getName();
                                    java.net.InetAddress address = ((java.net.InetSocketAddress) networkManager.getSocketAddress()).getAddress();
                                    java.util.UUID uniqueId = i.getId();
                                    final org.bukkit.craftbukkit.CraftServer server = LoginListener.this.server.server;

                                    // Paper start
                                    PlayerProfile profile = CraftPlayerProfile.asBukkitMirror(getGameProfile());
                                    AsyncPlayerPreLoginEvent asyncEvent = new AsyncPlayerPreLoginEvent(playerName, address, uniqueId, profile);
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
                                            event.disallow(asyncEvent.getResult(), asyncEvent.getKickMessage());
                                        }
                                        Waitable<PlayerPreLoginEvent.Result> waitable = new Waitable<PlayerPreLoginEvent.Result>() {
                                            @Override
                                            protected PlayerPreLoginEvent.Result evaluate() {
                                                server.getPluginManager().callEvent(event);
                                                return event.getResult();
                                            }};

                                        LoginListener.this.server.processQueue.add(waitable);
                                        if (waitable.get() != PlayerPreLoginEvent.Result.ALLOWED) {
                                            disconnect(event.getKickMessage());
                                            return;
                                        }
                                    } else {
                                        if (asyncEvent.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) {
                                            disconnect(asyncEvent.getKickMessage());
                                            return;
                                        }
                                    }
                                    // CraftBukkit end
                                    LoginListener.c.info("UUID of player {} is {}", LoginListener.this.i.getName(), LoginListener.this.i.getId());
                                    LoginListener.this.g = LoginListener.EnumProtocolState.READY_TO_ACCEPT;
                        }
                }
            // Spigot end
        """);
    }
}
