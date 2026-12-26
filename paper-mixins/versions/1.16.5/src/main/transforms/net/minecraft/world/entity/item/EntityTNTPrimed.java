package io.papermc.paper.transforms.net.minecraft.world.entity.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityTNTPrimed implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access game", """
        import net.minecraft.network.protocol.game.PacketPlayOutEntityTeleport;
        import net.minecraft.network.protocol.game.PacketPlayOutEntityVelocity;
        """);
        source.insert("before access Entity", """
        import net.minecraft.server.level.PlayerChunkMap;
        import net.minecraft.server.level.WorldServer;
        """);
        source.insert("before EntityTNTPrimed", """
        import org.bukkit.event.entity.ExplosionPrimeEvent; // CraftBukkit

        """);
        source.insert("after EntityTNTPrimed/fuseTicks", """
            public float yield = 4; // CraftBukkit - add field
            public boolean isIncendiary = false; // CraftBukkit - add field
        """);
        source.insert("after EntityTNTPrimed/tick()/modifiers", """
                if (world.spigotConfig.currentPrimedTnt++ > world.spigotConfig.maxTntTicksPerTick) { return; } // Spigot
        """);
        source.insert("before EntityTNTPrimed/tick()/call a", """
                // Paper start - Configurable TNT entity height nerf
                if (this.world.paperConfig.entityTNTHeightNerf != 0 && this.locY() > this.world.paperConfig.entityTNTHeightNerf) {
                    this.die();
                    return;
                }
                // Paper end
        """);
        source.replace("EntityTNTPrimed/tick()/call die", """
                    // CraftBukkit start - Need to reverse the order of the explosion and the entity death so we have a location for the event
                    // this.die();
        """);
        source.insert("after EntityTNTPrimed/tick()/if [4/5]", """
                    this.die();
                    // CraftBukkit end
        """);
        source.insert("after EntityTNTPrimed/tick()/if [3/5]", """
                // Paper start - Optional prevent TNT from moving in water
                if (!this.dead && this.inWater && this.world.paperConfig.preventTntFromMovingInWater) {
                    /*
                     * Author: Jedediah Smith <jedediah@silencegreys.com>
                     */
                    // Send position and velocity updates to nearby players on every tick while the TNT is in water.
                    // This does pretty well at keeping their clients in sync with the server.
                    PlayerChunkMap.EntityTracker ete = ((WorldServer)this.world).getChunkProvider().playerChunkMap.trackedEntities.get(this.getId());
                    if (ete != null) {
                        PacketPlayOutEntityVelocity velocityPacket = new PacketPlayOutEntityVelocity(this);
                        PacketPlayOutEntityTeleport positionPacket = new PacketPlayOutEntityTeleport(this);
        """);
        source.insert("tail EntityTNTPrimed/tick()", """
                        ete.trackedPlayers.stream()
                            .filter(viewer -> (viewer.locX() - this.locX()) * (viewer.locY() - this.locY()) * (viewer.locZ() - this.locZ()) < 16 * 16)
                            .forEach(viewer -> {
                                viewer.playerConnection.sendPacket(velocityPacket);
                                viewer.playerConnection.sendPacket(positionPacket);
                            });
                    }
                }
                // Paper end
        """);
        source.replace("head EntityTNTPrimed/explode()", "after EntityTNTPrimed/explode()/f", """
                // CraftBukkit start
                // float f = 4.0F;
        """);
        source.replace("before EntityTNTPrimed/explode()/call e", "tail EntityTNTPrimed/explode()", """
                ExplosionPrimeEvent event = new ExplosionPrimeEvent((org.bukkit.entity.Explosive) this.getBukkitEntity());
                this.world.getServer().getPluginManager().callEvent(event);

                if (!event.isCancelled()) {
                    this.world.createExplosion(this, this.locX(), this.e(0.0625D), this.locZ(), event.getRadius(), event.getFire(), Explosion.Effect.BREAK);
                }
                // CraftBukkit end
        """);
        source.insert("tail EntityTNTPrimed/loadData(NBTTagCompound)", """
                // Paper start - Try and load origin location from the old NBT tags for backwards compatibility
                if (nbttagcompound.hasKey("SourceLoc_x")) {
                    int srcX = nbttagcompound.getInt("SourceLoc_x");
                    int srcY = nbttagcompound.getInt("SourceLoc_y");
                    int srcZ = nbttagcompound.getInt("SourceLoc_z");
                    origin = new org.bukkit.Location(world.getWorld(), srcX, srcY, srcZ);
                }
                // Paper end
        """);
        source.insert("tail EntityTNTPrimed", """

            // Paper start - Optional prevent TNT from moving in water
            @Override
            public boolean pushedByWater() {
                return !world.paperConfig.preventTntFromMovingInWater && super.pushedByWater();
            }
            // Paper end
        """);
    }
}
