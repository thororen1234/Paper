package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutMapChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PacketPlayOutMapChunk", """
        // Paper start
        import com.destroystokyo.paper.antixray.PacketPlayOutMapChunkInfo; // Anti-Xray
        // Paper end

        """);
        source.insert("after PacketPlayOutMapChunk/f", """
            private volatile boolean ready = false; // Paper - Async-Anti-Xray - Ready flag for the network manager
        """);
        source.replace("tail PacketPlayOutMapChunk/<init>()", "head PacketPlayOutMapChunk/<init>()", """
            // Paper start - Async-Anti-Xray - Set the ready flag to true
            public PacketPlayOutMapChunk() {
                this.ready = true;
            }
            // Paper end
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
                PacketPlayOutMapChunkInfo packetPlayOutMapChunkInfo = chunk.world.chunkPacketBlockController.getPacketPlayOutMapChunkInfo(this, chunk, i); // Paper - Anti-Xray - Add chunk packet info
        """);
        source.replace("PacketPlayOutMapChunk/<init>(Chunk, int)/call g", """

                // Paper start - Anti-Xray - Add chunk packet info
                if (packetPlayOutMapChunkInfo != null) {
                    packetPlayOutMapChunkInfo.setData(this.d);
                }
                // Paper end

                this.c = this.writeChunk(new PacketDataSerializer(this.g()), chunk, flag, i, packetPlayOutMapChunkInfo); // Paper - Anti-Xray - Add chunk packet info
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
        source.insert("tail PacketPlayOutMapChunk/<init>(Chunk, int)", """
                chunk.world.chunkPacketBlockController.modifyBlocks(this, packetPlayOutMapChunkInfo); // Paper - Anti-Xray - Modify blocks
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
        source.insert("before PacketPlayOutMapChunk/a(PacketDataSerializer, Chunk, boolean, int)", """
            // Paper start - Anti-Xray - Support default method
            public int writeChunk(PacketDataSerializer packetDataSerializer, Chunk chunk, boolean writeSkyLightArray, int chunkSectionSelector) { return this.a(packetDataSerializer, chunk, writeSkyLightArray, chunkSectionSelector); } // OBFHELPER
        """);
        source.insert("head PacketPlayOutMapChunk/a(PacketDataSerializer, Chunk, boolean, int)", """
                return this.a(packetdataserializer, chunk, flag, i, null);
            }
            // Paper end

            public int writeChunk(PacketDataSerializer packetDataSerializer, Chunk chunk, boolean writeSkyLightArray, int chunkSectionSelector, PacketPlayOutMapChunkInfo packetPlayOutMapChunkInfo) { return this.a(packetDataSerializer, chunk, writeSkyLightArray, chunkSectionSelector, packetPlayOutMapChunkInfo); } // Paper - Anti-Xray - OBFHELPER
            public int a(PacketDataSerializer packetdataserializer, Chunk chunk, boolean flag, int i, PacketPlayOutMapChunkInfo packetPlayOutMapChunkInfo) { // Paper - Anti-Xray - Add chunk packet info
        """);
        source.replace("PacketPlayOutMapChunk/a(PacketDataSerializer, Chunk, boolean, int)/call b", """
                        chunksection.getBlocks().writeBlocks(packetdataserializer, packetPlayOutMapChunkInfo, k); // Paper - Anti-Xray - Add chunk packet info
        """);
    }
}
