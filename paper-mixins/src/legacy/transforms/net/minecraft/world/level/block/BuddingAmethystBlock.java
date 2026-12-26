package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BuddingAmethystBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BuddingAmethystBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call handleBlockSpreadEvent", """
                        // Paper start - Have Amethyst throw both spread and grow events
                        if (block == Blocks.SMALL_AMETHYST_BUD) {
        """);
        source.insert("after BuddingAmethystBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call handleBlockSpreadEvent", """
                        } else {
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(world, blockposition1, iblockdata2);
                        }
                        // Paper end - Have Amethyst throw both spread and grow events
        """);
    }
}
