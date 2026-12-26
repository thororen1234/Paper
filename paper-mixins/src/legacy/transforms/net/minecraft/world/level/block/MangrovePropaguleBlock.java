package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MangrovePropaguleBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MangrovePropaguleBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/equal_to",
        //? if >= 1.20.4 {
            """
                    if (random.nextFloat() < (world.spigotConfig.saplingModifier / (100.0F * 7))) { // Paper - Fix Spigot growth modifiers
        """);
        //?} else {
        /*    """
                    if (random.nextFloat() < (world.spigotConfig.saplingModifier / (100.0F * 7))) { // Paper
        """);
        *///?}
    }
}
