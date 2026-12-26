package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpeleothemBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SpeleothemBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/call destroyBlock", """
                        // CraftBukkit start
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(projectile, blockPos, state.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("SpeleothemBlock/grow(ServerLevel, BlockPos, Direction)/call createSpeleothem", """
                    this.createSpeleothem(level, targetPos, growToDirection, SpeleothemThickness.TIP, growFromPos); // CraftBukkit
        """);
        source.replace("SpeleothemBlock/createSpeleothem(LevelAccessor, BlockPos, Direction, SpeleothemThickness)/pos", """
            private void createSpeleothem(final LevelAccessor level, final BlockPos pos, final Direction direction, final SpeleothemThickness thickness, final BlockPos source) { // CraftBukkit
        """);
        source.replace("SpeleothemBlock/createSpeleothem(LevelAccessor, BlockPos, Direction, SpeleothemThickness)/call setBlockAndUpdate", """
                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, source, pos, state, Block.UPDATE_ALL); // CraftBukkit
        """);
        source.replace("before SpeleothemBlock/createMergedTips(BlockState, LevelAccessor, BlockPos)/access DOWN", "tail SpeleothemBlock/createMergedTips(BlockState, LevelAccessor, BlockPos)", """
                this.createSpeleothem(level, stalactitePos, Direction.DOWN, SpeleothemThickness.TIP_MERGE, tipPos); // CraftBukkit
                this.createSpeleothem(level, stalagmitePos, Direction.UP, SpeleothemThickness.TIP_MERGE, tipPos); // CraftBukkit
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("SpeleothemBlock/fallOnDamage(Level, BlockState, BlockPos, Entity, double)/call stalagmite", """
                        entity.causeFallDamage(fallDistance + 2.5, 2.0F, level.damageSources().stalagmite().eventBlockDamager(level, pos)); // CraftBukkit - damage event
            """);
        }
    }
}
