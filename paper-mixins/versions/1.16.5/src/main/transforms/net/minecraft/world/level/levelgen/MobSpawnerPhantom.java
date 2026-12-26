package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobSpawnerPhantom implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access nbt", """
        import net.minecraft.server.MCUtil;
        """);
        source.replace("before MobSpawnerPhantom/a(WorldServer, boolean, boolean)/call isSpectator", "before MobSpawnerPhantom/a(WorldServer, boolean, boolean)/blockposition", """
                                if (!entityhuman.isSpectator() && (!worldserver.paperConfig.phantomIgnoreCreative || !entityhuman.isCreative())) { // Paper
        """);
        source.insert("after MobSpawnerPhantom/a(WorldServer, boolean, boolean)/l", """
                                                        // Paper start
                                                        com.destroystokyo.paper.event.entity.PhantomPreSpawnEvent event = new com.destroystokyo.paper.event.entity.PhantomPreSpawnEvent(MCUtil.toLocation(worldserver, blockposition1), ((EntityPlayer) entityhuman).getBukkitEntity(), org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL);
                                                        if (!event.callEvent()) {
                                                            if (event.shouldAbortSpawn()) {
                                                                break;
                                                            }
                                                            continue;
                                                        }
                                                        // Paper end
        """);
        source.replace("after MobSpawnerPhantom/a(WorldServer, boolean, boolean)/entityphantom", "before MobSpawnerPhantom/a(WorldServer, boolean, boolean)/call setPositionRotation", """
                                                        entityphantom.setSpawningEntity(entityhuman.getUniqueID()); // Paper
        """);
        source.replace("after MobSpawnerPhantom/a(WorldServer, boolean, boolean)/assignment", "after MobSpawnerPhantom/a(WorldServer, boolean, boolean)/call addAllEntities", """
                                                        worldserver.addAllEntities(entityphantom, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL); // CraftBukkit
        """);
    }
}
