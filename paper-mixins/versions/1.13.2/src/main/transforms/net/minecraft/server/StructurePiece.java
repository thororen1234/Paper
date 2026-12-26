package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructurePiece implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after StructurePiece/o", "after StructurePiece/d", """
            private static final Set<Block> d = ImmutableSet.<Block>builder().add(Blocks.NETHER_BRICK_FENCE).add(Blocks.TORCH).add(Blocks.WALL_TORCH).add(Blocks.OAK_FENCE).add(Blocks.SPRUCE_FENCE).add(Blocks.DARK_OAK_FENCE).add(Blocks.ACACIA_FENCE).add(Blocks.BIRCH_FENCE).add(Blocks.JUNGLE_FENCE).add(Blocks.LADDER).add(Blocks.IRON_BARS).build(); // Paper - decompile error
        """);
        source.insert("head StructurePiece/a(List<StructurePiece>, StructureBoundingBox)", """
                StructurePiece structurepiece; // Paper
                synchronized (list) { // Paper - synchronize main structure list
        """);
        source.replace("StructurePiece/a(List<StructurePiece>, StructureBoundingBox)/structurepiece", """
                //StructurePiece structurepiece; // Paper - move up
        """);
        source.replace("after StructurePiece/a(List<StructurePiece>, StructureBoundingBox)/call d", "before StructurePiece/a(List<StructurePiece>, StructureBoundingBox)/return [2/2]", """
                } // Paper
        """);
    }
}
