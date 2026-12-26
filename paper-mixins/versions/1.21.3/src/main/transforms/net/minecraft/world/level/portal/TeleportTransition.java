package io.papermc.paper.transforms.net.minecraft.world.level.portal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TeleportTransition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head TeleportTransition/<init>(ServerLevel, Entity, TeleportTransition.PostTeleportTransition, PlayerTeleportEvent.TeleportCause)", "after TeleportTransition/<init>(ServerLevel, Entity, TeleportTransition.PostTeleportTransition, PlayerTeleportEvent.TeleportCause)/call of", """
                this(worldserver, findAdjustedSharedSpawnPos(worldserver, entity), Vec3.ZERO, worldserver.getSharedSpawnAngle(), 0.0F, false, false, Set.of(), teleporttransition_a, cause); // Paper - MC-200092 - fix first spawn pos yaw being ignored
        """);
        source.replace("head TeleportTransition/missingRespawnBlock(ServerLevel, Entity, TeleportTransition.PostTeleportTransition)", "tail TeleportTransition/missingRespawnBlock(ServerLevel, Entity, TeleportTransition.PostTeleportTransition)", """
                return new TeleportTransition(world, findAdjustedSharedSpawnPos(world, entity), Vec3.ZERO, world.getSharedSpawnAngle(), 0.0F, true, false, Set.of(), postDimensionTransition); // Paper - MC-200092 - fix spawn pos yaw being ignored
        """);
    }
}
