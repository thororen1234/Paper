package com.destroystokyo.paper.network;

import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.entity.Player;
import org.bukkit.util.CachedServerIcon;

import javax.annotation.Nullable;

class PaperServerListPingEventImpl extends PaperServerListPingEvent {

    private final MinecraftServer server;

    PaperServerListPingEventImpl(MinecraftServer server, StatusClient client, int protocolVersion, @Nullable CachedServerIcon icon) {
        //? if >= 1.19.4 {
        super(client, server.server.motd(), server.getPlayerCount(), server.getMaxPlayers(),
        //?} else {
        /*super(client, server.getMotd(), server.getPlayerCount(), server.getMaxPlayers(),
        *///?}
                server.getServerModName() + ' ' + server.getServerVersion(), protocolVersion, icon);
        this.server = server;
    }

    @Override
    protected final Object[] getOnlinePlayers() {
        return this.server.getPlayerList().players.toArray();
    }

    @Override
    protected final Player getBukkitPlayer(Object player) {
        return ((ServerPlayer) player).getBukkitEntity();
    }

}
