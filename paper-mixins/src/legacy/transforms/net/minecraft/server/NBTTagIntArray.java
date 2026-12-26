package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NBTTagIntArray implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after NBTTagIntArray/load(DataInput, int, NBTReadLimiter)/j",
        //? if >= 1.13.2 {
            """
                com.google.common.base.Preconditions.checkArgument( j < 1 << 24);
        """);
        //?} else {
        /*    """
               com.google.common.base.Preconditions.checkArgument( j < 1 << 24);
        """);
        *///?}
    }
}
