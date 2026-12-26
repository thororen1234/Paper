package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEnderPearl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access MovingObjectPositionEntity", """

        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.CreatureSpawnEvent;
        import org.bukkit.event.player.PlayerTeleportEvent;
        // CraftBukkit end
        """);
        source.replace("after EntityEnderPearl/a(MovingObjectPosition)/equal_to", "after EntityEnderPearl/a(MovingObjectPosition)/entityendermite", """
                            // CraftBukkit start - Fire PlayerTeleportEvent
                            org.bukkit.craftbukkit.entity.CraftPlayer player = entityplayer.getBukkitEntity();
                            org.bukkit.Location location = getBukkitEntity().getLocation();
                            location.setPitch(player.getLocation().getPitch());
                            location.setYaw(player.getLocation().getYaw());
        """);
        source.replace("EntityEnderPearl/a(MovingObjectPosition)/boolean_literal", """
                            PlayerTeleportEvent teleEvent = new PlayerTeleportEvent(player, player.getLocation(), location, PlayerTeleportEvent.TeleportCause.ENDER_PEARL);
                            Bukkit.getPluginManager().callEvent(teleEvent);

                            if (!teleEvent.isCancelled() && !entityplayer.playerConnection.isDisconnected()) {
                                if (this.random.nextFloat() < 0.05F && this.world.getGameRules().getBoolean(GameRules.DO_MOB_SPAWNING)) {
                                    EntityEndermite entityendermite = (EntityEndermite) EntityTypes.ENDERMITE.a(this.world);

                                    entityendermite.setPlayerSpawned(true);
        """);
        source.replace("EntityEnderPearl/a(MovingObjectPosition)/call addEntity", """
                                    this.world.addEntity(entityendermite, CreatureSpawnEvent.SpawnReason.ENDER_PEARL);
                                }

                                if (entity.isPassenger()) {
                                    entity.stopRiding();
                                }

                                entityplayer.playerConnection.teleport(teleEvent.getTo());
                                entity.fallDistance = 0.0F;
                                CraftEventFactory.entityDamage = this;
                                entity.damageEntity(DamageSource.FALL, 5.0F);
                                CraftEventFactory.entityDamage = null;
        """);
        source.replace("after EntityEnderPearl/a(MovingObjectPosition)/if [4/6]", "after EntityEnderPearl/a(MovingObjectPosition)/call damageEntity", """
                            // CraftBukkit end
        """);
        source.replace("before EntityEnderPearl/b(WorldServer)/if", "before EntityEnderPearl/b(WorldServer)/type_cast", """
                if (entity != null && worldserver != null && entity.world.getDimensionKey() != worldserver.getDimensionKey()) { // CraftBukkit - SPIGOT-6113
        """);
    }
}
