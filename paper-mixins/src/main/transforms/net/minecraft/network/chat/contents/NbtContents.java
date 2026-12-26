package io.papermc.paper.transforms.net.minecraft.network.chat.contents;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NbtContents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("NbtContents/resolve(ResolutionContext, int)/access separator", """
                        ComponentUtils.resolveSeparator(context, this.separator, recursionDepth), ComponentUtils.DEFAULT_NO_STYLE_SEPARATOR // Paper - validate separator
        """);
    }
}
