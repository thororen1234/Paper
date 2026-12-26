package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundLevelChunkPacketData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ClientboundLevelChunkPacketData/TWO_MEGABYTES", """
            private static final int TWO_MEGABYTES = 2097152; // Paper - diff on change - if this changes, update PacketEncoder
        """);
        source.insert("after ClientboundLevelChunkPacketData/blockEntitiesData", """
            // Paper start - Handle oversized block entities in chunks
            private final java.util.List<net.minecraft.network.protocol.Packet<?>> extraPackets = new java.util.ArrayList<>();
            private static final int BLOCK_ENTITY_LIMIT = Integer.getInteger("Paper.excessiveTELimit", 750);
        """);
        source.insert("before ClientboundLevelChunkPacketData/<init>(LevelChunk)", """
            public List<net.minecraft.network.protocol.Packet<?>> getExtraPackets() {
                return this.extraPackets;
            }
            // Paper end - Handle oversized block entities in chunks
            // Paper start - Async-Anti-Xray - Ready flag for the connection
            private volatile boolean ready = true;

            public boolean isReady() {
                return this.ready;
            }

            public void setReady(final boolean ready) {
                this.ready = ready;
            }
            // Paper end - Async-Anti-Xray - Ready flag for the connection

            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Anti-Xray - Add chunk packet info
        """);
        source.insert("before ClientboundLevelChunkPacketData/<init>(LevelChunk)/call filter", """
                // Paper start - Anti-Xray - Add chunk packet info
                this(levelChunk, null);
            }
            public ClientboundLevelChunkPacketData(final LevelChunk levelChunk, final io.papermc.paper.antixray.ChunkPacketInfo<net.minecraft.world.level.block.state.BlockState> chunkPacketInfo) {
                // Paper end - Anti-Xray - Add chunk packet info
        """);
        source.replace("ClientboundLevelChunkPacketData/<init>(LevelChunk)/call getWriteBuffer", """
                // Paper start - Anti-Xray - Add chunk packet info
                if (chunkPacketInfo != null) {
                    chunkPacketInfo.setBuffer(this.buffer);
                }
                extractChunkData(new FriendlyByteBuf(this.getWriteBuffer()), levelChunk, chunkPacketInfo);
        """);
        if (source.version().equals("26.3")) {
            source.insert("after ClientboundLevelChunkPacketData/<init>(LevelChunk)/call newArrayList", """
                    int totalTileEntities = 0; // Paper - Handle oversized block entities in chunks
            """);
        } else {
            source.insert("after ClientboundLevelChunkPacketData/<init>(LevelChunk)/new ArrayList<>", """
                    int totalTileEntities = 0; // Paper - Handle oversized block entities in chunks
            """);
        }
        source.insert("before ClientboundLevelChunkPacketData/<init>(LevelChunk)/call add", """
                    // Paper start - Handle oversized block entities in chunks
                    if (++totalTileEntities > BLOCK_ENTITY_LIMIT) {
                        net.minecraft.network.protocol.Packet<ClientGamePacketListener> packet = entry.getValue().getUpdatePacket();
                        if (packet != null) {
                            this.extraPackets.add(packet);
                            continue;
                        }
                    }
                    // Paper end - Handle oversized block entities in chunks
        """);
        source.insert("before ClientboundLevelChunkPacketData/extractChunkData(FriendlyByteBuf, LevelChunk)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Anti-Xray - Add chunk packet info
        """);
        source.insert("before ClientboundLevelChunkPacketData/extractChunkData(FriendlyByteBuf, LevelChunk)/call getSections", """
                // Paper start - Anti-Xray - Add chunk packet info
                extractChunkData(buffer, chunk, null);
            }
            public static void extractChunkData(final FriendlyByteBuf buffer, final LevelChunk chunk, final io.papermc.paper.antixray.ChunkPacketInfo<net.minecraft.world.level.block.state.BlockState> chunkPacketInfo) {
                int chunkSectionIndex = 0;
        """);
        source.replace("ClientboundLevelChunkPacketData/extractChunkData(FriendlyByteBuf, LevelChunk)/call write", """
                    section.write(buffer, chunkPacketInfo, chunkSectionIndex);
                    chunkSectionIndex++;
                    // Paper end - Anti-Xray - Add chunk packet info
        """);
        source.insert("before ClientboundLevelChunkPacketData/BlockEntityInfo/create(BlockEntity)/new ClientboundLevelChunkPacketData.BlockEntityInfo", """
                    blockEntity.sanitizeSentNbt(tag); // Paper - Sanitize sent data
        """);
    }
}
