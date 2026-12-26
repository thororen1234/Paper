package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PitcherCropBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PitcherCropBlock/entityInside(BlockState, Level, BlockPos, Entity)/if", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.replace("PitcherCropBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/flag", """
                boolean flag = random.nextFloat() < (level.spigotConfig.pitcherPlantModifier / (100.0F * (Math.floor(25.0F / growthSpeed) + 1))); // Paper - Fix Spigot growth modifiers
        """);
        source.replace("after PitcherCropBlock/grow(ServerLevel, BlockState, BlockPos, int)/blockState", "before PitcherCropBlock/grow(ServerLevel, BlockState, BlockPos, int)/use isDouble", """
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, blockState, 2)) return; // Paper
        """);
    }
}
