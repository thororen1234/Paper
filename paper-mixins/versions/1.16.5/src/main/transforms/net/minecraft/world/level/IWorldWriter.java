package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IWorldWriter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail IWorldWriter", """

            // CraftBukkit start
            default boolean addEntity(Entity entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason) {
                return false;
            }
            // CraftBukkit end
        """);
    }
}
