package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockRedstoneWire implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockRedstoneWire", """
        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit

        """);
        source.replace("after BlockRedstoneWire/g", "after BlockRedstoneWire/B", """
            private final Set<BlockPosition> B = Sets.newHashSet(); private final Set<BlockPosition> blocksToUpdate = B; // Paper - OBFHELPER
        """);
        source.insert("before BlockRedstoneWire/a(World, BlockPosition, BlockPosition, IBlockData)/use i", """
                // CraftBukkit start
                if (i != j) {
                    BlockRedstoneEvent event = new BlockRedstoneEvent(world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), i, j);
                    world.getServer().getPluginManager().callEvent(event);

                    j = event.getNewCurrent();
                }
                // CraftBukkit end

        """);
        source.insert("before BlockRedstoneWire/a(World, BlockPosition, BlockPosition, IBlockData)/array_type", """
                    // Paper start - Old TNT cannon behaviors
                    if (world.paperConfig.oldCannonBehaviors) {
                        this.blocksToUpdate.add(blockposition.shift(EnumDirection.WEST));
                        this.blocksToUpdate.add(blockposition.shift(EnumDirection.EAST));
                        this.blocksToUpdate.add(blockposition.shift(EnumDirection.DOWN));
                        this.blocksToUpdate.add(blockposition.shift(EnumDirection.UP));
                        this.blocksToUpdate.add(blockposition.shift(EnumDirection.NORTH));
                        this.blocksToUpdate.add(blockposition.shift(EnumDirection.SOUTH));
                        return iblockdata;
                    }
                    // Paper end


        """);
        source.insert("before BlockRedstoneWire/b(World, BlockPosition)/array_type",
        //? if >= 1.11.2 {
            """
                    if (world.paperConfig.oldCannonBehaviors) {
                        world.applyPhysics(blockposition.shift(EnumDirection.WEST), this, false);
                        world.applyPhysics(blockposition.shift(EnumDirection.EAST), this, false);
                        world.applyPhysics(blockposition.shift(EnumDirection.NORTH), this, false);
                        world.applyPhysics(blockposition.shift(EnumDirection.SOUTH), this, false);
                        world.applyPhysics(blockposition.shift(EnumDirection.DOWN), this, false);
                        world.applyPhysics(blockposition.shift(EnumDirection.UP), this, false);
                        return;
                    }
                    // Paper end
        """);
        //?} else {
        /*    """
                    // Paper start - Old TNT cannon behaviors
                    if (world.paperConfig.oldCannonBehaviors) {
                        world.applyPhysics(blockposition.shift(EnumDirection.WEST), this);
                        world.applyPhysics(blockposition.shift(EnumDirection.EAST), this);
                        world.applyPhysics(blockposition.shift(EnumDirection.NORTH), this);
                        world.applyPhysics(blockposition.shift(EnumDirection.SOUTH), this);
                        world.applyPhysics(blockposition.shift(EnumDirection.DOWN), this);
                        world.applyPhysics(blockposition.shift(EnumDirection.UP), this);
                        return;
                    }
                    // Paper end
        """);
        *///?}
    }
}
