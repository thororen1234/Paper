package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketStatusListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access MinecraftServer", """

        // CraftBukkit start
        import com.mojang.authlib.GameProfile;
        import java.net.InetSocketAddress;
        import java.util.Iterator;
        import net.minecraft.SharedConstants;
        import net.minecraft.network.protocol.status.ServerPing;
        import net.minecraft.server.level.EntityPlayer;
        import org.bukkit.craftbukkit.util.CraftChatMessage;
        import org.bukkit.craftbukkit.util.CraftIconCache;
        import org.bukkit.entity.Player;
        // CraftBukkit end
        """);
        source.replace("after PacketStatusListener/a(PacketStatusInStart)/assignment", "after PacketStatusListener/a(PacketStatusInStart)/call sendPacket", """
                    // Paper start - Replace everything
                    /*
                    // CraftBukkit start
                    // this.networkManager.sendPacket(new PacketStatusOutServerInfo(this.minecraftServer.getServerPing()));
                    final Object[] players = minecraftServer.getPlayerList().players.toArray();
                    class ServerListPingEvent extends org.bukkit.event.server.ServerListPingEvent {

                        CraftIconCache icon = minecraftServer.server.getServerIcon();

                        ServerListPingEvent() {
                            super(((InetSocketAddress) networkManager.getSocketAddress()).getAddress(), minecraftServer.server.motd(), minecraftServer.getPlayerList().getMaxPlayers()); // Paper - Adventure
                        }

                        @Override
                        public void setServerIcon(org.bukkit.util.CachedServerIcon icon) {
                            if (!(icon instanceof CraftIconCache)) {
                                throw new IllegalArgumentException(icon + " was not created by " + org.bukkit.craftbukkit.CraftServer.class);
                            }
                            this.icon = (CraftIconCache) icon;
                        }

                        @Override
                        public Iterator<Player> iterator() throws UnsupportedOperationException {
                            return new Iterator<Player>() {
                                int i;
                                int ret = Integer.MIN_VALUE;
                                EntityPlayer player;

                                @Override
                                public boolean hasNext() {
                                    if (player != null) {
                                        return true;
                                    }
                                    final Object[] currentPlayers = players;
                                    for (int length = currentPlayers.length, i = this.i; i < length; i++) {
                                        final EntityPlayer player = (EntityPlayer) currentPlayers[i];
                                        if (player != null) {
                                            this.i = i + 1;
                                            this.player = player;
                                            return true;
                                        }
                                    }
                                    return false;
                                }

                                @Override
                                public Player next() {
                                    if (!hasNext()) {
                                        throw new java.util.NoSuchElementException();
                                    }
                                    final EntityPlayer player = this.player;
                                    this.player = null;
                                    this.ret = this.i - 1;
                                    return player.getBukkitEntity();
                                }

                                @Override
                                public void remove() {
                                    final Object[] currentPlayers = players;
                                    final int i = this.ret;
                                    if (i < 0 || currentPlayers[i] == null) {
                                        throw new IllegalStateException();
                                    }
                                    currentPlayers[i] = null;
                                }
                            };
                        }
                    }

                    ServerListPingEvent event = new ServerListPingEvent();
                    this.minecraftServer.server.getPluginManager().callEvent(event);

                    java.util.List<GameProfile> profiles = new java.util.ArrayList<GameProfile>(players.length);
                    for (Object player : players) {
                        if (player != null) {
                            profiles.add(((EntityPlayer) player).getProfile());
                        }
                    }

                    ServerPing.ServerPingPlayerSample playerSample = new ServerPing.ServerPingPlayerSample(event.getMaxPlayers(), profiles.size());
                    // Spigot Start
                    if ( !profiles.isEmpty() )
                    {
                        java.util.Collections.shuffle( profiles ); // This sucks, its inefficient but we have no simple way of doing it differently
                        profiles = profiles.subList( 0, Math.min( profiles.size(), org.spigotmc.SpigotConfig.playerSample ) ); // Cap the sample to n (or less) displayed players, ie: Vanilla behaviour
                    }
                    // Spigot End
                    playerSample.a(profiles.toArray(new GameProfile[profiles.size()]));

                    ServerPing ping = new ServerPing();
                    ping.setFavicon(event.icon.value);
                    ping.setMOTD(CraftChatMessage.fromString(event.getMotd(), true)[0]);
                    ping.setPlayerSample(playerSample);
                    int version = SharedConstants.getGameVersion().getProtocolVersion();
                    ping.setServerInfo(new ServerPing.ServerData(minecraftServer.getServerModName() + " " + minecraftServer.getVersion(), version));

                    this.networkManager.sendPacket(new PacketStatusOutServerInfo(ping));
                    */
                    com.destroystokyo.paper.network.StandardPaperServerListPingEventImpl.processRequest(this.minecraftServer, this.networkManager);
                    // Paper end
        """);
        source.insert("tail PacketStatusListener/a(PacketStatusInStart)", """
                // CraftBukkit end
        """);
    }
}
