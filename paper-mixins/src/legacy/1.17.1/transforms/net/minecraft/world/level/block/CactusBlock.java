package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CactusBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.19.4 {
        source.replace("before CactusBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/if [2/4]", "before CactusBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/j", """
                    if (i < world.paperConfig().maxGrowthHeight.cactus) { // Paper - Configurable growth height
        """);
        //?} else {
        /*source.replace("before CactusBlock/randomTick(BlockState, ServerLevel, BlockPos, Random)/less_than", "before CactusBlock/randomTick(BlockState, ServerLevel, BlockPos, Random)/j", """
                    if (i < world.paperConfig.cactusMaxHeight) { // Paper - Configurable growth height
        """);
        *///?}
        source.insert("after CactusBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper
        """);
    }
}
