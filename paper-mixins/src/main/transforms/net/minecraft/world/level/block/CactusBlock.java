package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CactusBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CactusBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/prefix_increment", """
                        if (++height == level.paperConfig().maxGrowthHeight.cactus && age == 15) { // Paper - Configurable cactus/bamboo/reed growth height
        """);
        source.replace("CactusBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/double_literal", """
                        double chanceToGrowFlower = height >= level.paperConfig().maxGrowthHeight.cactus ? 0.25 : 0.1; // Paper - Configurable cactus/bamboo/reed growth height
        """);
        source.replace("CactusBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/use Blocks", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, above, Blocks.CACTUS_FLOWER.defaultBlockState(), Block.UPDATE_ALL); // Paper - block grow event
        """);
        source.replace("before CactusBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/equal_to [3/3]", "before CactusBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/aboveBlock", """
                    } else if (age == 15 && height < level.paperConfig().maxGrowthHeight.cactus) { // Paper - Configurable cactus/bamboo/reed growth height
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, above, this.defaultBlockState(), Block.UPDATE_ALL)) return; // Paper - block grow event
        """);
        source.replace("CactusBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call hurt", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
                entity.hurt(level.damageSources().cactus().eventBlockDamager(level, pos), 1.0F); // CraftBukkit
        """);
    }
}
