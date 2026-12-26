package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Display implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Display/readAdditionalSaveData(CompoundTag)/use Util [1/3]", "before Display/readAdditionalSaveData(CompoundTag)/call setTransformation", """
                        .result() // Paper - Hide text display error on spawn
        """);
    }
}
