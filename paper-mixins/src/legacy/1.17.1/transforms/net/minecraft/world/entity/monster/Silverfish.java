package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Silverfish implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.18.2 {
            "Silverfish/checkSilverfishSpawnRules(EntityType<Silverfish>, LevelAccessor, MobSpawnType, BlockPos, Random)/equal_to",
            //?} else {
            /*"Silverfish/checkSliverfishSpawnRules(EntityType<Silverfish>, LevelAccessor, MobSpawnType, BlockPos, Random)/equal_to",
            *///?}
            """
                    return !(entityhuman != null && !entityhuman.affectsSpawning) && entityhuman == null; // Paper - Affects Spawning API
        """);
    }
}
