package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityMinecartAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Map", """

        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.entity.Vehicle;
        import org.bukkit.event.vehicle.VehicleDamageEvent;
        import org.bukkit.event.vehicle.VehicleDestroyEvent;
        import org.bukkit.event.vehicle.VehicleEntityCollisionEvent;
        import org.bukkit.util.Vector;
        // CraftBukkit end
        """);
        source.insert("after EntityMinecartAbstract/i", """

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
        source.insert("before EntityMinecartAbstract/damageEntity(DamageSource, float)/call k", """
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
        source.insert("after EntityMinecartAbstract/damageEntity(DamageSource, float)/greater_than", """
                            // CraftBukkit start
                            VehicleDestroyEvent destroyEvent = new VehicleDestroyEvent(vehicle, passenger);
                            this.world.getServer().getPluginManager().callEvent(destroyEvent);

                            if (destroyEvent.isCancelled()) {
                                this.setDamage(40); // Maximize damage so this doesn't get triggered again right away
                                return true;
                            }
                            // CraftBukkit end
        """);
        source.insert("head EntityMinecartAbstract/t_()", """
                // CraftBukkit start
                double prevX = this.locX;
                double prevY = this.locY;
                double prevZ = this.locZ;
                float prevYaw = this.yaw;
                float prevPitch = this.pitch;
                // CraftBukkit end
        \s\s\s\s\s\s\s\s
        """);
        source.replace("before EntityMinecartAbstract/t_()/call getAllowNether", "before EntityMinecartAbstract/t_()/postfix_increment", """
                        if (true || minecraftserver.getAllowNether()) { // CraftBukkit - multi-world should still allow teleport even if default vanilla nether disabled
        """);
        source.insert("before EntityMinecartAbstract/t_()/iterator", """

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
        source.replace("head EntityMinecartAbstract/m()", "tail EntityMinecartAbstract/m()", """
                return this.maxSpeed; // CraftBukkit
        """);
        source.replace("head EntityMinecartAbstract/n()/block [2/3]", "tail EntityMinecartAbstract/n()/block [2/3]", """
                    // CraftBukkit start - replace magic numbers with our variables
                    this.motX *= this.derailedX;
                    this.motY *= this.derailedY;
                    this.motZ *= this.derailedZ;
                    // CraftBukkit end
        """);
        source.replace("after EntityMinecartAbstract/n()/logical_complement", "tail EntityMinecartAbstract/n()/block [3/3]", """
                    // CraftBukkit start - replace magic numbers with our variables
                    this.motX *= this.flyingX;
                    this.motY *= this.flyingY;
                    this.motZ *= this.flyingZ;
                    // CraftBukkit end
        """);
        source.replace("head EntityMinecartAbstract/o()", "after EntityMinecartAbstract/o()/not_equal_to", """
                if (this.passenger != null || !this.slowWhenEmpty) { // CraftBukkit - add !this.slowWhenEmpty
        """);
        source.insert("before EntityMinecartAbstract/collide(Entity)/null_literal", """
                            // CraftBukkit start
                            Vehicle vehicle = (Vehicle) this.getBukkitEntity();
                            org.bukkit.entity.Entity hitEntity = (entity == null) ? null : entity.getBukkitEntity();

                            VehicleEntityCollisionEvent collisionEvent = new VehicleEntityCollisionEvent(vehicle, hitEntity);
                            this.world.getServer().getPluginManager().callEvent(collisionEvent);

                            if (collisionEvent.isCancelled()) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.replace("before EntityMinecartAbstract/collide(Entity)/greater_than_equal", "before EntityMinecartAbstract/collide(Entity)/call sqrt", """
                            // CraftBukkit - collision
                            if (d2 >= 9.999999747378752E-5D && !collisionEvent.isCollisionCancelled()) {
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
