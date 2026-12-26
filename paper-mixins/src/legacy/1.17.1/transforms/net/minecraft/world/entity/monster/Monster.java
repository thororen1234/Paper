package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Monster implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head Monster", """
            public org.bukkit.craftbukkit.entity.CraftMonster getBukkitMonster() { return (org.bukkit.craftbukkit.entity.CraftMonster) super.getBukkitEntity(); } // Paper
        """);
        //? if >= 1.18.2 {
        source.replace("Monster/isDarkEnoughToSpawn(ServerLevelAccessor, BlockPos, Random)/access BLOCK", """
                } else if (world.getBrightness(LightLayer.BLOCK, pos) > (world.getLevel().paperConfig.maxBlockLightForMonsterSpawning >= 0 ? world.getLevel().paperConfig.maxBlockLightForMonsterSpawning : 0)) { // Paper - configurable max block light level
        """);
        //?}
    }
}
