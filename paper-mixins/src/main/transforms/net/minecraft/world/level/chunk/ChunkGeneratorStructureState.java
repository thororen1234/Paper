package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkGeneratorStructureState implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("after ChunkGeneratorStructureState/possibleStructureSets", """
                public final org.spigotmc.SpigotWorldConfig config; // Paper - Add missing structure set seed configs
            """);
            source.insert("before ChunkGeneratorStructureState/createForFlat(RandomState, long, ChunkPos, BiomeSource, Stream<Holder<StructureSet>>)/block", """
                    , org.spigotmc.SpigotWorldConfig config // Spigot
            """);
        } else {
            source.insert("after ChunkGeneratorStructureState/possibleStructureSets", """
                public final io.papermc.paper.configuration.WorldConfiguration config; // Paper - Add missing structure set seed configs
            """);
            source.insert("before ChunkGeneratorStructureState/createForFlat(RandomState, long, ChunkPos, BiomeSource, Stream<Holder<StructureSet>>)/block", """
                    , io.papermc.paper.configuration.WorldConfiguration config // Spigot
            """);
        }
        source.replace("ChunkGeneratorStructureState/createForFlat(RandomState, long, ChunkPos, BiomeSource, Stream<Holder<StructureSet>>)/long_literal", """
                return new ChunkGeneratorStructureState(randomState, biomeSource, levelSeed, origin, 0L, ChunkGeneratorStructureState.injectSpigot(structures, config), config); // Spigot
        """);
        if (source.version().equals("26.3")) {
            source.insert("before ChunkGeneratorStructureState/createForNormal(RandomState, long, ChunkPos, BiomeSource, HolderLookup<StructureSet>)/block", """
                    , org.spigotmc.SpigotWorldConfig config // Spigot
            """);
        } else {
            source.insert("before ChunkGeneratorStructureState/createForNormal(RandomState, long, ChunkPos, BiomeSource, HolderLookup<StructureSet>)/block", """
                    , io.papermc.paper.configuration.WorldConfiguration config // Spigot
            """);
        }
        source.replace("ChunkGeneratorStructureState/createForNormal(RandomState, long, ChunkPos, BiomeSource, HolderLookup<StructureSet>)/new ChunkGeneratorStructureState", """
                return new ChunkGeneratorStructureState(randomState, biomeSource, levelSeed, origin, levelSeed, ChunkGeneratorStructureState.injectSpigot(structures, config), config); // Spigot
        """);
        if (source.version().equals("26.3")) {
            source.insert("after ChunkGeneratorStructureState/createForNormal(RandomState, long, ChunkPos, BiomeSource, HolderLookup<StructureSet>)", """
                // Paper start - Add missing structure set seed configs; horrible hack because spigot creates a ton of direct Holders which lose track of the identifying key
                public static final class KeyedRandomSpreadStructurePlacement extends net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement {
                    public final net.minecraft.resources.ResourceKey<StructureSet> key;
                    public KeyedRandomSpreadStructurePlacement(net.minecraft.resources.ResourceKey<StructureSet> key, net.minecraft.core.Vec3i locateOffset, FrequencyReductionMethod frequencyReductionMethod, float frequency, int salt, java.util.Optional<net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement.ExclusionZone> exclusionZone, int spacing, int separation, net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType spreadType) {
                        super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone, spacing, separation, spreadType);
                        this.key = key;
                    }
                }
                // Paper end - Add missing structure set seed configs

                // Spigot start
                private static List<Holder<StructureSet>> injectSpigot(List<Holder<StructureSet>> structures, org.spigotmc.SpigotWorldConfig config) {
                    return structures.stream().map((structureSet) -> {
                        StructureSet structureset = structureSet.value();
                        final Holder<StructureSet> newHolder; // Paper - Add missing structure set seed configs
                        net.minecraft.resources.Identifier id = structureSet.unwrapKey().orElseThrow().identifier();
                        if (structureset.placement() instanceof net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement randomConfig && id.getNamespace().equals(net.minecraft.resources.Identifier.DEFAULT_NAMESPACE)) { // Paper - Add missing structure set seed configs; check namespace cause datapacks could add structure sets with the same path
                            String name = id.getPath();
                            int seed = switch (name) {
                                case "villages" -> config.villageSeed;
                                case "desert_pyramids" -> config.desertSeed;
                                case "igloos" -> config.iglooSeed;
                                case "jungle_temples" -> config.jungleSeed;
                                case "swamp_huts" -> config.swampSeed;
                                case "ocean_monuments" -> config.monumentSeed;
                                case "shipwrecks" -> config.shipwreckSeed;
                                case "ocean_ruins" -> config.oceanSeed;
                                case "pillager_outposts" -> config.outpostSeed;
                                case "end_cities" -> config.endCitySeed;
                                case "nether_complexes" -> config.netherSeed;
                                case "woodland_mansions" -> config.mansionSeed;
                                case "nether_fossils" -> config.fossilSeed;
                                case "ruined_portals" -> config.portalSeed;
                                case "ancient_cities" -> config.ancientCitySeed;
                                case "trail_ruins" -> config.trailRuinsSeed;
                                case "trial_chambers" -> config.trialChambersSeed;
                                case "abandoned_camp" -> config.abandonedCampSeed;
                                default -> randomConfig.salt;
                            };

                            // Paper start - Add missing structure set seed configs
                            structureset = new StructureSet(structureset.structures(), new KeyedRandomSpreadStructurePlacement(structureSet.unwrapKey().orElseThrow(), randomConfig.locateOffset, randomConfig.frequencyReductionMethod, randomConfig.frequency, seed, randomConfig.exclusionZone, randomConfig.spacing(), randomConfig.separation(), randomConfig.spreadType()));
                            newHolder = Holder.direct(structureset); // I really wish we didn't have to do this here
                        } else {
                            newHolder = structureSet;
                        }
                        return newHolder;
                        // Paper end - Add missing structure set seed configs
                    }).collect(Collectors.toUnmodifiableList());
                }
                // Spigot end
            """);
            source.insert("before ChunkGeneratorStructureState/<init>(RandomState, BiomeSource, long, ChunkPos, long, List<Holder<StructureSet>>)/block", """
                    , final org.spigotmc.SpigotWorldConfig config // Paper - Add missing structure set seed configs
            """);
        } else {
            source.insert("after ChunkGeneratorStructureState/createForNormal(RandomState, long, ChunkPos, BiomeSource, HolderLookup<StructureSet>)", """
                // Paper start - Add missing structure set seed configs; horrible hack because spigot creates a ton of direct Holders which lose track of the identifying key
                public static final class KeyedRandomSpreadStructurePlacement extends net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement {
                    public final net.minecraft.resources.ResourceKey<StructureSet> key;
                    public KeyedRandomSpreadStructurePlacement(net.minecraft.resources.ResourceKey<StructureSet> key, net.minecraft.core.Vec3i locateOffset, FrequencyReductionMethod frequencyReductionMethod, float frequency, int salt, java.util.Optional<net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement.ExclusionZone> exclusionZone, int spacing, int separation, net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType spreadType) {
                        super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone, spacing, separation, spreadType);
                        this.key = key;
                    }
                }
                // Paper end - Add missing structure set seed configs

                // Spigot start
                private static List<Holder<StructureSet>> injectSpigot(List<Holder<StructureSet>> structures, io.papermc.paper.configuration.WorldConfiguration config) {
                    return structures.stream().map((structureSet) -> {
                        StructureSet structureset = structureSet.value();
                        final Holder<StructureSet> newHolder; // Paper - Add missing structure set seed configs
                        // Paper start - Configurable structure set seeds; only replace the placement of structure sets that have a seed configured
                        final net.minecraft.resources.ResourceKey<StructureSet> key = structureSet.unwrapKey().orElse(null);
                        final Integer seed = key != null && structureset.placement() instanceof net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement ? config.structureSeeds.intSeed(key) : null;
                        if (seed != null && structureset.placement() instanceof net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement randomConfig) {
                            // mineshafts and buried treasure keep their placement salt, the seed overrides the salt of their frequency check instead, see isStructureChunk
                            final int salt = key == net.minecraft.world.level.levelgen.structure.BuiltinStructureSets.MINESHAFTS || key == net.minecraft.world.level.levelgen.structure.BuiltinStructureSets.BURIED_TREASURES ? randomConfig.salt : seed;
                            // Paper end - Configurable structure set seeds

                            // Paper start - Add missing structure set seed configs
                            structureset = new StructureSet(structureset.structures(), new KeyedRandomSpreadStructurePlacement(key, randomConfig.locateOffset, randomConfig.frequencyReductionMethod, randomConfig.frequency, salt, randomConfig.exclusionZone, randomConfig.spacing(), randomConfig.separation(), randomConfig.spreadType())); // Paper - Configurable structure set seeds
                            newHolder = Holder.direct(structureset); // I really wish we didn't have to do this here
                        } else {
                            newHolder = structureSet;
                        }
                        return newHolder;
                        // Paper end - Add missing structure set seed configs
                    }).collect(Collectors.toUnmodifiableList());
                }
                // Spigot end
            """);
            source.insert("before ChunkGeneratorStructureState/<init>(RandomState, BiomeSource, long, ChunkPos, long, List<Holder<StructureSet>>)/block", """
                    , final io.papermc.paper.configuration.WorldConfiguration config // Paper - Add missing structure set seed configs
            """);
        }
        source.insert("after ChunkGeneratorStructureState/<init>(RandomState, BiomeSource, long, ChunkPos, long, List<Holder<StructureSet>>)/use possibleStructureSets", """
                this.config = config; // Paper - Add missing structure set seed configs
        """);
        if (source.version().equals("26.3")) {
            source.insert("before ChunkGeneratorStructureState/generateRingPositions(Holder<StructureSet>, ConcentricRingsStructurePlacement)/call setSeed", """
                    // Paper start - Add missing structure set seed configs
                    if (this.config.strongholdSeed != null && structureSet.is(net.minecraft.world.level.levelgen.structure.BuiltinStructureSets.STRONGHOLDS)) {
                        random.setSeed(this.config.strongholdSeed);
                    } else {
                    // Paper end - Add missing structure set seed configs
            """);
        } else {
            source.insert("before ChunkGeneratorStructureState/generateRingPositions(Holder<StructureSet>, ConcentricRingsStructurePlacement)/call setSeed", """
                    // Paper start - Add missing structure set seed configs
                    final java.util.OptionalLong configuredSeed = structureSet.unwrapKey().map(this.config.structureSeeds::seed).orElse(java.util.OptionalLong.empty()); // Paper - Configurable structure set seeds
                    if (configuredSeed.isPresent()) {
                        random.setSeed(configuredSeed.getAsLong());
                    } else {
                    // Paper end - Add missing structure set seed configs
            """);
        }
        source.insert("before ChunkGeneratorStructureState/generateRingPositions(Holder<StructureSet>, ConcentricRingsStructurePlacement)/angle", """
                } // Paper - Add missing structure set seed configs
        """);
        source.replace("ChunkGeneratorStructureState/hasStructureChunkInRange(Holder<StructureSet>, int, int, int)/call isStructureChunk", """
                        if (placement.isStructureChunk(this, testX, testZ, placement instanceof KeyedRandomSpreadStructurePlacement keyed ? keyed.key : null)) { // Paper - Add missing structure set seed configs
        """);
    }
}
