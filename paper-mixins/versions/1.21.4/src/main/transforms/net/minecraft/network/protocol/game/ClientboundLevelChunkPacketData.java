package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundLevelChunkPacketData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ClientboundLevelChunkPacketData/use List", """
            // Paper start - Handle oversized block entities in chunks
            private final java.util.List<net.minecraft.network.protocol.Packet<?>> extraPackets = new java.util.ArrayList<>();
            private static final int BLOCK_ENTITY_LIMIT = Integer.getInteger("Paper.excessiveTELimit", 750);
        """);
        source.insert("before ClientboundLevelChunkPacketData/<init>(LevelChunk)", """
            public List<net.minecraft.network.protocol.Packet<?>> getExtraPackets() {
                return this.extraPackets;
            }
            // Paper end - Handle oversized block entities in chunks

            // Paper start - Anti-Xray - Add chunk packet info
            @Deprecated @io.papermc.paper.annotation.DoNotUse
        """);
        source.insert("head ClientboundLevelChunkPacketData/<init>(LevelChunk)", """
                this(levelChunk, null);
            }
            public ClientboundLevelChunkPacketData(LevelChunk levelChunk, io.papermc.paper.antixray.ChunkPacketInfo<net.minecraft.world.level.block.state.BlockState> chunkPacketInfo) {
                // Paper end
        """);
        source.replace("ClientboundLevelChunkPacketData/<init>(LevelChunk)/call getWriteBuffer", """
                // Paper start - Anti-Xray - Add chunk packet info
                if (chunkPacketInfo != null) {
                    chunkPacketInfo.setBuffer(this.buffer);
                }
                extractChunkData(new FriendlyByteBuf(this.getWriteBuffer()), levelChunk, chunkPacketInfo);
        """);
        source.insert("after ClientboundLevelChunkPacketData/<init>(LevelChunk)/use Lists", """
                int totalTileEntities = 0; // Paper - Handle oversized block entities in chunks
        """);
        source.insert("before ClientboundLevelChunkPacketData/<init>(LevelChunk)/call add", """
                    // Paper start - Handle oversized block entities in chunks
                    if (++totalTileEntities > BLOCK_ENTITY_LIMIT) {
                        net.minecraft.network.protocol.Packet<ClientGamePacketListener> packet = entryx.getValue().getUpdatePacket();
                        if (packet != null) {
                            this.extraPackets.add(packet);
                            continue;
                        }
                    }
                    // Paper end - Handle oversized block entities in chunks
        """);
        source.replace("ClientboundLevelChunkPacketData/<init>(RegistryFriendlyByteBuf, int, int)/int_literal", """
                    if (varInt > 2097152) { // Paper - diff on change - if this changes, update PacketEncoder
        """);
        source.insert("before ClientboundLevelChunkPacketData/extractChunkData(FriendlyByteBuf, LevelChunk)", """
            // Paper start - Anti-Xray - Add chunk packet info
            @Deprecated @io.papermc.paper.annotation.DoNotUse
        """);
        source.insert("head ClientboundLevelChunkPacketData/extractChunkData(FriendlyByteBuf, LevelChunk)", """
                ClientboundLevelChunkPacketData.extractChunkData(buffer, chunk, null);
            }
            public static void extractChunkData(FriendlyByteBuf buffer, LevelChunk chunk, io.papermc.paper.antixray.ChunkPacketInfo<net.minecraft.world.level.block.state.BlockState> chunkPacketInfo) {
                int chunkSectionIndex = 0;
        """);
        source.replace("ClientboundLevelChunkPacketData/extractChunkData(FriendlyByteBuf, LevelChunk)/call write", """
                    levelChunkSection.write(buffer, chunkPacketInfo, chunkSectionIndex);
                    chunkSectionIndex++;
                    // Paper end  - Anti-Xray - Add chunk packet info
        """);
        source.insert("before ClientboundLevelChunkPacketData/BlockEntityInfo/create(BlockEntity)/use i", """
                    blockEntity.sanitizeSentNbt(updateTag); // Paper - Sanitize sent data
        """);
    }
}
