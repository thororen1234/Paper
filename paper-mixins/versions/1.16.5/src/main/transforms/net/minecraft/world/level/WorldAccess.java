package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head WorldAccess/addAllEntities(Entity)", "tail WorldAccess/addAllEntities(Entity)", """
                // CraftBukkit start
                this.addAllEntities(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT);
        """);
        source.insert("tail WorldAccess", """

            default void addAllEntities(Entity entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason) {
                entity.recursiveStream().forEach((e) -> this.addEntity(e, reason));
            }
            // CraftBukkit end
        """);
    }
}
