package io.papermc.paper.transforms.net.minecraft.world.entity.decoration.painting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Painting implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Painting/calculateBoundingBox(BlockPos, Direction)/float_literal", """
                // CraftBukkit start
                PaintingVariant variant = (PaintingVariant) this.getVariant().value();
                return Painting.calculateBoundingBoxStatic(pos, direction, variant.width(), variant.height());
            }

            public static AABB calculateBoundingBoxStatic(final BlockPos pos, final Direction direction, final int width, final int height) {
                // CraftBukkit end
        """);
        source.replace("before Painting/calculateBoundingBox(BlockPos, Direction)/call value", "after Painting/calculateBoundingBox(BlockPos, Direction)/verticalOffset", """
                // CraftBukkit start
                double horizontalOffset = Painting.offsetForPaintingSize(width);
                double verticalOffset = Painting.offsetForPaintingSize(height);
                // CraftBukkit end
        """);
        source.replace("before Painting/calculateBoundingBox(BlockPos, Direction)/xSize", "after Painting/calculateBoundingBox(BlockPos, Direction)/zSize", """
                // CraftBukkit start
                double xSize = axis == Direction.Axis.X ? 0.0625 : width;
                double ySize = height;
                double zSize = axis == Direction.Axis.Z ? 0.0625 : width;
                // CraftBukkit end
        """);
        source.replace("Painting/offsetForPaintingSize(int)/size", "    private static double offsetForPaintingSize(final int size) { // CraftBukkit - static\n");
    }
}
