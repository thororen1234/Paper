package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;
import io.papermc.paper.structural.shared.BlockPistonEdits;

public final class BlockPiston implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import java.util.AbstractList;
        import java.util.Collection;
        import java.util.Iterator;
        import java.util.ListIterator;

        import com.google.common.collect.ImmutableList;
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.event.block.BlockPistonRetractEvent;
        import org.bukkit.event.block.BlockPistonExtendEvent;
        // CraftBukkit end
        """);
        source.insert("head BlockPiston/e(World, BlockPosition, IBlockData)/block [4/4]", """
                    // CraftBukkit start
                    if (!this.sticky) {
                        org.bukkit.block.Block block = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                        BlockPistonRetractEvent event = new BlockPistonRetractEvent(block, ImmutableList.<org.bukkit.block.Block>of(), CraftBlock.notchToBlockFace(enumdirection));
                        world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return;
                        }
                    }
                    // PAIL: checkME - what happened to setTypeAndData?
                    // CraftBukkit end
        """);
        //? if >= 1.12.2 {
        source.replace("BlockPiston/a(IBlockData, World, BlockPosition, int, int)/call o", """
                        if (!flag1 && a(iblockdata1, world, blockposition1, enumdirection.opposite(), false, enumdirection) && (iblockdata1.o() == EnumPistonReaction.NORMAL || block == Blocks.PISTON || block == Blocks.STICKY_PISTON)) { // CraftBukkit - remove 'block.getMaterial() != Material.AIR' condition
        """);
        //?} else if >= 1.11.2 {
        /*source.replace("BlockPiston/a(IBlockData, World, BlockPosition, int, int)/call p", """
                        if (!flag1 && a(iblockdata1, world, blockposition1, enumdirection.opposite(), false) && (iblockdata1.p() == EnumPistonReaction.NORMAL || block == Blocks.PISTON || block == Blocks.STICKY_PISTON)) { // CraftBukkit - remove 'block.getMaterial() != Material.AIR' condition
        """);
        *///?} else {
        /*source.replace("BlockPiston/a(IBlockData, World, BlockPosition, int, int)/call o", """
                        if (!flag1 && a(iblockdata1, world, blockposition1, enumdirection.opposite(), false) && (iblockdata1.o() == EnumPistonReaction.NORMAL || block == Blocks.PISTON || block == Blocks.STICKY_PISTON)) { // CraftBukkit - remove 'block.getMaterial() != Material.AIR' condition
        """);
        *///?}
        BlockPistonEdits.firePistonEvent(source, "after BlockPiston/a(World, BlockPosition, EnumDirection, boolean)/call opposite");
    }
}
