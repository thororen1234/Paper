package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockMycel implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        // CraftBukkit start
        import org.bukkit.block.BlockState;
        import org.bukkit.craftbukkit.util.CraftMagicNumbers;
        import org.bukkit.event.block.BlockFadeEvent;
        import org.bukkit.event.block.BlockSpreadEvent;
        // CraftBukkit end
        """);
        source.replace("BlockMycel/b(World, BlockPosition, IBlockData, Random)/call set", """
                        // CraftBukkit start
                        // world.setTypeUpdate(blockposition, Blocks.DIRT.getBlockData().set(BlockDirt.VARIANT, EnumDirtVariant.DIRT));
                        org.bukkit.World bworld = world.getWorld();
                        BlockState blockState = bworld.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()).getState();
                        blockState.setType(CraftMagicNumbers.getMaterial(Blocks.DIRT));

                        BlockFadeEvent event = new BlockFadeEvent(blockState.getBlock(), blockState);
                        world.getServer().getPluginManager().callEvent(event);

                        if (!event.isCancelled()) {
                            blockState.update(true);
                        }
                        // CraftBukkit end
        """);
        source.replace("BlockMycel/b(World, BlockPosition, IBlockData, Random)/i", """
                            for (int i = 0; i < Math.min(4, Math.max(20, (int) (4 * 100F / world.growthOdds))); ++i) { // Spigot
        """);
        source.replace("after BlockMycel/b(World, BlockPosition, IBlockData, Random)/equal_to", "after BlockMycel/b(World, BlockPosition, IBlockData, Random)/use this", """
                                    // CraftBukkit start
                                    // world.setTypeUpdate(blockposition1, this.getBlockData());
                                    org.bukkit.World bworld = world.getWorld();
                                    BlockState blockState = bworld.getBlockAt(blockposition1.getX(), blockposition1.getY(), blockposition1.getZ()).getState();
                                    blockState.setType(CraftMagicNumbers.getMaterial(this));

                                    BlockSpreadEvent event = new BlockSpreadEvent(blockState.getBlock(), bworld.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), blockState);
                                    world.getServer().getPluginManager().callEvent(event);

                                    if (!event.isCancelled()) {
                                        blockState.update(true);
                                    }
                                    // CraftBukkit end
        """);
    }
}
