package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IronGolem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("IronGolem/checkSpawnObstruction(LevelReader)/call entityCanStandOn",
        //? if >= 1.19.4 {
            """
                if (!iblockdata.entityCanStandOn(world, blockposition1, this) && !level.paperConfig().entities.spawning.ironGolemsCanSpawnInAir) { // Paper
        """);
        //?} else if >= 1.18.2 {
        /*    """
                if (!iblockdata.entityCanStandOn(world, blockposition1, this) && !level.paperConfig.ironGolemsCanSpawnInAir) { // Paper
        """);
        *///?} else {
        /*    """
                if (!iblockdata.entityCanStandOn((BlockGetter) world, blockposition1, (Entity) this) && !level.paperConfig.ironGolemsCanSpawnInAir) { // Paper
        """);
        *///?}
    }
}
