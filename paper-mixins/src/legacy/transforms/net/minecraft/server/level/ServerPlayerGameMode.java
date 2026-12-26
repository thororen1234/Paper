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
            public boolean captureSentBlockEntities = false; // Paper - Send block entities after destroy prediction
            public boolean capturedBlockEntity = false; // Paper - Send block entities after destroy prediction
        """);
        source.insert("head ServerPlayerGameMode/changeGameModeForPlayer(GameType)", """
                // Paper start - Expand PlayerGameModeChangeEvent
                PlayerGameModeChangeEvent event = this.changeGameModeForPlayer(gameMode, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.UNKNOWN, null);
                return event != null && event.isCancelled();
            }
            @Nullable
            public PlayerGameModeChangeEvent changeGameModeForPlayer(GameType gameMode, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause cause, @Nullable net.kyori.adventure.text.Component cancelMessage) {
                // Paper end - Expand PlayerGameModeChangeEvent
        """);
        source.replace("after ServerPlayerGameMode/changeGameModeForPlayer(GameType)/access gameModeForPlayer", "tail ServerPlayerGameMode/changeGameModeForPlayer(GameType)/block [2/5]", """
                    return null; // Paper - Expand PlayerGameModeChangeEvent
        """);
        source.replace("ServerPlayerGameMode/changeGameModeForPlayer(GameType)/event", """
                    PlayerGameModeChangeEvent event = new PlayerGameModeChangeEvent(this.player.getBukkitEntity(), GameMode.getByValue(gameMode.getId()), cause, cancelMessage); // Paper
        """);
        source.replace("after ServerPlayerGameMode/changeGameModeForPlayer(GameType)/call isCancelled", "tail ServerPlayerGameMode/changeGameModeForPlayer(GameType)/block [4/5]", """
                        return event; // Paper - Expand PlayerGameModeChangeEvent
        """);
        source.replace("before ServerPlayerGameMode/changeGameModeForPlayer(GameType)/call setGameModeForPlayer", "before ServerPlayerGameMode/changeGameModeForPlayer(GameType)/call onUpdateAbilities", """
                    this.setGameModeForPlayer(gameMode, this.gameModeForPlayer); // Paper - Fix MC-259571
        """);
        source.replace("before ServerPlayerGameMode/changeGameModeForPlayer(GameType)/return [3/3]", "tail ServerPlayerGameMode/changeGameModeForPlayer(GameType)/block [3/5]", """
                    return event; // Paper - Expand PlayerGameModeChangeEvent
        """);
        source.replace("head ServerPlayerGameMode/tick()", "before ServerPlayerGameMode/tick()/iblockdata", """
                this.gameTicks = (int)this.level.getLagCompensationTick(); // CraftBukkit; // Paper - lag compensation
        """);
        source.replace("head ServerPlayerGameMode/tick()/block [2/8]", "head ServerPlayerGameMode/tick()/block [3/8]", """
                    iblockdata = this.level.getBlockStateIfLoaded(this.delayedDestroyPos); // Paper - Don't allow digging into unloaded chunks
                    if (iblockdata == null || iblockdata.isAir()) { // Paper - Don't allow digging into unloaded chunks
        """);
        source.replace("head ServerPlayerGameMode/tick()/block [6/8]", "before ServerPlayerGameMode/tick()/if [5/5]", """
                    // Paper start - Don't allow digging into unloaded chunks; don't want to do same logic as above, return instead
                    iblockdata = this.level.getBlockStateIfLoaded(this.destroyPos);
                    if (iblockdata == null) {
                        this.isDestroyingBlock = false;
                        return;
                    }
                    // Paper end - Don't allow digging into unloaded chunks
        """);
        source.insert("after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/double_literal", """
                    if (true) return; // Paper - Don't allow digging into unloaded chunks; Don't notify if unreasonably far away
        """);
        source.replace("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/tileentity [1/2]", "after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/if [4/25]", """
                            capturedBlockEntity = true; // Paper - Send block entities after destroy prediction
        """);
        source.replace("ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/call send [4/13]", """
                            // this.player.connection.send(new ClientboundBlockUpdatePacket(this.level, pos)); // Paper - Don't resync blocks
        """);
        source.replace("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/tileentity [2/2]", "after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/if [6/25]", """
                            capturedBlockEntity = true; // Paper - Send block entities after destroy prediction
        """);
        source.replace("after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/call handleInteraction", "before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/return [4/8]", """
                            // this.player.connection.send(new ClientboundBlockUpdatePacket(this.level, pos)); // Paper - Don't resync block
        """);
        source.replace("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/data", "after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/if [11/25]", """
                            // Paper start - Don't resync blocks
                            //BlockState data = this.level.getBlockState(pos);
                            //if (data.getBlock() instanceof DoorBlock) {
                            //    // For some reason *BOTH* the bottom/top part have to be marked updated.
                            //    boolean bottom = data.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER;
                            //    this.player.connection.send(new ClientboundBlockUpdatePacket(this.level, pos));
                            //    this.player.connection.send(new ClientboundBlockUpdatePacket(this.level, bottom ? pos.above() : pos.below()));
                            //} else if (data.getBlock() instanceof TrapDoorBlock) {
                            //    this.player.connection.send(new ClientboundBlockUpdatePacket(this.level, pos));
                            //}
                            // Paper end - Don't resync blocks
        """);
        source.replace(
            //? if >= 1.21.1 {
            "after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/greater_than", "tail ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/block [19/31]",
            //?} else {
            /*"after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/greater_than", "tail ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/block [18/30]",
            *///?}
            """
                                // this.player.connection.send(new ClientboundBlockUpdatePacket(this.level, pos)); // Paper - Don't resync blocks
        """);
        source.replace("ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/blockEvent", """
                        org.bukkit.event.block.BlockDamageEvent blockEvent = CraftEventFactory.callBlockDamageEvent(this.player, pos, direction, this.player.getInventory().getSelected(), f >= 1.0f); // Paper - Add BlockFace to BlockDamageEvent
        """);
        source.replace("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/call send [12/13]", "before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/return [7/8]", """
                            // this.player.connection.send(new ClientboundBlockUpdatePacket(this.level, pos)); // Paper - Don't resync block
        """);
        source.replace("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/use Objects", "before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/call debug", """
                        if (!Objects.equals(this.destroyPos, pos) && !BlockPos.ZERO.equals(this.destroyPos)) { // Paper
        """);
        source.replace(
            //? if >= 1.21.1 {
            "after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/call debug", "tail ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/block [31/31]",
            //?} else {
            /*"after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/call debug", "tail ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/block [30/30]",
            *///?}
            """
                            BlockState type = this.level.getBlockStateIfLoaded(this.destroyPos); // Paper - don't load unloaded chunks for stale records here
                            if (type != null) this.level.destroyBlockProgress(this.player.getId(), this.destroyPos, -1);
                            if (type != null) this.debugLogging(pos, true, sequence, "aborted mismatched destroying");
                            this.destroyPos = BlockPos.ZERO; // Paper
        """);
        source.insert("tail ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)", """

                this.level.chunkPacketBlockController.onPlayerLeftClickBlock(this, pos, action, direction, worldHeight, sequence); // Paper - Anti-Xray
        """);
        source.replace("before ServerPlayerGameMode/destroyBlock(BlockPos)/equal_to", "before ServerPlayerGameMode/destroyBlock(BlockPos)/packet", """
                    if (false && this.level.getBlockEntity(pos) == null && !isSwordNoBreak) { // Paper - Don't resync block
        """);
        source.insert("after ServerPlayerGameMode/destroyBlock(BlockPos)/if [5/14]", """
                        // Paper start - Don't resync blocks
        """);
        source.replace("ServerPlayerGameMode/destroyBlock(BlockPos)/call send [2/4]", """
                        //this.player.connection.send(new ClientboundBlockUpdatePacket(this.level, pos));
        """);
        source.replace("before ServerPlayerGameMode/destroyBlock(BlockPos)/dir", "after ServerPlayerGameMode/destroyBlock(BlockPos)/enhanced_for_loop", """
                        //for (Direction dir : Direction.values()) {
                        //    this.player.connection.send(new ClientboundBlockUpdatePacket(this.level, pos.relative(dir)));
                        //}
                        // Paper end - Don't resync blocks
        """);
        source.insert("before ServerPlayerGameMode/destroyBlock(BlockPos)/tileentity [1/2]", """
                        if (!captureSentBlockEntities) { // Paper - Send block entities after destroy prediction
        """);
        source.insert("after ServerPlayerGameMode/destroyBlock(BlockPos)/if [6/14]", """
                        } else {capturedBlockEntity = true;} // Paper - Send block entities after destroy prediction
        """);
        source.replace("before ServerPlayerGameMode/destroyBlock(BlockPos)/call canUseGameMasterBlocks", "before ServerPlayerGameMode/destroyBlock(BlockPos)/int_literal", """
                    if (block instanceof GameMasterBlock && !this.player.canUseGameMasterBlocks() && !(block instanceof net.minecraft.world.level.block.CommandBlock && (this.player.isCreative() && this.player.getBukkitEntity().hasPermission("minecraft.commandblock")))) { // Paper - command block permission
        """);
        source.insert("before ServerPlayerGameMode/destroyBlock(BlockPos)/if [12/15]", """
                        ItemStack mainHandStack = null; // Paper - Trigger bee_nest_destroyed trigger in the correct place
                        boolean isCorrectTool = false; // Paper - Trigger bee_nest_destroyed trigger in the correct place
        """);
        source.insert("after ServerPlayerGameMode/destroyBlock(BlockPos)/flag1", """
                            mainHandStack = itemstack1; // Paper - Trigger bee_nest_destroyed trigger in the correct place
                            isCorrectTool = flag1; // Paper - Trigger bee_nest_destroyed trigger in the correct place
        """);
        source.replace("after ServerPlayerGameMode/destroyBlock(BlockPos)/call mineBlock", "after ServerPlayerGameMode/destroyBlock(BlockPos)/call playerDestroy", """
                            if (flag && flag1/* && event.isDropItems() */) { // CraftBukkit - Check if block should drop items // Paper - fix drops not preventing stats/food exhaustion
                                block.playerDestroy(this.level, this.player, pos, iblockdata1, tileentity, itemstack1, event.isDropItems(), false); // Paper - fix drops not preventing stats/food exhaustion
        """);
        source.insert("before ServerPlayerGameMode/destroyBlock(BlockPos)/if [14/15]", """
                        java.util.List<net.minecraft.world.entity.item.ItemEntity> itemsToDrop = this.level.captureDrops; // Paper - capture all item additions to the world
                        this.level.captureDrops = null; // Paper - capture all item additions to the world; Remove this earlier so that we can actually drop stuff
        """);
        source.replace("ServerPlayerGameMode/destroyBlock(BlockPos)/call handleBlockDropItemEvent", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDropItemEvent(bblock, state, this.player, itemsToDrop); // Paper - capture all item additions to the world
        """);
        source.replace("after ServerPlayerGameMode/destroyBlock(BlockPos)/if [13/14]", "after ServerPlayerGameMode/destroyBlock(BlockPos)/assignment [4/4]", """
                        //this.level.captureDrops = null; // Paper - capture all item additions to the world; move up
        """);
        source.replace("ServerPlayerGameMode/destroyBlock(BlockPos)/call getExpToDrop", """
                            iblockdata.getBlock().popExperience(this.level, pos, event.getExpToDrop(), this.player); // Paper
        """);
        source.insert("after ServerPlayerGameMode/destroyBlock(BlockPos)/if [14/14]", """
                        // Paper start - Trigger bee_nest_destroyed trigger in the correct place (check impls of block#playerDestroy)
                        if (mainHandStack != null) {
                            if (flag && isCorrectTool && event.isDropItems() && block instanceof net.minecraft.world.level.block.BeehiveBlock && tileentity instanceof net.minecraft.world.level.block.entity.BeehiveBlockEntity beehiveBlockEntity) { // simulates the guard on block#playerDestroy above
                                CriteriaTriggers.BEE_NEST_DESTROYED.trigger(player, iblockdata, mainHandStack, beehiveBlockEntity.getOccupantCount());
                            }
                        }
                        // Paper end - Trigger bee_nest_destroyed trigger in the correct place
        """);
        source.insert("after ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/cancelledBlock", """
                boolean cancelledItem = false; // Paper - correctly handle items on cooldown
        """);
        source.replace("after ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/call isOnCooldown", "tail ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/block [4/21]", """
                    cancelledItem = true; // Paper - correctly handle items on cooldown
        """);
        source.replace("ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/event", """
                PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, blockposition, hitResult.getDirection(), stack, cancelledBlock, cancelledItem, hand, hitResult.getLocation()); // Paper - correctly handle items on cooldown
        """);
        source.replace("before ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/bottom", "after ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/call below", """
                        // Paper start - Don't resync blocks
                        // boolean bottom = iblockdata.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER;
                        // player.connection.send(new ClientboundBlockUpdatePacket(world, bottom ? blockposition.above() : blockposition.below()));
                        // Paper end - Don't resync blocks
        """);
        source.replace("ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/call relative", """
                        //player.connection.send(new ClientboundBlockUpdatePacket(world, blockposition.relative(hitResult.getDirection()).above())); // Paper - Don't resync blocks
        """);
        source.replace("before ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/call send [3/3]", "tail ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/block [8/21]", """
                        //player.connection.send(new ClientboundBlockUpdatePacket(world, blockposition.above())); // Paper - Don't resync blocks
                    // Paper start - extend Player Interact cancellation // TODO: consider merging this into the extracted method
                    } else if (iblockdata.is(Blocks.JIGSAW) || iblockdata.is(Blocks.STRUCTURE_BLOCK) || iblockdata.getBlock() instanceof net.minecraft.world.level.block.CommandBlock) {
                        player.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerClosePacket(this.player.containerMenu.containerId));
        """);
        source.insert("before ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/call updateInventory", """
                    // Paper end - extend Player Interact cancellation
        """);
        source.insert("after ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/call updateInventory", """
                    this.player.resyncUsingItem(this.player); // Paper - Properly cancel usable items
        """);
        //? if >= 1.21.1 {
        source.replace("before ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/null_literal", "after ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/call openMenu", """
                    if (itileinventory != null && player.openMenu(itileinventory).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        //?}
        source.insert("head ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/block [21/21]", """
                        // Paper start - Properly cancel usable items; Cancel only if cancelled + if the interact result is different from default response
                        if (this.interactResult && this.interactResult != cancelledItem) {
                            this.player.resyncUsingItem(this.player);
                        }
                        // Paper end - Properly cancel usable items
        """);
    }
}
