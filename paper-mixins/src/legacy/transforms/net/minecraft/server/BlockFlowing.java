package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockFlowing implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Set", """

        // CraftBukkit start
        import org.bukkit.block.BlockFace;
        import org.bukkit.event.block.BlockFromToEvent;
        // CraftBukkit end
        """);
        source.insert("head BlockFlowing/b(World, BlockPosition, IBlockData, Random)", """
                // CraftBukkit start
                org.bukkit.World bworld = world.getWorld();
                org.bukkit.Server server = world.getServer();
                org.bukkit.block.Block source = bworld == null ? null : bworld.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                // CraftBukkit end
        """);
        source.replace("BlockFlowing/b(World, BlockPosition, IBlockData, Random)/j", """
                int j = this.getFlowSpeed(world, blockposition); // Paper
        """);
        source.replace("BlockFlowing/b(World, BlockPosition, IBlockData, Random)/not_equal_to", """
                    if (!world.paperConfig.fastDrainLava && this.material == Material.LAVA && i < 8 && i1 < 8 && i1 > i && random.nextInt(4) != 0) { // Paper
        """);
        source.replace("before BlockFlowing/b(World, BlockPosition, IBlockData, Random)/if [11/17]", "before BlockFlowing/b(World, BlockPosition, IBlockData, Random)/call setAir", """
                        if (i1 < 0 || canFastDrain(world, blockposition)) { // Paper - Fast draining
        """);
        source.replace("BlockFlowing/b(World, BlockPosition, IBlockData, Random)/call applyPhysics", """
                            // Paper start - Optimize draining
                            world.e(blockposition.west(), this);
                            world.e(blockposition.east(), this);
                            world.e(blockposition.up(), this);
                            world.e(blockposition.north(), this);
                            world.e(blockposition.south(), this);
                            // Paper end
        """);
        source.insert("before BlockFlowing/b(World, BlockPosition, IBlockData, Random)/iblockdata2", """
                if (world.getType(blockposition).getBlock().getBlockData().getMaterial() != material) return; // Paper - Stop updating flowing block if material has changed
        """);
        source.insert("after BlockFlowing/b(World, BlockPosition, IBlockData, Random)/call h", """
                    if (!canFlowTo(world, source, BlockFace.DOWN)) { return; } // Paper
                    // CraftBukkit start - Send "down" to the server
                    BlockFromToEvent event = new BlockFromToEvent(source, BlockFace.DOWN);
                    if (server != null) {
                        server.getPluginManager().callEvent(event);
                    }
                    if (!event.isCancelled()) {
        """);
        source.insert("before BlockFlowing/b(World, BlockPosition, IBlockData, Random)/call g", """
                    }
                    // CraftBukkit end
        """);
        source.replace("BlockFlowing/b(World, BlockPosition, IBlockData, Random)/use enumdirection1", """
                        // CraftBukkit start
                        if (!canFlowTo(world, source, org.bukkit.craftbukkit.block.CraftBlock.notchToBlockFace(enumdirection1))) { continue; } // Paper
                        BlockFromToEvent event = new BlockFromToEvent(source, org.bukkit.craftbukkit.block.CraftBlock.notchToBlockFace(enumdirection1));
                        if (server != null) {
                            server.getPluginManager().callEvent(event);
                        }

                        if (!event.isCancelled()) {
                            this.flow(world, blockposition.shift(enumdirection1), world.getType(blockposition.shift(enumdirection1)), k);
                        }
                        // CraftBukkit end
        """);
        source.insert("before BlockFlowing/flow(World, BlockPosition, IBlockData, int)", """
            // Paper start
            private boolean canFlowTo(World world, org.bukkit.block.Block source, BlockFace face) {
                return source.getWorld().isChunkLoaded((source.getX() + face.getModX()) >> 4, (source.getZ() + face.getModZ()) >> 4);
            }
            // Paper end

        """);
        source.replace("head BlockFlowing/flow(World, BlockPosition, IBlockData, int)", "after BlockFlowing/flow(World, BlockPosition, IBlockData, int)/call h", """
                if (/*world.isLoaded(blockposition) &&*/ this.h(world, blockposition, iblockdata)) { // CraftBukkit - add isLoaded check // Paper - Already checked before we get here for isLoaded
        """);
        source.replace("after BlockFlowing/onPlace(World, BlockPosition, IBlockData)/call e", "after BlockFlowing/onPlace(World, BlockPosition, IBlockData)/call a", """
                    world.a(blockposition, (Block) this, this.getFlowSpeed(world, blockposition)); // Paper
        """);
        source.insert("tail BlockFlowing", """

            // Paper start
            /**
             * Paper - Get flow speed. Throttle if its water and flowing adjacent to lava
             */
            public int getFlowSpeed(World world, BlockPosition blockposition) {
                if (this.material == Material.LAVA) {
                    return world.worldProvider.m() ? world.paperConfig.lavaFlowSpeedNether : world.paperConfig.lavaFlowSpeedNormal;
                }
                if (this.material == Material.WATER && (
                        world.getType(blockposition.north(1)).getBlock().material == Material.LAVA ||
                                world.getType(blockposition.south(1)).getBlock().material == Material.LAVA ||
                                world.getType(blockposition.west(1)).getBlock().material == Material.LAVA ||
                                world.getType(blockposition.east(1)).getBlock().material == Material.LAVA)) {
                    return world.paperConfig.waterOverLavaFlowSpeed;
                }
                return super.a(world);
            }

            private int getFluidLevel(IBlockAccess iblockaccess, BlockPosition blockposition) {
                return iblockaccess.getType(blockposition).getMaterial() == this.material ? iblockaccess.getType(blockposition).get(BlockFluids.LEVEL) : -1;
            }

            /**
             * Paper - Data check method for fast draining
             */
            public int getData(World world, BlockPosition position) {
                int data = this.getFluidLevel((IBlockAccess) world, position);
                return data < 8 ? data : 0;
            }

            /**
             * Paper - Checks surrounding blocks to determine if block can be fast drained
             */
            public boolean canFastDrain(World world, BlockPosition position) {
                boolean result = false;
                int data = getData(world, position);
                if (this.material == Material.WATER) {
                    if (world.paperConfig.fastDrainWater) {
                        result = true;
                        if (getData(world, position.down()) < 0) {
                            result = false;
                        } else if (world.getType(position.north()).getBlock().getBlockData().getMaterial() == Material.WATER && getData(world, position.north()) < data) {
                            result = false;
                        } else if (world.getType(position.south()).getBlock().getBlockData().getMaterial() == Material.WATER && getData(world, position.south()) < data) {
                            result = false;
                        } else if (world.getType(position.west()).getBlock().getBlockData().getMaterial() == Material.WATER && getData(world, position.west()) < data) {
                            result = false;
                        } else if (world.getType(position.east()).getBlock().getBlockData().getMaterial() == Material.WATER && getData(world, position.east()) < data) {
                            result = false;
                        }
                    }
                } else if (this.material == Material.LAVA) {
                    if (world.paperConfig.fastDrainLava) {
                        result = true;
                        if (getData(world, position.down()) < 0 || world.getType(position.up()).getBlock().getBlockData().getMaterial() != Material.AIR) {
                            result = false;
                        } else if (world.getType(position.north()).getBlock().getBlockData().getMaterial() == Material.LAVA && getData(world, position.north()) < data) {
                            result = false;
                        } else if (world.getType(position.south()).getBlock().getBlockData().getMaterial() == Material.LAVA && getData(world, position.south()) < data) {
                            result = false;
                        } else if (world.getType(position.west()).getBlock().getBlockData().getMaterial() == Material.LAVA && getData(world, position.west()) < data) {
                            result = false;
                        } else if (world.getType(position.east()).getBlock().getBlockData().getMaterial() == Material.LAVA && getData(world, position.east()) < data) {
                            result = false;
                        }
                    }
                }
                return result;
            }
            // Paper end
        """);
    }
}
