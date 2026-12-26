package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SugarCaneBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SugarCaneBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/less_than", """
                    if (height < level.paperConfig().maxGrowthHeight.reeds) { // Paper - Configurable cactus/bamboo/reed growth height
        """);
        if (source.version().equals("26.3")) {
            source.replace("before SugarCaneBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/equal_to", "after SugarCaneBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlockAndUpdate", """
                            int modifier = level.spigotConfig.caneModifier; // Spigot - SPIGOT-7159: Better modifier resolution
                            if (age >= 15 || (modifier != 100 && random.nextFloat() < (modifier / (100.0F * 16)))) { // Spigot - SPIGOT-7159: Better modifier resolution
                                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos.above(), this.defaultBlockState(), Block.UPDATE_ALL); // CraftBukkit
            """);
        } else {
            source.replace("before SugarCaneBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/equal_to", "after SugarCaneBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlockAndUpdate", """
                            int modifier = level.paperConfig().growthModifiers.cane; // Spigot - SPIGOT-7159: Better modifier resolution
                            if (age >= 15 || (modifier != 100 && random.nextFloat() < (modifier / (100.0F * 16)))) { // Spigot - SPIGOT-7159: Better modifier resolution
                                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos.above(), this.defaultBlockState(), Block.UPDATE_ALL); // CraftBukkit
            """);
        }
        source.replace("before SugarCaneBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [6/6]", "before SugarCaneBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/plus", """
                        } else if (modifier == 100 || random.nextFloat() < (modifier / (100.0F * 16))) { // Spigot - SPIGOT-7159: Better modifier resolution
        """);
    }
}
