package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SculkBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SculkBlock/attemptUseCharge(SculkSpreader.ChargeCursor, LevelAccessor, BlockPos, RandomSource, SculkSpreader, boolean)/call setBlock", """
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, blockPos, randomGrowthState, 3)) { // CraftBukkit - Call BlockSpreadEvent
        """);
        source.insert("after SculkBlock/attemptUseCharge(SculkSpreader.ChargeCursor, LevelAccessor, BlockPos, RandomSource, SculkSpreader, boolean)/null_literal", """
                            } // CraftBukkit - Call BlockSpreadEvent
        """);
    }
}
