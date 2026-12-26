package io.papermc.paper.transforms.net.minecraft.world.level.portal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TeleportTransition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after TeleportTransition/postTeleportTransition", """
            , org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause // CraftBukkit
        """);
        source.insert("before TeleportTransition/<init>(ServerLevel, Vec3, Vec3, float, float, TeleportTransition.PostTeleportTransition)", """
            // CraftBukkit start
            public TeleportTransition(ServerLevel newLevel, Vec3 position, Vec3 deltaMovement, float yRot, float xRot, boolean missingRespawnBlock, boolean asPassenger, Set<Relative> relatives, TeleportTransition.PostTeleportTransition postTeleportTransition) {
                this(newLevel, position, deltaMovement, yRot, xRot, missingRespawnBlock, asPassenger, relatives, postTeleportTransition, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.UNKNOWN);
            }

            public TeleportTransition(org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause) {
                this(null, Vec3.ZERO, Vec3.ZERO, 0.0F, 0.0F, false, false, Set.of(), DO_NOTHING, cause);
            }
            // CraftBukkit end

        """);
        source.replace("head TeleportTransition/<init>(ServerLevel, Vec3, Vec3, float, float, TeleportTransition.PostTeleportTransition)/block", "tail TeleportTransition/<init>(ServerLevel, Vec3, Vec3, float, float, TeleportTransition.PostTeleportTransition)", """
                // CraftBukkit start
                this(newLevel, position, deltaMovement, yRot, xRot, postTeleportTransition, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.UNKNOWN);
            }

            public TeleportTransition(
                ServerLevel newLevel, Vec3 position, Vec3 deltaMovement, float yRot, float xRot, TeleportTransition.PostTeleportTransition postTeleportTransition, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause
            ) {
                this(newLevel, position, deltaMovement, yRot, xRot, Set.of(), postTeleportTransition, cause);
                // CraftBukkit end
        """);
        source.replace("head TeleportTransition/<init>(ServerLevel, Vec3, Vec3, float, float, Set<Relative>, TeleportTransition.PostTeleportTransition)/block", "tail TeleportTransition/<init>(ServerLevel, Vec3, Vec3, float, float, Set<Relative>, TeleportTransition.PostTeleportTransition)", """
                // CraftBukkit start
                this(newLevel, position, deltaMovement, yRot, xRot, relatives, postTeleportTransition, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.UNKNOWN);
            }
            public TeleportTransition(
                ServerLevel newLevel,
                Vec3 position,
                Vec3 deltaMovement,
                float yRot,
                float xRot,
                Set<Relative> relatives,
                TeleportTransition.PostTeleportTransition postTeleportTransition,
                org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause
            ) {
                this(newLevel, position, deltaMovement, yRot, xRot, false, false, relatives, postTeleportTransition, cause);
                // CraftBukkit end
        """);
        source.replace("head TeleportTransition/<init>(ServerLevel, Entity, TeleportTransition.PostTeleportTransition)", "tail TeleportTransition/<init>(ServerLevel, Entity, TeleportTransition.PostTeleportTransition)", """
                // CraftBukkit start
                this(level, entity, postTeleportTransition, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.UNKNOWN);
            }
            public TeleportTransition(ServerLevel level, Entity entity, TeleportTransition.PostTeleportTransition postTeleportTransition, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause) {
                this(level, findAdjustedSharedSpawnPos(level, entity), Vec3.ZERO, level.getSharedSpawnAngle(), 0.0F, false, false, Set.of(), postTeleportTransition, cause); // Paper - MC-200092 - fix first spawn pos yaw being ignored
                // CraftBukkit end
        """);
        source.replace("head TeleportTransition/missingRespawnBlock(ServerLevel, Entity, TeleportTransition.PostTeleportTransition)", "tail TeleportTransition/missingRespawnBlock(ServerLevel, Entity, TeleportTransition.PostTeleportTransition)", """
                return new TeleportTransition(level, findAdjustedSharedSpawnPos(level, entity), Vec3.ZERO, level.getSharedSpawnAngle(), 0.0F, true, false, Set.of(), postTeleportTransition); // Paper - MC-200092 - fix spawn pos yaw being ignored
        """);
    }
}
