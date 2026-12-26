package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Display implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.4 {
            "before Display/readAdditionalSaveData(CompoundTag)/use Util [1/3]", "before Display/readAdditionalSaveData(CompoundTag)/call setTransformation",
            //?} else if >= 1.21.3 {
            /*"Display/TextDisplay/readAdditionalSaveData(CompoundTag)/use Util",
            *///?} else {
            /*"after Display/TextDisplay/readAdditionalSaveData(CompoundTag)/call decode", "after Display/TextDisplay/readAdditionalSaveData(CompoundTag)/call prefix",
            *///?}
            """
                        .result() // Paper - Hide text display error on spawn
        """);
    }
}
