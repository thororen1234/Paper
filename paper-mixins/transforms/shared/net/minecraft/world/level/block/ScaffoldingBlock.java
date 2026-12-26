package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ScaffoldingBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ScaffoldingBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call getValue [1/2]", """
                if (newState.getValue(DISTANCE) == 7 && !org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, pos, newState.getFluidState().createLegacyBlock()).isCancelled()) { // CraftBukkit - BlockFadeEvent // Paper - fix wrong block state
        """);
    }
}
