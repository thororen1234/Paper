package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NBTTagCompound implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.12.2 {
            "after NBTTagCompound/c", "after NBTTagCompound/map",
            //?} else if >= 1.11.2 {
            /*"after NBTTagCompound/b", "after NBTTagCompound/map",
            *///?} else {
            /*"NBTTagCompound/map",
            *///?}
            """
            public final Map<String, NBTBase> map = Maps.newHashMap(); // Paper
        """);
        source.insert("before NBTTagCompound/a(String, UUID)", """
            public void setUUID(String prefix, UUID uuid) { a(prefix, uuid); } // Paper - OBFHELPER
        """);
        source.insert("before NBTTagCompound/a(String)", """
            public UUID getUUID(String prefix) { return a(prefix); } // Paper - OBFHELPER
        """);
        //? if >= 1.11.2 {
        source.replace("before NBTTagCompound/b(String)", "head NBTTagCompound/b(String)", """
            public boolean hasUUID(String s) { return b(s); } public boolean b(String s) { // Paper - OBFHELPER
        """);
        //?}
    }
}
