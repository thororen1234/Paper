package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon.phases;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonTakeoffPhase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DragonTakeoffPhase/doServerTick(ServerLevel)/call getFightOrigin", """
                    BlockPos egg = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.dragon.getPodium()); // Paper - Allow changing the EnderDragon podium
        """);
    }
}
