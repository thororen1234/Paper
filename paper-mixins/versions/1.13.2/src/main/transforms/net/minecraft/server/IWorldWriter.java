package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IWorldWriter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail IWorldWriter/setAir(BlockPosition)", """
            boolean addEntity(Entity entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason); // CraftBukkit

        """);
    }
}
