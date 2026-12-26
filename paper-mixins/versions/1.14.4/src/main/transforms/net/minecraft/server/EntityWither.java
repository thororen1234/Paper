package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityWither implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityRegainHealthEvent;
        import org.bukkit.event.entity.EntityTargetEvent;
        import org.bukkit.event.entity.ExplosionPrimeEvent;
        // CraftBukkit end
        """);
        source.insert("after EntityWither/mobTick()/explosion_effect", """
                        // CraftBukkit start
                        // this.world.createExplosion(this, this.locX, this.locY + (double) this.getHeadHeight(), this.locZ, 7.0F, false, explosion_effect);
                        ExplosionPrimeEvent event = new ExplosionPrimeEvent(this.getBukkitEntity(), 7.0F, false);
                        this.world.getServer().getPluginManager().callEvent(event);
        """);
        source.replace("before EntityWither/mobTick()/call getHeadHeight", "tail EntityWither/mobTick()/block [3/30]", """
                        if (!event.isCancelled()) {
                            this.world.createExplosion(this, this.locX, this.locY + (double) this.getHeadHeight(), this.locZ, event.getRadius(), event.getFire(), explosion_effect);
                        }
                        // CraftBukkit end

                        // CraftBukkit start - Use relative location for far away sounds
                        // this.world.b(1023, new BlockPosition(this), 0);
                        // Paper start
                        int viewDistance = ((WorldServer) this.world).spigotConfig.viewDistance * 16; // Paper - updated to use worlds actual view distance incase we have to uncomment this due to removal of player view distance API
                        for (EntityPlayer player : ((WorldServer)world).getPlayers()) {
                            //final int viewDistance = player.getViewDistance(); // TODO apply view distance api patch
                            // Paper end
                            double deltaX = this.locX - player.locX;
                            double deltaZ = this.locZ - player.locZ;
                            double distanceSquared = deltaX * deltaX + deltaZ * deltaZ;
                            if ( world.spigotConfig.witherSpawnSoundRadius > 0 && distanceSquared > world.spigotConfig.witherSpawnSoundRadius * world.spigotConfig.witherSpawnSoundRadius ) continue; // Spigot
                            if (distanceSquared > viewDistance * viewDistance) {
                                double deltaLength = Math.sqrt(distanceSquared);
                                double relativeX = player.locX + (deltaX / deltaLength) * viewDistance;
                                double relativeZ = player.locZ + (deltaZ / deltaLength) * viewDistance;
                                player.playerConnection.sendPacket(new PacketPlayOutWorldEvent(1023, new BlockPosition((int) relativeX, (int) this.locY, (int) relativeZ), 0, true));
                            } else {
                                player.playerConnection.sendPacket(new PacketPlayOutWorldEvent(1023, new BlockPosition((int) this.locX, (int) this.locY, (int) this.locZ), 0, true));
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("head EntityWither/mobTick()/block [4/30]", "tail EntityWither/mobTick()/block [4/30]", """
                        this.heal(10.0F, EntityRegainHealthEvent.RegainReason.WITHER_SPAWN); // CraftBukkit
        """);
        source.insert("head EntityWither/mobTick()/block [19/30]", """
                                                if (CraftEventFactory.callEntityTargetLivingEvent(this, entityliving, EntityTargetEvent.TargetReason.CLOSEST_PLAYER).isCancelled()) continue; // CraftBukkit
        """);
        source.insert("head EntityWither/mobTick()/block [20/30]", """
                                            if (CraftEventFactory.callEntityTargetLivingEvent(this, entityliving, EntityTargetEvent.TargetReason.CLOSEST_ENTITY).isCancelled()) continue; // CraftBukkit
        """);
        source.insert("after EntityWither/mobTick()/use b", """
                                            // CraftBukkit start
                                            if (CraftEventFactory.callEntityChangeBlockEvent(this, blockposition, Blocks.AIR.getBlockData()).isCancelled()) {
                                                continue;
                                            }
                                            // CraftBukkit end
        """);
        source.replace("head EntityWither/mobTick()/block [30/30]", "tail EntityWither/mobTick()/block [30/30]", """
                        this.heal(1.0F, EntityRegainHealthEvent.RegainReason.REGEN); // CraftBukkit
        """);
    }
}
