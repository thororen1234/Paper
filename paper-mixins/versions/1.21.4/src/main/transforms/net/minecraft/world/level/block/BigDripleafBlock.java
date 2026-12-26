package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BigDripleafBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BigDripleafBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/block", "tail BigDripleafBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)", """
                this.setTiltAndScheduleTick(state, level, hit.getBlockPos(), Tilt.FULL, SoundEvents.BIG_DRIPLEAF_TILT_DOWN, projectile); // CraftBukkit
        """);
        source.insert("before BigDripleafBlock/entityInside(BlockState, Level, BlockPos, Entity)/access isClientSide", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.replace("BigDripleafBlock/entityInside(BlockState, Level, BlockPos, Entity)/use this", """
                        // CraftBukkit start - tilt dripleaf
                        org.bukkit.event.Cancellable cancellable;
                        if (entity instanceof net.minecraft.world.entity.player.Player) {
                            cancellable = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent((net.minecraft.world.entity.player.Player) entity, org.bukkit.event.block.Action.PHYSICAL, pos, null, null, null);
                        } else {
                            cancellable = new org.bukkit.event.entity.EntityInteractEvent(entity.getBukkitEntity(), level.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ()));
                            level.getCraftServer().getPluginManager().callEvent((org.bukkit.event.entity.EntityInteractEvent) cancellable);
                        }

                        if (cancellable.isCancelled()) {
                            return;
                        }
                        this.setTiltAndScheduleTick(state, level, pos, Tilt.UNSTABLE, null, entity);
                        // CraftBukkit end
        """);
        source.replace("after BigDripleafBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/access UNSTABLE", "tail BigDripleafBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/block [4/6]", """
                        this.setTiltAndScheduleTick(state, level, pos, Tilt.PARTIAL, SoundEvents.BIG_DRIPLEAF_TILT_DOWN, null); // CraftBukkit
        """);
        source.replace("head BigDripleafBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/block [5/6]", "tail BigDripleafBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/block [5/6]", """
                        this.setTiltAndScheduleTick(state, level, pos, Tilt.FULL, SoundEvents.BIG_DRIPLEAF_TILT_DOWN, null); // CraftBukkit
        """);
        source.replace("before BigDripleafBlock/setTiltAndScheduleTick(BlockState, Level, BlockPos, Tilt, SoundEvent)", "after BigDripleafBlock/setTiltAndScheduleTick(BlockState, Level, BlockPos, Tilt, SoundEvent)/use state", """
            private void setTiltAndScheduleTick(BlockState state, Level level, BlockPos pos, Tilt tilt, @Nullable SoundEvent sound, @Nullable Entity entity) {
                if (!setTilt(state, level, pos, tilt, entity)) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("head BigDripleafBlock/resetTilt(BlockState, Level, BlockPos)", "after BigDripleafBlock/resetTilt(BlockState, Level, BlockPos)/use setTilt", """
                setTilt(state, level, pos, Tilt.NONE, null); // CraftBukkit
        """);
        source.replace("before BigDripleafBlock/setTilt(BlockState, Level, BlockPos, Tilt)", "after BigDripleafBlock/setTilt(BlockState, Level, BlockPos, Tilt)/pos", """
            // CraftBukkit start
            private static boolean setTilt(BlockState state, Level level, BlockPos pos, Tilt tilt, @Nullable Entity entity) {
                if (entity != null) {
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, pos, state.setValue(BigDripleafBlock.TILT, tilt))) {
                        return false;
                    }
                }
                // CraftBukkit end
        """);
        source.insert("tail BigDripleafBlock/setTilt(BlockState, Level, BlockPos, Tilt)", """
                return true; // CraftBukkit
        """);
    }
}
