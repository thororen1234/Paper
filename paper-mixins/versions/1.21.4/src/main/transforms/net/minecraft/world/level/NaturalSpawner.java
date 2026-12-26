package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NaturalSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before NaturalSpawner", """
        // CraftBukkit start
        import net.minecraft.world.level.storage.LevelData;
        import org.bukkit.craftbukkit.util.CraftSpawnCategory;
        import org.bukkit.entity.SpawnCategory;
        import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
        // CraftBukkit end

        """);
        source.insert("before NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)/potentialCalculator", """
                // Paper start - Optional per player mob spawns
                return createState(spawnableChunkCount, entities, chunkGetter, calculator, false);
            }

            public static NaturalSpawner.SpawnState createState(
                int spawnableChunkCount, Iterable<Entity> entities, NaturalSpawner.ChunkGetter chunkGetter, LocalMobCapCalculator calculator, final boolean countMobs
            ) {
                // Paper end - Optional per player mob spawns
        """);
        source.insert("before NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)/blockPos", """
                            // Paper start - Only count natural spawns
                            if (!entity.level().paperConfig().entities.spawning.countAllMobsForSpawning &&
                                !(entity.spawnReason == org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL ||
                                    entity.spawnReason == org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN)) {
                                continue;
                            }
                            // Paper end - Only count natural spawns
        """);
        source.replace("before NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)/if [4/4]", "before NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)/call addMob", """
                                if (calculator != null && entity instanceof Mob) { // Paper - Optional per player mob spawns
        """);
        source.insert("after NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)/call addTo", """
                                // Paper start - Optional per player mob spawns
                                if (countMobs) {
                                    chunk.level.getChunkSource().chunkMap.updatePlayerMobTypeMap(entity);
                                }
                                // Paper end - Optional per player mob spawns
        """);
        source.insert("before NaturalSpawner/getFilteredSpawningCategories(NaturalSpawner.SpawnState, boolean, boolean, boolean)", """
            // CraftBukkit start - add server
        """);
        source.replace("head NaturalSpawner/getFilteredSpawningCategories(NaturalSpawner.SpawnState, boolean, boolean, boolean)", "after NaturalSpawner/getFilteredSpawningCategories(NaturalSpawner.SpawnState, boolean, boolean, boolean)/spawnState", """
                NaturalSpawner.SpawnState spawnState, boolean spawnFriendlies, boolean spawnEnemies, boolean spawnPassives, ServerLevel level
        """);
        source.insert("before NaturalSpawner/getFilteredSpawningCategories(NaturalSpawner.SpawnState, boolean, boolean, boolean)/list", """
                LevelData worlddata = level.getLevelData(); // CraftBukkit - Other mob type spawn tick rate
                // CraftBukkit end
        """);
        source.insert("before NaturalSpawner/getFilteredSpawningCategories(NaturalSpawner.SpawnState, boolean, boolean, boolean)/if", """
                    // CraftBukkit start - Use per-world spawn limits
                    boolean spawnThisTick = true;
                    int limit = mobCategory.getMaxInstancesPerChunk();
                    SpawnCategory spawnCategory = CraftSpawnCategory.toBukkit(mobCategory);
                    if (CraftSpawnCategory.isValidForLimits(spawnCategory)) {
                        spawnThisTick = level.ticksPerSpawnCategory.getLong(spawnCategory) != 0 && worlddata.getGameTime() % level.ticksPerSpawnCategory.getLong(spawnCategory) == 0;
                        limit = level.getWorld().getSpawnLimit(spawnCategory);
                    }

                    if (!spawnThisTick || limit == 0) {
                        continue;
                    }

        """);
        source.replace("NaturalSpawner/getFilteredSpawningCategories(NaturalSpawner.SpawnState, boolean, boolean, boolean)/use spawnState", """
                        && (level.paperConfig().entities.spawning.perPlayerMobSpawns || spawnState.canSpawnForCategoryGlobal(mobCategory, limit))) { // Paper - Optional per player mob spawns; remove global check, check later during the local one
        """);
        source.insert("after NaturalSpawner/getFilteredSpawningCategories(NaturalSpawner.SpawnState, boolean, boolean, boolean)/call add", """
                        // CraftBukkit end
        """);
        source.replace("before NaturalSpawner/spawnForChunk(ServerLevel, LevelChunk, NaturalSpawner.SpawnState, List<MobCategory>)/if", "after NaturalSpawner/spawnForChunk(ServerLevel, LevelChunk, NaturalSpawner.SpawnState, List<MobCategory>)/use level", """
                    // Paper start - Optional per player mob spawns
                    final boolean canSpawn;
                    int maxSpawns = Integer.MAX_VALUE;
                    if (level.paperConfig().entities.spawning.perPlayerMobSpawns) {
                        // Copied from getFilteredSpawningCategories
                        int limit = mobCategory.getMaxInstancesPerChunk();
                        SpawnCategory spawnCategory = CraftSpawnCategory.toBukkit(mobCategory);
                        if (CraftSpawnCategory.isValidForLimits(spawnCategory)) {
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
                        canSpawn = spawnState.canSpawnForCategoryLocal(mobCategory, chunk.getPos());
                    }
                    if (canSpawn) {
                        spawnCategoryForChunk(mobCategory, level, chunk, spawnState::canSpawn, spawnState::afterSpawn,
                            maxSpawns, level.paperConfig().entities.spawning.perPlayerMobSpawns ? level.getChunkSource().chunkMap::updatePlayerMobTypeMap : null);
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
        source.insert("before NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/use BlockPos", """
                // Paper start - Optional per player mob spawns
                spawnCategoryForChunk(category, level, chunk, filter, callback, Integer.MAX_VALUE, null);
            }
            public static void spawnCategoryForChunk(
                MobCategory category, ServerLevel level, LevelChunk chunk, NaturalSpawner.SpawnPredicate filter, NaturalSpawner.AfterSpawnCallback callback, final int maxSpawns, final Consumer<Entity> trackEntity
            ) {
                // Paper end - Optional per player mob spawns
        """);
        source.replace("NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/use filter", """
                    spawnCategoryForPosition(category, level, chunk, randomPosWithin, filter, callback, maxSpawns, trackEntity); // Paper - Optional per player mob spawns
        """);
        source.insert("before NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/structureManager", """
                spawnCategoryForPosition(category, level, chunk, pos, filter, callback, Integer.MAX_VALUE, null);
            }
            public static void spawnCategoryForPosition(
                MobCategory category, ServerLevel level, ChunkAccess chunk, BlockPos pos, NaturalSpawner.SpawnPredicate filter, NaturalSpawner.AfterSpawnCallback callback, final int maxSpawns, final @Nullable Consumer<Entity> trackEntity
            ) {
                // Paper end - Optional per player mob spawns
        """);
        source.replace("before NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/blockState", "after NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/use blockState", """
                BlockState blockState = level.getBlockStateIfLoadedAndInBounds(pos); // Paper - don't load chunks for mob spawn
                if (blockState != null && !blockState.isRedstoneConductor(chunk, pos)) { // Paper - don't load chunks for mob spawn
        """);
        source.replace("NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/use isRightDistanceToPlayerAndSpawnPoint", """
                                if (level.isLoadedAndInBounds(mutableBlockPos) && isRightDistanceToPlayerAndSpawnPoint(level, chunk, mutableBlockPos, d2)) { // Paper - don't load chunks for mob spawn
        """);
        source.replace("before NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/conditional_and", "after NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call test", """
                                    // Paper start - PreCreatureSpawnEvent
                                    PreSpawnStatus doSpawning = isValidSpawnPostitionForType(level, category, structureManager, generator, spawnerData, mutableBlockPos, d2);
                                    // Paper start - per player mob count backoff
                                    if (doSpawning == PreSpawnStatus.ABORT || doSpawning == PreSpawnStatus.CANCELLED) {
                                        level.getChunkSource().chunkMap.updateFailurePlayerMobTypeMap(mutableBlockPos.getX() >> 4, mutableBlockPos.getZ() >> 4, category);
                                    }
                                    // Paper end - per player mob count backoff
                                    if (doSpawning == PreSpawnStatus.ABORT) {
                                        return;
                                    }
                                    if (doSpawning == PreSpawnStatus.SUCCESS && filter.test(spawnerData.type, mutableBlockPos, chunk)) {
                                        // Paper end - PreCreatureSpawnEvent
        """);
        source.replace("after NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call finalizeSpawn", "after NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/greater_than_equal", """
                                            // CraftBukkit start
                                            // SPIGOT-7045: Give ocelot babies back their special spawn reason. Note: This is the only modification required as ocelots count as monsters which means they only spawn during normal chunk ticking and do not spawn during chunk generation as starter mobs.
                                            level.addFreshEntityWithPassengers(mobForSpawn, (mobForSpawn instanceof net.minecraft.world.entity.animal.Ocelot && !((org.bukkit.entity.Ageable) mobForSpawn.getBukkitEntity()).isAdult()) ? SpawnReason.OCELOT_BABY : SpawnReason.NATURAL);
                                            if (!mobForSpawn.isRemoved()) {
                                                ++i;
                                                ++i3;
                                                callback.run(mobForSpawn, chunk);
                                                // Paper start - Optional per player mob spawns
                                                if (trackEntity != null) {
                                                    trackEntity.accept(mobForSpawn);
                                                }
                                                // Paper end - Optional per player mob spawns
                                            }
                                            // CraftBukkit end
                                            if (i >= mobForSpawn.getMaxSpawnClusterSize() || i >= maxSpawns) { // Paper - Optional per player mob spawns
        """);
        source.replace("before NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)", "after NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)/modifiers", """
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
        source.replace("before NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)/return", "after NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)/access MISC", """

                // Paper start - PreCreatureSpawnEvent
                com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                    io.papermc.paper.util.MCUtil.toLocation(level, pos),
                    org.bukkit.craftbukkit.entity.CraftEntityType.minecraftToBukkit(entityType), SpawnReason.NATURAL
                );
                if (!event.callEvent()) {
                    if (event.shouldAbortSpawn()) {
                        return PreSpawnStatus.ABORT;
                    }
                    return PreSpawnStatus.CANCELLED;
                }
                final boolean success = entityType.getCategory() != MobCategory.MISC
                    // Paper end - PreCreatureSpawnEvent
        """);
        source.insert("tail NaturalSpawner/isValidSpawnPostitionForType(ServerLevel, MobCategory, StructureManager, ChunkGenerator, MobSpawnSettings.SpawnerData, BlockPos.MutableBlockPos, double)", """
                return success ? PreSpawnStatus.SUCCESS : PreSpawnStatus.FAIL; // Paper - PreCreatureSpawnEvent
        """);
        source.insert("after NaturalSpawner/getMobForSpawn(ServerLevel, EntityType<?>)/use var4", """
                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(var4); // Paper - ServerExceptionEvent
        """);
        source.insert("after NaturalSpawner/spawnMobsForChunkGeneration(ServerLevelAccessor, Holder<Biome>, ChunkPos, RandomSource)/call warn", """
                                            com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(var27); // Paper - ServerExceptionEvent
        """);
        source.replace("NaturalSpawner/spawnMobsForChunkGeneration(ServerLevelAccessor, Holder<Biome>, ChunkPos, RandomSource)/call addFreshEntityWithPassengers", """
                                            levelAccessor.addFreshEntityWithPassengers(mob, SpawnReason.CHUNK_GEN); // CraftBukkit
        """);
        source.replace("before NaturalSpawner/SpawnState/afterSpawn(Mob, ChunkAccess)/call addMob", "tail NaturalSpawner/SpawnState/afterSpawn(Mob, ChunkAccess)", """
                    if (this.localMobCapCalculator != null) this.localMobCapCalculator.addMob(new ChunkPos(blockPos), category); // Paper - Optional per player mob spawns
        """);
        source.replace("before NaturalSpawner/SpawnState/canSpawnForCategoryGlobal(MobCategory)", "after NaturalSpawner/SpawnState/canSpawnForCategoryGlobal(MobCategory)/i", """
                // CraftBukkit start
                boolean canSpawnForCategoryGlobal(MobCategory category, int limit) {
                    int i = limit * this.spawnableChunkCount / NaturalSpawner.MAGIC_NUMBER;
                    // CraftBukkit end
        """);
    }
}
