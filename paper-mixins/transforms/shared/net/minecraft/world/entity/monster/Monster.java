package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Monster implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Monster/isDarkEnoughToSpawn(ServerLevelAccessor, BlockPos, RandomSource)/call monsterSpawnBlockLightLimit", """
                int blockLightLimit = level.getLevel().paperConfig().entities.spawning.monsterSpawnMaxLightLevel.or(dimensionType.monsterSpawnBlockLightLimit()); // Paper - Configurable max block light for monster spawning
        """);
    }
}
