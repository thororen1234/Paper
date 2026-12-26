package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockSponge implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Material", """

        // CraftBukkit start
        import java.util.List;
        import org.bukkit.craftbukkit.block.CraftBlockState;
        import org.bukkit.craftbukkit.util.BlockStateListPopulator;
        import org.bukkit.event.block.SpongeAbsorbEvent;
        // CraftBukkit end
        """);
        source.insert("after BlockSponge/b(World, BlockPosition)/i", """
                BlockStateListPopulator blockList = new BlockStateListPopulator(world); // CraftBukkit - Use BlockStateListPopulator
        """);
        source.replace("after BlockSponge/b(World, BlockPosition)/call shift", "after BlockSponge/b(World, BlockPosition)/fluid", """
                        // CraftBukkit start
                        IBlockData iblockdata = blockList.getType(blockposition2);
                        Fluid fluid = blockList.getFluid(blockposition2);
                        // CraftBukkit end
        """);
        source.replace("BlockSponge/b(World, BlockPosition)/not_equal_to", """
                            if (iblockdata.getBlock() instanceof IFluidSource && ((IFluidSource) iblockdata.getBlock()).removeFluid(blockList, blockposition2, iblockdata) != FluidTypes.EMPTY) { // CraftBukkit
        """);
        source.replace("after BlockSponge/b(World, BlockPosition)/use BlockFluids", "after BlockSponge/b(World, BlockPosition)/int_literal [6/13]", """
                                blockList.setTypeAndData(blockposition2, Blocks.AIR.getBlockData(), 3); // CraftBukkit
        """);
        source.replace("after BlockSponge/b(World, BlockPosition)/equal_to", "after BlockSponge/b(World, BlockPosition)/tileentity", """
                                // CraftBukkit start
                                // TileEntity tileentity = iblockdata.getBlock().isTileEntity() ? world.getTileEntity(blockposition2) : null;
        """);
        source.replace("before BlockSponge/b(World, BlockPosition)/use a", "after BlockSponge/b(World, BlockPosition)/int_literal [9/13]", """
                                // a(iblockdata, (GeneratorAccess) world, blockposition2, tileentity);
                                blockList.setTypeAndData(blockposition2, Blocks.AIR.getBlockData(), 3);
                                // CraftBukkit end
        """);
        source.insert("after BlockSponge/b(World, BlockPosition)/while_loop", """
                // CraftBukkit start
                List<CraftBlockState> blocks = blockList.getList(); // Is a clone
                if (!blocks.isEmpty()) {
                    final org.bukkit.block.Block bblock = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());

                    SpongeAbsorbEvent event = new SpongeAbsorbEvent(bblock, (List<org.bukkit.block.BlockState>) (List) blocks);
                    world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return false;
                    }

                    for (CraftBlockState block : blocks) {
                        BlockPosition blockposition2 = block.getPosition();
                        IBlockData iblockdata = world.getType(blockposition2);
                        Fluid fluid = world.getFluid(blockposition2);
                        Material material = iblockdata.getMaterial();

                        if (fluid.a(TagsFluid.WATER)) {
                            if (iblockdata.getBlock() instanceof IFluidSource && ((IFluidSource) iblockdata.getBlock()).removeFluid(blockList, blockposition2, iblockdata) != FluidTypes.EMPTY) {
                                // NOP
                            } else if (iblockdata.getBlock() instanceof BlockFluids) {
                                // NOP
                            } else if (material == Material.WATER_PLANT || material == Material.REPLACEABLE_WATER_PLANT) {
                                TileEntity tileentity = iblockdata.getBlock().isTileEntity() ? world.getTileEntity(blockposition2) : null;
                                // Paper start
                                if (block.getHandle().getMaterial() == Material.AIR) {
                                    dropNaturally(iblockdata, world, blockposition2, tileentity);
                                }
                                // Paper end
                            }
                        }
                        world.setTypeAndData(blockposition2, block.getHandle(), block.getFlag());
                    }
                }
                // CraftBukkit end
        """);
    }
}
