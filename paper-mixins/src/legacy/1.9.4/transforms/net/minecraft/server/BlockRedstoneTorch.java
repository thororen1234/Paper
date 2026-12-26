package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockRedstoneTorch implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockRedstoneTorch", """
        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit

        """);
        source.replace("BlockRedstoneTorch/g",
        //? if >= 1.10.2 {
            """
            private static final Map<World, List<BlockRedstoneTorch.RedstoneUpdateInfo>> g = new java.util.WeakHashMap(); // Spigot
        """);
        //?} else {
        /*    """
            private static Map<World, List<BlockRedstoneTorch.RedstoneUpdateInfo>> g = new java.util.WeakHashMap(); // Spigot
        """);
        *///?}
        source.replace("BlockRedstoneTorch/a(World, BlockPosition, boolean)/call put", """
                    BlockRedstoneTorch.g.put(world, Lists.<BlockRedstoneTorch.RedstoneUpdateInfo>newArrayList()); // CraftBukkit - fix decompile error
        """);
        source.insert("before BlockRedstoneTorch/onPlace(World, BlockPosition, IBlockData)/array_type", """
                    // Paper start - Old TNT cannon behaviors
                    if (world.paperConfig.oldCannonBehaviors) {
                        this.shiftPositions(world, blockposition);
                        return;
                    }
                    // Paper end
        """);
        source.insert("before BlockRedstoneTorch/remove(World, BlockPosition, IBlockData)/array_type", """
                    // Paper start - Old TNT cannon behaviors
                    if (world.paperConfig.oldCannonBehaviors) {
                        this.shiftPositions(world, blockposition);
                        return;
                    }
                    // Paper end
        """);
        source.insert("after BlockRedstoneTorch/remove(World, BlockPosition, IBlockData)",
        //? if >= 1.11.2 {
            """

            // Paper start - Old TNT cannon behaviors
            private void shiftPositions(World world, BlockPosition blockposition) {
                world.applyPhysics(blockposition.shift(EnumDirection.DOWN), this, false);
                world.applyPhysics(blockposition.shift(EnumDirection.UP), this, false);
                world.applyPhysics(blockposition.shift(EnumDirection.WEST), this, false);
                world.applyPhysics(blockposition.shift(EnumDirection.EAST), this, false);
                world.applyPhysics(blockposition.shift(EnumDirection.SOUTH), this, false);
                world.applyPhysics(blockposition.shift(EnumDirection.NORTH), this, false);
            }
            // Paper end
        """);
        //?} else {
        /*    """

            // Paper start - Old TNT cannon behaviors
            private void shiftPositions(World world, BlockPosition blockposition) {
                world.applyPhysics(blockposition.shift(EnumDirection.DOWN), this);
                world.applyPhysics(blockposition.shift(EnumDirection.UP), this);
                world.applyPhysics(blockposition.shift(EnumDirection.WEST), this);
                world.applyPhysics(blockposition.shift(EnumDirection.EAST), this);
                world.applyPhysics(blockposition.shift(EnumDirection.SOUTH), this);
                world.applyPhysics(blockposition.shift(EnumDirection.NORTH), this);
            }
            // Paper end
        """);
        *///?}
        source.replace("before BlockRedstoneTorch/b(World, BlockPosition, IBlockData, Random)/while_loop", "after BlockRedstoneTorch/b(World, BlockPosition, IBlockData, Random)/call remove", """
                // Paper start
                if (list != null) {
                    int index = 0;
                    while (index < list.size() && world.getTime() - ((BlockRedstoneTorch.RedstoneUpdateInfo) list.get(index)).getTime() > 60L) {
                        index++;
                    }
                    if (index > 0) {
                        list.subList(0, index).clear();
                    }
        """);
        source.insert("after BlockRedstoneTorch/b(World, BlockPosition, IBlockData, Random)/while_loop", """
                // Paper end

                // CraftBukkit start
                org.bukkit.plugin.PluginManager manager = world.getServer().getPluginManager();
                org.bukkit.block.Block block = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                int oldCurrent = this.isOn ? 15 : 0;

                BlockRedstoneEvent event = new BlockRedstoneEvent(block, oldCurrent, oldCurrent);
                // CraftBukkit end
        """);
        source.insert("before BlockRedstoneTorch/b(World, BlockPosition, IBlockData, Random)/access UNLIT_REDSTONE_TORCH", """
                        // CraftBukkit start
                        if (oldCurrent != 0) {
                            event.setNewCurrent(0);
                            manager.callEvent(event);
                            if (event.getNewCurrent() != 0) {
                                return;
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("before BlockRedstoneTorch/b(World, BlockPosition, IBlockData, Random)/access REDSTONE_TORCH", """
                    // CraftBukkit start
                    if (oldCurrent != 15) {
                        event.setNewCurrent(15);
                        manager.callEvent(event);
                        if (event.getNewCurrent() != 15) {
                            return;
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("after BlockRedstoneTorch/RedstoneUpdateInfo/a", "after BlockRedstoneTorch/RedstoneUpdateInfo/b", """
                long b; final long getTime() { return this.b; } // Paper - OBFHELPER
        """);
    }
}
