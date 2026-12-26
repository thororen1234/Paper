package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockGetter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Mth", """
        import net.minecraft.world.level.block.Block;
        """);
        source.insert("head BlockGetter/getBlockState(BlockPos)", """
            // Paper start - if loaded util
            @Nullable BlockState getBlockStateIfLoaded(BlockPos blockposition);

            default @Nullable Block getBlockIfLoaded(BlockPos blockposition) {
                BlockState type = this.getBlockStateIfLoaded(blockposition);
                return type == null ? null : type.getBlock();
            }
            @Nullable FluidState getFluidIfLoaded(BlockPos blockposition);
            // Paper end
        """);
        source.replace("after BlockGetter/isBlockInLine(ClipBlockStateContext)", "before BlockGetter/clip(ClipContext, BlockPos)", """

            // Paper start - Broken down variant of the method below, used by Level#clipDirect
            @Nullable
            default BlockHitResult.Type clipDirect(Vec3 start, Vec3 end, BlockPos pos, BlockState state, net.minecraft.world.phys.shapes.CollisionContext collisionContext) {
                if (state.isAir()) {
                    return null;
                }

                final VoxelShape voxelshape = ClipContext.Block.COLLIDER.get(state, this, pos, collisionContext);
                final BlockHitResult hitResult = this.clipWithInteractionOverride(start, end, pos, voxelshape, state);
                return hitResult == null ? null : hitResult.getType();
            }
            // Paper end
            // CraftBukkit start - moved block handling into separate method for use by Block#rayTrace
        """);
        source.replace("head BlockGetter/clip(ClipContext, BlockPos)", "after BlockGetter/clip(ClipContext, BlockPos)/fluid", """
                // Paper start - Add predicate for blocks when raytracing
                return clip(raytrace1, blockposition, null);
            }

            default BlockHitResult clip(ClipContext raytrace1, BlockPos blockposition, java.util.function.Predicate<? super org.bukkit.block.Block> canCollide) {
                    // Paper end - Add predicate for blocks when raytracing
                    // Paper start - Prevent raytrace from loading chunks
                    BlockState iblockdata = this.getBlockStateIfLoaded(blockposition);
                    if (iblockdata == null) {
                        // copied the last function parameter (listed below)
                        Vec3 vec3d = raytrace1.getFrom().subtract(raytrace1.getTo());

                        return BlockHitResult.miss(raytrace1.getTo(), Direction.getNearest(vec3d.x, vec3d.y, vec3d.z), BlockPos.containing(raytrace1.getTo()));
                    }
                    // Paper end - Prevent raytrace from loading chunks
                    if (iblockdata.isAir() || (canCollide != null && this instanceof LevelAccessor levelAccessor && !canCollide.test(org.bukkit.craftbukkit.block.CraftBlock.at(levelAccessor, blockposition)))) return null; // Paper - Perf: optimise air cases & check canCollide predicate
                    FluidState fluid = iblockdata.getFluidState(); // Paper - Perf: don't need to go to world state again
        """);
        source.insert("head BlockGetter/clip(ClipContext)", """
                // Paper start - Add predicate for blocks when raytracing
                return clip(context, (java.util.function.Predicate<org.bukkit.block.Block>) null);
            }

            default BlockHitResult clip(ClipContext context, java.util.function.Predicate<? super org.bukkit.block.Block> canCollide) {
                // Paper end - Add predicate for blocks when raytracing
        """);
        source.replace("BlockGetter/clip(ClipContext)/call clip", """
                    return this.clip(raytrace1, blockposition, canCollide); // CraftBukkit - moved into separate method // Paper - Add predicate for blocks when raytracing
        """);
    }
}
