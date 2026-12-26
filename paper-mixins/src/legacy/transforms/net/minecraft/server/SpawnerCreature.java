package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpawnerCreature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.10.2 {
        source.insert("before SpawnerCreature", """
        // CraftBukkit start
        import com.destroystokyo.paper.exception.ServerInternalException;
        import org.bukkit.craftbukkit.util.LongHash;
        import org.bukkit.craftbukkit.util.LongHashSet;
        import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
        // CraftBukkit end

        """);
        //?} else {
        /*source.replace("use com", "");
        source.replace("access Set", """

        // CraftBukkit start
        import com.destroystokyo.paper.exception.ServerInternalException;
        import org.bukkit.craftbukkit.util.LongHash;
        import org.bukkit.craftbukkit.util.LongHashSet;
        import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
        // CraftBukkit end
        """);
        *///?}
        source.replace("after SpawnerCreature/a", "after SpawnerCreature/b", """
            private final LongHashSet b = new LongHashSet(); // CraftBukkit
        """);
        source.insert("before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)", """
            // Spigot start - get entity count only from chunks being processed in b
            private int getEntityCount(WorldServer server, Class oClass)
            {
                // Paper start - use entire world, not just active chunks. Spigot broke vanilla expectations.
                if (true) {
                    return server
                            .getChunkProviderServer()
                            .chunks.values()
                            .stream()
                            .collect(java.util.stream.Collectors.summingInt(c -> c.entityCount.get(oClass)));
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
        source.insert("before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call isSpectator", """
                        if (!entityhuman.affectsSpawning) continue; // Paper - affectsSpawning check

        """);
        //? if >= 1.10.2 {
        source.insert("after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/flag3", """
                            // Spigot Start
                            byte b0 = worldserver.spigotConfig.mobSpawnRange;
                            b0 = ( b0 > worldserver.spigotConfig.viewDistance ) ? (byte) worldserver.spigotConfig.viewDistance : b0;
                            b0 = ( b0 > 8 ) ? 8 : b0;
        """);
        source.replace("before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/i1", "after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/chunkcoordintpair", """
                            for (int i1 = -b0; i1 <= b0; ++i1) {
                                for (k = -b0; k <= b0; ++k) {
                                    boolean flag4 = i1 == -b0 || i1 == b0 || k == -b0 || k == b0;
                                    // Spigot End
                                    // CraftBukkit start - use LongHash and LongHashSet
                                    // ChunkCoordIntPair chunkcoordintpair = new ChunkCoordIntPair(i1 + l, k + j);
        """);
        //?} else {
        /*source.insert("after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/b0", """
                            // Spigot Start
                            b0 = worldserver.spigotConfig.mobSpawnRange;
                            b0 = ( b0 > worldserver.spigotConfig.viewDistance ) ? (byte) worldserver.spigotConfig.viewDistance : b0;
                            b0 = ( b0 > 8 ) ? 8 : b0;
                            // Spigot End
        """);
        source.replace("after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/flag3", "after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/chunkcoordintpair", """
                                    // CraftBukkit start - use LongHash and LongHashSet
                                    // ChunkCoordIntPair chunkcoordintpair = new ChunkCoordIntPair(i1 + l, k + j);
        """);
        *///?}
        source.replace("SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call contains", """
                                    long chunkCoords = LongHash.toLong(i1 + l, k + j);
                                    if (!this.b.contains(chunkCoords)) {
        """);
        source.replace("before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call isInBounds", "after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/playerchunk",
        //? if >= 1.10.2 {
            """
                                        if (!flag4 && worldserver.getWorldBorder().isInBounds(i1 + l, k + j)) { // CraftBukkit
                                            PlayerChunk playerchunk = worldserver.getPlayerChunkMap().getChunk(i1 + l, k + j); // CraftBukkit
        """);
        //?} else {
        /*    """
                                        if (!flag3 && worldserver.getWorldBorder().isInBounds(i1 + l, k + j)) { // CraftBukkit
                                            PlayerChunk playerchunk = worldserver.getPlayerChunkMap().getChunk(i1 + l, k + j); // CraftBukkit
        """);
        *///?}
        source.replace("SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call add",
        //? if >= 1.10.2 {
            """
                                                this.b.add(chunkCoords);
                                                // CraftBukkit end
        """);
        //?} else {
        /*    """
                                                this.b.add(chunkCoords);
        """);
        source.insert("after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/if [3/16]", """
                                    // CraftBukkit end
        """);
        *///?}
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
        source.replace("SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call isPlayerNearby", """
                                                        if (!worldserver.isPlayerNearby((double) f, (double) k3, (double) f1, 24.0D, EntityHuman.affectsSpawningFilter()) && blockposition.distanceSquared((double) f, (double) k3, (double) f1) >= 576.0D) { // Paper - affectsSpawning filter
        """);
        source.insert("after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call printStackTrace", """
                                                                    ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.replace("SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call addEntity", """
                                                                        worldserver.addEntity(entityinsentient, SpawnReason.NATURAL); // CraftBukkit - Added a reason for spawning this creature
        """);
        source.replace(
            //? if >= 1.10.2 {
            "SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call cO",
            //?} else {
            /*"SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call cK",
            *///?}
            """
                                                                    // Spigot start
                                                                    if ( --moblimit <= 0 ) {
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
