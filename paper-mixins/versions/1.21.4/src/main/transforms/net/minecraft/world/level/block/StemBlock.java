package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StemBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StemBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/divide", """
                    if (random.nextFloat() < ((this == Blocks.PUMPKIN_STEM ? level.spigotConfig.pumpkinModifier : level.spigotConfig.melonModifier) / (100.0f * (Math.floor((25.0F / growthSpeed) + 1))))) { // Spigot - SPIGOT-7159: Better modifier resolution
        """);
        source.replace("StemBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, state, 2); // CraftBukkit
        """);
        source.replace("after StemBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call isPresent", "before StemBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/access FACING", """
                                    // CraftBukkit start
                                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, blockPos, optional.get().defaultBlockState())) {
                                        return;
                                    }
                                    // CraftBukkit end
        """);
        source.replace("StemBlock/performBonemeal(ServerLevel, RandomSource, BlockPos, BlockState)/call setBlock", """
                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, blockState, 2); // CraftBukkit
        """);
    }
}
