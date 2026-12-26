package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockSapling implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        // CraftBukkit start
        import java.util.List;

        import org.bukkit.Location;
        import org.bukkit.TreeType;
        import org.bukkit.block.BlockState;
        import org.bukkit.event.world.StructureGrowEvent;
        // CraftBukkit end
        """);
        source.insert("after BlockSapling/c", """
            public static TreeType treeType; // CraftBukkit
        """);
        //? if >= 1.14.4 {
        source.replace("before BlockSapling/tick(IBlockData, World, BlockPosition, Random)/if", "after BlockSapling/tick(IBlockData, World, BlockPosition, Random)/call up", """
                if (world.getLightLevel(blockposition.up()) >= 9 && random.nextInt(Math.max(2, (int) (((100.0F / world.spigotConfig.saplingModifier) * 7) + 0.5F))) == 0) { // Spigot
                    // CraftBukkit start
                    world.captureTreeGeneration = true;
                    // CraftBukkit end
        """);
        source.insert("after BlockSapling/tick(IBlockData, World, BlockPosition, Random)/call grow",
        //?} else {
        /*source.replace("before BlockSapling/a(IBlockData, World, BlockPosition, Random)/if", "after BlockSapling/a(IBlockData, World, BlockPosition, Random)/call up", """
                if (world.isLightLevel(blockposition.up(), 9) && random.nextInt(Math.max(2, (int) (((100.0F / world.spigotConfig.saplingModifier) * 7) + 0.5F))) == 0) { // Spigot // Paper
                    // CraftBukkit start
                    world.captureTreeGeneration = true;
                    // CraftBukkit end
        """);
        source.insert("after BlockSapling/a(IBlockData, World, BlockPosition, Random)/call grow",
        *///?}
            """
                    // CraftBukkit start
                    world.captureTreeGeneration = false;
                    if (world.capturedBlockStates.size() > 0) {
                        TreeType treeType = BlockSapling.treeType;
                        BlockSapling.treeType = null;
                        Location location = new Location(world.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ());
                        List<BlockState> blocks = (List<BlockState>) world.capturedBlockStates.clone();
                        world.capturedBlockStates.clear();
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
