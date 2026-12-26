package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TargetBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before TargetBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/if",
            //?} else {
            /*"after TargetBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/i",
            *///?}
            """
                // Paper start - Add TargetHitEvent
            }
            private static void awardTargetHitCriteria(Projectile projectile, BlockHitResult hit, int i) {
                // Paper end - Add TargetHitEvent
        """);
        source.insert(
            //? if >= 1.21.3 {
            "before TargetBlock/updateRedstoneOutput(LevelAccessor, BlockState, BlockHitResult, Entity)/if",
            //?} else {
            /*"after TargetBlock/updateRedstoneOutput(LevelAccessor, BlockState, BlockHitResult, Entity)/j",
            *///?}
            """
                // Paper start - Add TargetHitEvent
                boolean shouldAward = false;
                if (entity instanceof Projectile) {
                    final Projectile projectile = (Projectile) entity;
                    final org.bukkit.craftbukkit.block.CraftBlock craftBlock = org.bukkit.craftbukkit.block.CraftBlock.at(world, hitResult.getBlockPos());
                    final org.bukkit.block.BlockFace blockFace = org.bukkit.craftbukkit.block.CraftBlock.notchToBlockFace(hitResult.getDirection());
                    final io.papermc.paper.event.block.TargetHitEvent targetHitEvent = new io.papermc.paper.event.block.TargetHitEvent((org.bukkit.entity.Projectile) projectile.getBukkitEntity(), craftBlock, blockFace, i);
                    if (targetHitEvent.callEvent()) {
                        i = targetHitEvent.getSignalStrength();
                        shouldAward = true;
                    } else {
                        return i;
                    }
                }
                // Paper end - Add TargetHitEvent
        """);
        //? if >= 1.21.3 {
        source.insert("before TargetBlock/updateRedstoneOutput(LevelAccessor, BlockState, BlockHitResult, Entity)/return", """
                // Paper start - Award Hit Criteria after Block Update
                if (shouldAward) {
                    awardTargetHitCriteria((Projectile) entity, hitResult, i);
                }
                // Paper end - Award Hit Criteria after Block Update

        """);
        //?} else {
        /*source.insert("after TargetBlock/updateRedstoneOutput(LevelAccessor, BlockState, BlockHitResult, Entity)/if", """

                // Paper start - Award Hit Criteria after Block Update
                if (shouldAward) {
                    awardTargetHitCriteria((Projectile) entity, hitResult, i);
                }
                // Paper end - Award Hit Criteria after Block Update
        """);
        *///?}
    }
}
