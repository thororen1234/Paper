package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityMinecartAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.entity.Vehicle;
        import org.bukkit.event.vehicle.VehicleDamageEvent;
        import org.bukkit.event.vehicle.VehicleDestroyEvent;
        import org.bukkit.event.vehicle.VehicleEntityCollisionEvent;
        import org.bukkit.util.Vector;
        // CraftBukkit end
        """);
        source.insert("after EntityMinecartAbstract/az", """

            // CraftBukkit start
            public boolean slowWhenEmpty = true;
            private double derailedX = 0.5;
            private double derailedY = 0.5;
            private double derailedZ = 0.5;
            private double flyingX = 0.95;
            private double flyingY = 0.95;
            private double flyingZ = 0.95;
            public double maxSpeed = 0.4D;
            // CraftBukkit end
        """);
        source.insert("tail EntityMinecartAbstract/<init>(World, double, double, double)", """

                this.world.getServer().getPluginManager().callEvent(new org.bukkit.event.vehicle.VehicleCreateEvent((Vehicle) this.getBukkitEntity())); // CraftBukkit
        """);
        source.insert("before EntityMinecartAbstract/damageEntity(DamageSource, float)/call e", """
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
        source.insert("before EntityMinecartAbstract/damageEntity(DamageSource, float)/call az", """
                            // CraftBukkit start
                            VehicleDestroyEvent destroyEvent = new VehicleDestroyEvent(vehicle, passenger);
                            this.world.getServer().getPluginManager().callEvent(destroyEvent);

                            if (destroyEvent.isCancelled()) {
                                this.setDamage(40); // Maximize damage so this doesn't get triggered again right away
                                return true;
                            }
                            // CraftBukkit end
        """);
        source.replace("before EntityMinecartAbstract/a(DamageSource)/not_equal_to", "before EntityMinecartAbstract/a(DamageSource)/call c", """
                    if (this.hasCustomName()) { // Paper - Only set item name if custom name is set. Workaround for MC-68446
        """);
        source.insert("head EntityMinecartAbstract/m()", """
                // CraftBukkit start
                double prevX = this.locX;
                double prevY = this.locY;
                double prevZ = this.locZ;
                float prevYaw = this.yaw;
                float prevPitch = this.pitch;
                // CraftBukkit end

        """);
        source.insert("before EntityMinecartAbstract/m()/if [3/24]", """
                // Paper start - Configurable nether ceiling damage
                // Extracted to own function
                /*
        """);
        source.insert("after EntityMinecartAbstract/m()/if [3/24]", """
                */
                this.checkAndDoHeightDamage();
                // Paper end
        """);
        source.replace("before EntityMinecartAbstract/m()/call getAllowNether", "before EntityMinecartAbstract/m()/postfix_increment", """
                        if (true || minecraftserver.getAllowNether()) { // CraftBukkit - multi-world should still allow teleport even if default vanilla nether disabled
        """);
        source.insert("before EntityMinecartAbstract/m()/call v", """
                    // CraftBukkit start
                    org.bukkit.World bworld = this.world.getWorld();
                    Location from = new Location(bworld, prevX, prevY, prevZ, prevYaw, prevPitch);
                    Location to = new Location(bworld, this.locX, this.locY, this.locZ, this.yaw, this.pitch);
                    Vehicle vehicle = (Vehicle) this.getBukkitEntity();

                    this.world.getServer().getPluginManager().callEvent(new org.bukkit.event.vehicle.VehicleUpdateEvent(vehicle));

                    if (!from.equals(to)) {
                        this.world.getServer().getPluginManager().callEvent(new org.bukkit.event.vehicle.VehicleMoveEvent(vehicle, from, to));
                    }
                    // CraftBukkit end
        """);
        source.insert("after EntityMinecartAbstract/m()/call isVehicle", """
                                    // CraftBukkit start
                                    VehicleEntityCollisionEvent collisionEvent = new VehicleEntityCollisionEvent(vehicle, entity.getBukkitEntity());
                                    this.world.getServer().getPluginManager().callEvent(collisionEvent);

                                    if (collisionEvent.isCancelled()) {
                                        continue;
                                    }
                                    // CraftBukkit end
        """);
        source.insert("head EntityMinecartAbstract/m()/block [31/34]", """
                                    // CraftBukkit start
                                    VehicleEntityCollisionEvent collisionEvent = new VehicleEntityCollisionEvent(vehicle, entity.getBukkitEntity());
                                    this.world.getServer().getPluginManager().callEvent(collisionEvent);

                                    if (collisionEvent.isCancelled()) {
                                        continue;
                                    }
                                    // CraftBukkit end
        """);
        source.insert("after EntityMinecartAbstract/m()/call w", """
                                // CraftBukkit start
                                VehicleEntityCollisionEvent collisionEvent = new VehicleEntityCollisionEvent(vehicle, entity1.getBukkitEntity());
                                this.world.getServer().getPluginManager().callEvent(collisionEvent);

                                if (collisionEvent.isCancelled()) {
                                    continue;
                                }
                                // CraftBukkit end
        """);
        source.replace("head EntityMinecartAbstract/o()", "tail EntityMinecartAbstract/o()", """
                return this.maxSpeed; // CraftBukkit
        """);
        source.replace("head EntityMinecartAbstract/q()/block [2/3]", "tail EntityMinecartAbstract/q()/block [2/3]", """
                    // CraftBukkit start - replace magic numbers with our variables
                    this.motX *= this.derailedX;
                    this.motY *= this.derailedY;
                    this.motZ *= this.derailedZ;
                    // CraftBukkit end
        """);
        source.replace("after EntityMinecartAbstract/q()/logical_complement", "tail EntityMinecartAbstract/q()/block [3/3]", """
                    // CraftBukkit start - replace magic numbers with our variables
                    this.motX *= this.flyingX;
                    this.motY *= this.flyingY;
                    this.motZ *= this.flyingZ;
                    // CraftBukkit end
        """);
        source.replace("head EntityMinecartAbstract/r()", "after EntityMinecartAbstract/r()/parenthesized", """
                if (this.isVehicle() || !this.slowWhenEmpty) { // CraftBukkit - add !this.slowWhenEmpty
        """);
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
}
