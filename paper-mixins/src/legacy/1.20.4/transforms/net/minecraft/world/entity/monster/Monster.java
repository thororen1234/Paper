package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Monster implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head Monster", """
            public org.bukkit.craftbukkit.entity.CraftMonster getBukkitMonster() { return (org.bukkit.craftbukkit.entity.CraftMonster) super.getBukkitEntity(); } // Paper
        """);
        source.replace("Monster/isDarkEnoughToSpawn(ServerLevelAccessor, BlockPos, RandomSource)/i",
        //? if >= 1.20.4 {
            """
                    int i = world.getLevel().paperConfig().entities.spawning.monsterSpawnMaxLightLevel.or(dimensionType.monsterSpawnBlockLightLimit()); // Paper - Configurable max block light for monster spawning
        """);
        //?} else {
        /*    """
                    int i = world.getLevel().paperConfig().entities.spawning.monsterSpawnMaxLightLevel >= 0 ? world.getLevel().paperConfig().entities.spawning.monsterSpawnMaxLightLevel : dimensionType.monsterSpawnBlockLightLimit(); // Paper
        """);
        *///?}
    }
}
