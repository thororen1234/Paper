package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MangrovePropaguleBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("MangrovePropaguleBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call nextInt", """
                        if (random.nextFloat() < (level.spigotConfig.saplingModifier / (100.0F * 7))) { // Paper - Fix Spigot growth modifiers
            """);
        } else {
            source.replace("MangrovePropaguleBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call nextInt", """
                        if (random.nextFloat() < (level.paperConfig().growthModifiers.sapling / (100.0F * 7))) { // Paper - Fix Spigot growth modifiers
            """);
        }
    }
}
