package com.destroystokyo.paper.event.entity;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Slime;
//? if >= 1.20.4 {
import org.jetbrains.annotations.ApiStatus;
//?} else {
/*import org.bukkit.event.Cancellable;
*///?}
import org.jetbrains.annotations.NotNull;

/**
 * Fired when a Slime decides to change direction to target a LivingEntity.
 * <p>
 * This event does not fire for the entity's actual movement. Only when it
 * is choosing to start moving.
 */
//? if >= 1.20.4 {
public class SlimeTargetLivingEntityEvent extends SlimePathfindEvent {
//?} else {
/*public class SlimeTargetLivingEntityEvent extends SlimePathfindEvent implements Cancellable {
*///?}
    @NotNull private final LivingEntity target;

    //? if >= 1.20.4 {
    @ApiStatus.Internal
    //?}
    public SlimeTargetLivingEntityEvent(@NotNull Slime slime, @NotNull LivingEntity target) {
        super(slime);
        this.target = target;
    }

    /**
     * Get the targeted entity
     *
     * @return Targeted entity
     */
    @NotNull
    public LivingEntity getTarget() {
        //? if >= 1.20.4 {
        return this.target;
        //?} else {
        /*return target;
        *///?}
    }
}
