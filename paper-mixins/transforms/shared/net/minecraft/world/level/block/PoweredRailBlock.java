package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PoweredRailBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PoweredRailBlock/updateState(BlockState, Level, BlockPos, Block)/call setValue", """
                    // Paper start - Call BlockRedstoneEvent
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, shouldPower)) {
                        return;
                    }
                    // Paper end - Call BlockRedstoneEvent
        """);
    }
}
