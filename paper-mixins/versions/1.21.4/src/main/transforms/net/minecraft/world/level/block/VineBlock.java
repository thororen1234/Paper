package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VineBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call nextInt", """
                    if (random.nextFloat() < (level.spigotConfig.vineModifier / (100.0f * 4))) { // Spigot - SPIGOT-7159: Better modifier resolution
        """);
        source.insert("after VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/blockPos3", """
                                    // CraftBukkit start - Call BlockSpreadEvent
                                    BlockPos source = pos;
        """);
        source.replace("head VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [7/24]", "tail VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [7/24]", """
                                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, source, blockPos1, this.defaultBlockState().setValue(getPropertyForFace(clockWise), Boolean.valueOf(true)), 2);
        """);
        source.replace("head VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [8/24]", "tail VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [8/24]", """
                                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, source, blockPos1, this.defaultBlockState().setValue(getPropertyForFace(counterClockWise), Boolean.valueOf(true)), 2);
        """);
        source.replace("head VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [10/24]", "tail VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [10/24]", """
                                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, source, blockPos2, this.defaultBlockState().setValue(getPropertyForFace(opposite), Boolean.valueOf(true)), 2);
        """);
        source.replace("head VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [11/24]", "before VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call nextFloat", """
                                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, source, blockPos3, this.defaultBlockState().setValue(getPropertyForFace(opposite), Boolean.valueOf(true)), 2);
        """);
        source.replace("after VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call nextFloat", "after VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/use UP [1/2]", """
                                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, source, blockPos1, this.defaultBlockState().setValue(UP, Boolean.valueOf(true)), 2);
        """);
        source.insert("tail VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [9/24]", """
                                        // CraftBukkit end
        """);
        source.replace("head VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [13/24]", "tail VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [13/24]", """
                                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, (BlockState) state.setValue(VineBlock.getPropertyForFace(random1), true), 2); // CraftBukkit
        """);
        source.replace("after VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call canSupportAtFace", "after VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/use UP [2/2]", """
                                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, state.setValue(UP, Boolean.valueOf(true)), 2); // CraftBukkit
        """);
        source.replace("head VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [21/24]", "tail VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [21/24]", """
                                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, blockPos, blockState1, 2); // CraftBukkit
        """);
        source.replace("after VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/not_equal_to", "tail VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [24/24]", """
                                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, blockPos1, blockState3, 2); // CraftBukkit
        """);
    }
}
