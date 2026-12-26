package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BambooStalkBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("BambooStalkBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call above", """
                        if (random.nextFloat() < (level.spigotConfig.bambooModifier / (100.0F * 3)) && level.isEmptyBlock(pos.above()) && level.getRawBrightness(pos.above(), 0) >= 9) { // Spigot - SPIGOT-7159: Better modifier resolution
            """);
        } else {
            source.replace("BambooStalkBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call above", """
                        if (random.nextFloat() < (level.paperConfig().growthModifiers.bamboo / (100.0F * 3)) && level.isEmptyBlock(pos.above()) && level.getRawBrightness(pos.above(), 0) >= 9) { // Spigot - SPIGOT-7159: Better modifier resolution
            """);
        }
        source.replace("BambooStalkBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/less_than", """
                        if (height < level.paperConfig().maxGrowthHeight.bamboo.max) { // Paper - Configurable cactus/bamboo/reed growth height
        """);
        source.replace("BambooStalkBlock/isValidBonemealTarget(LevelReader, BlockPos, BlockState, BonemealSource)/less_than", """
                return heightAbove + heightBelow + 1 < ((Level) level).paperConfig().maxGrowthHeight.bamboo.max // Paper - Configurable cactus/bamboo/reed growth height
        """);
        source.replace("BambooStalkBlock/performBonemeal(ServerLevel, RandomSource, BlockPos, BlockState, BonemealSource)/call getValue", """
                    if (totalHeight >= level.paperConfig().maxGrowthHeight.bamboo.max || !topState.is(Blocks.BAMBOO) || topState.getValue(STAGE) == 1 || !level.isEmptyBlock(growthPos) || level.isOutsideBuildHeight(growthPos)) { // CraftBukkit - If the BlockSpreadEvent was cancelled, we have no bamboo here // Paper - Configurable cactus/bamboo/reed growth height
        """);
        source.insert("before BambooStalkBlock/growBamboo(BlockState, Level, BlockPos, RandomSource, int)/greater_than_equal", """
                boolean shouldUpdateOthers = false; // CraftBukkit
        """);
        source.replace("before BambooStalkBlock/growBamboo(BlockState, Level, BlockPos, RandomSource, int)/call below [3/3]", "after BambooStalkBlock/growBamboo(BlockState, Level, BlockPos, RandomSource, int)/call setValue [2/3]", """
                            // CraftBukkit start - moved down
                            // level.setBlockAndUpdate(pos.below(), belowState.setValue(LEAVES, BambooLeaves.SMALL));
                            // level.setBlockAndUpdate(twoBelowPos, twoBelowState.setValue(LEAVES, BambooLeaves.NONE));
                            shouldUpdateOthers = true;
                            // CraftBukkit end
        """);
        source.replace("before BambooStalkBlock/growBamboo(BlockState, Level, BlockPos, RandomSource, int)/call nextFloat", "after BambooStalkBlock/growBamboo(BlockState, Level, BlockPos, RandomSource, int)/call above", """
                int stage = (height < level.paperConfig().maxGrowthHeight.bamboo.min || !(random.nextFloat() < 0.25F)) && height != (level.paperConfig().maxGrowthHeight.bamboo.max - 1) ? 0 : 1; // Paper - Configurable cactus/bamboo/reed growth height
                // level.setBlockAndUpdate(pos.above(), this.defaultBlockState().setValue(AGE, age).setValue(LEAVES, leaves).setValue(STAGE, stage));
                // CraftBukkit start
                if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, pos.above(), this.defaultBlockState().setValue(AGE, age).setValue(LEAVES, leaves).setValue(STAGE, stage), Block.UPDATE_ALL)) {
                    if (shouldUpdateOthers) {
                        level.setBlock(pos.below(), belowState.setValue(LEAVES, BambooLeaves.SMALL), Block.UPDATE_ALL);
                        level.setBlock(twoBelowPos, twoBelowState.setValue(LEAVES, BambooLeaves.NONE), Block.UPDATE_ALL);
                    }
                }
                // CraftBukkit end
        """);
        source.replace("BambooStalkBlock/getHeightAboveUpToMax(BlockGetter, BlockPos)/call is", """
                while (height < ((Level) level).paperConfig().maxGrowthHeight.bamboo.max && level.getBlockState(pos.above(height + 1)).is(Blocks.BAMBOO)) { // Paper - Configurable cactus/bamboo/reed growth height
        """);
        source.replace("BambooStalkBlock/getHeightBelowUpToMax(BlockGetter, BlockPos)/call is", """
                while (height < ((Level) level).paperConfig().maxGrowthHeight.bamboo.max && level.getBlockState(pos.below(height + 1)).is(Blocks.BAMBOO)) { // Paper - Configurable cactus/bamboo/reed growth height
        """);
    }
}
