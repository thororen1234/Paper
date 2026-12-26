package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DiodeBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DiodeBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/conditional_and", """
                        // CraftBukkit start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, 15, 0).getNewCurrent() != 0) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.insert("head DiodeBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/block [4/5]", """
                        // CraftBukkit start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, 0, 15).getNewCurrent() != 15) {
                            return;
                        }
                        // CraftBukkit end
        """);
    }
}
