package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class EntityMinecartAbstractEdits {

    private EntityMinecartAbstractEdits() {
    }

    public static void addVelocityModifiers(final Source source) {
        source.insert("tail EntityMinecartAbstract", """

            // CraftBukkit start - Methods for getting and setting flying and derailed velocity modifiers
            public Vector getFlyingVelocityMod() {
                return new Vector(flyingX, flyingY, flyingZ);
            }

            public void setFlyingVelocityMod(Vector flying) {
                flyingX = flying.getX();
                flyingY = flying.getY();
                flyingZ = flying.getZ();
            }

            public Vector getDerailedVelocityMod() {
                return new Vector(derailedX, derailedY, derailedZ);
            }

            public void setDerailedVelocityMod(Vector derailed) {
                derailedX = derailed.getX();
                derailedY = derailed.getY();
                derailedZ = derailed.getZ();
            }
            // CraftBukkit end
        """);
    }

    public static void fireDamageEvent(final Source source, final String location) {
        source.insert(location, """
                        // CraftBukkit start - fire VehicleDamageEvent
                        Vehicle vehicle = (Vehicle) this.getBukkitEntity();
                        org.bukkit.entity.Entity passenger = (damagesource.getEntity() == null) ? null : damagesource.getEntity().getBukkitEntity();

                        VehicleDamageEvent event = new VehicleDamageEvent(vehicle, passenger, f);
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return true;
                        }

                        f = (float) event.getDamage();
                        // CraftBukkit end
        """);
    }

    public static void fireDestroyEvent(final Source source, final String location) {
        source.insert(location, """
                            // CraftBukkit start
                            VehicleDestroyEvent destroyEvent = new VehicleDestroyEvent(vehicle, passenger);
                            this.world.getServer().getPluginManager().callEvent(destroyEvent);

                            if (destroyEvent.isCancelled()) {
                                this.setDamage(40); // Maximize damage so this doesn't get triggered again right away
                                return true;
                            }
                            // CraftBukkit end
        """);
    }

    public static void fireVehicleCollisionEvent(final Source source, final String location) {
        source.insert(location, """
                                    // CraftBukkit start
                                    VehicleEntityCollisionEvent collisionEvent = new VehicleEntityCollisionEvent(vehicle, entity.getBukkitEntity());
                                    this.world.getServer().getPluginManager().callEvent(collisionEvent);

                                    if (collisionEvent.isCancelled()) {
                                        continue;
                                    }
                                    // CraftBukkit end
        """);
    }
}
