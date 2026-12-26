package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PointedDripstoneBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PointedDripstoneBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/boolean_literal", """
                        // CraftBukkit start
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(projectile, blockPos, state.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("PointedDripstoneBlock/fallOn(Level, BlockState, BlockPos, Entity, float)/plus", """
                    entity.causeFallDamage(fallDistance + 2.0F, 2.0F, level.damageSources().stalagmite().directBlock(level, pos)); // CraftBukkit
        """);
        source.replace("PointedDripstoneBlock/maybeTransferFluid(BlockState, ServerLevel, BlockPos, float)/call setBlockAndUpdate", """
                                        if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(level, fluidAboveStalactite.get().pos, blockState)) { // Paper - Call BlockFormEvent
        """);
        source.insert("tail PointedDripstoneBlock/maybeTransferFluid(BlockState, ServerLevel, BlockPos, float)/block [10/12]", """
                                        } // Paper - Call BlockFormEvent
        """);
        source.replace("PointedDripstoneBlock/grow(ServerLevel, BlockPos, Direction)/access TIP", """
                    createDripstone(server, blockPos, direction, DripstoneThickness.TIP, pos); // CraftBukkit
        """);
        source.replace("before PointedDripstoneBlock/createDripstone(LevelAccessor, BlockPos, Direction, DripstoneThickness)", "after PointedDripstoneBlock/createDripstone(LevelAccessor, BlockPos, Direction, DripstoneThickness)/pos", """
            private static void createDripstone(LevelAccessor level, BlockPos pos, Direction direction, DripstoneThickness thickness, BlockPos source) { // CraftBukkit
        """);
        source.replace("before PointedDripstoneBlock/createDripstone(LevelAccessor, BlockPos, Direction, DripstoneThickness)/int_literal", "tail PointedDripstoneBlock/createDripstone(LevelAccessor, BlockPos, Direction, DripstoneThickness)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, source, pos, blockState, 3); // CraftBukkit
        """);
        source.replace("before PointedDripstoneBlock/createMergedTips(BlockState, LevelAccessor, BlockPos)/access DOWN", "tail PointedDripstoneBlock/createMergedTips(BlockState, LevelAccessor, BlockPos)", """
                createDripstone(level, blockPos1, Direction.DOWN, DripstoneThickness.TIP_MERGE, pos); // CraftBukkit
                createDripstone(level, blockPos, Direction.UP, DripstoneThickness.TIP_MERGE, pos); // CraftBukkit
        """);
    }
}
