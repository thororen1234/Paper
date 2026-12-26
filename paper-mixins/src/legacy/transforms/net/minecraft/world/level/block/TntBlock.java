package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TntBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after TntBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/null_literal", """
                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(world, pos);
                        if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.REDSTONE, null).callEvent()) {
                            return;
                        }
                        // Paper end - TNTPrimeEvent
        """);
        source.insert("after TntBlock/neighborChanged(BlockState, Level, BlockPos, Block, BlockPos, boolean)/null_literal", """
                    // Paper start - TNTPrimeEvent
                    org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(world, pos);
                    if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.REDSTONE, null).callEvent()) {
                        return;
                    }
                    // Paper end - TNTPrimeEvent
        """);
        source.insert("before TntBlock/wasExploded(Level, BlockPos, Explosion)/call getX", """
                    // Paper start - TNTPrimeEvent
                    org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(world, pos);
                    org.bukkit.entity.Entity source = explosion.source != null ? explosion.source.getBukkitEntity() : null;
                    if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.EXPLOSION, source).callEvent()) {
                        return;
                    }
                    // Paper end - TNTPrimeEvent
        """);
        //? if >= 1.20.6 {
        source.insert("before TntBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call explode", """
                    // Paper start - TNTPrimeEvent
                    org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(world, pos);
                    if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.ITEM, player.getBukkitEntity()).callEvent()) {
                        return ItemInteractionResult.FAIL;
                    }
                    // Paper end - TNTPrimeEvent
        """);
        //?} else {
        /*source.insert("before TntBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call explode", """
                    // Paper start - TNTPrimeEvent
                    org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(world, pos);
                    if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.ITEM, player.getBukkitEntity()).callEvent()) {
                        return InteractionResult.FAIL;
                    }
                    // Paper end - TNTPrimeEvent
        """);
        *///?}
        source.replace("before TntBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/conditional_or", "before TntBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/return", """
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
