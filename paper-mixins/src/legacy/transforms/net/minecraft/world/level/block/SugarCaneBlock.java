package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SugarCaneBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SugarCaneBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/if [2/4]", "before SugarCaneBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/j",
        //? if >= 1.20.4 {
            """
                    if (i < world.paperConfig().maxGrowthHeight.reeds) { // Paper - Configurable cactus/bamboo/reed growth heigh
        """);
        //?} else {
        /*    """
                    if (i < world.paperConfig().maxGrowthHeight.reeds) { // Paper - Configurable growth height
        """);
        *///?}
    }
}
