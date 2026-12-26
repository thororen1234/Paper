package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NaturalSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)", """
            // Paper start - add countMobs parameter
        """);
        source.insert("head NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)", """
                return createState(spawningChunkCount, entities, chunkSource, localmobcapcalculator, false);
            }

            public static NaturalSpawner.SpawnState createState(int spawningChunkCount, Iterable<Entity> entities, NaturalSpawner.ChunkGetter chunkSource, LocalMobCapCalculator localmobcapcalculator, boolean countMobs) {
                // Paper end
        """);
        source.insert("before NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)/blockposition", """
                        // Paper start - Only count natural spawns
                        if (!entity.level.paperConfig.countAllMobsForSpawning &&
                            !(entity.spawnReason == org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL ||
                                entity.spawnReason == org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN)) {
                            continue;
                        }
                        // Paper end
        """);
        source.replace("before NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)/if [5/5]", "before NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)/call addMob", """
                            if (localmobcapcalculator != null && entity instanceof Mob) { // Paper
        """);
        source.insert("after NaturalSpawner/createState(int, Iterable<Entity>, NaturalSpawner.ChunkGetter, LocalMobCapCalculator)/call addTo", """
                            // Paper start
                            if (countMobs) {
                                chunk.level.getChunkSource().chunkMap.updatePlayerMobTypeMap(entity);
                            }
                            // Paper end
        """);
        source.replace("NaturalSpawner/spawnForChunk(ServerLevel, LevelChunk, NaturalSpawner.SpawnState, boolean, boolean, boolean)/call getPos", """
                    // Paper start - only allow spawns upto the limit per chunk and update count afterwards
                    int currEntityCount = info.mobCategoryCounts.getInt(enumcreaturetype);
                    int k1 = limit * info.getSpawnableChunkCount() / NaturalSpawner.MAGIC_NUMBER;
                    int difference = k1 - currEntityCount;

                    if (world.paperConfig.perPlayerMobSpawns) {
                        int minDiff = Integer.MAX_VALUE;
                        final com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<net.minecraft.server.level.ServerPlayer> inRange = world.getChunkSource().chunkMap.playerMobDistanceMap.getObjectsInRange(chunk.getPos());
                        if (inRange != null) {
                            final Object[] backingSet = inRange.getBackingSet();
                            for (int k = 0; k < backingSet.length; k++) {
                                if (!(backingSet[k] instanceof final net.minecraft.server.level.ServerPlayer player)) {
                                    continue;
                                }
                                minDiff = Math.min(limit - world.getChunkSource().chunkMap.getMobCountNear(player, enumcreaturetype), minDiff);
                            }
                        }
                        difference = (minDiff == Integer.MAX_VALUE) ? 0 : minDiff;
                    }
                    if ((spawnAnimals || !enumcreaturetype.isFriendly()) && (spawnMonsters || enumcreaturetype.isFriendly()) && (rareSpawn || !enumcreaturetype.isPersistent()) && difference > 0) {
                        // Paper end
        """);
        source.replace("NaturalSpawner/spawnForChunk(ServerLevel, LevelChunk, NaturalSpawner.SpawnState, boolean, boolean, boolean)/call spawnCategoryForChunk", """
                        // Paper start
                        int spawnCount = NaturalSpawner.spawnCategoryForChunk(enumcreaturetype, world, chunk, spawnercreature_c, info::afterSpawn,
                            difference, world.paperConfig.perPlayerMobSpawns ? world.getChunkSource().chunkMap::updatePlayerMobTypeMap : null);
                        info.mobCategoryCounts.mergeInt(enumcreaturetype, spawnCount, Integer::sum);
                        // Paper end
        """);
        source.insert("before NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)", """
            // Paper start
            public static int globalLimitForCategory(final ServerLevel level, final MobCategory category, final int spawnableChunkCount) {
                final int categoryLimit = level.getWorld().getSpawnLimitUnsafe(CraftSpawnCategory.toBukkit(category));
                if (categoryLimit < 1) {
                    return categoryLimit;
                }
                return categoryLimit * spawnableChunkCount / NaturalSpawner.MAGIC_NUMBER;
            }
            // Paper end

            // Paper start - add parameters and int ret type
        """);
        source.insert("head NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)", """
                spawnCategoryForChunk(group, world, chunk, checker, runner, Integer.MAX_VALUE, null);
            }
            public static int spawnCategoryForChunk(MobCategory group, ServerLevel world, LevelChunk chunk, NaturalSpawner.SpawnPredicate checker, NaturalSpawner.AfterSpawnCallback runner, int maxSpawns, Consumer<Entity> trackEntity) {
                // Paper end - add parameters and int ret type
        """);
        source.replace("after NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/plus", "after NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/expression_statement", """
                    return NaturalSpawner.spawnCategoryForPosition(group, world, chunk, blockposition, checker, runner, maxSpawns, trackEntity); // Paper
        """);
        source.insert("tail NaturalSpawner/spawnCategoryForChunk(MobCategory, ServerLevel, LevelChunk, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)", """
                return 0; // Paper
        """);
        source.insert("before NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)", """
            // Paper start - add maxSpawns parameter and return spawned mobs
        """);
        source.insert("head NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)", """
                spawnCategoryForPosition(group, world,chunk, pos, checker, runner, Integer.MAX_VALUE, null);
            }
            public static int spawnCategoryForPosition(MobCategory group, ServerLevel world, ChunkAccess chunk, BlockPos pos, NaturalSpawner.SpawnPredicate checker, NaturalSpawner.AfterSpawnCallback runner, int maxSpawns, Consumer<Entity> trackEntity) {
            // Paper end - add maxSpawns parameter and return spawned mobs
        """);
        source.replace("after NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/i", "after NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/iblockdata", """
                BlockState iblockdata = world.getBlockStateIfLoadedAndInBounds(pos); // Paper - don't load chunks for mob spawn
                int j = 0; // Paper - moved up
        """);
        source.replace("NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/call isRedstoneConductor", """
                if (iblockdata != null && !iblockdata.isRedstoneConductor(chunk, pos)) { // Paper - don't load chunks for mob spawn
        """);
        source.replace("NaturalSpawner/spawnCategoryForPosition(MobCategory, ServerLevel, ChunkAccess, BlockPos, NaturalSpawner.SpawnPredicate, NaturalSpawner.AfterSpawnCallback)/j", """
                    //int j = 0; // Paper - moved up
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
                return squaredDistance <= 576.0D ? false : (world.getSharedSpawnPos().closerToCenterThan(new Vec3((double) pos.getX() + 0.5D, (double) pos.getY(), (double) pos.getZ() + 0.5D), 24.0D) ? false : Objects.equals(new ChunkPos(pos), chunk.getPos()) || world.isNaturalSpawningAllowed((BlockPos) pos)); // Paper - diff on change, copy into caller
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
        source.insert("after NaturalSpawner/spawnMobsForChunkGeneration(ServerLevelAccessor, Holder<Biome>, ChunkPos, Random)/call warn", """
                                            com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.replace("after NaturalSpawner/SpawnState/afterSpawn(Mob, ChunkAccess)/call addTo", "tail NaturalSpawner/SpawnState/afterSpawn(Mob, ChunkAccess)", """
                    if (this.localMobCapCalculator != null) this.localMobCapCalculator.addMob(new ChunkPos(blockposition), enumcreaturetype); // Paper
        """);
        source.insert("before NaturalSpawner/SpawnState/canSpawnForCategory(MobCategory, ChunkPos, int)/return", """
                    if (this.localMobCapCalculator == null) return this.mobCategoryCounts.getInt(enumcreaturetype) < i; // Paper
        """);
    }
}
