package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Registry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("tail Registry", "head Registry", """
        public interface Registry<T> extends Iterable<T> {} // Paper - decompile fix
        """);
    }
}
