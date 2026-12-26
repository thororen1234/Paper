package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.placement;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractSpreadingStructurePlacement implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("AbstractSpreadingStructurePlacement/isStructureChunk(ChunkGeneratorStructureState, int, int)/state", """
                // Paper start - Add missing structure set seed configs
                public boolean isStructureChunk(final ChunkGeneratorStructureState state, final int sourceX, final int sourceZ, final net.minecraft.resources.@org.jspecify.annotations.Nullable ResourceKey<StructureSet> structureSet) {
                    Integer saltOverride = null;
                    if (structureSet != null) {
                        if (structureSet == net.minecraft.world.level.levelgen.structure.BuiltinStructureSets.MINESHAFTS) {
                            saltOverride = state.config.mineshaftSeed;
                        } else if (structureSet == net.minecraft.world.level.levelgen.structure.BuiltinStructureSets.BURIED_TREASURES) {
                            saltOverride = state.config.buriedTreasureSeed;
                        }
                    }
                    // Paper end - Add missing structure set seed configs
            """);
        } else {
            source.replace("AbstractSpreadingStructurePlacement/isStructureChunk(ChunkGeneratorStructureState, int, int)/state", """
                // Paper start - Add missing structure set seed configs
                public boolean isStructureChunk(final ChunkGeneratorStructureState state, final int sourceX, final int sourceZ, final net.minecraft.resources.@org.jspecify.annotations.Nullable ResourceKey<StructureSet> structureSet) {
                    Integer saltOverride = null;
                    if (structureSet == net.minecraft.world.level.levelgen.structure.BuiltinStructureSets.MINESHAFTS || structureSet == net.minecraft.world.level.levelgen.structure.BuiltinStructureSets.BURIED_TREASURES) {
                        saltOverride = state.config.structureSeeds.intSeed(structureSet); // Paper - Configurable structure set seeds
                    }
                    // Paper end - Add missing structure set seed configs
            """);
        }
        source.replace("AbstractSpreadingStructurePlacement/isStructureChunk(ChunkGeneratorStructureState, int, int)/call getLevelSeed", """
                    && this.applyAdditionalChunkRestrictions(sourceX, sourceZ, state.getLevelSeed(), saltOverride) // Paper - Add missing structure set seed configs
        """);
        source.replace("before AbstractSpreadingStructurePlacement/applyAdditionalChunkRestrictions(int, int, long)/sourceX", "after AbstractSpreadingStructurePlacement/applyAdditionalChunkRestrictions(int, int, long)/call shouldGenerate", """
            public boolean applyAdditionalChunkRestrictions(final int sourceX, final int sourceZ, final long levelSeed, final @org.jspecify.annotations.Nullable Integer saltOverride) { // Paper - Add missing structure set seed configs
                return !(this.frequency < 1.0F) || this.frequencyReductionMethod.shouldGenerate(levelSeed, this.salt, sourceX, sourceZ, this.frequency, saltOverride); // Paper - Add missing structure set seed configs
        """);
        source.replace("AbstractSpreadingStructurePlacement/probabilityReducer(long, int, int, int, float)/seed", """
            private static boolean probabilityReducer(final long seed, final int salt, final int sourceX, final int sourceZ, final float probability, final @org.jspecify.annotations.Nullable Integer saltOverride) { // Paper - Add missing structure set seed configs; ignore here
        """);
        source.replace("AbstractSpreadingStructurePlacement/legacyProbabilityReducerWithDouble(long, int, int, int, float)/seed", """
            private static boolean legacyProbabilityReducerWithDouble(final long seed, final int salt, final int sourceX, final int sourceZ, final float probability, final @org.jspecify.annotations.Nullable Integer saltOverride) { // Paper - Add missing structure set seed configs
        """);
        source.insert("before AbstractSpreadingStructurePlacement/legacyProbabilityReducerWithDouble(long, int, int, int, float)/call setLargeFeatureSeed", """
                if (saltOverride == null) { // Paper - Add missing structure set seed configs
        """);
        source.insert("before AbstractSpreadingStructurePlacement/legacyProbabilityReducerWithDouble(long, int, int, int, float)/call nextDouble", """
                // Paper start - Add missing structure set seed configs
                } else {
                    random.setLargeFeatureWithSalt(seed, sourceX, sourceZ, saltOverride);
                }
                // Paper end - Add missing structure set seed configs
        """);
        source.replace("AbstractSpreadingStructurePlacement/legacyArbitrarySaltProbabilityReducer(long, int, int, int, float)/seed", """
            private static boolean legacyArbitrarySaltProbabilityReducer(final long seed, final int salt, final int sourceX, final int sourceZ, final float probability, final @org.jspecify.annotations.Nullable Integer saltOverride) { // Paper - Add missing structure set seed configs
        """);
        source.replace("AbstractSpreadingStructurePlacement/legacyArbitrarySaltProbabilityReducer(long, int, int, int, float)/call setLargeFeatureWithSalt", """
                random.setLargeFeatureWithSalt(seed, sourceX, sourceZ, saltOverride != null ? saltOverride : HIGHLY_ARBITRARY_RANDOM_SALT); // Paper - Add missing structure set seed configs
        """);
        source.replace("AbstractSpreadingStructurePlacement/legacyPillagerOutpostReducer(long, int, int, int, float)/seed", """
            private static boolean legacyPillagerOutpostReducer(final long seed, final int salt, final int sourceX, final int sourceZ, final float probability, final @org.jspecify.annotations.Nullable Integer saltOverride) { // Paper - Add missing structure set seed configs; ignore here
        """);
        source.replace("AbstractSpreadingStructurePlacement/FrequencyReducer/shouldGenerate(long, int, int, int, float)", """
                boolean shouldGenerate(long seed, final int salt, final int sourceX, final int sourceZ, float probability, final @org.jspecify.annotations.Nullable Integer saltOverride); // Paper - Add missing structure set seed configs
        """);
        source.replace("before AbstractSpreadingStructurePlacement/FrequencyReductionMethod/shouldGenerate(long, int, int, int, float)", "after AbstractSpreadingStructurePlacement/FrequencyReductionMethod/shouldGenerate(long, int, int, int, float)/call shouldGenerate", """
                public boolean shouldGenerate(final long seed, final int salt, final int sourceX, final int sourceZ, final float probability, final @org.jspecify.annotations.Nullable Integer saltOverride) { // Paper - Add missing structure set seed configs
                    return this.reducer.shouldGenerate(seed, salt, sourceX, sourceZ, probability, saltOverride); // Paper - Add missing structure set seed configs
        """);
    }
}
