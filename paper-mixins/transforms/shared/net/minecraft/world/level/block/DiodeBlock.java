package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DiodeBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DiodeBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/conditional_and", """
                        // Paper start - Call BlockRedstoneEvent
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, false)) {
                            return;
                        }
                        // Paper end - Call BlockRedstoneEvent
        """);
        source.insert("before DiodeBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock [2/2]", """
                        // Paper start - Call BlockRedstoneEvent
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, true)) {
                            return;
                        }
                        // Paper end - Call BlockRedstoneEvent
        """);
    }
}
