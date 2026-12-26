package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityBoat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access SoundEffect", """
        import net.minecraft.server.level.EntityPlayer;
        """);
        source.insert("before EntityBoat", """
        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.entity.Vehicle;
        import org.bukkit.event.vehicle.VehicleDamageEvent;
        import org.bukkit.event.vehicle.VehicleDestroyEvent;
        import org.bukkit.event.vehicle.VehicleEntityCollisionEvent;
        import org.bukkit.event.vehicle.VehicleMoveEvent;
        // CraftBukkit end

        """);
        source.insert("after EntityBoat/aE", """

            // CraftBukkit start
            // PAIL: Some of these haven't worked since a few updates, and since 1.9 they are less and less applicable.
            public double maxSpeed = 0.4D;
            public double occupiedDeceleration = 0.2D;
            public double unoccupiedDeceleration = -1;
            public boolean landBoats = false;
            // CraftBukkit end
        """);
        source.replace("head EntityBoat/isCollidable()", "head EntityBoat/isCollidable()/block", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper
        """);
        source.insert("before EntityBoat/damageEntity(DamageSource, float)/call c", """
                    // CraftBukkit start
                    Vehicle vehicle = (Vehicle) this.getBukkitEntity();
                    org.bukkit.entity.Entity attacker = (damagesource.getEntity() == null) ? null : damagesource.getEntity().getBukkitEntity();

                    VehicleDamageEvent event = new VehicleDamageEvent(vehicle, attacker, (double) f);
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return false;
                    }
                    // f = event.getDamage(); // TODO Why don't we do this?
                    // CraftBukkit end

        """);
        source.insert("after EntityBoat/damageEntity(DamageSource, float)/greater_than", """
                        // CraftBukkit start
                        VehicleDestroyEvent destroyEvent = new VehicleDestroyEvent(vehicle, attacker);
                        this.world.getServer().getPluginManager().callEvent(destroyEvent);

                        if (destroyEvent.isCancelled()) {
                            this.setDamage(40F); // Maximize damage so this doesn't get triggered again right away
                            return true;
                        }
                        // CraftBukkit end
        """);
        source.insert("after EntityBoat/collide(Entity)/entity", """
                if (!this.world.paperConfig.allowVehicleCollisions && this.world.paperConfig.onlyPlayersCollide && !(entity instanceof EntityPlayer)) return; // Paper
        """);
        source.insert("after EntityBoat/collide(Entity)/less_than", """
                        // CraftBukkit start
                        if (!this.isSameVehicle(entity)) {
                            VehicleEntityCollisionEvent event = new VehicleEntityCollisionEvent((Vehicle) this.getBukkitEntity(), entity.getBukkitEntity());
                            this.world.getServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                return;
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("after EntityBoat/collide(Entity)/less_than_equal", """
                    // CraftBukkit start
                    if (!this.isSameVehicle(entity)) {
                        VehicleEntityCollisionEvent event = new VehicleEntityCollisionEvent((Vehicle) this.getBukkitEntity(), entity.getBukkitEntity());
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return;
                        }
                    }
                    // CraftBukkit end
        """);
        source.insert("before EntityBoat/g()", """
            public final Item getBoatItem() { return this.g(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityBoat/tick()", """
            private Location lastLocation; // CraftBukkit
        """);
        source.replace("after EntityBoat/tick()/call cs", "after EntityBoat/tick()/conditional_or", """
                    if (this.passengers.isEmpty() || !(this.passengers.get(0) instanceof EntityHuman)) { // Paper - do not copy list
        """);
        source.insert("after EntityBoat/tick()/if [5/13]", """

                // CraftBukkit start
                org.bukkit.Server server = this.world.getServer();
                org.bukkit.World bworld = this.world.getWorld();

                Location to = new Location(bworld, this.locX(), this.locY(), this.locZ(), this.yaw, this.pitch);
                Vehicle vehicle = (Vehicle) this.getBukkitEntity();

                server.getPluginManager().callEvent(new org.bukkit.event.vehicle.VehicleUpdateEvent(vehicle));

                if (lastLocation != null && !lastLocation.equals(to)) {
                    VehicleMoveEvent event = new VehicleMoveEvent(vehicle, lastLocation, to);
                    server.getPluginManager().callEvent(event);
                }
                lastLocation = vehicle.getLocation();
                // CraftBukkit end
        """);
        source.replace("after EntityBoat/tick()/call w", "after EntityBoat/tick()/call getWidth", """
                            if (flag && this.passengers.size() < 2 && !entity.isPassenger() && entity.getWidth() < this.getWidth() && entity instanceof EntityLiving && !(entity instanceof EntityWaterAnimal) && !(entity instanceof EntityHuman)) { // Paper - do not copy passenger list
        """);
        source.replace("before EntityBoat/k(Entity)/if [2/5]", "after EntityBoat/k(Entity)/i", """
                    if (this.passengers.size() > 1) { // Paper - do not copy list
                        int i = this.passengers.indexOf(entity); // Paper - do not copy list
        """);
        source.replace("after EntityBoat/k(Entity)/call a", "before EntityBoat/k(Entity)/j", """
                    if (entity instanceof EntityAnimal && this.passengers.size() > 1) { // Paper - do not copy list
        """);
        source.insert("before EntityBoat/a(double, boolean, IBlockData, BlockPosition)/call die", """
                            // CraftBukkit start
                            Vehicle vehicle = (Vehicle) this.getBukkitEntity();
                            VehicleDestroyEvent destroyEvent = new VehicleDestroyEvent(vehicle, null);
                            this.world.getServer().getPluginManager().callEvent(destroyEvent);
                            if (!destroyEvent.isCancelled()) {
        """);
        source.insert("after EntityBoat/a(double, boolean, IBlockData, BlockPosition)/if [5/7]", """
                            } // CraftBukkit end
        """);
        source.replace("head EntityBoat/q(Entity)/block", "tail EntityBoat/q(Entity)", """
                return this.passengers.size() < 2 && !this.a((Tag) TagsFluid.WATER); // Paper - do not copy list
        """);
        source.replace("head EntityBoat/getRidingPassenger()/block", "after EntityBoat/getRidingPassenger()/list", """
                List<Entity> list = this.passengers; // Paper - do not copy list
        """);
    }
}
