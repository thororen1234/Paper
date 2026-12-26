package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TntBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TntBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/call explode", """
                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = net.minecraft.server.MCUtil.toBukkitBlock(world, pos);;
                        if(!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.REDSTONE, null).callEvent())
                            return;
                        // Paper end
        """);
        source.insert("after TntBlock/neighborChanged(BlockState, Level, BlockPos, Block, BlockPos, boolean)/parenthesized", """
                    // Paper start - TNTPrimeEvent
                    org.bukkit.block.Block tntBlock = net.minecraft.server.MCUtil.toBukkitBlock(world, pos);;
                    if(!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.REDSTONE, null).callEvent())
                        return;
                    // Paper end
        """);
        source.insert("before TntBlock/wasExploded(Level, BlockPos, Explosion)/call getX", """
                    // Paper start - TNTPrimeEvent
                    org.bukkit.block.Block tntBlock = net.minecraft.server.MCUtil.toBukkitBlock(world, pos);
                    org.bukkit.entity.Entity source = explosion.source != null ? explosion.source.getBukkitEntity() : null;
                    if(!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.EXPLOSION, source).callEvent())
                        return;
                    // Paper end
        """);
        source.insert(
            //? if >= 1.18.2 {
            "before TntBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call explode",
            //?} else {
            /*"before TntBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/type_cast",
            *///?}
            """
                    // Paper start - TNTPrimeEvent
                    org.bukkit.block.Block tntBlock = net.minecraft.server.MCUtil.toBukkitBlock(world, pos);
                    if(!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.ITEM, player.getBukkitEntity()).callEvent())
                        return InteractionResult.FAIL;
                    // Paper end
        """);
        source.insert("before TntBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/type_cast", """
                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = net.minecraft.server.MCUtil.toBukkitBlock(world, blockposition);
                        if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.PROJECTILE, projectile.getBukkitEntity()).callEvent()) {
                            return;
                        }
                        // Paper end
        """);
    }
}
