package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before PathBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call turnToBaseBlock", """
                    // CraftBukkit start - do not fade if the block is valid here
                    if (state.canSurvive(level, pos)) {
                        return;
                    }
                    // CraftBukkit end - do not fade if the block is valid here
            """);
        } else {
            source.insert("before PathBlock/turnToBaseBlock(Entity, BlockState, Level, BlockPos)/call pushEntitiesUp", """
                    // Paper start - call BlockFadeEvent when dirt path turns to dirt
                    if (sourceEntity == null && org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, pos, this.baseBlock.defaultBlockState()).isCancelled()) {
                        return;
                    }
                    // Paper end - call BlockFadeEvent when dirt path turns to dirt
            """);
        }
    }
}
