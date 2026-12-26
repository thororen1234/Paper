package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ComparatorBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ComparatorBlock/refreshOutputState(Level, BlockPos, BlockState)/call setBlock [1/2]", """
                        // Paper start - Call BlockRedstoneEvent
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, false)) {
                            return;
                        }
                        // Paper end - Call BlockRedstoneEvent
        """);
        source.insert("before ComparatorBlock/refreshOutputState(Level, BlockPos, BlockState)/call setBlock [2/2]", """
                        // Paper start - Call BlockRedstoneEvent
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, true)) {
                            return;
                        }
                        // Paper end - Call BlockRedstoneEvent
        """);
    }
}
