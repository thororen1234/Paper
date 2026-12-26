package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ScaffoldingBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ScaffoldingBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/use this", "after ScaffoldingBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/equal_to [1/2]", """
                if (blockState.getValue(DISTANCE) == 7 && !org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, pos, blockState.getFluidState().createLegacyBlock()).isCancelled()) { // CraftBukkit - BlockFadeEvent // Paper - fix wrong block state
        """);
    }
}
