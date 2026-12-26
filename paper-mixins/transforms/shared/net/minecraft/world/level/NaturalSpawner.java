package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NaturalSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before NaturalSpawner/createState(int, ServerLevel, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)/call getAllEntities", """
                // Paper start - Optional per player mob spawns
                return createState(spawnableChunkCount, level, chunkGetter, localMobCapCalculator, false);
            }

            public static NaturalSpawner.SpawnState createState(
                final int spawnableChunkCount,
                final ServerLevel level,
                final NaturalSpawner.ChunkGetter chunkGetter,
                final LocalMobCapCalculator localMobCapCalculator,
                final boolean countMobs
            ) {
                // Paper end - Optional per player mob spawns
        """);
        source.insert("before NaturalSpawner/createState(int, ServerLevel, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)/pos", """
                            // Paper start - Only count natural spawns
                            if (!entity.level().paperConfig().entities.spawning.countAllMobsForSpawning &&
                                !(entity.spawnReason == org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL ||
                                    entity.spawnReason == org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN)) {
                                continue;
                            }
                            // Paper end - Only count natural spawns
        """);
        source.replace("NaturalSpawner/createState(int, ServerLevel, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)/instance_of [2/2]", """
                                if (localMobCapCalculator != null && entity instanceof Mob) { // Paper - Optional per player mob spawns
        """);
        source.insert("after NaturalSpawner/createState(int, ServerLevel, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)/call addTo", """
                                // Paper start - Optional per player mob spawns
                                if (countMobs) {
                                    ((ServerLevel) chunk.getLevel()).getChunkSource().chunkMap.updatePlayerMobTypeMap(entity);
                                }
                                // Paper end - Optional per player mob spawns
        """);
        source.replace("NaturalSpawner/getFilteredSpawningCategories(NaturalSpawner.SpawnState, boolean, boolean)/state", """
                final NaturalSpawner.SpawnState state, final boolean spawnFriendlies, final boolean spawnEnemies, final boolean spawnPersistent, final ServerLevel level // CraftBukkit - add level/spawnFriendlies
        """);
        source.insert("before NaturalSpawner/getFilteredSpawningCategories(NaturalSpawner.SpawnState, boolean, boolean)/new ArrayList<>", """
                net.minecraft.world.level.storage.LevelData worlddata = level.getLevelData(); // CraftBukkit - Other mob type spawn tick rate
        """);
        source.replace("NaturalSpawner/getFilteredSpawningCategories(NaturalSpawner.SpawnState, boolean, boolean)/call isFriendly", """
                    // CraftBukkit start - Use per-world spawn limits
                    boolean spawnThisTick = true;
                    int limit = mobCategory.getMaxInstancesPerChunk();
                    org.bukkit.entity.SpawnCategory spawnCategory = org.bukkit.craftbukkit.util.CraftSpawnCategory.toBukkit(mobCategory);
                    if (org.bukkit.craftbukkit.util.CraftSpawnCategory.isValidForLimits(spawnCategory)) {
                        spawnThisTick = level.ticksPerSpawnCategory.getLong(spawnCategory) != 0 && worlddata.getGameTime() % level.ticksPerSpawnCategory.getLong(spawnCategory) == 0;
                        limit = level.getWorld().getSpawnLimit(spawnCategory);
                    }

                    if (!spawnThisTick || limit == 0) {
                        continue;
                    }

                    if ((spawnFriendlies || !mobCategory.isFriendly()) && (spawnEnemies || mobCategory.isFriendly()) && (spawnPersistent || !mobCategory.isPersistent()) && (level.paperConfig().entities.spawning.perPlayerMobSpawns || state.canSpawnForCategoryGlobal(mobCategory, limit))) { // Paper - Optional per player mob spawns; remove global check, check later during the local one
                        // CraftBukkit end
        """);
        source.replace("before NaturalSpawner/spawnForChunk(ServerLevel, LevelChunk, NaturalSpawner.SpawnState, List<MobCategory>)/call getPos", "after NaturalSpawner/spawnForChunk(ServerLevel, LevelChunk, NaturalSpawner.SpawnState, List<MobCategory>)/call spawnCategoryForChunk", """
                    // Paper start - Optional per player mob spawns
                    final boolean canSpawn;
                    int maxSpawns = Integer.MAX_VALUE;
                    if (level.paperConfig().entities.spawning.perPlayerMobSpawns) {
                        // Copied from getFilteredSpawningCategories
                        int limit = mobCategory.getMaxInstancesPerChunk();
                        org.bukkit.entity.SpawnCategory spawnCategory = org.bukkit.craftbukkit.util.CraftSpawnCategory.toBukkit(mobCategory);
                        if (org.bukkit.craftbukkit.util.CraftSpawnCategory.isValidForLimits(spawnCategory)) {
                            limit = level.getWorld().getSpawnLimit(spawnCategory);
                        }

                        // Apply per-player limit
                        int minDiff = Integer.MAX_VALUE;
                        final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.server.level.ServerPlayer> inRange =
                            level.moonrise$getNearbyPlayers().getPlayers(chunk.getPos(), ca.spottedleaf.moonrise.common.misc.NearbyPlayers.NearbyMapType.TICK_VIEW_DISTANCE);
                        if (inRange != null) {
                            final net.minecraft.server.level.ServerPlayer[] backingSet = inRange.getRawDataUnchecked();
                            for (int k = 0, len = inRange.size(); k < len; k++) {
                                minDiff = Math.min(limit - level.getChunkSource().chunkMap.getMobCountNear(backingSet[k], mobCategory), minDiff);
                            }
                        }

                        maxSpawns = (minDiff == Integer.MAX_VALUE) ? 0 : minDiff;
                        canSpawn = maxSpawns > 0;
                    } else {
                        canSpawn = state.canSpawnForCategoryLocal(mobCategory, chunk.getPos());
                    }
                    if (canSpawn) {
                        spawnCategoryForChunk(mobCategory, level, chunk, state::canSpawn, state::afterSpawn,
                            maxSpawns, level.paperConfig().entities.spawning.perPlayerMobSpawns ? level.getChunkSource().chunkMap::updatePlayerMobTypeMap : null);
                        // Paper end - Optional per player mob spawns
        """);
        source.insert("before NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)", """
            // Paper start - Add mobcaps commands
            public static int globalLimitForCategory(final ServerLevel level, final MobCategory category, final int spawnableChunkCount) {
                final int categoryLimit = level.getWorld().getSpawnLimitUnsafe(org.bukkit.craftbukkit.util.CraftSpawnCategory.toBukkit(category));
                if (categoryLimit < 1) {
                    return categoryLimit;
                }
                return categoryLimit * spawnableChunkCount / NaturalSpawner.MAGIC_NUMBER;
            }
            // Paper end - Add mobcaps commands

        """);
        source.insert("before NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call getRandomPosWithin", """
                // Paper start - Optional per player mob spawns
                spawnCategoryForChunk(mobCategory, level, chunk, extraTest, spawnCallback, Integer.MAX_VALUE, null);
            }
            public static void spawnCategoryForChunk(
                final MobCategory mobCategory,
                final ServerLevel level,
                final LevelChunk chunk,
                final NaturalSpawner.SpawnPredicate extraTest,
                final NaturalSpawner.AfterSpawnCallback spawnCallback,
                final int maxSpawns,
                final Consumer<Entity> trackEntity
            ) {
                // Paper end - Optional per player mob spawns
        """);
        source.replace("NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call spawnCategoryForPosition", """
                    spawnCategoryForPosition(mobCategory, level, chunk, start, extraTest, spawnCallback, maxSpawns, trackEntity); // Paper - Optional per player mob spawns
        """);
        source.insert("before NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call structureManager", """
                // Paper start - Optional per player mob spawns
                spawnCategoryForPosition(mobCategory, level, chunk, start, extraTest, spawnCallback, Integer.MAX_VALUE, null);
            }
            public static void spawnCategoryForPosition(
                final MobCategory mobCategory,
                final ServerLevel level,
                final ChunkAccess chunk,
                final BlockPos start,
                final NaturalSpawner.SpawnPredicate extraTest,
                final NaturalSpawner.AfterSpawnCallback spawnCallback,
                final int maxSpawns,
                final @Nullable Consumer<Entity> trackEntity
            ) {
                // Paper end - Optional per player mob spawns
        """);
        source.replace("before NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call getBlockState", "after NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call isRedstoneConductor", """
                BlockState state = level.getBlockStateIfLoadedAndInBounds(start); // Paper - don't load chunks for mob spawn
                if (state != null && !state.isRedstoneConductor(chunk, start)) { // Paper - don't load chunks for mob spawn
        """);
        source.replace("NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call isRightDistanceToPlayerAndSpawnPoint", """
                                if (level.isLoadedAndInBounds(pos) && isRightDistanceToPlayerAndSpawnPoint(level, chunk, pos, nearestPlayerDistanceSqr)) { // Paper - don't load chunks for mob spawn
        """);
        source.replace("NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call isValidSpawnPostitionForType", """
                                    // Paper start - PreCreatureSpawnEvent
                                    PreSpawnStatus doSpawning = isValidSpawnPostitionForType(level, mobCategory, structureManager, generator, currentSpawnData, pos, nearestPlayerDistanceSqr);
                                    // Paper start - per player mob count backoff
                                    if (doSpawning == PreSpawnStatus.ABORT || doSpawning == PreSpawnStatus.CANCELLED) {
                                        level.getChunkSource().chunkMap.updateFailurePlayerMobTypeMap(pos.getX() >> 4, pos.getZ() >> 4, mobCategory);
                                    }
                                    // Paper end - per player mob count backoff
                                    if (doSpawning == PreSpawnStatus.ABORT) {
                                        return;
                                    }
                                    if (doSpawning == PreSpawnStatus.SUCCESS
                                    // Paper end - PreCreatureSpawnEvent
        """);
        source.replace("after NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call finalizeSpawn", "after NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call getMaxSpawnClusterSize", """
                                            // CraftBukkit start
                                            // SPIGOT-7045: Give ocelot babies back their special spawn reason. Note: This is the only modification required as ocelots count as monsters which means they only spawn during normal chunk ticking and do not spawn during chunk generation as starter mobs.
                                            level.addFreshEntityWithPassengers(mob, (mob instanceof net.minecraft.world.entity.animal.feline.Ocelot && !((org.bukkit.entity.Ageable) mob.getBukkitEntity()).isAdult()) ? org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.OCELOT_BABY : org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL);
                                            if (!mob.isRemoved()) {
                                                clusterSize++;
                                                groupSize++;
                                                spawnCallback.run(mob, chunk);
                                                // Paper start - Optional per player mob spawns
                                                if (trackEntity != null) {
                                                    trackEntity.accept(mob);
                                                }
                                                // Paper end - Optional per player mob spawns
                                            }
                                            // CraftBukkit end
                                            if (clusterSize >= maxSpawns || clusterSize >= mob.getMaxSpawnClusterSize()) { // Paper - Optional per player mob spawns
        """);
        source.replace("NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)/modifiers [1/8]", """
            // Paper start - PreCreatureSpawnEvent
            private enum PreSpawnStatus {
                FAIL,
                SUCCESS,
                CANCELLED,
                ABORT
            }
            private static PreSpawnStatus isValidSpawnPostitionForType(
            // Paper end - PreCreatureSpawnEvent
        """);
        source.insert("before NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)/call type", """
                // Paper start - PreCreatureSpawnEvent
        """);
        source.replace("NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)/not_equal_to", """
                com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                        org.bukkit.craftbukkit.util.CraftLocation.toBukkit(pos, level),
                        org.bukkit.craftbukkit.entity.CraftEntityType.minecraftToBukkit(type), org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL
                );
                if (!event.callEvent()) {
                    if (event.shouldAbortSpawn()) {
                        return PreSpawnStatus.ABORT;
                    }
                    return PreSpawnStatus.CANCELLED;
                }
                final boolean success = type.getCategory() != MobCategory.MISC
                // Paper end - PreCreatureSpawnEvent
        """);
        source.insert("after NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)/call getX", """
                return success ? PreSpawnStatus.SUCCESS : PreSpawnStatus.FAIL; // Paper - PreCreatureSpawnEvent
        """);
        source.insert("after NaturalSpawner/getMobForSpawn(ServerLevel, EntityType<?>)/use e", """
                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(e); // Paper - ServerExceptionEvent
        """);
        source.insert("after NaturalSpawner/spawnMobsForChunkGeneration(ServerLevelAccessor, BlockPos, ChunkPos, RandomSource)/call warn", """
                                                com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(e); // Paper - ServerExceptionEvent
        """);
        source.replace("NaturalSpawner/spawnMobsForChunkGeneration(ServerLevelAccessor, BlockPos, ChunkPos, RandomSource)/call addFreshEntityWithPassengers", """
                                                level.addFreshEntityWithPassengers(mob, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN); // CraftBukkit
        """);
        source.replace("NaturalSpawner/SpawnState/afterSpawn(Mob, ChunkAccess)/call addMob", """
                    if (this.localMobCapCalculator != null) this.localMobCapCalculator.addMob(ChunkPos.containing(pos), category); // Paper - Optional per player mob spawns
        """);
        source.replace("before NaturalSpawner/SpawnState/canSpawnForCategoryGlobal(MobCategory)", "after NaturalSpawner/SpawnState/canSpawnForCategoryGlobal(MobCategory)/call getMaxInstancesPerChunk", """
                // CraftBukkit start
                private boolean canSpawnForCategoryGlobal(final MobCategory mobCategory, final int limit) {
                    int maxMobCount = limit * this.spawnableChunkCount / NaturalSpawner.MAGIC_NUMBER;
                    // CraftBukkit end
        """);
    }
}
