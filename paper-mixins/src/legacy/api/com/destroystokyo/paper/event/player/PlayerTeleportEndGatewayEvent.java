package com.destroystokyo.paper.event.player;

import org.bukkit.Location;
import org.bukkit.block.EndGateway;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
//? if >= 1.13.2 {
import org.jetbrains.annotations.NotNull;
//?}

/**
 * Fired when a teleport is triggered for an End Gateway
 */
public class PlayerTeleportEndGatewayEvent extends PlayerTeleportEvent {
    //? if >= 1.13.2 {
    @NotNull private final EndGateway gateway;
    //?} else {
    /*private final EndGateway gateway;
    *///?}

    //? if >= 1.13.2 {
    public PlayerTeleportEndGatewayEvent(@NotNull Player player, @NotNull Location from, @NotNull Location to, @NotNull EndGateway gateway) {
    //?} else {
    /*public PlayerTeleportEndGatewayEvent(Player player, Location from, Location to, EndGateway gateway) {
    *///?}
        super(player, from, to, PlayerTeleportEvent.TeleportCause.END_GATEWAY);
        this.gateway = gateway;
    }

    /**
     * The gateway triggering the teleport
     *
     * @return EndGateway used
     */
    //? if >= 1.13.2 {
    @NotNull
    //?}
    public EndGateway getGateway() {
        return gateway;
    }
}
