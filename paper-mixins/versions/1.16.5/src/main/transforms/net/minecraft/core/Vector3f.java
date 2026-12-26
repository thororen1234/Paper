package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Vector3f implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Vector3f/<init>(NBTTagList)", """

            // Paper start - faster alternative constructor
            private Vector3f(float x, float y, float z, Void dummy_var) {
                this.x = x;
                this.y = y;
                this.z = z;
            }

            public static Vector3f createWithoutValidityChecks(float x, float y, float z) {
                return new Vector3f(x, y, z, null);
            }
            // Paper end
        """);
    }
}
