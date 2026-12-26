package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NBTTagCompound implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("NBTTagCompound/anonymous/b(DataInput, int, NBTReadLimiter)/hashmap", """
                        it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<String, NBTBase> hashmap = new it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<>(8, 0.8f); // Paper - reduce memory footprint of NBTTagCompound
        """);
        source.replace("after NBTTagCompound/a", "after NBTTagCompound/map", """
            public final Map<String, NBTBase> map; // Paper
        """);
        source.replace("head NBTTagCompound/<init>()", "tail NBTTagCompound/<init>()", """
                this(new it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<>(8, 0.8f)); // Paper - reduce memory footprint of NBTTagCompound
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
        source.replace("head NBTTagCompound/clone()/block", "after NBTTagCompound/clone()/map", """
                // Paper start - reduce memory footprint of NBTTagCompound
                it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<String, NBTBase> ret = new it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<>(this.map.size(), 0.8f);
        """);
        source.replace("before NBTTagCompound/clone()/return", "tail NBTTagCompound/clone()", """
                Iterator<Map.Entry<String, NBTBase>> iterator = (this.map instanceof it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap) ? ((it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap)this.map).object2ObjectEntrySet().fastIterator() : this.map.entrySet().iterator();
                while (iterator.hasNext()) {
                    Map.Entry<String, NBTBase> entry = iterator.next();
                    ret.put(entry.getKey(), entry.getValue().clone());
                }

                return new NBTTagCompound(ret);
                // Paper end - reduce memory footprint of NBTTagCompound
        """);
    }
}
