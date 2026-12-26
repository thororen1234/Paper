package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NaturalSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access server", """
        import net.minecraft.server.level.ServerPlayer;
        """);
        source.insert("before NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter)", """
            // Paper start - add countMobs parameter
        """);
        source.insert("head NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter)", """
                return createState(spawningChunkCount, entities, chunkSource, false);
            }
            public static NaturalSpawner.SpawnState createState(int spawningChunkCount, Iterable<Entity> entities, NaturalSpawner.ChunkGetter chunkSource, boolean countMobs) {
            // Paper end - add countMobs parameter
        """);
        source.replace("before NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter)/conditional_and", "before NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter)/continue", """
                        if ((entityinsentient instanceof net.minecraft.world.entity.monster.piglin.Piglin || entityinsentient instanceof net.minecraft.world.entity.monster.hoglin.Hoglin || entityinsentient.removeWhenFarAway(0)) && entityinsentient.isPersistenceRequired()) { // Paper - what a jank fix, CBs like totally tried to change what removeWhenFarAway does, that method isnt even called here in vanilla, idk wtf is going on
        """);
        source.insert("before NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter)/blockposition", """
                        // Paper start - Only count natural spawns
                        if (!entity.level.paperConfig.countAllMobsForSpawning &&
                            !(entity.spawnReason == org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL ||
                                entity.spawnReason == org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN)) {
                            continue;
                        }
                        // Paper end
        """);
        source.insert("after NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter)/call addTo", """
                            // Paper start
                            if (countMobs) {
                                chunk.level.getChunkSource().chunkMap.updatePlayerMobTypeMap(entity);
                            }
                            // Paper end
        """);
        source.replace("NaturalSpawner/spawnForChunk(ServerLevel, LevelChunk, NaturalSpawner.SpawnState, boolean, boolean, boolean)/limit", """
                    final int limit = limitForCategory(world, enumcreaturetype); // Paper
        """);
        source.replace("before NaturalSpawner/spawnForChunk(ServerLevel, LevelChunk, NaturalSpawner.SpawnState, boolean, boolean, boolean)/use MONSTER", "after NaturalSpawner/spawnForChunk(ServerLevel, LevelChunk, NaturalSpawner.SpawnState, boolean, boolean, boolean)/case [6/6]", """
                        // Paper start - not mindiff so we get conflict on change
                        case MONSTER -> spawnThisTick = spawnMonsterThisTick;
                        case CREATURE -> spawnThisTick = spawnAnimalThisTick;
                        case WATER_CREATURE -> spawnThisTick = spawnWaterThisTick;
                        case UNDERGROUND_WATER_CREATURE -> spawnThisTick = spawnWaterUndergroundCreatureThisTick;
                        case AMBIENT -> spawnThisTick = spawnAmbientThisTick;
                        case WATER_AMBIENT -> spawnThisTick = spawnWaterAmbientThisTick;
                        // Paper end
        """);
        source.replace("NaturalSpawner/spawnForChunk(ServerLevel, LevelChunk, NaturalSpawner.SpawnState, boolean, boolean, boolean)/call isFriendly", """
                    // Paper start - only allow spawns upto the limit per chunk and update count afterwards
                    int currEntityCount = info.mobCategoryCounts.getInt(enumcreaturetype);
                    int k1 = limit * info.getSpawnableChunkCount() / NaturalSpawner.MAGIC_NUMBER;
                    int difference = k1 - currEntityCount;

                    if (world.paperConfig.perPlayerMobSpawns) {
                        int minDiff = Integer.MAX_VALUE;
                        for (ServerPlayer entityplayer : world.getChunkSource().chunkMap.playerMobDistanceMap.getPlayersInRange(chunk.getPos())) {
                            minDiff = Math.min(limit - world.getChunkSource().chunkMap.getMobCountNear(entityplayer, enumcreaturetype), minDiff);
                        }
                        difference = (minDiff == Integer.MAX_VALUE) ? 0 : minDiff;
                    }
                    // Paper end

                    // Paper start - per player mob spawning
                    if ((spawnAnimals || !enumcreaturetype.isFriendly()) && (spawnMonsters || enumcreaturetype.isFriendly()) && (rareSpawn || !enumcreaturetype.isPersistent()) && difference > 0) {
        """);
        source.replace("NaturalSpawner/spawnForChunk(ServerLevel, LevelChunk, NaturalSpawner.SpawnState, boolean, boolean, boolean)/call spawnCategoryForChunk", """
                        int spawnCount = NaturalSpawner.spawnCategoryForChunk(enumcreaturetype, world, chunk, spawnercreature_c, info::afterSpawn,
                            difference, world.paperConfig.perPlayerMobSpawns ? world.getChunkSource().chunkMap::updatePlayerMobTypeMap : null);
                        info.mobCategoryCounts.mergeInt(enumcreaturetype, spawnCount, Integer::sum);
                        // Paper end - per player mob spawning
        """);
        source.insert("before NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)", """
            // Paper start
            public static int limitForCategory(final ServerLevel world, final MobCategory enumcreaturetype) {
                return switch (enumcreaturetype) {
                    case MONSTER -> world.getWorld().getMonsterSpawnLimit();
                    case CREATURE -> world.getWorld().getAnimalSpawnLimit();
                    case WATER_CREATURE -> world.getWorld().getWaterAnimalSpawnLimit();
                    case UNDERGROUND_WATER_CREATURE -> world.getWorld().getWaterUndergroundCreatureSpawnLimit();
                    case AMBIENT -> world.getWorld().getAmbientSpawnLimit();
                    case WATER_AMBIENT -> world.getWorld().getWaterAmbientSpawnLimit();
                    default -> enumcreaturetype.getMaxInstancesPerChunk();
                };
            }

            public static int globalLimitForCategory(final ServerLevel level, final MobCategory category, final int spawnableChunkCount) {
                final int categoryLimit = limitForCategory(level, category);
                if (categoryLimit < 1) {
                    return categoryLimit;
                }
                return categoryLimit * spawnableChunkCount / NaturalSpawner.MAGIC_NUMBER;
            }
            // Paper end

            // Paper start - add parameters and int ret type
        """);
        source.insert("head NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)", """
                spawnCategoryForChunk(group, world, chunk, checker, runner);
            }
            public static int spawnCategoryForChunk(MobCategory group, ServerLevel world, LevelChunk chunk, NaturalSpawner.SpawnPredicate checker, NaturalSpawner.AfterSpawnCallback runner, int maxSpawns, Consumer<Entity> trackEntity) {
                // Paper end - add parameters and int ret type
        """);
        source.replace("after NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/plus", "after NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/type_cast", """
                    return NaturalSpawner.spawnCategoryForPosition(group, world, (ChunkAccess) chunk, blockposition, checker, runner, maxSpawns, trackEntity); // Paper
        """);
        source.insert("tail NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)", """
                return 0; // Paper
        """);
        source.insert("before NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)", """
            // Paper start - add maxSpawns parameter and return spawned mobs
        """);
        source.insert("head NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)", """
                spawnCategoryForPosition(group, world,chunk, pos, checker, runner);
            }
            public static int spawnCategoryForPosition(MobCategory group, ServerLevel world, ChunkAccess chunk, BlockPos pos, NaturalSpawner.SpawnPredicate checker, NaturalSpawner.AfterSpawnCallback runner, int maxSpawns, Consumer<Entity> trackEntity) {
            // Paper end - add maxSpawns parameter and return spawned mobs
        """);
        source.replace("after NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/i", "after NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/iblockdata", """
                BlockState iblockdata = world.getTypeIfLoadedAndInBounds(pos); // Paper - don't load chunks for mob spawn
                int j = 0; // Paper - moved up
        """);
        source.replace("NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call isRedstoneConductor", """
                if (iblockdata != null && !iblockdata.isRedstoneConductor(chunk, pos)) { // Paper - don't load chunks for mob spawn
        """);
        source.replace("NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/j", """
                    // Paper - moved up
        """);
        source.replace("after NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/d1", "after NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/entityhuman", """
                                    Player entityhuman = (chunk instanceof LevelChunk) ? ((LevelChunk)chunk).findNearestPlayer(d0, i, d1, 576.0D, net.minecraft.world.entity.EntitySelector.NO_SPECTATORS) : world.getNearestPlayer(d0, (double) i, d1, -1.0D, false); // Paper - use chunk's player cache to optimize search in range
        """);
        source.replace("NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call isRightDistanceToPlayerAndSpawnPoint", """
                                        if (world.isLoadedAndInBounds(blockposition_mutableblockposition) && NaturalSpawner.isRightDistanceToPlayerAndSpawnPoint(world, chunk, blockposition_mutableblockposition, d2)) { // Paper - don't load chunks for mob spawn
        """);
        source.replace("NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call test", """
                                            // Paper start
                                            Boolean doSpawning = isValidSpawnPostitionForType(world, group, structuremanager, chunkgenerator, biomesettingsmobs_c, blockposition_mutableblockposition, d2);
                                            if (doSpawning == null) {
                                                return j; // Paper
                                            }
                                            if (doSpawning && checker.test(biomesettingsmobs_c.type, blockposition_mutableblockposition, chunk)) {
                                                // Paper end
        """);
        source.replace("head NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/block [12/16]", "tail NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/block [12/16]", """
                                                    return j; // Paper
        """);
        source.insert("after NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call run", """
                                                        // Paper start
                                                        if (trackEntity != null) {
                                                            trackEntity.accept(entityinsentient);
                                                        }
                                                        // Paper end
        """);
        source.replace("before NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/greater_than_equal", "tail NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/block [15/16]", """
                                                    if (j >= entityinsentient.getMaxSpawnClusterSize() || j >= maxSpawns) { // Paper
                                                        return j; // Paper
        """);
        source.insert("tail NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)", """
                return j; // Paper
        """);
        source.replace("head NaturalSpawner/isRightDistanceToPlayerAndSpawnPoint(ServerLevel, ChunkAccess, BlockPos.MutableBlockPos, double)", "tail NaturalSpawner/isRightDistanceToPlayerAndSpawnPoint(ServerLevel, ChunkAccess, BlockPos.MutableBlockPos, double)", """
                return squaredDistance <= 576.0D ? false : (world.getSharedSpawnPos().closerThan((Position) (new Vec3((double) pos.getX() + 0.5D, (double) pos.getY(), (double) pos.getZ() + 0.5D)), 24.0D) ? false : Objects.equals(new ChunkPos(pos), chunk.getPos()) || world.isPositionEntityTicking((BlockPos) pos)); // Paper - diff on change, copy into caller
        """);
        source.replace("before NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureFeatureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)", "head NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureFeatureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)", """
            private static Boolean isValidSpawnPostitionForType(ServerLevel world, MobCategory group, StructureFeatureManager structureAccessor, ChunkGenerator chunkGenerator, MobSpawnSettings.SpawnerData spawnEntry, BlockPos.MutableBlockPos pos, double squaredDistance) { // Paper
        """);
        source.insert("before NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureFeatureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)/equal_to", """
                // Paper start
                com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event;
                org.bukkit.entity.EntityType type = org.bukkit.entity.EntityType.fromName(EntityType.getKey(entitytypes).getPath());
                if (type != null) {
                    event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                        net.minecraft.server.MCUtil.toLocation(world, pos),
                        type, SpawnReason.NATURAL
                    );
                    if (!event.callEvent()) {
                        if (event.shouldAbortSpawn()) {
                            return null;
                        }
                        return false;
                    }
                }
                // Paper end
        """);
        source.insert("after NaturalSpawner/getMobForSpawn(ServerLevel, EntityType<?>)/call warn", """
                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.insert("after NaturalSpawner/spawnMobsForChunkGeneration(ServerLevelAccessor, Biome, ChunkPos, Random)/call warn", """
                                            com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception); // Paper
        """);
    }
}
