package com.destroystokyo.paper.event.entity;

import org.bukkit.Location;
import org.bukkit.block.EndGateway;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityTeleportEvent;
//? if >= 1.13.2 {
import org.jetbrains.annotations.NotNull;
//?}

/**
 * Fired any time an entity attempts to teleport in an end gateway
 */
public class EntityTeleportEndGatewayEvent extends EntityTeleportEvent {

    //? if >= 1.13.2 {
    @NotNull private final EndGateway gateway;
    //?} else {
    /*private final EndGateway gateway;
    *///?}

    //? if >= 1.13.2 {
    public EntityTeleportEndGatewayEvent(@NotNull Entity what, @NotNull Location from, @NotNull Location to, @NotNull EndGateway gateway) {
    //?} else {
    /*public EntityTeleportEndGatewayEvent(Entity what, Location from, Location to, EndGateway gateway) {
    *///?}
        super(what, from, to);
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
