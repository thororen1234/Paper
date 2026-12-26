package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCrops implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access VoxelShapeCollision", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("before BlockCrops/tick(IBlockData, WorldServer, BlockPosition, Random)/divide", "after BlockCrops/tick(IBlockData, WorldServer, BlockPosition, Random)/call setAge", """
                        // Spigot start
                        int modifier;
                        if (this == Blocks.BEETROOTS) {
                            modifier = worldserver.spigotConfig.beetrootModifier;
                        } else if (this == Blocks.CARROTS) {
                            modifier = worldserver.spigotConfig.carrotModifier;
                        } else if (this == Blocks.POTATOES) {
                            modifier = worldserver.spigotConfig.potatoModifier;
                        } else {
                            modifier = worldserver.spigotConfig.wheatModifier;
                        }

                        if (random.nextInt((int) ((100.0F / modifier) * (25.0F / f)) + 1) == 0) {
                            // Spigot end
                            CraftEventFactory.handleBlockGrowEvent(worldserver, blockposition, this.setAge(i + 1), 2); // CraftBukkit
        """);
        source.replace("before BlockCrops/a(World, BlockPosition, IBlockData)/call setAge", "tail BlockCrops/a(World, BlockPosition, IBlockData)", """
                CraftEventFactory.handleBlockGrowEvent(world, blockposition, this.setAge(i), 2); // CraftBukkit
        """);
        source.replace("before BlockCrops/a(IBlockData, World, BlockPosition, Entity)/if", "after BlockCrops/a(IBlockData, World, BlockPosition, Entity)/instance_of", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, blockposition)).callEvent()) { return; } // Paper
                if (entity instanceof EntityRavager && !CraftEventFactory.callEntityChangeBlockEvent(entity, blockposition, Blocks.AIR.getBlockData(), !world.getGameRules().getBoolean(GameRules.MOB_GRIEFING)).isCancelled()) { // CraftBukkit
        """);
    }
}
