package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityWither implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access List", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityRegainHealthEvent;
        import org.bukkit.event.entity.ExplosionPrimeEvent;
        // CraftBukkit end
        """);
        source.replace("before EntityWither/E()/call getHeadHeight", "tail EntityWither/E()/block [3/30]", """
                        // CraftBukkit start
                        // this.world.createExplosion(this, this.locX, this.locY + (double) this.getHeadHeight(), this.locZ, 7.0F, false, this.world.getGameRules().getBoolean("mobGriefing"));
                        ExplosionPrimeEvent event = new ExplosionPrimeEvent(this.getBukkitEntity(), 7.0F, false);
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (!event.isCancelled()) {
                            this.world.createExplosion(this, this.locX, this.locY + (double) this.getHeadHeight(), this.locZ, event.getRadius(), event.getFire(), this.world.getGameRules().getBoolean("mobGriefing"));
                        }
                        // CraftBukkit end

                        // CraftBukkit start - Use relative location for far away sounds
                        // this.world.a(1013, new BlockPosition(this), 0);
                        int viewDistance = ((WorldServer) this.world).getServer().getViewDistance() * 16;
                        for (EntityPlayer player : (List<EntityPlayer>) MinecraftServer.getServer().getPlayerList().players) {
                            double deltaX = this.locX - player.locX;
                            double deltaZ = this.locZ - player.locZ;
                            double distanceSquared = deltaX * deltaX + deltaZ * deltaZ;
                            if ( world.spigotConfig.witherSpawnSoundRadius > 0 && distanceSquared > world.spigotConfig.witherSpawnSoundRadius * world.spigotConfig.witherSpawnSoundRadius ) continue; // Spigot
                            if (distanceSquared > viewDistance * viewDistance) {
                                double deltaLength = Math.sqrt(distanceSquared);
                                double relativeX = player.locX + (deltaX / deltaLength) * viewDistance;
                                double relativeZ = player.locZ + (deltaZ / deltaLength) * viewDistance;
                                player.playerConnection.sendPacket(new PacketPlayOutWorldEvent(1013, new BlockPosition((int) relativeX, (int) this.locY, (int) relativeZ), 0, true));
                            } else {
                                player.playerConnection.sendPacket(new PacketPlayOutWorldEvent(1013, new BlockPosition((int) this.locX, (int) this.locY, (int) this.locZ), 0, true));
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("head EntityWither/E()/block [4/30]", "tail EntityWither/E()/block [4/30]", """
                        this.heal(10.0F, EntityRegainHealthEvent.RegainReason.WITHER_SPAWN); // CraftBukkit
        """);
        source.insert("before EntityWither/E()/call setAir", """
                                            // CraftBukkit start
                                            if (CraftEventFactory.callEntityChangeBlockEvent(this, j2, k2, l2, Blocks.AIR, 0).isCancelled()) {
                                                continue;
                                            }
                                            // CraftBukkit end
        """);
        source.replace("head EntityWither/E()/block [30/30]", "tail EntityWither/E()/block [30/30]", """
                        this.heal(1.0F, EntityRegainHealthEvent.RegainReason.REGEN); // CraftBukkit
        """);
    }
}
