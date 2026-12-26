package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerPlayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access DamageSource", """
        import net.minecraft.world.damagesource.DamageSources;
        """);
        source.insert("before access Bukkit", """
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        """);
        source.insert("after ServerPlayer/LOGGER", """
            public long lastSave = MinecraftServer.currentTick; // Paper - Incremental chunk and player saving
        """);
        source.replace("ServerPlayer/language", """
            public String language = null; // CraftBukkit - default  // Paper - default to null
            public java.util.Locale adventure$locale = java.util.Locale.US; // Paper
        """);
        source.insert("after ServerPlayer/wonGame", """
            private int containerUpdateDelay; // Paper - Configurable container update tick rate
            public long loginTime; // Paper - Replace OfflinePlayer#getLastPlayed
            public int patrolSpawnDelay; // Paper - Pillager patrol spawn settings and per player options
            // Paper start - cancellable death event
            public boolean queueHealthUpdatePacket;
            public net.minecraft.network.protocol.game.ClientboundSetHealthPacket queuedHealthUpdatePacket;
            // Paper end - cancellable death event
            // Paper start - Optional per player mob spawns
            public static final int MOBCATEGORY_TOTAL_ENUMS = net.minecraft.world.entity.MobCategory.values().length;
            public final int[] mobCounts = new int[MOBCATEGORY_TOTAL_ENUMS]; // Paper
            // Paper end - Optional per player mob spawns
            public final int[] mobBackoffCounts = new int[MOBCATEGORY_TOTAL_ENUMS]; // Paper - per player mob count backoff
        """);
        source.insert("before ServerPlayer/listName", """
            public net.kyori.adventure.text.Component adventure$displayName; // Paper
        """);
        source.replace("after ServerPlayer/sentListPacket", "after ServerPlayer/kickLeaveMessage", """
            public boolean supressTrackerForLogin = false; // Paper - Fire PlayerJoinEvent when Player is actually ready
        """);
        source.replace("after ServerPlayer/kickLeaveMessage", "before ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile, ClientInformation)", """
            // CraftBukkit end
            public boolean isRealPlayer; // Paper
            public final com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> cachedSingleHashSet; // Paper
            public com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent playerNaturallySpawnedEvent; // Paper - PlayerNaturallySpawnCreaturesEvent
            public @Nullable String clientBrandName = null; // Paper - Brand support
            public org.bukkit.event.player.PlayerQuitEvent.QuitReason quitReason = null; // Paper - Add API for quit reason; there are a lot of changes to do if we change all methods leading to the event

            // Paper start - replace player chunk loader
            private final java.util.concurrent.atomic.AtomicReference<io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.ViewDistances> viewDistances = new java.util.concurrent.atomic.AtomicReference<>(new io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.ViewDistances(-1, -1, -1));
            public io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.PlayerChunkLoaderData chunkLoader;

            public io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.ViewDistances getViewDistances() {
                return this.viewDistances.get();
            }

            private void updateViewDistance(final java.util.function.Function<io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.ViewDistances, io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.ViewDistances> update) {
                for (io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.ViewDistances curr = this.viewDistances.get();;) {
                    if (this.viewDistances.compareAndSet(curr, update.apply(curr))) {
                        return;
                    }
                }
            }

            public void setTickViewDistance(final int distance) {
                if ((distance < io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MIN_VIEW_DISTANCE || distance > io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MAX_VIEW_DISTANCE)) {
                    throw new IllegalArgumentException("Tick view distance must be a number between " + io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MIN_VIEW_DISTANCE + " and " + (io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MAX_VIEW_DISTANCE) + ", got: " + distance);
                }
                this.updateViewDistance((input) -> {
                    return input.setTickViewDistance(distance);
                });
            }

            public void setLoadViewDistance(final int distance) {
                if (distance != -1 && (distance < io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MIN_VIEW_DISTANCE || distance > io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MAX_VIEW_DISTANCE + 1)) {
                    throw new IllegalArgumentException("Load view distance must be a number between " + io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MIN_VIEW_DISTANCE + " and " + (io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MAX_VIEW_DISTANCE + 1) + " or -1, got: " + distance);
                }
                this.updateViewDistance((input) -> {
                    return input.setLoadViewDistance(distance);
                });
            }

            public void setSendViewDistance(final int distance) {
                if (distance != -1 && (distance < io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MIN_VIEW_DISTANCE || distance > io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MAX_VIEW_DISTANCE + 1)) {
                    throw new IllegalArgumentException("Send view distance must be a number between " + io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MIN_VIEW_DISTANCE + " and " + (io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MAX_VIEW_DISTANCE + 1) + " or -1, got: " + distance);
                }
                this.updateViewDistance((input) -> {
                    return input.setSendViewDistance(distance);
                });
            }
            // Paper end - replace player chunk loader
            // Paper start - optimise chunk tick iteration
            public double lastEntitySpawnRadiusSquared = -1.0;
            // Paper end - optimise chunk tick iteration

        """);
        source.replace("before ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile, ClientInformation)/string_literal", "before ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile, ClientInformation)/call of", """
                this.language =  null; // Paper - default to null
        """);
        source.insert("after ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile, ClientInformation)/anonymous/sendInitialData(AbstractContainerMenu, NonNullList<ItemStack>, ItemStack, int[])", """

                    // Paper start - Sync offhand slot in menus
                    @Override
                    public void sendOffHandSlotChange() {
                        ServerPlayer.this.connection.send(new ClientboundContainerSetSlotPacket(ServerPlayer.this.inventoryMenu.containerId, ServerPlayer.this.inventoryMenu.incrementStateId(), net.minecraft.world.inventory.InventoryMenu.SHIELD_SLOT, ServerPlayer.this.inventoryMenu.getSlot(net.minecraft.world.inventory.InventoryMenu.SHIELD_SLOT).getItem().copy()));
                    }
                    // Paper end - Sync offhand slot in menus
        """);
        source.insert("after ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile, ClientInformation)/anonymous/slotChanged(AbstractContainerMenu, int, ItemStack)", """
                    // Paper start - Add PlayerInventorySlotChangeEvent
                    @Override
                    public void slotChanged(AbstractContainerMenu handler, int slotId, ItemStack oldStack, ItemStack stack) {
                        Slot slot = handler.getSlot(slotId);
                        if (!(slot instanceof ResultSlot)) {
                            if (slot.container == ServerPlayer.this.getInventory()) {
                                if (io.papermc.paper.event.player.PlayerInventorySlotChangeEvent.getHandlerList().getRegisteredListeners().length == 0) {
                                    CriteriaTriggers.INVENTORY_CHANGED.trigger(ServerPlayer.this, ServerPlayer.this.getInventory(), stack);
                                    return;
                                }
                                io.papermc.paper.event.player.PlayerInventorySlotChangeEvent event = new io.papermc.paper.event.player.PlayerInventorySlotChangeEvent(ServerPlayer.this.getBukkitEntity(), slotId, CraftItemStack.asBukkitCopy(oldStack), CraftItemStack.asBukkitCopy(stack));
                                event.callEvent();
                                if (event.shouldTriggerAdvancements()) {
                                    CriteriaTriggers.INVENTORY_CHANGED.trigger(ServerPlayer.this, ServerPlayer.this.getInventory(), stack);
                                }
                            }
                        }
                    }
                    // Paper end - Add PlayerInventorySlotChangeEvent
        """);
        //? if >= 1.20.6 {
        source.replace("before ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile, ClientInformation)/call fudgeSpawnLocation", "before ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile, ClientInformation)/null_literal", """
                // this.fudgeSpawnLocation(world); // Paper - Don't move existing players to world spawn
                this.updateOptionsNoEvents(clientOptions); // Paper - don't call options events on login
        """);
        source.insert("after ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile, ClientInformation)/null_literal", """

                this.cachedSingleHashSet = new com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<>(this); // Paper
        """);
        //?} else {
        /*source.replace("after ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile, ClientInformation)/float_literal", "after ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile, ClientInformation)/call updateOptions", """
                // this.fudgeSpawnLocation(world); // Paper - Don't move existing players to world spawn
                this.updateOptionsNoEvents(clientOptions); // Paper - don't call options events on login

                this.cachedSingleHashSet = new com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<>(this); // Paper
        """);
        *///?}
        source.insert("after ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile, ClientInformation)/call getScoreboardName", """
                this.adventure$displayName = net.kyori.adventure.text.Component.text(this.getScoreboardName()); // Paper
        """);
        //? if >= 1.20.6 {
        source.insert("before ServerPlayer/resendItemInHands()", """
            @Deprecated // Paper - this shouldn't be used, use the regular sendAllDataToRemote call to resync all
        """);
        //?}
        source.replace("after ServerPlayer/fudgeSpawnLocation(ServerLevel)/null_literal", "before ServerPlayer/fudgeSpawnLocation(ServerLevel)/break", """
                            this.moveTo(blockposition1, world.getSharedSpawnAngle(), 0.0F); // Paper - MC-200092 - fix first spawn pos yaw being ignored
                            if (world.noCollision(this, this.getBoundingBox(), true)) { // Paper - make sure this loads chunks, we default to NOT loading now
        """);
        source.replace("head ServerPlayer/fudgeSpawnLocation(ServerLevel)/block [8/9]", "after ServerPlayer/fudgeSpawnLocation(ServerLevel)/call moveTo [2/2]", """
                    this.moveTo(blockposition, world.getSharedSpawnAngle(), 0.0F); // Paper - MC-200092 - fix first spawn pos yaw being ignored
        """);
        source.replace("before ServerPlayer/fudgeSpawnLocation(ServerLevel)/while_loop", "before ServerPlayer/fudgeSpawnLocation(ServerLevel)/call setPos", """
                    while (!world.noCollision(this, this.getBoundingBox(), true) && this.getY() < (double) (world.getMaxBuildHeight() - 1)) { // Paper - make sure this loads chunks, we default to NOT loading now
        """);
        source.replace("ServerPlayer/addAdditionalSaveData(CompoundTag)/conditional_and", """
                if (persistVehicle && entity1 != null && entity != this && entity.hasExactlyOnePlayerPassenger() && !entity.isRemoved()) { // Paper - Ensure valid vehicle status
        """);
        source.replace("ServerPlayer/spawnIn(Level)/call setPos", """
                    this.setPosRaw(position.x(), position.y(), position.z()); // Paper - don't register to chunks yet
        """);
        source.replace("before ServerPlayer/tick()/call broadcastChanges", "after ServerPlayer/tick()/call closeContainer", """
                // Paper start - Configurable container update tick rate
                if (--containerUpdateDelay <= 0) {
                    this.containerMenu.broadcastChanges();
                    containerUpdateDelay = this.level().paperConfig().tickRates.containerUpdate;
                }
                // Paper end - Configurable container update tick rate
                if (!this.level().isClientSide && this.containerMenu != this.inventoryMenu && (this.isImmobile() || !this.containerMenu.stillValid(this))) { // Paper - Prevent opening inventories when frozen
                    this.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.CANT_USE); // Paper - Inventory close reason
        """);
        source.replace("ServerPlayer/doTick()/call isSpectator", """
                    if (valid && !this.isSpectator() || !this.touchingUnloadedChunk()) { // Paper - don't tick dead players that are not in the world currently (pending respawn)
        """);
        source.insert("before ServerPlayer/die(DamageSource)", """
            // Paper start - PlayerDeathEvent#getItemsToKeep
            private static void processKeep(org.bukkit.event.entity.PlayerDeathEvent event, NonNullList<ItemStack> inv) {
                List<org.bukkit.inventory.ItemStack> itemsToKeep = event.getItemsToKeep();
                if (inv == null) {
                    // remainder of items left in toKeep - plugin added stuff on death that wasn't in the initial loot?
                    if (!itemsToKeep.isEmpty()) {
                        for (org.bukkit.inventory.ItemStack itemStack : itemsToKeep) {
                            event.getEntity().getInventory().addItem(itemStack);
                        }
                    }

                    return;
                }

                for (int i = 0; i < inv.size(); ++i) {
                    ItemStack item = inv.get(i);
                    if (EnchantmentHelper.hasVanishingCurse(item) || itemsToKeep.isEmpty() || item.isEmpty()) {
                        inv.set(i, ItemStack.EMPTY);
                        continue;
                    }

                    final org.bukkit.inventory.ItemStack bukkitStack = item.getBukkitStack();
                    boolean keep = false;
                    final Iterator<org.bukkit.inventory.ItemStack> iterator = itemsToKeep.iterator();
                    while (iterator.hasNext()) {
                        final org.bukkit.inventory.ItemStack itemStack = iterator.next();
                        if (bukkitStack.equals(itemStack)) {
                            iterator.remove();
                            keep = true;
                            break;
                        }
                    }

                    if (!keep) {
                        inv.set(i, ItemStack.EMPTY);
                    }
                }
            }
            // Paper end - PlayerDeathEvent#getItemsToKeep

        """);
        source.replace("after ServerPlayer/die(DamageSource)/modifiers", "before ServerPlayer/die(DamageSource)/flag", """
                // this.gameEvent(GameEvent.ENTITY_DIE); // Paper - move below event cancellation check
        """);
        source.replace("ServerPlayer/die(DamageSource)/loot", """
                List<DefaultDrop> loot = new java.util.ArrayList<>(this.getInventory().getContainerSize()); // Paper - Restore vanilla drops behavior
        """);
        source.replace("after ServerPlayer/die(DamageSource)/call isEmpty", "after ServerPlayer/die(DamageSource)/call asCraftMirror", """
                            loot.add(new DefaultDrop(item, stack -> this.drop(stack, true, false, false))); // Paper - Restore vanilla drops behavior; drop function taken from Inventory#dropAll (don't fire drop event)
        """);
        source.insert("after ServerPlayer/die(DamageSource)/if [2/11]", """
                if (this.shouldDropLoot() && this.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) { // Paper - fix player loottables running when mob loot gamerule is false
        """);
        source.replace("after ServerPlayer/die(DamageSource)/call dropFromLootTable", "before ServerPlayer/die(DamageSource)/call clear", """
                loot.addAll(this.drops); // Paper
        """);
        source.insert("after ServerPlayer/die(DamageSource)/call clear", """
                } // Paper - fix player loottables running when mob loot gamerule is false
        """);
        source.replace("ServerPlayer/die(DamageSource)/event",
        //? if >= 1.20.6 {
            """
                org.bukkit.event.entity.PlayerDeathEvent event = CraftEventFactory.callPlayerDeathEvent(this, damageSource, loot, PaperAdventure.asAdventure(defaultMessage), keepInventory); // Paper - Adventure
                // Paper start - cancellable death event
                if (event.isCancelled()) {
                    // make compatible with plugins that might have already set the health in an event listener
                    if (this.getHealth() <= 0) {
                        this.setHealth((float) event.getReviveHealth());
                    }
                    return;
                }
                this.gameEvent(GameEvent.ENTITY_DIE); // moved from the top of this method
                // Paper end
        """);
        //?} else {
        /*    """
                org.bukkit.event.entity.PlayerDeathEvent event = CraftEventFactory.callPlayerDeathEvent(this, loot, PaperAdventure.asAdventure(defaultMessage), keepInventory); // Paper - Adventure
                // Paper start - cancellable death event
                if (event.isCancelled()) {
                    // make compatible with plugins that might have already set the health in an event listener
                    if (this.getHealth() <= 0) {
                        this.setHealth((float) event.getReviveHealth());
                    }
                    return;
                }
                this.gameEvent(GameEvent.ENTITY_DIE); // moved from the top of this method
                // Paper end
        """);
        *///?}
        source.replace("ServerPlayer/die(DamageSource)/call closeContainer", """
                    this.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.DEATH); // Paper - Inventory close reason
        """);
        source.replace("ServerPlayer/die(DamageSource)/deathMessage", """
                net.kyori.adventure.text.Component deathMessage = event.deathMessage() != null ? event.deathMessage() : net.kyori.adventure.text.Component.empty(); // Paper - Adventure
        """);
        source.replace("before ServerPlayer/die(DamageSource)/call length", "after ServerPlayer/die(DamageSource)/if [6/11]", """
                if (deathMessage != null && deathMessage != net.kyori.adventure.text.Component.empty() && flag) { // Paper - Adventure // TODO: allow plugins to override?
                    Component ichatbasecomponent = PaperAdventure.asVanilla(deathMessage); // Paper - Adventure
        """);
        source.replace("ServerPlayer/die(DamageSource)/call dropExperience", """
                if (event.shouldDropExperience()) this.dropExperience(); // Paper - tie to event
        """);
        source.replace("ServerPlayer/die(DamageSource)/call clearContent", """
                    // Paper start - PlayerDeathEvent#getItemsToKeep
                    for (NonNullList<ItemStack> inv : this.getInventory().compartments) {
                        processKeep(event, inv);
                    }
                    processKeep(event, null);
                    // Paper end - PlayerDeathEvent#getItemsToKeep
        """);
        source.replace("after ServerPlayer/hurt(DamageSource, float)/if [5/7]", "after ServerPlayer/hurt(DamageSource, float)/call hurt", """
                        // Paper start - cancellable death events
                        //return super.hurt(source, amount);
                        this.queueHealthUpdatePacket = true;
                        boolean damaged = super.hurt(source, amount);
                        this.queueHealthUpdatePacket = false;
                        if (this.queuedHealthUpdatePacket != null) {
                            this.connection.send(this.queuedHealthUpdatePacket);
                            this.queuedHealthUpdatePacket = null;
                        }
                        return damaged;
                        // Paper end
        """);
        source.insert("after ServerPlayer/changeDimension(ServerLevel, PlayerTeleportEvent.TeleportCause)/logical_complement", """
                        if (this.level().paperConfig().misc.disableEndCredits) this.seenCredits = true; // Paper - Option to disable end credits
        """);
        source.replace("after ServerPlayer/changeDimension(ServerLevel, PlayerTeleportEvent.TeleportCause)/primitive_type", "before ServerPlayer/changeDimension(ServerLevel, PlayerTeleportEvent.TeleportCause)/playerlist", """
                        this.connection.send(new ClientboundChangeDifficultyPacket(worldserver.getDifficulty(), this.level().getLevelData().isDifficultyLocked())); // Paper - per level difficulty
        """);
        source.insert("after ServerPlayer/changeDimension(ServerLevel, PlayerTeleportEvent.TeleportCause)/if [7/7]", """
                    // Paper start - Reset shield blocking on dimension change
                    if (this.isBlocking()) {
                        this.stopUsingItem();
                    }
                    // Paper end - Reset shield blocking on dimension change
        """);
        source.insert("before ServerPlayer/triggerDimensionChangeTriggers(ServerLevel)/call trigger [1/3]", """
                // Paper start - Add option for strict advancement dimension checks
                if (io.papermc.paper.configuration.GlobalConfiguration.get().misc.strictAdvancementDimensionCheck) {
                    maindimensionkey = resourcekey;
                    maindimensionkey1 = resourcekey1;
                }
                // Paper end - Add option for strict advancement dimension checks
        """);
        source.replace("before ServerPlayer/getBedResult(BlockPos, Direction)/call getYRot", "before ServerPlayer/getBedResult(BlockPos, Direction)/call isDay", """
                        this.setRespawnPosition(this.level().dimension(), blockposition, this.getYRot(), false, true, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.BED); // Paper - Add PlayerSetSpawnEvent
        """);
        source.replace("head ServerPlayer/isInvulnerableTo(DamageSource)/block", "tail ServerPlayer/isInvulnerableTo(DamageSource)", """
                return super.isInvulnerableTo(damageSource) || this.isChangingDimension()  || !this.level().paperConfig().collisions.allowPlayerCrammingDamage && damageSource == damageSources().cramming(); // Paper - disable player cramming
        """);
        source.replace("after ServerPlayer/openMenu(MenuProvider)/container", "before ServerPlayer/openMenu(MenuProvider)/not_equal_to", """

                    Component title = null; // Paper - Add titleOverride to InventoryOpenEvent
                    // CraftBukkit start - Inventory open hook
        """);
        source.replace("after ServerPlayer/openMenu(MenuProvider)/cancelled", "before ServerPlayer/openMenu(MenuProvider)/conditional_and", """
                        // Paper start - Add titleOverride to InventoryOpenEvent
                        final com.mojang.datafixers.util.Pair<net.kyori.adventure.text.Component, AbstractContainerMenu> result = CraftEventFactory.callInventoryOpenEventWithTitle(this, container, cancelled);
                        container = result.getSecond();
                        title = PaperAdventure.asVanilla(result.getFirst());
                        // Paper end - Add titleOverride to InventoryOpenEvent
        """);
        source.replace("ServerPlayer/openMenu(MenuProvider)/call send", """
                        if (!this.isImmobile()) this.connection.send(new ClientboundOpenScreenPacket(container.containerId, container.getType(), Objects.requireNonNullElseGet(title, container::getTitle))); // Paper - Add titleOverride to InventoryOpenEvent
        """);
        source.replace("after ServerPlayer/openHorseInventory(AbstractHorse, Container)/not_equal_to", "after ServerPlayer/openHorseInventory(AbstractHorse, Container)/call closeContainer", """
                    this.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.OPEN_NEW); // Paper - Inventory close reason
        """);
        source.replace("head ServerPlayer/closeContainer()/block", "before ServerPlayer/closeContainer()/call send", """
                // Paper start - Inventory close reason
                this.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNKNOWN);
            }
            @Override
            public void closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason reason) {
                CraftEventFactory.handleInventoryCloseEvent(this, reason); // CraftBukkit
                // Paper end - Inventory close reason
        """);
        source.insert("after ServerPlayer/closeContainer()", """
            // Paper start - special close for unloaded inventory
            @Override
            public void closeUnloadedInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason reason) {
                // copied from above
                CraftEventFactory.handleInventoryCloseEvent(this, reason); // CraftBukkit
                // Paper end
                // copied from below
                this.connection.send(new ClientboundContainerClosePacket(this.containerMenu.containerId));
                this.containerMenu = this.inventoryMenu;
                // do not run close logic
            }
            // Paper end - special close for unloaded inventory
        """);
        source.insert("before ServerPlayer/disconnect()/if", """

                // Paper start - Workaround vehicle not tracking the passenger disconnection dismount
                if (this.isPassenger() && this.getVehicle() instanceof ServerPlayer) {
                    this.stopRiding();
                }
                // Paper end - Workaround vehicle not tracking the passenger disconnection dismount

        """);
        source.replace("head ServerPlayer/setGameMode(GameType)", "tail ServerPlayer/setGameMode(GameType)/block [2/5]", """
                // Paper start - Expand PlayerGameModeChangeEvent
                org.bukkit.event.player.PlayerGameModeChangeEvent event = this.setGameMode(gameMode, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.UNKNOWN, null);
                return event == null ? false : event.isCancelled();
            }
            @Nullable
            public org.bukkit.event.player.PlayerGameModeChangeEvent setGameMode(GameType gameMode, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause cause, @Nullable net.kyori.adventure.text.Component message) {
                org.bukkit.event.player.PlayerGameModeChangeEvent event = this.gameMode.changeGameModeForPlayer(gameMode, cause, message);
                if (event == null || event.isCancelled()) {
                    return null;
                    // Paper end - Expand PlayerGameModeChangeEvent
        """);
        source.replace("after ServerPlayer/setGameMode(GameType)/call updateEffectVisibility", "tail ServerPlayer/setGameMode(GameType)/block [3/5]", """
                    return event; // Paper - Expand PlayerGameModeChangeEvent
        """);
        source.insert("head ServerPlayer/sendChatMessage(OutgoingChatMessage, boolean, ChatType.Bound)", """
                // Paper start
                this.sendChatMessage(message, filterMaskEnabled, params, null);
            }
            public void sendChatMessage(OutgoingChatMessage message, boolean filterMaskEnabled, ChatType.Bound params, @Nullable Component unsigned) {
                // Paper end
        """);
        source.replace("after ServerPlayer/sendChatMessage(OutgoingChatMessage, boolean, ChatType.Bound)/parenthesized", "after ServerPlayer/sendChatMessage(OutgoingChatMessage, boolean, ChatType.Bound)/call sendToPlayer", """
                    message.sendToPlayer(this, filterMaskEnabled, params, unsigned); // Paper
        """);
        source.insert("before ServerPlayer/updateOptions(ClientInformation)", """
            // Paper start - Client option API
            private java.util.Map<com.destroystokyo.paper.ClientOption<?>, ?> getClientOptionMap(String locale, int viewDistance, com.destroystokyo.paper.ClientOption.ChatVisibility chatVisibility, boolean chatColors, com.destroystokyo.paper.PaperSkinParts skinParts, org.bukkit.inventory.MainHand mainHand, boolean allowsServerListing, boolean textFilteringEnabled) {
                java.util.Map<com.destroystokyo.paper.ClientOption<?>, Object> map = new java.util.HashMap<>();
                map.put(com.destroystokyo.paper.ClientOption.LOCALE, locale);
                map.put(com.destroystokyo.paper.ClientOption.VIEW_DISTANCE, viewDistance);
                map.put(com.destroystokyo.paper.ClientOption.CHAT_VISIBILITY, chatVisibility);
                map.put(com.destroystokyo.paper.ClientOption.CHAT_COLORS_ENABLED, chatColors);
                map.put(com.destroystokyo.paper.ClientOption.SKIN_PARTS, skinParts);
                map.put(com.destroystokyo.paper.ClientOption.MAIN_HAND, mainHand);
                map.put(com.destroystokyo.paper.ClientOption.ALLOW_SERVER_LISTINGS, allowsServerListing);
                map.put(com.destroystokyo.paper.ClientOption.TEXT_FILTERING_ENABLED, textFilteringEnabled);
                return map;
            }
            // Paper end

        """);
        source.insert("head ServerPlayer/updateOptions(ClientInformation)", """
                new com.destroystokyo.paper.event.player.PlayerClientOptionsChangeEvent(getBukkitEntity(), getClientOptionMap(clientOptions.language(), clientOptions.viewDistance(), com.destroystokyo.paper.ClientOption.ChatVisibility.valueOf(clientOptions.chatVisibility().name()), clientOptions.chatColors(), new com.destroystokyo.paper.PaperSkinParts(clientOptions.modelCustomisation()), clientOptions.mainHand() == HumanoidArm.LEFT ? MainHand.LEFT : MainHand.RIGHT, clientOptions.allowsListing(), clientOptions.textFilteringEnabled())).callEvent(); // Paper - settings event
        """);
        source.replace("ServerPlayer/updateOptions(ClientInformation)/call equals", """
                if (this.language == null || !this.language.equals(clientOptions.language())) { // Paper
        """);
        source.insert("tail ServerPlayer/updateOptions(ClientInformation)/block [3/3]", """
                    this.server.server.getPluginManager().callEvent(new com.destroystokyo.paper.event.player.PlayerLocaleChangeEvent(this.getBukkitEntity(), this.language, clientOptions.language())); // Paper
        """);
        source.insert("before ServerPlayer/updateOptions(ClientInformation)/assignment [1/6]", """
                // Paper start - don't call options events on login
                updateOptionsNoEvents(clientOptions);
            }
            public void updateOptionsNoEvents(ClientInformation clientOptions) {
                // Paper end
        """);
        source.insert("before ServerPlayer/updateOptions(ClientInformation)/call viewDistance", """
                this.adventure$locale = java.util.Objects.requireNonNullElse(net.kyori.adventure.translation.Translator.parseLocale(this.language), java.util.Locale.US); // Paper
        """);
        source.insert("before ServerPlayer/setCamera(Entity)/world", """
                    // Paper start - Add PlayerStartSpectatingEntityEvent and PlayerStopSpectatingEntity
                    if (this.camera == this) {
                        com.destroystokyo.paper.event.player.PlayerStopSpectatingEntityEvent playerStopSpectatingEntityEvent = new com.destroystokyo.paper.event.player.PlayerStopSpectatingEntityEvent(this.getBukkitEntity(), entity1.getBukkitEntity());
                        if (!playerStopSpectatingEntityEvent.callEvent()) {
                            this.camera = entity1; // rollback camera entity again
                            return;
                        }
                    } else {
                        com.destroystokyo.paper.event.player.PlayerStartSpectatingEntityEvent playerStartSpectatingEntityEvent = new com.destroystokyo.paper.event.player.PlayerStartSpectatingEntityEvent(this.getBukkitEntity(), entity1.getBukkitEntity(), entity.getBukkitEntity());
                        if (!playerStartSpectatingEntityEvent.callEvent()) {
                            this.camera = entity1; // rollback camera entity again
                            return;
                        }
                    }
                    // Paper end - Add PlayerStartSpectatingEntityEvent and PlayerStopSpectatingEntity
        """);
        source.insert("before ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean)", """
            @Deprecated // Paper - Add PlayerSetSpawnEvent
        """);
        source.replace("head ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean)", "tail ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean)", """
                // Paper start - Add PlayerSetSpawnEvent
                this.setRespawnPosition(dimension, pos, angle, forced, sendMessage, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.UNKNOWN);
        """);
        source.insert("after ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean)", """
            @Deprecated
            public boolean setRespawnPosition(ResourceKey<Level> dimension, @Nullable BlockPos pos, float angle, boolean forced, boolean sendMessage, PlayerSpawnChangeEvent.Cause cause) {
                return this.setRespawnPosition(dimension, pos, angle, forced, sendMessage, cause == PlayerSpawnChangeEvent.Cause.RESET ?
                    com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.PLAYER_RESPAWN : com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.valueOf(cause.name()));
            }
            public boolean setRespawnPosition(ResourceKey<Level> dimension, @Nullable BlockPos pos, float angle, boolean forced, boolean sendMessage, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause cause) {
                Location spawnLoc = null;
                boolean willNotify = false;
                if (pos != null) {
                    boolean flag2 = pos.equals(this.respawnPosition) && dimension.equals(this.respawnDimension);
                    spawnLoc = io.papermc.paper.util.MCUtil.toLocation(this.getServer().getLevel(dimension), pos);
                    spawnLoc.setYaw(angle);
                    willNotify = sendMessage && !flag2;
                }
        """);
        source.replace("before ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean, PlayerSpawnChangeEvent.Cause)", "after ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean, PlayerSpawnChangeEvent.Cause)/newSpawn", """
                PlayerSpawnChangeEvent dumbEvent = new PlayerSpawnChangeEvent(this.getBukkitEntity(), spawnLoc, forced,
                    cause == com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.PLAYER_RESPAWN ? PlayerSpawnChangeEvent.Cause.RESET : PlayerSpawnChangeEvent.Cause.valueOf(cause.name()));
                dumbEvent.callEvent();
        """);
        source.replace("before ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean, PlayerSpawnChangeEvent.Cause)/event", "after ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean, PlayerSpawnChangeEvent.Cause)/return", """
                com.destroystokyo.paper.event.player.PlayerSetSpawnEvent event = new com.destroystokyo.paper.event.player.PlayerSetSpawnEvent(this.getBukkitEntity(), cause, dumbEvent.getNewSpawn(), dumbEvent.isForced(), willNotify, willNotify ? net.kyori.adventure.text.Component.translatable("block.minecraft.set_spawn") : null);
                event.setCancelled(dumbEvent.isCancelled());
                if (!event.callEvent()) {
                    return false;
        """);
        source.replace("before ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean, PlayerSpawnChangeEvent.Cause)/call getNewSpawn", "after ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean, PlayerSpawnChangeEvent.Cause)/call isForced", """
                if (event.getLocation() != null) {
                    dimension = event.getLocation().getWorld() != null ? ((CraftWorld) event.getLocation().getWorld()).getHandle().dimension() : dimension;
                    pos = io.papermc.paper.util.MCUtil.toBlockPosition(event.getLocation());
                    angle = event.getLocation().getYaw();
                    forced = event.isForced();
                    // Paper end - Add PlayerSetSpawnEvent
        """);
        source.replace("before ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean, PlayerSpawnChangeEvent.Cause)/if [2/4]", "after ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean, PlayerSpawnChangeEvent.Cause)/string_literal", """
                    if (event.willNotifyPlayer() && event.getNotification() != null) { // Paper - Add PlayerSetSpawnEvent
                        this.sendSystemMessage(PaperAdventure.asVanilla(event.getNotification())); // Paper - Add PlayerSetSpawnEvent
        """);
        source.replace("before ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean, PlayerSpawnChangeEvent.Cause)/assignment [9/16]", "tail ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean, PlayerSpawnChangeEvent.Cause)/block [5/7]", """
                    this.respawnPosition = pos;
                    this.respawnDimension = dimension;
                    this.respawnAngle = angle;
                    this.respawnForced = forced;
        """);
        source.insert("tail ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean, PlayerSpawnChangeEvent.Cause)", """
                return true; // Paper - Add PlayerSetSpawnEvent
        """);
        source.replace("head ServerPlayer/drop(ItemStack, boolean, boolean)", "after ServerPlayer/drop(ItemStack, boolean, boolean)/call drop", """
            public ItemEntity drop(ItemStack stack, boolean throwRandomly, boolean retainOwnership, boolean callDropEvent) { // Paper - Restore vanilla drops behavior; override method with most params
                ItemEntity entityitem = super.drop(stack, throwRandomly, retainOwnership, callDropEvent); // Paper - Restore vanilla drops behavior; override method with most params
        """);
        source.replace("ServerPlayer/drop(ItemStack, boolean, boolean)/call get", """
                            this.awardStat(Stats.ITEM_DROPPED.get(itemstack1.getItem()), itemstack1.getCount()); // Paper - Fix PlayerDropItemEvent using wrong item
        """);
        source.insert("head ServerPlayer/loadGameTypes(CompoundTag)", """
                // Paper start - Expand PlayerGameModeChangeEvent
                if (this.server.getForcedGameType() != null && this.server.getForcedGameType() != ServerPlayer.readPlayerMode(nbt, "playerGameType")) {
                    if (new org.bukkit.event.player.PlayerGameModeChangeEvent(this.getBukkitEntity(), org.bukkit.GameMode.getByValue(this.server.getDefaultGameType().getId()), org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.DEFAULT_GAMEMODE, null).callEvent()) {
                        this.gameMode.setGameModeForPlayer(this.server.getForcedGameType(), GameType.DEFAULT_MODE);
                    } else {
                        this.gameMode.setGameModeForPlayer(ServerPlayer.readPlayerMode(nbt,"playerGameType"), ServerPlayer.readPlayerMode(nbt, "previousPlayerGameType"));
                    }
                    return;
                }
                // Paper end - Expand PlayerGameModeChangeEvent
        """);
        //? if >= 1.20.6 {
        source.insert("before ServerPlayer/stopRiding()/entity", """
                // Paper start - Force entity dismount during teleportation
                this.stopRiding(false);
            }
            @Override
            public void stopRiding(boolean suppressCancellation) {
                // Paper end - Force entity dismount during teleportation
        """);
        source.replace("before ServerPlayer/stopRiding()/call stopRiding", "before ServerPlayer/stopRiding()/if", """
                super.stopRiding(suppressCancellation); // Paper - Force entity dismount during teleportation
        """);
        //?}
        source.replace("head ServerPlayer/isImmobile()/block", "tail ServerPlayer/isImmobile()", """
                return super.isImmobile() || (this.connection != null && this.connection.isDisconnected()); // Paper - Fix duplication bugs
        """);
        source.insert("after ServerPlayer/reset()/call stopUsingItem", """
                this.setAirSupply(this.getMaxAirSupply()); // Paper - Reset players airTicks on respawn
        """);
    }
}
