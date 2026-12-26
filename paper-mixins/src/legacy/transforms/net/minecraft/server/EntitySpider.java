package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySpider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.9.4 {
            "EntitySpider/prepare(DifficultyDamageScaler, GroupDataEntity)/call addEntity",
            //?} else {
            /*"before EntitySpider/prepare(DifficultyDamageScaler, GroupDataEntity)/call addEntity", "before EntitySpider/prepare(DifficultyDamageScaler, GroupDataEntity)/call mount",
            *///?}
            """
                    this.world.addEntity(entityskeleton, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.JOCKEY); // CraftBukkit - add SpawnReason
        """);
    }
}
