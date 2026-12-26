package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StringTag implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StringTag/SELF_SIZE_IN_BYTES", """
            // Paper start - Optimize NBT reading/writing
            @Override
            public final void moonrise$writeWithId(final ca.spottedleaf.ioutil.stream.AbstractBufferOutputStream out, final boolean stringFallback) throws IOException {
                out.writeByte(ca.spottedleaf.moonrise.patches.nbt_rw.NBTConstants.NBT_TAG_STRING);
                this.moonrise$writeWithoutId(out, stringFallback);
            }

            @Override
            public final void moonrise$writeWithIdAndName(final ca.spottedleaf.ioutil.stream.AbstractBufferOutputStream out, final String name, final boolean stringFallback) throws IOException {
                out.writeByte(ca.spottedleaf.moonrise.patches.nbt_rw.NBTConstants.NBT_TAG_STRING);
                ca.spottedleaf.moonrise.patches.nbt_rw.FastNBTSerialiser.writeUTF(name, out, stringFallback);
                this.moonrise$writeWithoutId(out, stringFallback);
            }

            @Override
            public final void moonrise$writeWithoutId(final ca.spottedleaf.ioutil.stream.AbstractBufferOutputStream out, final boolean stringFallback) throws IOException {
                ca.spottedleaf.moonrise.patches.nbt_rw.FastNBTSerialiser.writeUTF(this.value, out, stringFallback);
            }
            // Paper end - Optimize NBT reading/writing

            public static final int SELF_SIZE_IN_BYTES = 36; // Paper - Optimize NBT reading/writing
        """);
    }
}
