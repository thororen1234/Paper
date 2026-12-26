package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutMapChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use com", """
        import com.destroystokyo.paper.antixray.ChunkPacketInfo; // Paper - Anti-Xray - Add chunk packet info
        """);
        source.insert("after access block", """
        import net.minecraft.world.level.block.entity.TileEntitySkull;
        import net.minecraft.world.level.block.state.IBlockData;
        """);
        source.replace("after PacketPlayOutMapChunk/e", "after PacketPlayOutMapChunk/f", """
            private byte[] f; private byte[] getData() { return this.f; } // Paper - OBFHELPER
        """);
        source.replace("tail PacketPlayOutMapChunk/<init>()", "head PacketPlayOutMapChunk/<init>()", """
            // Paper start - Async-Anti-Xray - Set the ready flag to true
            private volatile boolean ready; // Paper - Async-Anti-Xray - Ready flag for the network manager
            public PacketPlayOutMapChunk() {
                this.ready = true;
            }
            // Paper end
        """);
        source.replace("before PacketPlayOutMapChunk/<init>(Chunk, int)", "head PacketPlayOutMapChunk/<init>(Chunk, int)", """
            // Paper start
            private final java.util.List<Packet> extraPackets = new java.util.ArrayList<>();
            private static final int TE_LIMIT = Integer.getInteger("Paper.excessiveTELimit", 750);

            @Override
            public java.util.List<Packet> getExtraPackets() {
                return extraPackets;
            }
            // Paper end
            // Paper start - Anti-Xray - Add chunk packet info
            @Deprecated public PacketPlayOutMapChunk(Chunk chunk, int i) { this(chunk, i, true); } // Notice for updates: Please make sure this constructor isn't used anywhere
            public PacketPlayOutMapChunk(Chunk chunk, int i, boolean modifyBlocks) {
                ChunkPacketInfo<IBlockData> chunkPacketInfo = modifyBlocks ? chunk.world.chunkPacketBlockController.getChunkPacketInfo(this, chunk, i) : null;
                // Paper end
        """);
        source.replace("PacketPlayOutMapChunk/<init>(Chunk, int)/call j", """
                // Paper start - Anti-Xray - Add chunk packet info
                if (chunkPacketInfo != null) {
                    chunkPacketInfo.setData(this.getData());
                }
                this.c = this.writeChunk(new PacketDataSerializer(this.j()), chunk, i, chunkPacketInfo);
                // Paper end
        """);
        source.insert("after PacketPlayOutMapChunk/<init>(Chunk, int)/call entrySet", """
                int totalTileEntities = 0; // Paper
        """);
        source.insert("after PacketPlayOutMapChunk/<init>(Chunk, int)/and", """
                        // Paper start - improve oversized chunk data packet handling
                        if (++totalTileEntities > TE_LIMIT) {
                            PacketPlayOutTileEntityData updatePacket = tileentity.getUpdatePacket();
                            if (updatePacket != null) {
                                this.extraPackets.add(updatePacket);
                                continue;
                            }
                        }
                        // Paper end
        """);
        source.insert("after PacketPlayOutMapChunk/<init>(Chunk, int)/nbttagcompound", """
                        if (tileentity instanceof TileEntitySkull) { TileEntitySkull.sanitizeTileEntityUUID(nbttagcompound); } // Paper
        """);
        source.insert("after PacketPlayOutMapChunk/<init>(Chunk, int)/block [5/6]", """
                chunk.world.chunkPacketBlockController.modifyBlocks(this, chunkPacketInfo); // Paper - Anti-Xray - Modify blocks
            }
        """);
        source.insert("tail PacketPlayOutMapChunk/<init>(Chunk, int)", """
            // Paper start - Async-Anti-Xray - Getter and Setter for the ready flag
            @Override
            public boolean isReady() {
                return this.ready;
        """);
        source.insert("after PacketPlayOutMapChunk/<init>(Chunk, int)", """

            public void setReady(boolean ready) {
                this.ready = ready;
            }
            // Paper end
        """);
        source.replace("before PacketPlayOutMapChunk/a(PacketDataSerializer)/greater_than", "before PacketPlayOutMapChunk/a(PacketDataSerializer)/throw", """
                if (i > 2097152) { // Paper - if this changes, update PacketEncoder
        """);
        source.replace("before PacketPlayOutMapChunk/a(PacketDataSerializer, Chunk, int)", "head PacketPlayOutMapChunk/a(PacketDataSerializer, Chunk, int)", """
            // Paper start - Anti-Xray - Add chunk packet info
            @Deprecated public int writeChunk(PacketDataSerializer packetDataSerializer, Chunk chunk, int chunkSectionSelector) { return this.a(packetDataSerializer, chunk, chunkSectionSelector); } // OBFHELPER // Notice for updates: Please make sure this method isn't used anywhere
            @Deprecated public int a(PacketDataSerializer packetdataserializer, Chunk chunk, int i) { return this.writeChunk(packetdataserializer, chunk, i, null); } // Notice for updates: Please make sure this method isn't used anywhere
            public int writeChunk(PacketDataSerializer packetDataSerializer, Chunk chunk, int chunkSectionSelector, ChunkPacketInfo<IBlockData> chunkPacketInfo) { return this.a(packetDataSerializer, chunk, chunkSectionSelector, chunkPacketInfo); } // OBFHELPER
            public int a(PacketDataSerializer packetdataserializer, Chunk chunk, int i, ChunkPacketInfo<IBlockData> chunkPacketInfo) {
                // Paper end
        """);
        source.replace("PacketPlayOutMapChunk/a(PacketDataSerializer, Chunk, int)/call b", """
                        chunksection.writeChunkSection(packetdataserializer, chunkPacketInfo); // Paper - Anti-Xray - Add chunk packet info
        """);
    }
}
