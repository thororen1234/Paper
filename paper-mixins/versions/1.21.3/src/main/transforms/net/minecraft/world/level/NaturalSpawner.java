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
        source.insert("before NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)/use BlockPos", """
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
        source.replace("NaturalSpawner/getFilteredSpawningCategories(NaturalSpawner.SpawnState, boolean, boolean, boolean, ServerLevel)/use flag", """
                    if ((flag || !enumcreaturetype.isFriendly()) && (flag1 || enumcreaturetype.isFriendly()) && (flag2 || !enumcreaturetype.isPersistent()) && (worldserver.paperConfig().entities.spawning.perPlayerMobSpawns || spawnercreature_d.canSpawnForCategoryGlobal(enumcreaturetype, limit))) { // Paper - Optional per player mob spawns; remove global check, check later during the local one
        """);
        source.replace("NaturalSpawner/spawnForChunk(ServerLevel, LevelChunk, NaturalSpawner.SpawnState, List<MobCategory>)/call startTiming", "");
        source.replace("before NaturalSpawner/spawnForChunk(ServerLevel, LevelChunk, NaturalSpawner.SpawnState, List<MobCategory>)/if", "after NaturalSpawner/spawnForChunk(ServerLevel, LevelChunk, NaturalSpawner.SpawnState, List<MobCategory>)/call getPos", """
                    // Paper start - Optional per player mob spawns
                    final boolean canSpawn;
                    int maxSpawns = Integer.MAX_VALUE;
                    if (world.paperConfig().entities.spawning.perPlayerMobSpawns) {
                        // Copied from getFilteredSpawningCategories
                        int limit = enumcreaturetype.getMaxInstancesPerChunk();
                        SpawnCategory spawnCategory = CraftSpawnCategory.toBukkit(enumcreaturetype);
                        if (CraftSpawnCategory.isValidForLimits(spawnCategory)) {
                            limit = world.getWorld().getSpawnLimit(spawnCategory);
                        }

                        // Apply per-player limit
                        int minDiff = Integer.MAX_VALUE;
                        final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.server.level.ServerPlayer> inRange =
                            world.moonrise$getNearbyPlayers().getPlayers(chunk.getPos(), ca.spottedleaf.moonrise.common.misc.NearbyPlayers.NearbyMapType.TICK_VIEW_DISTANCE);
                        if (inRange != null) {
                            final net.minecraft.server.level.ServerPlayer[] backingSet = inRange.getRawDataUnchecked();
                            for (int k = 0, len = inRange.size(); k < len; k++) {
                                minDiff = Math.min(limit - world.getChunkSource().chunkMap.getMobCountNear(backingSet[k], enumcreaturetype), minDiff);
                            }
                        }

                        maxSpawns = (minDiff == Integer.MAX_VALUE) ? 0 : minDiff;
                        canSpawn = maxSpawns > 0;
                    } else {
                        canSpawn = info.canSpawnForCategoryLocal(enumcreaturetype, chunk.getPos());
                    }
                    if (canSpawn) {
                        // Paper end - Optional per player mob spawns
        """);
        source.replace("NaturalSpawner/spawnForChunk(ServerLevel, LevelChunk, NaturalSpawner.SpawnState, List<MobCategory>)/use spawnercreature_c", """
                        // Paper start - Optional per player mob spawns
                        NaturalSpawner.spawnCategoryForChunk(enumcreaturetype, world, chunk, spawnercreature_c, info::afterSpawn,
                            maxSpawns, world.paperConfig().entities.spawning.perPlayerMobSpawns ? world.getChunkSource().chunkMap::updatePlayerMobTypeMap : null);
                        // Paper end - Optional per player mob spawns
        """);
        source.replace("NaturalSpawner/spawnForChunk(ServerLevel, LevelChunk, NaturalSpawner.SpawnState, List<MobCategory>)/call stopTiming", "");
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
            public static void spawnCategoryForChunk(MobCategory group, ServerLevel world, LevelChunk chunk, NaturalSpawner.SpawnPredicate checker, NaturalSpawner.AfterSpawnCallback runner, int maxSpawns, Consumer<Entity> trackEntity) {
                // Paper end - Optional per player mob spawns
        """);
        source.replace("NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/use group", """
                    NaturalSpawner.spawnCategoryForPosition(group, world, chunk, blockposition, checker, runner, maxSpawns, trackEntity); // Paper - Optional per player mob spawns
        """);
        source.insert("before NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)", """
            // Paper start - Optional per player mob spawns
        """);
        source.insert("head NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)", """
                spawnCategoryForPosition(group, world,chunk, pos, checker, runner, Integer.MAX_VALUE, null);
            }
            public static void spawnCategoryForPosition(MobCategory group, ServerLevel world, ChunkAccess chunk, BlockPos pos, NaturalSpawner.SpawnPredicate checker, NaturalSpawner.AfterSpawnCallback runner, int maxSpawns, Consumer<Entity> trackEntity) {
            // Paper end - Optional per player mob spawns
        """);
        source.replace("NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/iblockdata", """
                BlockState iblockdata = world.getBlockStateIfLoadedAndInBounds(pos); // Paper - don't load chunks for mob spawn
        """);
        source.replace("NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/use iblockdata", """
                if (iblockdata != null && !iblockdata.isRedstoneConductor(chunk, pos)) { // Paper - don't load chunks for mob spawn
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
                                                return;
                                            }
                                            if (doSpawning == PreSpawnStatus.SUCCESS && checker.test(biomesettingsmobs_c.type, blockposition_mutableblockposition, chunk)) {
                                                // Paper end - PreCreatureSpawnEvent
        """);
        source.insert("after NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call run", """
                                                        // Paper start - Optional per player mob spawns
                                                        if (trackEntity != null) {
                                                            trackEntity.accept(entityinsentient);
                                                        }
                                                        // Paper end - Optional per player mob spawns
        """);
        source.replace("NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/greater_than_equal", """
                                                    if (j >= entityinsentient.getMaxSpawnClusterSize() || j >= maxSpawns) { // Paper - Optional per player mob spawns
        """);
        source.replace("before NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)", "after NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)/pos", """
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

                return entitytypes.getCategory() == MobCategory.MISC ? PreSpawnStatus.FAIL : (!entitytypes.canSpawnFarFromPlayer() && squaredDistance > (double) (entitytypes.getCategory().getDespawnDistance() * entitytypes.getCategory().getDespawnDistance()) ? PreSpawnStatus.FAIL : (entitytypes.canSummon() && NaturalSpawner.canSpawnMobAt(world, structureAccessor, chunkGenerator, group, spawnEntry, pos) ? (!SpawnPlacements.isSpawnPositionOk(entitytypes, world, pos) ? PreSpawnStatus.FAIL : (!SpawnPlacements.checkSpawnRules(entitytypes, world, EntitySpawnReason.NATURAL, pos, world.random) ? PreSpawnStatus.FAIL : world.noCollision(entitytypes.getSpawnAABB((double) pos.getX() + 0.5D, (double) pos.getY(), (double) pos.getZ() + 0.5D)) ? PreSpawnStatus.SUCCESS : PreSpawnStatus.FAIL)) : PreSpawnStatus.FAIL)); // Paper - PreCreatureSpawnEvent
        """);
        source.insert("after NaturalSpawner/getMobForSpawn(ServerLevel, EntityType<?>)/use exception", """
                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception); // Paper - ServerExceptionEvent
        """);
        source.insert("after NaturalSpawner/spawnMobsForChunkGeneration(ServerLevelAccessor, Holder<Biome>, ChunkPos, RandomSource)/call warn", """
                                            com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception); // Paper - ServerExceptionEvent
        """);
        source.replace("before NaturalSpawner/SpawnState/afterSpawn(Mob, ChunkAccess)/call addMob", "tail NaturalSpawner/SpawnState/afterSpawn(Mob, ChunkAccess)", """
                    if (this.localMobCapCalculator != null) this.localMobCapCalculator.addMob(new ChunkPos(blockposition), enumcreaturetype); // Paper - Optional per player mob spawns
        """);
    }
}
