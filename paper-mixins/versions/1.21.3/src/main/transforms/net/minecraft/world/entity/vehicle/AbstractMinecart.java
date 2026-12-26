package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractMinecart implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after AbstractMinecart/maxSpeed", "before AbstractMinecart/<init>(EntityType<?>, Level)", """
            // CraftBukkit end
            public net.kyori.adventure.util.TriState frictionState = net.kyori.adventure.util.TriState.NOT_SET; // Paper - Friction API

        """);
        source.replace("head AbstractMinecart/canCollideWith(Entity)/block", "tail AbstractMinecart/canCollideWith(Entity)", """
                // Paper start - fix VehicleEntityCollisionEvent not called when colliding with player
                boolean collides = AbstractBoat.canVehicleCollide(this, other);
                if (!collides) {
                    return false;
                }
                org.bukkit.event.vehicle.VehicleEntityCollisionEvent collisionEvent = new org.bukkit.event.vehicle.VehicleEntityCollisionEvent((org.bukkit.entity.Vehicle) getBukkitEntity(), other.getBukkitEntity());

                return collisionEvent.callEvent();
                // Paper end - fix VehicleEntityCollisionEvent not called when colliding with player
        """);
        source.replace("head AbstractMinecart/isPushable()", "after AbstractMinecart/isPushable()/modifiers", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper - Climbing should not bypass cramming gamerule
        """);
        source.insert("tail AbstractMinecart/readAdditionalSaveData(CompoundTag)", """
                // Paper start - Friction API
                if (nbt.contains("Paper.FrictionState")) {
                    String fs = nbt.getString("Paper.FrictionState");
                    try {
                        frictionState = net.kyori.adventure.util.TriState.valueOf(fs);
                    } catch (Exception ignored) {
                        com.mojang.logging.LogUtils.getLogger().error("Unknown friction state " + fs + " for " + this);
                    }
                }
                // Paper end - Friction API
        """);
        source.insert("tail AbstractMinecart/addAdditionalSaveData(CompoundTag)", """

                // Paper start - Friction API
                if (this.frictionState != net.kyori.adventure.util.TriState.NOT_SET) {
                    nbt.putString("Paper.FrictionState", this.frictionState.toString());
                }
                // Paper end - Friction API
        """);
        source.insert("before AbstractMinecart/push(Entity)/call hasPassenger", """
                        if (!this.level().paperConfig().collisions.allowVehicleCollisions && this.level().paperConfig().collisions.onlyPlayersCollide && !(entity instanceof Player)) return; // Paper - Collision option for requiring a player participant
        """);
        source.insert("tail AbstractMinecart", """
            public net.minecraft.world.item.Item publicGetDropItem() { return getDropItem(); } // Paper - api to get boat and minecart material - expose public drop item
        """);
    }
}
