package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockItem/place(BlockPlaceContext)/if [3/10]", """
                        final org.bukkit.block.BlockState oldBlockstate = blockstate != null ? blockstate : org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(blockactioncontext1.getLevel(), blockactioncontext1.getClickedPos()); // Paper
        """);
        source.insert("after BlockItem/place(BlockPlaceContext)/call updateBlockStateFromTag", """
                                // Paper start - reset block on exception
                                try {
        """);
        source.insert("before BlockItem/place(BlockPlaceContext)/call setPlacedBy", """
                                } catch (Exception e) {
                                    oldBlockstate.update(true, false);
                                    if (entityhuman instanceof ServerPlayer player) {
                                        org.apache.logging.log4j.LogManager.getLogger().error("Player {} tried placing invalid block", player.getScoreboardName(), e);
                                        player.getBukkitEntity().kickPlayer("Packet processing error");
                                        return InteractionResult.FAIL;
                                    }
                                    throw e; // Rethrow exception if not placed by a player
                                }
                                // Paper end
        """);
        source.insert("before BlockItem/place(BlockPlaceContext)/call updateInventory", """
                                            ((ServerPlayer) entityhuman).connection.send(new net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket(world, blockposition.below())); // Paper - update block below
        """);
        source.replace("before BlockItem/canPlace(BlockPlaceContext, BlockState)/defaultReturn", "before BlockItem/canPlace(BlockPlaceContext, BlockState)/player", """
                Level world = context.getLevel(); // Paper
                boolean defaultReturn = (!this.mustSurvive() || state.canSurvive(context.getLevel(), context.getClickedPos())) && world.checkEntityCollision(state, entityhuman, voxelshapecollision, context.getClickedPos(), true); // Paper
        """);
    }
}
