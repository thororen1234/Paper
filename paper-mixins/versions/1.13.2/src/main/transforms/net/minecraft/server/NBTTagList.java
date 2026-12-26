package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NBTTagList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after NBTTagList/f", "after NBTTagList/list", """
            public List<NBTBase> list = Lists.newArrayList(); // Paper
        """);
        source.insert("before NBTTagList/k(int)", """
            public final double getDoubleAt(int i) { return this.k(i); } // Paper - OBFHELPER
        """);
    }
}
