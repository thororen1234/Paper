package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ListTag implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ListTag/SELF_SIZE_IN_BYTES", """
            // Paper start - Optimize NBT reading/writing
            @Override
            public final void moonrise$writeWithId(final ca.spottedleaf.ioutil.stream.AbstractBufferOutputStream out, final boolean stringFallback) throws IOException {
                out.writeByte(ca.spottedleaf.moonrise.patches.nbt_rw.NBTConstants.NBT_TAG_LIST);
                this.moonrise$writeWithoutId(out, stringFallback);
            }

            @Override
            public final void moonrise$writeWithIdAndName(final ca.spottedleaf.ioutil.stream.AbstractBufferOutputStream out, final String name, final boolean stringFallback) throws IOException {
                out.writeByte(ca.spottedleaf.moonrise.patches.nbt_rw.NBTConstants.NBT_TAG_LIST);
                ca.spottedleaf.moonrise.patches.nbt_rw.FastNBTSerialiser.writeUTF(name, out, stringFallback);
                this.moonrise$writeWithoutId(out, stringFallback);
            }

            private static byte getIdToWrite(final List<Tag> list, final int size) {
                if (size == 0) {
                    return ca.spottedleaf.moonrise.patches.nbt_rw.NBTConstants.NBT_TAG_END;
                }

                final Tag first = list.get(0);
                final Class<? extends Tag> firstClass = first.getClass();
                for (int i = 1; i < size; ++i) {
                    if (list.get(i).getClass() != firstClass) {
                        // must wrap
                        return ca.spottedleaf.moonrise.patches.nbt_rw.NBTConstants.NBT_TAG_MAP;
                    }
                }

                // no wrapping needed
                return first.getId();
            }

            // note: equiv to 'new CompoundTag(Map.of("", tag)).write(...)'
            private static void writeWrapped(final Tag tag, final ca.spottedleaf.ioutil.stream.AbstractBufferOutputStream out, final boolean stringFallback) throws IOException {
                ca.spottedleaf.moonrise.patches.nbt_rw.FastNBTSerialiser.writeNamedTag(tag, "", out, stringFallback);

                out.writeByte(ca.spottedleaf.moonrise.patches.nbt_rw.NBTConstants.NBT_TAG_END);
            }

            @Override
            public final void moonrise$writeWithoutId(final ca.spottedleaf.ioutil.stream.AbstractBufferOutputStream out, final boolean stringFallback) throws IOException {
                final List<Tag> tags = this.list;
                final int size = tags.size();

                final byte typeToWrite = getIdToWrite(tags, size);

                out.writeByte(typeToWrite);
                out.writeInt(size);

                if (typeToWrite == ca.spottedleaf.moonrise.patches.nbt_rw.NBTConstants.NBT_TAG_MAP) {
                    // must potentially wrap
                    for (int i = 0; i < size; ++i) {
                        final Tag tag = tags.get(i);
                        if (!(tag instanceof CompoundTag compoundTag) || isWrapper(compoundTag)) {
                            writeWrapped(tag, out, stringFallback);
                        } else {
                            compoundTag.moonrise$writeWithoutId(out, stringFallback);
                        }
                    }
                } else {
                    for (int i = 0; i < size; ++i) {
                        tags.get(i).moonrise$writeWithoutId(out, stringFallback);
                    }
                }
            }
            // Paper end - Optimize NBT reading/writing

            public static final int SELF_SIZE_IN_BYTES = 36; // Paper - Optimize NBT reading/writing
        """);
    }
}
