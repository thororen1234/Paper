package io.papermc.paper.transforms.net.minecraft.network.chat.contents;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ObjectContents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ObjectContents/resolve(ResolutionContext, int)/call resolve", """
                Optional<MutableComponent> fallback = ComponentUtils.resolveSeparator(context, this.fallback, recursionDepth); // Paper - validate separator
        """);
    }
}
