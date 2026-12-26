package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NBTTagCompound implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access LogManager", """
        import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap; // Paper
        """);
        source.replace("NBTTagCompound/anonymous/b(DataInput, int, NBTReadLimiter)/hashmap", """
                        Object2ObjectOpenHashMap<String, NBTBase> hashmap = new Object2ObjectOpenHashMap<>(8, 0.8f); // Paper - reduce memory footprint of NBTTagCompound
        """);
        source.replace("after NBTTagCompound/b", "after NBTTagCompound/map", """
            public final Map<String, NBTBase> map; // Paper
        """);
        source.replace("head NBTTagCompound/<init>()", "tail NBTTagCompound/<init>()", """
                this(new Object2ObjectOpenHashMap<>(8, 0.8f)); // Paper - reduce memory footprint of NBTTagCompound
        """);
        source.insert("before NBTTagCompound/a(String, UUID)", """
            public void setUUID(String prefix, UUID uuid) { a(prefix, uuid); } // Paper - OBFHELPER
        """);
        source.insert("head NBTTagCompound/a(String, UUID)", """
                // Paper start - support old format
                if (this.hasKeyOfType(s + "Most", 99) && this.hasKeyOfType(s + "Least", 99)) {
                    this.map.remove(s + "Most");
                    this.map.remove(s + "Least");
                }
                // Paper end
        """);
        source.insert("before NBTTagCompound/a(String)", """

            /**
             * You must use {@link #hasUUID(String)} before or else it <b>will</b> throw an NPE.
             */
            public UUID getUUID(String prefix) { return a(prefix); } // Paper - OBFHELPER
        """);
        source.insert("head NBTTagCompound/a(String)", """
                // Paper start - support old format
                if (!hasKeyOfType(s, 11) && this.hasKeyOfType(s + "Most", 99) && this.hasKeyOfType(s + "Least", 99)) {
                    return new UUID(this.getLong(s + "Most"), this.getLong(s + "Least"));
                }
                // Paper end
        """);
        source.insert("before NBTTagCompound/b(String)", """
            public final boolean hasUUID(String s) { return this.b(s); } // Paper - OBFHELPER
        """);
        source.insert("head NBTTagCompound/b(String)", """
                // Paper start - support old format
                if (this.hasKeyOfType(s + "Most", 99) && this.hasKeyOfType(s + "Least", 99)) {
                    return true;
                }
                // Paper end
        """);
        source.replace("head NBTTagCompound/clone()/block", "after NBTTagCompound/clone()/map", """
                // Paper start - reduce memory footprint of NBTTagCompound
                Object2ObjectOpenHashMap<String, NBTBase> ret = new Object2ObjectOpenHashMap<>(this.map.size(), 0.8f);
        """);
        source.replace("before NBTTagCompound/clone()/return", "tail NBTTagCompound/clone()", """
                Iterator<Map.Entry<String, NBTBase>> iterator = (this.map instanceof Object2ObjectOpenHashMap) ? ((Object2ObjectOpenHashMap)this.map).object2ObjectEntrySet().fastIterator() : this.map.entrySet().iterator();
                while (iterator.hasNext()) {
                    Map.Entry<String, NBTBase> entry = iterator.next();
                    ret.put(entry.getKey(), entry.getValue().clone());
                }

                return new NBTTagCompound(ret);
                // Paper end - reduce memory footprint of NBTTagCompound
        """);
    }
}
