package io.papermc.paper.transforms.net.minecraft.util.datafix;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataFixTypes implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DataFixTypes/LEVEL", "    NONE(null), // Paper - add no-op fix for custom types until we actually need fixers for them\n");
        source.insert("before DataFixTypes/update(DataFixer, Dynamic<T>, int, int)/call update", """
                if (this.type == null) return input; // Paper - add no-op fix for custom types until we actually need fixers for them
        """);
    }
}
