package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NBTTagList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.15.2 {
        source.replace("after NBTTagList/a", "after NBTTagList/b", """
            private static final ByteSet b = new ByteOpenHashSet(Arrays.asList((byte) 1, (byte) 2, (byte) 3, (byte) 4, (byte) 5, (byte) 6)); // Paper - decompiler fix
        """);
        //?} else {
        /*source.replace("NBTTagList/list", """
            List<NBTBase> list = Lists.newArrayList(); // Paper - private -> package
        """);
        *///?}
        source.insert("before NBTTagList/h(int)", """
            public final double getDoubleAt(int i) { return this.h(i); } // Paper - OBFHELPER
        """);
    }
}
