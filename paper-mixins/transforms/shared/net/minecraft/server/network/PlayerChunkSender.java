package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerChunkSender implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PlayerChunkSender/dropChunk(ServerPlayer, ChunkPos)/call send", """
                    // Paper start - PlayerChunkUnloadEvent
                    if (io.papermc.paper.event.packet.PlayerChunkUnloadEvent.getHandlerList().getRegisteredListeners().length > 0) {
                        new io.papermc.paper.event.packet.PlayerChunkUnloadEvent(player.getBukkitEntity().getWorld().getChunkAt(pos.pack()), player.getBukkitEntity()).callEvent();
                    }
                    // Paper end - PlayerChunkUnloadEvent
        """);
        source.replace("before PlayerChunkSender/sendChunk(ServerGamePacketListenerImpl, ServerLevel, LevelChunk)", "after PlayerChunkSender/sendChunk(ServerGamePacketListenerImpl, ServerLevel, LevelChunk)/call send", """
            public static void sendChunk(final ServerGamePacketListenerImpl connection, final ServerLevel level, final LevelChunk chunk) { // Paper - rewrite chunk system - public
                // Paper start - Anti-Xray
                final boolean shouldModify = level.chunkPacketBlockController.shouldModify(connection.player, chunk);
                connection.send(new ClientboundLevelChunkWithLightPacket(chunk, level.getLightEngine(), null, null, shouldModify));
                // Paper end - Anti-Xray
                // Paper start - PlayerChunkLoadEvent
                if (io.papermc.paper.event.packet.PlayerChunkLoadEvent.getHandlerList().getRegisteredListeners().length > 0) {
                    new io.papermc.paper.event.packet.PlayerChunkLoadEvent(new org.bukkit.craftbukkit.CraftChunk(chunk), connection.getPlayer().getBukkitEntity()).callEvent();
                }
                // Paper end - PlayerChunkLoadEvent
        """);
    }
}
