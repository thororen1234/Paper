package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CactusBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CactusBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/less_than", """
                    if (i < level.paperConfig().maxGrowthHeight.cactus) { // Paper - Configurable cactus/bamboo/reed growth height
        """);
        source.replace("before CactusBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/equal_to", "after CactusBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call defaultBlockState", """

                        int modifier = level.spigotConfig.cactusModifier; // Spigot - SPIGOT-7159: Better modifier resolution
                        if (ageValue >= 15 || (modifier != 100 && random.nextFloat() < (modifier / (100.0f * 16)))) { // Spigot - SPIGOT-7159: Better modifier
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, blockPos, this.defaultBlockState()); // CraftBukkit
        """);
        source.replace("after CactusBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/null_literal", "before CactusBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/plus", """
                        } else if (modifier == 100 || random.nextFloat() < (modifier / (100.0f * 16))) { // Spigot - SPIGOT-7159: Better modifier resolution
        """);
        source.replace("head CactusBlock/entityInside(BlockState, Level, BlockPos, Entity)/block", "tail CactusBlock/entityInside(BlockState, Level, BlockPos, Entity)", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
                entity.hurt(level.damageSources().cactus().directBlock(level, pos), 1.0F); // CraftBukkit
        """);
    }
}
