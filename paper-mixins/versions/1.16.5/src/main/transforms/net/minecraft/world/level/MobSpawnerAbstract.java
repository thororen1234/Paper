package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobSpawnerAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access server", """
        import net.minecraft.server.MCUtil;
        """);
        source.insert("after MobSpawnerAbstract/spawnRange", """
            private int tickDelay = 0; // Paper
        """);
        source.insert("tail MobSpawnerAbstract/setMobName(EntityTypes<?>)", """
                this.mobs.clear(); // CraftBukkit - SPIGOT-3496, MC-92282
        """);
        source.insert("before MobSpawnerAbstract/h()", """
            public boolean isActivated() { return h(); } // Paper - OBFHELPER
        """);
        source.replace("before MobSpawnerAbstract/h()/plus", "tail MobSpawnerAbstract/h()", """
                return this.a().isAffectsSpawningPlayerNearby((double) blockposition.getX() + 0.5D, (double) blockposition.getY() + 0.5D, (double) blockposition.getZ() + 0.5D, (double) this.requiredPlayerRange); // Paper
        """);
        source.insert("head MobSpawnerAbstract/c()", """
                // Paper start - Configurable mob spawner tick rate
                if (spawnDelay > 0 && --tickDelay > 0) return;
                tickDelay = this.a().paperConfig.mobSpawnerTickRate;
                // Paper end
        """);
        source.replace("head MobSpawnerAbstract/c()/block [5/21]", "tail MobSpawnerAbstract/c()/block [5/21]", """
                            this.spawnDelay -= tickDelay; // Paper
        """);
        source.replace("before MobSpawnerAbstract/c()/if [4/16]", "head MobSpawnerAbstract/c()/block [7/21]", """
                        if (this.spawnDelay < -tickDelay) { // Paper
        """);
        source.replace("head MobSpawnerAbstract/c()/block [8/21]", "before MobSpawnerAbstract/c()/return [1/6]", """
                            this.spawnDelay -= tickDelay; // Paper
        """);
        source.insert("before MobSpawnerAbstract/c()/entity", """
                                    // Paper start
                                    EntityTypes<?> entityType = optional.get();
                                    String key = EntityTypes.getName(entityType).getKey();

                                    org.bukkit.entity.EntityType type = org.bukkit.entity.EntityType.fromName(key);
                                    if (type != null) {
                                com.destroystokyo.paper.event.entity.PreSpawnerSpawnEvent event;
                                event = new com.destroystokyo.paper.event.entity.PreSpawnerSpawnEvent(
                                            MCUtil.toLocation(world, d3, d4, d5),
                                            type,
                                    MCUtil.toLocation(world, blockposition)
                                        );
                                        if (!event.callEvent()) {
                                            flag = true;
                                            if (event.shouldAbortSpawn()) {
                                                break;
                                            }
                                            continue;
                                        }
                                    }
                                    // Paper end
        """);
        source.insert("before MobSpawnerAbstract/c()/call locX", """
                                    entity.preserveMotion = true; // Paper - preserve entity motion from tag
        """);
        source.insert("after MobSpawnerAbstract/c()/if [13/16]", """
                                        // Spigot Start
                                        if ( entityinsentient.world.spigotConfig.nerfSpawnerMobs )
                                        {
                                            entityinsentient.aware = false;
                                        }
                                        // Spigot End
        """);
        source.insert("after MobSpawnerAbstract/c()/if [11/16]", """
                                entity.spawnedViaMobSpawner = true; // Paper
                                    entity.spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER; // Paper
                                    flag = true; // Paper
                                    // Spigot Start
                                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callSpawnerSpawnEvent(entity, blockposition).isCancelled()) {
                                        Entity vehicle = entity.getVehicle();
                                        if (vehicle != null) {
                                            vehicle.dead = true;
                                        }
                                        for (Entity passenger : entity.getAllPassengers()) {
                                            passenger.dead = true;
                                        }
                                        continue;
                                    }
                                    // Spigot End
        """);
        source.replace("MobSpawnerAbstract/c()/call addAllEntitiesSafely", """
                                    if (!worldserver.addAllEntitiesSafely(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER)) { // CraftBukkit
        """);
        source.replace("before MobSpawnerAbstract/c()/assignment [4/4]", "tail MobSpawnerAbstract/c()/block [12/21]", """
                                    /*flag = true;*/ // Paper - moved up above cancellable event
        """);
        source.insert("before MobSpawnerAbstract/i()", """
            public void resetTimer() { i(); } // Paper - OBFHELPER
        """);
        source.insert("head MobSpawnerAbstract/a(NBTTagCompound)", """
                // Paper start - use larger int if set
                if (nbttagcompound.hasKey("Paper.Delay")) {
                    this.spawnDelay = nbttagcompound.getInt("Paper.Delay");
                } else {
        """);
        source.insert("before MobSpawnerAbstract/a(NBTTagCompound)/call clear", """
                }
                // Paper end
        """);
        source.replace("after MobSpawnerAbstract/a(NBTTagCompound)/if [2/6]", "before MobSpawnerAbstract/a(NBTTagCompound)/if [4/7]", """
                // Paper start - use ints if set
                if (nbttagcompound.hasKeyOfType("Paper.MinSpawnDelay", 99)) {
                    this.minSpawnDelay = nbttagcompound.getInt("Paper.MinSpawnDelay");
                    this.maxSpawnDelay = nbttagcompound.getInt("Paper.MaxSpawnDelay");
                    this.spawnCount = nbttagcompound.getShort("SpawnCount");
                } else // Paper end
        """);
        source.replace("before MobSpawnerAbstract/a(NBTTagCompound)/access minSpawnDelay", "before MobSpawnerAbstract/a(NBTTagCompound)/access spawnCount", """
                    this.minSpawnDelay = nbttagcompound.getInt("MinSpawnDelay");
                    this.maxSpawnDelay = nbttagcompound.getInt("MaxSpawnDelay");
        """);
        source.replace("before MobSpawnerAbstract/b(NBTTagCompound)/access spawnDelay", "before MobSpawnerAbstract/b(NBTTagCompound)/access spawnCount", """
                    // Paper start
                    if (spawnDelay > Short.MAX_VALUE) {
                        nbttagcompound.setInt("Paper.Delay", this.spawnDelay);
                    }
                    nbttagcompound.setShort("Delay", (short) Math.min(Short.MAX_VALUE, this.spawnDelay));

                    if (minSpawnDelay > Short.MAX_VALUE || maxSpawnDelay > Short.MAX_VALUE) {
                        nbttagcompound.setInt("Paper.MinSpawnDelay", this.minSpawnDelay);
                        nbttagcompound.setInt("Paper.MaxSpawnDelay", this.maxSpawnDelay);
                    }

                    nbttagcompound.setShort("MinSpawnDelay", (short) Math.min(Short.MAX_VALUE, this.minSpawnDelay));
                    nbttagcompound.setShort("MaxSpawnDelay", (short) Math.min(Short.MAX_VALUE, this.maxSpawnDelay));
                    // Paper end
        """);
    }
}
