package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockSweetBerryBush implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        // CraftBukkit end
        """);
        //? if >= 1.15.2 {
        source.replace("before BlockSweetBerryBush/tick(IBlockData, WorldServer, BlockPosition, Random)/if", "after BlockSweetBerryBush/tick(IBlockData, WorldServer, BlockPosition, Random)/plus", """
                if (i < 3 && random.nextInt(Math.max(1, (int) (100.0F / worldserver.spigotConfig.sweetBerryModifier) * 5)) == 0 && worldserver.getLightLevel(blockposition.up(), 0) >= 9) { // Spigot
                    CraftEventFactory.handleBlockGrowEvent(worldserver, blockposition, (IBlockData) iblockdata.set(BlockSweetBerryBush.a, i + 1), 2); // CraftBukkit
        """);
        //?} else {
        /*source.replace("before BlockSweetBerryBush/tick(IBlockData, World, BlockPosition, Random)/if", "after BlockSweetBerryBush/tick(IBlockData, World, BlockPosition, Random)/plus", """
                if (i < 3 && world.random.nextInt(Math.max(1, (int) (100.0F / world.spigotConfig.sweetBerryModifier) * 5)) == 0 && world.getLightLevel(blockposition.up(), 0) >= 9) { // Spigot
                    CraftEventFactory.handleBlockGrowEvent(world, blockposition, (IBlockData) iblockdata.set(BlockSweetBerryBush.a, i + 1), 2); // CraftBukkit
        """);
        *///?}
        source.insert("before BlockSweetBerryBush/a(IBlockData, World, BlockPosition, Entity)/float_literal", """
                            CraftEventFactory.blockDamage = CraftBlock.at(world, blockposition); // CraftBukkit
        """);
        source.insert("after BlockSweetBerryBush/a(IBlockData, World, BlockPosition, Entity)/float_literal", """
                            CraftEventFactory.blockDamage = null; // CraftBukkit
        """);
    }
}
