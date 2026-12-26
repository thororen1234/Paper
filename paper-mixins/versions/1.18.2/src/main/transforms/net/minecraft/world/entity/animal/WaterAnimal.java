package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WaterAnimal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after WaterAnimal/checkSurfaceWaterAnimalSpawnRules(EntityType<? extends WaterAnimal>, LevelAccessor, MobSpawnType, BlockPos, Random)/j", """
                // Paper start
                i = world.getMinecraftWorld().paperConfig.waterAnimalMaxSpawnHeight != null ? world.getMinecraftWorld().paperConfig.waterAnimalMaxSpawnHeight : i;
                j = world.getMinecraftWorld().paperConfig.waterAnimalMinSpawnHeight != null ? world.getMinecraftWorld().paperConfig.waterAnimalMinSpawnHeight : j;
                // Paper end
        """);
    }
}
