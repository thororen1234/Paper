package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VarInt implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before VarInt/getByteSize(int)/i", """
                // Paper start - Optimize VarInts
                return VARINT_EXACT_BYTE_LENGTHS[Integer.numberOfLeadingZeros(value)];
            }
            private static final int[] VARINT_EXACT_BYTE_LENGTHS = new int[33];
            static {
                for (int i = 0; i <= 32; ++i) {
                    VARINT_EXACT_BYTE_LENGTHS[i] = (int) Math.ceil((31.0 - (i - 1)) / 7.0);
                }
                VARINT_EXACT_BYTE_LENGTHS[32] = 1; // Special case for the number 0.
            }
            public static int getByteSizeSlow(final int value) {
                // Paper end - Optimize VarInts
        """);
        source.insert("before VarInt/write(ByteBuf, int)/while_loop", """
                // Paper start - Optimize VarInts
                // Peel the one and two byte count cases explicitly as they are the most common VarInt sizes
                // that the proxy will write, to improve inlining.
                if ((value & (0xFFFFFFFF << 7)) == 0) {
                    output.writeByte(value);
                } else if ((value & (0xFFFFFFFF << 14)) == 0) {
                    int s = (value & 0x7F | 0x80) << 8 | (value >>> 7);
                    output.writeShort(s);
                } else {
                    writeSlow(output, value);
                }
                return output;
            }
            public static ByteBuf writeSlow(final ByteBuf output, int value) {
                // Paper end - Optimize VarInts
        """);
    }
}
