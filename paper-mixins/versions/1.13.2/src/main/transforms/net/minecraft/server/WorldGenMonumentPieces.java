package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenMonumentPieces implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after WorldGenMonumentPieces/WorldGenMonumentPiece/f", "after WorldGenMonumentPieces/WorldGenMonumentPiece/g", """
                protected static final Set<Block> g = ImmutableSet.<Block>builder().add(Blocks.ICE).add(Blocks.PACKED_ICE).add(Blocks.BLUE_ICE).add(WorldGenMonumentPieces.WorldGenMonumentPiece.f.getBlock()).build(); // Paper - decompile fix
        """);
        source.replace("after WorldGenMonumentPieces/WorldGenMonumentPiece/a(GeneratorAccess, StructureBoundingBox, int, int, int)/parenthesized", "after WorldGenMonumentPieces/WorldGenMonumentPiece/a(GeneratorAccess, StructureBoundingBox, int, int, int)/entityguardianelder", """
                        EntityGuardianElder entityguardianelder = EntityTypes.ELDER_GUARDIAN.create(generatoraccess.getMinecraftWorld()); // Paper
        """);
    }
}
