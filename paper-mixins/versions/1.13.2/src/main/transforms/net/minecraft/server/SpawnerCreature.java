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
        source.replace("after SpawnerCreature/b", "after SpawnerCreature/c", """
            private final LongHashSet c = new LongHashSet(); // CraftBukkit
        """);
        source.replace("before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call isSpectator", "before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/l", """
                        if (!entityhuman.isSpectator() && entityhuman.affectsSpawning) { // Paper
        """);
        source.insert("after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/flag3", """
                            // Spigot Start
                            byte b0 = worldserver.spigotConfig.mobSpawnRange;
                            b0 = ( b0 > entityhuman.getViewDistance() ) ? (byte) entityhuman.getViewDistance() : b0; // Paper - Use player view distance API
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
                                    if (!this.c.contains(chunkCoords)) {
        """);
        source.replace("after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call e", "after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call add", """
                                                this.c.add(chunkCoords);
                                                // CraftBukkit end
        """);
        source.insert("before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/use flag2", """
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
                        // CraftBukkit end

        """);
        source.replace("before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call b", "after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/l1", """
                            k = limit * i / SpawnerCreature.b; // CraftBukkit - use per-world limits
                            int l1 = ((com.destroystokyo.paper.PaperWorldEntityList) worldserver.entityList).getCreatureCount(enumcreaturetype); // Paper - entity count cache
        """);
        source.replace("before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/chunkcoordintpair1", "before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/i2", """
                                    // CraftBukkit start = use LongHash and LongObjectHashMap
                                    long key = ((Long) iterator1.next()).longValue();
                                    BlockPosition blockposition1 = getRandomPosition(worldserver, LongHash.msw(key), LongHash.lsw(key));
                                    // CraftBukkit
        """);
        source.replace("after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/k2", "after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/iblockdata", """
                                    IBlockData iblockdata = worldserver.getTypeIfLoadedAndInBounds(blockposition1);  // Paper - don't load chunks for mob spawn
        """);
        source.replace("before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call isOccluding", "before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/l2", """
                                    if (iblockdata != null && !iblockdata.isOccluding()) { // Paper - don't load chunks for mob spawn
        """);
        source.replace("before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/if [10/19]", "before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/d0", """
                                                        if (entityhuman1 != null && worldserver.isLoadedAndInBounds(blockposition_mutableblockposition)) { // Paper - don't load chunks for mob spawn
        """);
        source.replace("after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/entitypositiontypes_surface", "before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/use a", "");
        source.insert("after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/entityinsentient", """

                                                                    // Paper start
                                                                    com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event;
                                                                    EntityTypes<? extends EntityInsentient> cls = biomebase_biomemeta.b;
                                                                    org.bukkit.entity.EntityType type = org.bukkit.entity.EntityType.fromName(EntityTypes.getName(cls).getKey());
                                                                    if (type != null) {
                                                                        event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                                                                                MCUtil.toLocation(worldserver, blockposition_mutableblockposition),
                                                                                type, SpawnReason.NATURAL
                                                                        );
                                                                        if (!event.callEvent()) {
                                                                            if (event.shouldAbortSpawn()) {
                                                                                continue label137; // right above the iterator for c (Chunk Pos Set)
                                                                            }
                                                                            j1 += l2;
                                                                            ++j4;
                                                                            continue;
                                                                        }
                                                                    }
                                                                    // Paper end

        """);
        source.insert("after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call warn", """
                                                                        ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.replace("head SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/block [29/32]", "after SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call addEntity", """
                                                                                // CraftBukkit start
                                                                                if (worldserver.addEntity(entityinsentient, SpawnReason.NATURAL)) {
                                                                                    ++l2;
                                                                                    ++j4;
                                                                                }
                                                                                // CraftBukkit end
        """);
        source.insert("after SpawnerCreature/a(GeneratorAccess, BiomeBase, int, int, Random)/call warn", """
                                        ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.replace("after SpawnerCreature/a(GeneratorAccess, BiomeBase, int, int, Random)/call prepare", "after SpawnerCreature/a(GeneratorAccess, BiomeBase, int, int, Random)/call addEntity", """
                                        generatoraccess.addEntity(entityinsentient, SpawnReason.CHUNK_GEN); // CraftBukkit
        """);
    }
}
