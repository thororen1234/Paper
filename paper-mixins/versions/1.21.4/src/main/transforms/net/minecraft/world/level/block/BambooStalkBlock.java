package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BambooStalkBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BambooStalkBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call above", """
                    if (random.nextFloat() < (level.spigotConfig.bambooModifier / (100.0f * 3)) && level.isEmptyBlock(pos.above()) && level.getRawBrightness(pos.above(), 0) >= 9) { // Spigot - SPIGOT-7159: Better modifier resolution
        """);
        source.replace("BambooStalkBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/less_than", """
                        if (i < level.paperConfig().maxGrowthHeight.bamboo.max) { // Paper - Configurable cactus/bamboo/reed growth height
        """);
        source.replace("before BambooStalkBlock/isValidBonemealTarget(LevelReader, BlockPos, BlockState)/plus", "tail BambooStalkBlock/isValidBonemealTarget(LevelReader, BlockPos, BlockState)", """
                return heightAboveUpToMax + heightBelowUpToMax + 1 < ((Level) level).paperConfig().maxGrowthHeight.bamboo.max && level.getBlockState(pos.above(heightAboveUpToMax)).getValue(STAGE) != 1; // Paper - Configurable cactus/bamboo/reed growth height
        """);
        source.replace("before BambooStalkBlock/performBonemeal(ServerLevel, RandomSource, BlockPos, BlockState)/if", "after BambooStalkBlock/performBonemeal(ServerLevel, RandomSource, BlockPos, BlockState)/equal_to", """
                    if (i >= level.paperConfig().maxGrowthHeight.bamboo.max || !blockState.is(Blocks.BAMBOO) || blockState.getValue(BambooStalkBlock.STAGE) == 1 || !level.isEmptyBlock(blockPos.above())) { // CraftBukkit - If the BlockSpreadEvent was cancelled, we have no bamboo here // Paper - Configurable cactus/bamboo/reed growth height
        """);
        source.insert("before BambooStalkBlock/growBamboo(BlockState, Level, BlockPos, RandomSource, int)/greater_than_equal", """
                boolean shouldUpdateOthers = false; // CraftBukkit
        """);
        source.replace("head BambooStalkBlock/growBamboo(BlockState, Level, BlockPos, RandomSource, int)/block [5/5]", "tail BambooStalkBlock/growBamboo(BlockState, Level, BlockPos, RandomSource, int)/block [5/5]", """
                            // CraftBukkit start - moved down
                            // level.setBlock(pos.below(), blockState.setValue(LEAVES, BambooLeaves.SMALL), 3);
                            // level.setBlock(blockPos, blockState1.setValue(LEAVES, BambooLeaves.NONE), 3);
                            shouldUpdateOthers = true;
                            // CraftBukkit end
        """);
        source.replace("before BambooStalkBlock/growBamboo(BlockState, Level, BlockPos, RandomSource, int)/i1", "tail BambooStalkBlock/growBamboo(BlockState, Level, BlockPos, RandomSource, int)", """
                int i1 = (age < level.paperConfig().maxGrowthHeight.bamboo.min || random.nextFloat() >= 0.25F) && age != (level.paperConfig().maxGrowthHeight.bamboo.max - 1) ? 0 : 1; // Paper - Configurable cactus/bamboo/reed growth height
                // CraftBukkit start
                if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, pos.above(), this.defaultBlockState().setValue(net.minecraft.world.level.block.BambooStalkBlock.AGE, i).setValue(BambooStalkBlock.LEAVES, bambooLeaves).setValue(net.minecraft.world.level.block.BambooStalkBlock.STAGE, i1), 3)) {
                    if (shouldUpdateOthers) {
                        level.setBlock(pos.below(), blockState.setValue(BambooStalkBlock.LEAVES, BambooLeaves.SMALL), 3);
                        level.setBlock(blockPos, blockState1.setValue(BambooStalkBlock.LEAVES, BambooLeaves.NONE), 3);
                    }
                }
                // CraftBukkit end
        """);
        source.replace("BambooStalkBlock/getHeightAboveUpToMax(BlockGetter, BlockPos)/plus", """
                while (i < ((Level) level).paperConfig().maxGrowthHeight.bamboo.max && level.getBlockState(pos.above(i + 1)).is(Blocks.BAMBOO)) { // Paper - Configurable cactus/bamboo/reed growth height
        """);
        source.replace("BambooStalkBlock/getHeightBelowUpToMax(BlockGetter, BlockPos)/plus", """
                while (i < ((Level) level).paperConfig().maxGrowthHeight.bamboo.max && level.getBlockState(pos.below(i + 1)).is(Blocks.BAMBOO)) { // Paper - Configurable cactus/bamboo/reed growth height
        """);
    }
}
