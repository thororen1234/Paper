package io.papermc.paper.transforms.net.minecraft.world.waypoints;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WaypointTransmitter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after WaypointTransmitter/doesSourceIgnoreReceiver(LivingEntity, ServerPlayer)/source", """
                if (!receiver.getBukkitEntity().canSee(source.getBukkitEntity())) return true; // Paper - ignore if entity is hidden from player
        """);
        source.replace("WaypointTransmitter/doesSourceIgnoreReceiver(LivingEntity, ServerPlayer)/call distanceTo", """
                    return source.distanceToSqr(receiver) >= Mth.square(broadcastRange); // Paper - optimize waypoint distance check by using squared distance
        """);
        source.replace("WaypointTransmitter/isChunkVisible(ChunkPos, ServerPlayer)/call x", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader.PlayerChunkLoaderData playerChunkLoader = ((ca.spottedleaf.moonrise.patches.chunk_system.player.ChunkSystemServerPlayer)receiver).moonrise$getChunkLoader();
                return playerChunkLoader != null && playerChunkLoader.getSentChunksRaw().contains(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(chunkPos));
                // Paper end - rewrite chunk system
        """);
    }
}
