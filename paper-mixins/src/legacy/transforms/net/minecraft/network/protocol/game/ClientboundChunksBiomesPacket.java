package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundChunksBiomesPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head ClientboundChunksBiomesPacket/ChunkBiomeData/extractChunkData(FriendlyByteBuf, LevelChunk)", """
                    int chunkSectionIndex = 0; // Paper - Anti-Xray
        """);
        //? if >= 1.21.4 {
        source.replace("ClientboundChunksBiomesPacket/ChunkBiomeData/extractChunkData(FriendlyByteBuf, LevelChunk)/call write", """
                        levelChunkSection.getBiomes().write(buffer, null, chunkSectionIndex); // Paper - Anti-Xray
                        chunkSectionIndex++; // Paper - Anti-Xray
        """);
        //?} else if >= 1.21.3 {
        /*source.replace("ClientboundChunksBiomesPacket/ChunkBiomeData/extractChunkData(FriendlyByteBuf, LevelChunk)/use buf", """
                        levelChunkSection.getBiomes().write(buf, null, chunkSectionIndex); // Paper - Anti-Xray
                        chunkSectionIndex++; // Paper - Anti-Xray
        """);
        *///?} else {
        /*source.replace("ClientboundChunksBiomesPacket/ChunkBiomeData/extractChunkData(FriendlyByteBuf, LevelChunk)/call write", """
                        levelChunkSection.getBiomes().write(buf, null, chunkSectionIndex); // Paper - Anti-Xray
                        chunkSectionIndex++; // Paper - Anti-Xray
        """);
        *///?}
    }
}
