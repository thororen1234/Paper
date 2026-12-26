package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockStem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.9.4 {
            "after use javax",
            //?} else {
            /*"after access Random",
            *///?}
            """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        //? if >= 1.9.4 {
        source.replace("after BlockStem/b(World, BlockPosition, IBlockData, Random)/call b", "before BlockStem/b(World, BlockPosition, IBlockData, Random)/f", """
                if (world.isLightLevel(blockposition.up(), 9)) { // Paper
        """);
        //?}
        source.replace("before BlockStem/b(World, BlockPosition, IBlockData, Random)/divide", "before BlockStem/b(World, BlockPosition, IBlockData, Random)/i",
        //? if >= 1.9.4 {
            """
                    if (random.nextInt((int) ((100.0F / (this == Blocks.PUMPKIN_STEM ? world.spigotConfig.pumpkinModifier : world.spigotConfig.melonModifier)) * (25.0F / f)) + 1) == 0) { // Spigot
        """);
        //?} else {
        /*    """
                    if (random.nextInt((int) (world.growthOdds / (this == Blocks.PUMPKIN_STEM? world.spigotConfig.pumpkinModifier : world.spigotConfig.melonModifier) * (25.0F / f)) + 1) == 0) { // Spigot
        """);
        *///?}
        source.replace("after BlockStem/b(World, BlockPosition, IBlockData, Random)/call set", "after BlockStem/b(World, BlockPosition, IBlockData, Random)/call setTypeAndData", """
                            // world.setTypeAndData(blockposition, iblockdata, 2); // CraftBukkit
                            CraftEventFactory.handleBlockGrowEvent(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this, toLegacyData(iblockdata)); // CraftBukkit
        """);
        source.replace("after BlockStem/b(World, BlockPosition, IBlockData, Random)/conditional_or", "after BlockStem/b(World, BlockPosition, IBlockData, Random)/call getBlockData", """
                                // world.setTypeUpdate(blockposition, this.blockFruit.getBlockData()); // CraftBukkit
                                CraftEventFactory.handleBlockGrowEvent(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this.blockFruit, 0); // CraftBukkit
        """);
        source.replace("before BlockStem/g(World, BlockPosition, IBlockData)/call set", "tail BlockStem/g(World, BlockPosition, IBlockData)", """
                // world.setTypeAndData(blockposition, iblockdata.set(BlockStem.AGE, Integer.valueOf(Math.min(7, i))), 2);
                CraftEventFactory.handleBlockGrowEvent(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this, Math.min(7, i)); // CraftBukkit
        """);
    }
}
