package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RedstoneLampBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before RedstoneLampBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/call cycle", """
                            // CraftBukkit start
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, 0, 15).getNewCurrent() != 15) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.insert("before RedstoneLampBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call cycle", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, 15, 0).getNewCurrent() != 0) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
