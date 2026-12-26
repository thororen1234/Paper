package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MathHelper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after MathHelper/a", "after MathHelper/afloat", """
            private static final float[] b = (float[]) SystemUtils.a((new float[65536]), (afloat) -> { // Paper - Decompile fix
        """);
        source.insert("before MathHelper/a(double, double, double)", """
            public static double clamp(double d0, double d1, double d2) { return a(d0, d1, d2); } // Paper - OBFHELPER
        """);
        source.insert("before MathHelper/g(float)", """
            public static float normalizeYaw(float fx) { return g(fx); } // Paper - OBFHELPER
        """);
    }
}
