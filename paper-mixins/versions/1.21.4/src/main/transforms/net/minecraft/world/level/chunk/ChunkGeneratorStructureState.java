package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkGeneratorStructureState implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ChunkGeneratorStructureState/use Holder", """
            public final org.spigotmc.SpigotWorldConfig conf; // Paper - Add missing structure set seed configs
        """);
        source.replace("head ChunkGeneratorStructureState/createForFlat(RandomState, long, BiomeSource, Stream<Holder<StructureSet>>)", "after ChunkGeneratorStructureState/createForFlat(RandomState, long, BiomeSource, Stream<Holder<StructureSet>>)/levelSeed", """
                RandomState randomState, long levelSeed, BiomeSource biomeSource, Stream<Holder<StructureSet>> structureSets, org.spigotmc.SpigotWorldConfig conf // Spigot
        """);
        source.replace("before ChunkGeneratorStructureState/createForFlat(RandomState, long, BiomeSource, Stream<Holder<StructureSet>>)/return", "tail ChunkGeneratorStructureState/createForFlat(RandomState, long, BiomeSource, Stream<Holder<StructureSet>>)", """
                return new ChunkGeneratorStructureState(randomState, biomeSource, levelSeed, 0L, ChunkGeneratorStructureState.injectSpigot(list, conf), conf); // Spigot
        """);
        source.replace("head ChunkGeneratorStructureState/createForNormal(RandomState, long, BiomeSource, HolderLookup<StructureSet>)", "after ChunkGeneratorStructureState/createForNormal(RandomState, long, BiomeSource, HolderLookup<StructureSet>)/seed", """
                RandomState randomState, long seed, BiomeSource biomeSource, HolderLookup<StructureSet> structureSetLookup, org.spigotmc.SpigotWorldConfig conf // Spigot
        """);
        source.replace("before ChunkGeneratorStructureState/createForNormal(RandomState, long, BiomeSource, HolderLookup<StructureSet>)/return", "tail ChunkGeneratorStructureState/createForNormal(RandomState, long, BiomeSource, HolderLookup<StructureSet>)", """
                return new ChunkGeneratorStructureState(randomState, biomeSource, seed, seed, ChunkGeneratorStructureState.injectSpigot(list, conf), conf); // Spigot
        """);
        source.insert("after ChunkGeneratorStructureState/createForNormal(RandomState, long, BiomeSource, HolderLookup<StructureSet>)", """
            // Paper start - Add missing structure set seed configs; horrible hack because spigot creates a ton of direct Holders which lose track of the identifying key
            public static final class KeyedRandomSpreadStructurePlacement extends net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement {
                public final net.minecraft.resources.ResourceKey<StructureSet> key;
                public KeyedRandomSpreadStructurePlacement(net.minecraft.resources.ResourceKey<StructureSet> key, net.minecraft.core.Vec3i locateOffset, FrequencyReductionMethod frequencyReductionMethod, float frequency, int salt, java.util.Optional<StructurePlacement.ExclusionZone> exclusionZone, int spacing, int separation, net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType spreadType) {
                    super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone, spacing, separation, spreadType);
                    this.key = key;
                }
            }
            // Paper end - Add missing structure set seed configs

            // Spigot start
            private static List<Holder<StructureSet>> injectSpigot(List<Holder<StructureSet>> list, org.spigotmc.SpigotWorldConfig conf) {
                return list.stream().map((holder) -> {
                    StructureSet structureset = holder.value();
                    final Holder<StructureSet> newHolder; // Paper - Add missing structure set seed configs
                    if (structureset.placement() instanceof net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement randomConfig && holder.unwrapKey().orElseThrow().location().getNamespace().equals(net.minecraft.resources.ResourceLocation.DEFAULT_NAMESPACE)) { // Paper - Add missing structure set seed configs; check namespace cause datapacks could add structure sets with the same path
                        String name = holder.unwrapKey().orElseThrow().location().getPath();
                        int seed = randomConfig.salt;

                        switch (name) {
                            case "desert_pyramids":
                                seed = conf.desertSeed;
                                break;
                            case "end_cities":
                                seed = conf.endCitySeed;
                                break;
                            case "nether_complexes":
                                seed = conf.netherSeed;
                                break;
                            case "igloos":
                                seed = conf.iglooSeed;
                                break;
                            case "jungle_temples":
                                seed = conf.jungleSeed;
                                break;
                            case "woodland_mansions":
                                seed = conf.mansionSeed;
                                break;
                            case "ocean_monuments":
                                seed = conf.monumentSeed;
                                break;
                            case "nether_fossils":
                                seed = conf.fossilSeed;
                                break;
                            case "ocean_ruins":
                                seed = conf.oceanSeed;
                                break;
                            case "pillager_outposts":
                                seed = conf.outpostSeed;
                                break;
                            case "ruined_portals":
                                seed = conf.portalSeed;
                                break;
                            case "shipwrecks":
                                seed = conf.shipwreckSeed;
                                break;
                            case "swamp_huts":
                                seed = conf.swampSeed;
                                break;
                            case "villages":
                                seed = conf.villageSeed;
                                break;
                            // Paper start - Add missing structure set seed configs
                            case "ancient_cities":
                                seed = conf.ancientCitySeed;
                                break;
                            case "trail_ruins":
                                seed = conf.trailRuinsSeed;
                                break;
                            case "trial_chambers":
                                seed = conf.trialChambersSeed;
                                break;
                            // Paper end - Add missing structure set seed configs
                        }

                    // Paper start - Add missing structure set seed configs
                        structureset = new StructureSet(structureset.structures(), new KeyedRandomSpreadStructurePlacement(holder.unwrapKey().orElseThrow(), randomConfig.locateOffset, randomConfig.frequencyReductionMethod, randomConfig.frequency, seed, randomConfig.exclusionZone, randomConfig.spacing(), randomConfig.separation(), randomConfig.spreadType()));
                        newHolder = Holder.direct(structureset); // I really wish we didn't have to do this here
                    } else {
                        newHolder = holder;
                    }
                    return newHolder;
                    // Paper end - Add missing structure set seed configs
                }).collect(Collectors.toUnmodifiableList());
            }
            // Spigot end
        """);
        source.replace("head ChunkGeneratorStructureState/<init>(RandomState, BiomeSource, long, long, List<Holder<StructureSet>>)", "after ChunkGeneratorStructureState/<init>(RandomState, BiomeSource, long, long, List<Holder<StructureSet>>)/use List", """
                RandomState randomState, BiomeSource biomeSource, long levelSeed, long cocentricRingsSeed, List<Holder<StructureSet>> possibleStructureSets, org.spigotmc.SpigotWorldConfig conf // Paper - Add missing structure set seed configs
        """);
        source.insert("tail ChunkGeneratorStructureState/<init>(RandomState, BiomeSource, long, long, List<Holder<StructureSet>>)", """
                this.conf = conf; // Paper - Add missing structure set seed configs
        """);
        source.insert("before ChunkGeneratorStructureState/generateRingPositions(Holder<StructureSet>, ConcentricRingsStructurePlacement)/call setSeed", """
                    // Paper start - Add missing structure set seed configs
                    if (this.conf.strongholdSeed != null && structureSet.is(net.minecraft.world.level.levelgen.structure.BuiltinStructureSets.STRONGHOLDS)) {
                        randomSource.setSeed(this.conf.strongholdSeed);
                    } else {
                    // Paper end - Add missing structure set seed configs
        """);
        source.insert("before ChunkGeneratorStructureState/generateRingPositions(Holder<StructureSet>, ConcentricRingsStructurePlacement)/d", """
                    } // Paper - Add missing structure set seed configs
        """);
        source.replace("before ChunkGeneratorStructureState/hasStructureChunkInRange(Holder<StructureSet>, int, int, int)/if", "after ChunkGeneratorStructureState/hasStructureChunkInRange(Holder<StructureSet>, int, int, int)/use this", """
                        if (structurePlacement.isStructureChunk(this, i, i1, structurePlacement instanceof KeyedRandomSpreadStructurePlacement keyed ? keyed.key : null)) { // Paper - Add missing structure set seed configs
        """);
    }
}
