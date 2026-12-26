package io.papermc.paper.transforms.com.mojang.math;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OctahedralGroup implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail OctahedralGroup/<init>(String, SymmetricGroup3, boolean, boolean, boolean)", """
                this.initializeRotationDirections(); // Paper
        """);
        source.replace("before OctahedralGroup/rotate(Direction)", "head OctahedralGroup/rotate(Direction)", """
            public void initializeRotationDirections() { // Paper
        """);
        source.insert("before OctahedralGroup/rotate(Direction)/return", """
            // Paper start - Move lazy initialization to constructor
            }
            public Direction rotate(Direction direction) {
            // Paper end
        """);
    }
}
