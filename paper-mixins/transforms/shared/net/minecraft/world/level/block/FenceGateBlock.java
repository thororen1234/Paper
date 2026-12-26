package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FenceGateBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before FenceGateBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/call setBlock", """
                        // Paper start - Call BlockRedstoneEvent
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, hasPower)) {
                            return;
                        }
                        // Paper end - Call BlockRedstoneEvent
        """);
    }
}
