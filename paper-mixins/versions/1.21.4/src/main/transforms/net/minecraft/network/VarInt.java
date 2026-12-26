package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VarInt implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head VarInt/getByteSize(int)", """
            // Paper start - Optimize VarInts
                return VARINT_EXACT_BYTE_LENGTHS[Integer.numberOfLeadingZeros(data)];
            }
            private static final int[] VARINT_EXACT_BYTE_LENGTHS = new int[33];
            static {
                for (int i = 0; i <= 32; ++i) {
                    VARINT_EXACT_BYTE_LENGTHS[i] = (int) Math.ceil((31d - (i - 1)) / 7d);
                }
                VARINT_EXACT_BYTE_LENGTHS[32] = 1; // Special case for the number 0.
            }
            public static int getByteSizeOld(int data) {
            // Paper end - Optimize VarInts
        """);
        source.insert("head VarInt/write(ByteBuf, int)", """
             // Paper start - Optimize VarInts
                // Peel the one and two byte count cases explicitly as they are the most common VarInt sizes
                // that the proxy will write, to improve inlining.
                if ((value & (0xFFFFFFFF << 7)) == 0) {
                    buffer.writeByte(value);
                } else if ((value & (0xFFFFFFFF << 14)) == 0) {
                    int w = (value & 0x7F | 0x80) << 8 | (value >>> 7);
                    buffer.writeShort(w);
                } else {
                    writeOld(buffer, value);
                }
                return buffer;
            }
            public static ByteBuf writeOld(ByteBuf buffer, int value) {
            // Paper end - Optimize VarInts
        """);
    }
}
