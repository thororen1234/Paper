package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BambooStalkBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BambooStalkBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/if [3/3]", "before BambooStalkBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call growBamboo", """
                        if (i < world.paperConfig().maxGrowthHeight.bamboo.max) { // Paper - Configurable cactus/bamboo/reed growth height
        """);
        source.replace("before BambooStalkBlock/isValidBonemealTarget(LevelReader, BlockPos, BlockState)/plus", "tail BambooStalkBlock/isValidBonemealTarget(LevelReader, BlockPos, BlockState)", """
                return i + j + 1 < ((Level) world).paperConfig().maxGrowthHeight.bamboo.max && (Integer) world.getBlockState(pos.above(i)).getValue(BambooStalkBlock.STAGE) != 1; // Paper - Configurable cactus/bamboo/reed growth height
        """);
        source.replace("before BambooStalkBlock/performBonemeal(ServerLevel, RandomSource, BlockPos, BlockState)/if", "after BambooStalkBlock/performBonemeal(ServerLevel, RandomSource, BlockPos, BlockState)/call is", """
                    if (k >= world.paperConfig().maxGrowthHeight.bamboo.max || !iblockdata1.is(Blocks.BAMBOO) || (Integer) iblockdata1.getValue(BambooStalkBlock.STAGE) == 1 || !world.isEmptyBlock(blockposition1.above())) { // CraftBukkit - If the BlockSpreadEvent was cancelled, we have no bamboo here // Paper - Configurable cactus/bamboo/reed growth height
        """);
        source.replace(
            //? if >= 1.21.3 {
            "BambooStalkBlock/growBamboo(BlockState, Level, BlockPos, RandomSource, int)/k",
            //?} else {
            /*"after BambooStalkBlock/growBamboo(BlockState, Level, BlockPos, RandomSource, int)/j", "after BambooStalkBlock/growBamboo(BlockState, Level, BlockPos, RandomSource, int)/k",
            *///?}
            """
                int k = (height < world.paperConfig().maxGrowthHeight.bamboo.min || random.nextFloat() >= 0.25F) && height != (world.paperConfig().maxGrowthHeight.bamboo.max - 1) ? 0 : 1; // Paper - Configurable cactus/bamboo/reed growth height
        """);
        source.replace("BambooStalkBlock/getHeightAboveUpToMax(BlockGetter, BlockPos)/plus", """
                for (i = 0; i < ((Level) world).paperConfig().maxGrowthHeight.bamboo.max && world.getBlockState(pos.above(i + 1)).is(Blocks.BAMBOO); ++i) { // Paper - Configurable cactus/bamboo/reed growth height
        """);
        source.replace("BambooStalkBlock/getHeightBelowUpToMax(BlockGetter, BlockPos)/plus", """
                for (i = 0; i < ((Level) world).paperConfig().maxGrowthHeight.bamboo.max && world.getBlockState(pos.below(i + 1)).is(Blocks.BAMBOO); ++i) { // Paper - Configurable cactus/bamboo/reed growth height
        """);
    }
}
