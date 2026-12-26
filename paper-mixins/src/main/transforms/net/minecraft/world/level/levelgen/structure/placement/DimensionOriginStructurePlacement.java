package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.placement;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DimensionOriginStructurePlacement implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DimensionOriginStructurePlacement/isStructureChunk(ChunkGeneratorStructureState, int, int)/state", """
            public boolean isStructureChunk(final ChunkGeneratorStructureState state, final int sourceX, final int sourceZ, final net.minecraft.resources.@org.jspecify.annotations.Nullable ResourceKey<net.minecraft.world.level.levelgen.structure.StructureSet> structureSet) { // Paper - Add missing structure set seed configs
        """);
    }
}
