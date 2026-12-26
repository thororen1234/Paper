package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockBamboo implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BlockBamboo/tick(IBlockData, WorldServer, BlockPosition, Random)/call get", "before BlockBamboo/tick(IBlockData, WorldServer, BlockPosition, Random)/i", """
                    if (random.nextInt(Math.max(1, (int) (100.0F / worldserver.spigotConfig.bambooModifier) * 3)) == 0 && worldserver.isEmpty(blockposition.up()) && worldserver.getLightLevel(blockposition.up(), 0) >= 9) { // Spigot
        """);
        source.replace("before BlockBamboo/tick(IBlockData, WorldServer, BlockPosition, Random)/less_than", "before BlockBamboo/tick(IBlockData, WorldServer, BlockPosition, Random)/call a", """
                        if (i < worldserver.paperConfig.bambooMaxHeight) { // Paper
        """);
        source.replace("before BlockBamboo/a(IBlockAccess, BlockPosition, IBlockData, boolean)/plus", "tail BlockBamboo/a(IBlockAccess, BlockPosition, IBlockData, boolean)", """
                return i + j + 1 < ((World) iblockaccess).paperConfig.bambooMaxHeight && (Integer) iblockaccess.getType(blockposition.up(i)).get(BlockBamboo.f) != 1; // Paper
        """);
        source.replace("before BlockBamboo/a(WorldServer, Random, BlockPosition, IBlockData)/if", "before BlockBamboo/a(WorldServer, Random, BlockPosition, IBlockData)/return", """
                    if (k >= worldserver.paperConfig.bambooMaxHeight || !iblockdata1.a(Blocks.BAMBOO) || (Integer) iblockdata1.get(BlockBamboo.f) == 1 || !worldserver.isEmpty(blockposition1.up())) { // CraftBukkit - If the BlockSpreadEvent was cancelled, we have no bamboo here // Paper - Configurable cactus bamboo and reed growth heights
        """);
        source.insert("after BlockBamboo/a(IBlockData, World, BlockPosition, Random, int)/blockpropertybamboosize", """
                boolean shouldUpdateOthers = false; // CraftBukkit
        """);
        source.replace("head BlockBamboo/a(IBlockData, World, BlockPosition, Random, int)/block [5/6]", "tail BlockBamboo/a(IBlockData, World, BlockPosition, Random, int)/block [5/6]", """
                                // CraftBukkit start - moved down
                                // world.setTypeAndData(blockposition.down(), (IBlockData) iblockdata1.set(BlockBamboo.e, BlockPropertyBambooSize.SMALL), 3);
                                // world.setTypeAndData(blockposition1, (IBlockData) iblockdata2.set(BlockBamboo.e, BlockPropertyBambooSize.NONE), 3);
                                shouldUpdateOthers = true;
                                // CraftBukkit end
        """);
        source.replace("after BlockBamboo/a(IBlockData, World, BlockPosition, Random, int)/j", "after BlockBamboo/a(IBlockData, World, BlockPosition, Random, int)/k", """
                int k = (i < world.paperConfig.bambooMinHeight || random.nextFloat() >= 0.25F) && i != (world.paperConfig.bambooMaxHeight - 1) ? 0 : 1; // Paper
        """);
        source.replace("before BlockBamboo/a(IBlockData, World, BlockPosition, Random, int)/call up", "tail BlockBamboo/a(IBlockData, World, BlockPosition, Random, int)", """
                // CraftBukkit start
                if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(world, blockposition, blockposition.up(), (IBlockData) ((IBlockData) ((IBlockData) this.getBlockData().set(BlockBamboo.d, j)).set(BlockBamboo.e, blockpropertybamboosize)).set(BlockBamboo.f, k), 3)) {
                    if (shouldUpdateOthers) {
                        world.setTypeAndData(blockposition.down(), (IBlockData) iblockdata1.set(BlockBamboo.e, BlockPropertyBambooSize.SMALL), 3);
                        world.setTypeAndData(blockposition1, (IBlockData) iblockdata2.set(BlockBamboo.e, BlockPropertyBambooSize.NONE), 3);
                    }
                }
                // CraftBukkit end
        """);
        source.replace("BlockBamboo/a(IBlockAccess, BlockPosition)/plus", """
                for (i = 0; i < ((World) iblockaccess).paperConfig.bambooMaxHeight && iblockaccess.getType(blockposition.up(i + 1)).a(Blocks.BAMBOO); ++i) { // Paper
        """);
        source.replace("BlockBamboo/b(IBlockAccess, BlockPosition)/plus", """
                for (i = 0; i < ((World) iblockaccess).paperConfig.bambooMaxHeight && iblockaccess.getType(blockposition.down(i + 1)).a(Blocks.BAMBOO); ++i) { // Paper
        """);
    }
}
