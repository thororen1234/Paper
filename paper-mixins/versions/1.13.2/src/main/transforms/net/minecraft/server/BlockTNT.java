package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockTNT implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import com.destroystokyo.paper.event.block.TNTPrimeEvent; // Paper - TNTPrimeEvent
        """);
        source.insert("before BlockTNT/onPlace(IBlockData, World, BlockPosition, IBlockData)/call a", """
                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = MCUtil.toBukkitBlock(world, blockposition);;
                        if(!new TNTPrimeEvent(tntBlock, TNTPrimeEvent.PrimeReason.REDSTONE, null).callEvent())
                            return;
                        // Paper end
        """);
        source.insert("before BlockTNT/doPhysics(IBlockData, World, BlockPosition, Block, BlockPosition)/call a", """
                    // Paper start - TNTPrimeEvent
                    org.bukkit.block.Block tntBlock = MCUtil.toBukkitBlock(world, blockposition);;
                    if(!new TNTPrimeEvent(tntBlock, TNTPrimeEvent.PrimeReason.REDSTONE, null).callEvent())
                        return;
                    // Paper end
        """);
        source.insert("before BlockTNT/wasExploded(World, BlockPosition, Explosion)/call getX", """
                    // Paper start - TNTPrimeEvent
                    org.bukkit.block.Block tntBlock = MCUtil.toBukkitBlock(world, blockposition);;
                    org.bukkit.entity.Entity source = explosion.source != null ? explosion.source.bukkitEntity : null;
                    if(!new TNTPrimeEvent(tntBlock, TNTPrimeEvent.PrimeReason.EXPLOSION, source).callEvent())
                        return;
                    // Paper end
        """);
        source.insert("before BlockTNT/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/call a", """
                    // Paper start - TNTPrimeEvent
                    org.bukkit.block.Block tntBlock = MCUtil.toBukkitBlock(world, blockposition);
                    if(!new TNTPrimeEvent(tntBlock, TNTPrimeEvent.PrimeReason.ITEM, entityhuman.bukkitEntity).callEvent())
                        return true;
                    // Paper end
        """);
        source.insert("before BlockTNT/a(IBlockData, World, BlockPosition, Entity)/call a", """
                        // CraftBukkit start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entityarrow, blockposition, Blocks.AIR.getBlockData()).isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = MCUtil.toBukkitBlock(world, blockposition);
                        if (!new TNTPrimeEvent(tntBlock, TNTPrimeEvent.PrimeReason.PROJECTILE, entityarrow.bukkitEntity).callEvent()) {
                            return;
                        }
                        // Paper end
        """);
    }
}
