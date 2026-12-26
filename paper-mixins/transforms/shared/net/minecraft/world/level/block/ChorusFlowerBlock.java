package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChorusFlowerBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ChorusFlowerBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/null_literal", """
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, above, this.defaultBlockState().setValue(AGE, currentAge), Block.UPDATE_CLIENTS)) { // CraftBukkit - add event
        """);
        source.insert("before ChorusFlowerBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/less_than [4/5]", "                    } // CraftBukkit\n");
        source.insert("after ChorusFlowerBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call getOpposite", """
                                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, target, this.defaultBlockState().setValue(AGE, currentAge + 1), Block.UPDATE_CLIENTS)) { // CraftBukkit - add event
        """);
        source.insert("after ChorusFlowerBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/use createdBranch [1/2]", """
                                    } // CraftBukkit
        """);
        source.insert("before ChorusFlowerBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call placeDeadFlower [1/2]", """
                                if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, this.defaultBlockState().setValue(AGE, 5), Block.UPDATE_CLIENTS)) { // CraftBukkit - add event
        """);
        source.insert("after ChorusFlowerBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call placeDeadFlower [1/2]", """
                                } // CraftBukkit
        """);
        source.insert("before ChorusFlowerBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call placeDeadFlower [2/2]", """
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, this.defaultBlockState().setValue(AGE, 5), Block.UPDATE_CLIENTS)) { // CraftBukkit - add event
        """);
        source.insert("after ChorusFlowerBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call placeDeadFlower [2/2]", """
                            } // CraftBukkit
        """);
        source.replace("ChorusFlowerBlock/placeGrownFlower(Level, BlockPos, int)/call setBlock", """
                // level.setBlock(pos, this.defaultBlockState().setValue(AGE, age), Block.UPDATE_CLIENTS); // Paper - already done above in the event call
        """);
        source.replace("ChorusFlowerBlock/placeDeadFlower(Level, BlockPos)/call setBlock", """
                // level.setBlock(pos, this.defaultBlockState().setValue(AGE, 5), Block.UPDATE_CLIENTS); // Paper - already done above in the event call
        """);
        source.insert("before ChorusFlowerBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/call destroyBlock", """
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(projectile, pos, state.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
