package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockFluids implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.14.4 {
        source.replace("BlockFluids/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)/call p", """
                    world.getFluidTickList().a(blockposition, iblockdata.p().getType(), this.getFlowSpeed(world, blockposition)); // Paper
        """);
        source.insert("after BlockFluids/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)",
        //?} else {
        /*source.replace("BlockFluids/onPlace(IBlockData, World, BlockPosition, IBlockData)/call c", """
                    world.getFluidTickList().a(blockposition, iblockdata.s().c(), this.getFlowSpeed(world, blockposition)); // Paper
        """);
        source.insert("after BlockFluids/onPlace(IBlockData, World, BlockPosition, IBlockData)",
        *///?}
            """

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
        //? if >= 1.14.4 {
        source.replace("BlockFluids/doPhysics(IBlockData, World, BlockPosition, Block, BlockPosition, boolean)/call p", """
                    world.getFluidTickList().a(blockposition, iblockdata.p().getType(), this.getFlowSpeed(world, blockposition)); // Paper
        """);
        source.replace("after BlockFluids/a(World, BlockPosition, IBlockData)/call isSource", "before BlockFluids/a(World, BlockPosition, IBlockData)/return [1/3]",
        //?} else {
        /*source.replace("BlockFluids/doPhysics(IBlockData, World, BlockPosition, Block, BlockPosition)/call c", """
                    world.getFluidTickList().a(blockposition, iblockdata.s().c(), this.getFlowSpeed(world, blockposition)); // Paper
        """);
        source.replace("after BlockFluids/a(World, BlockPosition, IBlockData)/call d", "before BlockFluids/a(World, BlockPosition, IBlockData)/return [1/3]",
        *///?}
            """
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
