package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerPlayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerPlayer/use Player", """
        public class ServerPlayer extends Player implements ca.spottedleaf.moonrise.patches.chunk_system.player.ChunkSystemServerPlayer { // Paper - rewrite chunk system
        """);
        source.insert("before ServerPlayer/NEUTRAL_MOB_DEATH_NOTIFICATION_RADII_XZ", """
            public long lastSave = MinecraftServer.currentTick; // Paper - Incremental chunk and player saving
        """);
        source.replace("ServerPlayer/language", """
            public String language = null; // Paper - default to null
            public java.util.Locale adventure$locale = java.util.Locale.US; // Paper
        """);
        if (source.version().equals("26.4.1")) {
            source.insert("before ServerPlayer/anonymous/sendInitialData(AbstractContainerMenu, List<ItemStack>, ItemStack, int[])", """
                    // Paper start - Cache large components separately, so that small ones don't evict them
                    private static final Set<net.minecraft.core.component.DataComponentType<?>> LARGE_COMPONENTS = Set.of(
                        DataComponents.CONTAINER, DataComponents.BUNDLE_CONTENTS, DataComponents.CHARGED_PROJECTILES,
                        DataComponents.WRITABLE_BOOK_CONTENT, DataComponents.WRITTEN_BOOK_CONTENT,
                        DataComponents.BLOCK_ENTITY_DATA, DataComponents.ENTITY_DATA, DataComponents.CUSTOM_DATA
                    );
                    private final LoadingCache<TypedDataComponent<?>, Integer> largeCache = CacheBuilder.newBuilder().maximumSize(256L).build(CacheLoader.from(this.cache::getUnchecked));

                    private Integer hash(final TypedDataComponent<?> component) {
                        return (LARGE_COMPONENTS.contains(component.type()) ? this.largeCache : this.cache).getUnchecked(component);
                    }
                    // Paper end - Cache large components separately, so that small ones don't evict them

            """);
        }
        source.insert("before ServerPlayer/anonymous/sendSlotChange(AbstractContainerMenu, int, ItemStack)", """
                // Paper start - Sync offhand slot in menus
                @Override
                public void sendOffHandSlotChange() {
                    this.sendSlotChange(ServerPlayer.this.inventoryMenu, net.minecraft.world.inventory.InventoryMenu.SHIELD_SLOT, ServerPlayer.this.inventoryMenu.getSlot(net.minecraft.world.inventory.InventoryMenu.SHIELD_SLOT).getItem().copy());
                }
                // Paper end - Sync offhand slot in menus

        """);
        if (source.version().equals("26.4.1")) {
            source.replace("ServerPlayer/anonymous/createSlot()/member_reference", """
                        return new RemoteSlot.Synchronized(this::hash); // Paper - Cache large components separately, so that small ones don't evict them
            """);
        }
        source.insert("before ServerPlayer/anonymous/dataChanged(AbstractContainerMenu, int, int)", """
                // Paper start - Add PlayerInventorySlotChangeEvent
                @Override
                public void slotChanged(AbstractContainerMenu containerToSend, int dataSlotIndex, ItemStack oldStack, ItemStack stack) {
                    // See slotChanged above
                    Slot slot = containerToSend.getSlot(dataSlotIndex);
                    if (!(slot instanceof ResultSlot)) {
                        if (slot.container == ServerPlayer.this.getInventory()) {
                            if (io.papermc.paper.event.player.PlayerInventorySlotChangeEvent.getHandlerList().getRegisteredListeners().length == 0) {
                                CriteriaTriggers.INVENTORY_CHANGED.trigger(ServerPlayer.this, ServerPlayer.this.getInventory(), stack);
                                return;
                            }
                            io.papermc.paper.event.player.PlayerInventorySlotChangeEvent event = new io.papermc.paper.event.player.PlayerInventorySlotChangeEvent(
                                ServerPlayer.this.getBukkitEntity(),
                                dataSlotIndex,
                                org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(oldStack),
                                org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(stack)
                            );
                            event.callEvent();
                            if (event.shouldTriggerAdvancements()) {
                                CriteriaTriggers.INVENTORY_CHANGED.trigger(ServerPlayer.this, ServerPlayer.this.getInventory(), stack);
                            }
                        }
                    }
                }
                // Paper end - Add PlayerInventorySlotChangeEvent

        """);
        source.insert("after ServerPlayer/anonymous/sendSystemMessage(Component)", """

                // CraftBukkit start
                @Override
                public org.bukkit.command.CommandSender getBukkitSender(CommandSourceStack wrapper) {
                    return ServerPlayer.this.getBukkitEntity();
                }
                // CraftBukkit end
        """);
        source.insert("after ServerPlayer/wonGame", """
            private int containerUpdateDelay; // Paper - Configurable container update tick rate
            public long loginTime; // Paper - Replace OfflinePlayer#getLastPlayed
            public int patrolSpawnDelay; // Paper - Pillager patrol spawn settings and per player options
            // Paper start - cancellable death event
            public boolean queueHealthUpdatePacket;
            public net.minecraft.network.protocol.game.@Nullable ClientboundSetHealthPacket queuedHealthUpdatePacket;
            // Paper end - cancellable death event
            // Paper start - Optional per player mob spawns
            public static final int MOBCATEGORY_TOTAL_ENUMS = net.minecraft.world.entity.MobCategory.values().length;
            public final int[] mobCounts = new int[MOBCATEGORY_TOTAL_ENUMS];
            // Paper end - Optional per player mob spawns
            public final int[] mobBackoffCounts = new int[MOBCATEGORY_TOTAL_ENUMS]; // Paper - per player mob count backoff
            // CraftBukkit start
            public @Nullable String lastKnownName; // Better rename detection
            public String displayName;
            public net.kyori.adventure.text.Component adventure$displayName; // Paper
            public @Nullable Component listName;
            public int listOrder = 0;
            public org.bukkit.Location compassTarget;
            public int newExp = 0;
            public int newLevel = 0;
            public int newTotalExp = 0;
            public boolean keepLevel = false;
            public double maxHealthCache;
            public boolean joining = true;
            public boolean sentListPacket = false;
            public boolean suppressTrackerForLogin = false; // Paper - Fire PlayerJoinEvent when Player is actually ready
            // CraftBukkit end
            public boolean isRealPlayer; // Paper
            public com.destroystokyo.paper.event.entity.@Nullable PlayerNaturallySpawnCreaturesEvent playerNaturallySpawnedEvent; // Paper - PlayerNaturallySpawnCreaturesEvent
            public org.bukkit.event.player.PlayerQuitEvent.@Nullable QuitReason quitReason = null; // Paper - Add API for quit reason; there are a lot of changes to do if we change all methods leading to the event

            // Paper start - rewrite chunk system
            private ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader.PlayerChunkLoaderData chunkLoader;
            private final ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader.ViewDistanceHolder viewDistanceHolder = new ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader.ViewDistanceHolder();

            @Override
            public final boolean moonrise$isRealPlayer() {
                return this.isRealPlayer;
            }

            @Override
            public final void moonrise$setRealPlayer(final boolean real) {
                this.isRealPlayer = real;
            }

            @Override
            public final ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader.PlayerChunkLoaderData moonrise$getChunkLoader() {
                return this.chunkLoader;
            }

            @Override
            public final void moonrise$setChunkLoader(final ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader.PlayerChunkLoaderData loader) {
                this.chunkLoader = loader;
            }

            @Override
            public final ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader.ViewDistanceHolder moonrise$getViewDistanceHolder() {
                return this.viewDistanceHolder;
            }
            // Paper end - rewrite chunk system
        """);
        source.replace("ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile, ClientInformation)/call updateOptions", """
                this.updateOptionsNoEvents(clientInformation); // Paper - don't call options events on login
        """);
        source.insert("after ServerPlayer/<init>(MinecraftServer, ServerLevel, GameProfile, ClientInformation)/access object", """
                // CraftBukkit start
                this.displayName = this.getScoreboardName();
                this.adventure$displayName = net.kyori.adventure.text.Component.text(this.getScoreboardName()); // Paper
                this.bukkitPickUpLoot = true;
                this.maxHealthCache = this.getMaxHealth();
                // CraftBukkit end
        """);
        source.replace("ServerPlayer/adjustSpawnLocation(ServerLevel, BlockPos)/call managedBlock", """
                level.getChunkSource().mainThreadProcessor.managedBlock(future::isDone); // Paper - rewrite chunk system
        """);
        source.insert("before ServerPlayer/readAdditionalSaveData(ValueInput)/call isSleeping", "        this.getBukkitEntity().readExtraData(input); // CraftBukkit\n");
        source.replace("ServerPlayer/readAdditionalSaveData(ValueInput)/call setGameModeForPlayer", """
                this.loadGameTypes(input); // Paper - Expand PlayerGameModeChangeEvent
        """);
        source.insert("before ServerPlayer/addAdditionalSaveData(ValueOutput)", """
            // Paper start - Expand PlayerGameModeChangeEvent
            private void loadGameTypes(ValueInput input) {
                if (this.server.getForcedGameType() != null && this.server.getForcedGameType() != readPlayerMode(input, "playerGameType")) {
                    if (new org.bukkit.event.player.PlayerGameModeChangeEvent(this.getBukkitEntity(), org.bukkit.GameMode.getByValue(this.server.getDefaultGameType().getId()), org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.DEFAULT_GAMEMODE, null).callEvent()) {
                        this.gameMode.setGameModeForPlayer(this.server.getForcedGameType(), GameType.DEFAULT_MODE);
                    } else {
                        this.gameMode.setGameModeForPlayer(readPlayerMode(input, "playerGameType"), readPlayerMode(input, "previousPlayerGameType"));
                    }
                    return;
                }
                this.gameMode
                    .setGameModeForPlayer(this.calculateGameModeForNewPlayer(readPlayerMode(input, "playerGameType")), readPlayerMode(input, "previousPlayerGameType"));
            }
            // Paper end - Expand PlayerGameModeChangeEvent

        """);
        source.insert("tail ServerPlayer/addAdditionalSaveData(ValueOutput)", "        this.getBukkitEntity().setExtraData(output); // CraftBukkit\n");
        source.replace("ServerPlayer/saveParentVehicle(ValueOutput)/call hasExactlyOnePlayerPassenger", """
                // CraftBukkit start - handle non-persistent vehicles
                boolean persistVehicle = true;
                if (vehicle != null) {
                    for (Entity topVehicle = vehicle; topVehicle != null; topVehicle = topVehicle.getVehicle()) {
                        if (!topVehicle.persist) {
                            persistVehicle = false;
                            break;
                        }
                    }
                }
                if (persistVehicle && vehicle != null && rootVehicle != this && rootVehicle.hasExactlyOnePlayerPassenger() && !rootVehicle.isRemoved()) { // Paper - Ensure valid vehicle status
                    // CraftBukkit end
        """);
        source.replace("ServerPlayer/loadAndSpawnParentVehicle(ValueInput)/call addWithUUID", """
                        rootTag.get().childOrEmpty("Entity"), serverLevel, EntitySpawnReason.LOAD, e -> !serverLevel.addWithUUID(e, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.MOUNT) ? null : e // Paper - Entity#getEntitySpawnReason
        """);
        source.replace("ServerPlayer/loadAndSpawnParentVehicle(ValueInput)/call discard [1/2]", """
                            vehicle.discard(null); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("ServerPlayer/loadAndSpawnParentVehicle(ValueInput)/call discard [2/2]", """
                                entity.discard(null); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before ServerPlayer/saveEnderPearls(ValueOutput)/call isRemoved", """
                        if (enderPearl.level().paperConfig().misc.legacyEnderPearlBehavior) continue; // Paper - Allow using old ender pearl behavior
        """);
        source.insert("before ServerPlayer/tick()/call tickClientLoadTimeout", """
                // CraftBukkit start
                if (this.joining) {
                    this.joining = false;
                }
                // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.replace("before ServerPlayer/tick()/call broadcastChanges", "after ServerPlayer/tick()/call closeContainer", """
                    // Paper start - Configurable container update tick rate
                    if (--this.containerUpdateDelay <= 0) {
                        this.containerMenu.broadcastChanges();
                        // Broadcast equipment and crafting slots when the player is in a container, fixes MC-297508
                        if (this.containerMenu != this.inventoryMenu) {
                            this.inventoryMenu.broadcastNonContainerSlotChanges();
                        }
                        this.containerUpdateDelay = this.level().paperConfig().tickRates.containerUpdate;
                    }
                    // Paper end - Configurable container update tick rate
                    if (this.containerMenu != this.inventoryMenu && (this.isImmobile() || !this.containerMenu.stillValid(this))) { // Paper - Prevent opening inventories when frozen
                        this.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.CANT_USE); // Paper - Inventory close reason
            """);
        } else {
            source.replace("before ServerPlayer/tick()/call broadcastChanges", "after ServerPlayer/tick()/call closeContainer", """
                    // Paper start - Configurable container update tick rate
                    if (--this.containerUpdateDelay <= 0) {
                        this.containerMenu.broadcastChanges();
                        // Broadcast equipment and crafting slots when the player is in a container, fixes MC-297508
                        if (this.containerMenu != this.inventoryMenu) {
                            this.inventoryMenu.broadcastNonContainerSlotChanges();
                        }
                        this.containerUpdateDelay = this.level().paperConfig().tickRates.containerUpdate;
                    }
                    // Paper end - Configurable container update tick rate
                    if (this.containerMenu != this.inventoryMenu && (this.isImmobile() || !this.containerMenu.stillValidWithApi(this))) { // Paper - Prevent opening inventories when frozen; InventoryViewBuilder#validator
                        this.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.CANT_USE); // Paper - Inventory close reason
            """);
        }
        source.replace("ServerPlayer/doTick()/call isSpectator", """
                    if (this.valid && (!this.isSpectator() || !this.touchingUnloadedChunk())) { // Paper - don't tick dead players that are not in the world currently (pending respawn)
        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerPlayer/doTick()/call closeContainer", """
                                this.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.CANT_USE); // Paper - Inventory close reason
            """);
        } else {
            source.replace("before ServerPlayer/doTick()/call stillValid", "after ServerPlayer/doTick()/call closeContainer", """
                            if (!this.containerMenu.stillValidWithApi(this)) { // Paper - InventoryViewBuilder#validator
                                this.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.CANT_USE); // Paper - Inventory close reason
            """);
        }
        source.insert("after ServerPlayer/doTick()/if [5/15]", """
                    // Paper start - Rework map holder tracking - spectators touching unloaded chunks are not ticked, still keep their map holders up to date
                    } else if (this.valid) {
                        this.tickInventoryMapsWithoutInventoryTick();
                    // Paper end - Rework map holder tracking
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("ServerPlayer/doTick()/for_loop", """
                        this.sendMapUpdates(); // Paper - Rework map holder tracking - send each held map's updates once, instead of once per copy in the inventory
            """);
        }
        source.replace("ServerPlayer/doTick()/new ClientboundSetHealthPacket", """
                        this.connection.send(new ClientboundSetHealthPacket(this.getBukkitEntity().getScaledHealth(), this.foodData.getFoodLevel(), this.foodData.getSaturationLevel())); // CraftBukkit
        """);
        source.insert("before ServerPlayer/doTick()/not_equal_to [9/10]", """
                    // CraftBukkit start - Force max health updates
                    if (this.maxHealthCache != this.getMaxHealth()) {
                        this.getBukkitEntity().updateScaledHealth();
                    }
                    // CraftBukkit end

        """);
        source.insert("before ServerPlayer/doTick()/t", """
                    // CraftBukkit start - initialize oldLevel, fire PlayerLevelChangeEvent, and tick client-sided world border
                    if (this.oldLevel == -1) {
                        this.oldLevel = this.experienceLevel;
                    }

                    if (this.oldLevel != this.experienceLevel) {
                        org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerLevelChangeEvent(this.getBukkitEntity(), this.oldLevel, this.experienceLevel);
                        this.oldLevel = this.experienceLevel;
                    }

                    if (this.getBukkitEntity().hasClientWorldBorder()) {
                        ((org.bukkit.craftbukkit.CraftWorldBorder) this.getBukkitEntity().getWorldBorder()).getHandle().tick();
                    }
                    // CraftBukkit end
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("before ServerPlayer/synchronizeSpecialItemUpdates(ItemStack)", "after ServerPlayer/synchronizeSpecialItemUpdates(ItemStack)/call getUpdatePacket", """
                // Paper start - Rework map holder tracking
                // Sends updates for every map the player holds, both carried and viewed in item frames, at the rates decided by each holder
                private void sendMapUpdates() {
                    this.mapUpdateTick++;
                    if (this.subscribedMaps.isEmpty()) {
                        return;
                    }
                    // Copied, plugin renderers may change which maps the player holds
                    for (final MapItemSavedData data : this.subscribedMaps.toArray(new MapItemSavedData[0])) {
                        final Packet<?> packet = data.getUpdatePacket(data.id, this);
            """);
            source.insert("after ServerPlayer/synchronizeSpecialItemUpdates(ItemStack)", "    // Paper end - Rework map holder tracking\n");
        }
        source.replace("ServerPlayer/tickRegeneration()/call heal", """
                            this.heal(1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.REGEN); // CraftBukkit - added regain reason of "REGEN" for filtering purposes.
        """);
        source.insert("before ServerPlayer/handleShoulderEntities()/call removeEntitiesOnShoulder", """
                    if (!this.level().paperConfig().entities.behavior.parrotsAreUnaffectedByPlayerMovement) // Paper - Add option to make parrots stay
        """);
        source.replace("ServerPlayer/removeEntitiesOnShoulder()/call getShoulderEntityLeft", """
                    // CraftBukkit start
                    if (this.respawnEntityOnShoulder(this.getShoulderEntityLeft())) {
                        this.setShoulderEntityLeft(new CompoundTag());
                    }
                    if (this.respawnEntityOnShoulder(this.getShoulderEntityRight())) {
                        this.setShoulderEntityRight(new CompoundTag());
                    }
                    // CraftBukkit end
                }
            }

            // Paper start - release entity api
            public Entity releaseLeftShoulderEntity() {
                Entity entity = this.respawnEntityOnShoulder0(this.getShoulderEntityLeft());
                if (entity != null) {
        """);
        source.replace("ServerPlayer/removeEntitiesOnShoulder()/call getShoulderEntityRight", """
                }
                return entity;
            }

            public Entity releaseRightShoulderEntity() {
                Entity entity = this.respawnEntityOnShoulder0(this.getShoulderEntityRight());
                if (entity != null) {
        """);
        source.insert("after ServerPlayer/removeEntitiesOnShoulder()/if", "        return entity;\n");
        source.insert("after ServerPlayer/removeEntitiesOnShoulder()", "    // Paper end - release entity api\n");
        source.replace("ServerPlayer/respawnEntityOnShoulder(CompoundTag)/tag", """
            private boolean respawnEntityOnShoulder(final CompoundTag tag) { // CraftBukkit - void -> boolean
            // Paper start - release entity api - return entity - overload
                return this.respawnEntityOnShoulder0(tag) != null;
            }
            @Nullable
            private Entity respawnEntityOnShoulder0(final CompoundTag tag) { // CraftBukkit void->boolean
            // Paper end - release entity api - return entity - overload
        """);
        source.replace("ServerPlayer/respawnEntityOnShoulder(CompoundTag)/use EntityType", "                return EntityType.create( // Paper - release entity api\n");
        source.replace("ServerPlayer/respawnEntityOnShoulder(CompoundTag)/entity", "                    .map(entity -> { // Paper - release entity api\n");
        source.replace("before ServerPlayer/respawnEntityOnShoulder(CompoundTag)/call addWithUUID", "after ServerPlayer/respawnEntityOnShoulder(CompoundTag)/call ifPresent", """
                                return serverLevel.addWithUUID(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SHOULDER_ENTITY) ? entity : null; // Paper - spawn reason
                            }).orElse(null); // Paper - release entity api - return entity
        """);
        source.insert("tail ServerPlayer/respawnEntityOnShoulder(CompoundTag)", "        return null; // Paper - return null\n");
        source.replace("ServerPlayer/updateScoreForCriteria(ObjectiveCriteria, int)/call set", """
                this.level().getCraftServer().getScoreboardManager().forAllObjectives(criteria, this, score -> score.set(value)); // CraftBukkit - Use our scores instead
        """);
        source.replace("before ServerPlayer/die(DamageSource)", "after ServerPlayer/die(DamageSource)/call getDeathMessage", """
            // Paper start - PlayerDeathEvent#getItemsToKeep
            private static boolean shouldKeepDeathEventItem(
                final org.bukkit.event.entity.PlayerDeathEvent event,
                final ItemStack item
            ) {
                final List<org.bukkit.inventory.ItemStack> itemsToKeep = event.getItemsToKeep();
                if (EnchantmentHelper.has(item, net.minecraft.world.item.enchantment.EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP) || itemsToKeep.isEmpty() || item.isEmpty()) {
                    return false;
                }

                final org.bukkit.inventory.ItemStack bukkitStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(item);
                final java.util.Iterator<org.bukkit.inventory.ItemStack> iterator = itemsToKeep.iterator();
                while (iterator.hasNext()) {
                    final org.bukkit.inventory.ItemStack itemStack = iterator.next();
                    if (bukkitStack.equals(itemStack)) {
                        iterator.remove();
                        return true;
                    }
                }

                return false;
            }
            // Paper end - PlayerDeathEvent#getItemsToKeep

            // Paper start - Expand PlayerDeathEvent API
            private void sendClientboundPlayerCombatKillPacket(boolean displayMessage, Component deathMessage) {
                if (displayMessage && deathMessage != CommonComponents.EMPTY) {
                    // Paper - moved from below die(DamageSource) method
        """);
        source.insert("before ServerPlayer/die(DamageSource)/call getTeam", """
                } else {
                    this.connection.send(new ClientboundPlayerCombatKillPacket(this.getId(), CommonComponents.EMPTY));
                }
            }
            // Paper end - Expand PlayerDeathEvent API
            @Override
            public void die(final DamageSource source) {
                // this.gameEvent(GameEvent.ENTITY_DIE); // Paper - move below event cancellation check
                boolean showDeathMessage = this.level().getGameRules().get(GameRules.SHOW_DEATH_MESSAGES);
                // CraftBukkit start - fire PlayerDeathEvent
                if (this.isRemoved()) {
                    return;
                }
                List<DefaultDrop> loot = new java.util.ArrayList<>(this.getInventory().getContainerSize()); // Paper - Restore vanilla drops behavior
                boolean keepInventory = this.level().getGameRules().get(GameRules.KEEP_INVENTORY) || this.isSpectator();
                if (!keepInventory) {
                    for (ItemStack item : this.getInventory().getContents()) {
                        if (!item.isEmpty() && !EnchantmentHelper.has(item, net.minecraft.world.item.enchantment.EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
                            loot.add(new DefaultDrop(item, stack -> this.drop(stack, false, net.minecraft.util.Prediction.PREDICTED, true, false, null))); // Paper - Restore vanilla drops behavior; drop function taken from Inventory#dropAll (don't fire drop event)
                        }
                    }
                }
                if (!this.isSpectator() && this.shouldDropLoot(this.level())) { // Paper - fix player loottables running when mob loot gamerule is false
                    // SPIGOT-5071: manually add player loot tables (SPIGOT-5195 - ignores keepInventory rule)
                    this.deathDropItems = new java.util.ArrayList<>();
                    this.dropFromLootTable(this.level(), source, this.lastHurtByPlayerMemoryTime > 0);
                    // Paper - Restore vanilla drops behaviour; custom death loot is a noop on server player, remove.
                    loot.addAll(this.deathDropItems);
                    this.deathDropItems = null;
                } // Paper - fix player loottables running when mob loot gamerule is false

                Component defaultMessage = this.getCombatTracker().getDeathMessage();

                this.keepLevel = keepInventory; // SPIGOT-2222: pre-set keepLevel
                org.bukkit.event.entity.PlayerDeathEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerDeathEvent(this, source, loot, io.papermc.paper.adventure.PaperAdventure.asAdventure(defaultMessage), showDeathMessage, keepInventory); // Paper - Adventure; Expand PlayerDeathEvent API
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

                // SPIGOT-943 - only call if they have an inventory open
                if (this.containerMenu != this.inventoryMenu) {
                    this.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.DEATH); // Paper - Inventory close reason
                }

                net.kyori.adventure.text.Component apiDeathMessage = event.deathMessage() != null ? event.deathMessage() : net.kyori.adventure.text.Component.empty(); // Paper - Adventure
                Component deathScreenMessage = io.papermc.paper.adventure.PaperAdventure.asVanilla(event.deathScreenMessageOverride() != null ? event.deathScreenMessageOverride() : apiDeathMessage); // Paper - Expand PlayerDeathEvent API

                if (apiDeathMessage != null && apiDeathMessage != net.kyori.adventure.text.Component.empty() && event.getShowDeathMessages()) { // Paper - Adventure; Expand PlayerDeathEvent API
                    Component deathMessage = io.papermc.paper.adventure.PaperAdventure.asVanilla(apiDeathMessage); // Paper - Adventure

                    // Paper - moved up to sendClientboundPlayerCombatKillPacket()
                    this.sendClientboundPlayerCombatKillPacket(event.getShowDeathMessages(), deathScreenMessage); // Paper - Expand PlayerDeathEvent
        """);
        source.replace("ServerPlayer/die(DamageSource)/access EMPTY", """
                    this.sendClientboundPlayerCombatKillPacket(event.getShowDeathMessages(), deathScreenMessage); // Paper - Expand PlayerDeathEvent
        """);
        source.replace("before ServerPlayer/die(DamageSource)/call isSpectator", "after ServerPlayer/die(DamageSource)/call dropAllDeathLoot", """
                // SPIGOT-5478 must be called manually now
                if (event.shouldDropExperience()) this.dropExperience(this.level(), source.getEntity()); // Paper - tie to event
                // we clean the player's inventory after the EntityDeathEvent is called so plugins can get the exact state of the inventory.
                if (!event.getKeepInventory()) {
                    // Paper start - PlayerDeathEvent#getItemsToKeep
                    for (int i = 0; i < this.getInventory().getNonEquipmentItems().size(); i++) {
                        if (!shouldKeepDeathEventItem(event, this.getInventory().getNonEquipmentItems().get(i))) {
                            this.getInventory().getNonEquipmentItems().set(i, net.minecraft.world.item.ItemStack.EMPTY);
                        }
                    }
                    for (final EquipmentSlot value : EquipmentSlot.VALUES) {
                        if (this.getInventory().equipment.has(value) && !shouldKeepDeathEventItem(event, this.getInventory().equipment.get(value))) {
                            this.getInventory().equipment.set(value, net.minecraft.world.item.ItemStack.EMPTY);
                        }
                    }

                    // remainder of items left in toKeep - plugin added stuff on death that wasn't in the initial loot?
                    if (!event.getItemsToKeep().isEmpty()) {
                        for (org.bukkit.inventory.ItemStack itemStack : event.getItemsToKeep()) {
                            event.getEntity().getInventory().addItem(itemStack);
                        }
                    }
                    // Paper end - PlayerDeathEvent#getItemsToKeep
        """);
        source.replace("ServerPlayer/die(DamageSource)/call getScoreboard", """
                this.setCamera(this); // Remove spectated target
                // CraftBukkit end

                this.level().getCraftServer().getScoreboardManager().forAllObjectives(ObjectiveCriteria.DEATH_COUNT, this, ScoreAccess::increment); // CraftBukkit - Get our scores instead
        """);
        source.replace("ServerPlayer/awardKillScore(Entity, DamageSource)/access KILL_COUNT_ALL", """
                    this.level().getCraftServer().getScoreboardManager().forAllObjectives(ObjectiveCriteria.KILL_COUNT_ALL, this, ScoreAccess::increment); // CraftBukkit - Get our scores instead
        """);
        source.replace("ServerPlayer/awardKillScore(Entity, DamageSource)/access KILL_COUNT_PLAYERS", """
                        this.level().getCraftServer().getScoreboardManager().forAllObjectives(ObjectiveCriteria.KILL_COUNT_PLAYERS, this, ScoreAccess::increment); // CraftBukkit - Get our scores instead
        """);
        source.replace("ServerPlayer/handleTeamKill(ScoreHolder, ScoreHolder, Map<TeamColor, ObjectiveCriteria>)/call getPlayersTeam", """
                PlayerTeam ownTeam = this.getBukkitEntity().getScoreboard().getHandle().getPlayersTeam(target.getScoreboardName()); // CraftBukkit
        """);
        source.replace("ServerPlayer/handleTeamKill(ScoreHolder, ScoreHolder, Map<TeamColor, ObjectiveCriteria>)/call forAllObjectives", """
                        this.level().getCraftServer().getScoreboardManager().forAllObjectives(criteria, source, ScoreAccess::increment); // CraftBukkit - Get our scores instead
        """);
        source.replace("ServerPlayer/hurtServer(ServerLevel, DamageSource, float)/return [2/2]", """
                if (!( // Paper - split the if statement. If below statement is false, hurtServer would not have been evaluated. Return false.
                    !(entity instanceof Player player && !this.canHarmPlayer(player))
                        && !(entity instanceof AbstractArrow arrow && arrow.getOwner() instanceof Player owner && !this.canHarmPlayer(owner))
                )) return false; // Paper - split the if statement. If below statement is false, hurtServer would not have been evaluated. Return false.
                // Paper start - cancellable death events
                this.queueHealthUpdatePacket = true;
                boolean damaged = super.hurtServer(level, source, damage);
                this.queueHealthUpdatePacket = false;
                if (this.queuedHealthUpdatePacket != null) {
                    this.connection.send(this.queuedHealthUpdatePacket);
                    this.queuedHealthUpdatePacket = null;
                }
                return damaged;
                // Paper end - cancellable death events
        """);
        source.replace("before ServerPlayer/findRespawnPositionAndUseSpawnBlock(boolean, TeleportTransition.PostTeleportTransition)", "after ServerPlayer/findRespawnPositionAndUseSpawnBlock(boolean, TeleportTransition.PostTeleportTransition)/consumeSpawnBlock", """
            // Paper start
            public record RespawnResult(TeleportTransition transition, boolean isBedSpawn, boolean isAnchorSpawn) {
            }

            public @Nullable TeleportTransition findRespawnPositionAndUseSpawnBlock(
                final boolean consumeSpawnBlock, final TeleportTransition.PostTeleportTransition postTeleportTransition,
                final org.bukkit.event.player.PlayerRespawnEvent.RespawnReason respawnReason
            ) {
                RespawnResult result = this.findRespawnPositionAndUseSpawnBlock0(consumeSpawnBlock, postTeleportTransition, respawnReason);
                return result == null ? null : result.transition();
            }

            public @Nullable RespawnResult findRespawnPositionAndUseSpawnBlock0(
                final boolean consumeSpawnBlock, final TeleportTransition.PostTeleportTransition postTeleportTransition,
                final org.bukkit.event.player.PlayerRespawnEvent.RespawnReason respawnReason
        """);
        source.insert("before ServerPlayer/findRespawnPositionAndUseSpawnBlock(boolean, TeleportTransition.PostTeleportTransition)/call getRespawnConfig", """
                TeleportTransition teleportTransition;
                boolean isBedSpawn = false;
                boolean isAnchorSpawn = false;
                Runnable consumeAnchorCharge = null;
                // Paper end
        """);
        source.replace("ServerPlayer/findRespawnPositionAndUseSpawnBlock(boolean, TeleportTransition.PostTeleportTransition)/use TeleportTransition [3/5]", """
                        // CraftBukkit start
                        isBedSpawn = respawnPosAngle.isBedSpawn();
                        isAnchorSpawn = respawnPosAngle.isAnchorSpawn();
                        consumeAnchorCharge = respawnPosAngle.consumeAnchorCharge();
                        teleportTransition = new TeleportTransition(
        """);
        source.insert("after ServerPlayer/findRespawnPositionAndUseSpawnBlock(boolean, TeleportTransition.PostTeleportTransition)/new TeleportTransition", """
                        // CraftBukkit end
        """);
        source.replace("ServerPlayer/findRespawnPositionAndUseSpawnBlock(boolean, TeleportTransition.PostTeleportTransition)/call missingRespawnBlock", """
                        teleportTransition = TeleportTransition.missingRespawnBlock(this, postTeleportTransition); // CraftBukkit
        """);
        source.replace("ServerPlayer/findRespawnPositionAndUseSpawnBlock(boolean, TeleportTransition.PostTeleportTransition)/call createDefault", """
                    // CraftBukkit start
                    teleportTransition = TeleportTransition.createDefault(this, postTeleportTransition);
        """);
        source.insert("tail ServerPlayer/findRespawnPositionAndUseSpawnBlock(boolean, TeleportTransition.PostTeleportTransition)", """

                org.bukkit.entity.Player respawnPlayer = this.getBukkitEntity();
                org.bukkit.Location location = org.bukkit.craftbukkit.util.CraftLocation.toBukkit(
                    teleportTransition.position(),
                    teleportTransition.newLevel(),
                    teleportTransition.yRot(),
                    teleportTransition.xRot()
                );

                // Paper start - respawn flags
                org.bukkit.event.player.PlayerRespawnEvent respawnEvent = new org.bukkit.event.player.PlayerRespawnEvent(
                    respawnPlayer,
                    location,
                    isBedSpawn,
                    isAnchorSpawn,
                    teleportTransition.missingRespawnBlock(),
                    respawnReason
                );
                // Paper end - respawn flags
                this.level().getCraftServer().getPluginManager().callEvent(respawnEvent);
                // Spigot start
                if (this.connection.isDisconnected()) {
                    return null;
                }
                // Spigot end

                // Paper start - consume anchor charge if location hasn't changed
                if (location.equals(respawnEvent.getRespawnLocation()) && consumeAnchorCharge != null) {
                    consumeAnchorCharge.run();
                }
                // Paper end - consume anchor charge if location hasn't changed
                location = respawnEvent.getRespawnLocation();

                return new RespawnResult(
                    teleportTransition.withChangedLocation(location),
                    isBedSpawn,
                    isAnchorSpawn
                );
                // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerPlayer/sendPostEffects()/call send", """
                    this.connection.send(new ClientboundPostEffectsPacket(List.copyOf(this.postEffects))); // Paper - Prevent CME race conditions
                }

                // Paper start - Post effects API
                public boolean setPostEffects(final Collection<Identifier> postEffects) {
                    if (com.google.common.collect.Iterables.elementsEqual(this.postEffects, postEffects)) {
                        return false;
                    }

                    this.postEffects.clear();
                    this.postEffects.addAll(postEffects);
                    this.postEffectsDirty = true;
                    return true;
            """);
            source.insert("after ServerPlayer/sendPostEffects()", "    // Paper end - Post effects API\n");
        } else {
            source.insert("before ServerPlayer/addPostEffect(Identifier)", """
                // Paper start - Post effects API
                public boolean setPostEffects(final Collection<Identifier> postEffects) {
                    if (com.google.common.collect.Iterables.elementsEqual(this.postEffects, postEffects)) {
                        return false;
                    }

                    this.postEffects.clear();
                    this.postEffects.addAll(postEffects);
                    this.postEffectsDirty = true;
                    return true;
                }
                // Paper end - Post effects API

            """);
        }
        source.insert("before ServerPlayer/findRespawnAndUseSpawnBlock(ServerLevel, ServerPlayer.RespawnConfig, boolean)/standUpPosition", """
                    Runnable consumeAnchorCharge = null; // Paper - Fix SPIGOT-5989 (don't use charge until after respawn event)
        """);
        source.replace("ServerPlayer/findRespawnAndUseSpawnBlock(ServerLevel, ServerPlayer.RespawnConfig, boolean)/call setValue", """
                        consumeAnchorCharge = () -> level.setBlockAndUpdate(pos, blockState.setValue(RespawnAnchorBlock.CHARGE, blockState.getValue(RespawnAnchorBlock.CHARGE) - 1)); // Paper - Fix SPIGOT-5989 (don't use charge until after respawn event)
        """);
        source.insert("after ServerPlayer/findRespawnAndUseSpawnBlock(ServerLevel, ServerPlayer.RespawnConfig, boolean)/if [2/4]", """
                    final Runnable finalConsumeAnchorCharge = consumeAnchorCharge; // Paper - Fix SPIGOT-5989
        """);
        source.replace("ServerPlayer/findRespawnAndUseSpawnBlock(ServerLevel, ServerPlayer.RespawnConfig, boolean)/call of [1/3]", """
                    return standUpPosition.map(p -> ServerPlayer.RespawnPosAngle.of(p, pos, 0.0F, false, true, finalConsumeAnchorCharge)); // Paper - Fix SPIGOT-5989 (don't use charge until after respawn event)
        """);
        source.replace("ServerPlayer/findRespawnAndUseSpawnBlock(ServerLevel, ServerPlayer.RespawnConfig, boolean)/call of [2/3]", """
                        .map(p -> ServerPlayer.RespawnPosAngle.of(p, pos, 0.0F, true, false, null)); // Paper - Fix SPIGOT-5989
        """);
        source.replace("ServerPlayer/findRespawnAndUseSpawnBlock(ServerLevel, ServerPlayer.RespawnConfig, boolean)/call getX", """
                        ? Optional.of(new ServerPlayer.RespawnPosAngle(new Vec3(pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5), yaw, pitch, false, false, null)) // Paper - Fix SPIGOT-5989
        """);
        source.replace("ServerPlayer/teleport(TeleportTransition)/transition", """
            public @Nullable ServerPlayer teleport(TeleportTransition transition) { // Paper - make non-final
                if (this.isSleeping()) return null; // CraftBukkit - SPIGOT-3154
        """);
        if (source.version().equals("26.3")) {
            source.insert("before ServerPlayer/teleport(TeleportTransition)/call asPassenger", """
                    // CraftBukkit start
                    ResourceKey<net.minecraft.world.level.dimension.LevelStem> oldLevelTypeKey = oldLevel.getTypeKey();

                    org.bukkit.Location enter = this.getBukkitEntity().getLocation();
                    PositionMoveRotation absolutePosition = PositionMoveRotation.calculateAbsolute(PositionMoveRotation.of(this), PositionMoveRotation.of(transition), transition.relatives());
                    org.bukkit.Location exit = org.bukkit.craftbukkit.util.CraftLocation.toBukkit(absolutePosition.position(), newLevel, absolutePosition.yRot(), absolutePosition.xRot());
                    final org.bukkit.event.player.PlayerTeleportEvent tpEvent;
                    // Paper start - gateway-specific teleport event
                    if (this.portalProcess != null && this.portalProcess.isSamePortal(((net.minecraft.world.level.block.EndGatewayBlock) net.minecraft.world.level.block.Blocks.END_GATEWAY)) && this.level().getBlockEntity(this.portalProcess.getEntryPosition()) instanceof net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity theEndGatewayBlockEntity) {
                        tpEvent = new com.destroystokyo.paper.event.player.PlayerTeleportEndGatewayEvent(this.getBukkitEntity(), enter, exit.clone(), new org.bukkit.craftbukkit.block.CraftEndGateway(this.level().getWorld(), theEndGatewayBlockEntity, true));
                    } else {
                        tpEvent = new org.bukkit.event.player.PlayerTeleportEvent(this.getBukkitEntity(), enter, exit.clone(), transition.cause());
                    }
                    // Paper end - gateway-specific teleport event
                    org.bukkit.Bukkit.getServer().getPluginManager().callEvent(tpEvent);
                    org.bukkit.Location newExit = tpEvent.getTo();
                    if (tpEvent.isCancelled()) {
                        return null;
                    }
                    if (!newExit.equals(exit)) {
                        newLevel = ((org.bukkit.craftbukkit.CraftWorld) newExit.getWorld()).getHandle();
                        transition = transition.withChangedLocation(newExit).withVelocity(Vec3.ZERO).withRelatives(Set.of());
                    }
                    // CraftBukkit end
            """);
        } else {
            source.insert("before ServerPlayer/teleport(TeleportTransition)/call asPassenger", """
                    // CraftBukkit start
                    ResourceKey<net.minecraft.world.level.dimension.LevelStem> oldLevelTypeKey = oldLevel.getTypeKey();

                    org.bukkit.Location enter = this.getBukkitEntity().getLocation();
                    PositionMoveRotation absolutePosition = PositionMoveRotation.calculateAbsolute(PositionMoveRotation.of(this), PositionMoveRotation.of(transition), transition.relatives());
                    org.bukkit.Location exit = org.bukkit.craftbukkit.util.CraftLocation.toBukkit(absolutePosition.position(), newLevel, absolutePosition.yRot(), absolutePosition.xRot());
                    final org.bukkit.event.player.PlayerTeleportEvent tpEvent;
                    // Paper start - gateway-specific teleport event
                    if (this.portalProcess != null && this.portalProcess.isSamePortal(((net.minecraft.world.level.block.EndGatewayBlock) net.minecraft.world.level.block.Blocks.END_GATEWAY)) && this.level().getBlockEntity(this.portalProcess.getEntryPosition()) instanceof net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity theEndGatewayBlockEntity) {
                        tpEvent = new com.destroystokyo.paper.event.player.PlayerTeleportEndGatewayEvent(this.getBukkitEntity(), enter, exit.clone(), new org.bukkit.craftbukkit.block.CraftEndGateway(this.level().getWorld(), theEndGatewayBlockEntity, true));
                    } else {
                        tpEvent = new org.bukkit.event.player.PlayerTeleportEvent(this.getBukkitEntity(), enter, exit.clone(), transition.cause(), org.bukkit.craftbukkit.entity.CraftEntity.relativesToAPI(transition.relatives())); // Paper - Teleport API
                    }
                    // Paper end - gateway-specific teleport event
                    org.bukkit.Bukkit.getServer().getPluginManager().callEvent(tpEvent);
                    org.bukkit.Location newExit = tpEvent.getTo();
                    if (tpEvent.isCancelled()) {
                        return null;
                    }
                    if (!newExit.equals(exit)) {
                        newLevel = ((org.bukkit.craftbukkit.CraftWorld) newExit.getWorld()).getHandle();
                        transition = transition.withChangedLocation(newExit).withVelocity(Vec3.ZERO).withRelatives(Set.of());
                    }
                    // CraftBukkit end
            """);
        }
        source.replace("ServerPlayer/teleport(TeleportTransition)/call of [1/2]", """
                    this.connection.internalTeleport(PositionMoveRotation.of(transition), transition.relatives()); // CraftBukkit
        """);
        source.insert("before ServerPlayer/teleport(TeleportTransition)/call createCommonSpawnInfo", """
                this.connection.restartClientLoadTimerAfterRespawn(); // Paper - reset client world load status on cross-dimension teleport
        """);
        source.insert("before ServerPlayer/teleport(TeleportTransition)/call removePlayerImmediately", """
                this.portalProcess = null; // SPIGOT-7785: there is no need to carry this over as it contains the old world/location and we might run into trouble if there is a portal in the same spot in both worlds
        """);
        source.replace("ServerPlayer/teleport(TeleportTransition)/conditional_and", """
                if (oldLevelTypeKey == net.minecraft.world.level.dimension.LevelStem.OVERWORLD && newLevel.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.NETHER) { // CraftBukkit - empty to fall through to null to event
        """);
        source.replace("ServerPlayer/teleport(TeleportTransition)/call of [2/2]", """
                this.connection.internalTeleport(PositionMoveRotation.of(transition), transition.relatives()); // CraftBukkit - use internal teleport without event
        """);
        source.insert("after ServerPlayer/teleport(TeleportTransition)/call teleportSpectators", """
                // CraftBukkit start
                org.bukkit.event.player.PlayerChangedWorldEvent changeEvent = new org.bukkit.event.player.PlayerChangedWorldEvent(this.getBukkitEntity(), oldLevel.getWorld());
                this.level().getCraftServer().getPluginManager().callEvent(changeEvent);
                // CraftBukkit end
                // Paper start - Reset shield blocking on dimension change
                if (this.isBlocking()) {
                    this.stopUsingItem();
                }
                // Paper end - Reset shield blocking on dimension change
        """);
        if (source.version().equals("26.3")) {
            source.replace("before ServerPlayer/triggerDimensionChangeTriggers(ServerLevel)/access CHANGED_DIMENSION", "after ServerPlayer/triggerDimensionChangeTriggers(ServerLevel)/equal_to", """
                    // CraftBukkit start
                    ResourceKey<Level> oldMainDimensionKey = org.bukkit.craftbukkit.util.CraftDimensionUtil.getMainDimensionKey(oldLevel);
                    ResourceKey<Level> newMainDimensionKey = org.bukkit.craftbukkit.util.CraftDimensionUtil.getMainDimensionKey(this.level());
                    // Paper start - Add option for strict advancement dimension checks
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().misc.strictAdvancementDimensionCheck) {
                        oldMainDimensionKey = oldKey;
                        newMainDimensionKey = newKey;
                    }
                    // Paper end - Add option for strict advancement dimension checks
                    CriteriaTriggers.CHANGED_DIMENSION.trigger(this, oldMainDimensionKey, newMainDimensionKey);
                    if (oldMainDimensionKey != oldKey || newMainDimensionKey != newKey) {
                        CriteriaTriggers.CHANGED_DIMENSION.trigger(this, oldKey, newKey);
                    }

                    if (oldMainDimensionKey == Level.NETHER && newMainDimensionKey == Level.OVERWORLD && this.enteredNetherPosition != null) {
                        // CraftBukkit end
            """);
        } else {
            source.replace("before ServerPlayer/triggerDimensionChangeTriggers(ServerLevel)/access CHANGED_DIMENSION", "after ServerPlayer/triggerDimensionChangeTriggers(ServerLevel)/equal_to", """
                    // CraftBukkit start
                    ResourceKey<Level> oldMainDimensionKey = org.bukkit.craftbukkit.util.CraftDimensionUtil.getMainDimensionKey(oldLevel);
                    ResourceKey<Level> newMainDimensionKey = org.bukkit.craftbukkit.util.CraftDimensionUtil.getMainDimensionKey(this.level());
                    // Paper start - Add option for strict advancement dimension checks
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().advancements.strictDimensionCheck) {
                        oldMainDimensionKey = oldKey;
                        newMainDimensionKey = newKey;
                    }
                    // Paper end - Add option for strict advancement dimension checks
                    CriteriaTriggers.CHANGED_DIMENSION.trigger(this, oldMainDimensionKey, newMainDimensionKey);
                    if (oldMainDimensionKey != oldKey || newMainDimensionKey != newKey) {
                        CriteriaTriggers.CHANGED_DIMENSION.trigger(this, oldKey, newKey);
                    }

                    if (oldMainDimensionKey == Level.NETHER && newMainDimensionKey == Level.OVERWORLD && this.enteredNetherPosition != null) {
                        // CraftBukkit end
            """);
        }
        source.replace("ServerPlayer/triggerDimensionChangeTriggers(ServerLevel)/not_equal_to [2/2]", """
                if (newMainDimensionKey != Level.NETHER) { // CraftBukkit
        """);
        source.insert("tail ServerPlayer/triggerDimensionChangeTriggers(ServerLevel)", "        this.gameMode.hasDelayedDestroy = false; // Paper\n");
        source.replace("before ServerPlayer/startSleepInBed(AbstractBedBlock, BlockState, BedRule, BlockPos)", "after ServerPlayer/startSleepInBed(AbstractBedBlock, BlockState, BedRule, BlockPos)/call getValue", """
            // CraftBukkit start - moved bed result checks from below into separate method
            private Either<Player.BedSleepingProblem, Unit> getBedResult(final BlockPos pos, final Direction direction, final BedRule rule) {
                if (rule.destroyOnUse()) return Either.left(Player.BedSleepingProblem.EXPLOSION);
                // CraftBukkit end - moved bed result checks from below into separate method
        """);
        source.replace("ServerPlayer/startSleepInBed(AbstractBedBlock, BlockState, BedRule, BlockPos)/call of", """
                            new ServerPlayer.RespawnConfig(LevelData.RespawnData.of(this.level().dimension(), pos, this.getYRot(), this.getXRot()), false), true, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.BED // Paper - Add PlayerSetSpawnEvent
        """);
        source.replace("ServerPlayer/startSleepInBed(AbstractBedBlock, BlockState, BedRule, BlockPos)/call startSleepInBed", """
                    // CraftBukkit start
                    return Either.right(Unit.INSTANCE);
                } else {
                    return Either.left(Player.BedSleepingProblem.OTHER_PROBLEM);
                }
            }

            @Override
            public Either<Player.BedSleepingProblem, Unit> startSleepInBed(
                final AbstractBedBlock bedBlock, final BlockState bedBlockState, final BedRule rule, final BlockPos pos, final boolean force // CraftBukkit - add force boolean
            ) {
                Direction direction = bedBlockState.getValue(HorizontalDirectionalBlock.FACING);
                Either<net.minecraft.world.entity.player.Player.BedSleepingProblem, Unit> bedResult = this.getBedResult(pos, direction, rule);
                boolean canSetSpawn = rule.canSetSpawn(this.level());

                if (bedResult.left().orElse(null) == net.minecraft.world.entity.player.Player.BedSleepingProblem.OTHER_PROBLEM) {
                    return bedResult; // return immediately if the result is not bypassable by plugins
                }

                if (force) {
                    bedResult = Either.right(Unit.INSTANCE);
                }

                bedResult = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBedEnterEvent(this, pos, rule, bedResult);
                if (bedResult.left().isPresent()) {
                    return bedResult;
                }
                {
                    Either<Player.BedSleepingProblem, Unit> result = super.startSleepInBed(bedBlock, bedBlockState, rule, pos, force).ifRight(unit -> {
                        // CraftBukkit end
        """);
        source.replace("after ServerPlayer/startSleepInBed(AbstractBedBlock, BlockState, BedRule, BlockPos)/use result", "after ServerPlayer/startSleepInBed(AbstractBedBlock, BlockState, BedRule, BlockPos)/access OTHER_PROBLEM", "");
        source.insert("before ServerPlayer/stopSleepInBed(boolean, boolean)/call isSleeping", """
                if (!this.isSleeping()) return; // CraftBukkit - Can't leave bed if not in one!
                // CraftBukkit start - fire PlayerBedLeaveEvent
                org.bukkit.block.Block bed = org.bukkit.craftbukkit.block.CraftBlock.at(this.level(), this.getSleepingPos().orElse(this.blockPosition()));
                org.bukkit.event.player.PlayerBedLeaveEvent event = new org.bukkit.event.player.PlayerBedLeaveEvent(this.getBukkitEntity(), bed, true);
                if (!event.callEvent()) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("ServerPlayer/stopSleepInBed(boolean, boolean)/call getX", """
                    this.connection.teleport(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot(), org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.EXIT_BED); // CraftBukkit
        """);
        source.replace("ServerPlayer/isInvulnerableTo(ServerLevel, DamageSource)/call is", """
                // Paper start - disable player cramming
                return (super.isInvulnerableTo(level, source) || this.isChangingDimension() && !source.is(DamageTypes.ENDER_PEARL) || !this.connection.hasClientLoaded())
                    || (!this.level().paperConfig().collisions.allowPlayerCrammingDamage && source.is(DamageTypes.CRAMMING));
                // Paper end - disable player cramming
        """);
        source.replace("ServerPlayer/nextContainerCounter()/modifiers", "    public int nextContainerCounter() { // CraftBukkit - void -> int\n");
        source.insert("after ServerPlayer/nextContainerCounter()/plus", "        return this.containerCounter; // CraftBukkit\n");
        source.replace("ServerPlayer/openMenu(MenuProvider)/not_equal_to", """
                if (false && this.containerMenu != this.inventoryMenu) { // CraftBukkit - SPIGOT-6552: Handle inventory closing in CraftEventFactory#callInventoryOpenEventWithTitle(...)
        """);
        source.insert("after ServerPlayer/openMenu(MenuProvider)/call createMenu", """
                Component title = null; // Paper - Add titleOverride to InventoryOpenEvent
                // CraftBukkit start - Inventory open hook
                if (menu != null) {
                    menu.setTitle(provider.getDisplayName());

                    boolean cancelled = false;
                    // Paper start - Add titleOverride to InventoryOpenEvent
                    final com.mojang.datafixers.util.Pair<net.kyori.adventure.text.Component, AbstractContainerMenu> result = org.bukkit.craftbukkit.event.CraftEventFactory.callInventoryOpenEventWithTitle(this, menu, cancelled);
                    menu = result.getSecond();
                    title = io.papermc.paper.adventure.PaperAdventure.asVanilla(result.getFirst());
                    // Paper end - Add titleOverride to InventoryOpenEvent
                    if (menu == null && !cancelled) { // Let pre-cancelled events fall through
                        // SPIGOT-5263 - close chest if cancelled
                        if (provider instanceof Container container) {
                            container.stopOpen(this);
                        } else if (provider instanceof org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest.Provider doubleChestProvider) {
                            // SPIGOT-5355 - double chests too :(
                            doubleChestProvider.container.stopOpen(this);
                            // Paper start - Fix InventoryOpenEvent cancellation
                        } else if (!this.enderChestInventory.isActiveChest(null)) {
                            this.enderChestInventory.stopOpen(this);
                            // Paper end - Fix InventoryOpenEvent cancellation
                        }
                        return OptionalInt.empty();
                    }
                }
                // CraftBukkit end
        """);
        source.replace("ServerPlayer/openMenu(MenuProvider)/call send", """
                    // CraftBukkit start
                    this.containerMenu = menu; // Moved up
                    if (!this.isImmobile()) {
                        this.connection.send(new ClientboundOpenScreenPacket(menu.containerId, menu.getType(), java.util.Objects.requireNonNullElseGet(title, menu::getTitle))); // Paper - Add titleOverride to InventoryOpenEven
                    }
                    // CraftBukkit end
        """);
        source.replace("ServerPlayer/openMenu(MenuProvider)/assignment", "            // CraftBukkit - moved up\n");
        source.insert("before ServerPlayer/openHorseInventory(AbstractHorse, Container)/not_equal_to", """
                // CraftBukkit start - Inventory open hook
                this.nextContainerCounter(); // Moved up from below
                AbstractContainerMenu menu = new HorseInventoryMenu(this.containerCounter, this.getInventory(), container, horse, horse.getInventoryColumns());
                menu.setTitle(horse.getDisplayName());
                menu = org.bukkit.craftbukkit.event.CraftEventFactory.callInventoryOpenEvent(this, menu);

                if (menu == null) {
                    container.stopOpen(this);
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("ServerPlayer/openHorseInventory(AbstractHorse, Container)/call closeContainer", """
                    this.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.OPEN_NEW); // Paper - Inventory close reason
        """);
        source.replace("ServerPlayer/openHorseInventory(AbstractHorse, Container)/call nextContainerCounter", """
                // this.nextContainerCounter(); // CraftBukkit - moved up
        """);
        source.replace("ServerPlayer/openHorseInventory(AbstractHorse, Container)/call getInventory", "        this.containerMenu = menu; // CraftBukkit\n");
        source.insert("before ServerPlayer/openNautilusInventory(AbstractNautilus, Container)/not_equal_to", """
                // Paper start - Inventory open hook
                this.nextContainerCounter(); // moved up from below
                AbstractContainerMenu menu = new NautilusInventoryMenu(this.containerCounter, this.getInventory(), container, nautilus, nautilus.getInventoryColumns());
                menu.setTitle(nautilus.getDisplayName());
                menu = org.bukkit.craftbukkit.event.CraftEventFactory.callInventoryOpenEvent(this, menu);

                if (menu == null) {
                    container.stopOpen(this);
                    return;
                }
                // Paper end
        """);
        source.replace("ServerPlayer/openNautilusInventory(AbstractNautilus, Container)/call nextContainerCounter", """
                // this.nextContainerCounter(); Paper - Move Up
        """);
        source.replace("ServerPlayer/openNautilusInventory(AbstractNautilus, Container)/call getInventory", """
                this.containerMenu = menu; // Paper - Moved up declaration
        """);
        source.insert("before ServerPlayer/closeContainer()/call send", """
                // Paper start - Inventory close reason
                this.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNKNOWN);
            }
            @Override
            public void closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason reason) {
                org.bukkit.craftbukkit.event.CraftEventFactory.handleInventoryCloseEvent(this, reason); // CraftBukkit
                // Paper end - Inventory close reason
        """);
        source.insert("before ServerPlayer/doCloseContainer()", """
            // Paper start - special close for unloaded inventory
            @Override
            public void closeUnloadedInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason reason) {
                // copied from above
                org.bukkit.craftbukkit.event.CraftEventFactory.handleInventoryCloseEvent(this, reason); // CraftBukkit
                // Paper end
                // copied from below
                this.connection.send(new ClientboundContainerClosePacket(this.containerMenu.containerId));
                this.containerMenu = this.inventoryMenu;
                // do not run close logic
            }
            // Paper end - special close for unloaded inventory

        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerPlayer/checkMovementStatistics(double, double, double)/call causeFoodExhaustion [1/6]", """
                                this.causeFoodExhaustion(this.level().spigotConfig.swimMultiplier * distance * 0.01F, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.SWIM); // CraftBukkit - EntityExhaustionEvent // Spigot
            """);
            source.replace("ServerPlayer/checkMovementStatistics(double, double, double)/call causeFoodExhaustion [2/6]", """
                                this.causeFoodExhaustion(this.level().spigotConfig.swimMultiplier * distance * 0.01F, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.WALK_UNDERWATER); // CraftBukkit - EntityExhaustionEvent // Spigot
            """);
            source.replace("ServerPlayer/checkMovementStatistics(double, double, double)/call causeFoodExhaustion [3/6]", """
                                this.causeFoodExhaustion(this.level().spigotConfig.swimMultiplier * horizontalDistance * 0.01F, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.WALK_ON_WATER); // CraftBukkit - EntityExhaustionEvent // Spigot
            """);
            source.replace("ServerPlayer/checkMovementStatistics(double, double, double)/call causeFoodExhaustion [4/6]", """
                                    this.causeFoodExhaustion(this.level().spigotConfig.sprintMultiplier * horizontalDistance * 0.01F, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.SPRINT); // CraftBukkit - EntityExhaustionEvent // Spigot
            """);
            source.replace("ServerPlayer/checkMovementStatistics(double, double, double)/call causeFoodExhaustion [5/6]", """
                                    this.causeFoodExhaustion(this.level().spigotConfig.otherMultiplier * horizontalDistance * 0.01F, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.CROUCH); // CraftBukkit - EntityExhaustionEvent // Spigot
            """);
            source.replace("ServerPlayer/checkMovementStatistics(double, double, double)/call causeFoodExhaustion [6/6]", """
                                    this.causeFoodExhaustion(this.level().spigotConfig.otherMultiplier * horizontalDistance * 0.01F, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.WALK); // CraftBukkit - EntityExhaustionEvent // Spigot
            """);
        } else {
            source.replace("ServerPlayer/checkMovementStatistics(double, double, double)/call causeFoodExhaustion [1/6]", """
                                this.causeFoodExhaustion(this.level().paperConfig().hunger.swimMultiplier * distance * 0.01F, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.SWIM); // CraftBukkit - EntityExhaustionEvent // Spigot
            """);
            source.replace("ServerPlayer/checkMovementStatistics(double, double, double)/call causeFoodExhaustion [2/6]", """
                                this.causeFoodExhaustion(this.level().paperConfig().hunger.swimMultiplier * distance * 0.01F, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.WALK_UNDERWATER); // CraftBukkit - EntityExhaustionEvent // Spigot
            """);
            source.replace("ServerPlayer/checkMovementStatistics(double, double, double)/call causeFoodExhaustion [3/6]", """
                                this.causeFoodExhaustion(this.level().paperConfig().hunger.swimMultiplier * horizontalDistance * 0.01F, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.WALK_ON_WATER); // CraftBukkit - EntityExhaustionEvent // Spigot
            """);
            source.replace("ServerPlayer/checkMovementStatistics(double, double, double)/call causeFoodExhaustion [4/6]", """
                                    this.causeFoodExhaustion(this.level().paperConfig().hunger.sprintMultiplier * horizontalDistance * 0.01F, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.SPRINT); // CraftBukkit - EntityExhaustionEvent // Spigot
            """);
            source.replace("ServerPlayer/checkMovementStatistics(double, double, double)/call causeFoodExhaustion [5/6]", """
                                    this.causeFoodExhaustion(this.level().paperConfig().hunger.otherMultiplier * horizontalDistance * 0.01F, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.CROUCH); // CraftBukkit - EntityExhaustionEvent // Spigot
            """);
            source.replace("ServerPlayer/checkMovementStatistics(double, double, double)/call causeFoodExhaustion [6/6]", """
                                    this.causeFoodExhaustion(this.level().paperConfig().hunger.otherMultiplier * horizontalDistance * 0.01F, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.WALK); // CraftBukkit - EntityExhaustionEvent // Spigot
            """);
        }
        source.replace("ServerPlayer/awardStat(Stat<?>, int)/call add", """
                this.level().getCraftServer().getScoreboardManager().forAllObjectives(stat, this, score -> score.add(count)); // CraftBukkit - Get our scores instead
        """);
        source.replace("ServerPlayer/resetStat(Stat<?>)/call level", """
                this.level().getCraftServer().getScoreboardManager().forAllObjectives(stat, this, ScoreAccess::reset); // CraftBukkit - Get our scores instead
        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerPlayer/jumpFromGround()/call causeFoodExhaustion [1/2]", """
                        this.causeFoodExhaustion(this.level().spigotConfig.jumpSprintExhaustion, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.JUMP_SPRINT); // CraftBukkit - EntityExhaustionEvent // Spigot - Change to use configurable value
            """);
            source.replace("ServerPlayer/jumpFromGround()/call causeFoodExhaustion [2/2]", """
                        this.causeFoodExhaustion(this.level().spigotConfig.jumpWalkExhaustion, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.JUMP); // CraftBukkit - EntityExhaustionEvent // Spigot - Change to use configurable value
            """);
        } else {
            source.replace("ServerPlayer/jumpFromGround()/call causeFoodExhaustion [1/2]", """
                        this.causeFoodExhaustion(this.level().paperConfig().hunger.jumpSprintExhaustion, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.JUMP_SPRINT); // CraftBukkit - EntityExhaustionEvent // Spigot - Change to use configurable value
            """);
            source.replace("ServerPlayer/jumpFromGround()/call causeFoodExhaustion [2/2]", """
                        this.causeFoodExhaustion(this.level().paperConfig().hunger.jumpWalkExhaustion, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.JUMP); // CraftBukkit - EntityExhaustionEvent // Spigot - Change to use configurable value
            """);
        }
        source.insert("before ServerPlayer/disconnect()/call isSleeping", """

                // Paper start - Workaround vehicle not tracking the passenger disconnection dismount
                if (this.isPassenger() && this.getVehicle() instanceof ServerPlayer) {
                    this.stopRiding();
                }
                // Paper end - Workaround vehicle not tracking the passenger disconnection dismount

        """);
        source.insert("after ServerPlayer/resetSentInfo()/unary_minus", "        this.lastSentExp = -1; // CraftBukkit - Added to reset\n");
        source.replace("ServerPlayer/restoreFrom(ServerPlayer, boolean)/call assignPermanentModifiers", """
                    // this.getAttributes().assignPermanentModifiers(oldPlayer.getAttributes()); // CraftBukkit
        """);
        source.replace("ServerPlayer/restoreFrom(ServerPlayer, boolean)/call addEffect", """
                        // this.addEffect(new MobEffectInstance(effect)); // CraftBukkit
        """);
        source.replace("ServerPlayer/restoreFrom(ServerPlayer, boolean)/call getMaxHealth", "            // this.setHealth(this.getMaxHealth()); // CraftBukkit\n");
        source.replace("ServerPlayer/restoreFrom(ServerPlayer, boolean)/call copyOverData", """
                // this.recipeBook.copyOverData(oldPlayer.recipeBook); // CraftBukkit
        """);
        source.insert("before ServerPlayer/teleportTo(double, double, double)", """
            // Paper start - use dismount cause
            @Override
            public void dismountTo(double x, double y, double z) {
                this.teleportTo(x, y, z, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.DISMOUNT);
            }
            // Paper end - use dismount cause

        """);
        source.replace("ServerPlayer/teleportTo(double, double, double)/call union", """
                // Paper start - pass cause
                this.teleportTo(x, y, z, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.UNKNOWN);
            }

            public void teleportTo(final double x, final double y, final double z, final org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause) {
                this.connection.teleport(new PositionMoveRotation(new Vec3(x, y, z), Vec3.ZERO, 0.0F, 0.0F), Relative.union(Relative.DELTA, Relative.ROTATION), cause);
                // Paper end - pass cause
        """);
        source.insert("after ServerPlayer/teleportTo(ServerLevel, double, double, double, Set<Relative>, float, float, boolean)/resetCamera", """
                , final org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause // CraftBukkit
        """);
        source.replace("ServerPlayer/teleportTo(ServerLevel, double, double, double, Set<Relative>, float, float, boolean)/call teleportTo", """
                boolean success = super.teleportTo(level, x, y, z, relatives, newYRot, newXRot, resetCamera, cause); // CraftBukkit
        """);
        source.insert("before ServerPlayer/setGameMode(GameType)/call isSpectator", """
                // Paper start - Expand PlayerGameModeChangeEvent
                org.bukkit.event.player.PlayerGameModeChangeEvent event = this.setGameMode(mode, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.UNKNOWN, null);
                return event != null && !event.isCancelled();
            }
            public org.bukkit.event.player.@Nullable PlayerGameModeChangeEvent setGameMode(final GameType mode, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause cause, net.kyori.adventure.text.@Nullable Component message) {
        """);
        source.replace("before ServerPlayer/setGameMode(GameType)/call changeGameModeForPlayer", "before ServerPlayer/setGameMode(GameType)/call send", """
                org.bukkit.event.player.PlayerGameModeChangeEvent event = this.gameMode.changeGameModeForPlayer(mode, cause, message);
                if (event == null) return null;
                if (event.isCancelled()) return event; // need to return the event for the cancel message
                // Paper end - Expand PlayerGameModeChangeEvent
        """);
        source.replace("ServerPlayer/setGameMode(GameType)/return [2/2]", "        return event; // Paper - Expand PlayerGameModeChangeEvent\n");
        source.insert("before ServerPlayer/sendChatMessage(OutgoingChatMessage, boolean, ChatType.Bound)/call acceptsChatMessages", """
                // Paper start
                this.sendChatMessage(message, filtered, chatType, null);
            }
            public void sendChatMessage(final OutgoingChatMessage message, final boolean filtered, final ChatType.Bound chatType, @Nullable Component unsigned) {
                // Paper end
        """);
        source.replace("ServerPlayer/sendChatMessage(OutgoingChatMessage, boolean, ChatType.Bound)/call sendToPlayer", """
                    message.sendToPlayer(this, filtered, chatType, unsigned); // Paper
        """);
        source.insert("before ServerPlayer/updateOptions(ClientInformation)/call language", """
                // Paper start - settings event
                new com.destroystokyo.paper.event.player.PlayerClientOptionsChangeEvent(this.getBukkitEntity(), Util.make(new java.util.IdentityHashMap<>(), map -> {
                    map.put(com.destroystokyo.paper.ClientOption.LOCALE, information.language());
                    map.put(com.destroystokyo.paper.ClientOption.VIEW_DISTANCE, information.viewDistance());
                    map.put(com.destroystokyo.paper.ClientOption.CHAT_VISIBILITY, com.destroystokyo.paper.ClientOption.ChatVisibility.valueOf(information.chatVisibility().name()));
                    map.put(com.destroystokyo.paper.ClientOption.CHAT_COLORS_ENABLED, information.chatColors());
                    map.put(com.destroystokyo.paper.ClientOption.SKIN_PARTS, new com.destroystokyo.paper.PaperSkinParts(information.modelCustomisation()));
                    map.put(com.destroystokyo.paper.ClientOption.MAIN_HAND, information.mainHand() == net.minecraft.world.entity.HumanoidArm.LEFT ? org.bukkit.inventory.MainHand.LEFT : org.bukkit.inventory.MainHand.RIGHT);
                    map.put(com.destroystokyo.paper.ClientOption.TEXT_FILTERING_ENABLED, information.textFilteringEnabled());
                    map.put(com.destroystokyo.paper.ClientOption.ALLOW_SERVER_LISTINGS, information.allowsListing());
                    map.put(com.destroystokyo.paper.ClientOption.PARTICLE_VISIBILITY, com.destroystokyo.paper.ClientOption.ParticleVisibility.valueOf(information.particleStatus().name()));
                })).callEvent();
                // Paper end - settings event
                // CraftBukkit start
                if (this.getMainArm() != information.mainHand()) {
                    org.bukkit.event.player.PlayerChangedMainHandEvent event = new org.bukkit.event.player.PlayerChangedMainHandEvent(
                        this.getBukkitEntity(),
                        information.mainHand() == net.minecraft.world.entity.HumanoidArm.LEFT ? org.bukkit.inventory.MainHand.LEFT : org.bukkit.inventory.MainHand.RIGHT
                    );
                    event.callEvent();
                }
                if (this.language == null || !this.language.equals(information.language())) { // Paper
                    org.bukkit.event.player.PlayerLocaleChangeEvent event = new org.bukkit.event.player.PlayerLocaleChangeEvent(
                        this.getBukkitEntity(),
                        information.language()
                    );
                    event.callEvent();
                }
                // CraftBukkit end
                // Paper start - don't call options events on login
                this.updateOptionsNoEvents(information);
            }
            public void updateOptionsNoEvents(final ClientInformation information) {
                // Paper end
        """);
        source.insert("before ServerPlayer/updateOptions(ClientInformation)/call viewDistance", """
                this.adventure$locale = java.util.Objects.requireNonNullElse(net.kyori.adventure.translation.Translator.parseLocale(this.language), java.util.Locale.US); // Paper
        """);
        source.insert("before ServerPlayer/setCamera(Entity)/level", """
                    // Paper start - Add PlayerStartSpectatingEntityEvent and PlayerStopSpectatingEntity
                    if (this.camera == this) {
                        com.destroystokyo.paper.event.player.PlayerStopSpectatingEntityEvent spectateEvent = new com.destroystokyo.paper.event.player.PlayerStopSpectatingEntityEvent(this.getBukkitEntity(), oldCamera.getBukkitEntity());
                        if (!spectateEvent.callEvent()) {
                            this.camera = oldCamera; // rollback camera entity again
                            return;
                        }
                    } else {
                        com.destroystokyo.paper.event.player.PlayerStartSpectatingEntityEvent spectateEvent = new com.destroystokyo.paper.event.player.PlayerStartSpectatingEntityEvent(this.getBukkitEntity(), oldCamera.getBukkitEntity(), newCamera.getBukkitEntity());
                        if (!spectateEvent.callEvent()) {
                            this.camera = oldCamera; // rollback camera entity again
                            return;
                        }
                    }
                    // Paper end - Add PlayerStartSpectatingEntityEvent and PlayerStopSpectatingEntity
        """);
        source.replace("ServerPlayer/setCamera(Entity)/call of", """
                        this.teleportTo(level, this.camera.getX(), this.camera.getY(), this.camera.getZ(), Set.of(), this.getYRot(), this.getXRot(), false, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.SPECTATE); // CraftBukkit
        """);
        source.replace("ServerPlayer/getTabListDisplayName()/return", "        return this.listName; // CraftBukkit\n");
        source.replace("ServerPlayer/getTabListOrder()/return", "        return this.listOrder; // CraftBukkit\n");
        source.replace("before ServerPlayer/setRespawnPosition(ServerPlayer.@Nullable RespawnConfig, boolean)/call isSamePosition", "after ServerPlayer/setRespawnPosition(ServerPlayer.@Nullable RespawnConfig, boolean)/call sendSystemMessage", """
                // Paper start - Add PlayerSetSpawnEvent
                this.setRespawnPosition(respawnConfig, showMessage, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.UNKNOWN);
            }

            public boolean setRespawnPosition(ServerPlayer.@Nullable RespawnConfig respawnConfig, final boolean showMessage, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause cause) {
                org.bukkit.Location spawnLoc = null;
                boolean actuallyDisplayInChat = false;
                if (respawnConfig != null) {
                    actuallyDisplayInChat = showMessage && !respawnConfig.isSamePosition(this.respawnConfig);
                    spawnLoc = org.bukkit.craftbukkit.util.CraftLocation.toBukkit(respawnConfig.respawnData().pos(), this.server.getLevel(respawnConfig.respawnData().dimension()));
                    spawnLoc.setYaw(respawnConfig.respawnData().yaw());
                    spawnLoc.setPitch(respawnConfig.respawnData().pitch());
                }
                org.bukkit.event.player.PlayerSpawnChangeEvent dumbEvent = new org.bukkit.event.player.PlayerSpawnChangeEvent(
                    this.getBukkitEntity(),
                    spawnLoc,
                    respawnConfig != null && respawnConfig.forced(),
                    cause == com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.PLAYER_RESPAWN
                        ? org.bukkit.event.player.PlayerSpawnChangeEvent.Cause.RESET
                        : org.bukkit.event.player.PlayerSpawnChangeEvent.Cause.valueOf(cause.name())
                );
                dumbEvent.callEvent();

                com.destroystokyo.paper.event.player.PlayerSetSpawnEvent event = new com.destroystokyo.paper.event.player.PlayerSetSpawnEvent(
                    this.getBukkitEntity(),
                    cause,
                    dumbEvent.getNewSpawn(),
                    dumbEvent.isForced(),
                    actuallyDisplayInChat,
                    actuallyDisplayInChat ? io.papermc.paper.adventure.PaperAdventure.asAdventure(SPAWN_SET_MESSAGE) : null
                );
                event.setCancelled(dumbEvent.isCancelled());
                if (!event.callEvent()) {
                    return false;
                }

                if (event.getLocation() != null) {
                    respawnConfig = new ServerPlayer.RespawnConfig(
                        LevelData.RespawnData.of(
                            ((org.bukkit.craftbukkit.CraftWorld) event.getLocation().getWorld()).getHandle().dimension(),
                            org.bukkit.craftbukkit.util.CraftLocation.toBlockPos(event.getLocation()),
                            event.getLocation().getYaw(),
                            event.getLocation().getPitch()
                        ),
                        event.isForced()
                    );
                    if (event.willNotifyPlayer() && event.getNotification() != null) {
                        this.sendSystemMessage(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.getNotification()));
                    }
        """);
        source.insert("after ServerPlayer/setRespawnPosition(ServerPlayer.@Nullable RespawnConfig, boolean)/assignment", """
                return true;
                // Paper end - Add PlayerSetSpawnEvent
        """);
        source.replace("before ServerPlayer/drop(ItemStack, boolean, Prediction)/itemStack", "after ServerPlayer/drop(ItemStack, boolean, Prediction)/call drop", """
            public @Nullable ItemEntity drop(final ItemStack itemStack, final boolean thrownFromHand, final Prediction prediction, final boolean callEvent, final java.util.function.@Nullable Consumer<org.bukkit.entity.Item> entityOperation) { // Paper - Extend dropItem API
                ItemEntity entity = super.drop(itemStack, thrownFromHand, prediction, callEvent, entityOperation); // Paper - Extend dropItem API
        """);
        source.replace("ServerPlayer/drop(ItemStack, boolean, Prediction)/call get", """
                        this.awardStat(Stats.ITEM_DROPPED.get(droppedItemStack.getItem()), droppedItemStack.getCount()); // Paper - use size from dropped item
        """);
        source.replace("ServerPlayer/drop(boolean)/all", "    public boolean drop(final boolean all) { // Paper - add back success return\n");
        source.replace("ServerPlayer/drop(boolean)/call drop", """
                boolean result = this.drop(removed, true, Prediction.PREDICTED) != null; // Paper - add back success return
        """);
        source.insert("after ServerPlayer/drop(boolean)/call resetAttackStrengthTicker", "        return result; // Paper - return, keep order\n");
        source.replace("ServerPlayer/removeVehicle()/primitive_type", """
            public void removeVehicle(final boolean suppressCancellation) { // Paper - Force entity dismount during teleportation
        """);
        source.replace("ServerPlayer/removeVehicle()/call removeVehicle", """
                super.removeVehicle(suppressCancellation); // Paper - Force entity dismount during teleportation
        """);
        source.replace("ServerPlayer/placeEnderPearlTicket(ServerLevel, ChunkPos)/call getChunkSource", """
                if (!level.paperConfig().misc.legacyEnderPearlBehavior) level.getChunkSource().addTicketWithRadius(TicketType.ENDER_PEARL, chunk, 2); // Paper - Allow using old ender pearl behavior
        """);
        source.replace("before ServerPlayer/RespawnPosAngle", "after ServerPlayer/RespawnPosAngle/of(Vec3, BlockPos, float)/call calculateLookAtYaw", """
            // CraftBukkit start
            public record RespawnPosAngle(Vec3 position, float yaw, float pitch, boolean isBedSpawn, boolean isAnchorSpawn, @Nullable Runnable consumeAnchorCharge) {
                public static ServerPlayer.RespawnPosAngle of(final Vec3 position, final BlockPos lookAtBlockPos, final float pitch, final boolean isBedSpawn, final boolean isAnchorSpawn, final @Nullable Runnable consumeAnchorCharge) {
                    return new ServerPlayer.RespawnPosAngle(position, calculateLookAtYaw(position, lookAtBlockPos), pitch, isBedSpawn, isAnchorSpawn, consumeAnchorCharge);
                    // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.insert("after ServerPlayer/SavedPosition", """

                // CraftBukkit start - Add per-player time and weather.
                public long timeOffset = 0;
                public boolean relativeTime = true;

                public long getPlayerTime() {
                    if (this.relativeTime) {
                        // Adds timeOffset to the current server time.
                        return this.level().getDefaultClockTime() + this.timeOffset;
                    } else {
                        // Adds timeOffset to the beginning of this day.
                        return this.level().getDefaultClockTime() - (this.level().getDefaultClockTime() % net.minecraft.SharedConstants.TICKS_PER_GAME_DAY) + this.timeOffset;
                    }
                }

                public org.bukkit.@Nullable WeatherType weatherType = null;

                public void setPlayerWeather(org.bukkit.WeatherType type, boolean plugin) {
                    if (!plugin && this.weatherType != null) {
                        return;
                    }

                    if (plugin) {
                        this.weatherType = type;
                    }

                    if (type == org.bukkit.WeatherType.DOWNFALL) {
                        this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.STOP_RAINING, 0));
                    } else {
                        this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.START_RAINING, 0));
                    }
                }

                private float pluginRainPosition;
                private float pluginRainPositionPrevious;

                public void updateWeather(float oldRain, float newRain, float oldThunder, float newThunder) {
                    if (this.weatherType == null) {
                        // Vanilla
                        if (oldRain != newRain) {
                            this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, newRain));
                        }
                    } else {
                        // Plugin
                        if (this.pluginRainPositionPrevious != this.pluginRainPosition) {
                            this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, this.pluginRainPosition));
                        }
                    }

                    if (oldThunder != newThunder) {
                        if (this.weatherType == org.bukkit.WeatherType.DOWNFALL || this.weatherType == null) {
                            this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, newThunder));
                        } else {
                            this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, 0));
                        }
                    }
                }

                public void tickWeather() {
                    if (this.weatherType == null) return;

                    this.pluginRainPositionPrevious = this.pluginRainPosition;
                    if (this.weatherType == org.bukkit.WeatherType.DOWNFALL) {
                        this.pluginRainPosition += 0.01F;
                    } else {
                        this.pluginRainPosition -= 0.01F;
                    }

                    this.pluginRainPosition = Mth.clamp(this.pluginRainPosition, 0.0F, 1.0F);
                }

                public void resetPlayerWeather() {
                    this.weatherType = null;
                    this.setPlayerWeather(this.level().isRaining() ? org.bukkit.WeatherType.DOWNFALL : org.bukkit.WeatherType.CLEAR, false);
                }

                @Override
                public String toString() {
                    return super.toString() + "(" + this.getScoreboardName() + " at " + this.getX() + "," + this.getY() + "," + this.getZ() + ")";
                }

                @Override
                public boolean isImmobile() {
                    return super.isImmobile() || (this.connection != null && this.connection.isDisconnected()); // Paper - Fix duplication bugs
                }

                public void reset() {
                    float exp = 0;

                    if (this.keepLevel) { // CraftBukkit - SPIGOT-6687: Only use keepLevel (was pre-set with RULE_KEEPINVENTORY value in PlayerDeathEvent)
                        exp = this.experienceProgress;
                        this.newTotalExp = this.totalExperience;
                        this.newLevel = this.experienceLevel;
                    }

                    this.setHealth(this.getMaxHealth());
                    this.stopUsingItem(); // CraftBukkit - SPIGOT-6682: Clear active item on reset
                    this.setAirSupply(this.getMaxAirSupply()); // Paper - Reset players airTicks on respawn
                    this.setRemainingFireTicks(0);
                    this.fallDistance = 0;
                    this.foodData = new net.minecraft.world.food.FoodData();
                    this.experienceLevel = this.newLevel;
                    this.totalExperience = this.newTotalExp;
                    this.experienceProgress = 0;
                    this.deathTime = 0;
                    this.setStingerCount(0);
                    this.removeStingerTime = 0;
                    this.setArrowCount(0, true); // CraftBukkit - ArrowBodyCountChangeEvent
                    this.removeArrowTime = 0;
                    this.removeAllEffects(org.bukkit.event.entity.EntityPotionEffectEvent.Cause.DEATH);
                    this.effectsDirty = true;
                    this.containerMenu = this.inventoryMenu;
                    this.lastHurtByPlayer = null;
                    this.lastHurtByMob = null;
                    this.combatTracker = new net.minecraft.world.damagesource.CombatTracker(this);
                    this.lastSentExp = -1;
                    if (this.keepLevel) { // CraftBukkit - SPIGOT-6687: Only use keepLevel (was pre-set with RULE_KEEPINVENTORY value in PlayerDeathEvent)
                        this.experienceProgress = exp;
                    } else {
                        this.giveExperiencePoints(this.newExp);
                    }
                    this.keepLevel = false;
                    this.setDeltaMovement(0, 0, 0); // CraftBukkit - SPIGOT-6948: Reset velocity on death
                    this.skipDropExperience = false; // CraftBukkit - SPIGOT-7462: Reset experience drop skip, so that further deaths drop xp
                }

                @Override
                public org.bukkit.craftbukkit.entity.CraftPlayer getBukkitEntity() {
                    return (org.bukkit.craftbukkit.entity.CraftPlayer) super.getBukkitEntity();
                }
                // CraftBukkit end
            """);
        } else {
            source.insert("after ServerPlayer/SavedPosition", """

                // CraftBukkit start - Add per-player time and weather.
                public long timeOffset = 0;
                public boolean relativeTime = true;

                public long getPlayerTime() {
                    if (this.relativeTime) {
                        // Adds timeOffset to the current server time.
                        return this.level().getDefaultClockTime() + this.timeOffset;
                    } else {
                        // Adds timeOffset to the beginning of this day.
                        return this.level().getDefaultClockTime() - (this.level().getDefaultClockTime() % net.minecraft.SharedConstants.TICKS_PER_GAME_DAY) + this.timeOffset;
                    }
                }

                public org.bukkit.@Nullable WeatherType weatherType = null;

                public void setPlayerWeather(org.bukkit.WeatherType type, boolean plugin) {
                    if (!plugin && this.weatherType != null) {
                        return;
                    }

                    if (plugin) {
                        this.weatherType = type;
                    }

                    if (type == org.bukkit.WeatherType.DOWNFALL) {
                        this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.STOP_RAINING, 0));
                    } else {
                        this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.START_RAINING, 0));
                    }
                }

                private float pluginRainPosition;
                private float pluginRainPositionPrevious;

                public void updateWeather(float oldRain, float newRain, float oldThunder, float newThunder) {
                    if (this.weatherType == null) {
                        // Vanilla
                        if (oldRain != newRain) {
                            this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, newRain));
                        }
                    } else {
                        // Plugin
                        if (this.pluginRainPositionPrevious != this.pluginRainPosition) {
                            this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, this.pluginRainPosition));
                        }
                    }

                    if (oldThunder != newThunder) {
                        if (this.weatherType == org.bukkit.WeatherType.DOWNFALL || this.weatherType == null) {
                            this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, newThunder));
                        } else {
                            this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, 0));
                        }
                    }
                }

                public void tickWeather() {
                    if (this.weatherType == null) return;

                    this.pluginRainPositionPrevious = this.pluginRainPosition;
                    if (this.weatherType == org.bukkit.WeatherType.DOWNFALL) {
                        this.pluginRainPosition += 0.01F;
                    } else {
                        this.pluginRainPosition -= 0.01F;
                    }

                    this.pluginRainPosition = Math.clamp(this.pluginRainPosition, 0.0F, 1.0F);
                }

                public void resetPlayerWeather() {
                    this.weatherType = null;
                    this.setPlayerWeather(this.level().isRaining() ? org.bukkit.WeatherType.DOWNFALL : org.bukkit.WeatherType.CLEAR, false);
                }

                @Override
                public String toString() {
                    return super.toString() + "(" + this.getScoreboardName() + " at " + this.getX() + "," + this.getY() + "," + this.getZ() + ")";
                }

                @Override
                public boolean isImmobile() {
                    return super.isImmobile() || (this.connection != null && this.connection.isDisconnected()); // Paper - Fix duplication bugs
                }

                public void reset() {
                    float exp = 0;

                    if (this.keepLevel) { // CraftBukkit - SPIGOT-6687: Only use keepLevel (was pre-set with RULE_KEEPINVENTORY value in PlayerDeathEvent)
                        exp = this.experienceProgress;
                        this.newTotalExp = this.totalExperience;
                        this.newLevel = this.experienceLevel;
                    }

                    this.setHealth(this.getMaxHealth());
                    this.stopUsingItem(); // CraftBukkit - SPIGOT-6682: Clear active item on reset
                    this.setAirSupply(this.getMaxAirSupply()); // Paper - Reset players airTicks on respawn
                    this.setRemainingFireTicks(0);
                    this.fallDistance = 0;
                    this.foodData = new net.minecraft.world.food.FoodData();
                    this.experienceLevel = this.newLevel;
                    this.totalExperience = this.newTotalExp;
                    this.experienceProgress = 0;
                    this.deathTime = 0;
                    this.setStingerCount(0);
                    this.removeStingerTime = 0;
                    this.setArrowCount(0, true); // CraftBukkit - ArrowBodyCountChangeEvent
                    this.removeArrowTime = 0;
                    this.removeAllEffects(org.bukkit.event.entity.EntityPotionEffectEvent.Cause.DEATH);
                    this.effectsDirty = true;
                    this.containerMenu = this.inventoryMenu;
                    this.lastHurtByPlayer = null;
                    this.lastHurtByMob = null;
                    this.combatTracker = new net.minecraft.world.damagesource.CombatTracker(this);
                    this.lastSentExp = -1;
                    if (this.keepLevel) { // CraftBukkit - SPIGOT-6687: Only use keepLevel (was pre-set with RULE_KEEPINVENTORY value in PlayerDeathEvent)
                        this.experienceProgress = exp;
                    } else {
                        this.giveExperiencePoints(this.newExp);
                    }
                    this.keepLevel = false;
                    this.setDeltaMovement(0, 0, 0); // CraftBukkit - SPIGOT-6948: Reset velocity on death
                    this.skipDropExperience = false; // CraftBukkit - SPIGOT-7462: Reset experience drop skip, so that further deaths drop xp
                }

                @Override
                public org.bukkit.craftbukkit.entity.CraftPlayer getBukkitEntity() {
                    return (org.bukkit.craftbukkit.entity.CraftPlayer) super.getBukkitEntity();
                }
                // CraftBukkit end
            """);
        }
    }
}
