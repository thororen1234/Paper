package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundLevelChunkWithLightPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ClientboundLevelChunkWithLightPacket/call composite", """
            // Paper start - Async-Anti-Xray - Ready flag for the connection, add chunk packet info
            @Override
            public boolean isReady() {
                return this.chunkData.isReady();
            }

            public void setReady(final boolean ready) {
                this.chunkData.setReady(ready);
            }
            // Paper end - Async-Anti-Xray - Ready flag for the connection, add chunk packet info
        """);
        source.insert("before ClientboundLevelChunkWithLightPacket/<init>(LevelChunk, LevelLightEngine, BitSet, BitSet)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Anti-Xray
        """);
        source.insert("before ClientboundLevelChunkWithLightPacket/<init>(LevelChunk, LevelLightEngine, BitSet, BitSet)/call getPos", """
                // Paper start - Anti-Xray
                this(levelChunk, lightEngine, skyChangedLightSectionFilter, blockChangedLightSectionFilter, true);
            }
            public ClientboundLevelChunkWithLightPacket(
                final LevelChunk levelChunk,
                final LevelLightEngine lightEngine,
                final @Nullable BitSet skyChangedLightSectionFilter,
                final @Nullable BitSet blockChangedLightSectionFilter,
                final boolean modifyBlocks
            ) {
                // Paper end - Anti-Xray
        """);
        source.insert("before ClientboundLevelChunkWithLightPacket/<init>(LevelChunk, LevelLightEngine, BitSet, BitSet)/call this", """
                io.papermc.paper.antixray.ChunkPacketInfo<net.minecraft.world.level.block.state.BlockState> chunkPacketInfo = modifyBlocks ? levelChunk.getLevel().chunkPacketBlockController.getChunkPacketInfo(levelChunk) : null; // Paper - Anti-Xray
        """);
        source.replace("ClientboundLevelChunkWithLightPacket/<init>(LevelChunk, LevelLightEngine, BitSet, BitSet)/new ClientboundLevelChunkPacketData", """
                    new ClientboundLevelChunkPacketData(levelChunk, chunkPacketInfo), // Paper - Anti-Xray
        """);
        source.insert("after ClientboundLevelChunkWithLightPacket/<init>(LevelChunk, LevelLightEngine, BitSet, BitSet)/call this", """
                // Paper start - Anti-Xray - Modify blocks
                if (chunkPacketInfo != null) {
                    chunkPacketInfo.setChunkPacket(this);
                    this.setReady(false);
                }
                levelChunk.getLevel().chunkPacketBlockController.modifyBlocks(this, chunkPacketInfo);
                // Paper end - Anti-Xray - Modify blocks
        """);
        source.insert("after ClientboundLevelChunkWithLightPacket/handle(ClientGamePacketListener)", """

            // Paper start - Handle oversized block entities in chunks
            @Override
            public java.util.List<Packet<?>> getExtraPackets() {
                return this.chunkData.getExtraPackets();
            }
            // Paper end - Handle oversized block entities in chunks
        """);
    }
}
