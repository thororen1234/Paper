package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.structures;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StrongholdStructure implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StrongholdStructure/generatePieces(StructurePiecesBuilder, Structure.GenerationContext)/builder", """
            private static synchronized void generatePieces(final StructurePiecesBuilder builder, final Structure.GenerationContext context) { // Paper - Synchronize structure generation; StrongholdPieces has mutable static state shared by all worlds
        """);
    }
}
