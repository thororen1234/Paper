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
            private static final Map<IBlockAccess, List<BlockRedstoneTorch.RedstoneUpdateInfo>> b = new java.util.WeakHashMap(); // Spigot
        """);
        source.replace("before BlockRedstoneTorch/a(IBlockData, World, BlockPosition, Random, boolean)/while_loop", "after BlockRedstoneTorch/a(IBlockData, World, BlockPosition, Random, boolean)/call remove", """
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
        source.insert("after BlockRedstoneTorch/a(IBlockData, World, BlockPosition, Random, boolean)/while_loop", """
                // Paper end
        """);
        source.insert("before BlockRedstoneTorch/a(IBlockData, World, BlockPosition, Random, boolean)/use Boolean", """
                // CraftBukkit start
                org.bukkit.plugin.PluginManager manager = world.getServer().getPluginManager();
                org.bukkit.block.Block block = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                int oldCurrent = ((Boolean) iblockdata.get(BlockRedstoneTorch.LIT)).booleanValue() ? 15 : 0;

                BlockRedstoneEvent event = new BlockRedstoneEvent(block, oldCurrent, oldCurrent);
                // CraftBukkit end
        """);
        source.insert("head BlockRedstoneTorch/a(IBlockData, World, BlockPosition, Random, boolean)/block [4/7]", """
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
        source.insert("head BlockRedstoneTorch/a(IBlockData, World, BlockPosition, Random, boolean)/block [7/7]", """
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
                private final long b; final long getTime() { return this.b; } // Paper - OBFHELPER
        """);
    }
}
