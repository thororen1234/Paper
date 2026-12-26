package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle.minecart;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractMinecart implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("after AbstractMinecart/call newEnumMap", """
                // CraftBukkit start
                public boolean slowWhenEmpty = true;
                private double derailedX = 0.5;
                private double derailedY = 0.5;
                private double derailedZ = 0.5;
                private double flyingX = this.getAirDrag();
                private double flyingY = this.getAirDrag();
                private double flyingZ = this.getAirDrag();
                public @Nullable Double maxSpeed;
                public net.kyori.adventure.util.TriState frictionState = net.kyori.adventure.util.TriState.NOT_SET; // Paper - Friction API
                // CraftBukkit end
            """);
        } else {
            source.insert("after AbstractMinecart/EXITS", """
                // CraftBukkit start
                public boolean slowWhenEmpty = true;
                private double derailedX = 0.5;
                private double derailedY = 0.5;
                private double derailedZ = 0.5;
                private double flyingX = this.getAirDrag();
                private double flyingY = this.getAirDrag();
                private double flyingZ = this.getAirDrag();
                public @Nullable Double maxSpeed;
                public net.kyori.adventure.util.TriState frictionState = net.kyori.adventure.util.TriState.NOT_SET; // Paper - Friction API
                // CraftBukkit end
            """);
            source.insert("after AbstractMinecart/createMinecart(Level, double, double, double, EntitySpawnReason, ItemStack, Player)/if [1/3]", """
                // Paper start - minecart spawning API
                    return createMinecart(level, x, y, z, reason, itemStack, player, type);
                }
                public static @Nullable AbstractMinecart createMinecart(
                    final Level level,
                    final double x,
                    final double y,
                    final double z,
                    final EntitySpawnReason reason,
                    final ItemStack itemStack,
                    final @Nullable Player player,
                    final EntityType<?> type
                ) {
                // Paper end - minecart spawning API
            """);
        }
        source.replace("AbstractMinecart/canCollideWith(Entity)/call canVehicleCollide", """
                // Paper start - fix VehicleEntityCollisionEvent not called when colliding with player
                boolean collides = AbstractBoat.canVehicleCollide(this, entity);
                if (!collides) {
                    return false;
                }

                org.bukkit.event.vehicle.VehicleEntityCollisionEvent collisionEvent = new org.bukkit.event.vehicle.VehicleEntityCollisionEvent((org.bukkit.entity.Vehicle) this.getBukkitEntity(), entity.getBukkitEntity());
                return collisionEvent.callEvent();
                // Paper end - fix VehicleEntityCollisionEvent not called when colliding with player
        """);
        source.replace("AbstractMinecart/isPushable()/primitive_type", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper - Climbing should not bypass cramming gamerule
        """);
        source.insert("after AbstractMinecart/tick()/modifiers", """
                // CraftBukkit start
                double prevX = this.getX();
                double prevY = this.getY();
                double prevZ = this.getZ();
                float prevYaw = this.getYRot();
                float prevPitch = this.getXRot();
                // CraftBukkit end

        """);
        source.replace("AbstractMinecart/tick()/call handlePortal", "        // this.handlePortal(); // CraftBukkit - handled in postTick\n");
        source.insert("before AbstractMinecart/tick()/call updateFluidInteraction", """
                // CraftBukkit start
                org.bukkit.World bworld = this.level().getWorld();
                org.bukkit.Location from = new org.bukkit.Location(bworld, prevX, prevY, prevZ, prevYaw, prevPitch);
                org.bukkit.Location to = org.bukkit.craftbukkit.util.CraftLocation.toBukkit(this.position(), this.level(), this.getYRot(), this.getXRot());
                org.bukkit.entity.Vehicle vehicle = (org.bukkit.entity.Vehicle) this.getBukkitEntity();

                new org.bukkit.event.vehicle.VehicleUpdateEvent(vehicle).callEvent();

                if (!from.equals(to)) {
                    new org.bukkit.event.vehicle.VehicleMoveEvent(vehicle, from, to).callEvent();
                }
                // CraftBukkit end
        """);
        source.replace("AbstractMinecart/comeOffTrack(ServerLevel)/double_literal", """
                    // CraftBukkit start - replace magic numbers with our variables
                    this.setDeltaMovement(new Vec3(this.getDeltaMovement().x * this.derailedX, this.getDeltaMovement().y * this.derailedY, this.getDeltaMovement().z * this.derailedZ));
                    // CraftBukkit end
        """);
        source.replace("AbstractMinecart/comeOffTrack(ServerLevel)/call getAirDrag", """
                    // CraftBukkit start - replace magic numbers with our variables
                    this.setDeltaMovement(new Vec3(this.getDeltaMovement().x * this.flyingX, this.getDeltaMovement().y * this.flyingY, this.getDeltaMovement().z * this.flyingZ));
                    // CraftBukkit end
        """);
        source.insert("after AbstractMinecart/readAdditionalSaveData(ValueInput)/access firstTick", """
                // Paper start - Friction API
                input.getString("Paper.FrictionState").ifPresent(frictionState -> {
                    try {
                        this.frictionState = net.kyori.adventure.util.TriState.valueOf(frictionState);
                    } catch (Exception ignored) {
                        com.mojang.logging.LogUtils.getLogger().error("Unknown friction state {} for {}", frictionState, this);
                    }
                });
                // Paper end - Friction API
        """);
        source.insert("after AbstractMinecart/addAdditionalSaveData(ValueOutput)/access firstTick", """
                // Paper start - Friction API
                if (this.frictionState != net.kyori.adventure.util.TriState.NOT_SET) {
                    output.putString("Paper.FrictionState", this.frictionState.toString());
                }
                // Paper end - Friction API
        """);
        source.insert("before AbstractMinecart/push(Entity)/call hasPassenger", """
                        if (!this.level().paperConfig().collisions.allowVehicleCollisions && this.level().paperConfig().collisions.onlyPlayersCollide && !(entity instanceof Player)) return; // Paper - Collision option for requiring a player participant
        """);
        source.insert("before AbstractMinecart/push(Entity)/call getX", """
                            // Paper start - Collision Events
                            if (io.papermc.paper.event.entity.EntityCollideWithEntityEvent.getHandlerList().getRegisteredListeners().length != 0 &&
                                    !new io.papermc.paper.event.entity.EntityCollideWithEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity()).callEvent()) return;

                            org.bukkit.event.vehicle.VehicleEntityCollisionEvent collisionEvent = new org.bukkit.event.vehicle.VehicleEntityCollisionEvent(
                                (org.bukkit.entity.Vehicle) this.getBukkitEntity(),
                                entity.getBukkitEntity()
                            );
                            if (!collisionEvent.callEvent()) return;
                            // Paper end - Collision Events
        """);
        source.insert("after AbstractMinecart/isFurnace()", """

            // CraftBukkit start - Methods for getting and setting flying and derailed velocity modifiers
            public org.bukkit.util.Vector getFlyingVelocityMod() {
                return new org.bukkit.util.Vector(this.flyingX, this.flyingY, this.flyingZ);
            }

            public void setFlyingVelocityMod(org.bukkit.util.Vector flying) {
                this.flyingX = flying.getX();
                this.flyingY = flying.getY();
                this.flyingZ = flying.getZ();
            }

            public org.bukkit.util.Vector getDerailedVelocityMod() {
                return new org.bukkit.util.Vector(this.derailedX, this.derailedY, this.derailedZ);
            }

            public void setDerailedVelocityMod(org.bukkit.util.Vector derailed) {
                this.derailedX = derailed.getX();
                this.derailedY = derailed.getY();
                this.derailedZ = derailed.getZ();
            }
            // CraftBukkit end
        """);
    }
}
