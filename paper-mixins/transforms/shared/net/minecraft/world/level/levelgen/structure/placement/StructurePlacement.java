package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.placement;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructurePlacement implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StructurePlacement/isStructureChunk(ChunkGeneratorStructureState, int, int)", """
            // Paper start - Add missing structure set seed configs
            @Deprecated @io.papermc.paper.annotation.DoNotUse
            default boolean isStructureChunk(ChunkGeneratorStructureState state, int sourceX, int sourceZ) {
                return isStructureChunk(state, sourceX, sourceZ, null);
            }
            boolean isStructureChunk(ChunkGeneratorStructureState state, int sourceX, int sourceZ, final net.minecraft.resources.@org.jspecify.annotations.Nullable ResourceKey<net.minecraft.world.level.levelgen.structure.StructureSet> structureSet);
            // Paper end - Add missing structure set seed configs
        """);
        source.replace("StructurePlacement/applyAdditionalChunkRestrictions(int, int, long)/sourceX", """
            default boolean applyAdditionalChunkRestrictions(final int sourceX, final int sourceZ, final long levelSeed, final @org.jspecify.annotations.Nullable Integer saltOverride) { // Paper - Add missing structure set seed configs
        """);
    }
}
