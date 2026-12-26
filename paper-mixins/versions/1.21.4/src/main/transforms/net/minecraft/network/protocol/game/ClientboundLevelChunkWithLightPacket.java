package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundLevelChunkWithLightPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ClientboundLevelChunkWithLightPacket/lightData", """
            // Paper start - Async-Anti-Xray - Ready flag for the connection, add chunk packet info
            private volatile boolean ready;
        """);
        source.insert("before ClientboundLevelChunkWithLightPacket/<init>(LevelChunk, LevelLightEngine, BitSet, BitSet)", """
            @Override
            public boolean isReady() {
                return this.ready;
            }

            public void setReady(final boolean ready) {
                this.ready = ready;
            }

            @Deprecated @io.papermc.paper.annotation.DoNotUse
        """);
        source.insert("head ClientboundLevelChunkWithLightPacket/<init>(LevelChunk, LevelLightEngine, BitSet, BitSet)", """
                this(chunk, lightEngine, skyLight, blockLight, true);
            }
            public ClientboundLevelChunkWithLightPacket(LevelChunk chunk, LevelLightEngine lightEngine, @Nullable BitSet skyLight, @Nullable BitSet blockLight, boolean modifyBlocks) {
                // Paper end - Anti-Xray
        """);
        source.replace("ClientboundLevelChunkWithLightPacket/<init>(LevelChunk, LevelLightEngine, BitSet, BitSet)/access chunkData", """
                io.papermc.paper.antixray.ChunkPacketInfo<net.minecraft.world.level.block.state.BlockState> chunkPacketInfo = modifyBlocks ? chunk.getLevel().chunkPacketBlockController.getChunkPacketInfo(this, chunk) : null; // Paper - Ant-Xray
                this.chunkData = new ClientboundLevelChunkPacketData(chunk, chunkPacketInfo); // Paper - Anti-Xray
        """);
        source.insert("tail ClientboundLevelChunkWithLightPacket/<init>(LevelChunk, LevelLightEngine, BitSet, BitSet)", """
                chunk.getLevel().chunkPacketBlockController.modifyBlocks(this, chunkPacketInfo); // Paper - Anti-Xray - Modify blocks
        """);
        source.insert("tail ClientboundLevelChunkWithLightPacket", """

            // Paper start - Handle oversized block entities in chunks
            @Override
            public java.util.List<Packet<?>> getExtraPackets() {
                return this.chunkData.getExtraPackets();
            }
            // Paper end - Handle oversized block entities in chunks
        """);
    }
}
