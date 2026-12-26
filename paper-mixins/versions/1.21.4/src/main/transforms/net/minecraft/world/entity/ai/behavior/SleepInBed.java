package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SleepInBed implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SleepInBed/checkExtraStartConditions(ServerLevel, LivingEntity)/blockState", """
                        BlockState blockState = level.getBlockStateIfLoaded(globalPos.pos()); // Paper - Prevent sync chunk loads when villagers try to find beds
                        if (blockState == null) { return false; } // Paper - Prevent sync chunk loads when villagers try to find beds
        """);
    }
}
