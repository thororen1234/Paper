package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerChunkSender implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PlayerChunkSender/dropChunk(ServerPlayer, ChunkPos)/call send", """
                    // Paper start - rewrite player chunk loader
                   dropChunkStatic(player, pos);
        """);
        source.insert("after PlayerChunkSender/dropChunk(ServerPlayer, ChunkPos)", """
            public static void dropChunkStatic(ServerPlayer player, ChunkPos pos) {
                    player.serverLevel().chunkSource.chunkMap.getVisibleChunkIfPresent(pos.toLong()).removePlayer(player);
                    player.connection.send(new ClientboundForgetLevelChunkPacket(pos));
                    // Paper start - PlayerChunkUnloadEvent
                    if (io.papermc.paper.event.packet.PlayerChunkUnloadEvent.getHandlerList().getRegisteredListeners().length > 0) {
                        new io.papermc.paper.event.packet.PlayerChunkUnloadEvent(player.getBukkitEntity().getWorld().getChunkAt(pos.longKey), player.getBukkitEntity()).callEvent();
                    }
                    // Paper end - PlayerChunkUnloadEvent
            }
            // Paper end - rewrite player chunk loader
        """);
        source.insert("head PlayerChunkSender/sendNextChunks(ServerPlayer)", """
                if (true) return; // Paper - rewrite player chunk loader
        """);
        source.replace("before PlayerChunkSender/sendChunk(ServerGamePacketListenerImpl, ServerLevel, LevelChunk)", "after PlayerChunkSender/sendChunk(ServerGamePacketListenerImpl, ServerLevel, LevelChunk)/call send", """
            public static void sendChunk(ServerGamePacketListenerImpl handler, ServerLevel world, LevelChunk chunk) { // Paper - rewrite chunk loader - public
                handler.player.serverLevel().chunkSource.chunkMap.getVisibleChunkIfPresent(chunk.getPos().toLong()).addPlayer(handler.player);
                // Paper start - Anti-Xray
                final boolean shouldModify = world.chunkPacketBlockController.shouldModify(handler.player, chunk);
                handler.send(new ClientboundLevelChunkWithLightPacket(chunk, world.getLightEngine(), null, null, shouldModify));
                // Paper end - Anti-Xray
                // Paper start - PlayerChunkLoadEvent
                if (io.papermc.paper.event.packet.PlayerChunkLoadEvent.getHandlerList().getRegisteredListeners().length > 0) {
                    new io.papermc.paper.event.packet.PlayerChunkLoadEvent(new org.bukkit.craftbukkit.CraftChunk(chunk), handler.getPlayer().getBukkitEntity()).callEvent();
                }
                // Paper end - PlayerChunkLoadEvent
        """);
        source.insert("head PlayerChunkSender/onChunkBatchReceivedByClient(float)", """
                if (true) return; // Paper - rewrite player chunk loader
        """);
    }
}
