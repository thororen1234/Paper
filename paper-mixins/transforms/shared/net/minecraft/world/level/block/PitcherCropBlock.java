package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PitcherCropBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PitcherCropBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call get", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        if (source.version().equals("26.3")) {
            source.replace("PitcherCropBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call nextInt", """
                    boolean shouldProgressGrowth = random.nextFloat() < (level.spigotConfig.pitcherPlantModifier / (100.0F * (Math.floor(25.0F / growthSpeed) + 1))); // Paper - Fix Spigot growth modifiers
            """);
        } else {
            source.replace("PitcherCropBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call nextInt", """
                    boolean shouldProgressGrowth = random.nextFloat() < (level.paperConfig().growthModifiers.pitcherPlant / (100.0F * (Math.floor(25.0F / growthSpeed) + 1))); // Paper - Fix Spigot growth modifiers
            """);
        }
        source.replace("PitcherCropBlock/grow(ServerLevel, BlockState, BlockPos, int)/call setBlock", """
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, lowerPos, newLowerState, Block.UPDATE_CLIENTS)) return; // Paper
        """);
    }
}
