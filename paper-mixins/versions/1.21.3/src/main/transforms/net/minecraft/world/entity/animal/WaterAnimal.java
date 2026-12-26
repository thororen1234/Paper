package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WaterAnimal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WaterAnimal/checkSurfaceWaterAnimalSpawnRules(EntityType<? extends WaterAnimal>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/use j", """
                // Paper start - Make water animal spawn height configurable
                i = world.getMinecraftWorld().paperConfig().entities.spawning.wateranimalSpawnHeight.maximum.or(i);
                j = world.getMinecraftWorld().paperConfig().entities.spawning.wateranimalSpawnHeight.minimum.or(j);
                // Paper end - Make water animal spawn height configurable
        """);
    }
}
