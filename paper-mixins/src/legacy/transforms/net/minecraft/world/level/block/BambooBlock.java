package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BambooBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BambooBlock/randomTick(BlockState, ServerLevel, BlockPos, Random)/less_than", """
                        if (i < world.paperConfig.bambooMaxHeight) { // Paper
        """);
        source.replace("before BambooBlock/isValidBonemealTarget(BlockGetter, BlockPos, BlockState, boolean)/plus", "tail BambooBlock/isValidBonemealTarget(BlockGetter, BlockPos, BlockState, boolean)", """
                return i + j + 1 < ((Level) world).paperConfig.bambooMaxHeight && (Integer) world.getBlockState(pos.above(i)).getValue(BambooBlock.STAGE) != 1; // Paper
        """);
        source.replace("before BambooBlock/performBonemeal(ServerLevel, Random, BlockPos, BlockState)/if", "after BambooBlock/performBonemeal(ServerLevel, Random, BlockPos, BlockState)/call is", """
                    if (k >= world.paperConfig.bambooMaxHeight || !iblockdata1.is(Blocks.BAMBOO) || (Integer) iblockdata1.getValue(BambooBlock.STAGE) == 1 || !world.isEmptyBlock(blockposition1.above())) { // CraftBukkit - If the BlockSpreadEvent was cancelled, we have no bamboo here // Paper - Configurable cactus bamboo and reed growth heights
        """);
        source.replace("after BambooBlock/growBamboo(BlockState, Level, BlockPos, Random, int)/j", "after BambooBlock/growBamboo(BlockState, Level, BlockPos, Random, int)/k", """
                int k = (height < world.paperConfig.bambooMinHeight || random.nextFloat() >= 0.25F) && height != (world.paperConfig.bambooMaxHeight - 1) ? 0 : 1; // Paper
        """);
        source.replace("BambooBlock/getHeightAboveUpToMax(BlockGetter, BlockPos)/plus", """
                for (i = 0; i < ((Level) world).paperConfig.bambooMaxHeight && world.getBlockState(pos.above(i + 1)).is(Blocks.BAMBOO); ++i) { // Paper
        """);
        source.replace("BambooBlock/getHeightBelowUpToMax(BlockGetter, BlockPos)/plus", """
                for (i = 0; i < ((Level) world).paperConfig.bambooMaxHeight && world.getBlockState(pos.below(i + 1)).is(Blocks.BAMBOO); ++i) { // Paper
        """);
    }
}
