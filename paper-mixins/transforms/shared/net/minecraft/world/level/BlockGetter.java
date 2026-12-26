package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockGetter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockGetter/getFluidState(BlockPos)", """
            // Paper start - if loaded util
            @Nullable BlockState getBlockStateIfLoaded(BlockPos pos);

            default net.minecraft.world.level.block.@Nullable Block getBlockIfLoaded(BlockPos pos) {
                BlockState type = this.getBlockStateIfLoaded(pos);
                return type == null ? null : type.getBlock();
            }

            @Nullable FluidState getFluidIfLoaded(BlockPos pos);
            // Paper end

        """);
        source.replace("before BlockGetter/clip(ClipContext)/call traverseBlocks", "after BlockGetter/clip(ClipContext)/call getFluidState", """
                // Paper start - Add predicate for blocks when raytracing
                return clip(c, (java.util.function.Predicate<org.bukkit.block.Block>) null);
            }

            default BlockHitResult clip(ClipContext c, BlockPos pos) {
                return clip(c, pos, null);
            }

            default BlockHitResult clip(ClipContext c, BlockPos pos, java.util.function.@Nullable Predicate<? super org.bukkit.block.Block> canCollide) {
                // Prevent raytrace from loading chunks
                ClipContext context = c;
                BlockState blockState = this.getBlockStateIfLoaded(pos);
                if (blockState == null) {
                    // copied the last function parameter (listed below)
                    Vec3 delta = context.getFrom().subtract(context.getTo());
                    return BlockHitResult.miss(context.getTo(), Direction.getApproximateNearest(delta.x, delta.y, delta.z), BlockPos.containing(c.getTo()));
                }
                // Paper end - Prevent raytrace from loading chunks
                if (blockState.isAir() || (canCollide != null && this instanceof LevelAccessor levelAccessor && !canCollide.test(org.bukkit.craftbukkit.block.CraftBlock.at(levelAccessor, pos)))) return null; // Paper - Perf: optimise air cases & check canCollide predicate
                    FluidState fluidState = blockState.getFluidState(); // Paper - Perf: don't need to go to world state again
        """);
        source.insert("after BlockGetter/clip(ClipContext)/less_than_equal", """
            }

            default BlockHitResult clip(ClipContext c, java.util.function.@Nullable Predicate<? super org.bukkit.block.Block> canCollide) {
                // Paper end - Add predicate for blocks when raytracing
                return traverseBlocks(c.getFrom(), c.getTo(), c, (context, pos) -> {
                    return this.clip(context, pos, canCollide); // CraftBukkit - moved into separate method // Paper - Add predicate for blocks when raytracing
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("before BlockGetter/traverseBlocks(Vec3, Vec3, C, BiFunction<C, BlockPos, @Nullable T>, Function<C, T>)/tDeltaX", "after BlockGetter/traverseBlocks(Vec3, Vec3, C, BiFunction<C, BlockPos, @Nullable T>, Function<C, T>)/tDeltaZ", """
                    double tDeltaX = signX == 0 ? Double.MAX_VALUE : Math.min(signX / dx, Double.MAX_VALUE); // Paper - prevent infinity
                    double tDeltaY = signY == 0 ? Double.MAX_VALUE : Math.min(signY / dy, Double.MAX_VALUE); // Paper - prevent infinity
                    double tDeltaZ = signZ == 0 ? Double.MAX_VALUE : Math.min(signZ / dz, Double.MAX_VALUE); // Paper - prevent infinity
            """);
        }
    }
}
