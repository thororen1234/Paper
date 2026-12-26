package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnumDirection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EnumDirection/r", """
            // Paper start
            private final int adjX;
            private final int adjY;
            private final int adjZ;
            // Paper end
        """);
        source.insert("tail EnumDirection/<init>(int, int, int, String, EnumDirection.EnumAxisDirection, EnumDirection.EnumAxis, BaseBlockPosition)", """
                // Paper start
                this.adjX = baseblockposition.getX();
                this.adjY = baseblockposition.getY();
                this.adjZ = baseblockposition.getZ();
                // Paper end
        """);
        source.replace("head EnumDirection/getAdjacentX()", "tail EnumDirection/getAdjacentX()", """
                return this.adjX; // Paper
        """);
        source.replace("head EnumDirection/getAdjacentY()", "tail EnumDirection/getAdjacentY()", """
                return this.adjY; // Paper
        """);
        source.replace("head EnumDirection/getAdjacentZ()", "tail EnumDirection/getAdjacentZ()", """
                return this.adjZ; // Paper
        """);
    }
}
