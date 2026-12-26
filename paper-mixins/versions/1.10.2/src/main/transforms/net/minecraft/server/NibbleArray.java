package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NibbleArray implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before NibbleArray/a(int)/and", "tail NibbleArray/a(int)", """
                return this.a[j] >> ((i & 1) << 2) & 15; // Spigot
        """);
        source.replace("before NibbleArray/a(int, int)/if", "tail NibbleArray/a(int, int)", """
                // Spigot start
                int shift = (i & 1) << 2;
                this.a[k] = (byte) (this.a[k] & ~(15 << shift) | (j & 15) << shift);
                // Spigot end
        """);
    }
}
