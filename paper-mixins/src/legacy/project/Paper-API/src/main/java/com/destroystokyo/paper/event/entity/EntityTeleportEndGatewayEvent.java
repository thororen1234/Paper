package com.destroystokyo.paper.event.entity;

import org.bukkit.Location;
import org.bukkit.block.EndGateway;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityTeleportEvent;
//? if >= 1.20.4 {
import org.jetbrains.annotations.ApiStatus;
//?}
import org.jetbrains.annotations.NotNull;

/**
 * Fired any time an entity attempts to teleport in an end gateway
 */
public class EntityTeleportEndGatewayEvent extends EntityTeleportEvent {

    @NotNull private final EndGateway gateway;

    //? if >= 1.20.4 {
    @ApiStatus.Internal
    public EntityTeleportEndGatewayEvent(@NotNull Entity entity, @NotNull Location from, @NotNull Location to, @NotNull EndGateway gateway) {
        super(entity, from, to);
    //?} else {
    /*public EntityTeleportEndGatewayEvent(@NotNull Entity what, @NotNull Location from, @NotNull Location to, @NotNull EndGateway gateway) {
        super(what, from, to);
    *///?}
        this.gateway = gateway;
    }

    /**
     * The gateway triggering the teleport
     *
     * @return EndGateway used
     */
    @NotNull
    public EndGateway getGateway() {
        //? if >= 1.20.4 {
        return this.gateway;
        //?} else {
        /*return gateway;
        *///?}
    }

}
