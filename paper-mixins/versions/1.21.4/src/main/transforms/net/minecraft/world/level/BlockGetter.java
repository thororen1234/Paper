package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockGetter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access BlockEntity", """
        import net.minecraft.world.level.block.Block;
        """);
        source.insert("tail BlockGetter/getFluidState(BlockPos)", """
            // Paper start - if loaded util
            @Nullable BlockState getBlockStateIfLoaded(BlockPos blockposition);

            default @Nullable Block getBlockIfLoaded(BlockPos blockposition) {
                BlockState type = this.getBlockStateIfLoaded(blockposition);
                return type == null ? null : type.getBlock();
            }
            @Nullable FluidState getFluidIfLoaded(BlockPos blockposition);
            // Paper end

        """);
        source.replace("before BlockGetter/clip(ClipContext)", "after BlockGetter/clip(ClipContext)/fluidState", """
            // CraftBukkit start - moved block handling into separate method for use by Block#rayTrace
            default BlockHitResult clip(ClipContext raytrace1, BlockPos blockposition) {
                // Paper start - Add predicate for blocks when raytracing
                return clip(raytrace1, blockposition, null);
            }

            default BlockHitResult clip(ClipContext traverseContext, BlockPos traversePos, java.util.function.Predicate<? super org.bukkit.block.Block> canCollide) {
                // Paper end - Add predicate for blocks when raytracing
                // Paper start - Prevent raytrace from loading chunks
                BlockState blockState = this.getBlockStateIfLoaded(traversePos);
                if (blockState == null) {
                    // copied the last function parameter (listed below)
                    Vec3 vec3d = traverseContext.getFrom().subtract(traverseContext.getTo());

                    return BlockHitResult.miss(traverseContext.getTo(), Direction.getApproximateNearest(vec3d.x, vec3d.y, vec3d.z), BlockPos.containing(traverseContext.getTo()));
                }
                // Paper end - Prevent raytrace from loading chunks
                if (blockState.isAir() || (canCollide != null && this instanceof LevelAccessor levelAccessor && !canCollide.test(org.bukkit.craftbukkit.block.CraftBlock.at(levelAccessor, traversePos)))) return null; // Paper - Perf: optimise air cases & check canCollide predicate
                    FluidState fluidState = blockState.getFluidState(); // Paper - Perf: don't need to go to world state again
        """);
        source.insert("before BlockGetter/clip(ClipContext)/failContext", """
            }
            // CraftBukkit end

            default BlockHitResult clip(ClipContext context) {
                // Paper start - Add predicate for blocks when raytracing
                return clip(context, (java.util.function.Predicate<org.bukkit.block.Block>) null);
            }

            default BlockHitResult clip(ClipContext context, java.util.function.Predicate<? super org.bukkit.block.Block> canCollide) {
                // Paper end - Add predicate for blocks when raytracing
                return (BlockHitResult) BlockGetter.traverseBlocks(context.getFrom(), context.getTo(), context, (raytrace1, blockposition) -> {
                    return this.clip(raytrace1, blockposition, canCollide); // CraftBukkit - moved into separate method // Paper - Add predicate for blocks when raytracing
        """);
    }
}
