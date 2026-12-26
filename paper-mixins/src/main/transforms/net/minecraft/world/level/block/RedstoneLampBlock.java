package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RedstoneLampBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before RedstoneLampBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/call cycle", """
                            // Paper start - Call BlockRedstoneEvent
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, true)) {
                                return;
                            }
                            // Paper end - Call BlockRedstoneEvent
        """);
        source.insert("before RedstoneLampBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call cycle", """
                    // Paper start - Call BlockRedstoneEvent
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, false)) {
                        return;
                    }
                    // Paper end - Call BlockRedstoneEvent
        """);
    }
}
