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
        source.replace(
            //? if >= 1.21.3 {
            "before ClientboundLevelChunkWithLightPacket/<init>(LevelChunk, LevelLightEngine, BitSet, BitSet)", "after ClientboundLevelChunkWithLightPacket/<init>(LevelChunk, LevelLightEngine, BitSet, BitSet)/chunk",
            //?} else {
            /*"before ClientboundLevelChunkWithLightPacket/<init>(LevelChunk, LevelLightEngine, BitSet, BitSet)", "head ClientboundLevelChunkWithLightPacket/<init>(LevelChunk, LevelLightEngine, BitSet, BitSet)",
            *///?}
            """
            @Override
            public boolean isReady() {
                return this.ready;
            }

            public void setReady(boolean ready) {
                this.ready = ready;
            }
            // Paper end

            // Paper start - Anti-Xray - Add chunk packet info
            @Deprecated @io.papermc.paper.annotation.DoNotUse public ClientboundLevelChunkWithLightPacket(LevelChunk chunk, LevelLightEngine lightProvider, @Nullable BitSet skyBits, @Nullable BitSet blockBits) { this(chunk, lightProvider, skyBits, blockBits, true); }
            public ClientboundLevelChunkWithLightPacket(LevelChunk chunk, LevelLightEngine lightProvider, @Nullable BitSet skyBits, @Nullable BitSet blockBits, boolean modifyBlocks) {
        """);
        source.replace(
            //? if >= 1.21.3 {
            "ClientboundLevelChunkWithLightPacket/<init>(LevelChunk, LevelLightEngine, BitSet, BitSet)/access chunkData",
            //?} else {
            /*"ClientboundLevelChunkWithLightPacket/<init>(LevelChunk, LevelLightEngine, BitSet, BitSet)/new ClientboundLevelChunkPacketData",
            *///?}
            """
                com.destroystokyo.paper.antixray.ChunkPacketInfo<net.minecraft.world.level.block.state.BlockState> chunkPacketInfo = modifyBlocks ? chunk.getLevel().chunkPacketBlockController.getChunkPacketInfo(this, chunk) : null;
                this.chunkData = new ClientboundLevelChunkPacketData(chunk, chunkPacketInfo);
                // Paper end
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
