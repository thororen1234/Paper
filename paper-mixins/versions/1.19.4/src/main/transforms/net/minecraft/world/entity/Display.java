package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Display implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Display/TextDisplay/readAdditionalSaveData(CompoundTag)/optional", """
                    Optional<Display.TextDisplay.Align> optional = Display.TextDisplay.Align.CODEC.decode(NbtOps.INSTANCE, nbt.get("alignment")).result().map(Pair::getFirst); // Paper
        """);
    }
}
