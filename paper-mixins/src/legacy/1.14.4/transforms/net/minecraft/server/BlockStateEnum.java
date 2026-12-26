package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockStateEnum implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BlockStateEnum/<init>(String, Class<T>, Collection<T>)/iterator", """
                Iterator<T> iterator = collection.iterator(); // Paper - decompile fix
        """);
        source.replace("BlockStateEnum/<init>(String, Class<T>, Collection<T>)/t0", """
                    T t0 = iterator.next(); // Paper - Decompile fix
        """);
        source.replace(
            //? if >= 1.14.4 {
            "before BlockStateEnum/equals(Object)", "after BlockStateEnum/equals(Object)/object",
            //?} else {
            /*"before BlockStateEnum/equals(Object)", "head BlockStateEnum/equals(Object)",
            *///?}
            """
            public boolean equals_unused(Object object) { // Paper
        """);
    }
}
