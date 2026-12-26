package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockMushroom implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Random", """

        // CraftBukkit start
        import org.bukkit.TreeType;
        import org.bukkit.block.BlockState;
        import org.bukkit.event.block.BlockSpreadEvent;
        // CraftBukkit end
        """);
        source.replace("head BlockMushroom/b(World, BlockPosition, IBlockData, Random)", "before BlockMushroom/b(World, BlockPosition, IBlockData, Random)/i",
        //? if >= 1.9.4 {
            """
                final int sourceX = blockposition.getX(), sourceY = blockposition.getY(), sourceZ = blockposition.getZ(); // CraftBukkit
                if (random.nextInt(Math.max(1, (int) (100.0F / world.spigotConfig.mushroomModifier) * 25)) == 0) { // Spigot
        """);
        //?} else {
        /*    """
                final int sourceX = blockposition.getX(), sourceY = blockposition.getY(), sourceZ = blockposition.getZ(); // CraftBukkit
                if (random.nextInt(Math.max(1, (int) world.growthOdds / world.spigotConfig.mushroomModifier * 25)) == 0) { // Spigot            int i = 5;
        """);
        *///?}
        source.replace("BlockMushroom/b(World, BlockPosition, IBlockData, Random)/call setTypeAndData", """
                        // CraftBukkit start
                        // world.setTypeAndData(blockposition2, this.getBlockData(), 2);
                        org.bukkit.World bworld = world.getWorld();
                        BlockState blockState = bworld.getBlockAt(blockposition2.getX(), blockposition2.getY(), blockposition2.getZ()).getState();
                        blockState.setType(org.bukkit.craftbukkit.util.CraftMagicNumbers.getMaterial(this)); // nms: this.id, 0, 2

                        BlockSpreadEvent event = new BlockSpreadEvent(blockState.getBlock(), bworld.getBlockAt(sourceX, sourceY, sourceZ), blockState);
                        world.getServer().getPluginManager().callEvent(event);

                        if (!event.isCancelled()) {
                            blockState.update(true);
                        }
                        // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.9.4 {
            "after BlockMushroom/c(World, BlockPosition, IBlockData, Random)/access BROWN_MUSHROOM",
            //?} else {
            /*"after BlockMushroom/d(World, BlockPosition, IBlockData, Random)/access BROWN_MUSHROOM",
            *///?}
            """
                    BlockSapling.treeType = TreeType.BROWN_MUSHROOM; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.9.4 {
            "after BlockMushroom/c(World, BlockPosition, IBlockData, Random)/access RED_MUSHROOM",
            //?} else {
            /*"after BlockMushroom/d(World, BlockPosition, IBlockData, Random)/access RED_MUSHROOM",
            *///?}
            """
                    BlockSapling.treeType = TreeType.RED_MUSHROOM; // CraftBukkit
        """);
    }
}
