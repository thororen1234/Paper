package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NBTTagCompound implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after NBTTagCompound/g", "after NBTTagCompound/map", """
            public final Map<String, NBTBase> map = Maps.newHashMap(); // Paper
        """);
        source.insert("before NBTTagCompound/a(String, UUID)", """
            public void setUUID(String prefix, UUID uuid) { a(prefix, uuid); } // Paper - OBFHELPER
        """);
        source.insert("before NBTTagCompound/a(String)", """

            @Nullable public UUID getUUID(String prefix) { return a(prefix); } // Paper - OBFHELPER
            @Nullable
        """);
        source.replace("before NBTTagCompound/b(String)", "head NBTTagCompound/b(String)", """
            public final boolean hasUUID(String s) { return this.b(s); } public boolean b(String s) { // Paper - OBFHELPER
        """);
    }
}
