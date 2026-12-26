package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NBTTagList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("NBTTagList/list", """
            List<NBTBase> list = Lists.newArrayList(); // Paper - private -> package
        """);
        source.insert("before NBTTagList/h(int)", """
            public final double getDoubleAt(int i) { return this.h(i); } // Paper - OBFHELPER
        """);
    }
}
