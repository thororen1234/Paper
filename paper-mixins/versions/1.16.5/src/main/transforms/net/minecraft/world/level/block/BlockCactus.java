package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCactus implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access VoxelShapeCollision", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("before BlockCactus/tick(IBlockData, WorldServer, BlockPosition, Random)/less_than", "before BlockCactus/tick(IBlockData, WorldServer, BlockPosition, Random)/j", """
                    if (i < worldserver.paperConfig.cactusMaxHeight) { // Paper - Configurable growth height
        """);
        source.replace("before BlockCactus/tick(IBlockData, WorldServer, BlockPosition, Random)/equal_to", "before BlockCactus/tick(IBlockData, WorldServer, BlockPosition, Random)/iblockdata1", """
                        if (j >= (byte) range(3, ((100.0F / worldserver.spigotConfig.cactusModifier) * 15) + 0.5F, 15)) { // Spigot
                            CraftEventFactory.handleBlockGrowEvent(worldserver, blockposition1, this.getBlockData()); // CraftBukkit
        """);
        source.insert("head BlockCactus/a(IBlockData, World, BlockPosition, Entity)/block", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, blockposition)).callEvent()) { return; } // Paper
                CraftEventFactory.blockDamage = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()); // CraftBukkit
        """);
        source.insert("tail BlockCactus/a(IBlockData, World, BlockPosition, Entity)", """
                CraftEventFactory.blockDamage = null; // CraftBukkit
        """);
    }
}
