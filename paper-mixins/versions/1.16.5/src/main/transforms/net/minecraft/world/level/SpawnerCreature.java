package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpawnerCreature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access nbt", """
        import net.minecraft.server.MCUtil;
        import net.minecraft.server.level.EntityPlayer;
        """);
        source.insert("before SpawnerCreature", """
        // CraftBukkit start
        import net.minecraft.world.level.storage.WorldData;
        import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
        // CraftBukkit end

        """);
        source.insert("head SpawnerCreature/a(int, Iterable<Entity>, SpawnerCreature.b)", """
                // Paper start - add countMobs parameter
                return countMobs(i, iterable, spawnercreature_b, false);
            }
            public static SpawnerCreature.d countMobs(int i, Iterable<Entity> iterable, SpawnerCreature.b spawnercreature_b, boolean countMobs) {
                // Paper end - add countMobs parameter
        """);
        source.replace("before SpawnerCreature/a(int, Iterable<Entity>, SpawnerCreature.b)/conditional_or", "before SpawnerCreature/a(int, Iterable<Entity>, SpawnerCreature.b)/continue", """
                        // CraftBukkit - Split out persistent check, don't apply it to special persistent mobs
                        if (entityinsentient.isTypeNotPersistent(0) && entityinsentient.isPersistent()) {
        """);
        source.insert("before SpawnerCreature/a(int, Iterable<Entity>, SpawnerCreature.b)/blockposition", """
                        // Paper start - Only count natural spawns
                        if (!entity.world.paperConfig.countAllMobsForSpawning &&
                            !(entity.spawnReason == org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL ||
                                entity.spawnReason == org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN)) {
                            continue;
                        }
                        // Paper end
        """);
        source.insert("after SpawnerCreature/a(int, Iterable<Entity>, SpawnerCreature.b)/call addTo", """
                            // Paper start
                            if (countMobs) {
                                ((WorldServer)chunk.world).getChunkProvider().playerChunkMap.updatePlayerMobTypeMap(entity);
                            }
                            // Paper end
        """);
        source.insert("after SpawnerCreature/a(WorldServer, Chunk, SpawnerCreature.d, boolean, boolean, boolean)/call enter", """
                worldserver.timings.mobSpawn.startTiming(); // Spigot
        """);
        source.insert("before SpawnerCreature/a(WorldServer, Chunk, SpawnerCreature.d, boolean, boolean, boolean)/j", """
                // CraftBukkit start - Other mob type spawn tick rate
                WorldData worlddata = worldserver.getWorldData();
                boolean spawnAnimalThisTick = worldserver.ticksPerAnimalSpawns != 0L && worlddata.getTime() % worldserver.ticksPerAnimalSpawns == 0L;
                boolean spawnMonsterThisTick = worldserver.ticksPerMonsterSpawns != 0L && worlddata.getTime() % worldserver.ticksPerMonsterSpawns == 0L;
                boolean spawnWaterThisTick = worldserver.ticksPerWaterSpawns != 0L && worlddata.getTime() % worldserver.ticksPerWaterSpawns == 0L;
                boolean spawnAmbientThisTick = worldserver.ticksPerAmbientSpawns != 0L && worlddata.getTime() % worldserver.ticksPerAmbientSpawns == 0L;
                boolean spawnWaterAmbientThisTick = worldserver.ticksPerWaterAmbientSpawns != 0L && worlddata.getTime() % worldserver.ticksPerWaterAmbientSpawns == 0L;
                // CraftBukkit end

        """);
        source.insert("after SpawnerCreature/a(WorldServer, Chunk, SpawnerCreature.d, boolean, boolean, boolean)/array_access", """
                    // CraftBukkit start - Use per-world spawn limits
                    boolean spawnThisTick = true;
                    int limit = enumcreaturetype.c();
                    switch (enumcreaturetype) {
                        case MONSTER:
                            spawnThisTick = spawnMonsterThisTick;
                            limit = worldserver.getWorld().getMonsterSpawnLimit();
                            break;
                        case CREATURE:
                            spawnThisTick = spawnAnimalThisTick;
                            limit = worldserver.getWorld().getAnimalSpawnLimit();
                            break;
                        case WATER_CREATURE:
                            spawnThisTick = spawnWaterThisTick;
                            limit = worldserver.getWorld().getWaterAnimalSpawnLimit();
                            break;
                        case AMBIENT:
                            spawnThisTick = spawnAmbientThisTick;
                            limit = worldserver.getWorld().getAmbientSpawnLimit();
                            break;
                        case WATER_AMBIENT:
                            spawnThisTick = spawnWaterAmbientThisTick;
                            limit = worldserver.getWorld().getWaterAmbientSpawnLimit();
                            break;
                    }
        """);
        source.replace("before SpawnerCreature/a(WorldServer, Chunk, SpawnerCreature.d, boolean, boolean, boolean)/if", "before SpawnerCreature/a(WorldServer, Chunk, SpawnerCreature.d, boolean, boolean, boolean)/return", """
                    if (!spawnThisTick || limit == 0) {
                        continue;
                    }

                    // Paper start - only allow spawns upto the limit per chunk and update count afterwards
                    int currEntityCount = spawnercreature_d.getEntityCountsByType().getInt(enumcreaturetype);
                    int k1 = limit * spawnercreature_d.getSpawnerChunks() / SpawnerCreature.b;
                    int difference = k1 - currEntityCount;

                    if (worldserver.paperConfig.perPlayerMobSpawns) {
                        int minDiff = Integer.MAX_VALUE;
                        for (EntityPlayer entityplayer : worldserver.getChunkProvider().playerChunkMap.playerMobDistanceMap.getPlayersInRange(chunk.getPos())) {
                            minDiff = Math.min(limit - worldserver.getChunkProvider().playerChunkMap.getMobCountNear(entityplayer, enumcreaturetype), minDiff);
                        }
                        difference = (minDiff == Integer.MAX_VALUE) ? 0 : minDiff;
                    }
                    // Paper end

                    // Paper start - per player mob spawning
                    if ((flag || !enumcreaturetype.d()) && (flag1 || enumcreaturetype.d()) && (flag2 || !enumcreaturetype.e()) && difference > 0) {
                        // CraftBukkit end
                        int spawnCount = spawnMobs(enumcreaturetype, worldserver, chunk, (entitytypes, blockposition, ichunkaccess) -> {
        """);
        source.replace("after SpawnerCreature/a(WorldServer, Chunk, SpawnerCreature.d, boolean, boolean, boolean)/use entityinsentient", "tail SpawnerCreature/a(WorldServer, Chunk, SpawnerCreature.d, boolean, boolean, boolean)/block [3/5]", """
                        },
                        difference, worldserver.paperConfig.perPlayerMobSpawns ? worldserver.getChunkProvider().playerChunkMap::updatePlayerMobTypeMap : null);
                        spawnercreature_d.getEntityCountsByType().mergeInt(enumcreaturetype, spawnCount, Integer::sum);
                        // Paper end - per player mob spawning
        """);
        source.insert("before SpawnerCreature/a(WorldServer, Chunk, SpawnerCreature.d, boolean, boolean, boolean)/call exit", """
                worldserver.timings.mobSpawn.stopTiming(); // Spigot
        """);
        source.insert("head SpawnerCreature/a(EnumCreatureType, WorldServer, Chunk, SpawnerCreature.c, SpawnerCreature.a)", """
                // Paper start - add parameters and int ret type
                spawnMobs(enumcreaturetype, worldserver, chunk, spawnercreature_c, spawnercreature_a, Integer.MAX_VALUE, null);
            }
            public static int spawnMobs(EnumCreatureType enumcreaturetype, WorldServer worldserver, Chunk chunk, SpawnerCreature.c spawnercreature_c, SpawnerCreature.a spawnercreature_a, int maxSpawns, Consumer<Entity> trackEntity) {
                // Paper end - add parameters and int ret type
        """);
        source.replace("SpawnerCreature/a(EnumCreatureType, WorldServer, Chunk, SpawnerCreature.c, SpawnerCreature.a)/call a", """
                    return spawnMobsInternal(enumcreaturetype, worldserver, (IChunkAccess) chunk, blockposition, spawnercreature_c, spawnercreature_a, maxSpawns, trackEntity);
        """);
        source.insert("tail SpawnerCreature/a(EnumCreatureType, WorldServer, Chunk, SpawnerCreature.c, SpawnerCreature.a)", """
                return 0; // Paper
        """);
        source.insert("head SpawnerCreature/a(EnumCreatureType, WorldServer, IChunkAccess, BlockPosition, SpawnerCreature.c, SpawnerCreature.a)", """
                // Paper start - add maxSpawns parameter and return spawned mobs
                spawnMobsInternal(enumcreaturetype, worldserver, ichunkaccess, blockposition, spawnercreature_c, spawnercreature_a, Integer.MAX_VALUE, null);
            }
            public static int spawnMobsInternal(EnumCreatureType enumcreaturetype, WorldServer worldserver, IChunkAccess ichunkaccess, BlockPosition blockposition, SpawnerCreature.c spawnercreature_c, SpawnerCreature.a spawnercreature_a, int maxSpawns, Consumer<Entity> trackEntity) {
                // Paper end - add maxSpawns parameter and return spawned mobs
        """);
        source.replace("after SpawnerCreature/a(EnumCreatureType, WorldServer, IChunkAccess, BlockPosition, SpawnerCreature.c, SpawnerCreature.a)/i", "after SpawnerCreature/a(EnumCreatureType, WorldServer, IChunkAccess, BlockPosition, SpawnerCreature.c, SpawnerCreature.a)/iblockdata", """
                IBlockData iblockdata = worldserver.getTypeIfLoadedAndInBounds(blockposition); // Paper - don't load chunks for mob spawn
                int j = 0; // Paper - moved up
        """);
        source.replace("SpawnerCreature/a(EnumCreatureType, WorldServer, IChunkAccess, BlockPosition, SpawnerCreature.c, SpawnerCreature.a)/call isOccluding", """
                if (iblockdata != null && !iblockdata.isOccluding(ichunkaccess, blockposition)) { // Paper - don't load chunks for mob spawn
        """);
        source.replace("SpawnerCreature/a(EnumCreatureType, WorldServer, IChunkAccess, BlockPosition, SpawnerCreature.c, SpawnerCreature.a)/j", """
                    // Paper - moved up
        """);
        source.replace("before SpawnerCreature/a(EnumCreatureType, WorldServer, IChunkAccess, BlockPosition, SpawnerCreature.c, SpawnerCreature.a)/if [4/11]", "before SpawnerCreature/a(EnumCreatureType, WorldServer, IChunkAccess, BlockPosition, SpawnerCreature.c, SpawnerCreature.a)/if [5/11]", """
                                        if (a(worldserver, ichunkaccess, blockposition_mutableblockposition, d2) && worldserver.isLoadedAndInBounds(blockposition_mutableblockposition)) { // Paper - don't load chunks for mob spawn
        """);
        source.replace("SpawnerCreature/a(EnumCreatureType, WorldServer, IChunkAccess, BlockPosition, SpawnerCreature.c, SpawnerCreature.a)/call test", """
                                            // Paper start
                                            Boolean doSpawning = a(worldserver, enumcreaturetype, structuremanager, chunkgenerator, biomesettingsmobs_c, blockposition_mutableblockposition, d2);
                                            if (doSpawning == null) {
                                                return j; // Paper
                                            }
                                            if (doSpawning && spawnercreature_c.test(biomesettingsmobs_c.c, blockposition_mutableblockposition, ichunkaccess)) {
                                                // Paper end
        """);
        source.insert("before SpawnerCreature/a(EnumCreatureType, WorldServer, IChunkAccess, BlockPosition, SpawnerCreature.c, SpawnerCreature.a)/if [8/11]", """

        """);
        source.replace("head SpawnerCreature/a(EnumCreatureType, WorldServer, IChunkAccess, BlockPosition, SpawnerCreature.c, SpawnerCreature.a)/block [12/15]", "tail SpawnerCreature/a(EnumCreatureType, WorldServer, IChunkAccess, BlockPosition, SpawnerCreature.c, SpawnerCreature.a)/block [12/15]", """
                                                    return j; // Paper
        """);
        source.replace("after SpawnerCreature/a(EnumCreatureType, WorldServer, IChunkAccess, BlockPosition, SpawnerCreature.c, SpawnerCreature.a)/call prepare", "tail SpawnerCreature/a(EnumCreatureType, WorldServer, IChunkAccess, BlockPosition, SpawnerCreature.c, SpawnerCreature.a)/block [14/15]", """
                                                    // CraftBukkit start
                                                    worldserver.addAllEntities(entityinsentient, SpawnReason.NATURAL);
                                                    if (!entityinsentient.dead) {
                                                        ++j; // Paper - force diff on name change - we expect this to be the total amount spawned
                                                        ++k1;
                                                        spawnercreature_a.run(entityinsentient, ichunkaccess);
                                                        // Paper start
                                                        if (trackEntity != null) {
                                                            trackEntity.accept(entityinsentient);
                                                        }
                                                        // Paper end
                                                    }
                                                    // CraftBukkit end
                                                    if (j >= entityinsentient.getMaxSpawnGroup() || j >= maxSpawns) { // Paper
                                                        return j; // Paper
        """);
        source.insert("tail SpawnerCreature/a(EnumCreatureType, WorldServer, IChunkAccess, BlockPosition, SpawnerCreature.c, SpawnerCreature.a)", """
                return j; // Paper
        """);
        source.replace("before SpawnerCreature/a(WorldServer, EnumCreatureType, StructureManager, ChunkGenerator, BiomeSettingsMobs.c, BlockPosition.MutableBlockPosition, double)", "head SpawnerCreature/a(WorldServer, EnumCreatureType, StructureManager, ChunkGenerator, BiomeSettingsMobs.c, BlockPosition.MutableBlockPosition, double)", """
            private static Boolean a(WorldServer worldserver, EnumCreatureType enumcreaturetype, StructureManager structuremanager, ChunkGenerator chunkgenerator, BiomeSettingsMobs.c biomesettingsmobs_c, BlockPosition.MutableBlockPosition blockposition_mutableblockposition, double d0) { // Paper
        """);
        source.insert("after SpawnerCreature/a(WorldServer, EnumCreatureType, StructureManager, ChunkGenerator, BiomeSettingsMobs.c, BlockPosition.MutableBlockPosition, double)/entitytypes", """
                // Paper start
                com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event;
                org.bukkit.entity.EntityType type = org.bukkit.entity.EntityType.fromName(EntityTypes.getName(entitytypes).getKey());
                if (type != null) {
                    event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                        MCUtil.toLocation(worldserver, blockposition_mutableblockposition),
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
        source.insert("after SpawnerCreature/a(WorldServer, EntityTypes<?>)/call warn", """
                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.insert("after SpawnerCreature/a(WorldAccess, BiomeBase, int, int, Random)/call warn", """
                                        com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.replace("after SpawnerCreature/a(WorldAccess, BiomeBase, int, int, Random)/call prepare", "after SpawnerCreature/a(WorldAccess, BiomeBase, int, int, Random)/call addAllEntities", """
                                            worldaccess.addAllEntities(entityinsentient, SpawnReason.CHUNK_GEN); // CraftBukkit
        """);
        source.replace("before SpawnerCreature/d/a", "after SpawnerCreature/d/b", """
                private final int a; final int getSpawnerChunks() { return this.a; } // Paper - OBFHELPER
                private final Object2IntOpenHashMap<EnumCreatureType> b; final Object2IntMap<EnumCreatureType> getEntityCountsByType() { return this.b; } // Paper - OBFHELPER
        """);
        source.replace("before SpawnerCreature/d/a(EnumCreatureType)", "after SpawnerCreature/d/a(EnumCreatureType)/i", """
                // CraftBukkit start
                private boolean a(EnumCreatureType enumcreaturetype, int limit) {
                    int i = limit * this.a / SpawnerCreature.b; // Paper - diff on change, needed in the spawn method
                    // CraftBukkit end
        """);
    }
}
