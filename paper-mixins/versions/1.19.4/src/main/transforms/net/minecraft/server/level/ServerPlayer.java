package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerPlayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent;
        """);
        source.insert("after access DamageSource", """
        import net.minecraft.world.damagesource.DamageSources;
        """);
        source.insert("before access Bukkit", """
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        """);
        source.insert("after ServerPlayer/LOGGER", """
            public long lastSave = MinecraftServer.currentTick; // Paper
        """);
        source.insert("after ServerPlayer/wonGame", """
            private int containerUpdateDelay; // Paper
            public long loginTime; // Paper
            public int patrolSpawnDelay; // Paper - per player patrol spawns
            // Paper start - cancellable death event
            public boolean queueHealthUpdatePacket = false;
            public net.minecraft.network.protocol.game.ClientboundSetHealthPacket queuedHealthUpdatePacket;
            // Paper end
            // Paper start - mob spawning rework
            public static final int MOBCATEGORY_TOTAL_ENUMS = net.minecraft.world.entity.MobCategory.values().length;
            public final int[] mobCounts = new int[MOBCATEGORY_TOTAL_ENUMS]; // Paper
            public final com.destroystokyo.paper.util.PooledHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> cachedSingleMobDistanceMap;
            // Paper end
        """);
        source.insert("before ServerPlayer/listName", """
            public net.kyori.adventure.text.Component adventure$displayName; // Paper
        """);
        source.insert("after ServerPlayer/sentListPacket", """
            public boolean supressTrackerForLogin = false; // Paper
        """);
        source.replace("ServerPlayer/kickLeaveMessage", "");
        source.replace("after ServerPlayer/kickLeaveMessage", "before ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile)", """
            // CraftBukkit end
            public boolean isRealPlayer; // Paper
            public double lastEntitySpawnRadiusSquared; // Paper - optimise isOutsideRange, this field is in blocks
            public final com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> cachedSingleHashSet; // Paper
            public PlayerNaturallySpawnCreaturesEvent playerNaturallySpawnedEvent; // Paper
            public org.bukkit.event.player.PlayerQuitEvent.QuitReason quitReason = null; // Paper - there are a lot of changes to do if we change all methods leading to the event

        """);
        source.replace("after ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile)/use Level", "before ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile)/new WardenSpawnTracker", """
                this.allowsListing = false; // Paper - Set to false by default... wait for packet sent by client to populate
        """);
        source.insert("after ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile)/anonymous/sendInitialData(AbstractContainerMenu, NonNullList<ItemStack>, ItemStack, int[])", """

                    // Paper start
                    @Override
                    public void sendOffHandSlotChange() {
                        ServerPlayer.this.connection.send(new ClientboundContainerSetSlotPacket(ServerPlayer.this.inventoryMenu.containerId, ServerPlayer.this.inventoryMenu.incrementStateId(), net.minecraft.world.inventory.InventoryMenu.SHIELD_SLOT, ServerPlayer.this.inventoryMenu.getSlot(net.minecraft.world.inventory.InventoryMenu.SHIELD_SLOT).getItem().copy()));
                    }
                    // Paper end
        """);
        source.insert("after ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile)/anonymous/slotChanged(AbstractContainerMenu, int, ItemStack)", """
                    // Paper start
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
                    // Paper end
        """);
        source.replace("after ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile)/float_literal", "after ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile)/call fudgeSpawnLocation", """
                //this.fudgeSpawnLocation(world); // Paper - don't move to spawn on login, only first join

                this.cachedSingleHashSet = new com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<>(this); // Paper
        """);
        source.insert("after ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile)/call getScoreboardName", """
                this.adventure$displayName = net.kyori.adventure.text.Component.text(this.getScoreboardName()); // Paper
        """);
        source.insert("tail ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile)", """
                this.cachedSingleMobDistanceMap = new com.destroystokyo.paper.util.PooledHashSets.PooledObjectLinkedOpenHashSet<>(this); // Paper
        """);
        source.replace("before ServerPlayer/fudgeSpawnLocation(ServerLevel)/if [5/5]", "before ServerPlayer/fudgeSpawnLocation(ServerLevel)/break", """
                            if (world.noCollision(this, this.getBoundingBox(), true)) { // Paper - make sure this loads chunks, we default to NOT loading now
        """);
        source.replace("before ServerPlayer/fudgeSpawnLocation(ServerLevel)/while_loop", "before ServerPlayer/fudgeSpawnLocation(ServerLevel)/call setPos", """
                    while (!world.noCollision(this, this.getBoundingBox(), true) && this.getY() < (double) (world.getMaxBuildHeight() - 1)) { // Paper - make sure this loads chunks, we default to NOT loading now
        """);
        source.replace("ServerPlayer/addAdditionalSaveData(CompoundTag)/conditional_and", """
                if (persistVehicle && entity1 != null && entity != this && entity.hasExactlyOnePlayerPassenger() && !entity.isRemoved()) { // Paper
        """);
        source.replace("ServerPlayer/spawnIn(Level)/call setPos", """
                    this.setPosRaw(position.x(), position.y(), position.z()); // Paper - don't register to chunks yet
        """);
        source.replace("before ServerPlayer/tick()/call broadcastChanges", "after ServerPlayer/tick()/call closeContainer", """
                // Paper start - Configurable container update tick rate
                if (--containerUpdateDelay <= 0) {
                    this.containerMenu.broadcastChanges();
                    containerUpdateDelay = level.paperConfig().tickRates.containerUpdate;
                }
                // Paper end
                if (!this.level.isClientSide && this.containerMenu != this.inventoryMenu && (isImmobile() || !this.containerMenu.stillValid(this))) { // Paper - auto close while frozen
                    this.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.CANT_USE); // Paper
        """);
        source.replace("ServerPlayer/doTick()/call isSpectator", """
                    if (valid && !this.isSpectator() || !this.touchingUnloadedChunk()) { // Paper - don't tick dead players that are not in the world currently (pending respawn)
        """);
        source.insert("before ServerPlayer/die(DamageSource)", """
            // Paper start - process inventory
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
            // Paper end

        """);
        source.insert("after ServerPlayer/die(DamageSource)/if [2/11]", """
                if (this.shouldDropLoot() && this.level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) { // Paper - preserve this check from vanilla
        """);
        source.insert("after ServerPlayer/die(DamageSource)/call clear", """
                } // Paper
        """);
        source.replace("ServerPlayer/die(DamageSource)/event", """
                org.bukkit.event.entity.PlayerDeathEvent event = CraftEventFactory.callPlayerDeathEvent(this, loot, PaperAdventure.asAdventure(defaultMessage), defaultMessage.getString(), keepInventory); // Paper - Adventure
                // Paper start - cancellable death event
                if (event.isCancelled()) {
                    // make compatible with plugins that might have already set the health in an event listener
                    if (this.getHealth() <= 0) {
                        this.setHealth((float) event.getReviveHealth());
                    }
                    return;
                }
                // Paper end
        """);
        source.replace("ServerPlayer/die(DamageSource)/call closeContainer", """
                    this.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.DEATH); // Paper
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
                    // Paper start - replace logic
                    for (NonNullList<ItemStack> inv : this.getInventory().compartments) {
                        processKeep(event, inv);
                    }
                    processKeep(event, null);
                    // Paper end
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
                        if (level.paperConfig().misc.disableEndCredits) this.seenCredits = true; // Paper - Toggle to always disable end credits
        """);
        source.replace("after ServerPlayer/changeDimension(ServerLevel, PlayerTeleportEvent.TeleportCause)/call isFlat", "before ServerPlayer/changeDimension(ServerLevel, PlayerTeleportEvent.TeleportCause)/playerlist", """
                        this.connection.send(new ClientboundChangeDifficultyPacket(worldserver.getDifficulty(), this.level.getLevelData().isDifficultyLocked())); // Paper - fix difficulty sync issue
        """);
        source.insert("after ServerPlayer/changeDimension(ServerLevel, PlayerTeleportEvent.TeleportCause)/call setLevel", """
                        this.moveTo(exit.getX(), exit.getY(), exit.getZ(), exit.getYaw(), exit.getPitch()); // Paper - Set the location before
        """);
        source.insert("after ServerPlayer/changeDimension(ServerLevel, PlayerTeleportEvent.TeleportCause)/if [7/7]", """
                    // Paper start
                    if (this.isBlocking()) {
                        this.stopUsingItem();
                    }
                    // Paper end
        """);
        source.insert("after ServerPlayer/triggerDimensionChangeTriggers(ServerLevel)/maindimensionkey1", """
                // Paper start - config for strict advancement checks for dimensions
                if (io.papermc.paper.configuration.GlobalConfiguration.get().misc.strictAdvancementDimensionCheck) {
                    maindimensionkey = resourcekey;
                    maindimensionkey1 = resourcekey1;
                }
                // Paper end
        """);
        source.replace("before ServerPlayer/getBedResult(BlockPos, Direction)/call getYRot", "before ServerPlayer/getBedResult(BlockPos, Direction)/call isDay", """
                        this.setRespawnPosition(this.level.dimension(), blockposition, this.getYRot(), false, true, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.BED); // Paper - PlayerSetSpawnEvent
        """);
        source.replace("head ServerPlayer/isInvulnerableTo(DamageSource)/block", "tail ServerPlayer/isInvulnerableTo(DamageSource)", """
                return super.isInvulnerableTo(damageSource) || this.isChangingDimension()  || !level.paperConfig().collisions.allowPlayerCrammingDamage && damageSource == damageSources().cramming(); // Paper - disable player cramming
        """);
        source.replace("ServerPlayer/openMenu(MenuProvider)/call send", """
                        if (!isImmobile()) this.connection.send(new ClientboundOpenScreenPacket(container.containerId, container.getType(), container.getTitle())); // Paper
        """);
        source.replace("after ServerPlayer/openHorseInventory(AbstractHorse, Container)/not_equal_to", "after ServerPlayer/openHorseInventory(AbstractHorse, Container)/call closeContainer", """
                    this.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.OPEN_NEW); // Paper
        """);
        source.replace("head ServerPlayer/closeContainer()/block", "before ServerPlayer/closeContainer()/call send", """
                // Paper start
                this.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNKNOWN);
            }
            @Override
            public void closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason reason) {
                CraftEventFactory.handleInventoryCloseEvent(this, reason); // CraftBukkit
                // Paper end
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

                // Paper start - Workaround an issue where the vehicle doesn't track the passenger disconnection dismount.
                if (this.isPassenger() && this.getVehicle() instanceof ServerPlayer) {
                    this.stopRiding();
                }
                // Paper end

        """);
        source.replace("head ServerPlayer/setGameMode(GameType)", "tail ServerPlayer/setGameMode(GameType)/block [2/5]", """
                // Paper start - Add cause and nullable message to event
                org.bukkit.event.player.PlayerGameModeChangeEvent event = this.setGameMode(gameMode, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.UNKNOWN, null);
                return event == null ? false : event.isCancelled();
            }
            public org.bukkit.event.player.PlayerGameModeChangeEvent setGameMode(GameType gameMode, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause cause, net.kyori.adventure.text.Component message) {
                org.bukkit.event.player.PlayerGameModeChangeEvent event = this.gameMode.changeGameModeForPlayer(gameMode, cause, message);
                if (event == null || event.isCancelled()) {
                    // Paper end
                    return null;
        """);
        source.replace("after ServerPlayer/setGameMode(GameType)/call updateEffectVisibility", "tail ServerPlayer/setGameMode(GameType)/block [3/5]", """
                    return event; // Paper
        """);
        source.replace("before ServerPlayer/sendSystemMessage(Component, boolean)/call send", "after ServerPlayer/sendSystemMessage(Component, boolean)/access send", """
                    this.connection.send(new ClientboundSystemChatPacket(PaperAdventure.asAdventure(message), overlay), PacketSendListener.exceptionallySend(() -> { // Paper - Adventure
        """);
        source.replace("ServerPlayer/sendSystemMessage(Component, boolean)/string_literal", """
                            return new ClientboundSystemChatPacket(PaperAdventure.asAdventure(Component.translatable("multiplayer.message_not_delivered", ichatmutablecomponent).withStyle(ChatFormatting.RED)), false); // Paper - Adventure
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
        source.replace("ServerPlayer/locale", """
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
            public String locale = null; // CraftBukkit - add, lowercase // Paper - default to null
            public java.util.Locale adventure$locale = java.util.Locale.US; // Paper
        """);
        source.insert("head ServerPlayer/updateOptions(ServerboundClientInformationPacket)", """
                new com.destroystokyo.paper.event.player.PlayerClientOptionsChangeEvent(getBukkitEntity(), getClientOptionMap(packet.language, packet.viewDistance, com.destroystokyo.paper.ClientOption.ChatVisibility.valueOf(packet.chatVisibility().name()), packet.chatColors(), new com.destroystokyo.paper.PaperSkinParts(packet.modelCustomisation()), packet.mainHand() == HumanoidArm.LEFT ? MainHand.LEFT : MainHand.RIGHT, packet.allowsListing(), packet.textFilteringEnabled())).callEvent(); // Paper - settings event
        """);
        source.replace("ServerPlayer/updateOptions(ServerboundClientInformationPacket)/call equals", """
                if (this.locale == null || !this.locale.equals(packet.language)) { // Paper - check for null
        """);
        source.insert("tail ServerPlayer/updateOptions(ServerboundClientInformationPacket)/block [3/3]", """
                    this.server.server.getPluginManager().callEvent(new com.destroystokyo.paper.event.player.PlayerLocaleChangeEvent(this.getBukkitEntity(), this.locale, packet.language)); // Paper
        """);
        source.insert("before ServerPlayer/updateOptions(ServerboundClientInformationPacket)/access viewDistance", """
                // Paper start
                this.adventure$locale = net.kyori.adventure.translation.Translator.parseLocale(this.locale);
                this.connection.connection.channel.attr(PaperAdventure.LOCALE_ATTRIBUTE).set(this.adventure$locale);
                // Paper end
        """);
        source.insert("before ServerPlayer/setCamera(Entity)/world", """
                    // Paper start - Add PlayerStartSpectatingEntityEvent and PlayerStopSpectatingEntity Event
                    if (this.camera == this) {
                        com.destroystokyo.paper.event.player.PlayerStopSpectatingEntityEvent playerStopSpectatingEntityEvent = new com.destroystokyo.paper.event.player.PlayerStopSpectatingEntityEvent(this.getBukkitEntity(), entity1.getBukkitEntity());
                        if (!playerStopSpectatingEntityEvent.callEvent()) {
                            return;
                        }
                    } else {
                        com.destroystokyo.paper.event.player.PlayerStartSpectatingEntityEvent playerStartSpectatingEntityEvent = new com.destroystokyo.paper.event.player.PlayerStartSpectatingEntityEvent(this.getBukkitEntity(), entity1.getBukkitEntity(), entity.getBukkitEntity());
                        if (!playerStartSpectatingEntityEvent.callEvent()) {
                            return;
                        }
                    }
                    // Paper end
        """);
        source.replace("after ServerPlayer/setCamera(Entity)/if [1/3]", "tail ServerPlayer/setCamera(Entity)", "");
        source.insert("before ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean)", """
            @Deprecated // Paper
        """);
        source.replace("head ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean)", "tail ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean)", """
                // Paper start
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
                    // Paper end
        """);
        source.replace("before ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean, PlayerSpawnChangeEvent.Cause)/if [2/4]", "after ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean, PlayerSpawnChangeEvent.Cause)/string_literal", """
                    if (event.willNotifyPlayer() && event.getNotification() != null) { // Paper
                        this.sendSystemMessage(PaperAdventure.asVanilla(event.getNotification())); // Paper
        """);
        source.replace("before ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean, PlayerSpawnChangeEvent.Cause)/assignment [9/16]", "tail ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean, PlayerSpawnChangeEvent.Cause)/block [5/7]", """
                    this.respawnPosition = pos;
                    this.respawnDimension = dimension;
                    this.respawnAngle = angle;
                    this.respawnForced = forced;
        """);
        source.insert("tail ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean, PlayerSpawnChangeEvent.Cause)", """
                return true; // Paper
        """);
        source.insert("tail ServerPlayer/trackChunk(ChunkPos, Packet<?>)", """
                // Paper start
                if(io.papermc.paper.event.packet.PlayerChunkLoadEvent.getHandlerList().getRegisteredListeners().length > 0){
                    new io.papermc.paper.event.packet.PlayerChunkLoadEvent(this.getBukkitEntity().getWorld().getChunkAt(chunkPos.longKey), this.getBukkitEntity()).callEvent();
                }
                // Paper end
        """);
        source.insert("after ServerPlayer/untrackChunk(ChunkPos)/call send", """
                    // Paper start
                    if(io.papermc.paper.event.packet.PlayerChunkUnloadEvent.getHandlerList().getRegisteredListeners().length > 0){
                        new io.papermc.paper.event.packet.PlayerChunkUnloadEvent(this.getBukkitEntity().getWorld().getChunkAt(chunkPos.longKey), this.getBukkitEntity()).callEvent();
                    }
                    // Paper end
        """);
        source.replace("ServerPlayer/drop(ItemStack, boolean, boolean)/call get", """
                            this.awardStat(Stats.ITEM_DROPPED.get(itemstack1.getItem()), itemstack1.getCount()); // Paper
        """);
        source.insert("head ServerPlayer/loadGameTypes(CompoundTag)", """
                // Paper start
                if (this.server.getForcedGameType() != null && this.server.getForcedGameType() != ServerPlayer.readPlayerMode(nbt, "playerGameType")) {
                    if (new org.bukkit.event.player.PlayerGameModeChangeEvent(this.getBukkitEntity(), org.bukkit.GameMode.getByValue(this.server.getDefaultGameType().getId()), org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.DEFAULT_GAMEMODE, null).callEvent()) {
                        this.gameMode.setGameModeForPlayer(this.server.getForcedGameType(), GameType.DEFAULT_MODE);
                    } else {
                        this.gameMode.setGameModeForPlayer(ServerPlayer.readPlayerMode(nbt,"playerGameType"), ServerPlayer.readPlayerMode(nbt, "previousPlayerGameType"));
                    }
                    return;
                }
                // Paper end
        """);
        source.replace("head ServerPlayer/isImmobile()/block", "tail ServerPlayer/isImmobile()", """
                return super.isImmobile() || (this.connection != null && this.connection.isDisconnected()); // Paper
        """);
        source.insert("after ServerPlayer/reset()/call stopUsingItem", """
                this.setAirSupply(this.getMaxAirSupply()); // Paper
        """);
    }
}
