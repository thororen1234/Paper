package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityMinecartAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Tag", """
        import net.minecraft.server.level.EntityPlayer;
        """);
        source.insert("before EntityMinecartAbstract", """
        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.entity.Vehicle;
        import org.bukkit.event.vehicle.VehicleDamageEvent;
        import org.bukkit.event.vehicle.VehicleDestroyEvent;
        import org.bukkit.event.vehicle.VehicleEntityCollisionEvent;
        import org.bukkit.util.Vector;
        // CraftBukkit end

        """);
        source.replace("after EntityMinecartAbstract/ah", "head EntityMinecartAbstract/block", """
            private static final Map<BlockPropertyTrackPosition, Pair<BaseBlockPosition, BaseBlockPosition>> ai = (Map) SystemUtils.a(Maps.newEnumMap(BlockPropertyTrackPosition.class), (enummap) -> { // CraftBukkit - decompile error
        """);
        source.insert("after EntityMinecartAbstract/ao", """

            // CraftBukkit start
            public boolean slowWhenEmpty = true;
            private double derailedX = 0.5;
            private double derailedY = 0.5;
            private double derailedZ = 0.5;
            private double flyingX = 0.949999988079071D; // Paper - restore vanilla precision
            private double flyingY = 0.949999988079071D; // Paper - restore vanilla precision
            private double flyingZ = 0.949999988079071D; // Paper - restore vanilla precision
            public double maxSpeed = 0.4D;
            // CraftBukkit end
        """);
        source.replace("head EntityMinecartAbstract/isCollidable()", "head EntityMinecartAbstract/isCollidable()/block", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper
        """);
        source.insert("before EntityMinecartAbstract/damageEntity(DamageSource, float)/call d", """
                        // CraftBukkit start - fire VehicleDamageEvent
                        Vehicle vehicle = (Vehicle) this.getBukkitEntity();
                        org.bukkit.entity.Entity passenger = (damagesource.getEntity() == null) ? null : damagesource.getEntity().getBukkitEntity();

                        VehicleDamageEvent event = new VehicleDamageEvent(vehicle, passenger, f);
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return false;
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
        source.insert("after EntityMinecartAbstract/tick()/modifiers", """
                // CraftBukkit start
                double prevX = this.locX();
                double prevY = this.locY();
                double prevZ = this.locZ();
                float prevYaw = this.yaw;
                float prevPitch = this.pitch;
                // CraftBukkit end

        """);
        source.insert("before EntityMinecartAbstract/tick()/if [3/17]", """
                // Paper start - Configurable nether ceiling damage
                // Extracted to own function
                /*
        """);
        source.insert("after EntityMinecartAbstract/tick()/if [3/17]", """
                */
                this.performVoidDamage();
                // Paper end
        """);
        source.replace("EntityMinecartAbstract/tick()/call doPortalTick", """
                // this.doPortalTick(); // CraftBukkit - handled in postTick
        """);
        source.insert("before EntityMinecartAbstract/tick()/equal_to", """
                    // CraftBukkit start
                    org.bukkit.World bworld = this.world.getWorld();
                    Location from = new Location(bworld, prevX, prevY, prevZ, prevYaw, prevPitch);
                    Location to = new Location(bworld, this.locX(), this.locY(), this.locZ(), this.yaw, this.pitch);
                    Vehicle vehicle = (Vehicle) this.getBukkitEntity();

                    this.world.getServer().getPluginManager().callEvent(new org.bukkit.event.vehicle.VehicleUpdateEvent(vehicle));

                    if (!from.equals(to)) {
                        this.world.getServer().getPluginManager().callEvent(new org.bukkit.event.vehicle.VehicleMoveEvent(vehicle, from, to));
                    }
                    // CraftBukkit end
        """);
        source.insert("after EntityMinecartAbstract/tick()/call isVehicle", """
                                    // CraftBukkit start
                                    VehicleEntityCollisionEvent collisionEvent = new VehicleEntityCollisionEvent(vehicle, entity.getBukkitEntity());
                                    this.world.getServer().getPluginManager().callEvent(collisionEvent);

                                    if (collisionEvent.isCancelled()) {
                                        continue;
                                    }
                                    // CraftBukkit end
        """);
        source.insert("head EntityMinecartAbstract/tick()/block [21/25]", """
                                    // CraftBukkit start
                                    if (!this.isSameVehicle(entity)) {
                                        VehicleEntityCollisionEvent collisionEvent = new VehicleEntityCollisionEvent(vehicle, entity.getBukkitEntity());
                                        this.world.getServer().getPluginManager().callEvent(collisionEvent);

                                        if (collisionEvent.isCancelled()) {
                                            continue;
                                        }
                                    }
                                    // CraftBukkit end
        """);
        source.insert("after EntityMinecartAbstract/tick()/call w", """
                                // CraftBukkit start
                                VehicleEntityCollisionEvent collisionEvent = new VehicleEntityCollisionEvent(vehicle, entity1.getBukkitEntity());
                                this.world.getServer().getPluginManager().callEvent(collisionEvent);

                                if (collisionEvent.isCancelled()) {
                                    continue;
                                }
                                // CraftBukkit end
        """);
        source.replace("head EntityMinecartAbstract/getMaxSpeed()", "tail EntityMinecartAbstract/getMaxSpeed()", """
                return this.maxSpeed; // CraftBukkit
        """);
        source.replace("head EntityMinecartAbstract/h()/block [2/3]", "tail EntityMinecartAbstract/h()/block [2/3]", """
                    // CraftBukkit start - replace magic numbers with our variables
                    this.setMot(new Vec3D(this.getMot().x * this.derailedX, this.getMot().y * this.derailedY, this.getMot().z * this.derailedZ));
                    // CraftBukkit end
        """);
        source.replace("after EntityMinecartAbstract/h()/logical_complement", "tail EntityMinecartAbstract/h()/block [3/3]", """
                    // CraftBukkit start - replace magic numbers with our variables
                    this.setMot(new Vec3D(this.getMot().x * this.flyingX, this.getMot().y * this.flyingY, this.getMot().z * this.flyingZ));
                    // CraftBukkit end
        """);
        source.replace("EntityMinecartAbstract/c(BlockPosition, IBlockData)/entity", """
                Entity entity = this.passengers.isEmpty() ? null : (Entity) this.passengers.get(0); // Paper - do not copy list
        """);
        source.replace("head EntityMinecartAbstract/decelerate()", "after EntityMinecartAbstract/decelerate()/d0", """
                double d0 = this.isVehicle() || !this.slowWhenEmpty ? 0.997D : 0.96D; // CraftBukkit - add !this.slowWhenEmpty
        """);
        source.insert("before EntityMinecartAbstract/collide(Entity)/call w", """
                        if (!this.world.paperConfig.allowVehicleCollisions && this.world.paperConfig.onlyPlayersCollide && !(entity instanceof EntityPlayer)) return; // Paper
        """);
        source.insert("before EntityMinecartAbstract/collide(Entity)/d0", """
                            // CraftBukkit start
                            VehicleEntityCollisionEvent collisionEvent = new VehicleEntityCollisionEvent((Vehicle) this.getBukkitEntity(), entity.getBukkitEntity());
                            this.world.getServer().getPluginManager().callEvent(collisionEvent);

                            if (collisionEvent.isCancelled()) {
                                return;
                            }
                            // CraftBukkit end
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
