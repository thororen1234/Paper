package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NBTBase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("tail NBTBase/clone()", "head NBTBase/clone()", """
            public NBTBase clone(); // Paper - decompile fix
        """);
        source.insert("before NBTBase/l()", """
            default IChatBaseComponent getNbtPrettyComponent() { return this.l(); } // Paper - OBFHELPER
        """);
    }
}
