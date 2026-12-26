package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NBTTagList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after NBTTagList/b", "after NBTTagList/list", """
            public List<NBTBase> list = Lists.newArrayList(); // Paper
            // Paper start
            public void sort(java.util.Comparator<? extends NBTBase> comparator) {
                //noinspection unchecked
                java.util.Collections.sort(list, (java.util.Comparator<NBTBase>) comparator);
            }
            // Paper end
        """);
        source.insert("before NBTTagList/f(int)", """
            public final double getDoubleAt(int i) { return this.f(i); } // Paper - OBFHELPER
        """);
    }
}
