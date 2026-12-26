package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.feature;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndPlatformFeature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EndPlatformFeature/createEndPlatform(ServerLevelAccessor, BlockPos, boolean, Entity)/block [6/9]", "tail EndPlatformFeature/createEndPlatform(ServerLevelAccessor, BlockPos, boolean, Entity)/block [6/9]", """
                                    // blockList.destroyBlock(blockposition_mutableblockposition1, true, (Entity) null); // Paper - moved down - cb implementation of LevelAccessor does not support destroyBlock
        """);
    }
}
