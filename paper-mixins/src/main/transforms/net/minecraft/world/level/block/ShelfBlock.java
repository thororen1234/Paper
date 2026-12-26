package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShelfBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ShelfBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/newState", """
                        // Paper start - Call BlockRedstoneEvent
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, signal)) {
                            return;
                        }
                        // Paper end - Call BlockRedstoneEvent
        """);
    }
}
