package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChorusFlowerBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ChorusFlowerBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/null_literal", """
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, blockPos, this.defaultBlockState().setValue(ChorusFlowerBlock.AGE, ageValue), 2)) { // CraftBukkit - add event
        """);
        source.insert("before ChorusFlowerBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/if [10/13]", """
                            } // CraftBukkit
        """);
        source.insert("after ChorusFlowerBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call getOpposite", """
                                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, blockPos1, this.defaultBlockState().setValue(ChorusFlowerBlock.AGE, ageValue + 1), 2)) { // CraftBukkit - add event
        """);
        source.insert("tail ChorusFlowerBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [15/18]", """
                                    } // CraftBukkit
        """);
        source.insert("head ChorusFlowerBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [17/18]", """
                                // CraftBukkit start - add event
                                if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, this.defaultBlockState().setValue(ChorusFlowerBlock.AGE, Integer.valueOf(5)), 2)) {
        """);
        source.insert("tail ChorusFlowerBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [17/18]", """
                                }
                                // CraftBukkit end
        """);
        source.insert("head ChorusFlowerBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [18/18]", """
                            // CraftBukkit start - add event
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, this.defaultBlockState().setValue(ChorusFlowerBlock.AGE, Integer.valueOf(5)), 2)) {
        """);
        source.insert("tail ChorusFlowerBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [18/18]", """
                            }
                            // CraftBukkit end
        """);
        source.insert("before ChorusFlowerBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/boolean_literal", """
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(projectile, blockPos, state.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
