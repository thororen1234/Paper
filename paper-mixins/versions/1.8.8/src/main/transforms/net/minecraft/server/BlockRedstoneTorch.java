package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockRedstoneTorch implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockRedstoneTorch", """
        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit

        """);
        source.replace("BlockRedstoneTorch/b", """
            private static Map<World, List<BlockRedstoneTorch.RedstoneUpdateInfo>> b = new java.util.WeakHashMap(); // Spigot
        """);
        source.replace("BlockRedstoneTorch/a(World, BlockPosition, boolean)/call put", """
                    BlockRedstoneTorch.b.put(world, Lists.<BlockRedstoneTorch.RedstoneUpdateInfo>newArrayList()); // CraftBukkit - fix decompile error
        """);
        source.insert("before BlockRedstoneTorch/onPlace(World, BlockPosition, IBlockData)/array_type", """
                    // PaperSpigot start - Fix cannons
                    if (world.paperSpigotConfig.fixCannons) {
                        world.applyPhysics(blockposition.shift(EnumDirection.DOWN), this);
                        world.applyPhysics(blockposition.shift(EnumDirection.UP), this);
                        world.applyPhysics(blockposition.shift(EnumDirection.WEST), this);
                        world.applyPhysics(blockposition.shift(EnumDirection.EAST), this);
                        world.applyPhysics(blockposition.shift(EnumDirection.SOUTH), this);
                        world.applyPhysics(blockposition.shift(EnumDirection.NORTH), this);
                        return;
                    }
                    // PaperSpigot end
        """);
        source.insert("before BlockRedstoneTorch/remove(World, BlockPosition, IBlockData)/array_type", """
                    // PaperSpigot start - Fix cannons
                    if (world.paperSpigotConfig.fixCannons) {
                        world.applyPhysics(blockposition.shift(EnumDirection.DOWN), this);
                        world.applyPhysics(blockposition.shift(EnumDirection.UP), this);
                        world.applyPhysics(blockposition.shift(EnumDirection.WEST), this);
                        world.applyPhysics(blockposition.shift(EnumDirection.EAST), this);
                        world.applyPhysics(blockposition.shift(EnumDirection.SOUTH), this);
                        world.applyPhysics(blockposition.shift(EnumDirection.NORTH), this);
                        return;
                    }
                    // PaperSpigot end
        """);
        source.insert("before BlockRedstoneTorch/b(World, BlockPosition, IBlockData, Random)/access isOn", """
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
    }
}
