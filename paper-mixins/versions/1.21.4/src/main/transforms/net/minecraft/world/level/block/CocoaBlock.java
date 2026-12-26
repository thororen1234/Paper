package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CocoaBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CocoaBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/equal_to", """
                if (level.random.nextFloat() < (level.spigotConfig.cocoaModifier / (100.0f * 5))) { // Spigot - SPIGOT-7159: Better modifier resolution
        """);
        source.replace("CocoaBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/plus", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, state.setValue(CocoaBlock.AGE, ageValue + 1), 2); // CraftBukkkit
        """);
        source.replace("head CocoaBlock/performBonemeal(ServerLevel, RandomSource, BlockPos, BlockState)/block", "tail CocoaBlock/performBonemeal(ServerLevel, RandomSource, BlockPos, BlockState)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, state.setValue(CocoaBlock.AGE, state.getValue(CocoaBlock.AGE) + 1), 2); // CraftBukkit
        """);
    }
}
