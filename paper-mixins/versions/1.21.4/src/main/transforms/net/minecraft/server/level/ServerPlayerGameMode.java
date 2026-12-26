package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerPlayerGameMode implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ServerPlayerGameMode/int_literal", """
            public boolean captureSentBlockEntities = false; // Paper - Send block entities after destroy prediction
            public boolean capturedBlockEntity = false; // Paper - Send block entities after destroy prediction
        """);
        source.insert("before ServerPlayerGameMode/changeGameModeForPlayer(GameType)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper
        """);
        source.insert("head ServerPlayerGameMode/changeGameModeForPlayer(GameType)", """
                // Paper start - Expand PlayerGameModeChangeEvent
                org.bukkit.event.player.PlayerGameModeChangeEvent event = this.changeGameModeForPlayer(gameModeForPlayer, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.UNKNOWN, null);
                return event != null && event.isCancelled();
            }
            @Nullable
            public org.bukkit.event.player.PlayerGameModeChangeEvent changeGameModeForPlayer(GameType gameModeForPlayer, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause playerGameModeChangeCause, @Nullable net.kyori.adventure.text.Component cancelMessage) {
                // Paper end - Expand PlayerGameModeChangeEvent
        """);
        source.replace("after ServerPlayerGameMode/changeGameModeForPlayer(GameType)/access gameModeForPlayer", "tail ServerPlayerGameMode/changeGameModeForPlayer(GameType)/block [2/4]", """
                    return null; // Paper - Expand PlayerGameModeChangeEvent
        """);
        source.replace("ServerPlayerGameMode/changeGameModeForPlayer(GameType)/call setGameModeForPlayer", """
                    // CraftBukkit start
                    org.bukkit.event.player.PlayerGameModeChangeEvent event = new org.bukkit.event.player.PlayerGameModeChangeEvent(
                        this.player.getBukkitEntity(),
                        org.bukkit.GameMode.getByValue(gameModeForPlayer.getId()),
                        playerGameModeChangeCause, // Paper
                        cancelMessage
                    );
                    if (!event.callEvent()) {
                        return event; // Paper - Expand PlayerGameModeChangeEvent
                    }
                    // CraftBukkit end
                    this.setGameModeForPlayer(gameModeForPlayer, this.gameModeForPlayer); // Paper - Fix MC-259571
        """);
        source.replace("ServerPlayerGameMode/changeGameModeForPlayer(GameType)/access Action", """
                        .broadcastAll(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_GAME_MODE, this.player), this.player); // CraftBukkit
        """);
        source.replace("before ServerPlayerGameMode/changeGameModeForPlayer(GameType)/return [2/2]", "tail ServerPlayerGameMode/changeGameModeForPlayer(GameType)/block [3/4]", """
                    return event; // Paper - Expand PlayerGameModeChangeEvent
        """);
        source.replace("head ServerPlayerGameMode/tick()", "after ServerPlayerGameMode/tick()/access gameTicks", """
                // this.gameTicks = net.minecraft.server.MinecraftServer.currentTick; // CraftBukkit
                this.gameTicks = (int) this.level.getLagCompensationTick(); // Paper - lag compensate eating
        """);
        source.replace("head ServerPlayerGameMode/tick()/block [2/8]", "after ServerPlayerGameMode/tick()/call isAir [1/2]", """
                    BlockState blockState = this.level.getBlockStateIfLoaded(this.delayedDestroyPos); // Paper - Don't allow digging into unloaded chunks
                    if (blockState == null || blockState.isAir()) { // Paper - Don't allow digging into unloaded chunks
        """);
        source.replace("head ServerPlayerGameMode/tick()/block [6/8]", "after ServerPlayerGameMode/tick()/use this [9/13]", """
                    // Paper start - Don't allow digging into unloaded chunks; don't want to do same logic as above, return instead
                    BlockState blockState = this.level.getBlockStateIfLoaded(this.destroyPos);
                    if (blockState == null) {
                        this.isDestroyingBlock = false;
                        return;
                    }
                    // Paper end - Don't allow digging into unloaded chunks
        """);
        source.insert("after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/double_literal", """
                    if (true) return; // Paper - Don't allow digging into unloaded chunks; Don't notify if unreasonably far away
        """);
        source.insert("after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/call mayInteract", """
                            // CraftBukkit start - fire PlayerInteractEvent
                            org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent(this.player, org.bukkit.event.block.Action.LEFT_CLICK_BLOCK, pos, face, this.player.getInventory().getSelected(), InteractionHand.MAIN_HAND);
        """);
        source.insert("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/return [1/4]", """
                            // Update any tile entity data for this block
                            this.capturedBlockEntity = true; // Paper - Send block entities after destroy prediction
                            // CraftBukkit end
        """);
        source.insert("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/call isCreative", """
                        // CraftBukkit start
                        org.bukkit.event.player.PlayerInteractEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent(this.player, org.bukkit.event.block.Action.LEFT_CLICK_BLOCK, pos, face, this.player.getInventory().getSelected(), InteractionHand.MAIN_HAND);
                        if (event.isCancelled()) {
                            // Let the client know the block still exists
                            // this.player.connection.send(new ClientboundBlockUpdatePacket(this.level, pos)); // Paper - Don't resync blocks
                            // Update any tile entity data for this block
                            this.capturedBlockEntity = true; // Paper - Send block entities after destroy prediction
                            return;
                        }
                        // CraftBukkit end

        """);
        source.insert("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/access gameModeForPlayer", """
                        // Spigot start - handle debug stick left click for non-creative
                        if (this.player.getMainHandItem().is(net.minecraft.world.item.Items.DEBUG_STICK)
                            && ((net.minecraft.world.item.DebugStickItem) net.minecraft.world.item.Items.DEBUG_STICK).handleInteraction(this.player, this.level.getBlockState(pos), this.level, pos, false, this.player.getMainHandItem())) {
                            return;
                        }
                        // Spigot end

        """);
        source.replace("after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/blockState", "before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/call onHitBlock", """
                        if (event.useInteractedBlock() != org.bukkit.event.Event.Result.DENY && !blockState.isAir()) { // Paper
        """);
        source.insert("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/conditional_and", """
                        // CraftBukkit start
                        // Note that we don't need to resync blocks, block acks will handle it properly for everything but block entities already
                        if (event.useItemInHand() == org.bukkit.event.Event.Result.DENY) {
                            return;
                        }

                        org.bukkit.event.block.BlockDamageEvent blockEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockDamageEvent(this.player, pos, face, this.player.getInventory().getSelected(), f >= 1.0f); // Paper - Add BlockFace to BlockDamageEvent

                        if (blockEvent.isCancelled()) {
                            return;
                        }

                        if (blockEvent.getInstaBreak()) {
                            f = 2.0f;
                        }
                        // CraftBukkit end

        """);
        source.replace("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/use Objects", "after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/call warn", """
                        // Paper start - Don't allow digging into unloaded chunks
                        if (!Objects.equals(this.destroyPos, pos) && !BlockPos.ZERO.equals(this.destroyPos)) { // Paper
                            ServerPlayerGameMode.LOGGER.debug("Mismatch in destroy block pos: {} {}", this.destroyPos, pos); // CraftBukkit - SPIGOT-5457 sent by client when interact event cancelled
                            BlockState type = this.level.getBlockStateIfLoaded(this.destroyPos); // Don't load unloaded chunks for stale records here
                            if (type != null) {
        """);
        source.insert("tail ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/block [19/19]", """
                            }
                            this.destroyPos = BlockPos.ZERO;
                            // Paper end - Don't allow digging into unloaded chunks
        """);
        source.insert("tail ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/block [18/19]", """

                        org.bukkit.craftbukkit.event.CraftEventFactory.callBlockDamageAbortEvent(this.player, pos, this.player.getInventory().getSelected()); // CraftBukkit
        """);
        source.insert("tail ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)", """
                this.level.chunkPacketBlockController.onPlayerLeftClickBlock(this, pos, action, face, maxBuildHeight, sequence); // Paper - Anti-Xray
        """);
        source.replace("ServerPlayerGameMode/destroyBlock(BlockPos)/call getItem", """
                // CraftBukkit start - fire BlockBreakEvent
                org.bukkit.block.Block bblock = org.bukkit.craftbukkit.block.CraftBlock.at(this.level, pos);
                org.bukkit.event.block.BlockBreakEvent event = null;
                if (this.player instanceof ServerPlayer) {
                    // Sword + Creative mode pre-cancel
                    boolean canAttackBlock = !this.player.getMainHandItem().getItem().canAttackBlock(blockState, this.level, pos, this.player);
                    event = new org.bukkit.event.block.BlockBreakEvent(bblock, this.player.getBukkitEntity());

                    // Sword + Creative mode pre-cancel
                    event.setCancelled(canAttackBlock);

                    // Calculate default block experience
                    BlockState updatedBlockState = this.level.getBlockState(pos);
                    Block block = updatedBlockState.getBlock();

                    if (!event.isCancelled() && !this.isCreative() && this.player.hasCorrectToolForDrops(block.defaultBlockState())) {
                        ItemStack itemInHand = this.player.getItemBySlot(EquipmentSlot.MAINHAND);
                        event.setExpToDrop(block.getExpDrop(updatedBlockState, this.level, pos, itemInHand, true));
                    }

                    this.level.getCraftServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        if (canAttackBlock) {
                            return false;
                        }

                        // Block entity data is not reset by the block acks, send after destroy prediction
                        if (!this.captureSentBlockEntities) {
                            BlockEntity blockEntity = this.level.getBlockEntity(pos);
                            if (blockEntity != null) {
                                this.player.connection.send(blockEntity.getUpdatePacket());
                            }
                        } else {
                            this.capturedBlockEntity = true;
                        }
                        return false;
                    }
                }
                // CraftBukkit end

                if (false && !this.player.getMainHandItem().getItem().canAttackBlock(blockState, this.level, pos, this.player)) { // CraftBukkit - false
        """);
        source.insert("before ServerPlayerGameMode/destroyBlock(BlockPos)/blockEntity", """
                    blockState = this.level.getBlockState(pos); // CraftBukkit - update state from plugins
                    if (blockState.isAir()) return false; // CraftBukkit - A plugin set block to air without cancelling
        """);
        source.replace("ServerPlayerGameMode/destroyBlock(BlockPos)/instance_of", """
                    if (block instanceof GameMasterBlock && !this.player.canUseGameMasterBlocks() && !(block instanceof net.minecraft.world.level.block.CommandBlock && (this.player.isCreative() && this.player.getBukkitEntity().hasPermission("minecraft.commandblock")))) { // Paper - command block permission
        """);
        source.insert("before ServerPlayerGameMode/destroyBlock(BlockPos)/blockState1", """
                        // CraftBukkit start
                        org.bukkit.block.BlockState state = bblock.getState();
                        this.level.captureDrops = new java.util.ArrayList<>();
                        // CraftBukkit end
        """);
        source.insert("before ServerPlayerGameMode/destroyBlock(BlockPos)/call isCreative", """
                        ItemStack mainHandStack = null; // Paper - Trigger bee_nest_destroyed trigger in the correct place
                        boolean isCorrectTool = false; // Paper - Trigger bee_nest_destroyed trigger in the correct place
        """);
        source.replace("after ServerPlayerGameMode/destroyBlock(BlockPos)/call isCreative", "tail ServerPlayerGameMode/destroyBlock(BlockPos)/block [8/10]", """
                            // return true; // CraftBukkit
        """);
        source.insert("before ServerPlayerGameMode/destroyBlock(BlockPos)/call mineBlock", """
                            mainHandStack = itemStack; // Paper - Trigger bee_nest_destroyed trigger in the correct place
                            isCorrectTool = hasCorrectToolForDrops; // Paper - Trigger bee_nest_destroyed trigger in the correct place
        """);
        source.replace("before ServerPlayerGameMode/destroyBlock(BlockPos)/use hasCorrectToolForDrops", "after ServerPlayerGameMode/destroyBlock(BlockPos)/use itemStack", """
                            if (flag && hasCorrectToolForDrops) { // CraftBukkit - Check if block should drop items // Paper - fix drops not preventing stats/food exhaustion
                                block.playerDestroy(this.level, this.player, pos, blockState1, blockEntity, itemStack, event.isDropItems(), false); // Paper - fix drops not preventing stats/food exhaustion
        """);
        source.replace("before ServerPlayerGameMode/destroyBlock(BlockPos)/return [5/5]", "tail ServerPlayerGameMode/destroyBlock(BlockPos)/block [9/10]", """
                            // return true; // CraftBukkit
                        }
                        // CraftBukkit start
                        java.util.List<net.minecraft.world.entity.item.ItemEntity> itemsToDrop = this.level.captureDrops; // Paper - capture all item additions to the world
                        this.level.captureDrops = null; // Paper - capture all item additions to the world; Remove this earlier so that we can actually drop stuff
                        if (event.isDropItems()) {
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDropItemEvent(bblock, state, this.player, itemsToDrop); // Paper - capture all item additions to the world
        """);
        source.insert("tail ServerPlayerGameMode/destroyBlock(BlockPos)/block [6/10]", """

                        // Drop event experience
                        if (flag) {
                            blockState.getBlock().popExperience(this.level, pos, event.getExpToDrop(), this.player); // Paper
                        }
                        // Paper start - Trigger bee_nest_destroyed trigger in the correct place (check impls of block#playerDestroy)
                        if (mainHandStack != null) {
                            if (flag && isCorrectTool && event.isDropItems() && block instanceof net.minecraft.world.level.block.BeehiveBlock && blockEntity instanceof net.minecraft.world.level.block.entity.BeehiveBlockEntity beehiveBlockEntity) { // simulates the guard on block#playerDestroy above
                                CriteriaTriggers.BEE_NEST_DESTROYED.trigger(player, blockState, mainHandStack, beehiveBlockEntity.getOccupantCount());
                            }
                        }
                        // Paper end - Trigger bee_nest_destroyed trigger in the correct place

                        return true;
                        // CraftBukkit end
        """);
        source.insert("before ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)", """
            // CraftBukkit start - whole method
            public boolean interactResult = false;
            public boolean firedInteract = false;
            public BlockPos interactPosition;
            public InteractionHand interactHand;
            public ItemStack interactItemStack;
        """);
        source.insert("before ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/call getBlock", """
                boolean cancelledBlock = false;
                boolean cancelledItem = false; // Paper - correctly handle items on cooldown
        """);
        source.replace("before ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/not_equal_to", "after ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/call openMenu", """
                    cancelledBlock = !(menuProvider instanceof MenuProvider);
                }

                if (player.getCooldowns().isOnCooldown(stack)) {
                    cancelledItem = true; // Paper - correctly handle items on cooldown
                }
                org.bukkit.event.player.PlayerInteractEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent(player, org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK, blockPos, hitResult.getDirection(), stack, cancelledBlock, cancelledItem, hand, hitResult.getLocation()); // Paper - correctly handle items on cooldown
                this.firedInteract = true;
                this.interactResult = event.useItemInHand() == org.bukkit.event.Event.Result.DENY;
                this.interactPosition = blockPos.immutable();
                this.interactHand = hand;
                this.interactItemStack = stack.copy();

                if (event.useInteractedBlock() == org.bukkit.event.Event.Result.DENY) {
                    // Block acks will take care of most of it, just handle some special cases here
                    if (blockState.getBlock() instanceof net.minecraft.world.level.block.CakeBlock) {
                        player.getBukkitEntity().sendHealthUpdate(); // SPIGOT-1341 - reset health for cake
                    } else if (blockState.is(net.minecraft.world.level.block.Blocks.JIGSAW) || blockState.is(net.minecraft.world.level.block.Blocks.STRUCTURE_BLOCK) || blockState.getBlock() instanceof net.minecraft.world.level.block.CommandBlock) {
                        player.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerClosePacket(this.player.containerMenu.containerId));
                    }
                    player.getBukkitEntity().updateInventory(); // SPIGOT-2867
                    this.player.resyncUsingItem(this.player); // Paper - Properly cancel usable items
                    return (event.useItemInHand() != org.bukkit.event.Event.Result.ALLOW) ? InteractionResult.SUCCESS : InteractionResult.PASS;
                } else if (this.gameModeForPlayer == GameType.SPECTATOR) {
                    MenuProvider menuProvider = blockState.getMenuProvider(level, blockPos);
                    if (menuProvider != null && player.openMenu(menuProvider).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        source.replace("ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/call getCooldowns", """
                    if (!stack.isEmpty() && !this.interactResult) { // add !interactResult SPIGOT-764
        """);
        source.insert("head ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/block [15/15]", """
                        // Paper start - Properly cancel usable items; Cancel only if cancelled + if the interact result is different from default response
                        if (this.interactResult && this.interactResult != cancelledItem) {
                            this.player.resyncUsingItem(this.player);
                        }
                        // Paper end - Properly cancel usable items
        """);
    }
}
