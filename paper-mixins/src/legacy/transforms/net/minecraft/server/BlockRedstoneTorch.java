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
            // Paper - Move the mapped list to World
        """);
        source.replace("head BlockRedstoneTorch/a(IBlockData, World, BlockPosition, Random, boolean)", "after BlockRedstoneTorch/a(IBlockData, World, BlockPosition, Random, boolean)/list", """
                // Paper start
                java.util.ArrayDeque<BlockRedstoneTorch.RedstoneUpdateInfo> redstoneUpdateInfos = world.redstoneUpdateInfos;
        """);
        source.replace("before BlockRedstoneTorch/a(IBlockData, World, BlockPosition, Random, boolean)/minus", "after BlockRedstoneTorch/a(IBlockData, World, BlockPosition, Random, boolean)/call remove", """
                if (redstoneUpdateInfos != null) {
                    BlockRedstoneTorch.RedstoneUpdateInfo curr;
                    while ((curr = redstoneUpdateInfos.peek()) != null && world.getTime() - curr.getTime() > 60L) {
                        redstoneUpdateInfos.poll();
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
        source.insert("head BlockRedstoneTorch/a(IBlockData, World, BlockPosition, Random, boolean)/block [4/6]", """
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
        source.insert("head BlockRedstoneTorch/a(IBlockData, World, BlockPosition, Random, boolean)/block [6/6]", """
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
        source.replace("head BlockRedstoneTorch/a(World, BlockPosition, boolean)", "after BlockRedstoneTorch/a(World, BlockPosition, boolean)/list", """
                // Paper start
                java.util.ArrayDeque<BlockRedstoneTorch.RedstoneUpdateInfo> list = world.redstoneUpdateInfos;
                if (list == null) {
                    list = world.redstoneUpdateInfos = new java.util.ArrayDeque<>();
                }

        """);
        source.replace("before BlockRedstoneTorch/a(World, BlockPosition, boolean)/j", "before BlockRedstoneTorch/a(World, BlockPosition, boolean)/call equals", """
                for (java.util.Iterator<BlockRedstoneTorch.RedstoneUpdateInfo> iterator = list.iterator(); iterator.hasNext();) {
                    BlockRedstoneTorch.RedstoneUpdateInfo blockredstonetorch_redstoneupdateinfo = iterator.next();
                    // Paper end
        """);
        source.replace("after BlockRedstoneTorch/RedstoneUpdateInfo/a", "after BlockRedstoneTorch/RedstoneUpdateInfo/b", """
                private final long b; final long getTime() { return this.b; } // Paper - OBFHELPER
        """);
    }
}
