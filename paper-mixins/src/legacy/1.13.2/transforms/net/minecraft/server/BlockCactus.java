package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCactus implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Random", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        //? if >= 1.14.4 {
        source.insert("before BlockCactus/tick(IBlockData, World, BlockPosition, Random)/call up", """
                    if (world.paperConfig.fixZeroTickInstantGrowFarms && !randomTick) return; // Paper - fix MC-113809
        """);
        source.replace("before BlockCactus/tick(IBlockData, World, BlockPosition, Random)/less_than", "before BlockCactus/tick(IBlockData, World, BlockPosition, Random)/j",
        //?} else {
        /*source.replace("before BlockCactus/a(IBlockData, World, BlockPosition, Random)/less_than", "before BlockCactus/a(IBlockData, World, BlockPosition, Random)/j",
        *///?}
            """
                    if (i < world.paperConfig.cactusMaxHeight) { // Paper - Configurable growth height
        """);
        source.replace(
            //? if >= 1.14.4 {
            "before BlockCactus/tick(IBlockData, World, BlockPosition, Random)/if [4/4]", "before BlockCactus/tick(IBlockData, World, BlockPosition, Random)/iblockdata1",
            //?} else {
            /*"before BlockCactus/a(IBlockData, World, BlockPosition, Random)/if [4/4]", "before BlockCactus/a(IBlockData, World, BlockPosition, Random)/iblockdata1",
            *///?}
            """
                            if (j >= (byte) range(3, ((100.0F / world.spigotConfig.cactusModifier) * 15) + 0.5F, 15)) { // Spigot
                                CraftEventFactory.handleBlockGrowEvent(world, blockposition1, this.getBlockData()); // CraftBukkit
        """);
        source.insert(
            //? if >= 1.14.4 {
            "head BlockCactus/a(IBlockData, World, BlockPosition, Entity)/block",
            //?} else {
            /*"head BlockCactus/a(IBlockData, World, BlockPosition, Entity)",
            *///?}
            """
                CraftEventFactory.blockDamage = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()); // CraftBukkit
        """);
        source.insert("tail BlockCactus/a(IBlockData, World, BlockPosition, Entity)", """
                CraftEventFactory.blockDamage = null; // CraftBukkit
        """);
    }
}
