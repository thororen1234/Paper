package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkProviderHell implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ChunkProviderHell/b(int, int, ChunkSnapshot)/l1", "after ChunkProviderHell/b(int, int, ChunkSnapshot)/call nextInt", """
                            // PaperSpigot start - Configurable flat bedrock worldgen
                            if (l1 < 127 - (h.paperSpigotConfig.generateFlatBedrock ? 0 : this.j.nextInt(5)) &&
                                    l1 > (h.paperSpigotConfig.generateFlatBedrock ? 0 : this.j.nextInt(5))) {
                            // PaperSpigot end
        """);
        source.replace("after ChunkProviderHell/getOrCreateChunk(int, int)/call b", "after ChunkProviderHell/getOrCreateChunk(int, int)/parenthesized", """
                if (this.h.paperSpigotConfig.generateCaves) this.C.a(this, this.h, i, j, chunksnapshot); // PaperSpigot
                if (this.i && this.h.paperSpigotConfig.generateFortress) { // PaperSpigot
        """);
        source.replace("head ChunkProviderHell/recreateStructures(Chunk, int, int)", "tail ChunkProviderHell/recreateStructures(Chunk, int, int)", """
                if (this.h.paperSpigotConfig.generateFortress) this.B.a(this, this.h, i, j, (ChunkSnapshot) null); // PaperSpigot
        """);
    }
}
