package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RedStoneWireBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before RedStoneWireBlock/updatePowerStrength(Level, BlockPos, BlockState)", """
            // Paper start - Optimize redstone (Eigencraft)
            // The bulk of the new functionality is found in RedstoneWireTurbo.java
            com.destroystokyo.paper.util.RedstoneWireTurbo turbo = new com.destroystokyo.paper.util.RedstoneWireTurbo(this);

            /*
             * Modified version of pre-existing updateSurroundingRedstone, which is called from
             * this.neighborChanged and a few other methods in this class.
             * Note: Added 'source' argument so as to help determine direction of information flow
             */
            private void updateSurroundingRedstone(Level worldIn, BlockPos pos, BlockState state, BlockPos source) {
                if (worldIn.paperConfig().misc.redstoneImplementation == io.papermc.paper.configuration.WorldConfiguration.Misc.RedstoneImplementation.EIGENCRAFT) {
                    turbo.updateSurroundingRedstone(worldIn, pos, state, source);
                    return;
                }
                updatePowerStrength(worldIn, pos, state);
            }

            /*
             * Slightly modified method to compute redstone wire power levels from neighboring blocks.
             * Modifications cut the number of power level changes by about 45% from vanilla, and this
             * optimization synergizes well with the breadth-first search implemented in
             * RedstoneWireTurbo.
             * Note:  RedstoneWireTurbo contains a faster version of this code.
             * Note:  Made this public so that RedstoneWireTurbo can access it.
             */
            public BlockState calculateCurrentChanges(Level worldIn, BlockPos pos1, BlockPos pos2, BlockState state) {
                BlockState iblockstate = state;
                int i = state.getValue(POWER);
                int j = 0;
                j = this.getPower(j, worldIn.getBlockState(pos2));
                this.shouldSignal = false;
                int k = worldIn.getBestNeighborSignal(pos1);
                this.shouldSignal = true;

                if (worldIn.paperConfig().misc.redstoneImplementation == io.papermc.paper.configuration.WorldConfiguration.Misc.RedstoneImplementation.VANILLA) {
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
                if (worldIn.paperConfig().misc.redstoneImplementation == io.papermc.paper.configuration.WorldConfiguration.Misc.RedstoneImplementation.VANILLA || k < 15) {
                    for (Direction enumfacing : Direction.Plane.HORIZONTAL) {
                        BlockPos blockpos = pos1.relative(enumfacing);
                        boolean flag = blockpos.getX() != pos2.getX() || blockpos.getZ() != pos2.getZ();

                        if (flag) {
                            l = this.getPower(l, worldIn.getBlockState(blockpos));
                        }

                        if (worldIn.getBlockState(blockpos).isRedstoneConductor(worldIn, blockpos) && !worldIn.getBlockState(pos1.above()).isRedstoneConductor(worldIn, pos1)) {
                            if (flag && pos1.getY() >= pos2.getY()) {
                                l = this.getPower(l, worldIn.getBlockState(blockpos.above()));
                            }
                        } else if (!worldIn.getBlockState(blockpos).isRedstoneConductor(worldIn, blockpos) && flag && pos1.getY() <= pos2.getY()) {
                            l = this.getPower(l, worldIn.getBlockState(blockpos.below()));
                        }
                    }
                }

                if (worldIn.paperConfig().misc.redstoneImplementation == io.papermc.paper.configuration.WorldConfiguration.Misc.RedstoneImplementation.VANILLA) {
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
                    org.bukkit.event.block.BlockRedstoneEvent event = new org.bukkit.event.block.BlockRedstoneEvent(org.bukkit.craftbukkit.block.CraftBlock.at(worldIn, pos1), i, j);
                    worldIn.getCraftServer().getPluginManager().callEvent(event);

                    j = event.getNewCurrent();
                    state = state.setValue(POWER, j);

                    if (worldIn.getBlockState(pos1) == iblockstate) {
                        // [Space Walker] suppress shape updates and emit those manually to
                        // bypass the new neighbor update stack.
                        if (worldIn.setBlock(pos1, state, Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_CLIENTS))
                            turbo.updateNeighborShapes(worldIn, pos1, state);
                    }
                }

                return state;
            }
            // Paper end

        """);
        source.insert("before RedStoneWireBlock/getWireSignal(BlockState)", """
            private int getPower(int min, BlockState iblockdata) { return Math.max(min, getWireSignal(iblockdata)); } // Paper - Optimize redstone
        """);
        source.replace("after RedStoneWireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/call is", "before RedStoneWireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/iterator", """
                    // Paper start - optimize redstone - replace call to updatePowerStrength
                    if (world.paperConfig().misc.redstoneImplementation == io.papermc.paper.configuration.WorldConfiguration.Misc.RedstoneImplementation.ALTERNATE_CURRENT) {
                        world.getWireHandler().onWireAdded(pos); // Alternate Current
                    } else {
                        this.updateSurroundingRedstone(world, pos, state, null); // vanilla/Eigencraft
                    }
                    // Paper end - optimize redstone
        """);
        source.replace("RedStoneWireBlock/onRemove(BlockState, Level, BlockPos, BlockState, boolean)/call updatePowerStrength", """
                        // Paper start - optimize redstone - replace call to updatePowerStrength
                        if (world.paperConfig().misc.redstoneImplementation == io.papermc.paper.configuration.WorldConfiguration.Misc.RedstoneImplementation.ALTERNATE_CURRENT) {
                            world.getWireHandler().onWireRemoved(pos, state); // Alternate Current
                        } else {
                            this.updateSurroundingRedstone(world, pos, state, null); // vanilla/Eigencraft
                        }
                        // Paper end - optimize redstone
        """);
        source.insert("before RedStoneWireBlock/neighborChanged(BlockState, Level, BlockPos, Block, BlockPos, boolean)/call canSurvive", """
                    // Paper start - optimize redstone (Alternate Current)
                    // Alternate Current handles breaking of redstone wires in the WireHandler.
                    if (world.paperConfig().misc.redstoneImplementation == io.papermc.paper.configuration.WorldConfiguration.Misc.RedstoneImplementation.ALTERNATE_CURRENT) {
                        world.getWireHandler().onWireUpdated(pos);
                    } else
                    // Paper end - optimize redstone (Alternate Current)
        """);
        source.replace("after RedStoneWireBlock/neighborChanged(BlockState, Level, BlockPos, Block, BlockPos, boolean)/call canSurvive", "after RedStoneWireBlock/neighborChanged(BlockState, Level, BlockPos, Block, BlockPos, boolean)/call updatePowerStrength", """
                        this.updateSurroundingRedstone(world, pos, state, sourcePos); // Paper - Optimize redstone (Eigencraft)
        """);
    }
}
