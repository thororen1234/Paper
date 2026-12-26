package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VehicleEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before VehicleEntity/hurtServer(ServerLevel, DamageSource, float)/unary_minus", """
                    // CraftBukkit start
                    org.bukkit.entity.Vehicle vehicle = (org.bukkit.entity.Vehicle) this.getBukkitEntity();
                    org.bukkit.entity.Entity attacker = (damageSource.getEntity() == null) ? null : damageSource.getEntity().getBukkitEntity();

                    org.bukkit.event.vehicle.VehicleDamageEvent event = new org.bukkit.event.vehicle.VehicleDamageEvent(vehicle, attacker, amount);
                    if (!event.callEvent()) return false;
                    amount = (float) event.getDamage();
                    // CraftBukkit end
        """);
        source.replace("VehicleEntity/hurtServer(ServerLevel, DamageSource, float)/call discard", """
                            // CraftBukkit start
                            org.bukkit.event.vehicle.VehicleDestroyEvent destroyEvent = new org.bukkit.event.vehicle.VehicleDestroyEvent(vehicle, attacker);
                            if (!destroyEvent.callEvent()) {
                                this.setDamage(40.0F); // Maximize damage so this doesn't get triggered again right away
                                return true;
                            }
                            // CraftBukkit end
                            this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DEATH); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before VehicleEntity/hurtServer(ServerLevel, DamageSource, float)/use level", """
                        // CraftBukkit start
                        org.bukkit.event.vehicle.VehicleDestroyEvent destroyEvent = new org.bukkit.event.vehicle.VehicleDestroyEvent(vehicle, attacker);
                        if (!destroyEvent.callEvent()) {
                            this.setDamage(40.0F); // Maximize damage so this doesn't get triggered again right away
                            return true;
                        }
                        // CraftBukkit end
        """);
    }
}
