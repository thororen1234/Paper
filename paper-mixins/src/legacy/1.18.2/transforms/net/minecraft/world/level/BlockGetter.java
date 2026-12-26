package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockGetter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Mth", """
        import net.minecraft.world.level.block.Block;
        """);
        source.insert("before access AABB", """
        import net.minecraft.world.level.material.Material;
        """);
        source.insert("head BlockGetter/getBlockState(BlockPos)", """
            // Paper start - if loaded util
            @Nullable BlockState getBlockStateIfLoaded(BlockPos blockposition);
            default @Nullable Material getMaterialIfLoaded(BlockPos blockposition) {
                BlockState type = this.getBlockStateIfLoaded(blockposition);
                return type == null ? null : type.getMaterial();
            }

            default @Nullable Block getBlockIfLoaded(BlockPos blockposition) {
                BlockState type = this.getBlockStateIfLoaded(blockposition);
                return type == null ? null : type.getBlock();
            }
            @Nullable FluidState getFluidIfLoaded(BlockPos blockposition);
            // Paper end
        """);
        source.replace("head BlockGetter/clip(ClipContext, BlockPos)", "after BlockGetter/clip(ClipContext, BlockPos)/fluid",
        //? if >= 1.19.4 {
            """
                    // Paper start - Prevent raytrace from loading chunks
                    BlockState iblockdata = this.getBlockStateIfLoaded(blockposition);
                    if (iblockdata == null) {
                        // copied the last function parameter (listed below)
                        Vec3 vec3d = raytrace1.getFrom().subtract(raytrace1.getTo());

                        return BlockHitResult.miss(raytrace1.getTo(), Direction.getNearest(vec3d.x, vec3d.y, vec3d.z), BlockPos.containing(raytrace1.getTo()));
                    }
                    // Paper end
                    if (iblockdata.isAir()) return null; // Paper - optimise air cases
                    FluidState fluid = iblockdata.getFluidState(); // Paper - don't need to go to world state again
        """);
        //?} else {
        /*    """
                    // Paper start - Prevent raytrace from loading chunks
                    BlockState iblockdata = this.getBlockStateIfLoaded(blockposition);
                    if (iblockdata == null) {
                        // copied the last function parameter (listed below)
                        Vec3 vec3d = raytrace1.getFrom().subtract(raytrace1.getTo());

                        return BlockHitResult.miss(raytrace1.getTo(), Direction.getNearest(vec3d.x, vec3d.y, vec3d.z), new BlockPos(raytrace1.getTo()));
                    }
                    // Paper end
                    if (iblockdata.isAir()) return null; // Paper - optimise air cases
                    FluidState fluid = iblockdata.getFluidState(); // Paper - don't need to go to world state again
        """);
        *///?}
    }
}
