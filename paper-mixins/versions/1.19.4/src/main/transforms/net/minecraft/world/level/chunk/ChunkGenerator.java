package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkGenerator/createBiomes(Executor, RandomState, Blender, StructureManager, ChunkAccess)/call backgroundExecutor", "tail ChunkGenerator/createBiomes(Executor, RandomState, Blender, StructureManager, ChunkAccess)", """
                }), executor); // Paper - run with supplied executor
        """);
        source.insert("after ChunkGenerator/findNearestMapStructure(ServerLevel, HolderSet<Structure>, BlockPos, int, boolean)/world", """
                // Paper start - StructuresLocateEvent
                final org.bukkit.World bukkitWorld = world.getWorld();
                final org.bukkit.Location origin = io.papermc.paper.util.MCUtil.toLocation(world, center);
                final List<org.bukkit.generator.structure.Structure> apiStructures = structures.stream().map(Holder::value).map(nms -> org.bukkit.craftbukkit.generator.strucutre.CraftStructure.minecraftToBukkit(nms, world.registryAccess())).toList();
                if (!apiStructures.isEmpty()) {
                    final io.papermc.paper.event.world.StructuresLocateEvent event = new io.papermc.paper.event.world.StructuresLocateEvent(bukkitWorld, origin, apiStructures, radius, skipReferencedStructures);
                    if (!event.callEvent()) {
                        return null;
                    }
                    if (event.getResult() != null) {
                        return Pair.of(io.papermc.paper.util.MCUtil.toBlockPos(event.getResult().pos()), world.registryAccess().registryOrThrow(Registries.STRUCTURE).wrapAsHolder(org.bukkit.craftbukkit.generator.strucutre.CraftStructure.bukkitToMinecraft(event.getResult().structure())));
                    }
                    center = io.papermc.paper.util.MCUtil.toBlockPosition(event.getOrigin());
                    radius = event.getRadius();
                    skipReferencedStructures = event.shouldFindUnexplored();
                    structures = HolderSet.direct(api -> world.registryAccess().registryOrThrow(Registries.STRUCTURE).wrapAsHolder(org.bukkit.craftbukkit.generator.strucutre.CraftStructure.bukkitToMinecraft(api)), event.getStructures());
                }
                // Paper end
        """);
        source.insert("after ChunkGenerator/getNearestGeneratedStructure(Set<Holder<Structure>>, ServerLevel, StructureManager, BlockPos, boolean, ConcentricRingsStructurePlacement)/type_cast", """
                        if (!world.getWorldBorder().isChunkInBounds(chunkcoordintpair.x, chunkcoordintpair.z)) { continue; } // Paper
        """);
        source.replace("ChunkGenerator/addVanillaDecorations(WorldGenLevel, ChunkAccess, StructureManager)/call setFeatureSeed [2/2]", """
                                    // Paper start - change populationSeed used in random
                                    long featurePopulationSeed = i;
                                    final long configFeatureSeed = generatoraccessseed.getMinecraftWorld().paperConfig().featureSeeds.features.getLong(placedfeature.feature());
                                    if (configFeatureSeed != -1) {
                                        featurePopulationSeed = seededrandom.setDecorationSeed(configFeatureSeed, blockposition.getX(), blockposition.getZ()); // See seededrandom.setDecorationSeed from above
                                    }
                                    seededrandom.setFeatureSeed(featurePopulationSeed, l1, l);
                                    // Paper end
        """);
        source.replace("before ChunkGenerator/createStructures(RegistryAccess, ChunkGeneratorStructureState, StructureManager, ChunkAccess, StructureTemplateManager)/call isStructureChunk", "before ChunkGenerator/createStructures(RegistryAccess, ChunkGeneratorStructureState, StructureManager, ChunkAccess, StructureTemplateManager)/equal_to", """
                    if (structureplacement.isStructureChunk(placementCalculator, chunkcoordintpair.x, chunkcoordintpair.z, structureplacement instanceof net.minecraft.world.level.chunk.ChunkGeneratorStructureState.KeyedRandomSpreadStructurePlacement keyed ? keyed.key : null)) { // Paper - add missing structure set configs
        """);
    }
}
