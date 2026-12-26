package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySpider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntitySpider/prepare(DifficultyDamageScaler, GroupDataEntity)/call addEntity", """
                    this.world.addEntity(entityskeleton, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.JOCKEY); // CraftBukkit - add SpawnReason
        """);
    }
}
