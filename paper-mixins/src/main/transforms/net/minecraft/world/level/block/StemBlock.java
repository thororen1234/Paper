package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StemBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("StemBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call nextInt", """
                        if (random.nextFloat() < ((this == Blocks.PUMPKIN_STEM ? level.spigotConfig.pumpkinModifier : level.spigotConfig.melonModifier) / (100.0F * (Math.floor((25.0F / growthSpeed) + 1))))) { // Spigot - SPIGOT-7159: Better modifier resolution
            """);
        } else {
            source.replace("StemBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call nextInt", """
                        if (random.nextFloat() < ((this == Blocks.PUMPKIN_STEM ? level.paperConfig().growthModifiers.pumpkin : level.paperConfig().growthModifiers.melon) / (100.0F * (Math.floor((25.0F / growthSpeed) + 1))))) { // Spigot - SPIGOT-7159: Better modifier resolution
            """);
        }
        source.replace("StemBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, state, Block.UPDATE_CLIENTS); // CraftBukkit
        """);
        source.replace("StemBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call get [1/2]", """
                                    // CraftBukkit start
                                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, relative, fruit.get().defaultBlockState(), Block.UPDATE_ALL)) {
                                        return;
                                    }
                                    // CraftBukkit end
        """);
        source.replace("StemBlock/performBonemeal(ServerLevel, RandomSource, BlockPos, BlockState, BonemealSource)/call setBlock", """
                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, newState, Block.UPDATE_CLIENTS); // CraftBukkit
        """);
    }
}
