package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockStateInteger implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockStateInteger/a", """
            // CraftBukkit start
            public final int min;
            public final int max;
        """);
        source.insert("after BlockStateInteger/<init>(String, int, int)/call super", """
                this.min = i;
                this.max = j;
                // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.14.4 {
            "before BlockStateInteger/equals(Object)", "after BlockStateInteger/equals(Object)/object",
            //?} else {
            /*"before BlockStateInteger/equals(Object)", "head BlockStateInteger/equals(Object)",
            *///?}
            """
            public boolean equals_unused(Object object) { // Paper
        """);
    }
}
