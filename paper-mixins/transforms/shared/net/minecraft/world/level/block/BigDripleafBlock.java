package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BigDripleafBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BigDripleafBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/call getBlockPos", """
                this.setTiltAndScheduleTick(state, level, blockHit.getBlockPos(), Tilt.FULL, SoundEvents.BIG_DRIPLEAF_TILT_DOWN, projectile); // CraftBukkit
        """);
        source.insert("before BigDripleafBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call isClientSide", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.replace("BigDripleafBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call setTiltAndScheduleTick", """
                        // CraftBukkit start - tilt dripleaf
                        org.bukkit.event.Cancellable cancellable;
                        if (entity instanceof net.minecraft.world.entity.player.Player player) {
                            cancellable = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent(player, org.bukkit.event.block.Action.PHYSICAL, pos, null, null, null);
                        } else {
                            cancellable = new org.bukkit.event.entity.EntityInteractEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos));
                            level.getCraftServer().getPluginManager().callEvent((org.bukkit.event.entity.EntityInteractEvent) cancellable);
                        }

                        if (cancellable.isCancelled()) {
                            return;
                        }
                        this.setTiltAndScheduleTick(state, level, pos, Tilt.UNSTABLE, null, entity);
                        // CraftBukkit end
        """);
        source.replace("BigDripleafBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call setTiltAndScheduleTick [1/2]", """
                        this.setTiltAndScheduleTick(state, level, pos, Tilt.PARTIAL, SoundEvents.BIG_DRIPLEAF_TILT_DOWN, null); // CraftBukkit
        """);
        source.replace("BigDripleafBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call setTiltAndScheduleTick [2/2]", """
                        this.setTiltAndScheduleTick(state, level, pos, Tilt.FULL, SoundEvents.BIG_DRIPLEAF_TILT_DOWN, null); // CraftBukkit
        """);
        source.replace("before BigDripleafBlock/setTiltAndScheduleTick(BlockState, Level, BlockPos, Tilt, SoundEvent)", "after BigDripleafBlock/setTiltAndScheduleTick(BlockState, Level, BlockPos, Tilt, SoundEvent)/call setTilt", """
            private void setTiltAndScheduleTick(final BlockState state, final Level level, final BlockPos pos, final Tilt tilt, final @Nullable SoundEvent sound, @Nullable Entity entity) {
                if (!setTilt(state, level, pos, tilt, entity)) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("BigDripleafBlock/resetTilt(BlockState, Level, BlockPos)/call setTilt", "        setTilt(state, level, pos, Tilt.NONE, null); // CraftBukkit\n");
        source.replace("BigDripleafBlock/setTilt(BlockState, Level, BlockPos, Tilt)/pos", """
            // CraftBukkit start
            private static boolean setTilt(final BlockState state, final Level level, final BlockPos pos, final Tilt tilt, @Nullable Entity entity) {
                if (entity != null) {
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, pos, state.setValue(BigDripleafBlock.TILT, tilt))) {
                        return false;
                    }
                }
                // CraftBukkit end
        """);
        source.insert("after BigDripleafBlock/setTilt(BlockState, Level, BlockPos, Tilt)/if", "        return true; // CraftBukkit\n");
    }
}
