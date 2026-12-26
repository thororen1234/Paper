package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityBoat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.entity.Vehicle;
        import org.bukkit.event.vehicle.VehicleDamageEvent;
        import org.bukkit.event.vehicle.VehicleDestroyEvent;
        import org.bukkit.event.vehicle.VehicleEntityCollisionEvent;
        import org.bukkit.event.vehicle.VehicleMoveEvent;
        // CraftBukkit end
        """);
        source.insert("after EntityBoat/h", """

            // CraftBukkit start
            public double maxSpeed = 0.4D;
            public double occupiedDeceleration = 0.2D;
            public double unoccupiedDeceleration = -1;
            public boolean landBoats = false;

            @Override
            public void collide(Entity entity) {
                org.bukkit.entity.Entity hitEntity = (entity == null) ? null : entity.getBukkitEntity();

                VehicleEntityCollisionEvent event = new VehicleEntityCollisionEvent((Vehicle) this.getBukkitEntity(), hitEntity);
                this.world.getServer().getPluginManager().callEvent(event);

                if (event.isCancelled()) {
                    return;
                }

                super.collide(entity);
            }
            // CraftBukkit end
        """);
        source.insert("tail EntityBoat/<init>(World, double, double, double)", """

                this.world.getServer().getPluginManager().callEvent(new org.bukkit.event.vehicle.VehicleCreateEvent((Vehicle) this.getBukkitEntity())); // CraftBukkit
        """);
        source.insert("before EntityBoat/damageEntity(DamageSource, float)/call b", """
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
        source.insert("head EntityBoat/t_()", """
                // CraftBukkit start
                double prevX = this.locX;
                double prevY = this.locY;
                double prevZ = this.locZ;
                float prevYaw = this.yaw;
                float prevPitch = this.pitch;
                // CraftBukkit end
        """);
        source.insert("after EntityBoat/t_()/if [11/27]", """
                    // CraftBukkit start - Support unoccupied deceleration
                    else if (unoccupiedDeceleration >= 0) {
                        this.motX *= unoccupiedDeceleration;
                        this.motZ *= unoccupiedDeceleration;
                        // Kill lingering speed
                        if (motX <= 0.00001) {
                            motX = 0;
                        }
                        if (motZ <= 0.00001) {
                            motZ = 0;
                        }
                    }
                    // CraftBukkit end
        """);
        source.insert("after EntityBoat/t_()/access SNOW_LAYER", """
                                // CraftBukkit start
                                if (CraftEventFactory.callEntityChangeBlockEvent(this, l, j1, j, Blocks.AIR, 0).isCancelled()) {
                                    continue;
                                }
                                // CraftBukkit end
        """);
        source.insert("after EntityBoat/t_()/access WATERLILY", """
                                // CraftBukkit start
                                if (CraftEventFactory.callEntityChangeBlockEvent(this, l, j1, j, Blocks.AIR, 0).isCancelled()) {
                                    continue;
                                }
                                // CraftBukkit end
        """);
        source.replace("before EntityBoat/t_()/if [18/28]", "head EntityBoat/t_()/block [28/42]", """
                    if (this.onGround && !this.landBoats) { // CraftBukkit
        """);
        source.insert("before EntityBoat/t_()/call die", """
                            // CraftBukkit start
                            Vehicle vehicle = (Vehicle) this.getBukkitEntity();
                            VehicleDestroyEvent destroyEvent = new VehicleDestroyEvent(vehicle, null);
                            this.world.getServer().getPluginManager().callEvent(destroyEvent);
                            if (!destroyEvent.isCancelled()) {
        """);
        source.replace("after EntityBoat/t_()/string_literal", "tail EntityBoat/t_()/block [31/42]", """
                                breakNaturally(); // PaperSpigot
        """);
        source.insert("after EntityBoat/t_()/if [20/27]", """
                            } // CraftBukkit end
        """);
        source.insert("before EntityBoat/t_()/if [25/28]", """

                    // CraftBukkit start
                    org.bukkit.Server server = this.world.getServer();
                    org.bukkit.World bworld = this.world.getWorld();

                    Location from = new Location(bworld, prevX, prevY, prevZ, prevYaw, prevPitch);
                    Location to = new Location(bworld, this.locX, this.locY, this.locZ, this.yaw, this.pitch);
                    Vehicle vehicle = (Vehicle) this.getBukkitEntity();

                    server.getPluginManager().callEvent(new org.bukkit.event.vehicle.VehicleUpdateEvent(vehicle));

                    if (!from.equals(to)) {
                        VehicleMoveEvent event = new VehicleMoveEvent(vehicle, from, to);
                        server.getPluginManager().callEvent(event);
                    }
                    // CraftBukkit end
        """);
        source.insert("head EntityBoat/t_()/block [42/42]", """
                            this.passenger.vehicle = null; // CraftBukkit
        """);
        source.insert("before EntityBoat/a(double, boolean, Block, BlockPosition)/call die", """
                            // CraftBukkit start
                            Vehicle vehicle = (Vehicle) this.getBukkitEntity();
                            VehicleDestroyEvent destroyEvent = new VehicleDestroyEvent(vehicle, null);
                            this.world.getServer().getPluginManager().callEvent(destroyEvent);
                            if (!destroyEvent.isCancelled()) {
        """);
        source.replace("before EntityBoat/a(double, boolean, Block, BlockPosition)/i", "tail EntityBoat/a(double, boolean, Block, BlockPosition)/block [5/8]", """
                                breakNaturally(); // PaperSpigot
        """);
        source.insert("after EntityBoat/a(double, boolean, Block, BlockPosition)/if [4/5]", """
                            } // CraftBukkit end
        """);
        source.insert("tail EntityBoat", """

            /**
             * PaperSpigot - Handles boat drops depending on the user's config setting
             */
            public void breakNaturally() {
                if (this.world.paperSpigotConfig.boatsDropBoats) {
                    this.a(Items.BOAT, 1, 0.0F);
                } else {
                    for (int k = 0; k < 3; ++k) {
                        this.a(Item.getItemOf(Blocks.PLANKS), 1, 0.0F);
                    }

                    for (int k = 0; k < 2; ++k) {
                        this.a(Items.STICK, 1, 0.0F);
                    }
                }
            }
        """);
    }
}
