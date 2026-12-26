package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerChunkSender implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PlayerChunkSender/dropChunk(ServerPlayer, ChunkPos)/call send", """
                    // Paper start - PlayerChunkUnloadEvent
                    if (io.papermc.paper.event.packet.PlayerChunkUnloadEvent.getHandlerList().getRegisteredListeners().length > 0) {
                        new io.papermc.paper.event.packet.PlayerChunkUnloadEvent(player.getBukkitEntity().getWorld().getChunkAt(chunkPos.longKey), player.getBukkitEntity()).callEvent();
                    }
                    // Paper end - PlayerChunkUnloadEvent
        """);
        source.replace("before PlayerChunkSender/sendChunk(ServerGamePacketListenerImpl, ServerLevel, LevelChunk)", "after PlayerChunkSender/sendChunk(ServerGamePacketListenerImpl, ServerLevel, LevelChunk)/call send", """
            // Paper start - Anti-Xray
            public static void sendChunk(ServerGamePacketListenerImpl packetListener, ServerLevel level, LevelChunk chunk) {
                final boolean shouldModify = level.chunkPacketBlockController.shouldModify(packetListener.player, chunk);
                packetListener.send(new ClientboundLevelChunkWithLightPacket(chunk, level.getLightEngine(), null, null, shouldModify));
                // Paper end - Anti-Xray
                // Paper start - PlayerChunkLoadEvent
                if (io.papermc.paper.event.packet.PlayerChunkLoadEvent.getHandlerList().getRegisteredListeners().length > 0) {
                    new io.papermc.paper.event.packet.PlayerChunkLoadEvent(new org.bukkit.craftbukkit.CraftChunk(chunk), packetListener.getPlayer().getBukkitEntity()).callEvent();
                }
                // Paper end - PlayerChunkLoadEvent
        """);
    }
}
