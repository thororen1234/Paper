package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PitcherCropBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PitcherCropBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.replace("after PitcherCropBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/f", "after PitcherCropBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/bl", """
                boolean bl = random.nextFloat() < (world.spigotConfig.pitcherPlantModifier / (100.0F * (Math.floor(25.0F / f) + 1))); // Paper - Fix Spigot growth modifiers
        """);
        source.replace("after PitcherCropBlock/grow(ServerLevel, BlockState, BlockPos, int)/blockState", "before PitcherCropBlock/grow(ServerLevel, BlockState, BlockPos, int)/call isDouble", """
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(world, pos, blockState, 2)) return; // Paper
        """);
    }
}
