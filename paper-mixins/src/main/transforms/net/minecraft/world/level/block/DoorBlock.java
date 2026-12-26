package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DoorBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DoorBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/call is", """
                    // Paper start - Call BlockRedstoneEvent
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, signal)) {
                        return;
                    }
                    // Paper end - Call BlockRedstoneEvent
        """);
    }
}
