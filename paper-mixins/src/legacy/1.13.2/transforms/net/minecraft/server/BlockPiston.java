package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;
import io.papermc.paper.structural.shared.BlockPistonEdits;

public final class BlockPiston implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Set",
        //? if >= 1.14.4 {
            """

        // CraftBukkit start
        import com.google.common.collect.ImmutableList;
        import java.util.AbstractList;
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.event.block.BlockPistonRetractEvent;
        import org.bukkit.event.block.BlockPistonExtendEvent;
        // CraftBukkit end
        """);
        //?} else {
        /*    """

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
        *///?}
        source.insert("before BlockPiston/a(World, BlockPosition, IBlockData)/call a [5/5]", """
                    // CraftBukkit start
                    //if (!this.sticky) { // Paper - Prevents empty sticky pistons from firing retract - history behind is odd
                        org.bukkit.block.Block block = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                        BlockPistonRetractEvent event = new BlockPistonRetractEvent(block, ImmutableList.<org.bukkit.block.Block>of(), CraftBlock.notchToBlockFace(enumdirection));
                        world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return;
                        }
                    //} // Paper
                    // PAIL: checkME - what happened to setTypeAndData?
                    // CraftBukkit end
        """);
        BlockPistonEdits.firePistonEvent(source, "after BlockPiston/a(World, BlockPosition, EnumDirection, boolean)/set");
    }
}
