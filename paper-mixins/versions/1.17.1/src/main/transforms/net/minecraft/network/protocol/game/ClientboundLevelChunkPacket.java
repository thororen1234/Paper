package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundLevelChunkPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ClientboundLevelChunkPacket/blockEntitiesTags", """
            // Paper start
            private final java.util.List<Packet> extraPackets = new java.util.ArrayList<>();
            private static final int TE_LIMIT = Integer.getInteger("Paper.excessiveTELimit", 750);
        """);
        source.replace("before ClientboundLevelChunkPacket/<init>(LevelChunk)", "head ClientboundLevelChunkPacket/<init>(LevelChunk)", """
            @Override
            public java.util.List<Packet> getExtraPackets() {
                return extraPackets;
            }
            // Paper end

            // Paper start - Async-Anti-Xray - Ready flag for the connection
            private volatile boolean ready;

            @Override
            public boolean isReady() {
                return this.ready;
            }

            public void setReady(boolean ready) {
                this.ready = ready;
            }
            // Paper end

            // Paper start - Anti-Xray - Add chunk packet info
            @Deprecated public ClientboundLevelChunkPacket(LevelChunk chunk) { this(chunk, true); } // Notice for updates: Please make sure this constructor isn't used anywhere
            public ClientboundLevelChunkPacket(LevelChunk chunk, boolean modifyBlocks) {
                com.destroystokyo.paper.antixray.ChunkPacketInfo<net.minecraft.world.level.block.state.BlockState> chunkPacketInfo = modifyBlocks ? chunk.level.chunkPacketBlockController.getChunkPacketInfo(this, chunk) : null;
                // Paper end
        """);
        source.replace("after ClientboundLevelChunkPacket/<init>(LevelChunk)/new_array", "before ClientboundLevelChunkPacket/<init>(LevelChunk)/call newArrayList", """

                // Paper start - Anti-Xray - Add chunk packet info
                if (chunkPacketInfo != null) {
                    chunkPacketInfo.setBuffer(this.buffer);
                }

                this.availableSections = this.extractChunkData(new FriendlyByteBuf(this.getWriteBuffer()), chunk, chunkPacketInfo);
                // Paper end
        """);
        source.insert("after ClientboundLevelChunkPacket/<init>(LevelChunk)/call newArrayList", """
                int totalTileEntities = 0; // Paper
        """);
        source.insert("after ClientboundLevelChunkPacket/<init>(LevelChunk)/blockEntity", """
                    // Paper start - improve oversized chunk data packet handling
                    if (++totalTileEntities > TE_LIMIT) {
                        ClientboundBlockEntityDataPacket updatePacket = blockEntity.getUpdatePacket();
                        if (updatePacket != null) {
                            this.extraPackets.add(updatePacket);
                            continue;
                        }
                    }
                    // Paper end
        """);
        source.insert("before ClientboundLevelChunkPacket/<init>(LevelChunk)/call add", """
                    if (blockEntity instanceof net.minecraft.world.level.block.entity.SkullBlockEntity) { net.minecraft.world.level.block.entity.SkullBlockEntity.sanitizeTileEntityUUID(compoundTag); } // Paper
        """);
        source.insert("tail ClientboundLevelChunkPacket/<init>(LevelChunk)", """
                chunk.level.chunkPacketBlockController.modifyBlocks(this, chunkPacketInfo); // Paper - Anti-Xray - Modify blocks
        """);
        source.replace("after ClientboundLevelChunkPacket/<init>(FriendlyByteBuf)/i", "after ClientboundLevelChunkPacket/<init>(FriendlyByteBuf)/int_literal", """
                    if (i > 2097152) { // Paper - diff on change - if this changes, update PacketEncoder
        """);
        source.replace("before ClientboundLevelChunkPacket/extractChunkData(FriendlyByteBuf, LevelChunk)", "head ClientboundLevelChunkPacket/extractChunkData(FriendlyByteBuf, LevelChunk)", """
            // Paper start - Anti-Xray - Add chunk packet info
            @Deprecated public BitSet extractChunkData(FriendlyByteBuf buf, LevelChunk chunk) { return extractChunkData(buf, chunk, null); } // Notice for updates: Please make sure this method isn't used anywhere
            public BitSet extractChunkData(FriendlyByteBuf buf, LevelChunk chunk, com.destroystokyo.paper.antixray.ChunkPacketInfo<net.minecraft.world.level.block.state.BlockState> chunkPacketInfo) {
                // Paper end
        """);
        source.replace("after ClientboundLevelChunkPacket/extractChunkData(FriendlyByteBuf, LevelChunk)/call set", "after ClientboundLevelChunkPacket/extractChunkData(FriendlyByteBuf, LevelChunk)/call write", """
                        levelChunkSection.write(buf, chunkPacketInfo); // Paper - Anti-Xray - Add chunk packet info
        """);
    }
}
