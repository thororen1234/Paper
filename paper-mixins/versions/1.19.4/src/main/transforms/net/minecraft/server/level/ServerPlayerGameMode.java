package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerPlayerGameMode implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ServerPlayerGameMode/LOGGER", "after ServerPlayerGameMode/level", """
            public ServerLevel level; // Paper - Anti-Xray - protected -> public
        """);
        source.insert("after ServerPlayerGameMode/lastSentState", """
            public boolean captureSentBlockEntities = false; // Paper
            public boolean capturedBlockEntity = false; // Paper
        """);
        source.insert("head ServerPlayerGameMode/changeGameModeForPlayer(GameType)", """
                // Paper end
                PlayerGameModeChangeEvent event = this.changeGameModeForPlayer(gameMode, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.UNKNOWN, null);
                return event == null ? false : event.isCancelled();
            }
            public PlayerGameModeChangeEvent changeGameModeForPlayer(GameType gameMode, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause cause, net.kyori.adventure.text.Component cancelMessage) {
                // Paper end
        """);
        source.replace("after ServerPlayerGameMode/changeGameModeForPlayer(GameType)/equal_to", "tail ServerPlayerGameMode/changeGameModeForPlayer(GameType)/block [2/4]", """
                    return null; // Paper
        """);
        source.replace("ServerPlayerGameMode/changeGameModeForPlayer(GameType)/event", """
                    PlayerGameModeChangeEvent event = new PlayerGameModeChangeEvent(this.player.getBukkitEntity(), GameMode.getByValue(gameMode.getId()), cause, cancelMessage); // Paper
        """);
        source.replace("after ServerPlayerGameMode/changeGameModeForPlayer(GameType)/call isCancelled", "tail ServerPlayerGameMode/changeGameModeForPlayer(GameType)/block [4/4]", """
                        return event; // Paper
        """);
        source.replace("before ServerPlayerGameMode/changeGameModeForPlayer(GameType)/call setGameModeForPlayer", "before ServerPlayerGameMode/changeGameModeForPlayer(GameType)/call onUpdateAbilities", """
                    this.setGameModeForPlayer(gameMode, this.gameModeForPlayer); // Paper - Fix MC-259571
        """);
        source.replace("after ServerPlayerGameMode/changeGameModeForPlayer(GameType)/call updateSleepingPlayerList", "tail ServerPlayerGameMode/changeGameModeForPlayer(GameType)/block [3/4]", """
                    return event; // Paper
        """);
        source.replace("head ServerPlayerGameMode/tick()/block [2/8]", "head ServerPlayerGameMode/tick()/block [3/8]", """
                    iblockdata = this.level.getBlockStateIfLoaded(this.delayedDestroyPos); // Paper
                    if (iblockdata == null || iblockdata.isAir()) { // Paper
        """);
        source.replace("head ServerPlayerGameMode/tick()/block [6/8]", "before ServerPlayerGameMode/tick()/if [5/5]", """
                    // Paper start - don't want to do same logic as above, return instead
                    iblockdata = this.level.getBlockStateIfLoaded(this.destroyPos);
                    if (iblockdata == null) {
                        this.isDestroyingBlock = false;
                        return;
                    }
                    // Paper end
        """);
        source.insert("after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/call atCenterOf", """
                    if (true) return; // Paper - Don't notify if unreasonably far away
        """);
        source.replace("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/tileentity [1/2]", "after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/if [4/25]", """
                            capturedBlockEntity = true; // Paper - send block entity after predicting
        """);
        source.insert("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/call send [4/13]", """
                            // Paper start - brute force neighbor blocks for any attached blocks
                            for (Direction dir : Direction.values()) {
                                this.player.connection.send(new ClientboundBlockUpdatePacket(level, pos.relative(dir)));
                            }
                            // Paper end
        """);
        source.replace("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/tileentity [2/2]", "after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/if [6/25]", """
                            capturedBlockEntity = true; // Paper - send block entity after predicting
        """);
        source.replace("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/use Objects", "before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/call debug", """
                        if (!Objects.equals(this.destroyPos, pos) && !BlockPos.ZERO.equals(this.destroyPos)) { // Paper
        """);
        source.replace("after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/call debug", "tail ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/block [30/30]", """
                            BlockState type = this.level.getBlockStateIfLoaded(this.destroyPos); // Paper - don't load unloaded chunks for stale records here
                            if (type != null) this.level.destroyBlockProgress(this.player.getId(), this.destroyPos, -1);
                            if (type != null) this.debugLogging(pos, true, sequence, "aborted mismatched destroying");
                            this.destroyPos = BlockPos.ZERO; // Paper
        """);
        source.insert("tail ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)", """

                this.level.chunkPacketBlockController.onPlayerLeftClickBlock(this, pos, action, direction, worldHeight, sequence); // Paper - Anti-Xray
        """);
        source.insert("before ServerPlayerGameMode/destroyBlock(BlockPos)/tileentity [1/2]", """
                        if (!captureSentBlockEntities) { // Paper - Toggle this location for capturing as this is used for api
        """);
        source.insert("after ServerPlayerGameMode/destroyBlock(BlockPos)/if [6/14]", """
                        } else {capturedBlockEntity = true;} // Paper end
        """);
        source.replace("before ServerPlayerGameMode/destroyBlock(BlockPos)/call canUseGameMasterBlocks", "before ServerPlayerGameMode/destroyBlock(BlockPos)/int_literal", """
                    if (block instanceof GameMasterBlock && !this.player.canUseGameMasterBlocks() && !(block instanceof net.minecraft.world.level.block.CommandBlock && (this.player.isCreative() && this.player.getBukkitEntity().hasPermission("minecraft.commandblock")))) { // Paper - command block permission
        """);
        source.insert("before ServerPlayerGameMode/destroyBlock(BlockPos)/if [12/15]", """
                        ItemStack mainHandStack = null; // Paper
                        boolean isCorrectTool = false; // Paper
        """);
        source.insert("after ServerPlayerGameMode/destroyBlock(BlockPos)/flag1", """
                            mainHandStack = itemstack1; // Paper
                            isCorrectTool = flag1; // Paper
        """);
        source.insert("before ServerPlayerGameMode/destroyBlock(BlockPos)/if [14/15]", """
                        java.util.List<net.minecraft.world.entity.item.ItemEntity> itemsToDrop = level.captureDrops; // Paper - store current list
                        level.captureDrops = null; // Paper - Remove this earlier so that we can actually drop stuff
        """);
        source.replace("ServerPlayerGameMode/destroyBlock(BlockPos)/call handleBlockDropItemEvent", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDropItemEvent(bblock, state, this.player, itemsToDrop); // Paper - use stored ref
        """);
        source.replace("after ServerPlayerGameMode/destroyBlock(BlockPos)/if [13/14]", "after ServerPlayerGameMode/destroyBlock(BlockPos)/assignment [4/4]", """
                        //world.captureDrops = null; // Paper - move up
        """);
        source.replace("ServerPlayerGameMode/destroyBlock(BlockPos)/call getExpToDrop", """
                            iblockdata.getBlock().popExperience(this.level, pos, event.getExpToDrop(), this.player); // Paper
        """);
        source.insert("after ServerPlayerGameMode/destroyBlock(BlockPos)/if [14/14]", """
                        // Paper start - trigger after items are dropped (check impls of block#playerDestroy)
                        if (mainHandStack != null) {
                            if (flag && isCorrectTool && event.isDropItems() && block instanceof net.minecraft.world.level.block.BeehiveBlock && tileentity instanceof net.minecraft.world.level.block.entity.BeehiveBlockEntity beehiveBlockEntity) { // simulates the guard on block#playerDestroy above
                                CriteriaTriggers.BEE_NEST_DESTROYED.trigger(player, iblockdata, mainHandStack, beehiveBlockEntity.getOccupantCount());
                            }
                        }
                        // Paper end
        """);
        source.insert("after ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/cancelledBlock", """
                boolean cancelledItem = false; // Paper - correctly handle items on cooldown
        """);
        source.replace("after ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/call isOnCooldown", "tail ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/block [4/18]", """
                    cancelledItem = true; // Paper - correctly handle items on cooldown
        """);
        source.replace("ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/event", """
                PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, blockposition, hitResult.getDirection(), stack, cancelledBlock, cancelledItem, hand, hitResult.getLocation()); // Paper
        """);
        source.insert("tail ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/block [8/18]", """
                    // Paper start  - extend Player Interact cancellation // TODO: consider merging this into the extracted method
                    } else if (iblockdata.getBlock() instanceof net.minecraft.world.level.block.StructureBlock) {
                        player.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerClosePacket(this.player.containerMenu.containerId));
                    } else if (iblockdata.getBlock() instanceof net.minecraft.world.level.block.CommandBlock) {
                        player.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerClosePacket(this.player.containerMenu.containerId));
        """);
        source.insert("before ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/call updateInventory", """
                    // Paper end - extend Player Interact cancellation
        """);
    }
}
