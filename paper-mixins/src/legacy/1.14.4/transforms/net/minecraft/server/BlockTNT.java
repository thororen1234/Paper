package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockTNT implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import com.destroystokyo.paper.event.block.TNTPrimeEvent; // Paper - TNTPrimeEvent
        """);
        source.insert("after BlockTNT/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)/call isBlockIndirectlyPowered", """
                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = MCUtil.toBukkitBlock(world, blockposition);;
                        if(!new TNTPrimeEvent(tntBlock, TNTPrimeEvent.PrimeReason.REDSTONE, null).callEvent())
                            return;
                        // Paper end
        """);
        source.insert("after BlockTNT/doPhysics(IBlockData, World, BlockPosition, Block, BlockPosition, boolean)/parenthesized", """
                    // Paper start - TNTPrimeEvent
                    org.bukkit.block.Block tntBlock = MCUtil.toBukkitBlock(world, blockposition);;
                    if(!new TNTPrimeEvent(tntBlock, TNTPrimeEvent.PrimeReason.REDSTONE, null).callEvent())
                        return;
                    // Paper end
        """);
        source.insert("before BlockTNT/wasExploded(World, BlockPosition, Explosion)/call getX", """
                    // Paper start - TNTPrimeEvent
                    org.bukkit.block.Block tntBlock = MCUtil.toBukkitBlock(world, blockposition);;
                    org.bukkit.entity.Entity source = explosion.source != null ? explosion.source.getBukkitEntity() : null;
                    if(!new TNTPrimeEvent(tntBlock, TNTPrimeEvent.PrimeReason.EXPLOSION, source).callEvent())
                        return;
                    // Paper end
        """);
        source.insert("before BlockTNT/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/call a",
        //? if >= 1.15.2 {
            """
                    // Paper start - TNTPrimeEvent
                    org.bukkit.block.Block tntBlock = MCUtil.toBukkitBlock(world, blockposition);
                    if(!new TNTPrimeEvent(tntBlock, TNTPrimeEvent.PrimeReason.ITEM, entityhuman.getBukkitEntity()).callEvent())
                        return EnumInteractionResult.FAIL;
                    // Paper end
        """);
        //?} else {
        /*    """
                    // Paper start - TNTPrimeEvent
                    org.bukkit.block.Block tntBlock = MCUtil.toBukkitBlock(world, blockposition);
                    if(!new TNTPrimeEvent(tntBlock, TNTPrimeEvent.PrimeReason.ITEM, entityhuman.getBukkitEntity()).callEvent())
                        return true;
                    // Paper end
        """);
        *///?}
        source.insert("after BlockTNT/a(World, IBlockData, MovingObjectPositionBlock, Entity)/blockposition", """
                        // CraftBukkit start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entityarrow, blockposition, Blocks.AIR.getBlockData()).isCancelled()) {
                            return;
                        }
                        // CraftBukkit end

                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = MCUtil.toBukkitBlock(world, blockposition);
                        if (!new TNTPrimeEvent(tntBlock, TNTPrimeEvent.PrimeReason.PROJECTILE, entityarrow.getBukkitEntity()).callEvent()) {
                            return;
                        }
                        // Paper end
        """);
    }
}
