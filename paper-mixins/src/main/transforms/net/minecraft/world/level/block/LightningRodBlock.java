package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LightningRodBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LightningRodBlock/onLightningStrike(BlockState, Level, BlockPos)/call setValue", """
                // Paper start - Call BlockRedstoneEvent
                if (!state.getValue(POWERED)) {
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, true)) {
                        return;
                    }
                }
                // Paper end - Call BlockRedstoneEvent
        """);
        source.insert("before LightningRodBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call setValue", """
                // Paper start - Call BlockRedstoneEvent
                if (state.getValue(POWERED)) {
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, false)) {
                        return;
                    }
                }
                // Paper end - Call BlockRedstoneEvent
        """);
    }
}
