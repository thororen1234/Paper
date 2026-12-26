package io.papermc.paper.transforms.net.minecraft.world.entity.boss.wither;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityWither implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityWither", """
        // CraftBukkit start
        import net.minecraft.network.protocol.game.PacketPlayOutWorldEvent;
        import net.minecraft.server.MinecraftServer;
        import net.minecraft.server.level.WorldServer;
        import net.minecraft.world.level.block.Blocks;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityRegainHealthEvent;
        import org.bukkit.event.entity.EntityTargetEvent;
        import org.bukkit.event.entity.ExplosionPrimeEvent;
        // CraftBukkit end

        """);
        source.insert("after EntityWither/bz", """
            // Paper start
            private boolean canPortal = false;

            public void setCanTravelThroughPortals(boolean canPortal) { this.canPortal = canPortal; }
            // Paper end
        """);
        source.insert("after EntityWither/initPathfinder()/new_array", """
                if(this.world.paperConfig.fixWitherTargetingBug) this.targetSelector.a(2, new PathfinderGoalNearestAttackableTarget<>(this, EntityHuman.class, 0, false, false, null)); // Paper - Fix MC-29274
        """);
        source.insert("after EntityWither/mobTick()/explosion_effect", """
                        // CraftBukkit start
                        // this.world.createExplosion(this, this.locX(), this.getHeadY(), this.locZ(), 7.0F, false, explosion_effect);
                        ExplosionPrimeEvent event = new ExplosionPrimeEvent(this.getBukkitEntity(), 7.0F, false);
                        this.world.getServer().getPluginManager().callEvent(event);
        """);
        source.replace("EntityWither/mobTick()/call getHeadY", """
                        if (!event.isCancelled()) {
                            this.world.createExplosion(this, this.locX(), this.getHeadY(), this.locZ(), event.getRadius(), event.getFire(), explosion_effect);
                        }
                        // CraftBukkit end

        """);
        source.replace("EntityWither/mobTick()/call b", """
                            // CraftBukkit start - Use relative location for far away sounds
                            // this.world.b(1023, new BlockPosition(this), 0);
                            int viewDistance = ((WorldServer) this.world).getServer().getViewDistance() * 16; // Paper - updated to use worlds actual view distance incase we have to uncomment this due to removal of player view distance API
                            for (EntityPlayer player : (List<EntityPlayer>)this.world.getPlayers()) {
                                // final int viewDistance = player.getViewDistance(); // TODO apply view distance api patch
                                double deltaX = this.locX() - player.locX();
                                double deltaZ = this.locZ() - player.locZ();
                                double distanceSquared = deltaX * deltaX + deltaZ * deltaZ;
                                if ( world.spigotConfig.witherSpawnSoundRadius > 0 && distanceSquared > world.spigotConfig.witherSpawnSoundRadius * world.spigotConfig.witherSpawnSoundRadius ) continue; // Spigot
                                if (distanceSquared > viewDistance * viewDistance) {
                                    double deltaLength = Math.sqrt(distanceSquared);
                                    double relativeX = player.locX() + (deltaX / deltaLength) * viewDistance;
                                    double relativeZ = player.locZ() + (deltaZ / deltaLength) * viewDistance;
                                    player.playerConnection.sendPacket(new PacketPlayOutWorldEvent(1023, new BlockPosition((int) relativeX, (int) this.locY(), (int) relativeZ), 0, true));
                                } else {
                                    player.playerConnection.sendPacket(new PacketPlayOutWorldEvent(1023, this.getChunkCoordinates(), 0, true));
                                }
                            }
                            // CraftBukkit end
        """);
        source.replace("head EntityWither/mobTick()/block [5/31]", "tail EntityWither/mobTick()/block [5/31]", """
                        this.heal(10.0F, EntityRegainHealthEvent.RegainReason.WITHER_SPAWN); // CraftBukkit
        """);
        source.insert("head EntityWither/mobTick()/block [20/31]", """
                                                if (CraftEventFactory.callEntityTargetLivingEvent(this, entityliving, EntityTargetEvent.TargetReason.CLOSEST_PLAYER).isCancelled()) continue; // CraftBukkit
        """);
        source.insert("head EntityWither/mobTick()/block [21/31]", """
                                            if (CraftEventFactory.callEntityTargetLivingEvent(this, entityliving, EntityTargetEvent.TargetReason.CLOSEST_ENTITY).isCancelled()) continue; // CraftBukkit
        """);
        source.insert("after EntityWither/mobTick()/call c", """
                                            // CraftBukkit start
                                            if (CraftEventFactory.callEntityChangeBlockEvent(this, blockposition, Blocks.AIR.getBlockData()).isCancelled()) {
                                                continue;
                                            }
                                            // CraftBukkit end
        """);
        source.replace("head EntityWither/mobTick()/block [31/31]", "tail EntityWither/mobTick()/block [31/31]", """
                        this.heal(1.0F, EntityRegainHealthEvent.RegainReason.REGEN); // CraftBukkit
        """);
        source.replace("EntityWither/mobTick()/divide", """
                    //this.bossBattle.setProgress(this.getHealth() / this.getMaxHealth()); // Paper - Moved down
        """);
        source.insert("tail EntityWither/mobTick()", """
                this.bossBattle.setProgress(this.getHealth() / this.getMaxHealth()); // Paper - Fix MC-99259 (Boss bar does not update until Wither invulnerability period ends)
        """);
        source.insert("before EntityWither/S_()", """
            public final boolean isPowered() { return this.S_(); } // Paper - OBFHELPER
        """);
        source.replace("head EntityWither/canPortal()/block", "tail EntityWither/canPortal()", """
                return super.canPortal() && canPortal; // Paper
        """);
    }
}
