package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockNetherWart implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockNetherWart/b(World, BlockPosition, IBlockData, Random)/if", "before BlockNetherWart/b(World, BlockPosition, IBlockData, Random)/plus",
        //? if >= 1.9.4 {
            """
                if (i < 3 && random.nextInt(Math.max(1, (int) (100.0F / world.spigotConfig.wartModifier) * 10)) == 0) { // Spigot
        """);
        //?} else {
        /*    """
                if (i < 3 && random.nextInt(Math.max(1, (int) world.growthOdds / world.spigotConfig.wartModifier * 10)) == 0) { // Spigot
        """);
        *///?}
        source.replace("after BlockNetherWart/b(World, BlockPosition, IBlockData, Random)/plus", "after BlockNetherWart/b(World, BlockPosition, IBlockData, Random)/call setTypeAndData", """
                    // world.setTypeAndData(blockposition, iblockdata, 2); // CraftBukkit
                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this, toLegacyData(iblockdata)); // CraftBukkit
        """);
    }
}
