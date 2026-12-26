package com.destroystokyo.paper.event.entity;

import org.bukkit.entity.Slime;
//? if >= 1.20.4 {
import org.jetbrains.annotations.ApiStatus;
//?} else {
/*import org.bukkit.event.Cancellable;
*///?}
import org.jetbrains.annotations.NotNull;

/**
 * Fired when a Slime decides to change its facing direction.
 * <p>
 * This event does not fire for the entity's actual movement. Only when it
 * is choosing to change direction.
 */
//? if >= 1.20.4 {
public class SlimeChangeDirectionEvent extends SlimePathfindEvent {
//?} else {
/*public class SlimeChangeDirectionEvent extends SlimePathfindEvent implements Cancellable {
*///?}
    private float yaw;

    //? if >= 1.20.4 {
    @ApiStatus.Internal
    //?}
    public SlimeChangeDirectionEvent(@NotNull Slime slime, float yaw) {
        super(slime);
        this.yaw = yaw;
    }

    /**
     * Get the new chosen yaw
     *
     * @return Chosen yaw
     */
    public float getNewYaw() {
        //? if >= 1.20.4 {
        return this.yaw;
        //?} else {
        /*return yaw;
        *///?}
    }

    /**
     * Set the new chosen yaw
     *
     * @param yaw Chosen yaw
     */
    public void setNewYaw(float yaw) {
        this.yaw = yaw;
    }
}
