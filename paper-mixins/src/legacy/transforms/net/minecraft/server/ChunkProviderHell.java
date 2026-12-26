package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkProviderHell implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ChunkProviderHell/b(int, int, ChunkSnapshot)/l1", "after ChunkProviderHell/b(int, int, ChunkSnapshot)/call nextInt", """
                            // Paper start - Configurable flat bedrock worldgen
                            if (l1 < 127 - (n.paperConfig.generateFlatBedrock ? 0 : this.p.nextInt(5)) &&
                                    l1 > (n.paperConfig.generateFlatBedrock ? 0 : this.p.nextInt(5))) {
                                // Paper end
        """);
        source.replace("head ChunkProviderHell/recreateStructures(Chunk, int, int)", "tail ChunkProviderHell/recreateStructures(Chunk, int, int)",
        //? if >= 1.10.2 {
            """
                if (this.n.paperConfig.generateFortress) this.I.a(this.n, i, j, (ChunkSnapshot) null);
        """);
        //?} else {
        /*    """
                if (this.n.paperConfig.generateFortress) this.H.a(this.n, i, j, (ChunkSnapshot) null); // Paper
        """);
        *///?}
    }
}
