package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BiomeTheEndDecorator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BiomeTheEndDecorator/a(BiomeBase)/multiply", "after BiomeTheEndDecorator/a(BiomeBase)/call addEntity", """
                    this.a.addEntity(entityenderdragon, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CHUNK_GEN); // CraftBukkit - add SpawnReason
        """);
    }
}
