package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockBamboo implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.15.2 {
        source.replace("after BlockBamboo/tick(IBlockData, WorldServer, BlockPosition, Random)/call get", "before BlockBamboo/tick(IBlockData, WorldServer, BlockPosition, Random)/i", """
                    if (worldserver.paperConfig.fixZeroTickInstantGrowFarms && !randomTick) return; // Paper - fix MC-113809
                    if (random.nextInt(Math.max(1, (int) (100.0F / worldserver.spigotConfig.bambooModifier) * 3)) == 0 && worldserver.isEmpty(blockposition.up()) && worldserver.getLightLevel(blockposition.up(), 0) >= 9) { // Spigot
        """);
        //?} else {
        /*source.replace("after BlockBamboo/tick(IBlockData, World, BlockPosition, Random)/call get", "before BlockBamboo/tick(IBlockData, World, BlockPosition, Random)/i", """
                    if (world.paperConfig.fixZeroTickInstantGrowFarms && !randomTick) return; // Paper - fix MC-113809
                    if (world.random.nextInt(Math.max(1, (int) (100.0F / world.spigotConfig.bambooModifier) * 3)) == 0 && world.isEmpty(blockposition.up()) && world.getLightLevel(blockposition.up(), 0) >= 9) { // Spigot
        """);
        *///?}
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
    }
}
