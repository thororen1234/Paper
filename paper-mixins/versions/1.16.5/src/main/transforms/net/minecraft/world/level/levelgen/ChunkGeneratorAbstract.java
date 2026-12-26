package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkGeneratorAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access StructurePiece", """
        import net.minecraft.world.level.levelgen.structure.StructureStart;
        """);
        source.replace("after ChunkGeneratorAbstract/d", "before ChunkGeneratorAbstract/i [2/3]", """
            private static final float[] i = (float[]) SystemUtils.a((new float[13824]), (afloat) -> { // CraftBukkit - decompile error
        """);
        source.replace("after ChunkGeneratorAbstract/i [1/3]", "before ChunkGeneratorAbstract/i [3/3]", """
            private static final float[] j = (float[]) SystemUtils.a((new float[25]), (afloat) -> { // CraftBukkit - decompile error
        """);
        source.insert("after ChunkGeneratorAbstract/a(double[], int, int)/if [3/6]", """
                            // CraftBukkit start - fix MC-54738
                            if (f6 < -1.8F) {
                                f6 = -1.8F;
                            }
                            // CraftBukkit end
        """);
        source.replace("before ChunkGeneratorAbstract/a(IChunkAccess, Random)/k", "after ChunkGeneratorAbstract/a(IChunkAccess, Random)/l", """
                int k = generatorsettingbase.f(); final int floorHeight = k; // Paper
                int l = this.x - 1 - generatorsettingbase.e(); final int roofHeight = l; // Paper
        """);
        source.replace("after ChunkGeneratorAbstract/a(IChunkAccess, Random)/prefix_increment", "head ChunkGeneratorAbstract/a(IChunkAccess, Random)/block [6/9]", """
                                if (i1 <= (ichunkaccess.generateFlatBedrock() ? roofHeight : random.nextInt(5))) { // Paper - Configurable flat bedrock roof
        """);
        source.replace("after ChunkGeneratorAbstract/a(IChunkAccess, Random)/prefix_decrement", "head ChunkGeneratorAbstract/a(IChunkAccess, Random)/block [9/9]", """
                                if (i1 <= (ichunkaccess.generateFlatBedrock() ? floorHeight : random.nextInt(5))) { // Paper - Configurable flat bedrock floor
        """);
        source.replace("before ChunkGeneratorAbstract/buildNoise(GeneratorAccess, StructureManager, IChunkAccess)/call forEach", "before ChunkGeneratorAbstract/buildNoise(GeneratorAccess, StructureManager, IChunkAccess)/iterator1", """
                    for (StructureStart<?> structurestart : structuremanager.getFeatureStarts(SectionPosition.a(chunkcoordintpair, 0), structuregenerator)) { // Paper - remove structure streams
        """);
        source.replace("tail ChunkGeneratorAbstract/buildNoise(GeneratorAccess, StructureManager, IChunkAccess)/block [3/23]", "after ChunkGeneratorAbstract/buildNoise(GeneratorAccess, StructureManager, IChunkAccess)/call forEach", """
                    } // Paper - remove structure streams
        """);
    }
}
