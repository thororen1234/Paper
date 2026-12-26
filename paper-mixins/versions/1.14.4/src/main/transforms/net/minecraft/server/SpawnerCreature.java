package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpawnerCreature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use javax", """
        import java.util.function.Consumer; // Paper
        """);
        source.insert("after access Logger", """

        // CraftBukkit start
        import com.destroystokyo.paper.exception.ServerInternalException;
        import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
        // CraftBukkit end
        """);
        source.insert("before SpawnerCreature/a(EnumCreatureType, World, Chunk, BlockPosition)", """
            // Paper start - add maxSpawns parameter and return spawned mobs
        """);
        source.insert("head SpawnerCreature/a(EnumCreatureType, World, Chunk, BlockPosition)", """
                spawnMobs(enumcreaturetype, world, chunk, blockposition, Integer.MAX_VALUE, null);
            }
            public static int spawnMobs(EnumCreatureType enumcreaturetype, World world, Chunk chunk, BlockPosition blockposition, int maxSpawns, Consumer<Entity> trackEntity) {
                // Paper end
        """);
        source.replace("SpawnerCreature/a(EnumCreatureType, World, Chunk, BlockPosition)/i", """
                int i = 0; // Paper - force diff on name change
        """);
        source.replace("SpawnerCreature/a(EnumCreatureType, World, Chunk, BlockPosition)/iblockdata", """
                    IBlockData iblockdata = world.getTypeIfLoadedAndInBounds(blockposition1);  // Paper - don't load chunks for mob spawn
        """);
        source.replace("SpawnerCreature/a(EnumCreatureType, World, Chunk, BlockPosition)/call isOccluding", """
                    if (iblockdata != null && !iblockdata.isOccluding(chunk, blockposition1)) { // Paper - don't load chunks for mob spawn
        """);
        source.replace("after SpawnerCreature/a(EnumCreatureType, World, Chunk, BlockPosition)/l1", "after SpawnerCreature/a(EnumCreatureType, World, Chunk, BlockPosition)/i2", """
                            int i2 = 0; // Paper - force diff on name change
        """);
        source.replace("SpawnerCreature/a(EnumCreatureType, World, Chunk, BlockPosition)/new Vec3D", """
                                            if (d0 > 576.0D && !blockposition.a((IPosition) (new Vec3D((double) f, (double) k, (double) f1)), 24.0D) && world.isLoadedAndInBounds(blockposition_mutableblockposition)) { // Paper - don't load chunks for mob spawn
        """);
        source.insert("before SpawnerCreature/a(EnumCreatureType, World, Chunk, BlockPosition)/try", """
                                                            // Paper start
                                                            com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event;
                                                            EntityTypes<?> cls = biomebase_biomemeta.b;
                                                            org.bukkit.entity.EntityType type = org.bukkit.entity.EntityType.fromName(EntityTypes.getName(cls).getKey());
                                                            if (type != null) {
                                                                event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                                                                    MCUtil.toLocation(world, blockposition_mutableblockposition),
                                                                    type, SpawnReason.NATURAL
                                                                );
                                                                if (!event.callEvent()) {
                                                                    if (event.shouldAbortSpawn()) {
                                                                        return i; // Paper
                                                                    }
                                                                    ++i2;
                                                                    continue;
                                                                }
                                                            }
                                                            // Paper end

        """);
        source.replace("after SpawnerCreature/a(EnumCreatureType, World, Chunk, BlockPosition)/call warn", "tail SpawnerCreature/a(EnumCreatureType, World, Chunk, BlockPosition)/block [18/21]", """
                                                                    ServerInternalException.reportInternalException(exception); // Paper
                                                                    return i; // Paper
        """);
        source.replace("after SpawnerCreature/a(EnumCreatureType, World, Chunk, BlockPosition)/call prepare", "before SpawnerCreature/a(EnumCreatureType, World, Chunk, BlockPosition)/call dC", """
                                                                    // CraftBukkit start
                                                                    if (world.addEntity(entityinsentient, SpawnReason.NATURAL)) {
                                                                        ++i; // Paper - force diff on name change
                                                                        ++i2;
                                                                        if (trackEntity != null) {
                                                                            trackEntity.accept(entityinsentient); // Paper
                                                                        }
                                                                    }
                                                                    if (i >= maxSpawns) { return i; } // Paper
                                                                    // CraftBukkit end
        """);
        source.replace("after SpawnerCreature/a(EnumCreatureType, World, Chunk, BlockPosition)/call dC", "tail SpawnerCreature/a(EnumCreatureType, World, Chunk, BlockPosition)/block [20/21]", """
                                                                        return i; // Paper
        """);
        source.insert("tail SpawnerCreature/a(EnumCreatureType, World, Chunk, BlockPosition)", """
                return i; // Paper
        """);
        source.insert("after SpawnerCreature/a(GeneratorAccess, BiomeBase, int, int, Random)/call warn", """
                                        ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.replace("after SpawnerCreature/a(GeneratorAccess, BiomeBase, int, int, Random)/call prepare", "after SpawnerCreature/a(GeneratorAccess, BiomeBase, int, int, Random)/call addEntity", """
                                            generatoraccess.addEntity(entityinsentient, SpawnReason.CHUNK_GEN); // CraftBukkit
        """);
    }
}
