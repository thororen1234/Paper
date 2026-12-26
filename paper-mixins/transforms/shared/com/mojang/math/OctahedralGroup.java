package io.papermc.paper.transforms.com.mojang.math;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OctahedralGroup implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before OctahedralGroup/<init>(String, SymmetricGroup3, boolean, boolean, boolean)", """
            // Paper start - Avoid Lazy Initialization for Enum Fields
            static {
                for (OctahedralGroup octahedralGroup : values()) {
                    octahedralGroup.initializeRotationDirections();
                }
            }
            // Paper end - Avoid Lazy Initialization for Enum Fields

        """);
        source.replace("OctahedralGroup/rotate(Direction)/direction", """
            public void initializeRotationDirections() { // Paper - Avoid Lazy Initialization for Enum Fields
        """);
        source.insert("before OctahedralGroup/rotate(Direction)/call get", """
            // Paper start - Avoid Lazy Initialization for Enum Fields
            }

            public Direction rotate(Direction direction) {
            // Paper end - Avoid Lazy Initialization for Enum Fields
        """);
    }
}
