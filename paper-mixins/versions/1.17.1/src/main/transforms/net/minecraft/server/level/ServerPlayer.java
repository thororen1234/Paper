package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerPlayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent;
        """);
        source.insert("before access Bukkit", """
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        """);
        source.insert("before ServerPlayer/LOGGER", """
            public final int getViewDistance() { return this.getLevel().getChunkSource().chunkMap.viewDistance - 1; } // Paper - placeholder

        """);
        source.insert("after ServerPlayer/LOGGER", """
            public long lastSave = MinecraftServer.currentTick; // Paper
        """);
        source.insert("before ServerPlayer/server", """
            public net.minecraft.network.Connection networkManager; // Paper
        """);
        source.insert("before ServerPlayer/unary_minus", """
            // Paper start - Chunk priority
            public long lastHighPriorityChecked;
            public void forceCheckHighPriority() {
                lastHighPriorityChecked = -1;
                getLevel().getChunkSource().chunkMap.checkHighPriorityChunks(this);
            }
            public boolean isRealPlayer;
            // Paper end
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
            public boolean didPlayerJoinEvent = false; // Paper
        """);
        source.replace("after ServerPlayer/clientViewDistance", "before ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile)", """
            // CraftBukkit end
            public PlayerNaturallySpawnCreaturesEvent playerNaturallySpawnedEvent; // Paper

            public double lastEntitySpawnRadiusSquared; // Paper - optimise isOutsideRange, this field is in blocks
            public final com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> cachedSingleHashSet; // Paper
            public boolean needsChunkCenterUpdate; // Paper - no-tick view distance // Paper - public
            public org.bukkit.event.player.PlayerQuitEvent.QuitReason quitReason = null; // Paper - there are a lot of changes to do if we change all methods leading to the event

        """);
        source.replace("after ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile)/float_literal", "after ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile)/call fudgeSpawnLocation", """
                //this.c(worldserver); // Paper - don't move to spawn on login, only first join

                this.cachedSingleHashSet = new com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<>(this); // Paper
        """);
        source.insert("after ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile)/call getScoreboardName", """
                this.adventure$displayName = net.kyori.adventure.text.Component.text(this.getScoreboardName()); // Paper
        """);
        source.insert("tail ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile)", """
                this.cachedSingleMobDistanceMap = new com.destroystokyo.paper.util.PooledHashSets.PooledObjectLinkedOpenHashSet<>(this); // Paper
        """);
        source.insert("after ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile)", """
            // Paper start - Chunk priority
            public BlockPos getPointInFront(double inFront) {
                double rads = Math.toRadians(net.minecraft.server.MCUtil.normalizeYaw(this.yRot + 90)); // MC rotates yaw 90 for some odd reason
                final double x = getX() + inFront * Math.cos(rads);
                final double z = getZ() + inFront * Math.sin(rads);
                return new BlockPos(x, getY(), z);
            }

            public ChunkPos getChunkInFront(double inFront) {
                double rads = Math.toRadians(net.minecraft.server.MCUtil.normalizeYaw(this.yRot + 90)); // MC rotates yaw 90 for some odd reason
                final double x = getX() + (inFront * 16) * Math.cos(rads);
                final double z = getZ() + (inFront * 16) * Math.sin(rads);
                return new ChunkPos(Mth.floor(x) >> 4, Mth.floor(z) >> 4);
            }
            // Paper end
        """);
        source.replace("before ServerPlayer/fudgeSpawnLocation(ServerLevel)/if [5/5]", "before ServerPlayer/fudgeSpawnLocation(ServerLevel)/break", """
                            if (world.noCollision(this, this.getBoundingBox(), null, true)) { // Paper - make sure this loads chunks, we default to NOT loading now
        """);
        source.replace("before ServerPlayer/fudgeSpawnLocation(ServerLevel)/while_loop", "before ServerPlayer/fudgeSpawnLocation(ServerLevel)/call setPos", """
                    while (!world.noCollision(this, this.getBoundingBox(), null, true) && this.getY() < (double) (world.getMaxBuildHeight() - 1)) { // Paper - make sure this loads chunks, we default to NOT loading now
        """);
        source.replace("ServerPlayer/addAdditionalSaveData(CompoundTag)/conditional_and", """
                if (persistVehicle && entity1 != null && entity != this && entity.hasExactlyOnePlayerPassenger() && !entity.isRemoved()) { // Paper
        """);
        source.replace("ServerPlayer/spawnIn(Level)/call x", """
                    this.setPosRaw(position.x(), position.y(), position.z()); // Paper - don't register to chunks yet
        """);
        source.replace("before ServerPlayer/tick()/call broadcastChanges", "after ServerPlayer/tick()/call closeContainer", """
                // Paper start - Configurable container update tick rate
                if (--containerUpdateDelay <= 0) {
                    this.containerMenu.broadcastChanges();
                    containerUpdateDelay = level.paperConfig.containerUpdateTickRate;
                }
                // Paper end
                if (!this.level.isClientSide && this.containerMenu != this.inventoryMenu && (isImmobile() || !this.containerMenu.stillValid(this))) { // Paper - auto close while frozen
                    this.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.CANT_USE); // Paper
        """);
        source.replace("before ServerPlayer/doTick()/call isSpectator", "before ServerPlayer/doTick()/call tick", """
                    if (valid && !this.isSpectator() || !this.touchingUnloadedChunk()) { // Paper - don't tick dead players that are not in the world currently (pending respawn)
        """);
        source.insert("after ServerPlayer/doTick()/if [1/15]", """
                    if (valid && isAlive() && connection != null) ((ServerLevel)level).getChunkSource().chunkMap.checkHighPriorityChunks(this); // Paper - Chunk priority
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
        source.replace("before ServerPlayer/die(DamageSource)/call length", "after ServerPlayer/die(DamageSource)/if [6/12]", """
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
        source.replace("after ServerPlayer/hurt(DamageSource, float)/if [3/6]", "after ServerPlayer/hurt(DamageSource, float)/call hurt", """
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
                        if (level.paperConfig.disableEndCredits) this.seenCredits = true; // Paper - Toggle to always disable end credits
        """);
        source.replace("after ServerPlayer/changeDimension(ServerLevel, PlayerTeleportEvent.TeleportCause)/access lastSentFood", "before ServerPlayer/changeDimension(ServerLevel, PlayerTeleportEvent.TeleportCause)/changeEvent", """

                        setShiftKeyDown(false); // Paper - fix MC-10657

                        // CraftBukkit start
        """);
        source.insert("after ServerPlayer/changeDimension(ServerLevel, PlayerTeleportEvent.TeleportCause)/if [7/7]", """
                    // Paper start
                    if (this.isBlocking()) {
                        this.stopUsingItem();
                    }
                    // Paper end
        """);
        source.insert("before ServerPlayer/createEndPlatform(ServerLevel, BlockPos)/i", """
                org.bukkit.craftbukkit.util.BlockStateListPopulator blockList = new org.bukkit.craftbukkit.util.BlockStateListPopulator(world); // Paper
        """);
        source.replace("ServerPlayer/createEndPlatform(ServerLevel, BlockPos)/call set", """
                            blockList.setBlock(blockposition_mutableblockposition.set(centerPos).move(j, k, i), iblockdata, 3); // Paper
        """);
        source.insert("after ServerPlayer/createEndPlatform(ServerLevel, BlockPos)/block [2/4]", """
                // Paper start
                if (new org.bukkit.event.world.PortalCreateEvent((List< org.bukkit.block.BlockState>) (List) blockList.getList(), world.getWorld(), this.getBukkitEntity(), org.bukkit.event.world.PortalCreateEvent.CreateReason.END_PLATFORM).callEvent()) {
                    blockList.updateList();
                }
                // Paper end
        """);
        source.replace("before ServerPlayer/getBedResult(BlockPos, Direction)/call getYRot", "before ServerPlayer/getBedResult(BlockPos, Direction)/call isDay", """
                        this.setRespawnPosition(this.level.dimension(), blockposition, this.getYRot(), false, true, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.BED); // Paper - PlayerSetSpawnEvent
        """);
        source.replace("before ServerPlayer/stopRiding()", "before ServerPlayer/stopRiding()/entity", """
            // Paper start
            @Override public void stopRiding() { stopRiding(false); }
            @Override public void stopRiding(boolean suppressCancellation) {
                // Paper end
        """);
        source.replace("before ServerPlayer/stopRiding()/call stopRiding", "before ServerPlayer/stopRiding()/entity1", """
                super.stopRiding(suppressCancellation); // Paper
        """);
        source.replace("head ServerPlayer/isInvulnerableTo(DamageSource)/block", "tail ServerPlayer/isInvulnerableTo(DamageSource)", """
                return super.isInvulnerableTo(damageSource) || this.isChangingDimension() || this.getAbilities().invulnerable && damageSource == DamageSource.WITHER || !level.paperConfig.allowPlayerCrammingDamage && damageSource == DamageSource.CRAMMING; // Paper - disable player cramming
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
                PlayerGameModeChangeEvent event = this.setGameMode(gameMode, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.UNKNOWN, null);
                return event == null ? false : event.isCancelled();
            }
            public PlayerGameModeChangeEvent setGameMode(GameType gameMode, PlayerGameModeChangeEvent.Cause cause, net.kyori.adventure.text.Component message) {
                PlayerGameModeChangeEvent event = this.gameMode.changeGameModeForPlayer(gameMode, cause, message);
                if (event == null || event.isCancelled()) {
                    // Paper end
                    return null;
        """);
        source.replace("after ServerPlayer/setGameMode(GameType)/call updateEffectVisibility", "tail ServerPlayer/setGameMode(GameType)/block [3/5]", """
                    return event; // Paper
        """);
        source.replace("ServerPlayer/locale", """
            public String locale = null; // CraftBukkit - add, lowercase // Paper - default to null
            public java.util.Locale adventure$locale = java.util.Locale.US; // Paper
        """);
        source.insert("head ServerPlayer/updateOptions(ServerboundClientInformationPacket)", """
                new com.destroystokyo.paper.event.player.PlayerClientOptionsChangeEvent(getBukkitEntity(), packet.language, packet.viewDistance, com.destroystokyo.paper.ClientOption.ChatVisibility.valueOf(packet.getChatVisibility().name()), packet.getChatColors(), new com.destroystokyo.paper.PaperSkinParts(packet.getModelCustomisation()), packet.getMainHand() == HumanoidArm.LEFT ? MainHand.LEFT : MainHand.RIGHT).callEvent(); // Paper - settings event
        """);
        source.replace("ServerPlayer/updateOptions(ServerboundClientInformationPacket)/call equals", """
                if (this.locale == null || !this.locale.equals(packet.language)) { // Paper - check for null
        """);
        source.insert("tail ServerPlayer/updateOptions(ServerboundClientInformationPacket)/block [3/3]", """
                    new com.destroystokyo.paper.event.player.PlayerLocaleChangeEvent(this.getBukkitEntity(), this.locale, packet.language).callEvent(); // Paper
        """);
        source.insert("before ServerPlayer/updateOptions(ServerboundClientInformationPacket)/access viewDistance", """
                // Paper start
                this.adventure$locale = net.kyori.adventure.translation.Translator.parseLocale(this.locale);
                this.connection.connection.channel.attr(PaperAdventure.LOCALE_ATTRIBUTE).set(this.adventure$locale);
                // Paper end
        """);
        source.insert("head ServerPlayer/setCamera(Entity)", """
                // Paper start - Add PlayerStartSpectatingEntityEvent and PlayerStopSpectatingEntity Event and improve implementation
        """);
        source.replace("before ServerPlayer/setCamera(Entity)/equal_to", "after ServerPlayer/setCamera(Entity)/call b", """
                if (entity == null) {
                    entity = this;
        """);
        source.insert("tail ServerPlayer/setCamera(Entity)", """
                if (entity1 == entity) return; // new spec target is the current spec target

                if (entity == this) {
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
                // Validate
                if (entity != this) {
                    if (entity.isRemoved() || !entity.valid || entity.level == null) {
                        MinecraftServer.LOGGER.info("Blocking player " + this + " from spectating invalid entity " + entity);
                        return;
                    }
                    if (this.isImmobile()) {
                        // use debug: clients might maliciously spam this
                        MinecraftServer.LOGGER.debug("Blocking frozen player " + this + " from spectating entity " + entity);
                        return;
                    }
                }

                this.camera = entity; // only set after validating state

                if (entity != this) {
                    // Make sure we're in the right place
                    this.ejectPassengers(); // teleport can fail if we have passengers...
                    this.getBukkitEntity().teleport(new Location(entity.getCommandSenderWorld().getWorld(), entity.getX(), entity.getY(), entity.getZ(), this.getYRot(), this.getXRot()), TeleportCause.SPECTATE); // Correctly handle cross-world entities from api calls by using CB teleport

                    // Make sure we're tracking the entity before sending
                    ChunkMap.TrackedEntity tracker = ((ServerLevel)entity.level).getChunkSource().chunkMap.entityMap.get(entity.getId());
                    if (tracker != null) { // dumb plugins...
                        tracker.updatePlayer(this);
                    }
                } else {
                    this.connection.teleport(this.camera.getX(), this.camera.getY(), this.camera.getZ(), this.getYRot(), this.getXRot(), TeleportCause.SPECTATE); // CraftBukkit
                }
                this.connection.send(new ClientboundSetCameraPacket(entity));
                // Paper end
        """);
        source.insert("before ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean)", """
            @Deprecated // Paper
        """);
        source.insert("head ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean)", """
                // Paper start
                this.setRespawnPosition(dimension, pos, angle, spawnPointSet, sendMessage, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.UNKNOWN);
            }
            public void setRespawnPosition(ResourceKey<Level> dimension, @Nullable BlockPos pos, float angle, boolean spawnPointSet, boolean sendMessage, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause cause) {
                Location spawnLoc = null;
                boolean willNotify = false;
        """);
        source.insert("after ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean)/flag2", """
                    spawnLoc = net.minecraft.server.MCUtil.toLocation(this.getServer().getLevel(dimension), pos);
                    spawnLoc.setYaw(angle);
                    willNotify = sendMessage && !flag2;
                }
                com.destroystokyo.paper.event.player.PlayerSetSpawnEvent event = new com.destroystokyo.paper.event.player.PlayerSetSpawnEvent(this.getBukkitEntity(), cause, spawnLoc, spawnPointSet, willNotify, willNotify ? net.kyori.adventure.text.Component.translatable("block.minecraft.set_spawn") : null);
                if (!event.callEvent()) {
                    return;
                }
                if (event.getLocation() != null) {
                    dimension = event.getLocation().getWorld() != null ? ((CraftWorld) event.getLocation().getWorld()).getHandle().dimension() : dimension;
                    pos = net.minecraft.server.MCUtil.toBlockPosition(event.getLocation());
                    angle = (float) event.getLocation().getYaw();
                    spawnPointSet = event.isForced();
                    // Paper end
        """);
        source.replace("before ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean)/logical_complement", "after ServerPlayer/setRespawnPosition(ResourceKey<Level>, BlockPos, float, boolean, boolean)/string_literal", """
                    if (event.willNotifyPlayer() && event.getNotification() != null) { // Paper
                        this.sendMessage(PaperAdventure.asVanilla(event.getNotification()), Util.NIL_UUID); // Paper
        """);
        source.insert("tail ServerPlayer/trackChunk(ChunkPos, Packet<?>, Packet<?>)", """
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
                    if (new PlayerGameModeChangeEvent(this.getBukkitEntity(), GameMode.getByValue(this.server.getDefaultGameType().getId()), org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.DEFAULT_GAMEMODE, null).callEvent()) {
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
