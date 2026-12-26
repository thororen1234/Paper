package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutMapChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use com", """
        import com.destroystokyo.paper.antixray.ChunkPacketInfo; // Paper - Anti-Xray
        """);
        source.replace("after PacketPlayOutMapChunk/d", "after PacketPlayOutMapChunk/e", """
            private byte[] e; private byte[] getData() { return this.e; } // Paper - OBFHELPER
        """);
        source.insert("after PacketPlayOutMapChunk/g", """
            private volatile boolean ready; // Paper - Async-Anti-Xray - Ready flag for the network manager
        """);
        source.replace("tail PacketPlayOutMapChunk/<init>()", "head PacketPlayOutMapChunk/<init>()", """
            public PacketPlayOutMapChunk() {
                this.ready = true; // Paper - Async-Anti-Xray - Set the ready flag to true
            }
        """);
        source.insert("before PacketPlayOutMapChunk/<init>(Chunk, int)", """
            // Paper start
            private final java.util.List<Packet> extraPackets = new java.util.ArrayList<>();
            private static final int SKIP_EXCESSIVE_SIGNS_LIMIT = Integer.getInteger("Paper.excessiveSignsLimit", 500);

            @Override
            public java.util.List<Packet> getExtraPackets() {
                return extraPackets;
            }
            // Paper end
        """);
        source.insert("head PacketPlayOutMapChunk/<init>(Chunk, int)", """
                // Paper start - add forceLoad param
                this(chunk, i, false);
            }
            public PacketPlayOutMapChunk(Chunk chunk, int i, boolean forceLoad) {
                // Paper end
                ChunkPacketInfo<IBlockData> chunkPacketInfo = chunk.world.chunkPacketBlockController.getChunkPacketInfo(this, chunk, i, forceLoad); // Paper - Anti-Xray - Add chunk packet info
        """);
        source.replace("PacketPlayOutMapChunk/<init>(Chunk, int)/call i", """
                // Paper start - Anti-Xray - Add chunk packet info
                if (chunkPacketInfo != null) {
                    chunkPacketInfo.setData(this.getData());
                }
                // Paper end
                this.c = this.writeChunk(new PacketDataSerializer(this.i()), chunk, i, chunkPacketInfo); // Paper - Anti-Xray - Add chunk packet info
        """);
        source.insert("after PacketPlayOutMapChunk/<init>(Chunk, int)/call entrySet", """
                int totalSigns = 0; // Paper
        """);
        source.insert("after PacketPlayOutMapChunk/<init>(Chunk, int)/and", """
                        // Paper start - send signs separately
                        if (tileentity instanceof TileEntitySign) {
                            if (SKIP_EXCESSIVE_SIGNS_LIMIT < 0 || ++totalSigns < SKIP_EXCESSIVE_SIGNS_LIMIT) {
                                this.extraPackets.add(tileentity.getUpdatePacket());
                            }
                            continue;
                        }
                        // Paper end
        """);
        source.insert("after PacketPlayOutMapChunk/<init>(Chunk, int)/nbttagcompound", """
                        if (tileentity instanceof TileEntitySkull) { TileEntitySkull.sanitizeTileEntityUUID(nbttagcompound); } // Paper
        """);
        source.insert("after PacketPlayOutMapChunk/<init>(Chunk, int)/block [4/5]", """
                chunk.world.chunkPacketBlockController.modifyBlocks(this, chunkPacketInfo, forceLoad, null); // Paper - Anti-Xray - Modify blocks
            }
        """);
        source.insert("tail PacketPlayOutMapChunk/<init>(Chunk, int)", """
            // Paper start - Async-Anti-Xray - Getter and Setter for the ready flag
            public boolean isReady() {
                return this.ready;
        """);
        source.insert("after PacketPlayOutMapChunk/<init>(Chunk, int)", """

            public void setReady(boolean ready) {
                this.ready = ready;
            }
            // Paper end
        """);
        source.replace("before PacketPlayOutMapChunk/a(PacketDataSerializer)/if", "before PacketPlayOutMapChunk/a(PacketDataSerializer)/throw", """
                if (i > 2097152) { // Paper - if this changes, update PacketEncoder
        """);
        source.insert("before PacketPlayOutMapChunk/a(PacketDataSerializer, Chunk, int)", """
            public int writeChunk(PacketDataSerializer packetDataSerializer, Chunk chunk, int chunkSectionSelector) { return this.a(packetDataSerializer, chunk, chunkSectionSelector); } // Paper - OBFHELPER
        """);
        source.insert("head PacketPlayOutMapChunk/a(PacketDataSerializer, Chunk, int)", """
                // Paper start - Add parameter
                return this.writeChunk(packetdataserializer, chunk, i, null);
            }
            public int writeChunk(PacketDataSerializer packetdataserializer, Chunk chunk, int i, ChunkPacketInfo<IBlockData> chunkPacketInfo) {
                // Paper end
        """);
        source.replace("PacketPlayOutMapChunk/a(PacketDataSerializer, Chunk, int)/call b", """
                        packetdataserializer.writeShort(chunksection.nonEmptyBlockCount); // Paper - Anti-Xray - Add chunk packet info
                        chunksection.getBlocks().writeDataPaletteBlock(packetdataserializer, chunkPacketInfo, k); // Paper - Anti-Xray - Add chunk packet info
        """);
        source.replace("PacketPlayOutMapChunk/a(PacketDataSerializer, Chunk, int)/call a", """
                        packetdataserializer.writeInt(IRegistry.BIOME.a(abiomebase[l])); // Paper - decompile fix
        """);
    }
}
