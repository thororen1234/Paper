package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NetherWartBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before NetherWartBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/if", "after NetherWartBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/equal_to", """
                if (ageValue < 3 && random.nextFloat() < (level.spigotConfig.wartModifier / (100.0f * 10))) { // Spigot - SPIGOT-7159: Better modifier resolution
        """);
        source.replace("NetherWartBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/use pos", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, state, 2); // CraftBukkit
        """);
    }
}
