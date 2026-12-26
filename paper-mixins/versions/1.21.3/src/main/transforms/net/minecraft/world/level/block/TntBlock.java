package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TntBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TntBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/call explode", """
                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(world, pos);
                        if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.REDSTONE, null).callEvent()) {
                            return;
                        }
                        // Paper end - TNTPrimeEvent
        """);
        source.insert("before TntBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/call explode", """
                    // Paper start - TNTPrimeEvent
                    org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(world, pos);
                    if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.REDSTONE, null).callEvent()) {
                        return;
                    }
                    // Paper end - TNTPrimeEvent
        """);
        source.insert("head TntBlock/wasExploded(ServerLevel, BlockPos, Explosion)/block", """
                // Paper start - TNTPrimeEvent
                org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(world, pos);
                org.bukkit.entity.Entity source = explosion.getDirectSourceEntity() != null ? explosion.getDirectSourceEntity().getBukkitEntity() : null;
                if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.EXPLOSION, source).callEvent()) {
                    return;
                }
                // Paper end - TNTPrimeEvent
        """);
        source.insert("before TntBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call explode", """
                    // Paper start - TNTPrimeEvent
                    org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(world, pos);
                    if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.ITEM, player.getBukkitEntity()).callEvent()) {
                        return InteractionResult.FAIL;
                    }
                    // Paper end - TNTPrimeEvent
        """);
        source.replace("TntBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/use org", """
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(projectile, blockposition, state.getFluidState().createLegacyBlock()) || !CraftEventFactory.callTNTPrimeEvent(world, blockposition, PrimeCause.PROJECTILE, projectile, null)) { // Paper - fix wrong block state
        """);
        source.insert("before TntBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/type_cast", """
                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(world, blockposition);
                        if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.PROJECTILE, projectile.getBukkitEntity()).callEvent()) {
                            return;
                        }
                        // Paper end - TNTPrimeEvent
        """);
    }
}
