package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockRedstoneWire implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access ImmutableMap", """
        import com.destroystokyo.paper.PaperConfig;
        import com.destroystokyo.paper.util.RedstoneWireTurbo;
        """);
        source.insert("before BlockRedstoneWire", """
        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit

        """);
        source.replace("after BlockRedstoneWire/g", "after BlockRedstoneWire/i", """
            private boolean h = true; public final boolean canProvidePower() { return this.h; } public final void setCanProvidePower(boolean value) { this.h = value; } // Paper - OBFHELPER
            private final Set<BlockPosition> i = Sets.newHashSet(); private Set<BlockPosition> getBlocksNeedingUpdate() { return this.i; } // Paper - OBFHELPER
        """);
        source.insert("before BlockRedstoneWire/a(World, BlockPosition, IBlockData)", """
            // Paper start - Optimize redstone
            // The bulk of the new functionality is found in RedstoneWireTurbo.java
            RedstoneWireTurbo turbo = new RedstoneWireTurbo(this);

            /*
             * Modified version of pre-existing updateSurroundingRedstone, which is called from
             * this.neighborChanged and a few other methods in this class.
             * Note: Added 'source' argument so as to help determine direction of information flow
             */
            private IBlockData updateSurroundingRedstone(World worldIn, BlockPosition pos, IBlockData state, BlockPosition source) {
                if (worldIn.paperConfig.useEigencraftRedstone) {
                    return turbo.updateSurroundingRedstone(worldIn, pos, state, source);
                }
                return a(worldIn, pos, state);
            }

            /*
             * Slightly modified method to compute redstone wire power levels from neighboring blocks.
             * Modifications cut the number of power level changes by about 45% from vanilla, and this
             * optimization synergizes well with the breadth-first search implemented in
             * RedstoneWireTurbo.
             * Note:  RedstoneWireTurbo contains a faster version of this code.
             * Note:  Made this public so that RedstoneWireTurbo can access it.
             */
            public IBlockData calculateCurrentChanges(World worldIn, BlockPosition pos1, BlockPosition pos2, IBlockData state) {
                IBlockData iblockstate = state;
                int i = state.get(POWER).intValue();
                int j = 0;
                j = this.getPower(j, worldIn.getType(pos2));
                this.setCanProvidePower(false);
                int k = worldIn.isBlockIndirectlyGettingPowered(pos1);
                this.setCanProvidePower(true);

                if (!worldIn.paperConfig.useEigencraftRedstone) {
                    // This code is totally redundant to if statements just below the loop.
                    if (k > 0 && k > j - 1) {
                        j = k;
                    }
                }

                int l = 0;

                // The variable 'k' holds the maximum redstone power value of any adjacent blocks.
                // If 'k' has the highest level of all neighbors, then the power level of this
                // redstone wire will be set to 'k'.  If 'k' is already 15, then nothing inside the
                // following loop can affect the power level of the wire.  Therefore, the loop is
                // skipped if k is already 15.
                if (!worldIn.paperConfig.useEigencraftRedstone || k < 15) {
                    for (EnumDirection enumfacing : EnumDirection.EnumDirectionLimit.HORIZONTAL) {
                        BlockPosition blockpos = pos1.shift(enumfacing);
                        boolean flag = blockpos.getX() != pos2.getX() || blockpos.getZ() != pos2.getZ();

                        if (flag) {
                            l = this.getPower(l, worldIn.getType(blockpos));
                        }

                        if (worldIn.getType(blockpos).isOccluding(worldIn, blockpos) && !worldIn.getType(pos1.up()).isOccluding(worldIn, pos1)) {
                            if (flag && pos1.getY() >= pos2.getY()) {
                                l = this.getPower(l, worldIn.getType(blockpos.up()));
                            }
                        } else if (!worldIn.getType(blockpos).isOccluding(worldIn, blockpos) && flag && pos1.getY() <= pos2.getY()) {
                            l = this.getPower(l, worldIn.getType(blockpos.down()));
                        }
                    }
                }

                if (!worldIn.paperConfig.useEigencraftRedstone) {
                    // The old code would decrement the wire value only by 1 at a time.
                    if (l > j) {
                        j = l - 1;
                    } else if (j > 0) {
                        --j;
                    } else {
                        j = 0;
                    }

                    if (k > j - 1) {
                        j = k;
                    }
                } else {
                    // The new code sets this RedstoneWire block's power level to the highest neighbor
                    // minus 1.  This usually results in wire power levels dropping by 2 at a time.
                    // This optimization alone has no impact on update order, only the number of updates.
                    j = l - 1;

                    // If 'l' turns out to be zero, then j will be set to -1, but then since 'k' will
                    // always be in the range of 0 to 15, the following if will correct that.
                    if (k > j) j = k;
                }

                if (i != j) {
                    state = state.set(POWER, Integer.valueOf(j));

                    if (worldIn.getType(pos1) == iblockstate) {
                        worldIn.setTypeAndData(pos1, state, 2);
                    }

                    if (!worldIn.paperConfig.useEigencraftRedstone) {
                        // The new search algorithm keeps track of blocks needing updates in its own data structures,
                        // so only add anything to blocksNeedingUpdate if we're using the vanilla update algorithm.
                        this.getBlocksNeedingUpdate().add(pos1);

                        for (EnumDirection enumfacing1 : EnumDirection.values()) {
                            this.getBlocksNeedingUpdate().add(pos1.shift(enumfacing1));
                        }
                    }
                }

                return state;
            }
            // Paper end
        """);
        source.insert("before BlockRedstoneWire/b(World, BlockPosition, IBlockData)/not_equal_to", """
                // CraftBukkit start
                if (i != l) {
                    BlockRedstoneEvent event = new BlockRedstoneEvent(world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), i, l);
                    world.getServer().getPluginManager().callEvent(event);

                    l = event.getNewCurrent();
                }
                // CraftBukkit end

        """);
        source.replace("after BlockRedstoneWire/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)/not_equal_to", "before BlockRedstoneWire/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)/iterator", """
                    this.updateSurroundingRedstone(world, blockposition, iblockdata, null); // Paper - Optimize redstone
        """);
        source.replace("before BlockRedstoneWire/remove(IBlockData, World, BlockPosition, IBlockData, boolean)/call a [1/4]", "before BlockRedstoneWire/remove(IBlockData, World, BlockPosition, IBlockData, boolean)/iterator", """
                        this.updateSurroundingRedstone(world, blockposition, iblockdata, null); // Paper - Optimize redstone
        """);
        source.replace("after BlockRedstoneWire/doPhysics(IBlockData, World, BlockPosition, Block, BlockPosition, boolean)/call canPlace", "after BlockRedstoneWire/doPhysics(IBlockData, World, BlockPosition, Block, BlockPosition, boolean)/use this", """
                        this.updateSurroundingRedstone(world, blockposition, iblockdata, blockposition1); // Paper - Optimize redstone
        """);
    }
}
