package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BellBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BellBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/call getValue", """
                    // Paper start - Call BlockRedstoneEvent
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, signal)) {
                        return;
                    }
                    // Paper end - Call BlockRedstoneEvent
        """);
        source.insert("before BellBlock/attemptToRing(Entity, Level, BlockPos, Direction)/call onHit", """
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBellRingEvent(level, pos, direction, ringingEntity)) {
                        return false;
                    }
                    // CraftBukkit end
        """);
    }
}
