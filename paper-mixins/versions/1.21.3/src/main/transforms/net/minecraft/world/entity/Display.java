package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Display implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Display/TextDisplay/readAdditionalSaveData(CompoundTag)/use Util", """
                        .result() // Paper - Hide text display error on spawn
        """);
    }
}
