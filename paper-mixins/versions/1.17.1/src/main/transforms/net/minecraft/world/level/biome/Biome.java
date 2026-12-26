package io.papermc.paper.transforms.net.minecraft.world.level.biome;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Biome implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access structure", """
        import net.minecraft.world.level.levelgen.structure.StructureStart;
        """);
        source.replace("after Biome/LOGGER", "before Biome/CODEC", """
            // Paper start - decompile fix: move up verbatim from static block
            public static final Codec<Biome> DIRECT_CODEC = RecordCodecBuilder.create((instance) -> {
                return instance.group(Biome.ClimateSettings.CODEC.forGetter((biome) -> {
                    return biome.climateSettings;
                }), Biome.BiomeCategory.CODEC.fieldOf("category").forGetter((biome) -> {
                    return biome.biomeCategory;
                }), Codec.FLOAT.fieldOf("depth").forGetter((biome) -> {
                    return biome.depth;
                }), Codec.FLOAT.fieldOf("scale").forGetter((biome) -> {
                    return biome.scale;
                }), BiomeSpecialEffects.CODEC.fieldOf("effects").forGetter((biome) -> {
                    return biome.specialEffects;
                }), BiomeGenerationSettings.CODEC.forGetter((biome) -> {
                    return biome.generationSettings;
                }), MobSpawnSettings.CODEC.forGetter((biome) -> {
                    return biome.mobSettings;
                })).apply(instance, Biome::new);
            });
            public static final Codec<Biome> NETWORK_CODEC = RecordCodecBuilder.create((instance) -> {
                return instance.group(Biome.ClimateSettings.CODEC.forGetter((biome) -> {
                    return biome.climateSettings;
                }), Biome.BiomeCategory.CODEC.fieldOf("category").forGetter((biome) -> {
                    return biome.biomeCategory;
                }), Codec.FLOAT.fieldOf("depth").forGetter((biome) -> {
                    return biome.depth;
                }), Codec.FLOAT.fieldOf("scale").forGetter((biome) -> {
                    return biome.scale;
                }), BiomeSpecialEffects.CODEC.fieldOf("effects").forGetter((biome) -> {
                    return biome.specialEffects;
                })).apply(instance, (climateSettings, biomeCategory, float_, float2, biomeSpecialEffects) -> {
                    return new Biome(climateSettings, biomeCategory, float_, float2, biomeSpecialEffects, BiomeGenerationSettings.EMPTY, MobSpawnSettings.EMPTY);
                });
            });
            // Paper end
        """);
        source.replace("after Biome/generate(StructureFeatureManager, ChunkGenerator, WorldGenRegion, long, WorldgenRandom, BlockPos)/list", "after Biome/generate(StructureFeatureManager, ChunkGenerator, WorldGenRegion, long, WorldgenRandom, BlockPos)/registry", """
                Registry<ConfiguredFeature<?, ?>> registry = region.registryAccess().registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY); // Paper - diff on change
        """);
        source.replace("Biome/generate(StructureFeatureManager, ChunkGenerator, WorldGenRegion, long, WorldgenRandom, BlockPos)/call of", """
                                // Paper start - remove structure streams
                                for (StructureStart<?> structureStart : structureAccessor.streamlessStartsForFeature(SectionPos.of(origin), structureFeature)) {
        """);
        source.replace("after Biome/generate(StructureFeatureManager, ChunkGenerator, WorldGenRegion, long, WorldgenRandom, BlockPos)/new ChunkPos", "before Biome/generate(StructureFeatureManager, ChunkGenerator, WorldGenRegion, long, WorldgenRandom, BlockPos)/var24", """
                                }
                                // Paper end
        """);
        source.replace("after Biome/generate(StructureFeatureManager, ChunkGenerator, WorldGenRegion, long, WorldgenRandom, BlockPos)/supplier3", "after Biome/generate(StructureFeatureManager, ChunkGenerator, WorldGenRegion, long, WorldgenRandom, BlockPos)/call setFeatureSeed [2/2]", """
                            // Paper start - change populationSeed used in random
                            long featurePopulationSeed = populationSeed;
                            final ResourceLocation location = registry.getKey(configuredFeature);
                            final long configFeatureSeed = region.getMinecraftWorld().paperConfig.featureSeeds.getLong(location);
                            if (configFeatureSeed != -1) {
                                final ChunkPos center = region.getCenter();
                                featurePopulationSeed = random.setDecorationSeed(configFeatureSeed, center.getMinBlockX(), center.getMinBlockZ()); // See ChunkGenerator#addVanillaDecorations
                            }
                            random.setFeatureSeed(featurePopulationSeed, k, j);
                            // Paper end
        """);
        source.replace("tail Biome/toString()", "tail Biome/block [4/19]", "");
    }
}
