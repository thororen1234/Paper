package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon.phases;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonDeathPhase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after DragonDeathPhase/doServerTick()/call level", "after DragonDeathPhase/doServerTick()/blockPos", """
                        .getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, this.dragon.getPodium()); // Paper - Allow changing the EnderDragon podium
        """);
    }
}
