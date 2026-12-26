package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LoginListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use javax", """
        import java.util.logging.Level;
        """);
        source.insert("after access Logger", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.util.Waitable;
        import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
        import org.bukkit.event.player.PlayerPreLoginEvent;
        // CraftBukkit end
        """);
        source.insert("after LoginListener/l", """
            public String hostname = ""; // CraftBukkit - add field
        """);
        source.insert("before LoginListener/b()", """
            // Spigot start
            public void initUUID()
            {
                UUID uuid;
                if ( networkManager.spoofedUUID != null )
                {
                    uuid = networkManager.spoofedUUID;
                } else
                {
                    uuid = UUID.nameUUIDFromBytes( ( "OfflinePlayer:" + this.i.getName() ).getBytes( Charsets.UTF_8 ) );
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
                    // this.disconnect(s);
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
                    new Thread("User Authenticator #" + LoginListener.b.incrementAndGet()) {

                        @Override
                        public void run() {
                            try {
                                initUUID();
                                new LoginHandler().fireEvents();
                                LoginListener.this.g = LoginListener.EnumProtocolState.READY_TO_ACCEPT;
                            } catch (Exception ex) {
                                disconnect("Failed to verify username!");
                                server.server.getLogger().log(java.util.logging.Level.WARNING, "Exception verifying " + i.getName(), ex);
                            }
                        }
                    }.start();
                    // Spigot end
        """);
        source.replace("before LoginListener/a(PacketLoginInEncryptionBegin)/anonymous/run()/call info", "before LoginListener/a(PacketLoginInEncryptionBegin)/anonymous/run()/if [2/3]", """
                                    // CraftBukkit start - fire PlayerPreLoginEvent
                                    if (!networkManager.isConnected()) {
                                        return;
                                    }

                                    new LoginHandler().fireEvents();
        """);
        //? if < 1.10.2 {
        /*source.replace("before LoginListener/a(PacketLoginInEncryptionBegin)/anonymous/run()/plus [2/2]", "tail LoginListener/a(PacketLoginInEncryptionBegin)/anonymous/run()/block [5/8]", """
                                    LoginListener.c.error("Username \\'" + gameprofile.getName() + "\\' tried to join with an invalid session"); // CraftBukkit - fix null pointer
        """);
        *///?}
        source.insert("after LoginListener/a(PacketLoginInEncryptionBegin)/anonymous/run()/if [2/2]", """
                                // CraftBukkit start - catch all exceptions
                            } catch (Exception exception) {
                                disconnect("Failed to verify username!");
                                server.server.getLogger().log(java.util.logging.Level.WARNING, "Exception verifying " + gameprofile.getName(), exception);
                                // CraftBukkit end
        """);
        source.replace("after LoginListener/a(PacketLoginInEncryptionBegin)/anonymous/run()/try", "tail LoginListener/a(PacketLoginInEncryptionBegin)/anonymous/run()", "");
        source.insert("after LoginListener/a(PacketLoginInEncryptionBegin)",
        //? if >= 1.10.2 {
            """

            // Spigot start
            public class LoginHandler {

                public void fireEvents() throws Exception {
                                    String playerName = i.getName();
                                    java.net.InetAddress address = ((java.net.InetSocketAddress) networkManager.getSocketAddress()).getAddress();
                                    java.util.UUID uniqueId = i.getId();
                                    final org.bukkit.craftbukkit.CraftServer server = LoginListener.this.server.server;

                                    AsyncPlayerPreLoginEvent asyncEvent = new AsyncPlayerPreLoginEvent(playerName, address, uniqueId);
                                    server.getPluginManager().callEvent(asyncEvent);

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
                                    LoginListener.c.info("UUID of player {} is {}", new Object[] { LoginListener.this.i.getName(), LoginListener.this.i.getId()});
                                    LoginListener.this.g = LoginListener.EnumProtocolState.READY_TO_ACCEPT;
                        }
                }
            // Spigot end
        """);
        //?} else {
        /*    """

            // Spigot start
            public class LoginHandler {

                public void fireEvents() throws Exception {
                                    String playerName = i.getName();
                                    java.net.InetAddress address = ((java.net.InetSocketAddress) networkManager.getSocketAddress()).getAddress();
                                    java.util.UUID uniqueId = i.getId();
                                    final org.bukkit.craftbukkit.CraftServer server = LoginListener.this.server.server;

                                    AsyncPlayerPreLoginEvent asyncEvent = new AsyncPlayerPreLoginEvent(playerName, address, uniqueId);
                                    server.getPluginManager().callEvent(asyncEvent);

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
                                    LoginListener.c.info("UUID of player " + LoginListener.this.i.getName() + " is " + LoginListener.this.i.getId());
                                    LoginListener.this.g = LoginListener.EnumProtocolState.READY_TO_ACCEPT;
                        }
                }
            // Spigot end
        """);
        *///?}
    }
}
