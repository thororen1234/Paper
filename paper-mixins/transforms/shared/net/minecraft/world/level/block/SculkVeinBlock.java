package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SculkVeinBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SculkVeinBlock/attemptUseCharge(SculkSpreader.ChargeCursor, LevelAccessor, BlockPos, RandomSource, SculkSpreader, boolean)/call getPos", """
                if (spreadVeins && this.attemptPlaceSculk(spreader, level, cursor.getPos(), random, originPos)) { // CraftBukkit - add source block
        """);
        source.replace("SculkVeinBlock/attemptPlaceSculk(SculkSpreader, LevelAccessor, BlockPos, RandomSource)/pos", """
            private boolean attemptPlaceSculk(final SculkSpreader spreader, final LevelAccessor level, final BlockPos pos, final RandomSource random, final BlockPos originPos) { // CraftBukkit
        """);
        source.replace("SculkVeinBlock/attemptPlaceSculk(SculkSpreader, LevelAccessor, BlockPos, RandomSource)/call setBlockAndUpdate", """
                            // CraftBukkit start - Call BlockSpreadEvent
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, originPos, supportPos, defaultSculk, Block.UPDATE_ALL)) {
                                return false;
                            }
                            // CraftBukkit end
        """);
    }
}
