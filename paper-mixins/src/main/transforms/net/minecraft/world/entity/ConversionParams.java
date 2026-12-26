package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ConversionParams implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ConversionParams/AfterConversion", """

            // Paper start - entity zap event - allow conversion to be cancelled during finalization
            @FunctionalInterface
            public interface CancellingAfterConversion<T extends Mob> {
                boolean finalizeConversionOrCancel(final T convertedEntity);
            }
            // Paper start - entity zap event - allow conversion to be cancelled during finalization
        """);
    }
}
