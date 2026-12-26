package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SculkVeinBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SculkVeinBlock/attemptUseCharge(SculkSpreader.ChargeCursor, LevelAccessor, BlockPos, RandomSource, SculkSpreader, boolean)/if", "after SculkVeinBlock/attemptUseCharge(SculkSpreader.ChargeCursor, LevelAccessor, BlockPos, RandomSource, SculkSpreader, boolean)/use this", """
                if (shouldConvertBlocks && this.attemptPlaceSculk(spreader, level, cursor.getPos(), random, pos)) { // CraftBukkit - add source block
        """);
        source.replace("before SculkVeinBlock/attemptPlaceSculk(SculkSpreader, LevelAccessor, BlockPos, RandomSource)", "after SculkVeinBlock/attemptPlaceSculk(SculkSpreader, LevelAccessor, BlockPos, RandomSource)/pos", """
            private boolean attemptPlaceSculk(SculkSpreader spreader, LevelAccessor level, BlockPos pos, RandomSource random, BlockPos sourceBlock) { // CraftBukkit
        """);
        source.replace("SculkVeinBlock/attemptPlaceSculk(SculkSpreader, LevelAccessor, BlockPos, RandomSource)/int_literal", """
                            // CraftBukkit start - Call BlockSpreadEvent
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, sourceBlock, blockPos, blockState2, 3)) {
                                return false;
                            }
                            // CraftBukkit end
        """);
    }
}
