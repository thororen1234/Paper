package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OminousItemSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("OminousItemSpawner/spawnItem()/call addFreshEntity", """
                    level.addFreshEntity(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.OMINOUS_ITEM_SPAWNER); // Paper - Fixes and additions to the SpawnReason API
        """);
    }
}
