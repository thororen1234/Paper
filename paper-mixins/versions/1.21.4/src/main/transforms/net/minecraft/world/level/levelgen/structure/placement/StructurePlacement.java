package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.placement;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructurePlacement implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before StructurePlacement/isStructureChunk(ChunkGeneratorStructureState, int, int)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Add missing structure set seed configs
        """);
        source.insert("head StructurePlacement/isStructureChunk(ChunkGeneratorStructureState, int, int)", """
                // Paper start - Add missing structure set seed configs
                return this.isStructureChunk(structureState, x, z, null);
            }
            public boolean isStructureChunk(ChunkGeneratorStructureState structureState, int x, int z, @org.jetbrains.annotations.Nullable net.minecraft.resources.ResourceKey<StructureSet> structureSetKey) {
                Integer saltOverride = null;
                if (structureSetKey != null) {
                    if (structureSetKey == net.minecraft.world.level.levelgen.structure.BuiltinStructureSets.MINESHAFTS) {
                        saltOverride = structureState.conf.mineshaftSeed;
                    } else if (structureSetKey == net.minecraft.world.level.levelgen.structure.BuiltinStructureSets.BURIED_TREASURES) {
                        saltOverride = structureState.conf.buriedTreasureSeed;
                    }
                }
                // Paper end - Add missing structure set seed configs
        """);
        source.replace("StructurePlacement/isStructureChunk(ChunkGeneratorStructureState, int, int)/call getLevelSeed", """
                    && this.applyAdditionalChunkRestrictions(x, z, structureState.getLevelSeed(), saltOverride) // Paper - Add missing structure set seed configs
        """);
        source.replace("before StructurePlacement/applyAdditionalChunkRestrictions(int, int, long)", "tail StructurePlacement/applyAdditionalChunkRestrictions(int, int, long)", """
            // Paper start - Add missing structure set seed configs
            public boolean applyAdditionalChunkRestrictions(int regionX, int regionZ, long levelSeed, @org.jetbrains.annotations.Nullable Integer saltOverride) {
                return !(this.frequency < 1.0F) || this.frequencyReductionMethod.shouldGenerate(levelSeed, this.salt, regionX, regionZ, this.frequency, saltOverride);
                // Paper end - Add missing structure set seed configs
        """);
        source.replace("before StructurePlacement/probabilityReducer(long, int, int, int, float)", "after StructurePlacement/probabilityReducer(long, int, int, int, float)/salt", """
            private static boolean probabilityReducer(long levelSeed, int regionX, int regionZ, int salt, float probability, @org.jetbrains.annotations.Nullable Integer saltOverride) { // Paper - Add missing structure set seed configs; ignore here
        """);
        source.replace("before StructurePlacement/legacyProbabilityReducerWithDouble(long, int, int, int, float)", "after StructurePlacement/legacyProbabilityReducerWithDouble(long, int, int, int, float)/salt", """
            private static boolean legacyProbabilityReducerWithDouble(long baseSeed, int salt, int chunkX, int chunkZ, float probability, @org.jetbrains.annotations.Nullable Integer saltOverride) { // Paper - Add missing structure set seed configs
        """);
        source.insert("before StructurePlacement/legacyProbabilityReducerWithDouble(long, int, int, int, float)/use chunkX", """
                if (saltOverride == null) { // Paper - Add missing structure set seed configs
        """);
        source.insert("before StructurePlacement/legacyProbabilityReducerWithDouble(long, int, int, int, float)/return", """
                // Paper start - Add missing structure set seed configs
                } else {
                    worldgenRandom.setLargeFeatureWithSalt(baseSeed, chunkX, chunkZ, saltOverride);
                }
                // Paper end - Add missing structure set seed configs
        """);
        source.replace("before StructurePlacement/legacyArbitrarySaltProbabilityReducer(long, int, int, int, float)", "after StructurePlacement/legacyArbitrarySaltProbabilityReducer(long, int, int, int, float)/salt", """
            private static boolean legacyArbitrarySaltProbabilityReducer(long levelSeed, int salt, int regionX, int regionZ, float probability, @org.jetbrains.annotations.Nullable Integer saltOverride) { // Paper - Add missing structure set seed configs
        """);
        source.replace("StructurePlacement/legacyArbitrarySaltProbabilityReducer(long, int, int, int, float)/int_literal", """
                worldgenRandom.setLargeFeatureWithSalt(levelSeed, regionX, regionZ, saltOverride != null ? saltOverride : HIGHLY_ARBITRARY_RANDOM_SALT); // Paper - Add missing structure set seed configs
        """);
        source.replace("before StructurePlacement/legacyPillagerOutpostReducer(long, int, int, int, float)", "after StructurePlacement/legacyPillagerOutpostReducer(long, int, int, int, float)/salt", """
            private static boolean legacyPillagerOutpostReducer(long levelSeed, int salt, int regionX, int regionZ, float probability, @org.jetbrains.annotations.Nullable Integer saltOverride) { // Paper - Add missing structure set seed configs; ignore here
        """);
        source.replace("tail StructurePlacement/FrequencyReducer/shouldGenerate(long, int, int, int, float)", "tail StructurePlacement/FrequencyReducer", """
                boolean shouldGenerate(long levelSeed, int i, int salt, int regionX, float regionZ, @org.jetbrains.annotations.Nullable Integer saltOverride); // Paper - Add missing structure set seed configs
        """);
        source.replace("before StructurePlacement/FrequencyReductionMethod/shouldGenerate(long, int, int, int, float)", "tail StructurePlacement/FrequencyReductionMethod/shouldGenerate(long, int, int, int, float)", """
                public boolean shouldGenerate(long levelSeed, int salt, int regionX, int regionZ, float probability, @org.jetbrains.annotations.Nullable Integer saltOverride) { // Paper - Add missing structure set seed configs
                    return this.reducer.shouldGenerate(levelSeed, salt, regionX, regionZ, probability, saltOverride); // Paper - Add missing structure set seed configs
        """);
    }
}
