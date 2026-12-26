package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.structures;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NetherFortressStructure implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("NetherFortressStructure/generatePieces(StructurePiecesBuilder, Structure.GenerationContext)/builder", """
            private static synchronized void generatePieces(final StructurePiecesBuilder builder, final Structure.GenerationContext context) { // Paper - Synchronize structure generation; NetherFortressPieces has mutable static piece weights shared by all worlds
        """);
    }
}
