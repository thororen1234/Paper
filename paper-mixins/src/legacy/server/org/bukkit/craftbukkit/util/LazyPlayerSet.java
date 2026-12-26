package org.bukkit.craftbukkit.util;

import java.util.HashSet;
import java.util.List;
import net.minecraft.server.MinecraftServer;
//? if >= 1.17.1 {
import net.minecraft.server.level.ServerPlayer;
//?} else {
/*import net.minecraft.server.level.EntityPlayer;
*///?}
import org.bukkit.entity.Player;

public class LazyPlayerSet extends LazyHashSet<Player> {

    private final MinecraftServer server;

    public LazyPlayerSet(MinecraftServer server) {
        this.server = server;
    }

    @Override
    protected HashSet<Player> makeReference() { // Paper - protected
        if (reference != null) {
            throw new IllegalStateException("Reference already created!");
        }
        //? if >= 1.17.1 {
        List<ServerPlayer> players = this.server.getPlayerList().players;
        //?}
        // Paper start
        return makePlayerSet(this.server);
    }
    public static HashSet<Player> makePlayerSet(final MinecraftServer server) {
        // Paper end
        //? if >= 1.17.1 {
        List<ServerPlayer> players = server.getPlayerList().players;
        //?} else {
        /*List<EntityPlayer> players = server.getPlayerList().players;
        *///?}
        HashSet<Player> reference = new HashSet<Player>(players.size());
        //? if >= 1.17.1 {
        for (ServerPlayer player : players) {
        //?} else {
        /*for (EntityPlayer player : players) {
        *///?}
            reference.add(player.getBukkitEntity());
        }
        return reference;
    }
}
