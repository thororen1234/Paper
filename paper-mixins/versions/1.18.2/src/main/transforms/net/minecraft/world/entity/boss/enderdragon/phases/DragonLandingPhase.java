package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon.phases;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonLandingPhase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after DragonLandingPhase/doServerTick()/equal_to", "after DragonLandingPhase/doServerTick()/assignment", """
                    this.targetLocation = Vec3.atBottomCenterOf(this.dragon.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.dragon.getPodium())); // Paper - use custom podium
        """);
    }
}
