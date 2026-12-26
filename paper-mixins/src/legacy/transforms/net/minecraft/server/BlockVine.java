package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockVine implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        //? if >= 1.10.2 {
        source.replace("before BlockVine/b(World, BlockPosition, IBlockData, Random)/call nextInt", "before BlockVine/b(World, BlockPosition, IBlockData, Random)/flag", """
                    if (world.random.nextInt(Math.max(1, (int) (100.0F / world.spigotConfig.vineModifier) * 4)) == 0) { // Spigot
        """);
        //?}
        source.replace("head BlockVine/b(World, BlockPosition, IBlockData, Random)/block [13/33]", "tail BlockVine/b(World, BlockPosition, IBlockData, Random)/block [13/33]", """
                                    // CraftBukkit start - Call BlockSpreadEvent
                                    // world.setTypeAndData(blockposition1, iblockdata1, 2);
                                    BlockPosition target = blockposition1;
                                    org.bukkit.block.Block source = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                                    org.bukkit.block.Block block = world.getWorld().getBlockAt(target.getX(), target.getY(), target.getZ());
                                    CraftEventFactory.handleBlockSpreadEvent(block, source, this, toLegacyData(iblockdata1));
                                    // CraftBukkit end
        """);
        source.insert("before BlockVine/b(World, BlockPosition, IBlockData, Random)/if [12/24]", """
                                        // CraftBukkit start - Call BlockSpreadEvent
                                        org.bukkit.block.Block source = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                                        org.bukkit.block.Block bukkitBlock = world.getWorld().getBlockAt(blockposition2.getX(), blockposition2.getY(), blockposition2.getZ());

        """);
        source.replace("head BlockVine/b(World, BlockPosition, IBlockData, Random)/block [18/33]", "before BlockVine/b(World, BlockPosition, IBlockData, Random)/if [13/24]", """
                                            // world.setTypeAndData(blockposition2, this.getBlockData().set(getDirection(enumdirection2), Boolean.valueOf(true)), 2);
                                            CraftEventFactory.handleBlockSpreadEvent(bukkitBlock, source, this, toLegacyData(this.getBlockData().set(getDirection(enumdirection2), Boolean.valueOf(true))));
        """);
        source.replace("head BlockVine/b(World, BlockPosition, IBlockData, Random)/block [19/33]", "before BlockVine/b(World, BlockPosition, IBlockData, Random)/if [14/24]", """
                                            // world.setTypeAndData(blockposition2, this.getBlockData().set(getDirection(enumdirection3), Boolean.valueOf(true)), 2);
                                            CraftEventFactory.handleBlockSpreadEvent(bukkitBlock, source, this, toLegacyData(this.getBlockData().set(getDirection(enumdirection3), Boolean.valueOf(true))));
        """);
        source.replace("head BlockVine/b(World, BlockPosition, IBlockData, Random)/block [20/33]", "before BlockVine/b(World, BlockPosition, IBlockData, Random)/if [15/24]", """
                                            // world.setTypeAndData(blockposition3, this.getBlockData().set(getDirection(enumdirection.opposite()), Boolean.valueOf(true)), 2);
                                            bukkitBlock = world.getWorld().getBlockAt(blockposition3.getX(), blockposition3.getY(), blockposition3.getZ());
                                            CraftEventFactory.handleBlockSpreadEvent(bukkitBlock, source, this, toLegacyData(this.getBlockData().set(getDirection(enumdirection.opposite()), Boolean.valueOf(true))));
        """);
        source.replace("head BlockVine/b(World, BlockPosition, IBlockData, Random)/block [21/33]", "before BlockVine/b(World, BlockPosition, IBlockData, Random)/if [16/24]", """
                                            // world.setTypeAndData(blockposition4, this.getBlockData().set(getDirection(enumdirection.opposite()), Boolean.valueOf(true)), 2);
                                            bukkitBlock = world.getWorld().getBlockAt(blockposition4.getX(), blockposition4.getY(), blockposition4.getZ());
                                            CraftEventFactory.handleBlockSpreadEvent(bukkitBlock, source, this, toLegacyData(this.getBlockData().set(getDirection(enumdirection.opposite()), Boolean.valueOf(true))));
        """);
        source.replace("head BlockVine/b(World, BlockPosition, IBlockData, Random)/block [22/33]", "tail BlockVine/b(World, BlockPosition, IBlockData, Random)/block [22/33]", """
                                            // world.setTypeAndData(blockposition2, this.getBlockData(), 2);
                                            CraftEventFactory.handleBlockSpreadEvent(bukkitBlock, source, this, toLegacyData(this.getBlockData()));
        """);
        source.insert("before BlockVine/b(World, BlockPosition, IBlockData, Random)/call h", """
                                        // CraftBukkit end
        """);
        source.replace("head BlockVine/b(World, BlockPosition, IBlockData, Random)/block [29/33]", "tail BlockVine/b(World, BlockPosition, IBlockData, Random)/block [29/33]", """
                                            // CraftBukkit start - Call BlockSpreadEvent
                                            // world.setTypeAndData(blockposition2, iblockdata3, 2);
                                            org.bukkit.block.Block source = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                                            org.bukkit.block.Block bukkitBlock = world.getWorld().getBlockAt(blockposition2.getX(), blockposition2.getY(), blockposition2.getZ());
                                            CraftEventFactory.handleBlockSpreadEvent(bukkitBlock, source, this, toLegacyData(iblockdata3));
                                            // CraftBukkit end
        """);
    }
}
