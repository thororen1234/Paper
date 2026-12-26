package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VehicleEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("VehicleEntity/hurtServer(ServerLevel, DamageSource, float)/level", """
            public boolean hurtServer(final ServerLevel level, final DamageSource source, float damage) { // Paper - unfinal damage
        """);
        source.insert("before VehicleEntity/hurtServer(ServerLevel, DamageSource, float)/call setHurtDir", """
                // CraftBukkit start
                org.bukkit.entity.Vehicle vehicle = (org.bukkit.entity.Vehicle) this.getBukkitEntity();
                org.bukkit.craftbukkit.damage.CraftDamageSource damageSourceBukkit = new org.bukkit.craftbukkit.damage.CraftDamageSource(source);
                org.bukkit.entity.Entity attacker = net.minecraft.Optionull.map(
                    source.eventEntityDamager() != null ? source.eventEntityDamager() : source.getDirectEntity(), Entity::getBukkitEntity
                );
                org.bukkit.event.vehicle.VehicleDamageEvent event = new org.bukkit.event.vehicle.VehicleDamageEvent(vehicle, damageSourceBukkit, attacker, damage);
                if (!event.callEvent()) return false;
                damage = (float) event.getDamage();
                // CraftBukkit end
        """);
        source.replace("VehicleEntity/hurtServer(ServerLevel, DamageSource, float)/call discard", """
                        // CraftBukkit start
                        org.bukkit.event.vehicle.VehicleDestroyEvent destroyEvent = new org.bukkit.event.vehicle.VehicleDestroyEvent(vehicle, damageSourceBukkit, attacker);
                        if (!destroyEvent.callEvent()) {
                            this.setDamage(40.0F); // Maximize damage so this doesn't get triggered again right away
                            return true;
                        }
                        // CraftBukkit end
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DEATH); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before VehicleEntity/hurtServer(ServerLevel, DamageSource, float)/call destroy", """
                    // CraftBukkit start
                    org.bukkit.event.vehicle.VehicleDestroyEvent destroyEvent = new org.bukkit.event.vehicle.VehicleDestroyEvent(vehicle, damageSourceBukkit, attacker);
                    if (!destroyEvent.callEvent()) {
                        this.setDamage(40.0F); // Maximize damage so this doesn't get triggered again right away
                        return true;
                    }
                    // CraftBukkit end
        """);
    }
}
