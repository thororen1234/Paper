package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FlatLevelSource implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("FlatLevelSource/<init>(FlatLevelGeneratorSettings)/call super", """
                // CraftBukkit start
                this(generatorSettings, new FixedBiomeSource(generatorSettings.getBiome()));
            }
            public FlatLevelSource(final FlatLevelGeneratorSettings generatorSettings, final net.minecraft.world.level.biome.BiomeSource biomeSource) {
                super(biomeSource, Util.memoize(generatorSettings::adjustGenerationSettings));
                // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.replace("FlatLevelSource/createState(HolderLookup<StructureSet>, RandomState, long)/levelSeed", """
                public ChunkGeneratorStructureState createState(final HolderLookup<StructureSet> structureSets, final RandomState randomState, final long levelSeed, final org.spigotmc.SpigotWorldConfig config) { // Spigot
            """);
        } else {
            source.replace("FlatLevelSource/createState(HolderLookup<StructureSet>, RandomState, long)/levelSeed", """
                public ChunkGeneratorStructureState createState(final HolderLookup<StructureSet> structureSets, final RandomState randomState, final long levelSeed, final io.papermc.paper.configuration.WorldConfiguration config) { // Spigot
            """);
        }
        source.replace("FlatLevelSource/createState(HolderLookup<StructureSet>, RandomState, long)/call getOrigin", """
                return ChunkGeneratorStructureState.createForFlat(randomState, levelSeed, this.getOrigin(randomState), this.biomeSource, structures, config); // Spigot
        """);
    }
}
