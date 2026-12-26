package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockStateEnum implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockStateEnum/<init>(String, Class<T>, Collection<T>)", """
            // Paper start - BlockStateEnum is a singleton, so we can use our own hashCode
            private static int hashId = 0;
            private int hashCode;
            // Paper end

        """);
        source.replace("BlockStateEnum/<init>(String, Class<T>, Collection<T>)/call put", """
                    this.b.put(s1, (T) oenum);
        """);
        source.insert("tail BlockStateEnum/<init>(String, Class<T>, Collection<T>)", """
                this.hashCode = hashId++; // Paper
        """);
        source.insert("before BlockStateEnum/equals(Object)", """
            @Override // Paper - override equals as BlockStateEnum is a singleton
        """);
        source.replace("head BlockStateEnum/equals(Object)", "tail BlockStateEnum/equals(Object)", """
               return this == object;
        """);
        source.insert("before BlockStateEnum/hashCode()",
        //? if >= 1.12.2 {
            """
            @Override // Paper - override equals as BlockStateEnum is a singleton
        """);
        //?} else {
        /*    """
            @Override // Paper - override hashCode as BlockStateEnum is a singleton
        """);
        *///?}
        source.replace("head BlockStateEnum/hashCode()", "tail BlockStateEnum/hashCode()", """
                return hashCode;
        """);
    }
}
