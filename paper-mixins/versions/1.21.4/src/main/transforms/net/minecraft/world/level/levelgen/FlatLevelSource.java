package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FlatLevelSource implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head FlatLevelSource/<init>(FlatLevelGeneratorSettings)", "after FlatLevelSource/<init>(FlatLevelGeneratorSettings)/use Util", """
                // CraftBukkit start
                this(settings, new FixedBiomeSource(settings.getBiome()));
            }
            public FlatLevelSource(FlatLevelGeneratorSettings settings, net.minecraft.world.level.biome.BiomeSource biomeSource) {
                super(biomeSource, Util.memoize(settings::adjustGenerationSettings));
                // CraftBukkit end
        """);
        source.replace("head FlatLevelSource/createState(HolderLookup<StructureSet>, RandomState, long)", "after FlatLevelSource/createState(HolderLookup<StructureSet>, RandomState, long)/seed", """
            public ChunkGeneratorStructureState createState(HolderLookup<StructureSet> structureSetLookup, RandomState randomState, long seed, org.spigotmc.SpigotWorldConfig conf) { // Spigot
        """);
        source.replace("before FlatLevelSource/createState(HolderLookup<StructureSet>, RandomState, long)/return", "tail FlatLevelSource/createState(HolderLookup<StructureSet>, RandomState, long)", """
                return ChunkGeneratorStructureState.createForFlat(randomState, seed, this.biomeSource, stream, conf); // Spigot
        """);
    }
}
