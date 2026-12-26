package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VarInt implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head VarInt/getByteSize(int)", """
            // Paper start - Optimize VarInts
                return VARINT_EXACT_BYTE_LENGTHS[Integer.numberOfLeadingZeros(i)];
            }
            private static final int[] VARINT_EXACT_BYTE_LENGTHS = new int[33];
            static {
                for (int i = 0; i <= 32; ++i) {
                    VARINT_EXACT_BYTE_LENGTHS[i] = (int) Math.ceil((31d - (i - 1)) / 7d);
                }
                VARINT_EXACT_BYTE_LENGTHS[32] = 1; // Special case for the number 0.
            }
            public static int getByteSizeOld(int i) {
            // Paper end - Optimize VarInts
        """);
        source.insert("head VarInt/write(ByteBuf, int)", """
             // Paper start - Optimize VarInts
                // Peel the one and two byte count cases explicitly as they are the most common VarInt sizes
                // that the proxy will write, to improve inlining.
                if ((i & (0xFFFFFFFF << 7)) == 0) {
                    buf.writeByte(i);
                } else if ((i & (0xFFFFFFFF << 14)) == 0) {
                    int w = (i & 0x7F | 0x80) << 8 | (i >>> 7);
                    buf.writeShort(w);
                } else {
                    writeOld(buf, i);
                }
                return buf;
            }
            public static ByteBuf writeOld(ByteBuf buf, int i) {
            // Paper end - Optimize VarInts
        """);
    }
}
