package io.papermc.paper.transforms.net.minecraft.commands.arguments.selector;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SelectorPattern implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SelectorPattern/parse(String)/plus", """
                    return DataResult.error(() -> "Invalid selector component"); // Paper - limit selector error message
        """);
    }
}
