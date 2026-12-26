package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NBTTagList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after NBTTagList/b", "after NBTTagList/list", """
            public List<NBTBase> list = Lists.newArrayList(); // Paper
        """);
    }
}
