package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Tag implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("tail Tag/copy()", "head Tag/copy()", """
            public Tag copy(); // Paper - decompile fix
        """);
    }
}
