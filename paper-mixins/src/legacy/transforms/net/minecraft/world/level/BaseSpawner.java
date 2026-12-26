package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BaseSpawner/spawnRange", """
            private int tickDelay = 0; // Paper - Configurable mob spawner tick rate
        """);
        source.replace("head BaseSpawner/isNearPlayer(Level, BlockPos)", "tail BaseSpawner/isNearPlayer(Level, BlockPos)", """
                return world.hasNearbyAlivePlayerThatAffectsSpawning((double) pos.getX() + 0.5D, (double) pos.getY() + 0.5D, (double) pos.getZ() + 0.5D, (double) this.requiredPlayerRange); // Paper - Affects Spawning API
        """);
        source.insert("head BaseSpawner/serverTick(ServerLevel, BlockPos)", """
                if (spawnCount <= 0 || maxNearbyEntities <= 0) return; // Paper - Ignore impossible spawn tick
                // Paper start - Configurable mob spawner tick rate
                if (spawnDelay > 0 && --tickDelay > 0) return;
                tickDelay = world.paperConfig().tickRates.mobSpawner;
                if (tickDelay == -1) { return; } // If disabled
                // Paper end - Configurable mob spawner tick rate
        """);
        source.replace(
            //? if >= 1.21.3 {
            "after BaseSpawner/serverTick(ServerLevel, BlockPos)/call isNearPlayer", "after BaseSpawner/serverTick(ServerLevel, BlockPos)/equal_to [1/4]",
            //?} else {
            /*"after BaseSpawner/serverTick(ServerLevel, BlockPos)/call isNearPlayer", "head BaseSpawner/serverTick(ServerLevel, BlockPos)/block [3/23]",
            *///?}
            """
                    if (this.spawnDelay < -tickDelay) { // Paper - Configurable mob spawner tick rate
        """);
        source.replace(
            //? if >= 1.21.3 {
            "BaseSpawner/serverTick(ServerLevel, BlockPos)/prefix_decrement",
            //?} else {
            /*"after BaseSpawner/serverTick(ServerLevel, BlockPos)/greater_than", "after BaseSpawner/serverTick(ServerLevel, BlockPos)/prefix_decrement",
            *///?}
            """
                        this.spawnDelay -= tickDelay; // Paper - Configurable mob spawner tick rate
        """);
        source.insert("after BaseSpawner/serverTick(ServerLevel, BlockPos)/if [6/19]", """
                                // Paper start - PreCreatureSpawnEvent
                                com.destroystokyo.paper.event.entity.PreSpawnerSpawnEvent event = new com.destroystokyo.paper.event.entity.PreSpawnerSpawnEvent(
                                    io.papermc.paper.util.MCUtil.toLocation(world, d0, d1, d2),
                                    org.bukkit.craftbukkit.entity.CraftEntityType.minecraftToBukkit(optional.get()),
                                    io.papermc.paper.util.MCUtil.toLocation(world, pos)
                                );
                                if (!event.callEvent()) {
                                    flag = true;
                                    if (event.shouldAbortSpawn()) {
                                        break;
                                    }
                                    continue;
                                }
                                // Paper end - PreCreatureSpawnEvent
        """);
        source.insert("before BaseSpawner/serverTick(ServerLevel, BlockPos)/float_literal", """
                                entity.preserveMotion = true; // Paper - Fix Entity Teleportation and cancel velocity if teleported; preserve entity motion from tag
        """);
        source.replace("after BaseSpawner/serverTick(ServerLevel, BlockPos)/if [12/19]", "before BaseSpawner/serverTick(ServerLevel, BlockPos)/call isCancelled", """

                                entity.spawnedViaMobSpawner = true; // Paper
                                entity.spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER; // Paper - Entity#getEntitySpawnReason
                                flag = true; // Paper
                                // CraftBukkit start
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before BaseSpawner/serverTick(ServerLevel, BlockPos)/use flag [1/2]", "tail BaseSpawner/serverTick(ServerLevel, BlockPos)/block [8/23]",
            //?} else {
            /*"before BaseSpawner/serverTick(ServerLevel, BlockPos)/assignment [2/2]", "tail BaseSpawner/serverTick(ServerLevel, BlockPos)/block [8/23]",
            *///?}
            """
                                //flag = true; // Paper - moved up above cancellable event
        """);
        source.insert("head BaseSpawner/load(Level, BlockPos, CompoundTag)", """
                // Paper start - use larger int if set
                if (nbt.contains("Paper.Delay")) {
                    this.spawnDelay = nbt.getInt("Paper.Delay");
                } else {
        """);
        source.insert("before BaseSpawner/load(Level, BlockPos, CompoundTag)/flag", """
                }
                // Paper end
        """);
        source.insert("before BaseSpawner/load(Level, BlockPos, CompoundTag)/if [3/5]", """
                // Paper start - use ints if set
                if (nbt.contains("Paper.MinSpawnDelay", net.minecraft.nbt.Tag.TAG_ANY_NUMERIC)) {
                    this.minSpawnDelay = nbt.getInt("Paper.MinSpawnDelay");
                    this.maxSpawnDelay = nbt.getInt("Paper.MaxSpawnDelay");
                    this.spawnCount = nbt.getShort("SpawnCount");
                } else // Paper end
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before BaseSpawner/load(Level, BlockPos, CompoundTag)/access minSpawnDelay", "after BaseSpawner/load(Level, BlockPos, CompoundTag)/access maxSpawnDelay",
            //?} else {
            /*"before BaseSpawner/load(Level, BlockPos, CompoundTag)/access minSpawnDelay", "before BaseSpawner/load(Level, BlockPos, CompoundTag)/access spawnCount",
            *///?}
            """
                    this.minSpawnDelay = nbt.getInt("MinSpawnDelay"); // Paper - short -> int
                    this.maxSpawnDelay = nbt.getInt("MaxSpawnDelay"); // Paper - short -> int
        """);
        source.replace(
            //? if >= 1.21.3 {
            "head BaseSpawner/save(CompoundTag)", "after BaseSpawner/save(CompoundTag)/access maxSpawnDelay",
            //?} else {
            /*"head BaseSpawner/save(CompoundTag)", "before BaseSpawner/save(CompoundTag)/access spawnCount",
            *///?}
            """
                // Paper start
                if (spawnDelay > Short.MAX_VALUE) {
                    nbt.putInt("Paper.Delay", this.spawnDelay);
                }
                nbt.putShort("Delay", (short) Math.min(Short.MAX_VALUE, this.spawnDelay));

                if (minSpawnDelay > Short.MAX_VALUE || maxSpawnDelay > Short.MAX_VALUE) {
                    nbt.putInt("Paper.MinSpawnDelay", this.minSpawnDelay);
                    nbt.putInt("Paper.MaxSpawnDelay", this.maxSpawnDelay);
                }

                nbt.putShort("MinSpawnDelay", (short) Math.min(Short.MAX_VALUE, this.minSpawnDelay));
                nbt.putShort("MaxSpawnDelay", (short) Math.min(Short.MAX_VALUE, this.maxSpawnDelay));
                // Paper end
        """);
    }
}
