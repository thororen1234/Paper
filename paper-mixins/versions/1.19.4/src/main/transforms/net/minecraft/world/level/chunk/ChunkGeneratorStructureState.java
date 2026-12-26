package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkGeneratorStructureState implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ChunkGeneratorStructureState/possibleStructureSets", """
            public final SpigotWorldConfig conf; // Paper
        """);
        source.replace("before ChunkGeneratorStructureState/createForFlat(RandomState, long, BiomeSource, Stream<Holder<StructureSet>>, SpigotWorldConfig)/long_literal", "tail ChunkGeneratorStructureState/createForFlat(RandomState, long, BiomeSource, Stream<Holder<StructureSet>>, SpigotWorldConfig)", """
                return new ChunkGeneratorStructureState(randomstate, worldchunkmanager, i, 0L, ChunkGeneratorStructureState.injectSpigot(list, conf), conf); // Spigot
        """);
        source.replace("before ChunkGeneratorStructureState/createForNormal(RandomState, long, BiomeSource, HolderLookup<StructureSet>, SpigotWorldConfig)/call injectSpigot", "tail ChunkGeneratorStructureState/createForNormal(RandomState, long, BiomeSource, HolderLookup<StructureSet>, SpigotWorldConfig)", """
                return new ChunkGeneratorStructureState(randomstate, worldchunkmanager, i, i, ChunkGeneratorStructureState.injectSpigot(list, conf), conf); // Spigot
        """);
        source.insert("after ChunkGeneratorStructureState/createForNormal(RandomState, long, BiomeSource, HolderLookup<StructureSet>, SpigotWorldConfig)", """
            // Paper start - horrible hack because spigot creates a ton of direct Holders which lose track of the identifying key
            public static final class KeyedRandomSpreadStructurePlacement extends RandomSpreadStructurePlacement {
                public final net.minecraft.resources.ResourceKey<StructureSet> key;
                public KeyedRandomSpreadStructurePlacement(net.minecraft.resources.ResourceKey<StructureSet> key, net.minecraft.core.Vec3i locateOffset, FrequencyReductionMethod frequencyReductionMethod, float frequency, int salt, java.util.Optional<StructurePlacement.ExclusionZone> exclusionZone, int spacing, int separation, net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType spreadType) {
                    super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone, spacing, separation, spreadType);
                    this.key = key;
                }
            }
            // Paper end
        """);
        source.replace("before ChunkGeneratorStructureState/injectSpigot(List<Holder<StructureSet>>, SpigotWorldConfig)/if", "before ChunkGeneratorStructureState/injectSpigot(List<Holder<StructureSet>>, SpigotWorldConfig)/name", """
                    final Holder<StructureSet> newHolder; // Paper
                    if (structureset.placement() instanceof RandomSpreadStructurePlacement randomConfig && holder.unwrapKey().orElseThrow().location().getNamespace().equals(net.minecraft.resources.ResourceLocation.DEFAULT_NAMESPACE)) { // Paper - check namespace cause datapacks could add structure sets with the same path
        """);
        source.insert("after ChunkGeneratorStructureState/injectSpigot(List<Holder<StructureSet>>, SpigotWorldConfig)/case [14/14]", """
                            // Paper start
                            case "ancient_cities":
                                seed = conf.ancientCitySeed;
                                break;
                            // Paper end
        """);
        source.replace("ChunkGeneratorStructureState/injectSpigot(List<Holder<StructureSet>>, SpigotWorldConfig)/call spacing", """
                    // Paper start
                        structureset = new StructureSet(structureset.structures(), new KeyedRandomSpreadStructurePlacement(holder.unwrapKey().orElseThrow(), randomConfig.locateOffset, randomConfig.frequencyReductionMethod, randomConfig.frequency, seed, randomConfig.exclusionZone, randomConfig.spacing(), randomConfig.separation(), randomConfig.spreadType()));
                        newHolder = Holder.direct(structureset); // I really wish we didn't have to do this here
                    } else {
                        newHolder = holder;
        """);
        source.replace("after ChunkGeneratorStructureState/injectSpigot(List<Holder<StructureSet>>, SpigotWorldConfig)/if", "after ChunkGeneratorStructureState/injectSpigot(List<Holder<StructureSet>>, SpigotWorldConfig)/call direct", """
                    return newHolder;
                    // Paper end
        """);
        source.replace("before ChunkGeneratorStructureState/<init>(RandomState, BiomeSource, long, long, List<Holder<StructureSet>>)", "head ChunkGeneratorStructureState/<init>(RandomState, BiomeSource, long, long, List<Holder<StructureSet>>)", """
            private ChunkGeneratorStructureState(RandomState noiseConfig, BiomeSource biomeSource, long structureSeed, long concentricRingSeed, List<Holder<StructureSet>> structureSets, SpigotWorldConfig conf) { // Paper
        """);
        source.insert("tail ChunkGeneratorStructureState/<init>(RandomState, BiomeSource, long, long, List<Holder<StructureSet>>)", """
                this.conf = conf; // Paper
        """);
        source.insert("before ChunkGeneratorStructureState/generateRingPositions(Holder<StructureSet>, ConcentricRingsStructurePlacement)/call setSeed", """
                    // Paper start
                    if (this.conf.strongholdSeed != null && structureSetEntry.is(net.minecraft.world.level.levelgen.structure.BuiltinStructureSets.STRONGHOLDS)) {
                        randomsource.setSeed(this.conf.strongholdSeed);
                    } else {
                    // Paper end
        """);
        source.insert("before ChunkGeneratorStructureState/generateRingPositions(Holder<StructureSet>, ConcentricRingsStructurePlacement)/d0", """
                    } // Paper
        """);
        source.replace("after ChunkGeneratorStructureState/hasStructureChunkInRange(Holder<StructureSet>, int, int, int)/i1", "after ChunkGeneratorStructureState/hasStructureChunkInRange(Holder<StructureSet>, int, int, int)/call isStructureChunk", """
                        if (structureplacement.isStructureChunk(this, l, i1, structureplacement instanceof KeyedRandomSpreadStructurePlacement keyed ? keyed.key : null)) { // Paper - add missing structure set configs
        """);
    }
}
