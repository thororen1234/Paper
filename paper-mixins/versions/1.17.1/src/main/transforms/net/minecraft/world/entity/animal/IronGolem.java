package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IronGolem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("IronGolem/checkSpawnObstruction(LevelReader)/call entityCanStandOn", """
                if (!iblockdata.entityCanStandOn((BlockGetter) world, blockposition1, (Entity) this) && !level.paperConfig.ironGolemsCanSpawnInAir) { // Paper
        """);
    }
}
