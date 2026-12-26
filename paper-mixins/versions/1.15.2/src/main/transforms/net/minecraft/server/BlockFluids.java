package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockFluids implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BlockFluids/b(IBlockData, WorldServer, BlockPosition, Random)/block", "tail BlockFluids/b(IBlockData, WorldServer, BlockPosition, Random)", """
                iblockdata.getFluid().b(worldserver, blockposition, random); // Paper - avoid getType call
        """);
        source.replace("BlockFluids/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)/type_cast", """
                    world.getFluidTickList().a(blockposition, iblockdata.getFluid().getType(), this.getFlowSpeed(world, blockposition)); // Paper
        """);
        source.insert("after BlockFluids/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)", """

            // Paper start - Get flow speed. Throttle if its water and flowing adjacent to lava
            public int getFlowSpeed(World world, BlockPosition blockposition) {
                if (this.material == Material.WATER) {
                    if (
                        world.getMaterialIfLoaded(blockposition.north(1)) == Material.LAVA ||
                        world.getMaterialIfLoaded(blockposition.south(1)) == Material.LAVA ||
                        world.getMaterialIfLoaded(blockposition.west(1)) == Material.LAVA ||
                        world.getMaterialIfLoaded(blockposition.east(1)) == Material.LAVA
                    ) {
                        return world.paperConfig.waterOverLavaFlowSpeed;
                    }
                }
                return this.a(world);
            }
            // Paper end

        """);
        source.replace("BlockFluids/doPhysics(IBlockData, World, BlockPosition, Block, BlockPosition, boolean)/type_cast", """
                    world.getFluidTickList().a(blockposition, iblockdata.getFluid().getType(), this.getFlowSpeed(world, blockposition)); // Paper
        """);
        source.replace("after BlockFluids/a(World, BlockPosition, IBlockData)/call isSource", "before BlockFluids/a(World, BlockPosition, IBlockData)/return [1/3]", """
                            // CraftBukkit start
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(world, blockposition, Blocks.OBSIDIAN.getBlockData())) {
                                this.fizz(world, blockposition);
                            }
                            // CraftBukkit end
        """);
        source.replace("after BlockFluids/a(World, BlockPosition, IBlockData)/float_literal", "before BlockFluids/a(World, BlockPosition, IBlockData)/return [2/3]", """
                            // CraftBukkit start
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(world, blockposition, Blocks.COBBLESTONE.getBlockData())) {
                                this.fizz(world, blockposition);
                            }
                            // CraftBukkit end
        """);
    }
}
