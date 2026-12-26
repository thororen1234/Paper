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
                return this.isStructureChunk(calculator, chunkX, chunkZ, null);
            }
            public boolean isStructureChunk(ChunkGeneratorStructureState calculator, int chunkX, int chunkZ, @org.jetbrains.annotations.Nullable net.minecraft.resources.ResourceKey<StructureSet> structureSetKey) {
                Integer saltOverride = null;
                if (structureSetKey != null) {
                    if (structureSetKey == net.minecraft.world.level.levelgen.structure.BuiltinStructureSets.MINESHAFTS) {
                        saltOverride = calculator.conf.mineshaftSeed;
                    } else if (structureSetKey == net.minecraft.world.level.levelgen.structure.BuiltinStructureSets.BURIED_TREASURES) {
                        saltOverride = calculator.conf.buriedTreasureSeed;
                    }
                }
                // Paper end - Add missing structure set seed configs
        """);
        //? if >= 1.20.6 {
        source.replace("StructurePlacement/isStructureChunk(ChunkGeneratorStructureState, int, int)/call getLevelSeed", """
                    && this.applyAdditionalChunkRestrictions(chunkX, chunkZ, calculator.getLevelSeed(), saltOverride) // Paper - Add missing structure set seed configs
        """);
        source.replace("before StructurePlacement/applyAdditionalChunkRestrictions(int, int, long)", "tail StructurePlacement/applyAdditionalChunkRestrictions(int, int, long)", """
            // Paper start - Add missing structure set seed configs
            public boolean applyAdditionalChunkRestrictions(int chunkX, int chunkZ, long seed, @org.jetbrains.annotations.Nullable Integer saltOverride) {
                return !(this.frequency < 1.0F) || this.frequencyReductionMethod.shouldGenerate(seed, this.salt, chunkX, chunkZ, this.frequency, saltOverride);
                // Paper end - Add missing structure set seed configs
        """);
        //?} else {
        /*source.replace("StructurePlacement/isStructureChunk(ChunkGeneratorStructureState, int, int)/less_than", """
                    && (!(this.frequency < 1.0F) || this.frequencyReductionMethod.shouldGenerate(calculator.getLevelSeed(), this.salt, chunkX, chunkZ, this.frequency, saltOverride)) // Paper - Add missing structure set seed configs
        """);
        *///?}
        source.replace("before StructurePlacement/probabilityReducer(long, int, int, int, float)", "head StructurePlacement/probabilityReducer(long, int, int, int, float)", """
            private static boolean probabilityReducer(long seed, int salt, int chunkX, int chunkZ, float frequency, @org.jetbrains.annotations.Nullable Integer saltOverride) { // Paper - Add missing structure set seed configs; ignore here
        """);
        source.replace("before StructurePlacement/legacyProbabilityReducerWithDouble(long, int, int, int, float)", "head StructurePlacement/legacyProbabilityReducerWithDouble(long, int, int, int, float)", """
            private static boolean legacyProbabilityReducerWithDouble(long seed, int salt, int chunkX, int chunkZ, float frequency, @org.jetbrains.annotations.Nullable Integer saltOverride) { // Paper - Add missing structure set seed configs
        """);
        source.insert("after StructurePlacement/legacyProbabilityReducerWithDouble(long, int, int, int, float)/long_literal", """
                if (saltOverride == null) { // Paper - Add missing structure set seed configs
        """);
        source.insert("before StructurePlacement/legacyProbabilityReducerWithDouble(long, int, int, int, float)/return", """
                // Paper start - Add missing structure set seed configs
                } else {
                    worldgenRandom.setLargeFeatureWithSalt(seed, chunkX, chunkZ, saltOverride);
                }
                // Paper end - Add missing structure set seed configs
        """);
        source.replace("before StructurePlacement/legacyArbitrarySaltProbabilityReducer(long, int, int, int, float)", "head StructurePlacement/legacyArbitrarySaltProbabilityReducer(long, int, int, int, float)", """
            private static boolean legacyArbitrarySaltProbabilityReducer(long seed, int salt, int chunkX, int chunkZ, float frequency, @org.jetbrains.annotations.Nullable Integer saltOverride) { // Paper - Add missing structure set seed configs
        """);
        source.replace("after StructurePlacement/legacyArbitrarySaltProbabilityReducer(long, int, int, int, float)/long_literal", "before StructurePlacement/legacyArbitrarySaltProbabilityReducer(long, int, int, int, float)/return", """
                worldgenRandom.setLargeFeatureWithSalt(seed, chunkX, chunkZ, saltOverride != null ? saltOverride : HIGHLY_ARBITRARY_RANDOM_SALT); // Paper - Add missing structure set seed configs
        """);
        source.replace("before StructurePlacement/legacyPillagerOutpostReducer(long, int, int, int, float)", "head StructurePlacement/legacyPillagerOutpostReducer(long, int, int, int, float)", """
            private static boolean legacyPillagerOutpostReducer(long seed, int salt, int chunkX, int chunkZ, float frequency, @org.jetbrains.annotations.Nullable Integer saltOverride) { // Paper - Add missing structure set seed configs; ignore here
        """);
        source.replace("after StructurePlacement/FrequencyReducer/modifiers", "tail StructurePlacement/FrequencyReducer", """
                boolean shouldGenerate(long seed, int salt, int chunkX, int chunkZ, float chance, @org.jetbrains.annotations.Nullable Integer saltOverride); // Paper - Add missing structure set seed configs
        """);
        source.replace("before StructurePlacement/FrequencyReductionMethod/shouldGenerate(long, int, int, int, float)", "tail StructurePlacement/FrequencyReductionMethod/shouldGenerate(long, int, int, int, float)", """
                public boolean shouldGenerate(long seed, int salt, int chunkX, int chunkZ, float chance, @org.jetbrains.annotations.Nullable Integer saltOverride) { // Paper - Add missing structure set seed configs
                    return this.reducer.shouldGenerate(seed, salt, chunkX, chunkZ, chance, saltOverride); // Paper - Add missing structure set seed configs
        """);
    }
}
