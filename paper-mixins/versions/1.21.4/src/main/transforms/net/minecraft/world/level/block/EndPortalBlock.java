package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndPortalBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EndPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/boolean_literal", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.insert("before EndPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/equal_to", """
                    // CraftBukkit start - Entity in portal
                    org.bukkit.event.entity.EntityPortalEnterEvent event = new org.bukkit.event.entity.EntityPortalEnterEvent(entity.getBukkitEntity(), new org.bukkit.Location(level.getWorld(), pos.getX(), pos.getY(), pos.getZ()), org.bukkit.PortalType.ENDER); // Paper - add portal type
                    level.getCraftServer().getPluginManager().callEvent(event);
                    if (event.isCancelled()) return; // Paper - make cancellable
                    // CraftBukkit end
        """);
        source.insert("before EndPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/call showEndCredits", """
                        if (level.paperConfig().misc.disableEndCredits) {serverPlayer.seenCredits = true; return;} // Paper - Option to disable end credits
        """);
        source.replace("EndPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/resourceKey", """
                ResourceKey<Level> resourceKey = level.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.END ? Level.OVERWORLD : Level.END; // CraftBukkit - SPIGOT-6152: send back to main overworld in custom ends
        """);
        source.replace("EndPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/call below", """
                        EndPlatformFeature.createEndPlatform(level1, BlockPos.containing(bottomCenter).below(), true, entity); // CraftBukkit
        """);
        source.replace("EndPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/use serverPlayer", """
                            return serverPlayer.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING, org.bukkit.event.player.PlayerRespawnEvent.RespawnReason.END_PORTAL); // CraftBukkit
        """);
        source.replace("EndPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/new TeleportTransition", """
                    // CraftBukkit start
                    org.bukkit.craftbukkit.event.CraftPortalEvent event = entity.callPortalEvent(entity, org.bukkit.craftbukkit.util.CraftLocation.toBukkit(bottomCenter, level1.getWorld(), f, entity.getXRot()), org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.END_PORTAL, 0, 0);
                    if (event == null) {
                        return null;
                    }
                    org.bukkit.Location to = event.getTo();

                    return new TeleportTransition(((org.bukkit.craftbukkit.CraftWorld) to.getWorld()).getHandle(), org.bukkit.craftbukkit.util.CraftLocation.toVec3D(to), entity.getDeltaMovement(), to.getYaw(), to.getPitch(), set, TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET), org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.END_PORTAL);
                    // CraftBukkit end
        """);
    }
}
