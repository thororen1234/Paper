package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TntBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TntBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/call hasNeighborSignal", """
                    if (level.hasNeighborSignal(pos) && org.bukkit.craftbukkit.event.CraftEventFactory.callTNTPrimeEvent(level, pos, org.bukkit.event.block.TNTPrimeEvent.PrimeCause.REDSTONE, null, null)) { // CraftBukkit - TNTPrimeEvent
                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                        if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.REDSTONE, null).callEvent()) {
                            return;
                        }
                        // Paper end - TNTPrimeEvent
        """);
        source.replace("before TntBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/if", "after TntBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/parenthesized", """
                if (level.hasNeighborSignal(pos) && org.bukkit.craftbukkit.event.CraftEventFactory.callTNTPrimeEvent(level, pos, org.bukkit.event.block.TNTPrimeEvent.PrimeCause.REDSTONE, null, null)) { // CraftBukkit - TNTPrimeEvent
                    // Paper start - TNTPrimeEvent
                    org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                    if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.REDSTONE, null).callEvent()) {
                        return;
                    }
                    // Paper end - TNTPrimeEvent
        """);
        source.replace("before TntBlock/playerWillDestroy(Level, BlockPos, BlockState, Player)/if", "after TntBlock/playerWillDestroy(Level, BlockPos, BlockState, Player)/use UNSTABLE", """
                if (!level.isClientSide() && !player.isCreative() && state.getValue(UNSTABLE) && org.bukkit.craftbukkit.event.CraftEventFactory.callTNTPrimeEvent(level, pos, org.bukkit.event.block.TNTPrimeEvent.PrimeCause.BLOCK_BREAK, player, null)) { // CraftBukkit - TNTPrimeEvent
        """);
        source.insert("head TntBlock/wasExploded(ServerLevel, BlockPos, Explosion)/block", """
                // Paper start - TNTPrimeEvent
                org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                org.bukkit.entity.Entity source = explosion.getDirectSourceEntity() != null ? explosion.getDirectSourceEntity().getBukkitEntity() : null;
                if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.EXPLOSION, source).callEvent()) {
                    return;
                }
                // Paper end - TNTPrimeEvent
        """);
        source.insert("before TntBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/use explode", """
                    // CraftBukkit start - TNTPrimeEvent
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callTNTPrimeEvent(level, pos, org.bukkit.event.block.TNTPrimeEvent.PrimeCause.PLAYER, player, null)) {
                        return InteractionResult.CONSUME;
                    }
                    // CraftBukkit end
                    // Paper start - TNTPrimeEvent
                    org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                    if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.ITEM, player.getBukkitEntity()).callEvent()) {
                        return InteractionResult.FAIL;
                    }
                    // Paper end - TNTPrimeEvent
        """);
        source.insert("before TntBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/type_cast", """
                        // CraftBukkit start
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(projectile, blockPos, state.getFluidState().createLegacyBlock()) || !org.bukkit.craftbukkit.event.CraftEventFactory.callTNTPrimeEvent(level, blockPos, org.bukkit.event.block.TNTPrimeEvent.PrimeCause.PROJECTILE, projectile, null)) { // Paper - fix wrong block state
                            return;
                        }
                        // CraftBukkit end
                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, blockPos);
                        if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.PROJECTILE, projectile.getBukkitEntity()).callEvent()) {
                            return;
                        }
                        // Paper end - TNTPrimeEvent
        """);
    }
}
