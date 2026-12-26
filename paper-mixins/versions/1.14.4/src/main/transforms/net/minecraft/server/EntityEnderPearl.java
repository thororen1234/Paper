package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEnderPearl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.CreatureSpawnEvent;
        import org.bukkit.event.player.PlayerTeleportEvent;
        // CraftBukkit end
        """);
        source.replace("after EntityEnderPearl/a(MovingObjectPosition)/call isSleeping", "after EntityEnderPearl/a(MovingObjectPosition)/entityendermite", """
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
                                if (this.random.nextFloat() < 0.05F && this.world.getGameRules().getBoolean(GameRules.DO_MOB_SPAWNING)) {
                                    EntityEndermite entityendermite = (EntityEndermite) EntityTypes.ENDERMITE.a(this.world);

                                    entityendermite.setPlayerSpawned(true);
                                    entityendermite.setPositionRotation(entityliving.locX, entityliving.locY, entityliving.locZ, entityliving.yaw, entityliving.pitch);
                                    this.world.addEntity(entityendermite, CreatureSpawnEvent.SpawnReason.ENDER_PEARL);
                                }

                                if (entityliving.isPassenger()) {
                                    entityliving.stopRiding();
                                }

                                entityplayer.playerConnection.teleport(teleEvent.getTo());
                                entityliving.fallDistance = 0.0F;
                                CraftEventFactory.entityDamage = this;
                                entityliving.damageEntity(DamageSource.FALL, 5.0F);
                                CraftEventFactory.entityDamage = null;
        """);
        source.replace("after EntityEnderPearl/a(MovingObjectPosition)/if [10/12]", "after EntityEnderPearl/a(MovingObjectPosition)/access FALL", """
                            // CraftBukkit end
        """);
    }
}
