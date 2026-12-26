package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Rotations implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Rotations/<init>(ListTag)", """

            // Paper start - faster alternative constructor
            private Rotations(float x, float y, float z, Void dummy_var) {
                this.x = x;
                this.y = y;
                this.z = z;
            }

            public static Rotations createWithoutValidityChecks(float x, float y, float z) {
                return new Rotations(x, y, z, null);
            }
            // Paper end - faster alternative constructor
        """);
    }
}
