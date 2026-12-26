package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IronGolem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "IronGolem/checkSpawnObstruction(LevelReader)/use iblockdata",
            //?} else {
            /*"IronGolem/checkSpawnObstruction(LevelReader)/call entityCanStandOn",
            *///?}
            """
                if (!iblockdata.entityCanStandOn(world, blockposition1, this) && !this.level().paperConfig().entities.spawning.ironGolemsCanSpawnInAir) { // Paper - Add option to allow iron golems to spawn in air
        """);
    }
}
