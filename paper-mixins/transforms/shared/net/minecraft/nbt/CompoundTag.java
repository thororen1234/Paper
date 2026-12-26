package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CompoundTag implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CompoundTag/SELF_SIZE_IN_BYTES", """
            // Paper start - Optimize NBT reading/writing
            @Override
            public final void moonrise$writeWithId(final ca.spottedleaf.ioutil.stream.AbstractBufferOutputStream out, final boolean stringFallback) throws IOException {
                out.writeByte(ca.spottedleaf.moonrise.patches.nbt_rw.NBTConstants.NBT_TAG_MAP);
                this.moonrise$writeWithoutId(out, stringFallback);
            }

            @Override
            public final void moonrise$writeWithIdAndName(final ca.spottedleaf.ioutil.stream.AbstractBufferOutputStream out, final String name, final boolean stringFallback) throws IOException {
                out.writeByte(ca.spottedleaf.moonrise.patches.nbt_rw.NBTConstants.NBT_TAG_MAP);
                ca.spottedleaf.moonrise.patches.nbt_rw.FastNBTSerialiser.writeUTF(name, out, stringFallback);
                this.moonrise$writeWithoutId(out, stringFallback);
            }

            // note: on change, check ListTag#writeWrapped
            @Override
            public final void moonrise$writeWithoutId(final ca.spottedleaf.ioutil.stream.AbstractBufferOutputStream out, final boolean stringFallback) throws IOException {
                if (!this.tags.isEmpty()) {
                    for (final Map.Entry<String, Tag> entry : this.tags.entrySet()) {
                        ca.spottedleaf.moonrise.patches.nbt_rw.FastNBTSerialiser.writeNamedTag(entry.getValue(), entry.getKey(), out, stringFallback);
                    }
                }

                out.writeByte(ca.spottedleaf.moonrise.patches.nbt_rw.NBTConstants.NBT_TAG_END);
            }
            // Paper end - Optimize NBT reading/writing

            public static final int SELF_SIZE_IN_BYTES = 48; // Paper - Optimize NBT reading/writing
        """);
        if (source.version().equals("26.3")) {
            source.replace("CompoundTag/anonymous/loadCompound(DataInput, NbtAccounter)/call newHashMap", """
                        it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<String, Tag> values = new it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<>(8, 0.8f); // Paper - Reduce memory footprint of CompoundTag
            """);
        } else {
            source.replace("CompoundTag/anonymous/loadCompound(DataInput, NbtAccounter)/values", """
                        it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<String, Tag> values = new it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<>(8, 0.8f); // Paper - Reduce memory footprint of CompoundTag
            """);
        }
        source.replace("CompoundTag/<init>(Map<String, Tag>)/tags", "    public CompoundTag(final Map<String, Tag> tags) { // Paper - Optimize NBT reading/writing\n");
        source.replace("CompoundTag/<init>()/call this", """
                this(new it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<>(8, 0.8f)); // Paper - Reduce memory footprint of CompoundTag
        """);
        source.replace("before CompoundTag/copy()/newTags", "after CompoundTag/copy()/new CompoundTag", """
                // Paper start - Reduce memory footprint of CompoundTag
                it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<String, Tag> ret = new it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<>(this.tags.size(), 0.8f);
                java.util.Iterator<java.util.Map.Entry<String, Tag>> iterator = (this.tags instanceof it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap) ? ((it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap)this.tags).object2ObjectEntrySet().fastIterator() : this.tags.entrySet().iterator();
                while (iterator.hasNext()) {
                    Map.Entry<String, Tag> entry = iterator.next();
                    ret.put(entry.getKey(), entry.getValue().copy());
                }

                return new CompoundTag(ret);
                // Paper end - Reduce memory footprint of CompoundTag
        """);
        source.replace("CompoundTag/read(String, Codec<T>)/name", """
            public <T> Optional<T> read(final String name, final Codec<T> codec) { // Paper - option to read via codec without logging errors - diff on change
        """);
        source.replace("CompoundTag/read(String, Codec<T>, DynamicOps<Tag>)/ops", """
            public <T> Optional<T> read(final String name, final Codec<T> codec, final DynamicOps<Tag> ops) { // Paper - option to read via codec without logging errors - diff on change
        """);
        source.replace("CompoundTag/read(MapCodec<T>)/codec", """
            public <T> Optional<T> read(final MapCodec<T> codec) { // Paper - option to read via codec without logging errors - diff on change
        """);
        source.replace("CompoundTag/read(MapCodec<T>, DynamicOps<Tag>)/ops", """
            public <T> Optional<T> read(final MapCodec<T> codec, final DynamicOps<Tag> ops) { // Paper - option to read via codec without logging errors - diff on change
        """);
        source.insert("after CompoundTag/read(MapCodec<T>, DynamicOps<Tag>)", """

            // Paper start - option to read via codec without logging errors
            // The below methods are 1 to 1 copies of the above-defined read methods without the logging part.
            // Copying was chosen over overloading the read methods as a boolean parameter to mark a method as quiet
            // is not intuitive and would require even more overloads.
            // Not a lot of diff in these methods is expected
            public <T> Optional<T> readQuiet(String name, Codec<T> codec) {
                return this.readQuiet(name, codec, NbtOps.INSTANCE);
            }

            public <T> Optional<T> readQuiet(String name, Codec<T> codec, DynamicOps<Tag> ops) {
                Tag tag = this.get(name);
                return tag == null
                    ? Optional.empty()
                    : codec.parse(ops, tag).resultOrPartial();
            }

            public <T> Optional<T> readQuiet(MapCodec<T> codec) {
                return this.readQuiet(codec, NbtOps.INSTANCE);
            }

            public <T> Optional<T> readQuiet(MapCodec<T> codec, DynamicOps<Tag> ops) {
                return codec.decode(ops, ops.getMap(this).getOrThrow()).resultOrPartial();
            }
            // Paper end - option to read via codec without logging errors
        """);
    }
}
