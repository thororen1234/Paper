package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockItem/place(BlockPlaceContext)/call getPlacementState", """
                final org.bukkit.block.BlockState previousState = org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(updatedPlaceContext.getLevel(), updatedPlaceContext.getClickedPos()); // Paper - Reset placed block on exception
        """);
        source.insert("before BlockItem/place(BlockPlaceContext)/call is", """
                java.util.function.UnaryOperator<InteractionResult.PaperSuccessContext> context = c -> c.placedBlockAt(pos.immutable()); // Paper - track placed block position from block item
        """);
        source.replace("before BlockItem/place(BlockPlaceContext)/call updateCustomBlockEntityTag", "after BlockItem/place(BlockPlaceContext)/call updateBlockEntityComponents", """
                    // Paper start - Reset placed block on exception
                    try {
                        updateCustomBlockEntityTag(level, player, pos, itemStack);
                        updateBlockEntityComponents(level, pos, itemStack);
                    } catch (Exception ex) {
                        ((org.bukkit.craftbukkit.block.CraftBlockState) previousState).revertPlace(false);
                        if (player instanceof ServerPlayer serverPlayer) {
                            net.minecraft.server.MinecraftServer.LOGGER.warn("Player {} tried placing invalid block", player.getScoreboardName(), ex);
                            serverPlayer.connection.disconnect(net.minecraft.network.chat.Component.literal("Packet processing error"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION);
                            return InteractionResult.FAIL;
                        }
                        throw ex; // Rethrow exception if not placed by a player
                    }
                    // Paper end - Reset placed block on exception
        """);
        if (source.version().equals("26.3")) {
            source.insert("before BlockItem/place(BlockPlaceContext)/instance_of", """
                        // CraftBukkit start - special case for handling block placement with water lilies, frog spawn and snow buckets
                        if (player != null && (this instanceof PlaceOnWaterBlockItem || this instanceof SolidBucketItem)) {
                            org.bukkit.event.block.BlockPlaceEvent placeEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPlaceEvent((net.minecraft.server.level.ServerLevel) level, player, updatedPlaceContext.getHand(), previousState, pos);
                            if (placeEvent.isCancelled() || !placeEvent.canBuild()) {
                                ((org.bukkit.craftbukkit.block.CraftBlockState) previousState).revertPlace(false);

                                player.containerMenu.forceHeldSlot(updatedPlaceContext.getHand());
                                return InteractionResult.FAIL;
                            }
                        }
                        // CraftBukkit end
            """);
            source.insert("before BlockItem/place(BlockPlaceContext)/call getPitch", """
                    if (player == null) // Paper - Fix block place logic; reintroduce this for the dispenser (i.e the shulker)
            """);
        } else {
            source.insert("before BlockItem/place(BlockPlaceContext)/instance_of", """
                        // CraftBukkit start - special case for handling block placement with water lilies, frog spawn and snow buckets
                        if (player != null && (this instanceof PlaceOnFluidBlockItem || this instanceof SolidBucketItem)) {
                            org.bukkit.event.block.BlockPlaceEvent placeEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPlaceEvent((net.minecraft.server.level.ServerLevel) level, player, updatedPlaceContext.getHand(), previousState, pos);
                            if (placeEvent.isCancelled() || !placeEvent.canBuild()) {
                                ((org.bukkit.craftbukkit.block.CraftBlockState) previousState).revertPlace(false);

                                player.containerMenu.forceHeldSlot(updatedPlaceContext.getHand());
                                return InteractionResult.FAIL;
                            }
                        }
                        // CraftBukkit end
            """);
            source.insert("before BlockItem/place(BlockPlaceContext)/call pitch", """
                        if (player == null) // Paper - Fix block place logic; reintroduce this for the dispenser (i.e the shulker)
            """);
        }
        source.replace("BlockItem/place(BlockPlaceContext)/access SUCCESS", "        return InteractionResult.SUCCESS.configurePaper(context); // Paper\n");
        source.replace("BlockItem/canPlace(BlockPlaceContext, BlockState)/conditional_and", """
                // CraftBukkit start
                Level world = context.getLevel(); // Paper - Cancel hit for vanished players
                boolean canBuild = (!this.mustSurvive() || stateForPlacement.canSurvive(world, context.getClickedPos()))
                    && world.checkEntityCollision(stateForPlacement, player, CollisionContext.placementContext(player), context.getClickedPos(), true); // Paper - Cancel hit for vanished players
                org.bukkit.entity.Player bukkitPlayer = (context.getPlayer() instanceof ServerPlayer) ? (org.bukkit.entity.Player) context.getPlayer().getBukkitEntity() : null;

                org.bukkit.event.block.BlockCanBuildEvent event = new org.bukkit.event.block.BlockCanBuildEvent(
                    org.bukkit.craftbukkit.block.CraftBlock.at(world, context.getClickedPos()), bukkitPlayer,
                    stateForPlacement.asBlockData(), canBuild, org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(context.getHand())
                );
                world.getCraftServer().getPluginManager().callEvent(event);

                return event.isBuildable();
                // CraftBukkit end
        """);
        source.replace("BlockItem/updateCustomBlockEntityTag(Level, Player, BlockPos, ItemStack)/call onlyOpCanSetNbt", """
                        if (!type.onlyOpCanSetNbt() || player != null && (player.canUseGameMasterBlocks() || (player.getAbilities().instabuild && player.getBukkitEntity().hasPermission("minecraft.nbt.place")))) { // Spigot - add permission
        """);
    }
}
