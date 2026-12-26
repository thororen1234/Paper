package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TargetBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TargetBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/call getOwner", """
                // Paper start - Add TargetHitEvent
            }
            private static void awardTargetHitCriteria(Projectile projectile, BlockHitResult hitResult, int outputStrength) {
                // Paper end - Add TargetHitEvent
        """);
        source.insert("before TargetBlock/updateRedstoneOutput(LevelAccessor, BlockState, BlockHitResult, Entity)/call getBlock", """
                // Paper start - Add TargetHitEvent
                boolean shouldAward = false;
                if (entity instanceof Projectile) {
                    final org.bukkit.craftbukkit.block.CraftBlock craftBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, hitResult.getBlockPos());
                    final org.bukkit.block.BlockFace blockFace = org.bukkit.craftbukkit.block.CraftBlock.notchToBlockFace(hitResult.getDirection());
                    final io.papermc.paper.event.block.TargetHitEvent targetHitEvent = new io.papermc.paper.event.block.TargetHitEvent((org.bukkit.entity.Projectile) entity.getBukkitEntity(), craftBlock, blockFace, redstoneStrength);
                    if (targetHitEvent.callEvent()) {
                        redstoneStrength = targetHitEvent.getSignalStrength();
                        shouldAward = true;
                    } else {
                        return redstoneStrength;
                    }
                }
                // Paper end - Add TargetHitEvent
        """);
        source.insert("before TargetBlock/updateRedstoneOutput(LevelAccessor, BlockState, BlockHitResult, Entity)/return", """
                // Paper start - Award Hit Criteria after Block Update
                if (shouldAward) {
                    awardTargetHitCriteria((Projectile) entity, hitResult, redstoneStrength);
                }
                // Paper end - Award Hit Criteria after Block Update
        """);
        source.replace("TargetBlock/setOutputPower(LevelAccessor, BlockState, int, BlockPos, int)/pos", """
            private static void setOutputPower(final LevelAccessor level, final BlockState state, int outputStrength, final BlockPos pos, final int duration) { // Paper - remove final
                // Paper start - Call BlockRedstoneEvent
                if (state.getValue(OUTPUT_POWER) != outputStrength) {
                    outputStrength = org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, state.getValue(OUTPUT_POWER), outputStrength).getNewCurrent();
                }
                // Paper end - Call BlockRedstoneEvent
        """);
        source.insert("before TargetBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call setValue", """
                    // Paper start - Call BlockRedstoneEvent
                    org.bukkit.event.block.BlockRedstoneEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, state.getValue(OUTPUT_POWER), 0);
                    if (event.getNewCurrent() > 0) {
                        return;
                    }
                    // Paper end - Call BlockRedstoneEvent
        """);
    }
}
