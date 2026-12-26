package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutMapChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use com", """
        import com.destroystokyo.paper.antixray.ChunkPacketInfo; // Paper - Anti-Xray
        """);
        source.replace("after PacketPlayOutMapChunk/c", "after PacketPlayOutMapChunk/d", """
            private byte[] d; private byte[] getData() { return this.d; } // Paper - OBFHELPER
        """);
        source.insert("after PacketPlayOutMapChunk/f", """
            private volatile boolean ready = false; // Paper - Async-Anti-Xray - Ready flag for the network manager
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
            public java.util.List<Packet> getExtraPackets() {
                return extraPackets;
            }
            // Paper end
        """);
        source.insert("head PacketPlayOutMapChunk/<init>(Chunk, int)", """
                ChunkPacketInfo<IBlockData> chunkPacketInfo = chunk.world.chunkPacketBlockController.getChunkPacketInfo(this, chunk, i); // Paper - Anti-Xray - Add chunk packet info
        """);
        source.replace("PacketPlayOutMapChunk/<init>(Chunk, int)/call h", """

                // Paper start - Anti-Xray - Add chunk packet info
                if (chunkPacketInfo != null) {
                    chunkPacketInfo.setData(this.getData());
                }
                // Paper end

                this.c = this.writeChunk(new PacketDataSerializer(this.h()), chunk, flag, i, chunkPacketInfo); // Paper - Anti-Xray - Add chunk packet info
        """);
        source.insert("after PacketPlayOutMapChunk/<init>(Chunk, int)/iterator", """
                int totalSigns = 0; // Paper
        """);
        source.insert("after PacketPlayOutMapChunk/<init>(Chunk, int)/and", """
                        // Paper start - send signs separately
                        if (tileentity instanceof TileEntitySign) {
                            if (SKIP_EXCESSIVE_SIGNS_LIMIT < 0 || ++totalSigns < SKIP_EXCESSIVE_SIGNS_LIMIT) {
                                extraPackets.add(tileentity.getUpdatePacket());
                            }
                            continue;
                        }
                        // Paper end

        """);
        source.insert("after PacketPlayOutMapChunk/<init>(Chunk, int)/call aa_", """
                        if (tileentity instanceof TileEntitySkull) { TileEntitySkull.sanitizeTileEntityUUID(nbttagcompound); } // Paper
        """);
        source.insert("tail PacketPlayOutMapChunk/<init>(Chunk, int)", """
                chunk.world.chunkPacketBlockController.modifyBlocks(this, chunkPacketInfo); // Paper - Anti-Xray - Modify blocks
        """);
        source.insert("after PacketPlayOutMapChunk/<init>(Chunk, int)", """

            // Paper start - Async-Anti-Xray - Getter and Setter for the ready flag
            public boolean isReady() {
                return this.ready;
            }

            public void setReady(boolean ready) {
                this.ready = ready;
            }
            // Paper end
        """);
        source.replace("before PacketPlayOutMapChunk/a(PacketDataSerializer)/if", "before PacketPlayOutMapChunk/a(PacketDataSerializer)/throw", """
                if (i > 2097152) { // Paper - if this changes, update PacketEncoder
        """);
        source.insert("before PacketPlayOutMapChunk/a(PacketDataSerializer, Chunk, boolean, int)", """
            // Paper start - Anti-Xray - Support default methods
            public int writeChunk(PacketDataSerializer packetDataSerializer, Chunk chunk, boolean writeSkyLightArray, int chunkSectionSelector) { return this.a(packetDataSerializer, chunk, writeSkyLightArray, chunkSectionSelector); }
        """);
        source.insert("head PacketPlayOutMapChunk/a(PacketDataSerializer, Chunk, boolean, int)", """
                return this.a(packetdataserializer, chunk, flag, i, null);
            }
            // Paper end

            public int writeChunk(PacketDataSerializer packetDataSerializer, Chunk chunk, boolean writeSkyLightArray, int chunkSectionSelector, ChunkPacketInfo<IBlockData> chunkPacketInfo) { return this.a(packetDataSerializer, chunk, writeSkyLightArray, chunkSectionSelector, chunkPacketInfo); } // Paper - OBFHELPER // Paper - Anti-Xray - Add chunk packet info
            public int a(PacketDataSerializer packetdataserializer, Chunk chunk, boolean flag, int i, ChunkPacketInfo<IBlockData> chunkPacketInfo) { // Paper - Anti-Xray - Add chunk packet info
        """);
        source.replace("PacketPlayOutMapChunk/a(PacketDataSerializer, Chunk, boolean, int)/call b", """
                        chunksection.getBlocks().writeDataPaletteBlock(packetdataserializer, chunkPacketInfo, k); // Paper - Anti-Xray - Add chunk packet info
        """);
        source.replace("PacketPlayOutMapChunk/a(PacketDataSerializer, Chunk, boolean, int)/type_cast", """
                        packetdataserializer.writeInt(IRegistry.BIOME.a(abiomebase[l])); // Paper - Decompile fix
        """);
    }
}
