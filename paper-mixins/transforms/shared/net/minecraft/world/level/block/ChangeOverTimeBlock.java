package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChangeOverTimeBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChangeOverTimeBlock/changeOverTime(BlockState, ServerLevel, BlockPos, RandomSource)/call ifPresent", """
                    this.getNextState(state, level, pos, random).ifPresent(weatheredState -> org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(level, pos, weatheredState, Block.UPDATE_ALL)); // CraftBukkit
        """);
    }
}
