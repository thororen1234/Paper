package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RedStoneWireBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before RedStoneWireBlock/updatePowerStrength(Level, BlockPos, BlockState, Orientation, boolean)", """
            // Paper start - Optimize redstone (Eigencraft)
            // The bulk of the new functionality is found in RedstoneWireTurbo.java
            io.papermc.paper.redstone.RedstoneWireTurbo turbo = new io.papermc.paper.redstone.RedstoneWireTurbo(this);

            /*
             * Modified version of pre-existing updateSurroundingRedstone, which is called from
             * this.neighborChanged and a few other methods in this class.
             * Note: Added 'source' argument so as to help determine direction of information flow
             */
            private void updateSurroundingRedstone(Level worldIn, BlockPos pos, BlockState state, @Nullable Orientation orientation, boolean blockAdded) {
                if (worldIn.paperConfig().misc.redstoneImplementation == io.papermc.paper.configuration.WorldConfiguration.Misc.RedstoneImplementation.EIGENCRAFT) {
                    // since 24w33a the source pos is no longer given, but instead an Orientation parameter
                    // when this is not null, it can be used to find the source pos, which the turbo uses
                    // to find the direction of information flow
                    BlockPos source = null;
                    if (orientation != null) {
                        source = pos.relative(orientation.getFront().getOpposite());
                    }
                    turbo.updateSurroundingRedstone(worldIn, pos, state, source);
                    return;
                }
                updatePowerStrength(worldIn, pos, state, orientation, blockAdded);
            }

            /*
             * This method computes a wire's target strength and updates the given block state.
             * It uses the DefaultRedstoneWireEvaluator for this, which is identical to code
             * that was present in this class prior to the introduction of the experimental redstone
             * changes in 24w33a.
             * The previous implementation of this method in this patch had optimizations that have
             * not been relevant since 1.13, thus it has been greatly simplified.
             */
            public BlockState calculateCurrentChanges(Level level, BlockPos pos, BlockState state) {
                int oldPower = state.getValue(POWER);
                int newPower = ((DefaultRedstoneWireEvaluator) evaluator).calculateTargetStrength(level, pos);
                if (oldPower != newPower) {
                    org.bukkit.event.block.BlockRedstoneEvent event = new org.bukkit.event.block.BlockRedstoneEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), oldPower, newPower);
                    level.getCraftServer().getPluginManager().callEvent(event);

                    newPower = event.getNewCurrent();

                    if (level.getBlockState(pos) == state) {
                        state = state.setValue(POWER, newPower);
                        // [Space Walker] suppress shape updates and emit those manually to
                        // bypass the new neighbor update stack.
                        if (level.setBlock(pos, state, Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_CLIENTS)) {
                            turbo.updateNeighborShapes(level, pos, state);
                        }
                    }
                }
                return state;
            }
            // Paper end

        """);
        source.replace("RedStoneWireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/null_literal", """
                    // Paper start - optimize redstone - replace call to updatePowerStrength
                    if (level.paperConfig().misc.redstoneImplementation == io.papermc.paper.configuration.WorldConfiguration.Misc.RedstoneImplementation.ALTERNATE_CURRENT) {
                        level.getWireHandler().onWireAdded(pos, state); // Alternate Current
                    } else {
                        this.updateSurroundingRedstone(level, pos, state, null, true); // Vanilla/Eigencraft
                    }
                    // Paper end - optimize redstone
        """);
        source.replace("RedStoneWireBlock/onRemove(BlockState, Level, BlockPos, BlockState, boolean)/null_literal", """
                        // Paper start - optimize redstone - replace call to updatePowerStrength
                        if (level.paperConfig().misc.redstoneImplementation == io.papermc.paper.configuration.WorldConfiguration.Misc.RedstoneImplementation.ALTERNATE_CURRENT) {
                            level.getWireHandler().onWireRemoved(pos, state); // Alternate Current
                        } else {
                            this.updateSurroundingRedstone(level, pos, state, null, false); // Vanilla/Eigencraft
                        }
                        // Paper end - optimize redstone
        """);
        source.insert("before RedStoneWireBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/not_equal_to", """
                    // Paper start - optimize redstone (Alternate Current)
                    // Alternate Current handles breaking of redstone wires in the WireHandler.
                    if (level.paperConfig().misc.redstoneImplementation == io.papermc.paper.configuration.WorldConfiguration.Misc.RedstoneImplementation.ALTERNATE_CURRENT) {
                        level.getWireHandler().onWireUpdated(pos, state, orientation);
                    } else
                        // Paper end - optimize redstone (Alternate Current)
        """);
        source.replace("RedStoneWireBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/use orientation", """
                            this.updateSurroundingRedstone(level, pos, state, orientation, false); // Paper - Optimize redstone (Eigencraft)
        """);
    }
}
