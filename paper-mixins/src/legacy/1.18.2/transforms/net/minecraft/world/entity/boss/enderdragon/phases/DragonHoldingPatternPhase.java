package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon.phases;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonHoldingPatternPhase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DragonHoldingPatternPhase/findNewTarget()/blockPos", "before DragonHoldingPatternPhase/findNewTarget()/i", """
                    BlockPos blockPos = this.dragon.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.dragon.getPodium()); // Paper - use custom podium
        """);
    }
}
