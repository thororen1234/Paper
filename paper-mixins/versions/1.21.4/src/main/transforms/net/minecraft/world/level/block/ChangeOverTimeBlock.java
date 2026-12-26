package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChangeOverTimeBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChangeOverTimeBlock/changeOverTime(BlockState, ServerLevel, BlockPos, RandomSource)/use pos", """
                    this.getNextState(state, level, pos, random).ifPresent(blockState -> org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(level, pos, blockState)); // CraftBukkit
        """);
    }
}
