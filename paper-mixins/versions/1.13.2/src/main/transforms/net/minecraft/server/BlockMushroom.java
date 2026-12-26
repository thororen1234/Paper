package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockMushroom implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Random", """

        // CraftBukkit start
        import org.bukkit.TreeType;
        // CraftBukkit end
        """);
        source.replace("head BlockMushroom/a(IBlockData, World, BlockPosition, Random)", "before BlockMushroom/a(IBlockData, World, BlockPosition, Random)/i", """
                if (random.nextInt(Math.max(1, (int) (100.0F / world.spigotConfig.mushroomModifier) * 25)) == 0) { // Spigot
        """);
        source.replace("BlockMushroom/a(IBlockData, World, BlockPosition, Random)/call setTypeAndData", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(world, blockposition, blockposition2, iblockdata, 2); // CraftBukkit
        """);
        source.insert("before BlockMushroom/a(GeneratorAccess, BlockPosition, IBlockData, Random)/access U", """
                    BlockSapling.treeType = TreeType.BROWN_MUSHROOM; // CraftBukkit
        """);
        source.insert("before BlockMushroom/a(GeneratorAccess, BlockPosition, IBlockData, Random)/access T", """
                    BlockSapling.treeType = TreeType.RED_MUSHROOM; // CraftBukkit
        """);
    }
}
