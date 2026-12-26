package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCactus implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Random", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("before BlockCactus/b(World, BlockPosition, IBlockData, Random)/less_than", "before BlockCactus/b(World, BlockPosition, IBlockData, Random)/j",
        //? if >= 1.9.4 {
            """
                    if (i < world.paperConfig.cactusMaxHeight) { // Paper - Configurable growth height
        """);
        //?} else {
        /*    """
                    if (i < world.paperSpigotConfig.cactusMaxHeight) { // PaperSpigot - Configurable max growth height for cactus blocks) {
        """);
        *///?}
        source.replace("before BlockCactus/b(World, BlockPosition, IBlockData, Random)/if [3/3]", "before BlockCactus/b(World, BlockPosition, IBlockData, Random)/iblockdata1",
        //? if >= 1.9.4 {
            """
                        if (j >= (byte) range(3, ((100.0F / world.spigotConfig.cactusModifier) * 15) + 0.5F, 15)) { // Spigot
                            // world.setTypeUpdate(blockposition1, this.getBlockData()); // CraftBukkit
        """);
        //?} else {
        /*    """
                        if (j >= (byte) range(3, (world.growthOdds / world.spigotConfig.cactusModifier * 15) + 0.5F, 15)) { // Spigot
                            // world.setTypeUpdate(blockposition1, this.getBlockData()); // CraftBukkit
        """);
        *///?}
        source.insert("before BlockCactus/b(World, BlockPosition, IBlockData, Random)/int_literal [5/6]", """
                            CraftEventFactory.handleBlockGrowEvent(world, blockposition1.getX(), blockposition1.getY(), blockposition1.getZ(), this, 0); // CraftBukkit
        """);
        source.insert("head BlockCactus/a(World, BlockPosition, IBlockData, Entity)", """
                CraftEventFactory.blockDamage = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()); // CraftBukkit
        """);
        source.insert("tail BlockCactus/a(World, BlockPosition, IBlockData, Entity)", """
                CraftEventFactory.blockDamage = null; // CraftBukkit
        """);
    }
}
