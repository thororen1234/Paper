package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockSapling implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockSapling", """
        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.TreeType;
        import org.bukkit.block.BlockState;
        import org.bukkit.event.world.StructureGrowEvent;
        // CraftBukkit end

        """);
        source.insert("after BlockSapling/c", """
            public static TreeType treeType; // CraftBukkit
        """);
        source.replace("before BlockSapling/tick(IBlockData, WorldServer, BlockPosition, Random)/if", "after BlockSapling/tick(IBlockData, WorldServer, BlockPosition, Random)/call up", """
                if (worldserver.getLightLevel(blockposition.up()) >= 9 && random.nextInt(Math.max(2, (int) (((100.0F / worldserver.spigotConfig.saplingModifier) * 7) + 0.5F))) == 0) { // Spigot
                    // CraftBukkit start
                    worldserver.captureTreeGeneration = true;
                    // CraftBukkit end
        """);
        source.insert("after BlockSapling/tick(IBlockData, WorldServer, BlockPosition, Random)/call grow", """
                    // CraftBukkit start
                    worldserver.captureTreeGeneration = false;
                    if (worldserver.capturedBlockStates.size() > 0) {
                        TreeType treeType = BlockSapling.treeType;
                        BlockSapling.treeType = null;
                        Location location = new Location(worldserver.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ());
                        java.util.List<BlockState> blocks = new java.util.ArrayList<>(worldserver.capturedBlockStates.values());
                        worldserver.capturedBlockStates.clear();
                        StructureGrowEvent event = null;
                        if (treeType != null) {
                            event = new StructureGrowEvent(location, treeType, false, null, blocks);
                            org.bukkit.Bukkit.getPluginManager().callEvent(event);
                        }
                        if (event == null || !event.isCancelled()) {
                            for (BlockState blockstate : blocks) {
                                blockstate.update(true);
                            }
                        }
                    }
                    // CraftBukkit end
        """);
    }
}
