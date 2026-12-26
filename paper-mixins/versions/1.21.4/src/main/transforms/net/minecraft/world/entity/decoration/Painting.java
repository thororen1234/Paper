package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Painting implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Painting/calculateBoundingBox(BlockPos, Direction)/f", """
                // CraftBukkit start
                PaintingVariant variant = (PaintingVariant) this.getVariant().value();
                return Painting.calculateBoundingBoxStatic(pos, direction, variant.width(), variant.height());
            }

            public static AABB calculateBoundingBoxStatic(BlockPos pos, Direction direction, int width, int height) {
                // CraftBukkit end
        """);
        source.replace("before Painting/calculateBoundingBox(BlockPos, Direction)/call value", "after Painting/calculateBoundingBox(BlockPos, Direction)/d1", """
                // CraftBukkit start
                double d = Painting.offsetForPaintingSize(width);
                double d1 = Painting.offsetForPaintingSize(height);
                // CraftBukkit end
        """);
        source.replace("before Painting/calculateBoundingBox(BlockPos, Direction)/d2", "after Painting/calculateBoundingBox(BlockPos, Direction)/d4", """
                // CraftBukkit start
                double d2 = axis == Direction.Axis.X ? 0.0625 : width;
                double d3 = height;
                double d4 = axis == Direction.Axis.Z ? 0.0625 : width;
                // CraftBukkit end
        """);
        source.replace("before Painting/offsetForPaintingSize(int)", "after Painting/offsetForPaintingSize(int)/size", """
            private static double offsetForPaintingSize(int size) { // CraftBukkit - static
        """);
    }
}
