package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelWriter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail LevelWriter", """

            // CraftBukkit start
            default boolean addFreshEntity(Entity entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason) {
                return false;
            }
            // CraftBukkit end
        """);
    }
}
