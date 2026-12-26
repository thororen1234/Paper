package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NaturalSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)", """
                // Paper start - Optional per player mob spawns
                return createState(spawningChunkCount, entities, chunkSource, densityCapper, false);
            }

            public static NaturalSpawner.SpawnState createState(int spawningChunkCount, Iterable<Entity> entities, NaturalSpawner.ChunkGetter chunkSource, LocalMobCapCalculator densityCapper, boolean countMobs) {
                // Paper end - Optional per player mob spawns
        """);
        source.insert("before NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)/blockposition", """
                        // Paper start - Only count natural spawns
                        if (!entity.level().paperConfig().entities.spawning.countAllMobsForSpawning &&
                            !(entity.spawnReason == org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL ||
                                entity.spawnReason == org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN)) {
                            continue;
                        }
                        // Paper end - Only count natural spawns
        """);
        source.replace("before NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)/if [5/5]", "before NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)/call addMob", """
                            if (densityCapper != null && entity instanceof Mob) { // Paper - Optional per player mob spawns
        """);
        source.insert("after NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)/call addTo", """
                            // Paper start - Optional per player mob spawns
                            if (countMobs) {
                                chunk.level.getChunkSource().chunkMap.updatePlayerMobTypeMap(entity);
                            }
                            // Paper end - Optional per player mob spawns
        """);
        source.replace("NaturalSpawner/spawnForChunk(ServerLevel, LevelChunk, NaturalSpawner.SpawnState, boolean, boolean, boolean)/call getPos", """
                    // Paper start - Optional per player mob spawns; only allow spawns upto the limit per chunk and update count afterwards
                    int currEntityCount = info.mobCategoryCounts.getInt(enumcreaturetype);
                    int k1 = limit * info.getSpawnableChunkCount() / NaturalSpawner.MAGIC_NUMBER;
                    int difference = k1 - currEntityCount;

                    if (world.paperConfig().entities.spawning.perPlayerMobSpawns) {
                        int minDiff = Integer.MAX_VALUE;
                        final com.destroystokyo.paper.util.maplist.ReferenceList<net.minecraft.server.level.ServerPlayer> inRange =
                            world.chunkSource.chunkMap.getNearbyPlayers().getPlayers(chunk.getPos(), io.papermc.paper.util.player.NearbyPlayers.NearbyMapType.TICK_VIEW_DISTANCE);
                        if (inRange != null) {
                            final Object[] backingSet = inRange.getRawData();
                            for (int k = 0, len = inRange.size(); k < len; k++) {
                                minDiff = Math.min(limit - world.getChunkSource().chunkMap.getMobCountNear((net.minecraft.server.level.ServerPlayer)backingSet[k], enumcreaturetype), minDiff);
                            }
                        }
                        difference = (minDiff == Integer.MAX_VALUE) ? 0 : minDiff;
                    }
                    if ((spawnAnimals || !enumcreaturetype.isFriendly()) && (spawnMonsters || enumcreaturetype.isFriendly()) && (rareSpawn || !enumcreaturetype.isPersistent()) && difference > 0) {
                        // Paper end - Optional per player mob spawns
        """);
        source.replace("NaturalSpawner/spawnForChunk(ServerLevel, LevelChunk, NaturalSpawner.SpawnState, boolean, boolean, boolean)/call spawnCategoryForChunk", """
                        // Paper start - Optional per player mob spawns
                        int spawnCount = NaturalSpawner.spawnCategoryForChunk(enumcreaturetype, world, chunk, spawnercreature_c, info::afterSpawn,
                            difference, world.paperConfig().entities.spawning.perPlayerMobSpawns ? world.getChunkSource().chunkMap::updatePlayerMobTypeMap : null);
                        info.mobCategoryCounts.mergeInt(enumcreaturetype, spawnCount, Integer::sum);
                        // Paper end - Optional per player mob spawns
        """);
        source.insert("before NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)", """
            // Paper start - Add mobcaps commands
            public static int globalLimitForCategory(final ServerLevel level, final MobCategory category, final int spawnableChunkCount) {
                final int categoryLimit = level.getWorld().getSpawnLimitUnsafe(CraftSpawnCategory.toBukkit(category));
                if (categoryLimit < 1) {
                    return categoryLimit;
                }
                return categoryLimit * spawnableChunkCount / NaturalSpawner.MAGIC_NUMBER;
            }
            // Paper end - Add mobcaps commands

        """);
        source.insert("head NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)", """
                // Paper start - Optional per player mob spawns
                spawnCategoryForChunk(group, world, chunk, checker, runner, Integer.MAX_VALUE, null);
            }
            public static int spawnCategoryForChunk(MobCategory group, ServerLevel world, LevelChunk chunk, NaturalSpawner.SpawnPredicate checker, NaturalSpawner.AfterSpawnCallback runner, int maxSpawns, Consumer<Entity> trackEntity) {
                // Paper end - Optional per player mob spawns
        """);
        source.replace("after NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/plus", "after NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/expression_statement", """
                    return NaturalSpawner.spawnCategoryForPosition(group, world, chunk, blockposition, checker, runner, maxSpawns, trackEntity); // Paper - Optional per player mob spawns
        """);
        source.insert("tail NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)", """
                return 0; // Paper - Optional per player mob spawns
        """);
        source.insert("before NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)", """
            // Paper start - Optional per player mob spawns
        """);
        source.insert("head NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)", """
                spawnCategoryForPosition(group, world,chunk, pos, checker, runner, Integer.MAX_VALUE, null);
            }
            public static int spawnCategoryForPosition(MobCategory group, ServerLevel world, ChunkAccess chunk, BlockPos pos, NaturalSpawner.SpawnPredicate checker, NaturalSpawner.AfterSpawnCallback runner, int maxSpawns, Consumer<Entity> trackEntity) {
            // Paper end - Optional per player mob spawns
        """);
        source.replace("after NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/i", "after NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/iblockdata", """
                BlockState iblockdata = world.getBlockStateIfLoadedAndInBounds(pos); // Paper - don't load chunks for mob spawn
                int j = 0; // Paper - Optional per player mob spawns; moved up
        """);
        source.replace("NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call isRedstoneConductor", """
                if (iblockdata != null && !iblockdata.isRedstoneConductor(chunk, pos)) { // Paper - don't load chunks for mob spawn
        """);
        source.replace("NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/j", """
                    //int j = 0; // Paper - Optional per player mob spawns; moved up
        """);
        source.replace("NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call isRightDistanceToPlayerAndSpawnPoint", """
                                        if (world.isLoadedAndInBounds(blockposition_mutableblockposition) && NaturalSpawner.isRightDistanceToPlayerAndSpawnPoint(world, chunk, blockposition_mutableblockposition, d2)) { // Paper - don't load chunks for mob spawn
        """);
        source.replace("NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call test", """
                                            // Paper start - PreCreatureSpawnEvent
                                            PreSpawnStatus doSpawning = isValidSpawnPostitionForType(world, group, structuremanager, chunkgenerator, biomesettingsmobs_c, blockposition_mutableblockposition, d2);
                                            // Paper start - per player mob count backoff
                                            if (doSpawning == PreSpawnStatus.ABORT || doSpawning == PreSpawnStatus.CANCELLED) {
                                                world.getChunkSource().chunkMap.updateFailurePlayerMobTypeMap(blockposition_mutableblockposition.getX() >> 4, blockposition_mutableblockposition.getZ() >> 4, group);
                                            }
                                            // Paper end - per player mob count backoff
                                            if (doSpawning == PreSpawnStatus.ABORT) {
                                                return j; // Paper - Optional per player mob spawns
                                            }
                                            if (doSpawning == PreSpawnStatus.SUCCESS && checker.test(biomesettingsmobs_c.type, blockposition_mutableblockposition, chunk)) {
                                                // Paper end - PreCreatureSpawnEvent
        """);
        source.replace("head NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/block [12/16]", "tail NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/block [12/16]", """
                                                    return j; // Paper - Optional per player mob spawns
        """);
        source.insert("after NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call run", """
                                                        // Paper start - Optional per player mob spawns
                                                        if (trackEntity != null) {
                                                            trackEntity.accept(entityinsentient);
                                                        }
                                                        // Paper end - Optional per player mob spawns
        """);
        source.replace("before NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/greater_than_equal", "tail NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/block [15/16]", """
                                                    if (j >= entityinsentient.getMaxSpawnClusterSize() || j >= maxSpawns) { // Paper - Optional per player mob spawns
                                                        return j; // Paper - Optional per player mob spawns
        """);
        source.insert("tail NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)", """
                return j; // Paper - Optional per player mob spawns
        """);
        source.replace("before NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)", "head NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)", """
            // Paper start - PreCreatureSpawnEvent
            private enum PreSpawnStatus {
                FAIL,
                SUCCESS,
                CANCELLED,
                ABORT
            }
            private static PreSpawnStatus isValidSpawnPostitionForType(ServerLevel world, MobCategory group, StructureManager structureAccessor, ChunkGenerator chunkGenerator, MobSpawnSettings.SpawnerData spawnEntry, BlockPos.MutableBlockPos pos, double squaredDistance) {
                // Paper end - PreCreatureSpawnEvent
        """);
        //? if >= 1.20.6 {
        source.replace("before NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)/plus", "tail NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)", """
                // Paper start - PreCreatureSpawnEvent
                com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                    io.papermc.paper.util.MCUtil.toLocation(world, pos),
                    org.bukkit.craftbukkit.entity.CraftEntityType.minecraftToBukkit(entitytypes), SpawnReason.NATURAL
                );
                if (!event.callEvent()) {
                    if (event.shouldAbortSpawn()) {
                        return PreSpawnStatus.ABORT;
                    }
                    return PreSpawnStatus.CANCELLED;
                }
                // Paper end - PreCreatureSpawnEvent

                return entitytypes.getCategory() == MobCategory.MISC ? PreSpawnStatus.FAIL : (!entitytypes.canSpawnFarFromPlayer() && squaredDistance > (double) (entitytypes.getCategory().getDespawnDistance() * entitytypes.getCategory().getDespawnDistance()) ? PreSpawnStatus.FAIL : (entitytypes.canSummon() && NaturalSpawner.canSpawnMobAt(world, structureAccessor, chunkGenerator, group, spawnEntry, pos) ? (!SpawnPlacements.isSpawnPositionOk(entitytypes, world, pos) ? PreSpawnStatus.FAIL : (!SpawnPlacements.checkSpawnRules(entitytypes, world, MobSpawnType.NATURAL, pos, world.random) ? PreSpawnStatus.FAIL : world.noCollision(entitytypes.getSpawnAABB((double) pos.getX() + 0.5D, (double) pos.getY(), (double) pos.getZ() + 0.5D)) ? PreSpawnStatus.SUCCESS : PreSpawnStatus.FAIL)) : PreSpawnStatus.FAIL)); // Paper - PreCreatureSpawnEvent
        """);
        //?} else {
        /*source.insert("before NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)/equal_to", """
                // Paper start - PreCreatureSpawnEvent
                com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                    io.papermc.paper.util.MCUtil.toLocation(world, pos),
                    org.bukkit.craftbukkit.entity.CraftEntityType.minecraftToBukkit(entitytypes), SpawnReason.NATURAL
                );
                if (!event.callEvent()) {
                    if (event.shouldAbortSpawn()) {
                        return PreSpawnStatus.ABORT;
                    }
                    return PreSpawnStatus.CANCELLED;
                }
                // Paper end - PreCreatureSpawnEvent
        """);
        source.replace("after NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)/equal_to", "before NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)/multiply", """
                    return PreSpawnStatus.FAIL; // Paper - PreCreatureSpawnEvent
        """);
        source.replace("after NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)/multiply", "before NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)/call canSummon", """
                    return PreSpawnStatus.FAIL; // Paper - PreCreatureSpawnEvent
        """);
        source.replace("NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)/plus", """
                    boolean isValid = !NaturalSpawner.isSpawnPositionOk(entitypositiontypes_surface, world, pos, entitytypes) ? false : (!SpawnPlacements.checkSpawnRules(entitytypes, world, MobSpawnType.NATURAL, pos, world.random) ? false : world.noCollision(entitytypes.getAABB((double) pos.getX() + 0.5D, (double) pos.getY(), (double) pos.getZ() + 0.5D))); // Paper - PreCreatureSpawnEvent
                    return isValid ? PreSpawnStatus.SUCCESS : PreSpawnStatus.FAIL; // Paper - PreCreatureSpawnEvent
        """);
        source.replace("head NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)/block [5/5]", "tail NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)/block [5/5]", """
                    return PreSpawnStatus.FAIL; // Paper - PreCreatureSpawnEvent
        """);
        *///?}
        source.insert("after NaturalSpawner/getMobForSpawn(ServerLevel, EntityType<?>)/use exception", """
                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception); // Paper - ServerExceptionEvent
        """);
        source.insert("after NaturalSpawner/spawnMobsForChunkGeneration(ServerLevelAccessor, Holder<Biome>, ChunkPos, RandomSource)/call warn", """
                                            com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception); // Paper - ServerExceptionEvent
        """);
        source.replace("after NaturalSpawner/SpawnState/afterSpawn(Mob, ChunkAccess)/call addTo", "tail NaturalSpawner/SpawnState/afterSpawn(Mob, ChunkAccess)", """
                    if (this.localMobCapCalculator != null) this.localMobCapCalculator.addMob(new ChunkPos(blockposition), enumcreaturetype); // Paper - Optional per player mob spawns
        """);
        source.insert("before NaturalSpawner/SpawnState/canSpawnForCategory(MobCategory, ChunkPos, int)/return", """
                    if (this.localMobCapCalculator == null) return this.mobCategoryCounts.getInt(enumcreaturetype) < i; // Paper - Optional per player mob spawns
        """);
    }
}
