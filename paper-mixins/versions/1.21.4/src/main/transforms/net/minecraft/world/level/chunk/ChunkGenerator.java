package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkGenerator/createState(HolderLookup<StructureSet>, RandomState, long)", "tail ChunkGenerator/createState(HolderLookup<StructureSet>, RandomState, long)", """
            public ChunkGeneratorStructureState createState(HolderLookup<StructureSet> structureSetLookup, RandomState randomState, long seed, org.spigotmc.SpigotWorldConfig conf) { // Spigot
                return ChunkGeneratorStructureState.createForNormal(randomState, seed, this.biomeSource, structureSetLookup, conf); // Spigot
        """);
        source.replace("before ChunkGenerator/createBiomes(RandomState, Blender, StructureManager, ChunkAccess)/use Util", "tail ChunkGenerator/createBiomes(RandomState, Blender, StructureManager, ChunkAccess)", """
                }, Runnable::run);  // Paper - rewrite chunk system
        """);
        source.insert("before ChunkGenerator/findNearestMapStructure(ServerLevel, HolderSet<Structure>, BlockPos, int, boolean)/generatorState", """
                // Paper start - StructuresLocateEvent
                final org.bukkit.World bukkitWorld = level.getWorld();
                final org.bukkit.Location origin = io.papermc.paper.util.MCUtil.toLocation(level, pos);
                final List<org.bukkit.generator.structure.Structure> apiStructures = structure.stream().map(Holder::value).map(nms -> org.bukkit.craftbukkit.generator.structure.CraftStructure.minecraftToBukkit(nms)).toList();
                if (!apiStructures.isEmpty()) {
                    final io.papermc.paper.event.world.StructuresLocateEvent event = new io.papermc.paper.event.world.StructuresLocateEvent(bukkitWorld, origin, apiStructures, searchRadius, skipKnownStructures);
                    if (!event.callEvent()) {
                        return null;
                    }
                    if (event.getResult() != null) {
                        return Pair.of(io.papermc.paper.util.MCUtil.toBlockPos(event.getResult().pos()), level.registryAccess().lookupOrThrow(Registries.STRUCTURE).wrapAsHolder(org.bukkit.craftbukkit.generator.structure.CraftStructure.bukkitToMinecraft(event.getResult().structure())));
                    }
                    pos = io.papermc.paper.util.MCUtil.toBlockPosition(event.getOrigin());
                    searchRadius = event.getRadius();
                    skipKnownStructures = event.shouldFindUnexplored();
                    structure = HolderSet.direct(api -> level.registryAccess().lookupOrThrow(Registries.STRUCTURE).wrapAsHolder(org.bukkit.craftbukkit.generator.structure.CraftStructure.bukkitToMinecraft(api)), event.getStructures());
                }
                // Paper end
        """);
        source.insert("before ChunkGenerator/getNearestGeneratedStructure(Set<Holder<Structure>>, ServerLevel, StructureManager, BlockPos, boolean, ConcentricRingsStructurePlacement)/access x", """
                        if (!level.paperConfig().environment.locateStructuresOutsideWorldBorder && !level.getWorldBorder().isChunkInBounds(chunkPos.x, chunkPos.z)) { continue; } // Paper - Bound treasure maps to world border
        """);
        source.replace("before ChunkGenerator/getNearestGeneratedStructure(Set<Holder<Structure>>, LevelReader, StructureManager, int, int, int, boolean, long, RandomSpreadStructurePlacement)/flag", "after ChunkGenerator/getNearestGeneratedStructure(Set<Holder<Structure>>, LevelReader, StructureManager, int, int, int, boolean, long, RandomSpreadStructurePlacement)/use flag", """
                    // Paper start - Perf: iterate over border chunks instead of entire square chunk area
                    final int radius = z;
                    boolean flag = i == -z || i == z; final boolean onBorderAlongZAxis = flag; // Paper - OBFHELPER

                    for (int i1 = -radius; i1 <= radius; i1 += onBorderAlongZAxis ? 1 : radius * 2) {
                        // boolean flag1 = i1 == -z || i1 == z;
                        // if (flag || flag1) {
                        if (true) {
                    // Paper end - Perf: iterate over border chunks instead of entire square chunk area
        """);
        source.replace("ChunkGenerator/getStructureGeneratingAt(Set<Holder<Structure>>, LevelReader, StructureManager, boolean, StructurePlacement, ChunkPos)/chunk", """
                        ChunkAccess chunk = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevelReader)level).moonrise$syncLoadNonFull(chunkPos.x, chunkPos.z, ChunkStatus.STRUCTURE_STARTS); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkGenerator/applyBiomeDecoration(WorldGenLevel, ChunkAccess, StructureManager)", "after ChunkGenerator/applyBiomeDecoration(WorldGenLevel, ChunkAccess, StructureManager)/chunk", """
            public void addVanillaDecorations(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) { // CraftBukkit - rename
        """);
        source.replace("after ChunkGenerator/applyBiomeDecoration(WorldGenLevel, ChunkAccess, StructureManager)/supplier1", "after ChunkGenerator/applyBiomeDecoration(WorldGenLevel, ChunkAccess, StructureManager)/use i [9/9]", """
                                    // Paper start - Configurable feature seeds; change populationSeed used in random
                                    long featurePopulationSeed = l;
                                    final long configFeatureSeed = level.getMinecraftWorld().paperConfig().featureSeeds.features.getLong(placedFeature.feature());
                                    if (configFeatureSeed != -1) {
                                        featurePopulationSeed = worldgenRandom.setDecorationSeed(configFeatureSeed, blockPos.getX(), blockPos.getZ()); // See WorldgenRandom.setDecorationSeed from above
                                    }
                                    worldgenRandom.setFeatureSeed(featurePopulationSeed, i3, i);
                                    // Paper end - Configurable feature seeds
        """);
        source.insert("after ChunkGenerator/applyBiomeDecoration(WorldGenLevel, ChunkAccess, StructureManager)", """
           // CraftBukkit start
            public void applyBiomeDecoration(WorldGenLevel world, ChunkAccess chunk, StructureManager structureAccessor) {
                this.applyBiomeDecoration(world, chunk, structureAccessor, true);
            }

            public void applyBiomeDecoration(WorldGenLevel generatoraccessseed, ChunkAccess ichunkaccess, StructureManager structuremanager, boolean vanilla) {
                if (vanilla) {
                    this.addVanillaDecorations(generatoraccessseed, ichunkaccess, structuremanager);
                }

                org.bukkit.World world = generatoraccessseed.getMinecraftWorld().getWorld();
                // only call when a populator is present (prevents unnecessary entity conversion)
                if (!world.getPopulators().isEmpty()) {
                    org.bukkit.craftbukkit.generator.CraftLimitedRegion limitedRegion = new org.bukkit.craftbukkit.generator.CraftLimitedRegion(generatoraccessseed, ichunkaccess.getPos());
                    int x = ichunkaccess.getPos().x;
                    int z = ichunkaccess.getPos().z;
                    for (org.bukkit.generator.BlockPopulator populator : world.getPopulators()) {
                        WorldgenRandom seededrandom = new WorldgenRandom(new net.minecraft.world.level.levelgen.LegacyRandomSource(generatoraccessseed.getSeed()));
                        seededrandom.setDecorationSeed(generatoraccessseed.getSeed(), x, z);
                        populator.populate(world, new org.bukkit.craftbukkit.util.RandomSourceWrapper.RandomWrapper(seededrandom), x, z, limitedRegion);
                    }
                    limitedRegion.saveEntities();
                    limitedRegion.breakLink();
                }
            }
            // CraftBukkit end
        """);
        source.replace("ChunkGenerator/createStructures(RegistryAccess, ChunkGeneratorStructureState, StructureManager, ChunkAccess, StructureTemplateManager, ResourceKey<Level>)/call isStructureChunk", """
                            if (structurePlacement.isStructureChunk(structureState, pos.x, pos.z, structurePlacement instanceof net.minecraft.world.level.chunk.ChunkGeneratorStructureState.KeyedRandomSpreadStructurePlacement keyed ? keyed.key : null)) { // Paper - Add missing structure set seed configs
        """);
        source.insert("before ChunkGenerator/tryGenerateStructure(StructureSet.StructureSelectionEntry, StructureManager, RegistryAccess, RandomState, StructureTemplateManager, long, ChunkAccess, ChunkPos, SectionPos, ResourceKey<Level>)/expression_statement", """
                    // CraftBukkit start
                    BoundingBox box = structureStart.getBoundingBox();
                    org.bukkit.event.world.AsyncStructureSpawnEvent event = new org.bukkit.event.world.AsyncStructureSpawnEvent(structureManager.level.getMinecraftWorld().getWorld(), org.bukkit.craftbukkit.generator.structure.CraftStructure.minecraftToBukkit(structure), new org.bukkit.util.BoundingBox(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ()), chunkPos.x, chunkPos.z);
                    org.bukkit.Bukkit.getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return true;
                    }
                    // CraftBukkit end
        """);
    }
}
