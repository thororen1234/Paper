package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CreakingHeartBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CreakingHeartBlockEntity/serverTick(Level, BlockPos, BlockState, CreakingHeartBlockEntity)/call getX", """
                                    Player player = level.getNearestPlayerThatAffectsSpawning(pos.getX(), pos.getY(), pos.getZ(), 32.0, false); // Paper - Affects Spawning API
        """);
    }
}
