package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MathHelper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after MathHelper/a", "after MathHelper/afloat", """
            private static final float[] b = (float[]) SystemUtils.a((new float[65536]), (afloat) -> { // Paper - decompile error
        """);
        source.insert("before MathHelper/d(double)", """
            public static long floorLong(double d0) { return d(d0); } // Paper - OBFHELPER
        """);
    }
}
