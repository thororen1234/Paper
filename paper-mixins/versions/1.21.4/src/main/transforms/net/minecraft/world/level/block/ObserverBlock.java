package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ObserverBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ObserverBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call getValue", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, 15, 0).getNewCurrent() != 0) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("head ObserverBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/block [3/3]", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, 0, 15).getNewCurrent() != 15) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
