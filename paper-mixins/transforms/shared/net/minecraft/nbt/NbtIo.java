package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NbtIo implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after import org.jspecify.annotations.Nullable", """
        // Paper start - Optimize NBT reading/writing
        import ca.spottedleaf.ioutil.stream.AbstractBufferOutputStream;
        import ca.spottedleaf.ioutil.stream.wrapped.BufferedBufferOutputStream;
        import ca.spottedleaf.moonrise.patches.nbt_rw.CopyingOutputStream;
        import ca.spottedleaf.moonrise.patches.nbt_rw.FastNBTParser;
        import ca.spottedleaf.moonrise.patches.nbt_rw.FastNBTSerialiser;
        import ca.spottedleaf.moonrise.patches.nbt_rw.NBTConstants;
        // Paper end - Optimize NBT reading/writing
        """);
        source.replace("before NbtIo/readCompressed(InputStream, NbtAccounter)/call createDecompressorStream", "after NbtIo/readCompressed(InputStream, NbtAccounter)/call read", """
                // Paper start - Optimize NBT reading/writing
                try (GZIPInputStream stream = new GZIPInputStream(in)) {
                    return FastNBTParser.nbtIoReadStream(stream, accounter);
        """);
        source.insert("after NbtIo/readCompressed(InputStream, NbtAccounter)/try", "        // Paper end - Optimize NBT reading/writing\n");
        source.replace("before NbtIo/writeCompressed(CompoundTag, OutputStream)/call createCompressorStream", "after NbtIo/writeCompressed(CompoundTag, OutputStream)/call write", """
                // Paper start - Optimize NBT reading/writing
                try (GZIPOutputStream stream = new GZIPOutputStream(out)) {
                    writeTag(tag, stream, "", true);
        """);
        source.insert("after NbtIo/writeCompressed(CompoundTag, OutputStream)/try", "        // Paper end - Optimize NBT reading/writing\n");
        source.replace("NbtIo/read(DataInput, NbtAccounter)/input", """
            // Spigot start
            public static CompoundTag read(DataInput input, final NbtAccounter accounter) throws IOException {
                if (input instanceof io.netty.buffer.ByteBufInputStream byteBufInputStream) {
                    input = new DataInputStream(new org.spigotmc.LimitStream(byteBufInputStream, accounter));
                }
            // Spigot end
        """);
        source.replace("before NbtIo/writeAnyTag(Tag, DataOutput)", "after NbtIo/writeAnyTag(Tag, DataOutput)/not_equal_to", """
            // Paper start - Optimize NBT reading/writing
            private static void writeTagV(final Tag tag, final DataOutput output, final String name) throws IOException {
                final byte id = tag.getId();
                output.writeByte(id);
                if (id != NBTConstants.NBT_TAG_END) {
                    if (name != null) {
                        output.writeUTF(name);
                    }
        """);
        source.replace("before NbtIo/writeUnnamedTag(Tag, DataOutput)", "after NbtIo/writeUnnamedTag(Tag, DataOutput)/call write", """
            private static void writeTag(final Tag tag, final DataOutput output, final String name) throws IOException {
                final boolean stringFallback;
                final OutputStream stream;
                if (output instanceof NbtIo.StringFallbackDataOutput fallback) {
                    stringFallback = true;
                    stream = fallback.parent instanceof OutputStream s ? s : null;
                } else {
                    stringFallback = false;
                    stream = output instanceof OutputStream s ? s : null;
                }
                if (stream == null) {
                    // fallback to vanilla
                    writeTagV(tag, output, name);
                    return;
                }
                writeTag(tag, stream, name, stringFallback);
            }

            private static void writeTag(final Tag tag, final OutputStream stream, final String name, final boolean stringFallback) throws IOException {
                final AbstractBufferOutputStream toFlush;
                final boolean writeBuffer;
                final CopyingOutputStream copy;

                if (stream instanceof AbstractBufferOutputStream out) {
                    if (NBTConstants.DEBUG_READ_WRITE) {
                        // note: no recursion, so we do not need to handle possible buffer re-use
                        toFlush = new BufferedBufferOutputStream(NBTConstants.BUFFER.get(), copy = new CopyingOutputStream(stream));
                    } else {
                        toFlush = out;
                    }

                    writeBuffer = false;
                } else {
                    // note: no recursion, so we do not need to handle possible buffer re-use
                    if (NBTConstants.DEBUG_READ_WRITE) {
                        toFlush = new BufferedBufferOutputStream(NBTConstants.BUFFER.get(), copy = new CopyingOutputStream(stream));
                    } else {
                        toFlush = new BufferedBufferOutputStream(NBTConstants.BUFFER.get(), stream);
                    }
                    writeBuffer = true;
                }
                try {
                    if (name != null) {
                        FastNBTSerialiser.writeNamedTag(tag, name, toFlush, stringFallback);
                    } else {
                        FastNBTSerialiser.writeTag(tag, toFlush, stringFallback);
                    }

                    if (NBTConstants.DEBUG_READ_WRITE) {
                        toFlush.writeBuffer();

                        final java.io.ByteArrayOutputStream vanillaRaw = new java.io.ByteArrayOutputStream();
                        writeTagV(tag, new DataOutputStream(vanillaRaw), name);

                        final byte[] expected = vanillaRaw.toByteArray();
                        final byte[] got = new byte[Math.toIntExact(copy.copy.getReadableBytes())];
                        copy.copy.readBytes(0L, got, 0, got.length);

                        final int mismatch = java.util.Arrays.mismatch(expected, got);
                        if (mismatch != -1) {
                            // this will fail to write the byte at the mismatch
                            final ca.spottedleaf.ioutil.stream.wrapped.SimpleBufferOutputStream fail = new ca.spottedleaf.ioutil.stream.wrapped.SimpleBufferOutputStream(new ca.spottedleaf.ioutil.buffer.Buffer(false, "", new byte[mismatch]));
                            if (name != null) {
                                FastNBTSerialiser.writeNamedTag(tag, name, fail, stringFallback);
                            } else {
                                FastNBTSerialiser.writeTag(tag, fail, stringFallback);
                            }

                            throw new RuntimeException("????");
                        }
                    }
                } finally {
                    // maintain behaviour with DataOutput
                    if (writeBuffer) {
                        toFlush.writeBuffer();
                    }
        """);
        source.insert("before NbtIo/writeUnnamedTagWithFallback(Tag, DataOutput)", """
            public static void writeAnyTag(final Tag tag, final DataOutput output) throws IOException {
                writeTag(tag, output, null);
            }

            public static void writeUnnamedTag(final Tag tag, final DataOutput output) throws IOException {
                writeTag(tag, output, "");
            }
            // Paper end - Optimize NBT reading/writing

        """);
    }
}
