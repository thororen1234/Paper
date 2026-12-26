package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ListTag implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Lists", """
        import it.unimi.dsi.fastutil.bytes.ByteOpenHashSet;
        import it.unimi.dsi.fastutil.bytes.ByteSet;
        """);
        source.insert("before access List", """
        import java.util.Arrays;
        """);
        source.insert("after ListTag/TYPE", """
            private static final ByteSet INLINE_ELEMENT_TYPES = new ByteOpenHashSet(Arrays.asList((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6)); // Paper - decompiler fix // todo: what is this
        """);
    }
}
