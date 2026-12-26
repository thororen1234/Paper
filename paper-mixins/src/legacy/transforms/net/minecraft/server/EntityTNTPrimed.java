package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityTNTPrimed implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.event.entity.ExplosionPrimeEvent; // CraftBukkit
        """);
        source.insert("after EntityTNTPrimed/c", """
            public float yield = 4; // CraftBukkit - add field
            public boolean isIncendiary = false; // CraftBukkit - add field
        """);
        source.insert("tail EntityTNTPrimed/<init>(World, double, double, double, EntityLiving)", """
                if (world.paperConfig.oldCannonBehaviors) this.motX = this.motZ = 0.0F; // Paper - Old TNT cannon behaviors
        """);
        source.insert("head EntityTNTPrimed/m()", """
                if (world.spigotConfig.currentPrimedTnt++ > world.spigotConfig.maxTntTicksPerTick) { return; } // Spigot
        """);
        source.insert("after EntityTNTPrimed/m()/call move", """

                // Paper start - Configurable TNT entity height nerf
                if (this.world.paperConfig.entityTNTHeightNerf != 0 && this.locY > this.world.paperConfig.entityTNTHeightNerf) {
                    this.die();
                }
                // Paper end

        """);
        source.replace("EntityTNTPrimed/m()/call die", """
                    // CraftBukkit start - Need to reverse the order of the explosion and the entity death so we have a location for the event
                    // this.die();
        """);
        source.insert(
            //? if >= 1.10.2 {
            "after EntityTNTPrimed/m()/if [4/4]",
            //?} else {
            /*"after EntityTNTPrimed/m()/if [3/3]",
            *///?}
            """
                    this.die();
                    // CraftBukkit end
        """);
        source.replace("head EntityTNTPrimed/explode()", "after EntityTNTPrimed/explode()/f", """
                // CraftBukkit start
                // float f = 4.0F;
        """);
        source.replace("before EntityTNTPrimed/explode()/plus", "tail EntityTNTPrimed/explode()",
        //? if >= 1.10.2 {
            """
                org.bukkit.craftbukkit.CraftServer server = this.world.getServer();

                ExplosionPrimeEvent event = new ExplosionPrimeEvent((org.bukkit.entity.Explosive) org.bukkit.craftbukkit.entity.CraftEntity.getEntity(server, this));
                server.getPluginManager().callEvent(event);

                if (!event.isCancelled()) {
                    this.world.createExplosion(this, this.locX, this.locY + (double) (this.length / 16.0F), this.locZ, event.getRadius(), event.getFire(), true);
                }
                // CraftBukkit end
        """);
        //?} else {
        /*    """
                org.bukkit.craftbukkit.CraftServer server = this.world.getServer();

                ExplosionPrimeEvent event = new ExplosionPrimeEvent((org.bukkit.entity.Explosive) org.bukkit.craftbukkit.entity.CraftEntity.getEntity(server, this));
                server.getPluginManager().callEvent(event);

                if (!event.isCancelled()) {
                    this.world.createExplosion(this, this.locX, this.locY + (double) (this.length / 2.0F), this.locZ, event.getRadius(), event.getFire(), true);
                }
                // CraftBukkit end
        """);
        *///?}
        source.insert("tail EntityTNTPrimed/a(NBTTagCompound)", """
                // Paper start - Try and load origin location from the old NBT tags for backwards compatibility
                if (nbttagcompound.hasKey("SourceLoc_x")) {
                    int srcX = nbttagcompound.getInt("SourceLoc_x");
                    int srcY = nbttagcompound.getInt("SourceLoc_y");
                    int srcZ = nbttagcompound.getInt("SourceLoc_z");
                    origin = new org.bukkit.Location(world.getWorld(), srcX, srcY, srcZ);
                }
                // Paper end
        """);
        source.replace("head EntityTNTPrimed/getHeadHeight()", "tail EntityTNTPrimed/getHeadHeight()",
        //? if >= 1.10.2 {
            """
                return world.paperConfig.oldCannonBehaviors ? this.length / 16F : 0.0F; // Paper - Old TNT cannon behaviors
        """);
        //?} else {
        /*    """
                return world.paperConfig.oldCannonBehaviors ? this.length / 2 : 0.0F; // Paper - Old TNT cannon behaviors
        """);
        *///?}
        source.insert("tail EntityTNTPrimed", """

            // Paper start - Old TNT cannon behaviors
            @Override
            public double getDistance(double d0, double d1, double d2) {
                if (!world.paperConfig.oldCannonBehaviors) return super.getDistance(d0, d1, d2);

                double newX = this.locX - d0;
                double newY = this.locY + this.getHeadHeight() - d1;
                double newZ = this.locZ - d2;

                return (double) MathHelper.sqrt(newX * newX + newY * newY + newZ * newZ);
            }

            @Override
            public boolean pushedByWater() {
                return !world.paperConfig.oldCannonBehaviors && super.pushedByWater();
            }

            /**
             * Author: Jedediah Smith <jedediah@silencegreys.com>
             */
            @Override
            public boolean doWaterMovement() {
                if (!world.paperConfig.oldCannonBehaviors) return super.doWaterMovement();

                // Preserve velocity while calling the super method
                double oldMotX = this.motX;
                double oldMotY = this.motY;
                double oldMotZ = this.motZ;

                super.doWaterMovement();

                this.motX = oldMotX;
                this.motY = oldMotY;
                this.motZ = oldMotZ;

                if (this.inWater) {
                    // Send position and velocity updates to nearby players on every tick while the TNT is in water.
                    // This does pretty well at keeping their clients in sync with the server.
                    EntityTrackerEntry ete = ((WorldServer) this.getWorld()).getTracker().trackedEntities.get(this.getId());
                    if (ete != null) {
                        PacketPlayOutEntityVelocity velocityPacket = new PacketPlayOutEntityVelocity(this);
                        PacketPlayOutEntityTeleport positionPacket = new PacketPlayOutEntityTeleport(this);

                        ete.trackedPlayers.stream().filter(viewer -> (viewer.locX - this.locX) * (viewer.locY - this.locY) * (viewer.locZ - this.locZ) < 16 * 16).forEach(viewer -> {
                            viewer.playerConnection.sendPacket(velocityPacket);
                            viewer.playerConnection.sendPacket(positionPacket);
                        });
                    }
                }

                return this.inWater;
            }
            // Paper end
        """);
    }
}
