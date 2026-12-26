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
        source.replace("after BlockMushroom/tick(IBlockData, World, BlockPosition, Random)/world", "before BlockMushroom/tick(IBlockData, World, BlockPosition, Random)/i", """
                if (random.nextInt(Math.max(1, (int) (100.0F / world.spigotConfig.mushroomModifier) * 25)) == 0) { // Spigot
        """);
        source.replace("BlockMushroom/tick(IBlockData, World, BlockPosition, Random)/call setTypeAndData", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(world, blockposition, blockposition2, iblockdata, 2); // CraftBukkit
        """);
        source.insert("after BlockMushroom/a(GeneratorAccess, BlockPosition, IBlockData, Random)/access BROWN_MUSHROOM", """
                    BlockSapling.treeType = TreeType.BROWN_MUSHROOM; // CraftBukkit
        """);
        source.insert("after BlockMushroom/a(GeneratorAccess, BlockPosition, IBlockData, Random)/access RED_MUSHROOM", """
                    BlockSapling.treeType = TreeType.RED_MUSHROOM; // CraftBukkit
        """);
    }
}
