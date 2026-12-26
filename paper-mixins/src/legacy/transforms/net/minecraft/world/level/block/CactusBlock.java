package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CactusBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CactusBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/if [2/4]", "before CactusBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/j", """
                    if (i < world.paperConfig().maxGrowthHeight.cactus) { // Paper - Configurable cactus/bamboo/reed growth height
        """);
        source.insert(
            //? if >= 1.21.3 {
            "head CactusBlock/entityInside(BlockState, Level, BlockPos, Entity)/block",
            //?} else {
            /*"after CactusBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos",
            *///?}
            """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
    }
}
