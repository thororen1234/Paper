package io.papermc.paper.transforms.net.minecraft.network.chat.contents;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SelectorContents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SelectorContents/resolve(ResolutionContext, int)/call resolve", """
                Optional<? extends Component> resolvedSeparator = ComponentUtils.resolveSeparator(context, this.separator, recursionDepth); // Paper - validate separator
        """);
    }
}
