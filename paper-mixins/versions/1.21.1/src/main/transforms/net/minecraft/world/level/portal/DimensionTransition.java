package io.papermc.paper.transforms.net.minecraft.world.level.portal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DimensionTransition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DimensionTransition/<init>(PlayerTeleportEvent.TeleportCause)", """
            // Paper - remove unused constructor (for safety)
        """);
        source.replace("head DimensionTransition/<init>(ServerLevel, Entity, DimensionTransition.PostDimensionTransition, PlayerTeleportEvent.TeleportCause)", "after DimensionTransition/<init>(ServerLevel, Entity, DimensionTransition.PostDimensionTransition, PlayerTeleportEvent.TeleportCause)/call this", """
                this(worldserver, findAdjustedSharedSpawnPos(worldserver, entity), Vec3.ZERO, worldserver.getSharedSpawnAngle(), 0.0F, false, dimensiontransition_a, cause); // Paper - MC-200092 - fix spawn pos yaw being ignored
        """);
        source.replace("head DimensionTransition/missingRespawnBlock(ServerLevel, Entity, DimensionTransition.PostDimensionTransition)", "tail DimensionTransition/missingRespawnBlock(ServerLevel, Entity, DimensionTransition.PostDimensionTransition)", """
                return new DimensionTransition(world, findAdjustedSharedSpawnPos(world, entity), Vec3.ZERO, world.getSharedSpawnAngle(), 0.0F, true, postDimensionTransition); // Paper - MC-200092 - fix spawn pos yaw being ignored
        """);
    }
}
