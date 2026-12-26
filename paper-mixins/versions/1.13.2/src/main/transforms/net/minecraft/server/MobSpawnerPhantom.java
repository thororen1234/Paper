package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobSpawnerPhantom implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after MobSpawnerPhantom/a(World, boolean, boolean)/l", "before MobSpawnerPhantom/a(World, boolean, boolean)/call setPositionRotation", """
                                                        // Paper start
                                                        com.destroystokyo.paper.event.entity.PhantomPreSpawnEvent event = new com.destroystokyo.paper.event.entity.PhantomPreSpawnEvent(MCUtil.toLocation(world, blockposition1), ((EntityPlayer) entityhuman).getBukkitEntity(), org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL);
                                                        if (!event.callEvent()) {
                                                            if (event.shouldAbortSpawn()) {
                                                                break;
                                                            }
                                                            continue;
                                                        }
                                                        // Paper end
                                                        EntityPhantom entityphantom = EntityTypes.PHANTOM.create(world); // Paper
                                                        entityphantom.spawningEntity = entityhuman.uniqueID; // Paper
        """);
        source.replace("after MobSpawnerPhantom/a(World, boolean, boolean)/assignment", "after MobSpawnerPhantom/a(World, boolean, boolean)/call addEntity", """
                                                        world.addEntity(entityphantom, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL); // CraftBukkit
        """);
    }
}
