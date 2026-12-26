package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SugarCaneBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SugarCaneBlock/randomTick(BlockState, ServerLevel, BlockPos, Random)/less_than", "before SugarCaneBlock/randomTick(BlockState, ServerLevel, BlockPos, Random)/j",
        //? if >= 1.18.2 {
            """
                    if (i < world.paperConfig.reedMaxHeight) { // Paper - Configurable growth height
        """);
        //?} else {
        /*    """
                        if (i < world.paperConfig.reedMaxHeight) { // Paper - Configurable growth height
        """);
        *///?}
    }
}
