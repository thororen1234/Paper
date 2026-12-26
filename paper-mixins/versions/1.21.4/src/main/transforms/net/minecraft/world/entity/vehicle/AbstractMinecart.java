package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractMinecart implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AbstractMinecart/EXITS", """
            // CraftBukkit start
            public boolean slowWhenEmpty = true;
            private double derailedX = 0.5;
            private double derailedY = 0.5;
            private double derailedZ = 0.5;
            private double flyingX = 0.95;
            private double flyingY = 0.95;
            private double flyingZ = 0.95;
            public Double maxSpeed;
            public net.kyori.adventure.util.TriState frictionState = net.kyori.adventure.util.TriState.NOT_SET; // Paper - Friction API
            // CraftBukkit end
        """);
        source.replace("head AbstractMinecart/canCollideWith(Entity)/block", "tail AbstractMinecart/canCollideWith(Entity)", """
                // Paper start - fix VehicleEntityCollisionEvent not called when colliding with player
                boolean collides = AbstractBoat.canVehicleCollide(this, entity);
                if (!collides) {
                    return false;
                }

                org.bukkit.event.vehicle.VehicleEntityCollisionEvent collisionEvent = new org.bukkit.event.vehicle.VehicleEntityCollisionEvent((org.bukkit.entity.Vehicle) getBukkitEntity(), entity.getBukkitEntity());
                return collisionEvent.callEvent();
                // Paper end - fix VehicleEntityCollisionEvent not called when colliding with player
        """);
        source.replace("head AbstractMinecart/isPushable()", "after AbstractMinecart/isPushable()/modifiers", """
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
        source.replace("AbstractMinecart/tick()/call handlePortal", """
                // this.handlePortal(); // CraftBukkit - handled in postTick
        """);
        source.insert("before AbstractMinecart/tick()/call updateInWaterStateAndDoFluidPushing", """
                // CraftBukkit start
                org.bukkit.World bworld = this.level().getWorld();
                org.bukkit.Location from = new org.bukkit.Location(bworld, prevX, prevY, prevZ, prevYaw, prevPitch);
                org.bukkit.Location to = org.bukkit.craftbukkit.util.CraftLocation.toBukkit(this.position(), bworld, this.getYRot(), this.getXRot());
                org.bukkit.entity.Vehicle vehicle = (org.bukkit.entity.Vehicle) this.getBukkitEntity();

                new org.bukkit.event.vehicle.VehicleUpdateEvent(vehicle).callEvent();

                if (!from.equals(to)) {
                    new org.bukkit.event.vehicle.VehicleMoveEvent(vehicle, from, to).callEvent();
                }
                // CraftBukkit end
        """);
        source.replace("head AbstractMinecart/comeOffTrack(ServerLevel)/block [2/3]", "tail AbstractMinecart/comeOffTrack(ServerLevel)/block [2/3]", """
                    // CraftBukkit start - replace magic numbers with our variables
                    this.setDeltaMovement(new Vec3(this.getDeltaMovement().x * this.derailedX, this.getDeltaMovement().y * this.derailedY, this.getDeltaMovement().z * this.derailedZ));
                    // CraftBukkit end
        """);
        source.replace("after AbstractMinecart/comeOffTrack(ServerLevel)/logical_complement", "tail AbstractMinecart/comeOffTrack(ServerLevel)/block [3/3]", """
                    // CraftBukkit start - replace magic numbers with our variables
                    this.setDeltaMovement(new Vec3(this.getDeltaMovement().x * this.flyingX, this.getDeltaMovement().y * this.flyingY, this.getDeltaMovement().z * this.flyingZ));
                    // CraftBukkit end
        """);
        source.insert("tail AbstractMinecart/readAdditionalSaveData(CompoundTag)", """
                // Paper start - Friction API
                if (compound.contains("Paper.FrictionState")) {
                    String fs = compound.getString("Paper.FrictionState");
                    try {
                        frictionState = net.kyori.adventure.util.TriState.valueOf(fs);
                    } catch (Exception ignored) {
                        com.mojang.logging.LogUtils.getLogger().error("Unknown friction state " + fs + " for " + this);
                    }
                }
                // Paper end - Friction API
        """);
        source.insert("tail AbstractMinecart/addAdditionalSaveData(CompoundTag)", """

                // Paper start - Friction API
                if (this.frictionState != net.kyori.adventure.util.TriState.NOT_SET) {
                    compound.putString("Paper.FrictionState", this.frictionState.toString());
                }
                // Paper end - Friction API
        """);
        source.insert("before AbstractMinecart/push(Entity)/call hasPassenger", """
                        if (!this.level().paperConfig().collisions.allowVehicleCollisions && this.level().paperConfig().collisions.onlyPlayersCollide && !(entity instanceof Player)) return; // Paper - Collision option for requiring a player participant
        """);
        source.insert("before AbstractMinecart/push(Entity)/d", """
                            // CraftBukkit start
                            org.bukkit.event.vehicle.VehicleEntityCollisionEvent collisionEvent = new org.bukkit.event.vehicle.VehicleEntityCollisionEvent(
                                (org.bukkit.entity.Vehicle) this.getBukkitEntity(),
                                entity.getBukkitEntity()
                            );
                            if (!collisionEvent.callEvent()) return;
                            // CraftBukkit end
        """);
        source.insert("tail AbstractMinecart", """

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

            public net.minecraft.world.item.Item publicGetDropItem() { return getDropItem(); } // Paper - api to get boat and minecart material - expose public drop item
        """);
    }
}
