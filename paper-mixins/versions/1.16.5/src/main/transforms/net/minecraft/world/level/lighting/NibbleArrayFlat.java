package io.papermc.paper.transforms.net.minecraft.world.level.lighting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NibbleArrayFlat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before NibbleArrayFlat/<init>(NibbleArray, int)/multiply", "tail NibbleArrayFlat/<init>(NibbleArray, int)", """
                System.arraycopy(nibblearray.getIfSet(), i * 128, this.a, 0, 128); // Paper
        """);
        source.replace("NibbleArrayFlat/asBytes()/abyte", """
                byte[] abyte = BYTE_2048.acquire(); // Paper
        """);
    }
}
