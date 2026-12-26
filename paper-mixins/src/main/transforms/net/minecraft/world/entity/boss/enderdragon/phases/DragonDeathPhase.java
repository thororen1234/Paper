package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon.phases;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonDeathPhase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DragonDeathPhase/doServerTick(ServerLevel)/call getFightOrigin", """
                    BlockPos egg = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, this.dragon.getPodium()); // Paper - Allow changing the EnderDragon podium
        """);
    }
}
