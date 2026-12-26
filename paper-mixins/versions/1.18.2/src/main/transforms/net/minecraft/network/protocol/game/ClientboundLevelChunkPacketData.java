package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundLevelChunkPacketData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ClientboundLevelChunkPacketData/blockEntitiesData", """
            // Paper start
            private final java.util.List<net.minecraft.network.protocol.Packet> extraPackets = new java.util.ArrayList<>();
            private static final int TE_LIMIT = Integer.getInteger("Paper.excessiveTELimit", 750);
        """);
        source.replace("before ClientboundLevelChunkPacketData/<init>(LevelChunk)", "head ClientboundLevelChunkPacketData/<init>(LevelChunk)", """
            public List<net.minecraft.network.protocol.Packet> getExtraPackets() {
                return this.extraPackets;
            }
            // Paper end

            // Paper start - Anti-Xray - Add chunk packet info
            @Deprecated public ClientboundLevelChunkPacketData(LevelChunk chunk) { this(chunk, null); } // Notice for updates: Please make sure this constructor isn't used anywhere
            public ClientboundLevelChunkPacketData(LevelChunk chunk, com.destroystokyo.paper.antixray.ChunkPacketInfo<net.minecraft.world.level.block.state.BlockState> chunkPacketInfo) {
                // Paper end
        """);
        source.replace("after ClientboundLevelChunkPacketData/<init>(LevelChunk)/new_array", "before ClientboundLevelChunkPacketData/<init>(LevelChunk)/call newArrayList", """
                // Paper start - Anti-Xray - Add chunk packet info
                if (chunkPacketInfo != null) {
                    chunkPacketInfo.setBuffer(this.buffer);
                }

                extractChunkData(new FriendlyByteBuf(this.getWriteBuffer()), chunk, chunkPacketInfo);
                // Paper end
        """);
        source.insert("after ClientboundLevelChunkPacketData/<init>(LevelChunk)/call newArrayList", """
                int totalTileEntities = 0; // Paper
        """);
        source.insert("after ClientboundLevelChunkPacketData/<init>(LevelChunk)/entry2", """
                    // Paper start
                    if (++totalTileEntities > TE_LIMIT) {
                        var packet = entry2.getValue().getUpdatePacket();
                        if (packet != null) {
                            this.extraPackets.add(packet);
                            continue;
                        }
                    }
                    // Paper end
        """);
        source.replace("after ClientboundLevelChunkPacketData/<init>(FriendlyByteBuf, int, int)/i", "after ClientboundLevelChunkPacketData/<init>(FriendlyByteBuf, int, int)/int_literal", """
                    if (i > 2097152) { // Paper - diff on change - if this changes, update PacketEncoder
        """);
        source.replace("before ClientboundLevelChunkPacketData/extractChunkData(FriendlyByteBuf, LevelChunk)", "head ClientboundLevelChunkPacketData/extractChunkData(FriendlyByteBuf, LevelChunk)", """
            // Paper start - Anti-Xray - Add chunk packet info
            @Deprecated public static void extractChunkData(FriendlyByteBuf buf, LevelChunk chunk) { ClientboundLevelChunkPacketData.extractChunkData(buf, chunk, null); } // Notice for updates: Please make sure this function isn't used anywhere
            public static void extractChunkData(FriendlyByteBuf buf, LevelChunk chunk, com.destroystokyo.paper.antixray.ChunkPacketInfo<net.minecraft.world.level.block.state.BlockState> chunkPacketInfo) {
        """);
        source.replace("ClientboundLevelChunkPacketData/extractChunkData(FriendlyByteBuf, LevelChunk)/call write", """
                    levelChunkSection.write(buf, chunkPacketInfo);
                    // Paper end
        """);
        source.insert("before ClientboundLevelChunkPacketData/BlockEntityInfo/create(BlockEntity)/i", """
                    if (blockEntity instanceof net.minecraft.world.level.block.entity.SkullBlockEntity) { net.minecraft.world.level.block.entity.SkullBlockEntity.sanitizeTileEntityUUID(compoundTag); } // Paper
        """);
        source.insert("after ClientboundLevelChunkPacketData/BlockEntityInfo/create(BlockEntity)/i", """
                    blockEntity.sanitizeSentNbt(compoundTag); // Paper - Sanitize sent data
        """);
    }
}
