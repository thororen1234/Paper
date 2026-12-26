package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SugarCaneBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SugarCaneBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/less_than", """
                    if (i < level.paperConfig().maxGrowthHeight.reeds) { // Paper - Configurable cactus/bamboo/reed growth height
        """);
        source.replace("before SugarCaneBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/equal_to", "after SugarCaneBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call defaultBlockState", """
                        int modifier = level.spigotConfig.caneModifier; // Spigot - SPIGOT-7159: Better modifier resolution
                        if (ageValue >= 15 || (modifier != 100 && random.nextFloat() < (modifier / (100.0f * 16)))) { // Spigot - SPIGOT-7159: Better modifier resolution
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos.above(), this.defaultBlockState()); // CraftBukkit
        """);
        source.replace("tail SugarCaneBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [5/6]", "before SugarCaneBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/plus", """
                        } else if (modifier == 100 || random.nextFloat() < (modifier / (100.0f * 16))) { // Spigot - SPIGOT-7159: Better modifier resolution
        """);
    }
}
