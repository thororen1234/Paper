package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Slot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head Slot/hasItem()", """
                if (getItem() != null && getItem().count == 0) {
                    set(null);
                }
        """);
    }
}
