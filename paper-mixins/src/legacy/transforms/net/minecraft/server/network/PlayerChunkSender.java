package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerChunkSender implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PlayerChunkSender/dropChunk(ServerPlayer, ChunkPos)/call send", """
                    // Paper start - PlayerChunkUnloadEvent
                    if (io.papermc.paper.event.packet.PlayerChunkUnloadEvent.getHandlerList().getRegisteredListeners().length > 0) {
                        new io.papermc.paper.event.packet.PlayerChunkUnloadEvent(player.getBukkitEntity().getWorld().getChunkAt(pos.longKey), player.getBukkitEntity()).callEvent();
                    }
                    // Paper end - PlayerChunkUnloadEvent
        """);
        source.replace("before PlayerChunkSender/sendChunk(ServerGamePacketListenerImpl, ServerLevel, LevelChunk)", "after PlayerChunkSender/sendChunk(ServerGamePacketListenerImpl, ServerLevel, LevelChunk)/call send", """
            public static void sendChunk(ServerGamePacketListenerImpl handler, ServerLevel world, LevelChunk chunk) { // Paper - public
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
    }
}
