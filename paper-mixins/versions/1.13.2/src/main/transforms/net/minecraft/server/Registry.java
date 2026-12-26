package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Registry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("tail Registry", "head Registry", """
        import java.util.Iterator;
        public interface Registry<T> extends Iterable<T> { // Paper - decompile fix

            @Override
            Iterator<T> iterator(); // Paper - decompile fix
        }
        """);
    }
}
