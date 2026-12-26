package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access phys", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.craftbukkit.block.data.CraftBlockData;
        import org.bukkit.event.block.BlockCanBuildEvent;
        // CraftBukkit end
        """);
        source.insert("after BlockItem/place(BlockPlaceContext)/placementState", """
                        // CraftBukkit start - special case for handling block placement with water lilies and snow buckets
                        org.bukkit.block.BlockState bukkitState = null;
                        if (this instanceof PlaceOnWaterBlockItem || this instanceof SolidBucketItem) {
                            bukkitState = org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(blockPlaceContext.getLevel(), blockPlaceContext.getClickedPos());
                        }
                        final org.bukkit.block.BlockState oldBukkitState = bukkitState != null ? bukkitState : org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(blockPlaceContext.getLevel(), blockPlaceContext.getClickedPos()); // Paper - Reset placed block on exception
                        // CraftBukkit end

        """);
        source.insert("before BlockItem/place(BlockPlaceContext)/call updateCustomBlockEntityTag", """
                                // Paper start - Reset placed block on exception
                                try {
        """);
        source.insert("before BlockItem/place(BlockPlaceContext)/call setPlacedBy", """
                                } catch (Exception ex) {
                                    oldBukkitState.update(true, false);
                                    if (player instanceof ServerPlayer serverPlayer) {
                                        org.apache.logging.log4j.LogManager.getLogger().error("Player {} tried placing invalid block", player.getScoreboardName(), ex);
                                        serverPlayer.getBukkitEntity().kickPlayer("Packet processing error");
                                        return InteractionResult.FAIL;
                                    }
                                    throw ex; // Rethrow exception if not placed by a player
                                }
                                // Paper end - Reset placed block on exception
        """);
        source.insert("before BlockItem/place(BlockPlaceContext)/instance_of", """
                                // CraftBukkit start
                                if (bukkitState != null) {
                                    org.bukkit.event.block.BlockPlaceEvent placeEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPlaceEvent((net.minecraft.server.level.ServerLevel) level, player, blockPlaceContext.getHand(), bukkitState, clickedPos.getX(), clickedPos.getY(), clickedPos.getZ());
                                    if (placeEvent != null && (placeEvent.isCancelled() || !placeEvent.canBuild())) {
                                        bukkitState.update(true, false);

                                        // Paper - if the event is called here, the inventory should be updated
                                        player.containerMenu.sendAllDataToRemote(); // SPIGOT-4541
                                        return InteractionResult.FAIL;
                                    }
                                }
                                // CraftBukkit end
        """);
        source.insert("before BlockItem/place(BlockPlaceContext)/call playSound", """
                            if (player == null) // Paper - Fix block place logic; reintroduce this for the dispenser (i.e the shulker)
        """);
        source.replace("before BlockItem/canPlace(BlockPlaceContext, BlockState)/return", "tail BlockItem/canPlace(BlockPlaceContext, BlockState)", """
                // CraftBukkit start
                Level world = context.getLevel(); // Paper - Cancel hit for vanished players
                boolean canBuild = (!this.mustSurvive() || state.canSurvive(world, context.getClickedPos())) && world.checkEntityCollision(state, player, collisionContext, context.getClickedPos(), true); // Paper - Cancel hit for vanished players
                org.bukkit.entity.Player bukkitPlayer = (context.getPlayer() instanceof ServerPlayer) ? (org.bukkit.entity.Player) context.getPlayer().getBukkitEntity() : null;

                BlockCanBuildEvent event = new BlockCanBuildEvent(CraftBlock.at(world, context.getClickedPos()), bukkitPlayer, CraftBlockData.fromData(state), canBuild, org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(context.getHand())); // Paper - Expose hand in BlockCanBuildEvent
                world.getCraftServer().getPluginManager().callEvent(event);

                return event.isBuildable();
                // CraftBukkit end
        """);
        source.replace("BlockItem/updateCustomBlockEntityTag(Level, Player, BlockPos, ItemStack)/use player", """
                            if (!type.onlyOpCanSetNbt() || player != null && (player.canUseGameMasterBlocks() || (player.getAbilities().instabuild && player.getBukkitEntity().hasPermission("minecraft.nbt.place")))) { // Spigot - add permission
        """);
    }
}
