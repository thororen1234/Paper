package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundLevelChunkWithLightPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ClientboundLevelChunkWithLightPacket/lightData", """
            // Paper start - Async-Anti-Xray - Ready flag for the connection
            private volatile boolean ready;
        """);
        source.replace("before ClientboundLevelChunkWithLightPacket/<init>(LevelChunk, LevelLightEngine, BitSet, BitSet, boolean)", "head ClientboundLevelChunkWithLightPacket/<init>(LevelChunk, LevelLightEngine, BitSet, BitSet, boolean)", """
            @Override
            public boolean isReady() {
                return this.ready;
            }

            public void setReady(boolean ready) {
                this.ready = ready;
            }
            // Paper end

            // Paper start - Anti-Xray - Add chunk packet info
            @Deprecated public ClientboundLevelChunkWithLightPacket(LevelChunk chunk, LevelLightEngine lightProvider, @Nullable BitSet skyBits, @Nullable BitSet blockBits, boolean nonEdge) { this(chunk, lightProvider, skyBits, blockBits, nonEdge, true); } // Notice for updates: Please make sure this constructor isn't used anywhere
            public ClientboundLevelChunkWithLightPacket(LevelChunk chunk, LevelLightEngine lightProvider, @Nullable BitSet skyBits, @Nullable BitSet blockBits, boolean nonEdge, boolean modifyBlocks) {
                com.destroystokyo.paper.antixray.ChunkPacketInfo<net.minecraft.world.level.block.state.BlockState> chunkPacketInfo = modifyBlocks ? chunk.getLevel().chunkPacketBlockController.getChunkPacketInfo(this, chunk) : null;
        """);
        source.replace("ClientboundLevelChunkWithLightPacket/<init>(LevelChunk, LevelLightEngine, BitSet, BitSet, boolean)/new ClientboundLevelChunkPacketData", """
                this.chunkData = new ClientboundLevelChunkPacketData(chunk, chunkPacketInfo);
                // Paper end
        """);
        source.insert("tail ClientboundLevelChunkWithLightPacket/<init>(LevelChunk, LevelLightEngine, BitSet, BitSet, boolean)", """
                chunk.getLevel().chunkPacketBlockController.modifyBlocks(this, chunkPacketInfo); // Paper - Anti-Xray - Modify blocks
        """);
        source.insert("tail ClientboundLevelChunkWithLightPacket", """

            // Paper start - handle over-sized TE packets
            @Override
            public java.util.List<Packet> getExtraPackets() {
                return this.chunkData.getExtraPackets();
            }
            // Paper end
        """);
    }
}
