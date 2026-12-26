package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerPlayerGameMode implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ServerPlayerGameMode/LOGGER", "after ServerPlayerGameMode/level", """
            public ServerLevel level; // Paper - Anti-Xray - protected -> public
        """);
        source.replace("after ServerPlayerGameMode/isDestroyingBlock", "before ServerPlayerGameMode/destroyPos", """
            private int destroyProgressStart; private long lastDigTime; // Paper - lag compensate block breaking
        """);
        source.replace("after ServerPlayerGameMode/delayedDestroyPos", "before ServerPlayerGameMode/lastSentState", """
            private int delayedTickStart; private long hasDestroyedTooFastStartTime; // Paper - lag compensate block breaking
        """);
        source.insert("after ServerPlayerGameMode/lastSentState", """

            // Paper start - lag compensate block breaking
            private int getTimeDiggingLagCompensate() {
                int lagCompensated = (int)((System.nanoTime() - this.lastDigTime) / (50L * 1000L * 1000L));
                int tickDiff = this.gameTicks - this.destroyProgressStart;
                return (com.destroystokyo.paper.PaperConfig.lagCompensateBlockBreaking && lagCompensated > (tickDiff + 1)) ? lagCompensated : tickDiff; // add one to ensure we don't lag compensate unless we need to
            }

            private int getTimeDiggingTooFastLagCompensate() {
                int lagCompensated = (int)((System.nanoTime() - this.hasDestroyedTooFastStartTime) / (50L * 1000L * 1000L));
                int tickDiff = this.gameTicks - this.delayedTickStart;
                return (com.destroystokyo.paper.PaperConfig.lagCompensateBlockBreaking && lagCompensated > (tickDiff + 1)) ? lagCompensated : tickDiff; // add one to ensure we don't lag compensate unless we need to
            }
            // Paper end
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
        source.replace("after ServerPlayerGameMode/changeGameModeForPlayer(GameType)/call setGameModeForPlayer", "tail ServerPlayerGameMode/changeGameModeForPlayer(GameType)/block [3/4]", """
                    return event; // Paper
        """);
        source.replace("head ServerPlayerGameMode/tick()/block [2/8]", "head ServerPlayerGameMode/tick()/block [3/8]", """
                    iblockdata = this.level.getBlockStateIfLoaded(this.delayedDestroyPos); // Paper
                    if (iblockdata == null || iblockdata.isAir()) { // Paper
        """);
        source.replace("ServerPlayerGameMode/tick()/f", """
                        float f = this.updateBlockBreakAnimation(iblockdata, this.delayedDestroyPos, this.getTimeDiggingTooFastLagCompensate()); // Paper - lag compensate destroying blocks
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
        source.replace("ServerPlayerGameMode/tick()/access destroyProgressStart", """
                        this.updateBlockBreakAnimation(iblockdata, this.destroyPos, this.getTimeDiggingLagCompensate()); // Paper - lag compensate destroying
        """);
        source.insert("after ServerPlayerGameMode/incrementDestroyProgress(BlockState, BlockPos, int)/j", """
                // Paper start - change i (startTime) to totalTime
                return this.updateBlockBreakAnimation(state, pos, j);
            }
            private float updateBlockBreakAnimation(BlockState state, BlockPos pos, int totalTime) {
                int j = totalTime;
                // Paper end
        """);
        source.insert("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int)/iblockdata", """
                    if (true) return; // Paper - Don't notify if unreasonably far away
        """);
        source.insert("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int)/call send [5/17]", """
                            // Paper start - brute force neighbor blocks for any attached blocks
                            for (Direction dir : Direction.values()) {
                                this.player.connection.send(new ClientboundBlockUpdatePacket(level, pos.relative(dir)));
                            }
                            // Paper end
        """);
        source.replace("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int)/assignment [3/16]", "before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int)/f", """
                        this.destroyProgressStart = this.gameTicks; this.lastDigTime = System.nanoTime(); // Paper - lag compensate block breaking
        """);
        source.replace("after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int)/call getId [1/4]", "before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int)/access lastSentState", """
                            if (!com.destroystokyo.paper.PaperConfig.lagCompensateBlockBreaking) this.player.connection.send(new ClientboundBlockBreakAckPacket(pos, this.level.getBlockState(pos), action, true, "actual start of destroying"));
        """);
        source.replace("ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int)/k", """
                            int k = this.getTimeDiggingLagCompensate(); // Paper - lag compensate block breaking
        """);
        source.replace("after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int)/access delayedDestroyPos", "after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int)/access delayedTickStart", """
                                    this.delayedTickStart = this.destroyProgressStart; this.hasDestroyedTooFastStartTime = this.lastDigTime; // Paper - lag compensate block breaking
        """);
        source.insert("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int)/call send [15/17]", """
                        // Paper start - this can cause clients on a lagging server to think they're not currently destroying a block
                        if (com.destroystokyo.paper.PaperConfig.lagCompensateBlockBreaking) {
                            this.player.connection.send(new ClientboundBlockUpdatePacket(this.level, pos));
                        } else {
        """);
        source.insert("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int)/access ABORT_DESTROY_BLOCK", """
                        }
                        // Paper end - this can cause clients on a lagging server to think they're not currently destroying a block
        """);
        source.replace("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int)/use Objects", "before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int)/call debug", """
                        if (!Objects.equals(this.destroyPos, pos) && !BlockPos.ZERO.equals(this.destroyPos)) {
        """);
        source.replace("after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int)/call debug", "tail ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int)/block [31/31]", """
                            BlockState type = this.level.getBlockStateIfLoaded(this.destroyPos); // Paper - don't load unloaded chunks for stale records here
                            if (type != null) this.level.destroyBlockProgress(this.player.getId(), this.destroyPos, -1); // Paper
                            if (type != null) this.player.connection.send(new ClientboundBlockBreakAckPacket(this.destroyPos, type, action, true, "aborted mismatched destroying")); // Paper
                            this.destroyPos = BlockPos.ZERO; // Paper
        """);
        source.replace("after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int)/call getId [4/4]", "after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int)/call send [17/17]", """
                        if (!com.destroystokyo.paper.PaperConfig.lagCompensateBlockBreaking) this.player.connection.send(new ClientboundBlockBreakAckPacket(pos, this.level.getBlockState(pos), action, true, "aborted destroying")); // Paper - this can cause clients on a lagging server to think they stopped destroying a block they're currently destroying
        """);
        source.insert("tail ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int)", """

                this.level.chunkPacketBlockController.onPlayerLeftClickBlock(this, pos, action, direction, worldHeight); // Paper - Anti-Xray
        """);
        source.insert("after ServerPlayerGameMode/destroyAndAck(BlockPos, ServerboundPlayerActionPacket.Action, String)/parenthesized", """
                    // Paper start - this can cause clients on a lagging server to think they're not currently destroying a block
                    if (com.destroystokyo.paper.PaperConfig.lagCompensateBlockBreaking) {
                        this.player.connection.send(new ClientboundBlockUpdatePacket(this.level, pos));
                    } else {
        """);
        source.insert("after ServerPlayerGameMode/destroyAndAck(BlockPos, ServerboundPlayerActionPacket.Action, String)/boolean_literal", """
                    }
                    // Paper end - this can cause clients on a lagging server to think they're not currently destroying a block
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
        source.replace("ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/event", """
                PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, blockposition, hitResult.getDirection(), stack, cancelledBlock, hand, hitResult.getLocation()); // Paper
        """);
        source.insert("tail ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/block [7/17]", """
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
