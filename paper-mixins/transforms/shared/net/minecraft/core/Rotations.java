package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Rotations implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Rotations/anonymous", """
            // Paper start - add internal method for skipping validation for plugins using userdev
            private static boolean SKIP_VALIDATION = false;
            public static Rotations createWithoutValidityChecks(float x, float y, float z) {
                SKIP_VALIDATION = true;
                Rotations rotations = new Rotations(x, y, z);
                SKIP_VALIDATION = false;
                return rotations;
            }
            // Paper end - add internal method for skipping validation for plugins using userdev
        """);
        source.insert("before Rotations/<init>(float, float, float)/use x", """
                if (!SKIP_VALIDATION) { // Paper - add internal method for skipping validation for plugins using userdev
        """);
        source.insert("after Rotations/<init>(float, float, float)/use z", """
                } // Paper - add internal method for skipping validation for plugins using userdev
        """);
    }
}
