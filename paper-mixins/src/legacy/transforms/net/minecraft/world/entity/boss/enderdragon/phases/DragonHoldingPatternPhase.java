package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon.phases;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonHoldingPatternPhase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DragonHoldingPatternPhase/findNewTarget()/new BlockPos", "before DragonHoldingPatternPhase/findNewTarget()/i", """
                        .getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(this.dragon.getPodium())); // Paper - Allow changing the EnderDragon podium
        """);
    }
}
