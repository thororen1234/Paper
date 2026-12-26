package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PhantomSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access nbt", """
        import net.minecraft.server.MCUtil;
        """);
        source.replace("before PhantomSpawner/tick(ServerLevel, boolean, boolean)/call isSpectator", "before PhantomSpawner/tick(ServerLevel, boolean, boolean)/blockposition", """
                                if (!entityhuman.isSpectator() && (!world.paperConfig.phantomIgnoreCreative || !entityhuman.isCreative())) { // Paper
        """);
        source.insert("after PhantomSpawner/tick(ServerLevel, boolean, boolean)/l", """
                                                        // Paper start
                                                        com.destroystokyo.paper.event.entity.PhantomPreSpawnEvent event = new com.destroystokyo.paper.event.entity.PhantomPreSpawnEvent(MCUtil.toLocation(world, blockposition1), ((ServerPlayer) entityhuman).getBukkitEntity(), org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL);
                                                        if (!event.callEvent()) {
                                                            if (event.shouldAbortSpawn()) {
                                                                break;
                                                            }
                                                            continue;
                                                        }
                                                        // Paper end
        """);
        source.replace("after PhantomSpawner/tick(ServerLevel, boolean, boolean)/call create", "before PhantomSpawner/tick(ServerLevel, boolean, boolean)/call moveTo", """
                                                        entityphantom.setSpawningEntity(entityhuman.getUUID()); // Paper
        """);
    }
}
