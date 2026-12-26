package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IBlockAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access entity", """
        import net.minecraft.world.level.block.Block;
        """);
        source.insert("after access Fluid", """
        import net.minecraft.world.level.material.Material;
        """);
        source.insert("head IBlockAccess/getType(BlockPosition)", """
            // Paper start - if loaded util
            IBlockData getTypeIfLoaded(BlockPosition blockposition);
            default Material getMaterialIfLoaded(BlockPosition blockposition) {
                IBlockData type = this.getTypeIfLoaded(blockposition);
                return type == null ? null : type.getMaterial();
            }

            default Block getBlockIfLoaded(BlockPosition blockposition) {
                IBlockData type = this.getTypeIfLoaded(blockposition);
                return type == null ? null : type.getBlock();
            }
            Fluid getFluidIfLoaded(BlockPosition blockposition);
            // Paper end
        """);
        source.replace("before IBlockAccess/rayTrace(RayTrace)", "before IBlockAccess/rayTrace(RayTrace)/fluid", """
            // CraftBukkit start - moved block handling into separate method for use by Block#rayTrace
            default MovingObjectPositionBlock rayTraceBlock(RayTrace raytrace1, BlockPosition blockposition) {
                    // Paper start - Prevent raytrace from loading chunks
                    IBlockData iblockdata = this.getTypeIfLoaded(blockposition);
                    if (iblockdata == null) {
                        // copied the last function parameter (listed below)
                        Vec3D vec3d = raytrace1.b().d(raytrace1.a());

                        return MovingObjectPositionBlock.a(raytrace1.a(), EnumDirection.a(vec3d.x, vec3d.y, vec3d.z), new BlockPosition(raytrace1.a()));
                    }
                    // Paper end
        """);
        source.insert("after IBlockAccess/rayTrace(RayTrace)/less_than_equal", """
            }
            // CraftBukkit end

            default MovingObjectPositionBlock rayTrace(RayTrace raytrace) {
                return (MovingObjectPositionBlock) a(raytrace, (raytrace1, blockposition) -> {
                    return this.rayTraceBlock(raytrace1, blockposition); // CraftBukkit - moved into separate method
        """);
        source.replace("IBlockAccess/a(RayTrace, BiFunction<RayTrace, BlockPosition, T>, Function<RayTrace, T>)/object", """
                        T object; // CraftBukkit - decompile error
        """);
    }
}
