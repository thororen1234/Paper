package io.papermc.paper.transforms.com.mojang.math;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OctahedralGroup implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail OctahedralGroup/<init>(String, SymmetricGroup3, boolean, boolean, boolean)", """
                this.initializeRotationDirections(); // Paper - Avoid Lazy Initialization for Enum Fields
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before OctahedralGroup/rotate(Direction)", "after OctahedralGroup/rotate(Direction)/direction",
            //?} else {
            /*"before OctahedralGroup/rotate(Direction)", "head OctahedralGroup/rotate(Direction)",
            *///?}
            """
            public void initializeRotationDirections() { // Paper - Avoid Lazy Initialization for Enum Fields
        """);
        source.insert("before OctahedralGroup/rotate(Direction)/return", """
            // Paper start - Avoid Lazy Initialization for Enum Fields
            }
            public Direction rotate(Direction direction) {
            // Paper end - Avoid Lazy Initialization for Enum Fields
        """);
    }
}
