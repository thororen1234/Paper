package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.1 {
        source.replace("before ChunkGenerator/createBiomes(RandomState, Blender, StructureManager, ChunkAccess)/call backgroundExecutor", "tail ChunkGenerator/createBiomes(RandomState, Blender, StructureManager, ChunkAccess)", """
                }), Runnable::run); // Paper - rewrite chunk system
        """);
        //?} else {
        /*source.replace("before ChunkGenerator/createBiomes(Executor, RandomState, Blender, StructureManager, ChunkAccess)/call backgroundExecutor", "tail ChunkGenerator/createBiomes(Executor, RandomState, Blender, StructureManager, ChunkAccess)", """
                }), executor); // Paper - run with supplied executor
        """);
        *///?}
        source.insert("after ChunkGenerator/findNearestMapStructure(ServerLevel, HolderSet<Structure>, BlockPos, int, boolean)/world", """
                // Paper start - StructuresLocateEvent
                final org.bukkit.World bukkitWorld = world.getWorld();
                final org.bukkit.Location origin = io.papermc.paper.util.MCUtil.toLocation(world, center);
                final List<org.bukkit.generator.structure.Structure> apiStructures = structures.stream().map(Holder::value).map(nms -> org.bukkit.craftbukkit.generator.structure.CraftStructure.minecraftToBukkit(nms)).toList();
                if (!apiStructures.isEmpty()) {
                    final io.papermc.paper.event.world.StructuresLocateEvent event = new io.papermc.paper.event.world.StructuresLocateEvent(bukkitWorld, origin, apiStructures, radius, skipReferencedStructures);
                    if (!event.callEvent()) {
                        return null;
                    }
                    if (event.getResult() != null) {
                        return Pair.of(io.papermc.paper.util.MCUtil.toBlockPos(event.getResult().pos()), world.registryAccess().registryOrThrow(Registries.STRUCTURE).wrapAsHolder(org.bukkit.craftbukkit.generator.structure.CraftStructure.bukkitToMinecraft(event.getResult().structure())));
                    }
                    center = io.papermc.paper.util.MCUtil.toBlockPosition(event.getOrigin());
                    radius = event.getRadius();
                    skipReferencedStructures = event.shouldFindUnexplored();
                    structures = HolderSet.direct(api -> world.registryAccess().registryOrThrow(Registries.STRUCTURE).wrapAsHolder(org.bukkit.craftbukkit.generator.structure.CraftStructure.bukkitToMinecraft(api)), event.getStructures());
                }
                // Paper end
        """);
        source.insert("after ChunkGenerator/getNearestGeneratedStructure(Set<Holder<Structure>>, ServerLevel, StructureManager, BlockPos, boolean, ConcentricRingsStructurePlacement)/type_cast", """
                        if (!world.paperConfig().environment.locateStructuresOutsideWorldBorder && !world.getWorldBorder().isChunkInBounds(chunkcoordintpair.x, chunkcoordintpair.z)) { continue; } // Paper - Bound treasure maps to world border
        """);
        source.replace("after ChunkGenerator/getNearestGeneratedStructure(Set<Holder<Structure>>, LevelReader, StructureManager, int, int, int, boolean, long, RandomSpreadStructurePlacement)/j1", "after ChunkGenerator/getNearestGeneratedStructure(Set<Holder<Structure>>, LevelReader, StructureManager, int, int, int, boolean, long, RandomSpreadStructurePlacement)/flag1", """
                    // Paper start - Perf: iterate over border chunks instead of entire square chunk area
                    boolean flag1 = j1 == -radius || j1 == radius; final boolean onBorderAlongZAxis = flag1; // Paper - OBFHELPER
        """);
        source.replace("before ChunkGenerator/getNearestGeneratedStructure(Set<Holder<Structure>>, LevelReader, StructureManager, int, int, int, boolean, long, RandomSpreadStructurePlacement)/k1", "after ChunkGenerator/getNearestGeneratedStructure(Set<Holder<Structure>>, LevelReader, StructureManager, int, int, int, boolean, long, RandomSpreadStructurePlacement)/flag2", """
                    for (int k1 = -radius; k1 <= radius; k1 += onBorderAlongZAxis ? 1 : radius * 2) {
                        // boolean flag2 = k1 == -radius || k1 == radius;
        """);
        source.replace("before ChunkGenerator/getNearestGeneratedStructure(Set<Holder<Structure>>, LevelReader, StructureManager, int, int, int, boolean, long, RandomSpreadStructurePlacement)/use flag1", "before ChunkGenerator/getNearestGeneratedStructure(Set<Holder<Structure>>, LevelReader, StructureManager, int, int, int, boolean, long, RandomSpreadStructurePlacement)/l1", """
                        // if (flag1 || flag2) {
                        if (true) {
                            // Paper end - Perf: iterate over border chunks instead of entire square chunk area
        """);
        source.replace("ChunkGenerator/getStructureGeneratingAt(Set<Holder<Structure>>, LevelReader, StructureManager, boolean, StructurePlacement, ChunkPos)/ichunkaccess",
        //? if >= 1.21.1 {
            """
                            ChunkAccess ichunkaccess = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevelReader)world).moonrise$syncLoadNonFull(pos.x, pos.z, ChunkStatus.STRUCTURE_STARTS); // Paper - rewrite chunk system
        """);
        //?} else {
        /*    """
                            ChunkAccess ichunkaccess = world.syncLoadNonFull(pos.x, pos.z, ChunkStatus.STRUCTURE_STARTS); // Paper - rewrite chunk system
        """);
        *///?}
        source.replace("ChunkGenerator/addVanillaDecorations(WorldGenLevel, ChunkAccess, StructureManager)/call setFeatureSeed [2/2]", """
                                    // Paper start - Configurable feature seeds; change populationSeed used in random
                                    long featurePopulationSeed = i;
                                    final long configFeatureSeed = generatoraccessseed.getMinecraftWorld().paperConfig().featureSeeds.features.getLong(placedfeature.feature());
                                    if (configFeatureSeed != -1) {
                                        featurePopulationSeed = seededrandom.setDecorationSeed(configFeatureSeed, blockposition.getX(), blockposition.getZ()); // See seededrandom.setDecorationSeed from above
                                    }
                                    seededrandom.setFeatureSeed(featurePopulationSeed, l1, l);
                                    // Paper end - Configurable feature seeds
        """);
        source.replace("before ChunkGenerator/createStructures(RegistryAccess, ChunkGeneratorStructureState, StructureManager, ChunkAccess, StructureTemplateManager)/call isStructureChunk", "before ChunkGenerator/createStructures(RegistryAccess, ChunkGeneratorStructureState, StructureManager, ChunkAccess, StructureTemplateManager)/equal_to", """
                    if (structureplacement.isStructureChunk(placementCalculator, chunkcoordintpair.x, chunkcoordintpair.z, structureplacement instanceof net.minecraft.world.level.chunk.ChunkGeneratorStructureState.KeyedRandomSpreadStructurePlacement keyed ? keyed.key : null)) { // Paper - Add missing structure set seed configs
        """);
    }
}
