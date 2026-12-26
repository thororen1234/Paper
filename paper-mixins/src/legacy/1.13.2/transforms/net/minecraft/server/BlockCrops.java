package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCrops implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        //? if >= 1.14.4 {
        source.replace("before BlockCrops/tick(IBlockData, World, BlockPosition, Random)/divide", "after BlockCrops/tick(IBlockData, World, BlockPosition, Random)/call setAge",
        //?} else {
        /*source.replace("before BlockCrops/a(IBlockData, World, BlockPosition, Random)/call up", "before BlockCrops/a(IBlockData, World, BlockPosition, Random)/i", """
                if (world.isLightLevel(blockposition.up(), 9)) { // Paper
        """);
        source.replace("before BlockCrops/a(IBlockData, World, BlockPosition, Random)/divide", "after BlockCrops/a(IBlockData, World, BlockPosition, Random)/call setAge",
        *///?}
            """
                        // Spigot start
                        int modifier;
                        if (this == Blocks.BEETROOTS) {
                            modifier = world.spigotConfig.beetrootModifier;
                        } else if (this == Blocks.CARROTS) {
                            modifier = world.spigotConfig.carrotModifier;
                        } else if (this == Blocks.POTATOES) {
                            modifier = world.spigotConfig.potatoModifier;
                        } else {
                            modifier = world.spigotConfig.wheatModifier;
                        }

                        if (random.nextInt((int) ((100.0F / modifier) * (25.0F / f)) + 1) == 0) {
                            // Spigot end
                            CraftEventFactory.handleBlockGrowEvent(world, blockposition, this.setAge(i + 1), 2); // CraftBukkit
        """);
        source.replace("before BlockCrops/a(World, BlockPosition, IBlockData)/call setAge", "tail BlockCrops/a(World, BlockPosition, IBlockData)", """
                CraftEventFactory.handleBlockGrowEvent(world, blockposition, this.setAge(i), 2); // CraftBukkit
        """);
        //? if >= 1.14.4 {
        source.replace("before BlockCrops/a(IBlockData, World, BlockPosition, Entity)/if", "before BlockCrops/a(IBlockData, World, BlockPosition, Entity)/call b", """
                if (entity instanceof EntityRavager && !CraftEventFactory.callEntityChangeBlockEvent(entity, blockposition, Blocks.AIR.getBlockData(), !world.getGameRules().getBoolean(GameRules.MOB_GRIEFING)).isCancelled()) { // CraftBukkit
        """);
        //?}
    }
}
