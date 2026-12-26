package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CompoundTag implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CompoundTag/anonymous/load(DataInput, int, NbtAccounter)/map", """
                        it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<String, Tag> map = new it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<>(8, 0.8f); // Paper - reduce memory footprint of NBTTagCompound
        """);
        source.replace("after CompoundTag/TYPE", "after CompoundTag/tags", """
            public final Map<String, Tag> tags; // Paper
        """);
        source.replace("head CompoundTag/<init>()", "tail CompoundTag/<init>()", """
                this(new it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<>(8, 0.8f)); // Paper - reduce memory footprint of NBTTagCompound
        """);
        source.insert("head CompoundTag/putUUID(String, UUID)", """
                // Paper start - support old format
                if (this.contains(key + "Most", 99) && this.contains(key + "Least", 99)) {
                    this.tags.remove(key + "Most");
                    this.tags.remove(key + "Least");
                }
                // Paper end
        """);
        source.insert("before CompoundTag/getUUID(String)", """

            /**
             * You must use {@link #hasUUID(String)} before or else it <b>will</b> throw an NPE.
             */
        """);
        source.insert("head CompoundTag/getUUID(String)", """
                // Paper start - support old format
                if (!contains(key, 11) && this.contains(key + "Most", 99) && this.contains(key + "Least", 99)) {
                    return new UUID(this.getLong(key + "Most"), this.getLong(key + "Least"));
                }
                // Paper end
        """);
        source.insert("head CompoundTag/hasUUID(String)", """
                // Paper start - support old format
                if (this.contains(key + "Most", 99) && this.contains(key + "Least", 99)) {
                    return true;
                }
                // Paper end
        """);
        source.replace("head CompoundTag/copy()/block", "tail CompoundTag/copy()", """
                // Paper start - reduce memory footprint of NBTTagCompound
                it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<String, Tag> ret = new it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<>(this.tags.size(), 0.8f);
                java.util.Iterator<java.util.Map.Entry<String, Tag>> iterator = (this.tags instanceof it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap) ? ((it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap)this.tags).object2ObjectEntrySet().fastIterator() : this.tags.entrySet().iterator();
                while (iterator.hasNext()) {
                    Map.Entry<String, Tag> entry = iterator.next();
                    ret.put(entry.getKey(), entry.getValue().copy());
                }

                return new CompoundTag(ret);
                // Paper end - reduce memory footprint of NBTTagCompound
        """);
    }
}
