package com.destroystokyo.paper.event.entity;

import io.papermc.paper.event.entity.EntityPushedByEntityAttackEvent;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
//? if >= 1.20.4 {
import org.jetbrains.annotations.ApiStatus;
//?}
import org.jetbrains.annotations.NotNull;

//? if >= 1.20.4 {
/**
 * Fired when an Entity is knocked back by the hit of another Entity. The acceleration
 * vector can be modified. If this event is cancelled, the entity is not knocked back.
 */
public class EntityKnockbackByEntityEvent extends EntityPushedByEntityAttackEvent {
//?} else {
/*/^*
 * Fired when an Entity is knocked back by the hit of another Entity. The acceleration
 * vector can be modified. If this event is cancelled, the entity is not knocked back.
 *
 ^/
public class EntityKnockbackByEntityEvent extends EntityPushedByEntityAttackEvent {
*///?}
    private final float knockbackStrength;

    //? if >= 1.20.4 {
    @ApiStatus.Internal
    //?}
    public EntityKnockbackByEntityEvent(@NotNull LivingEntity entity, @NotNull Entity hitBy, float knockbackStrength, @NotNull Vector acceleration) {
        super(entity, hitBy, acceleration);
        this.knockbackStrength = knockbackStrength;
    }

    /**
     * @return the entity which was knocked back
     */
    @NotNull
    @Override
    public LivingEntity getEntity() {
        return (LivingEntity) super.getEntity();
    }

    /**
     * @return the original knockback strength.
     */
    public float getKnockbackStrength() {
        //? if >= 1.20.4 {
        return this.knockbackStrength;
        //?} else {
        /*return knockbackStrength;
        *///?}
    }

    /**
     * @return the Entity which hit
     */
    @NotNull
    public Entity getHitBy() {
        return super.getPushedBy();
    }

}
