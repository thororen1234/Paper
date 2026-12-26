package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WaterAnimal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WaterAnimal/checkSurfaceWaterAnimalSpawnRules(EntityType<? extends WaterAnimal>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/use i", """
                // Paper start - Make water animal spawn height configurable
                seaLevel = level.getMinecraftWorld().paperConfig().entities.spawning.wateranimalSpawnHeight.maximum.or(seaLevel);
                i = level.getMinecraftWorld().paperConfig().entities.spawning.wateranimalSpawnHeight.minimum.or(i);
                // Paper end - Make water animal spawn height configurable
        """);
    }
}
