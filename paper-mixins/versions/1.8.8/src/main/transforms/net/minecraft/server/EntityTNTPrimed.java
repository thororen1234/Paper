package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityTNTPrimed implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.event.entity.ExplosionPrimeEvent; // CraftBukkit
        """);
        source.insert("after EntityTNTPrimed/source", """
            public float yield = 4; // CraftBukkit - add field
            public boolean isIncendiary = false; // CraftBukkit - add field
            public org.bukkit.Location sourceLoc; // PaperSpigot
        """);
        source.insert("before EntityTNTPrimed/<init>(World)", """
            // PaperSpigot start - TNT source location API
        """);
        source.insert("head EntityTNTPrimed/<init>(World)", """
                this(null, world);
            }

            public EntityTNTPrimed(org.bukkit.Location loc, World world) {
        """);
        source.insert("after EntityTNTPrimed/<init>(World)/call super", """
                sourceLoc = loc;
            // PaperSpigot end
        """);
        source.insert("tail EntityTNTPrimed/<init>(World)", """
                this.loadChunks = world.paperSpigotConfig.loadUnloadedTNTEntities; // PaperSpigot
        """);
        source.replace("before EntityTNTPrimed/<init>(World, double, double, double, EntityLiving)", "after EntityTNTPrimed/<init>(World, double, double, double, EntityLiving)/call this", """
            public EntityTNTPrimed(org.bukkit.Location loc, World world, double d0, double d1, double d2, EntityLiving entityliving) {
                this(loc, world);
        """);
        source.insert("tail EntityTNTPrimed/<init>(World, double, double, double, EntityLiving)", """
                if (world.paperSpigotConfig.fixCannons) this.motX = this.motZ = 0.0F; // PaperSpigot - Fix cannons
        """);
        source.insert("head EntityTNTPrimed/t_()", """
                if (world.spigotConfig.currentPrimedTnt++ > world.spigotConfig.maxTntTicksPerTick) { return; } // Spigot
        """);
        source.insert("after EntityTNTPrimed/t_()/call move", """

                // PaperSpigot start - Drop TNT entities above the specified height
                if (this.world.paperSpigotConfig.tntEntityHeightNerf != 0 && this.locY > this.world.paperSpigotConfig.tntEntityHeightNerf) {
                    this.die();
                }
                // PaperSpigot end

                // PaperSpigot start - Remove entities in unloaded chunks
                if (this.inUnloadedChunk && world.paperSpigotConfig.removeUnloadedTNTEntities) {
                    this.die();
                    this.fuseTicks = 2;
                }
                // PaperSpigot end

        """);
        source.replace("EntityTNTPrimed/t_()/call die", """
                    // CraftBukkit start - Need to reverse the order of the explosion and the entity death so we have a location for the event
                    // this.die();
        """);
        source.insert("after EntityTNTPrimed/t_()/if [3/3]", """
                    this.die();
                    // CraftBukkit end
        """);
        source.replace("head EntityTNTPrimed/explode()", "after EntityTNTPrimed/explode()/f", """
                // CraftBukkit start
                // float f = 4.0F;
        """);
        source.replace("before EntityTNTPrimed/explode()/plus", "tail EntityTNTPrimed/explode()", """
                // PaperSpigot start - Force load chunks during TNT explosions
                ChunkProviderServer chunkProviderServer = ((ChunkProviderServer) world.chunkProvider);
                boolean forceChunkLoad = chunkProviderServer.forceChunkLoad;
                if (world.paperSpigotConfig.loadUnloadedTNTEntities) {
                    chunkProviderServer.forceChunkLoad = true;
                }
                // PaperSpigot end

                org.bukkit.craftbukkit.CraftServer server = this.world.getServer();

                ExplosionPrimeEvent event = new ExplosionPrimeEvent((org.bukkit.entity.Explosive) org.bukkit.craftbukkit.entity.CraftEntity.getEntity(server, this));
                server.getPluginManager().callEvent(event);

                if (!event.isCancelled()) {
                    this.world.createExplosion(this, this.locX, this.locY + (double) (this.length / 2.0F), this.locZ, event.getRadius(), event.getFire(), true);
                }
                // CraftBukkit end

                // PaperSpigot start - Force load chunks during TNT explosions
                if (world.paperSpigotConfig.loadUnloadedTNTEntities) {
                    chunkProviderServer.forceChunkLoad = forceChunkLoad;
                }
                // PaperSpigot end
        """);
        source.insert("tail EntityTNTPrimed/b(NBTTagCompound)", """
                // PaperSpigot start - TNT source location API
                if (sourceLoc != null) {
                    nbttagcompound.setInt("SourceLoc_x", sourceLoc.getBlockX());
                    nbttagcompound.setInt("SourceLoc_y", sourceLoc.getBlockY());
                    nbttagcompound.setInt("SourceLoc_z", sourceLoc.getBlockZ());
                }
                // PaperSpigot end
        """);
        source.insert("tail EntityTNTPrimed/a(NBTTagCompound)", """
                // PaperSpigot start - TNT source location API
                if (nbttagcompound.hasKey("SourceLoc_x")) {
                    int srcX = nbttagcompound.getInt("SourceLoc_x");
                    int srcY = nbttagcompound.getInt("SourceLoc_y");
                    int srcZ = nbttagcompound.getInt("SourceLoc_z");
                    sourceLoc = new org.bukkit.Location(world.getWorld(), srcX, srcY, srcZ);
                }
                // PaperSpigot end
        """);
        source.insert("before EntityTNTPrimed/getHeadHeight()", """
            // PaperSpigot start - Fix cannons
            @Override
            public double f(double d0, double d1, double d2) {
                if (!world.paperSpigotConfig.fixCannons) return super.f(d0, d1, d2);

                double d3 = this.locX - d0;
                double d4 = this.locY + this.getHeadHeight() - d1;
                double d5 = this.locZ - d2;

                return (double) MathHelper.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
            }

            @Override
            public boolean aL() {
                return !world.paperSpigotConfig.fixCannons && super.aL();
            }

            @Override
        """);
        source.replace("head EntityTNTPrimed/getHeadHeight()", "tail EntityTNTPrimed/getHeadHeight()", """
                return world.paperSpigotConfig.fixCannons ? this.length / 2 : 0.0F;
        """);
        source.insert("tail EntityTNTPrimed", """

            /**
             * Author: Jedediah Smith <jedediah@silencegreys.com>
             */
            @Override
            public boolean W() {
                if (!world.paperSpigotConfig.fixCannons) return super.W();

                // Preserve velocity while calling the super method
                double oldMotX = this.motX;
                double oldMotY = this.motY;
                double oldMotZ = this.motZ;

                super.W();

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

                        for (EntityPlayer viewer : ete.trackedPlayers) {
                            if ((viewer.locX - this.locX) * (viewer.locY - this.locY) * (viewer.locZ - this.locZ) < 16 * 16) {
                                viewer.playerConnection.sendPacket(velocityPacket);
                                viewer.playerConnection.sendPacket(positionPacket);
                            }
                        }
                    }
                }

                return this.inWater;
            }
            // PaperSpigot end
        """);
    }
}
