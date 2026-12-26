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
        source.replace("after BlockMushroom/tick(IBlockData, WorldServer, BlockPosition, Random)/random", "before BlockMushroom/tick(IBlockData, WorldServer, BlockPosition, Random)/i", """
                if (random.nextInt(Math.max(1, (int) (100.0F / worldserver.spigotConfig.mushroomModifier) * 25)) == 0) { // Spigot
        """);
        source.replace("BlockMushroom/tick(IBlockData, WorldServer, BlockPosition, Random)/call setTypeAndData", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(worldserver, blockposition, blockposition2, iblockdata, 2); // CraftBukkit
        """);
        source.replace("after BlockMushroom/a(WorldServer, BlockPosition, IBlockData, Random)/equal_to", "after BlockMushroom/a(WorldServer, BlockPosition, IBlockData, Random)/access HUGE_BROWN_MUSHROOM", """
                    BlockSapling.treeType = TreeType.BROWN_MUSHROOM; // CraftBukkit
                    worldgenfeatureconfigured = WorldGenerator.HUGE_BROWN_MUSHROOM.b(BiomeDecoratorGroups.HUGE_BROWN_MUSHROOM); // CraftBukkit - decompile error
        """);
        source.replace("BlockMushroom/a(WorldServer, BlockPosition, IBlockData, Random)/access HUGE_RED_MUSHROOM", """
                    BlockSapling.treeType = TreeType.RED_MUSHROOM; // CraftBukkit
                    worldgenfeatureconfigured = WorldGenerator.HUGE_RED_MUSHROOM.b(BiomeDecoratorGroups.HUGE_RED_MUSHROOM); // CraftBukkit - decompile error
        """);
    }
}
