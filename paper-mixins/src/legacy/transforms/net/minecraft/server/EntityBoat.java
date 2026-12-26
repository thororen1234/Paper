package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityBoat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.entity.Vehicle;
        import org.bukkit.event.vehicle.VehicleDamageEvent;
        import org.bukkit.event.vehicle.VehicleDestroyEvent;
        import org.bukkit.event.vehicle.VehicleEntityCollisionEvent;
        import org.bukkit.event.vehicle.VehicleMoveEvent;
        // CraftBukkit end
        """);
        //? if >= 1.11.2 {
        source.insert("after EntityBoat/aI", """

            // CraftBukkit start
            // PAIL: Some of these haven't worked since a few updates, and since 1.9 they are less and less applicable.
            public double maxSpeed = 0.4D;
            public double occupiedDeceleration = 0.2D;
            public double unoccupiedDeceleration = -1;
            public boolean landBoats = false;
            // CraftBukkit end
        """);
        //?} else {
        /*source.insert("before EntityBoat/<init>(World)", """
            // CraftBukkit start
            // PAIL: Some of these haven't worked since a few updates, and since 1.9 they are less and less applicable.
            public double maxSpeed = 0.4D;
            public double occupiedDeceleration = 0.2D;
            public double unoccupiedDeceleration = -1;
            public boolean landBoats = false;
            // CraftBukkit end

        """);
        source.insert("tail EntityBoat/<init>(World, double, double, double)", """
                this.world.getServer().getPluginManager().callEvent(new org.bukkit.event.vehicle.VehicleCreateEvent((Vehicle) this.getBukkitEntity())); // CraftBukkit
        """);
        *///?}
        source.insert("before EntityBoat/damageEntity(DamageSource, float)/call d", """
                        // CraftBukkit start
                        Vehicle vehicle = (Vehicle) this.getBukkitEntity();
                        org.bukkit.entity.Entity attacker = (damagesource.getEntity() == null) ? null : damagesource.getEntity().getBukkitEntity();

                        VehicleDamageEvent event = new VehicleDamageEvent(vehicle, attacker, (double) f);
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return true;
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
        source.insert("after EntityBoat/collide(Entity)/less_than", """
                        // CraftBukkit start
                        VehicleEntityCollisionEvent event = new VehicleEntityCollisionEvent((Vehicle) this.getBukkitEntity(), entity.getBukkitEntity());
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.insert("after EntityBoat/collide(Entity)/less_than_equal", """
                    // CraftBukkit start
                    VehicleEntityCollisionEvent event = new VehicleEntityCollisionEvent((Vehicle) this.getBukkitEntity(), entity.getBukkitEntity());
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        //? if >= 1.12.2 {
        source.insert("before EntityBoat/B_()", """
            private Location lastLocation; // CraftBukkit
        """);
        source.replace("after EntityBoat/B_()/if [4/13]", "before EntityBoat/B_()/access lastX", "");
        source.insert("after EntityBoat/B_()/if [5/13]",
        //?} else if >= 1.11.2 {
        /*source.insert("before EntityBoat/A_()", """
            private Location lastLocation; // CraftBukkit
        """);
        source.replace("after EntityBoat/A_()/if [4/11]", "before EntityBoat/A_()/access locX", "");
        source.insert("after EntityBoat/A_()/if [5/11]",
        *///?} else {
        /*source.insert("before EntityBoat/m()", """
            private Location lastLocation; // CraftBukkit

        """);
        source.replace("after EntityBoat/m()/if [4/11]", "before EntityBoat/m()/access locX", "");
        source.insert("after EntityBoat/m()/if [5/11]",
        *///?}
            """

                // CraftBukkit start
                org.bukkit.Server server = this.world.getServer();
                org.bukkit.World bworld = this.world.getWorld();

                Location to = new Location(bworld, this.locX, this.locY, this.locZ, this.yaw, this.pitch);
                Vehicle vehicle = (Vehicle) this.getBukkitEntity();

                server.getPluginManager().callEvent(new org.bukkit.event.vehicle.VehicleUpdateEvent(vehicle));

                if (lastLocation != null && !lastLocation.equals(to)) {
                    VehicleMoveEvent event = new VehicleMoveEvent(vehicle, lastLocation, to);
                    server.getPluginManager().callEvent(event);
                }
                lastLocation = vehicle.getLocation();
                // CraftBukkit end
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
    }
}
