package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEnderPearl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.player.PlayerTeleportEvent;
        // CraftBukkit end
        """);
        source.insert("tail EntityEnderPearl/<init>(World)", """
                this.loadChunks = world.paperSpigotConfig.loadUnloadedEnderPearls; // PaperSpigot
        """);
        source.insert("tail EntityEnderPearl/<init>(World, EntityLiving)", """
                this.loadChunks = world.paperSpigotConfig.loadUnloadedEnderPearls; // PaperSpigot
        """);
        source.insert("before EntityEnderPearl/a(MovingObjectPosition)/i", """
                // PaperSpigot start - Remove entities in unloaded chunks
                if (this.inUnloadedChunk && world.paperSpigotConfig.removeUnloadedEnderPearls) {
                    this.die();
                }
                // PaperSpigot end

        """);
        source.replace("after EntityEnderPearl/a(MovingObjectPosition)/call g", "after EntityEnderPearl/a(MovingObjectPosition)/entityendermite", """
                            // CraftBukkit start - Fire PlayerTeleportEvent
                            org.bukkit.craftbukkit.entity.CraftPlayer player = entityplayer.getBukkitEntity();
                            org.bukkit.Location location = getBukkitEntity().getLocation();
                            location.setPitch(player.getLocation().getPitch());
                            location.setYaw(player.getLocation().getYaw());
        """);
        source.replace("before EntityEnderPearl/a(MovingObjectPosition)/boolean_literal", "after EntityEnderPearl/a(MovingObjectPosition)/call addEntity", """
                            PlayerTeleportEvent teleEvent = new PlayerTeleportEvent(player, player.getLocation(), location, PlayerTeleportEvent.TeleportCause.ENDER_PEARL);
                            Bukkit.getPluginManager().callEvent(teleEvent);

                            if (!teleEvent.isCancelled() && !entityplayer.playerConnection.isDisconnected()) {
                                if (this.random.nextFloat() < 0.05F && this.world.getGameRules().getBoolean("doMobSpawning")) {
                                    EntityEndermite entityendermite = new EntityEndermite(this.world);

                                    entityendermite.a(true);
                                    entityendermite.setPositionRotation(entityliving.locX, entityliving.locY, entityliving.locZ, entityliving.yaw, entityliving.pitch);
                                    this.world.addEntity(entityendermite);
                                }

                                if (entityliving.au()) {
                                    entityliving.mount((Entity) null);
                                }

                                entityplayer.playerConnection.teleport(teleEvent.getTo());
                                entityliving.fallDistance = 0.0F;
                                CraftEventFactory.entityDamage = this;
                                entityliving.damageEntity(DamageSource.FALL, 5.0F);
                                CraftEventFactory.entityDamage = null;
        """);
        source.replace("after EntityEnderPearl/a(MovingObjectPosition)/if [6/8]", "after EntityEnderPearl/a(MovingObjectPosition)/access FALL", """
                            // CraftBukkit end
        """);
    }
}
