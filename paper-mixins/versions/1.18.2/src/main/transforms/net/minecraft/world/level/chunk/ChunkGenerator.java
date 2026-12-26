package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ChunkGenerator/generateRingPositions(StructureSet, ConcentricRingsStructurePlacement)/call setSeed", """
                    // Paper start
                    if (this.conf.strongholdSeed != null && this.structureSets.getResourceKey(holder).orElse(null) == net.minecraft.world.level.levelgen.structure.BuiltinStructureSets.STRONGHOLDS) {
                        random.setSeed(this.conf.strongholdSeed);
                    } else {
                    // Paper end
        """);
        source.insert("before ChunkGenerator/generateRingPositions(StructureSet, ConcentricRingsStructurePlacement)/d0", """
                    } // Paper
        """);
        source.insert("before ChunkGenerator/findNearestMapFeature(ServerLevel, HolderSet<ConfiguredStructureFeature<?, ?>>, BlockPos, int, boolean)/set", """
                // Paper start - StructureLocateEvent
                final org.bukkit.World world = worldserver.getWorld();
                final org.bukkit.Location origin = net.minecraft.server.MCUtil.toLocation(worldserver, center);
                final var paperRegistry = io.papermc.paper.registry.PaperRegistry.getRegistry(io.papermc.paper.registry.RegistryKey.CONFIGURED_STRUCTURE_REGISTRY);
                final List<io.papermc.paper.world.structure.ConfiguredStructure> configuredStructures = new ArrayList<>();
                for (Holder<net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature<?, ?>> holder : holderset) {
                    configuredStructures.add(paperRegistry.convertToApi(holder));
                }
                final io.papermc.paper.event.world.StructuresLocateEvent event = new io.papermc.paper.event.world.StructuresLocateEvent(world, origin, configuredStructures, radius, skipExistingChunks);
                if (!event.callEvent()) {
                    return null;
                }
                if (event.getResult() != null) {
                    return Pair.of(net.minecraft.server.MCUtil.toBlockPosition(event.getResult().position()), paperRegistry.getMinecraftHolder(event.getResult().configuredStructure()));
                }
                center = net.minecraft.server.MCUtil.toBlockPosition(event.getOrigin());
                radius = event.getRadius();
                skipExistingChunks = event.shouldFindUnexplored();
                holderset = HolderSet.direct(paperRegistry::getMinecraftHolder, event.getConfiguredStructures());
                // Paper end
        """);
        source.insert("before ChunkGenerator/getNearestGeneratedStructure(Set<Holder<ConfiguredStructureFeature<?, ?>>>, LevelReader, StructureFeatureManager, int, int, int, boolean, long, RandomSpreadStructurePlacement)/iterator", """
                            if (!iworldreader.getWorldBorder().isChunkInBounds(chunkcoordintpair.x, chunkcoordintpair.z)) { continue; } // Paper
        """);
        source.replace("before ChunkGenerator/addVanillaDecorations(WorldGenLevel, ChunkAccess, StructureFeatureManager)/iregistry1", "before ChunkGenerator/addVanillaDecorations(WorldGenLevel, ChunkAccess, StructureFeatureManager)/call max", """
                        Registry<PlacedFeature> iregistry1 = generatoraccessseed.registryAccess().registryOrThrow(Registry.PLACED_FEATURE_REGISTRY); // Paper - diff on change
        """);
        source.replace("ChunkGenerator/addVanillaDecorations(WorldGenLevel, ChunkAccess, StructureFeatureManager)/call setFeatureSeed [2/2]", """
                                    // Paper start - change populationSeed used in random
                                    long featurePopulationSeed = i;
                                    final net.minecraft.resources.ResourceLocation location = iregistry1.getKey(placedfeature);
                                    final long configFeatureSeed = generatoraccessseed.getMinecraftWorld().paperConfig.featureSeeds.getLong(location);
                                    if (configFeatureSeed != -1) {
                                        featurePopulationSeed = seededrandom.setDecorationSeed(configFeatureSeed, blockposition.getX(), blockposition.getZ()); // See seededrandom.setDecorationSeed from above
                                    }
                                    seededrandom.setFeatureSeed(featurePopulationSeed, l1, l);
                                    // Paper end
        """);
    }
}
