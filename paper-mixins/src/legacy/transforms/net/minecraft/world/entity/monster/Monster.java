package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Monster implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Monster/isDarkEnoughToSpawn(ServerLevelAccessor, BlockPos, RandomSource)/i",
        //? if >= 1.21.4 {
            """
                    int i = level.getLevel().paperConfig().entities.spawning.monsterSpawnMaxLightLevel.or(dimensionType.monsterSpawnBlockLightLimit()); // Paper - Configurable max block light for monster spawning
        """);
        //?} else {
        /*    """
                    int i = world.getLevel().paperConfig().entities.spawning.monsterSpawnMaxLightLevel.or(dimensionType.monsterSpawnBlockLightLimit()); // Paper - Configurable max block light for monster spawning
        """);
        *///?}
    }
}
