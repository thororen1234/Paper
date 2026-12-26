package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NibbleArray implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before NibbleArray/b(int)", "head NibbleArray/b(int)", """
            public int b(int i) { // PAIL: private -> public
        """);
        source.replace("NibbleArray/b(int)/and", """
                    return this.a[j] >> ((i & 1) << 2) & 15; // Spigot
        """);
        source.replace("before NibbleArray/a(int, int)", "head NibbleArray/a(int, int)", """
            public void a(int i, int j) { // PAIL: private -> public
        """);
        source.replace("before NibbleArray/a(int, int)/call c", "tail NibbleArray/a(int, int)", """
                // Spigot start
                int shift = (i & 1) << 2;
                this.a[k] = (byte) (this.a[k] & ~(15 << shift) | (j & 15) << shift);
                // Spigot end
        """);
        source.insert("before NibbleArray/b()", """
            public NibbleArray copy() { return this.b(); } // Paper - OBFHELPER
        """);
    }
}
