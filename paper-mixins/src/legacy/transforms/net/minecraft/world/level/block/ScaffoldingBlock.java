package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ScaffoldingBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "ScaffoldingBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/use org",
            //?} else {
            /*"ScaffoldingBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/conditional_and",
            *///?}
            """
                if ((Integer) iblockdata1.getValue(ScaffoldingBlock.DISTANCE) == 7 && !org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(world, pos, iblockdata1.getFluidState().createLegacyBlock()).isCancelled()) { // CraftBukkit - BlockFadeEvent // Paper - fix wrong block state
        """);
    }
}
