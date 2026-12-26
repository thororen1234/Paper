package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndPortalBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EndPortalBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call canUsePortal", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.insert("before EndPortalBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call dimension", """
                    // CraftBukkit start - Entity in portal
                    org.bukkit.event.entity.EntityPortalEnterEvent event = new org.bukkit.event.entity.EntityPortalEnterEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.util.CraftLocation.toBukkit(pos, level), org.bukkit.PortalType.ENDER); // Paper - add portal type
                    if (!event.callEvent()) return; // Paper - make cancellable
                    // CraftBukkit end
        """);
        source.insert("before EndPortalBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call showEndCredits", """
                        if (level.paperConfig().misc.disableEndCredits) {player.seenCredits = true; return;} // Paper - Option to disable end credits
        """);
        source.replace("before EndPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/currentDimension", "after EndPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/fromEnd", """
                boolean fromEnd = currentLevel.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.END; // CraftBukkit - SPIGOT-6152: send back to main overworld in custom ends
        """);
        if (source.version().equals("26.3")) {
            source.replace("EndPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/call below", """
                        EndPlatformFeature.createEndPlatform(newLevel, BlockPos.containing(spawnPos).below(), true, entity); // CraftBukkit
            """);
        } else {
            source.replace("EndPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/call below", """
                            EndPlatformFeature.createEndPlatform(newLevel, BlockPos.containing(spawnPos).below(), true, entity); // CraftBukkit
            """);
        }
        source.replace("EndPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/call findRespawnPositionAndUseSpawnBlock", """
                        return serverPlayer.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING, org.bukkit.event.player.PlayerRespawnEvent.RespawnReason.END_PORTAL); // CraftBukkit
        """);
        source.insert("before EndPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/new TeleportTransition", """
                // CraftBukkit start
                relatives.removeAll(Relative.ROTATION); // remove relative rotation flags to simplify event mutation
                float absoluteYaw = !fromEnd ? yRot : entity.getYRot() + yRot;
                float absolutePitch = entity.getXRot() + xRot;
                org.bukkit.craftbukkit.event.PortalEventResult result = org.bukkit.craftbukkit.event.CraftEventFactory.handlePortalEvents(entity, org.bukkit.craftbukkit.util.CraftLocation.toBukkit(spawnPos, newLevel, absoluteYaw, absolutePitch), org.bukkit.PortalType.ENDER, 0, 0);
                if (result == null) {
                    return null;
                }
                org.bukkit.Location to = result.to();

        """);
        source.replace("before EndPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/call then", "after EndPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/new TeleportTransition", """
                    ((org.bukkit.craftbukkit.CraftWorld) to.getWorld()).getHandle(),
                    org.bukkit.craftbukkit.util.CraftLocation.toVec3(to),
                    Vec3.ZERO,
                    to.getYaw(),
                    to.getPitch(),
                    relatives,
                    TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET)
                ).withCause(org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.END_PORTAL);
                // CraftBukkit end
        """);
    }
}
