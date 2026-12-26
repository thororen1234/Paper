package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerPlayerGameMode implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ServerPlayerGameMode/lastSentState", """
            public boolean captureSentBlockEntities = false; // Paper - Send block entities after destroy prediction
            public boolean capturedBlockEntity = false; // Paper - Send block entities after destroy prediction
        """);
        source.insert("after ServerPlayerGameMode/<init>(ServerPlayer)/call level", """
                this.gameTicks = (int) this.level.getLagCompensationTick(); // Paper - lag compensate eating; start in the same clock as tick()
        """);
        source.insert("before ServerPlayerGameMode/changeGameModeForPlayer(GameType)", "    @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper\n");
        source.insert("after ServerPlayerGameMode/changeGameModeForPlayer(GameType)/gameModeForPlayer", """
                // Paper start - Expand PlayerGameModeChangeEvent
                org.bukkit.event.player.PlayerGameModeChangeEvent event = this.changeGameModeForPlayer(gameModeForPlayer, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.UNKNOWN, null);
                return event != null && !event.isCancelled();
            }

            public org.bukkit.event.player.@Nullable PlayerGameModeChangeEvent changeGameModeForPlayer(final GameType gameModeForPlayer, final org.bukkit.event.player.PlayerGameModeChangeEvent.Cause playerGameModeChangeCause, final net.kyori.adventure.text.@Nullable Component cancelMessage) {
                // Paper end - Expand PlayerGameModeChangeEvent
        """);
        source.replace("ServerPlayerGameMode/changeGameModeForPlayer(GameType)/return [1/2]", "            return null; // Paper - Expand PlayerGameModeChangeEvent\n");
        source.replace("after ServerPlayerGameMode/changeGameModeForPlayer(GameType)/if [1/3]", "before ServerPlayerGameMode/changeGameModeForPlayer(GameType)/call getAbilities", """
                // CraftBukkit start
                org.bukkit.event.player.PlayerGameModeChangeEvent event = new org.bukkit.event.player.PlayerGameModeChangeEvent(
                    this.player.getBukkitEntity(),
                    org.bukkit.GameMode.getByValue(gameModeForPlayer.getId()),
                    playerGameModeChangeCause,
                    cancelMessage
                );
                if (!event.callEvent()) {
                    return event; // Paper - Expand PlayerGameModeChangeEvent
                }
                // CraftBukkit end
        """);
        source.replace("ServerPlayerGameMode/changeGameModeForPlayer(GameType)/new ClientboundPlayerInfoUpdatePacket", """
                    .broadcastAll(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_GAME_MODE, this.player), this.player); // CraftBukkit
        """);
        source.replace("ServerPlayerGameMode/changeGameModeForPlayer(GameType)/return [2/2]", "        return event; // Paper - Expand PlayerGameModeChangeEvent\n");
        source.replace("ServerPlayerGameMode/tick()/postfix_increment", """
                // this.gameTicks = net.minecraft.server.MinecraftServer.currentTick; // CraftBukkit
                this.gameTicks = (int) this.level.getLagCompensationTick(); // Paper - lag compensate eating
        """);
        source.replace("before ServerPlayerGameMode/tick()/call getBlockState [1/2]", "after ServerPlayerGameMode/tick()/call isAir [1/2]", """
                    BlockState blockState = this.level.getBlockStateIfLoaded(this.delayedDestroyPos); // Paper - Don't allow digging into unloaded chunks
                    if (blockState == null || blockState.isAir()) { // Paper - Don't allow digging into unloaded chunks
        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerPlayerGameMode/tick()/destroyProgress", """
                            float destroyProgress = this.incrementDestroyProgress(blockState, this.delayedDestroyPos, this.gameTicks - this.delayedTickStart); // Paper - fix delayed destroy using the start tick as ticks spent destroying
            """);
        }
        source.replace("ServerPlayerGameMode/tick()/call getBlockState [2/2]", """
                    // Paper start - Don't allow digging into unloaded chunks; don't want to do same logic as above, return instead
                    BlockState blockState = this.level.getBlockStateIfLoaded(this.destroyPos);
                    if (blockState == null) {
                        this.isDestroyingBlock = false;
                        return;
                    }
                    // Paper end - Don't allow digging into unloaded chunks
        """);
        source.insert("after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/call isWithinBlockInteractionRange", """
                    if (this.player.distanceToSqr(pos.getX(), pos.getY(), pos.getZ()) >= Level.SHORT_PARTICLE_CLIP_RANGE * Level.SHORT_PARTICLE_CLIP_RANGE) return; // Paper - Don't allow digging into unloaded chunks; Don't notify if unreasonably far away
        """);
        source.insert("after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/call mayInteract", """
                            // CraftBukkit start - fire PlayerInteractEvent
                            org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent(this.player, org.bukkit.event.block.Action.LEFT_CLICK_BLOCK, pos, direction, this.player.getInventory().getSelectedItem(), InteractionHand.MAIN_HAND);
        """);
        source.insert("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/return [2/5]", """
                            this.capturedBlockEntity = true; // Paper - Send block entities after destroy prediction
                            // CraftBukkit end
                            return;
                        }

                        // CraftBukkit start
                        org.bukkit.event.player.PlayerInteractEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent(this.player, org.bukkit.event.block.Action.LEFT_CLICK_BLOCK, pos, direction, this.player.getInventory().getSelectedItem(), InteractionHand.MAIN_HAND);
                        if (event.isCancelled()) {
                            this.capturedBlockEntity = true; // Paper - Send block entities after destroy prediction
        """);
        source.insert("after ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/if [6/17]", """
                        // CraftBukkit end
        """);
        source.insert("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/call blockActionRestricted", """
                        // Spigot start - handle debug stick left click for non-creative
                        if (this.player.getMainHandItem().is(net.minecraft.world.item.Items.DEBUG_STICK)
                            && ((net.minecraft.world.item.DebugStickItem) net.minecraft.world.item.Items.DEBUG_STICK).handleInteraction(this.player, this.level.getBlockState(pos), this.level, pos, false, this.player.getMainHandItem())) {
                            return;
                        }
                        // Spigot end

        """);
        source.replace("ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/call isAir [1/3]", """
                        if (event.useInteractedBlock() != org.bukkit.event.Event.Result.DENY && !blockState.isAir()) { // Paper
        """);
        source.insert("before ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)/call isAir [2/3]", """
                        // CraftBukkit start
                        // Note that we don't need to resync blocks, block acks will handle it properly for everything but block entities already
                        if (event.useItemInHand() == org.bukkit.event.Event.Result.DENY) {
                            return;
                        }

                        org.bukkit.event.block.BlockDamageEvent blockEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockDamageEvent(this.player, pos, direction, this.player.getInventory().getSelectedItem(), progress >= 1.0f); // Paper - Add BlockFace to BlockDamageEvent

                        if (blockEvent.isCancelled()) {
                            return;
                        }

                        if (blockEvent.getInstaBreak()) {
                            progress = 2.0f;
                        }
                        // CraftBukkit end

        """);
        source.insert("tail ServerPlayerGameMode/handleBlockBreakAction(BlockPos, ServerboundPlayerActionPacket.Action, Direction, int, int)", """
                this.level.chunkPacketBlockController.onPlayerLeftClickBlock(this.level, pos, action, direction, maxY, sequence); // Paper - Anti-Xray
        """);
        source.replace("before ServerPlayerGameMode/abortDestroyBlock(BlockPos, int)/call equals", "after ServerPlayerGameMode/abortDestroyBlock(BlockPos, int)/call warn", """
                // Paper start - Don't allow digging into unloaded chunks
                if (!Objects.equals(this.destroyPos, pos) && !BlockPos.ZERO.equals(this.destroyPos)) { // Paper
                    ServerPlayerGameMode.LOGGER.debug("Mismatch in destroy block pos: {} {}", this.destroyPos, pos); // CraftBukkit - SPIGOT-5457 sent by client when interact event cancelled
                    BlockState destroyState = this.level.getBlockStateIfLoaded(this.destroyPos); // Don't load unloaded chunks for stale records here
                    if (destroyState != null) {
        """);
        source.insert("after ServerPlayerGameMode/abortDestroyBlock(BlockPos, int)/call debugLogging [1/2]", """
                    }
                    this.destroyPos = BlockPos.ZERO;
                    // Paper end - Don't allow digging into unloaded chunks
        """);
        source.insert("tail ServerPlayerGameMode/abortDestroyBlock(BlockPos, int)", """

                org.bukkit.craftbukkit.event.CraftEventFactory.callBlockDamageAbortEvent(this.player, pos, this.player.getInventory().getSelectedItem()); // CraftBukkit
        """);
        source.replace("before ServerPlayerGameMode/destroyBlock(BlockPos)/call canDestroyBlock", "after ServerPlayerGameMode/destroyBlock(BlockPos)/return [1/5]", """
                // CraftBukkit start - fire BlockBreakEvent
                org.bukkit.block.Block bblock = org.bukkit.craftbukkit.block.CraftBlock.at(this.level, pos);
                org.bukkit.event.block.BlockBreakEvent event = null;
                if (this.player instanceof ServerPlayer) {
                    // Paper start - Ensure BlockBreakEvent only fires for valid adventure breaks - moved up from below
                    if (this.player.blockActionRestricted(this.level, pos, this.gameModeForPlayer)) {
                        return false;
                    }
                    // Paper end - Ensure BlockBreakEvent only fires for valid adventure breaks
                    // Sword + Creative mode pre-cancel
                    boolean canAttackBlock = !this.player.getMainHandItem().canDestroyBlock(state, this.level, pos, this.player);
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

                    if (!event.callEvent()) {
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
        """);
        source.insert("after ServerPlayerGameMode/destroyBlock(BlockPos)/if [1/7]", "        // CraftBukkit end\n");
        source.insert("before ServerPlayerGameMode/destroyBlock(BlockPos)/call getBlockEntity", """
                if (false && !this.player.getMainHandItem().canDestroyBlock(state, this.level, pos, this.player)) { // CraftBukkit - false
                    return false;
                }
                state = this.level.getBlockState(pos); // CraftBukkit - update state from plugins
                if (state.isAir()) return false; // CraftBukkit - A plugin set block to air without cancelling
        """);
        source.replace("ServerPlayerGameMode/destroyBlock(BlockPos)/call canUseGameMasterBlocks", """
                if (block instanceof GameMasterBlock && !this.player.canUseGameMasterBlocks() && !(block instanceof net.minecraft.world.level.block.CommandBlock && (this.player.isCreative() && this.player.getBukkitEntity().hasPermission("minecraft.commandblock")))) { // Paper - command block permission
        """);
        source.replace("ServerPlayerGameMode/destroyBlock(BlockPos)/call blockActionRestricted", """
                if (false && this.player.blockActionRestricted(this.level, pos, this.gameModeForPlayer)) { // Paper - Ensure BlockBreakEvent only fires for valid adventure breaks - moved up
        """);
        source.insert("before ServerPlayerGameMode/destroyBlock(BlockPos)/call playerWillDestroy", """
                // CraftBukkit start
                org.bukkit.block.BlockState bState = bblock.getState();
                this.level.captureDrops = new java.util.ArrayList<>();
                // CraftBukkit end
        """);
        source.replace("ServerPlayerGameMode/destroyBlock(BlockPos)/if [6/7]", """
                ItemStack destroyedWith = null; // Paper - Trigger bee_nest_destroyed trigger in the correct place
                boolean canDestroy = false; // Paper - Trigger bee_nest_destroyed trigger in the correct place
        """);
        source.insert("before ServerPlayerGameMode/destroyBlock(BlockPos)/itemStack", "        if (!this.player.preventsBlockDrops()) { // CraftBukkit\n");
        source.replace("before ServerPlayerGameMode/destroyBlock(BlockPos)/call copy", "after ServerPlayerGameMode/destroyBlock(BlockPos)/call hasCorrectToolForDrops", """
                destroyedWith = itemStack.copy(); // Paper
                canDestroy = this.player.hasCorrectToolForDrops(adjustedState); // Paper
        """);
        source.replace("ServerPlayerGameMode/destroyBlock(BlockPos)/call playerDestroy", """
                    block.playerDestroy(this.level, this.player, pos, adjustedState, blockEntity, destroyedWith, event.isDropItems(), false); // Paper - fix drops not preventing stats/food exhaustion
        """);
        source.insert("after ServerPlayerGameMode/destroyBlock(BlockPos)/if [7/7]", """
                } // CraftBukkit

                // CraftBukkit start
                List<net.minecraft.world.entity.item.ItemEntity> itemsToDrop = this.level.captureDrops; // Paper - capture all item additions to the world
                this.level.captureDrops = null; // Paper - capture all item additions to the world; Remove this earlier so that we can actually drop stuff
                if (event.isDropItems()) {
                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDropItemEvent(bblock, bState, this.player, itemsToDrop); // Paper - capture all item additions to the world
                }

                // Drop event experience
                if (changed) {
                    state.getBlock().popExperience(this.level, pos, event.getExpToDrop(), this.player); // Paper
                }
                // Paper start - Trigger bee_nest_destroyed trigger in the correct place (check impls of block#playerDestroy)
                if (destroyedWith != null) {
                    if (changed && canDestroy && event.isDropItems() && block instanceof net.minecraft.world.level.block.BeehiveBlock && blockEntity instanceof net.minecraft.world.level.block.entity.BeehiveBlockEntity beehiveBlockEntity) { // simulates the guard on block#playerDestroy above
                        CriteriaTriggers.BEE_NEST_DESTROYED.trigger(this.player, state, destroyedWith, beehiveBlockEntity.getOccupantCount());
                    }
                }
                // Paper end - Trigger bee_nest_destroyed trigger in the correct place
                // CraftBukkit end
        """);
        source.insert("before ServerPlayerGameMode/useItem(ServerPlayer, Level, ItemStack, InteractionHand)/call use", """
                final ItemStack stackBeforeUse = itemStack.copy(); // Paper - Store stack before use for interact prediction check
        """);
        source.replace("ServerPlayerGameMode/useItem(ServerPlayer, Level, ItemStack, InteractionHand)/call sendAllDataToRemote", """
                    // Paper start - Optimize sendAllDataToRemote calls
                    // This is a weird one where the Vanilla behavior is from an ancient version, but also isn't calling startUsingItem on certain instant-use items
                    // TODO Check up on this proper, possibly remove all and move into more specific places
                    if (io.papermc.paper.util.MCUtil.clientPredictsInteraction(player, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), stackBeforeUse)) {
                        player.inventoryMenu.forceHeldSlot(hand);
                    }
                    player.inventoryMenu.broadcastChanges();
                    // Paper end - Optimize sendAllDataToRemote calls
        """);
        source.insert("before ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)", """
            // CraftBukkit start - whole method
            public boolean interactResult = false;
            public boolean firedInteract = false;
            public BlockPos interactPosition;
            public InteractionHand interactHand;
            public ItemStack interactItemStack;
        """);
        source.insert("before ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/call isEnabled", """
                boolean cancelledBlock = false;
                boolean cancelledItem = false; // Paper - correctly handle items on cooldown
        """);
        source.replace("after ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/call getMenuProvider", "after ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/call openMenu", """
                    cancelledBlock = menuProvider == null && !(state.getBlock() instanceof Portal);
                }

                if (player.getCooldowns().isOnCooldown(itemStack)) {
                    cancelledItem = true; // Paper - correctly handle items on cooldown
                }
                org.bukkit.event.player.PlayerInteractEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent(player, org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK, pos, hitResult.getDirection(), itemStack, cancelledBlock, cancelledItem, hand, hitResult.getLocation()); // Paper - correctly handle items on cooldown
                this.firedInteract = true;
                this.interactResult = event.useItemInHand() == org.bukkit.event.Event.Result.DENY;
                this.interactPosition = pos.immutable();
                this.interactHand = hand;
                this.interactItemStack = itemStack.copy();

                if (event.useInteractedBlock() == org.bukkit.event.Event.Result.DENY) {
                    // Block acks will take care of most of it, just handle some special cases here
                    if (state.getBlock() instanceof net.minecraft.world.level.block.CakeBlock) {
                        player.getBukkitEntity().sendHealthUpdate(); // SPIGOT-1341 - reset health for cake
                    } else if (state.is(net.minecraft.world.level.block.Blocks.JIGSAW) || state.is(net.minecraft.world.level.block.Blocks.STRUCTURE_BLOCK) || state.getBlock() instanceof net.minecraft.world.level.block.CommandBlock) {
                        player.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerClosePacket(this.player.containerMenu.containerId));
                    }
                    // Paper start - Fix inventory desync; SPIGOT-2867
                    if (io.papermc.paper.util.MCUtil.clientPredictsInteraction(this.player, state, itemStack)) {
                        this.player.containerMenu.sendAllDataToRemote();
                    } else {
                        this.player.containerMenu.forceHeldSlot(hand);
                    }
                    // Paper end - Fix inventory desync
                    this.player.resyncUsingItem(this.player); // Paper - Properly cancel usable items
                    return (event.useItemInHand() != org.bukkit.event.Event.Result.ALLOW) ? InteractionResult.SUCCESS : InteractionResult.PASS;
                } else if (this.gameModeForPlayer == GameType.SPECTATOR) {
                    MenuProvider menuProvider = state.getMenuProvider(level, pos);
                    if (menuProvider != null && player.openMenu(menuProvider).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        source.replace("ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/call isOnCooldown", """
                    if (!itemStack.isEmpty() && !this.interactResult) { // Spigot -  add !this.interactResult SPIGOT-764
        """);
        source.insert("before ServerPlayerGameMode/useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)/access PASS [2/2]", """
                        // Paper start - Properly cancel usable items; Cancel only if cancelled + if the interact result is different from default response
                        if (this.interactResult && this.interactResult != cancelledItem) {
                            this.player.resyncUsingItem(this.player);
                        }
                        // Paper end - Properly cancel usable items
        """);
    }
}
