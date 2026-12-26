package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpawnerCreature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SpawnerCreature", """
        // CraftBukkit start
        import com.destroystokyo.paper.exception.ServerInternalException;
        import org.bukkit.craftbukkit.util.LongHash;
        import org.bukkit.craftbukkit.util.LongHashSet;
        import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
        // CraftBukkit end

        """);
        source.replace("after SpawnerCreature/a", "after SpawnerCreature/b", """
            private final LongHashSet b = new LongHashSet(); // CraftBukkit
        """);
        source.insert("before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)", """
            // Spigot start - get entity count only from chunks being processed in b
            private int getEntityCount(WorldServer server, Class oClass)
            {
                // Paper start - use entire world, not just active chunks. Spigot broke vanilla expectations.
                if (true) {
                    int sum = 0;
                    for (Chunk c : server.getChunkProviderServer().chunks.values()) {
                        sum += c.entityCount.get(oClass);
                    }
                    return sum;
                }
                // Paper end
                int i = 0;
                Iterator<Long> it = this.b.iterator();
                while ( it.hasNext() )
                {
                    Long coord = it.next();
                    int x = LongHash.msw( coord );
                    int z = LongHash.lsw( coord );
                    if ( !((ChunkProviderServer)server.chunkProvider).unloadQueue.contains( coord ) && server.isChunkLoaded( x, z, true ) )
                    {
                        i += server.getChunkAt( x, z ).entityCount.get( oClass );
                    }
                }
                return i;
            }
            // Spigot end

        """);
        source.insert("head SpawnerCreature/a(WorldServer, boolean, boolean, boolean)", """
                org.spigotmc.AsyncCatcher.catchOp("check for eligible spawn chunks"); // Paper - At least until we figure out what is calling this async
        """);
        source.replace("before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call isSpectator", "before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/l", """
                        if (!entityhuman.isSpectator() && entityhuman.affectsSpawning) {
        """);
        source.insert("after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/flag3", """
                            // Spigot Start
                            byte b0 = worldserver.spigotConfig.mobSpawnRange;
                            b0 = ( b0 > worldserver.spigotConfig.viewDistance ) ? (byte) worldserver.spigotConfig.viewDistance : b0;
                            b0 = ( b0 > 8 ) ? 8 : b0;
                            // Paper start
                            com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent event;
                            event = new com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent(
                                    (org.bukkit.entity.Player) entityhuman.getBukkitEntity(), b0);
                            if (!event.callEvent()) {
                                continue;
                            }
                            b0 = event.getSpawnRadius();
                            // Paperr end
        """);
        source.replace("before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/i1", "after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/flag4", """
                            for (int i1 = -b0; i1 <= b0; ++i1) {
                                for (k = -b0; k <= b0; ++k) {
                                    boolean flag4 = i1 == -b0 || i1 == b0 || k == -b0 || k == b0;
                                    // Spigot End
        """);
        source.replace("SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call contains", """
                                    // CraftBukkit start - use LongHash and LongHashSet
                                    long chunkCoords = LongHash.toLong(chunkcoordintpair.x, chunkcoordintpair.z);
                                    if (!this.b.contains(chunkCoords)) {
        """);
        source.replace("SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call add", """
                                                this.b.add(chunkCoords);
                                                // CraftBukkit end
        """);
        source.insert("before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call d", """
                       // CraftBukkit start - Use per-world spawn limits
                        int limit = enumcreaturetype.b();
                        switch (enumcreaturetype) {
                            case MONSTER:
                                limit = worldserver.getWorld().getMonsterSpawnLimit();
                                break;
                            case CREATURE:
                                limit = worldserver.getWorld().getAnimalSpawnLimit();
                                break;
                            case WATER_CREATURE:
                                limit = worldserver.getWorld().getWaterAnimalSpawnLimit();
                                break;
                            case AMBIENT:
                                limit = worldserver.getWorld().getAmbientSpawnLimit();
                                break;
                        }

                        if (limit == 0) {
                            continue;
                        }
                        int mobcnt = 0; // Spigot
                        // CraftBukkit end

        """);
        source.insert("after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call d", """
                            /* Paper start - As far as I can tell neither of these are even used
        """);
        source.replace("SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/l1", """
                            int l1 = limit * i / a; // CraftBukkit - use per-world limits
                            */ // Paper end
        """);
        source.replace("before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/use l1", "before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/blockposition_mutableblockposition", """
                            if ((mobcnt = getEntityCount(worldserver, enumcreaturetype.a())) <= limit * i / 289) { // Paper - use 17x17 like vanilla (a at top of file)
        """);
        source.insert("before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/labeled_statement [1/2]", """
                                int moblimit = (limit * i / 256) - mobcnt + 1; // Spigot - up to 1 more than limit
        """);
        source.replace("before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/block [14/29]", "before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/i2", """
                                while (iterator1.hasNext() && (moblimit > 0)) { // Spigot - while more allowed
                                    // CraftBukkit start = use LongHash and LongObjectHashMap
                                    long key = ((Long) iterator1.next()).longValue();
                                    BlockPosition blockposition1 = getRandomPosition(worldserver, LongHash.msw(key), LongHash.lsw(key));
                                    // CraftBukkit
        """);
        source.replace("after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/k2", "after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/iblockdata", """
                                    IBlockData iblockdata = worldserver.getWorldBorder().isInBounds(blockposition1) ? worldserver.getTypeIfLoaded(blockposition1) : null; // Paper
        """);
        source.replace("before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call l", "before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/l2", """
                                    if (iblockdata != null && !iblockdata.l()) { // Paper
        """);
        source.replace("SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call isPlayerNearby", """
                                                        if (worldserver.getWorldBorder().isInBounds(blockposition_mutableblockposition) && worldserver.getChunkIfLoaded(blockposition_mutableblockposition) != null && !worldserver.isPlayerNearby((double) f, (double) k3, (double) f1, 24.0D) && blockposition.distanceSquared((double) f, (double) k3, (double) f1) >= 576.0D) { // Paper - Prevent mob spawning from loading/generating chunks
        """);
        source.insert("before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/entityinsentient", """
                                                                // Paper start
                                                                com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event;
                                                                Class<? extends EntityInsentient> cls = biomebase_biomemeta.b;
                                                                org.bukkit.entity.EntityType type = EntityTypes.clsToTypeMap.get(cls);
                                                                if (type != null) {
                                                                    event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                                                                            MCUtil.toLocation(worldserver, blockposition_mutableblockposition),
                                                                            type, SpawnReason.NATURAL
                                                                    );
                                                                    if (!event.callEvent()) {
                                                                        if (event.shouldAbortSpawn()) {
                                                                            continue label120;
                                                                        }
                                                                        j1 += l2;
                                                                        ++j4;
                                                                        continue;
                                                                    }
                                                                }
                                                                // Paper end
        """);
        source.insert("after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call printStackTrace", """
                                                                    ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.replace("head SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/block [27/29]", "after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call addEntity", """
                                                                        // CraftBukkit start
                                                                        if (worldserver.addEntity(entityinsentient, SpawnReason.NATURAL)) {
                                                                            ++l2;
                                                                            moblimit--; // Spigot
                                                                        }
                                                                        // CraftBukkit end
        """);
        source.replace("SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call cU", """
                                                                    // Spigot start
                                                                    if ( moblimit <= 0 ) {
                                                                        // If we're past limit, stop spawn
                                                                        // Spigot end
        """);
        source.insert("before SpawnerCreature/a(World, BiomeBase, int, int, int, int, Random)/continue", """
                                        ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.replace("after SpawnerCreature/a(World, BiomeBase, int, int, int, int, Random)/multiply", "before SpawnerCreature/a(World, BiomeBase, int, int, int, int, Random)/call D", """
                                    // CraftBukkit start - Added a reason for spawning this creature, moved entityinsentient.prepare(groupdataentity) up
        """);
        source.insert("after SpawnerCreature/a(World, BiomeBase, int, int, int, int, Random)/call D", """
                                    world.addEntity(entityinsentient, SpawnReason.CHUNK_GEN);
                                    // CraftBukkit end
        """);
    }
}
