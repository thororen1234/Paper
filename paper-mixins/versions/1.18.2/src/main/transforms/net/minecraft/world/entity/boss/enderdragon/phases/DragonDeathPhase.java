package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon.phases;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonDeathPhase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after DragonDeathPhase/doServerTick()/equal_to", "after DragonDeathPhase/doServerTick()/blockPos", """
                    BlockPos blockPos = this.dragon.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, this.dragon.getPodium()); // Paper - use custom podium
        """);
    }
}
