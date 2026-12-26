package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SculkBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SculkBlock/attemptUseCharge(SculkSpreader.ChargeCursor, LevelAccessor, BlockPos, RandomSource, SculkSpreader, boolean)/call setBlockAndUpdate", """
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, originPos, growthPlacement, growthState, Block.UPDATE_ALL)) { // CraftBukkit - Call BlockSpreadEvent
        """);
        if (source.version().equals("26.3")) {
            source.insert("after SculkBlock/attemptUseCharge(SculkSpreader.ChargeCursor, LevelAccessor, BlockPos, RandomSource, SculkSpreader, boolean)/call playSound", """
                                } // CraftBukkit - Call BlockSpreadEvent
            """);
        } else {
            source.insert("after SculkBlock/attemptUseCharge(SculkSpreader.ChargeCursor, LevelAccessor, BlockPos, RandomSource, SculkSpreader, boolean)/call ifPresent", """
                                } // CraftBukkit - Call BlockSpreadEvent
            """);
        }
    }
}
