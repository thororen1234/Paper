package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BuddingAmethystBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BuddingAmethystBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/use blockState1", """
                        // Paper start - Have Amethyst throw both spread and grow events
                        if (block == Blocks.SMALL_AMETHYST_BUD) {
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, blockPos, blockState1, 3); // CraftBukkit
                        } else {
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, blockPos, blockState1);
                        }
                        // Paper end - Have Amethyst throw both spread and grow events
        """);
    }
}
