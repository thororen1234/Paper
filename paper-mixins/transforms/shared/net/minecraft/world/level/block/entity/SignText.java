package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SignText implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SignText/Mutable/setTextGlowing(boolean)", """

                // Paper start - expose lines
                public Component getLine(final int index, final boolean shouldFilter) {
                    return (shouldFilter ? this.filteredMessages : this.messages)[index];
                }
                // Paper end - expose lines
        """);
    }
}
