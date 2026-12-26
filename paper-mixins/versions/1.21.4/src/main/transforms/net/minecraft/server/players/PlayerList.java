package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PlayerList/players", """
            public final List<ServerPlayer> players = new java.util.concurrent.CopyOnWriteArrayList(); // CraftBukkit - ArrayList -> CopyOnWriteArrayList: Iterator safety
        """);
        source.replace("before PlayerList/stats", "after PlayerList/advancements", """
            // CraftBukkit start
            // private final Map<UUID, ServerStatsCounter> stats = Maps.newHashMap();
            // private final Map<UUID, PlayerAdvancements> advancements = Maps.newHashMap();
            // CraftBukkit end
        """);
        source.insert("before PlayerList/<init>(MinecraftServer, LayeredRegistryAccess<RegistryLayer>, PlayerDataStorage, int)", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.CraftServer cserver;
            private final Map<String,ServerPlayer> playersByName = new java.util.HashMap<>();
            public @Nullable String collideRuleTeamName; // Paper - Configurable player collision

        """);
        source.insert("head PlayerList/<init>(MinecraftServer, LayeredRegistryAccess<RegistryLayer>, PlayerDataStorage, int)", """
                this.cserver = server.server = new org.bukkit.craftbukkit.CraftServer((net.minecraft.server.dedicated.DedicatedServer) server, this);
                server.console = new com.destroystokyo.paper.console.TerminalConsoleCommandSender(); // Paper
                // CraftBukkit end
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)", """
            abstract public void loadAndSaveFiles(); // Paper - fix converting txt to json file; moved from DedicatedPlayerList constructor

        """);
        source.insert("head PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)", """
                player.isRealPlayer = true; // Paper
                player.loginTime = System.currentTimeMillis(); // Paper - Replace OfflinePlayer#getLastPlayed
        """);
        source.replace("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/resourceKey", "after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/use NbtOps", """
                // CraftBukkit start - Better rename detection
                if (optional.isPresent()) {
                    CompoundTag nbttagcompound = optional.get();
                    if (nbttagcompound.contains("bukkit")) {
                        CompoundTag bukkit = nbttagcompound.getCompound("bukkit");
                        string = bukkit.contains("lastKnownName", 8) ? bukkit.getString("lastKnownName") : string;
                    }
                }
                // CraftBukkit end
                // Paper start - move logic in Entity to here, to use bukkit supplied world UUID & reset to main world spawn if no valid world is found
                ResourceKey<Level> resourceKey = null; // Paper
                boolean[] invalidPlayerWorld = {false};
                bukkitData: if (optional.isPresent()) {
                    // The main way for bukkit worlds to store the world is the world UUID despite mojang adding custom worlds
                    final org.bukkit.World bWorld;
                    if (optional.get().contains("WorldUUIDMost") && optional.get().contains("WorldUUIDLeast")) {
                        bWorld = org.bukkit.Bukkit.getServer().getWorld(new UUID(optional.get().getLong("WorldUUIDMost"), optional.get().getLong("WorldUUIDLeast")));
                    } else if (optional.get().contains("world", net.minecraft.nbt.Tag.TAG_STRING)) { // Paper - legacy bukkit world name
                        bWorld = org.bukkit.Bukkit.getServer().getWorld(optional.get().getString("world"));
                    } else {
                        break bukkitData; // if neither of the bukkit data points exist, proceed to the vanilla migration section
                    }
                    if (bWorld != null) {
                        resourceKey = ((org.bukkit.craftbukkit.CraftWorld) bWorld).getHandle().dimension();
                    } else {
                        resourceKey = Level.OVERWORLD;
                        invalidPlayerWorld[0] = true;
                    }
                }
                if (resourceKey == null) { // only run the vanilla logic if we haven't found a world from the bukkit data
                // Below is the vanilla way of getting the dimension, this is for migration from vanilla servers
                resourceKey = optional.<ResourceKey<Level>>flatMap(
                        compoundTag -> {
                            com.mojang.serialization.DataResult<ResourceKey<Level>> dataResult = DimensionType.parseLegacy(new Dynamic<>(NbtOps.INSTANCE, compoundTag.get("Dimension")));
                            final Optional<ResourceKey<Level>> result = dataResult.resultOrPartial(LOGGER::error);
                            invalidPlayerWorld[0] = result.isEmpty(); // reset to main world spawn if no valid world is found
                            return result;
                        }
        """);
        source.replace("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/access OVERWORLD", "after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/resourceKey", """
                    .orElse(Level.OVERWORLD); // revert to vanilla default main world, this isn't an "invalid world" since no player data existed
                }
                // Paper end
        """);
        source.insert("after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call overworld", """
                    invalidPlayerWorld[0] = true; // Paper - reset to main world if no world with parsed value is found
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call setServerLevel", """
                // Paper start - Entity#getEntitySpawnReason
                if (optional.isEmpty()) {
                    player.spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT; // set Player SpawnReason to DEFAULT on first login
                    // Paper start - reset to main world spawn if first spawn or invalid world
                }
                if (optional.isEmpty() || invalidPlayerWorld[0]) {
                    // Paper end - reset to main world spawn if first spawn or invalid world
                    player.moveTo(player.adjustSpawnLocation(serverLevel, serverLevel.getSharedSpawnPos()).getBottomCenter(), serverLevel.getSharedSpawnAngle(), 0.0F); // Paper - MC-200092 - fix first spawn pos yaw being ignored
                }
                // Paper end - Entity#getEntitySpawnReason
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call info", """
                // Spigot start - spawn location event
                org.bukkit.entity.Player spawnPlayer = player.getBukkitEntity();
                org.spigotmc.event.player.PlayerSpawnLocationEvent ev = new org.spigotmc.event.player.PlayerSpawnLocationEvent(spawnPlayer, spawnPlayer.getLocation());
                this.cserver.getPluginManager().callEvent(ev);

                org.bukkit.Location loc = ev.getSpawnLocation();
                serverLevel = ((org.bukkit.craftbukkit.CraftWorld) loc.getWorld()).getHandle();

                player.spawnIn(serverLevel);
                // Paper start - set raw so we aren't fully joined to the world (not added to chunk or world)
                player.setPosRaw(loc.getX(), loc.getY(), loc.getZ());
                player.setRot(loc.getYaw(), loc.getPitch());
                // Paper end - set raw so we aren't fully joined to the world
                // Spigot end
                // LOGGER.info( // CraftBukkit - Moved message to after join
                //     "{}[{}] logged in with entity id {} at ({}, {}, {})",
                //     player.getName().getString(),
                //     loggableAddress,
                //     player.getId(),
                //     player.getX(),
                //     player.getY(),
                //     player.getZ()
                // );
        """);
        source.replace("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/access viewDistance", "after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/access simulationDistance", """
                        serverLevel.spigotConfig.viewDistance,// Spigot - view distance
                        serverLevel.spigotConfig.simulationDistance,
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call getDifficulty", """
                player.getBukkitEntity().sendSupportedChannels(); // CraftBukkit
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/access YELLOW", """
                // CraftBukkit start
                mutableComponent.withStyle(ChatFormatting.YELLOW);
                Component joinMessage = mutableComponent; // Paper - Adventure
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/access connection", """
                // player.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(this.players)); // CraftBukkit - replaced with loop below
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call put", """
                this.playersByName.put(player.getScoreboardName().toLowerCase(java.util.Locale.ROOT), player); // Spigot
        """);
        source.replace("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call of", "after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call sendLevelInfo", """
                // this.broadcastAll(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(player))); // CraftBukkit - replaced with loop below
                // Paper start - Fire PlayerJoinEvent when Player is actually ready; correctly register player BEFORE PlayerJoinEvent, so the entity is valid and doesn't require tick delay hacks
                player.supressTrackerForLogin = true;
        """);
        source.replace("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call onPlayerConnect", "after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call sendActivePlayerEffects", """
                this.server.getCustomBossEvents().onPlayerConnect(player); // see commented out section below serverLevel.addPlayerJoin(player);
                // Paper end - Fire PlayerJoinEvent when Player is actually ready
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call initInventoryMenu", """
                // CraftBukkit start
                org.bukkit.craftbukkit.entity.CraftPlayer bukkitPlayer = player.getBukkitEntity();

                // Ensure that player inventory is populated with its viewer
                player.containerMenu.transferTo(player.containerMenu, bukkitPlayer);

                org.bukkit.event.player.PlayerJoinEvent playerJoinEvent = new org.bukkit.event.player.PlayerJoinEvent(bukkitPlayer, io.papermc.paper.adventure.PaperAdventure.asAdventure(mutableComponent)); // Paper - Adventure
                this.cserver.getPluginManager().callEvent(playerJoinEvent);

                if (!player.connection.isAcceptingMessages()) {
                    return;
                }

                final net.kyori.adventure.text.Component jm = playerJoinEvent.joinMessage();

                if (jm != null && !jm.equals(net.kyori.adventure.text.Component.empty())) { // Paper - Adventure
                    joinMessage = io.papermc.paper.adventure.PaperAdventure.asVanilla(jm); // Paper - Adventure
                    this.server.getPlayerList().broadcastSystemMessage(joinMessage, false); // Paper - Adventure
                }
                // CraftBukkit end

                // CraftBukkit start - sendAll above replaced with this loop
                ClientboundPlayerInfoUpdatePacket packet = ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(player)); // Paper - Add Listing API for Player

                final List<ServerPlayer> onlinePlayers = Lists.newArrayListWithExpectedSize(this.players.size() - 1); // Paper - Use single player info update packet on join
                for (int i = 0; i < this.players.size(); ++i) {
                    ServerPlayer entityplayer1 = (ServerPlayer) this.players.get(i);

                    if (entityplayer1.getBukkitEntity().canSee(bukkitPlayer)) {
                        // Paper start - Add Listing API for Player
                        if (entityplayer1.getBukkitEntity().isListed(bukkitPlayer)) {
                        // Paper end - Add Listing API for Player
                        entityplayer1.connection.send(packet);
                        // Paper start - Add Listing API for Player
                        } else {
                            entityplayer1.connection.send(ClientboundPlayerInfoUpdatePacket.createSinglePlayerInitializing(player, false));
                        }
                        // Paper end - Add Listing API for Player
                    }

                    if (entityplayer1 == player || !bukkitPlayer.canSee(entityplayer1.getBukkitEntity())) { // Paper - Use single player info update packet on join; Don't include joining player
                        continue;
                    }

                    onlinePlayers.add(entityplayer1); // Paper - Use single player info update packet on join
                }
                // Paper start - Use single player info update packet on join
                if (!onlinePlayers.isEmpty()) {
                    player.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(onlinePlayers, player)); // Paper - Add Listing API for Player
                }
                // Paper end - Use single player info update packet on join
                player.sentListPacket = true;
                player.supressTrackerForLogin = false; // Paper - Fire PlayerJoinEvent when Player is actually ready
                ((ServerLevel)player.level()).getChunkSource().chunkMap.addEntity(player); // Paper - Fire PlayerJoinEvent when Player is actually ready; track entity now
                // CraftBukkit end

                //player.refreshEntityData(player); // CraftBukkit - BungeeCord#2321, send complete data to self on spawn // Paper - THIS IS NOT NEEDED ANYMORE

                this.sendLevelInfo(player, serverLevel);

                // CraftBukkit start - Only add if the player wasn't moved in the event
                if (player.level() == serverLevel && !serverLevel.players().contains(player)) {
                    serverLevel.addNewPlayer(player);
                    this.server.getCustomBossEvents().onPlayerConnect(player);
                }

                serverLevel = player.serverLevel(); // CraftBukkit - Update in case join event changed it
                // CraftBukkit end
                this.sendActivePlayerEffects(player);
                // Paper - move loading pearls / parent vehicle up
        """);
        source.insert("tail PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)", """
                // CraftBukkit - Moved from above, added world
                // Paper start - Configurable player collision; Add to collideRule team if needed
                final net.minecraft.world.scores.Scoreboard scoreboard = this.getServer().getLevel(Level.OVERWORLD).getScoreboard();
                final PlayerTeam collideRuleTeam = scoreboard.getPlayerTeam(this.collideRuleTeamName);
                if (this.collideRuleTeamName != null && collideRuleTeam != null && player.getTeam() == null) {
                    scoreboard.addPlayerToTeam(player.getScoreboardName(), collideRuleTeam);
                }
                // Paper end - Configurable player collision
                PlayerList.LOGGER.info("{}[{}] logged in with entity id {} at ([{}]{}, {}, {})", player.getName().getString(), loggableAddress, player.getId(), serverLevel.serverLevelData.getLevelName(), player.getX(), player.getY(), player.getZ());
                // Paper start - Send empty chunk, so players aren't stuck in the world loading screen with our chunk system not sending chunks when dead
                if (player.isDeadOrDying()) {
                    net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> plains = serverLevel.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME)
                            .getOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS);
                    player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket(
                            new net.minecraft.world.level.chunk.EmptyLevelChunk(serverLevel, player.chunkPosition(), plains),
                            serverLevel.getLightEngine(), (java.util.BitSet)null, (java.util.BitSet) null, true) // Paper - Anti-Xray
                    );
                }
                // Paper end - Send empty chunk
        """);
        source.insert("head PlayerList/addWorldborderListener(ServerLevel)", """
                if (this.playerIo != null) return; // CraftBukkit
        """);
        source.replace("head PlayerList/addWorldborderListener(ServerLevel)/anonymous/onBorderSizeSet(WorldBorder, double)/block", "tail PlayerList/addWorldborderListener(ServerLevel)/anonymous/onBorderSizeSet(WorldBorder, double)", """
                        PlayerList.this.broadcastAll(new ClientboundSetBorderSizePacket(border), border.world); // CraftBukkit
        """);
        source.replace("head PlayerList/addWorldborderListener(ServerLevel)/anonymous/onBorderSizeLerping(WorldBorder, double, double, long)/block", "tail PlayerList/addWorldborderListener(ServerLevel)/anonymous/onBorderSizeLerping(WorldBorder, double, double, long)", """
                        PlayerList.this.broadcastAll(new ClientboundSetBorderLerpSizePacket(border), border.world); // CraftBukkit
        """);
        source.replace("head PlayerList/addWorldborderListener(ServerLevel)/anonymous/onBorderCenterSet(WorldBorder, double, double)/block", "tail PlayerList/addWorldborderListener(ServerLevel)/anonymous/onBorderCenterSet(WorldBorder, double, double)", """
                        PlayerList.this.broadcastAll(new ClientboundSetBorderCenterPacket(border), border.world); // CraftBukkit
        """);
        source.replace("head PlayerList/addWorldborderListener(ServerLevel)/anonymous/onBorderSetWarningTime(WorldBorder, int)/block", "tail PlayerList/addWorldborderListener(ServerLevel)/anonymous/onBorderSetWarningTime(WorldBorder, int)", """
                        PlayerList.this.broadcastAll(new ClientboundSetBorderWarningDelayPacket(border), border.world); // CraftBukkit
        """);
        source.replace("head PlayerList/addWorldborderListener(ServerLevel)/anonymous/onBorderSetWarningBlocks(WorldBorder, int)/block", "tail PlayerList/addWorldborderListener(ServerLevel)/anonymous/onBorderSetWarningBlocks(WorldBorder, int)", """
                        PlayerList.this.broadcastAll(new ClientboundSetBorderWarningDistancePacket(border), border.world); // CraftBukkit
        """);
        source.insert("head PlayerList/save(ServerPlayer)", """
                if (!player.getBukkitEntity().isPersistent()) return; // CraftBukkit
                player.lastSave = MinecraftServer.currentTick; // Paper - Incremental chunk and player saving
        """);
        source.replace("PlayerList/save(ServerPlayer)/access stats", """
                ServerStatsCounter serverStatsCounter = player.getStats(); // CraftBukkit
        """);
        source.replace("PlayerList/save(ServerPlayer)/playerAdvancements", """
                PlayerAdvancements playerAdvancements = player.getAdvancements(); // CraftBukkit
        """);
        source.replace("before PlayerList/remove(ServerPlayer)", "after PlayerList/remove(ServerPlayer)/player", """
            public net.kyori.adventure.text.Component remove(ServerPlayer player) { // CraftBukkit - return string // Paper - return Component
                // Paper start - Fix kick event leave message not being sent
                return this.remove(player, net.kyori.adventure.text.Component.translatable("multiplayer.player.left", net.kyori.adventure.text.format.NamedTextColor.YELLOW, io.papermc.paper.configuration.GlobalConfiguration.get().messages.useDisplayNameInQuitMessage ? player.getBukkitEntity().displayName() : io.papermc.paper.adventure.PaperAdventure.asAdventure(player.getDisplayName())));
            }
            public net.kyori.adventure.text.Component remove(ServerPlayer player, net.kyori.adventure.text.Component leaveMessage) {
                // Paper end - Fix kick event leave message not being sent
        """);
        source.insert("before PlayerList/remove(ServerPlayer)/call save", """
                // CraftBukkit start - Quitting must be before we do final save of data, in case plugins need to modify it
                // See SPIGOT-5799, SPIGOT-6145
                if (player.containerMenu != player.inventoryMenu) {
                    player.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.DISCONNECT); // Paper - Inventory close reason
                }

                org.bukkit.event.player.PlayerQuitEvent playerQuitEvent = new org.bukkit.event.player.PlayerQuitEvent(player.getBukkitEntity(), leaveMessage, player.quitReason); // Paper - Adventure & Add API for quit reason
                this.cserver.getPluginManager().callEvent(playerQuitEvent);
                player.getBukkitEntity().disconnect(playerQuitEvent.getQuitMessage());

                if (this.server.isSameThread()) player.doTick(); // SPIGOT-924 // Paper - Improved watchdog support; don't tick during emergency shutdowns
                // CraftBukkit end

                // Paper start - Configurable player collision; Remove from collideRule team if needed
                if (this.collideRuleTeamName != null) {
                    final net.minecraft.world.scores.Scoreboard scoreBoard = this.server.getLevel(Level.OVERWORLD).getScoreboard();
                    final PlayerTeam team = scoreBoard.getPlayersTeam(this.collideRuleTeamName);
                    if (player.getTeam() == team && team != null) {
                        scoreBoard.removePlayerFromTeam(player.getScoreboardName(), team);
                    }
                }
                // Paper end - Configurable player collision

                // Paper - Drop carried item when player has disconnected
                if (!player.containerMenu.getCarried().isEmpty()) {
                    net.minecraft.world.item.ItemStack carried = player.containerMenu.getCarried();
                    player.containerMenu.setCarried(net.minecraft.world.item.ItemStack.EMPTY);
                    player.drop(carried, false);
                }
                // Paper end - Drop carried item when player has disconnected
        """);
        source.replace("PlayerList/remove(ServerPlayer)/entity", """
                        rootVehicle.getPassengersAndSelf().forEach(entity -> {
                            // Paper start - Fix villager boat exploit
                            if (entity instanceof net.minecraft.world.entity.npc.AbstractVillager villager) {
                                final net.minecraft.world.entity.player.Player human = villager.getTradingPlayer();
                                if (human != null) {
                                    villager.setTradingPlayer(null);
                                }
                            }
                            // Paper end - Fix villager boat exploit
                            entity.setRemoved(Entity.RemovalReason.UNLOADED_WITH_PLAYER, org.bukkit.event.entity.EntityRemoveEvent.Cause.PLAYER_QUIT); // CraftBukkit - add Bukkit remove cause
                        });
        """);
        source.replace("PlayerList/remove(ServerPlayer)/use thrownEnderpearl", """
                    // Paper start - Allow using old ender pearl behavior
                    if (!thrownEnderpearl.level().paperConfig().misc.legacyEnderPearlBehavior) {
                        thrownEnderpearl.setRemoved(Entity.RemovalReason.UNLOADED_WITH_PLAYER, org.bukkit.event.entity.EntityRemoveEvent.Cause.PLAYER_QUIT); // CraftBukkit - add Bukkit remove cause
                    } else {
                        thrownEnderpearl.cachedOwner = null;
                    }
                    // Paper end - Allow using old ender pearl behavior
        """);
        source.insert("before PlayerList/remove(ServerPlayer)/call stopListening", """
                player.retireScheduler(); // Paper - Folia schedulers
        """);
        source.insert("before PlayerList/remove(ServerPlayer)/access server", """
                this.playersByName.remove(player.getScoreboardName().toLowerCase(java.util.Locale.ROOT)); // Spigot
        """);
        source.replace("before PlayerList/remove(ServerPlayer)/access stats", "after PlayerList/remove(ServerPlayer)/access advancements", """
                    // CraftBukkit start
                    // this.stats.remove(uuid);
                    // this.advancements.remove(uuid);
                    // CraftBukkit end
        """);
        source.replace("before PlayerList/remove(ServerPlayer)/call of", "tail PlayerList/remove(ServerPlayer)", """
                // CraftBukkit start
                // this.broadcastAll(new ClientboundPlayerInfoRemovePacket(List.of(player.getUUID())));
                ClientboundPlayerInfoRemovePacket packet = new ClientboundPlayerInfoRemovePacket(List.of(player.getUUID()));
                for (int i = 0; i < this.players.size(); i++) {
                    ServerPlayer otherPlayer = (ServerPlayer) this.players.get(i);

                    if (otherPlayer.getBukkitEntity().canSee(player.getBukkitEntity())) {
                        otherPlayer.connection.send(packet);
                    } else {
                        otherPlayer.getBukkitEntity().onEntityRemove(player);
                    }
                }
                // This removes the scoreboard (and player reference) for the specific player in the manager
                this.cserver.getScoreboardManager().removePlayer(player.getBukkitEntity());
                // CraftBukkit end
                return playerQuitEvent.quitMessage(); // Paper - Adventure
        """);
        source.replace("before PlayerList/canPlayerLogin(SocketAddress, GameProfile)", "after PlayerList/canPlayerLogin(SocketAddress, GameProfile)/userBanListEntry", """
            // CraftBukkit start - Whole method, SocketAddress to LoginListener, added hostname to signature, return EntityPlayer
            public ServerPlayer canPlayerLogin(net.minecraft.server.network.ServerLoginPacketListenerImpl loginlistener, GameProfile gameProfile) {
                // if (this.bans.isBanned(gameProfile)) {
                //     UserBanListEntry userBanListEntry = this.bans.get(gameProfile);
                // Moved from processLogin
                UUID uuid = gameProfile.getId();
                List<ServerPlayer> list = Lists.newArrayList();

                ServerPlayer entityplayer;

                for (int i = 0; i < this.players.size(); ++i) {
                    entityplayer = (ServerPlayer) this.players.get(i);
                    if (entityplayer.getUUID().equals(uuid) || (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.isProxyOnlineMode() && entityplayer.getGameProfile().getName().equalsIgnoreCase(gameProfile.getName()))) { // Paper - validate usernames
                        list.add(entityplayer);
                    }
                }

                java.util.Iterator iterator = list.iterator();

                while (iterator.hasNext()) {
                    entityplayer = (ServerPlayer) iterator.next();
                    this.save(entityplayer); // CraftBukkit - Force the player's inventory to be saved
                    entityplayer.connection.disconnect(Component.translatable("multiplayer.disconnect.duplicate_login"), org.bukkit.event.player.PlayerKickEvent.Cause.DUPLICATE_LOGIN); // Paper - kick event cause
                }

                // Instead of kicking then returning, we need to store the kick reason
                // in the event, check with plugins to see if it's ok, and THEN kick
                // depending on the outcome.
                SocketAddress socketAddress = loginlistener.connection.getRemoteAddress();

                ServerPlayer entity = new ServerPlayer(this.server, this.server.getLevel(Level.OVERWORLD), gameProfile, ClientInformation.createDefault());
                entity.transferCookieConnection = loginlistener;
                org.bukkit.entity.Player player = entity.getBukkitEntity();
                org.bukkit.event.player.PlayerLoginEvent event = new org.bukkit.event.player.PlayerLoginEvent(player, loginlistener.connection.hostname, ((java.net.InetSocketAddress) socketAddress).getAddress(), ((java.net.InetSocketAddress) loginlistener.connection.channel.remoteAddress()).getAddress());

                // Paper start - Fix MC-158900
                UserBanListEntry userBanListEntry;
                if (this.bans.isBanned(gameProfile) && (userBanListEntry = this.bans.get(gameProfile)) != null) {
                    // Paper end - Fix MC-158900
        """);
        source.replace("before PlayerList/canPlayerLogin(SocketAddress, GameProfile)/return [1/4]", "before PlayerList/canPlayerLogin(SocketAddress, GameProfile)/ipBanListEntry", """
                    // return mutableComponent;
                    event.disallow(org.bukkit.event.player.PlayerLoginEvent.Result.KICK_BANNED, io.papermc.paper.adventure.PaperAdventure.asAdventure(mutableComponent)); // Paper - Adventure
                } else if (!this.isWhiteListed(gameProfile, event)) { // Paper - ProfileWhitelistVerifyEvent
                    // return Component.translatable("multiplayer.disconnect.not_whitelisted");
                    //event.disallow(PlayerLoginEvent.Result.KICK_WHITELIST, net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(org.spigotmc.SpigotConfig.whitelistMessage)); // Spigot // Paper - Adventure - moved to isWhitelisted
                } else if (this.ipBans.isBanned(socketAddress) && getIpBans().get(socketAddress) != null && !this.getIpBans().get(socketAddress).hasExpired()) { // Paper - fix NPE with temp ip bans
        """);
        source.replace("before PlayerList/canPlayerLogin(SocketAddress, GameProfile)/return [3/4]", "tail PlayerList/canPlayerLogin(SocketAddress, GameProfile)/block [5/7]", """
                    // return mutableComponent;
                    event.disallow(org.bukkit.event.player.PlayerLoginEvent.Result.KICK_BANNED, io.papermc.paper.adventure.PaperAdventure.asAdventure(mutableComponent)); // Paper - Adventure
        """);
        source.replace("before PlayerList/canPlayerLogin(SocketAddress, GameProfile)/call size", "tail PlayerList/disconnectAllPlayersWithProfile(GameProfile)/block [3/5]", """
                    // return this.players.size() >= this.maxPlayers && !this.canBypassPlayerLimit(gameProfile)
                    //     ? Component.translatable("multiplayer.disconnect.server_full")
                    //     : null;
                    if (this.players.size() >= this.maxPlayers && !this.canBypassPlayerLimit(gameProfile)) {
                        event.disallow(org.bukkit.event.player.PlayerLoginEvent.Result.KICK_FULL, net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(org.spigotmc.SpigotConfig.serverFullMessage)); // Spigot // Paper - Adventure
        """);
        source.replace("after PlayerList/disconnectAllPlayersWithProfile(GameProfile)/block [2/5]", "tail PlayerList/disconnectAllPlayersWithProfile(GameProfile)/block [4/5]", """
                this.cserver.getPluginManager().callEvent(event);
                if (event.getResult() != org.bukkit.event.player.PlayerLoginEvent.Result.ALLOWED) {
                    loginlistener.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.kickMessage())); // Paper - Adventure
                    return null;
        """);
        source.insert("after PlayerList/disconnectAllPlayersWithProfile(GameProfile)/if [2/2]", """
                return entity;
            }
        """);
        source.replace("before PlayerList/disconnectAllPlayersWithProfile(GameProfile)/serverPlayer2", "after PlayerList/disconnectAllPlayersWithProfile(GameProfile)/block [5/5]", """
            // CraftBukkit start - added EntityPlayer
            public ServerPlayer getPlayerForLogin(GameProfile gameProfile, ClientInformation clientInformation, ServerPlayer player) {
                player.updateOptions(clientInformation);
                return player;
                // CraftBukkit end
            }
        """);
        source.replace("before PlayerList/disconnectAllPlayersWithProfile(GameProfile)/return", "tail PlayerList/disconnectAllPlayersWithProfile(GameProfile)", """
            public boolean disconnectAllPlayersWithProfile(GameProfile gameProfile, ServerPlayer player) { // CraftBukkit - added ServerPlayer
                // CraftBukkit start - Moved up
                // UUID id = gameProfile.getId();
                // Set<ServerPlayer> set = Sets.newIdentityHashSet();
                //
                // for (ServerPlayer serverPlayer : this.players) {
                //     if (serverPlayer.getUUID().equals(id)) {
                //         set.add(serverPlayer);
                //     }
                // }
                //
                // ServerPlayer serverPlayer1 = this.playersByUUID.get(gameProfile.getId());
                // if (serverPlayer1 != null) {
                //     set.add(serverPlayer1);
                // }
                //
                // for (ServerPlayer serverPlayer2 : set) {
                //     serverPlayer2.connection.disconnect(DUPLICATE_LOGIN_DISCONNECT_MESSAGE);
                // }
                //
                // return !set.isEmpty();
                return player == null;
                // CraftBukkit end
        """);
        source.replace("before PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)", "after PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/player", """
            // CraftBukkit start
            public ServerPlayer respawn(ServerPlayer player, boolean keepInventory, Entity.RemovalReason reason, org.bukkit.event.player.PlayerRespawnEvent.RespawnReason eventReason) {
                return this.respawn(player, keepInventory, reason, eventReason, null);
            }
            public ServerPlayer respawn(ServerPlayer player, boolean keepInventory, Entity.RemovalReason reason, org.bukkit.event.player.PlayerRespawnEvent.RespawnReason eventReason, org.bukkit.Location location) {
                player.stopRiding(); // CraftBukkit
        """);
        source.insert("before PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/use reason", """
                this.playersByName.remove(player.getScoreboardName().toLowerCase(java.util.Locale.ROOT)); // Spigot
        """);
        source.replace("before PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/access DO_NOTHING", "after PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/serverPlayer", """
                // TeleportTransition teleportTransition = player.findRespawnPositionAndUseSpawnBlock(!keepInventory, TeleportTransition.DO_NOTHING);
                // ServerLevel level = teleportTransition.newLevel();
                // ServerPlayer serverPlayer = new ServerPlayer(this.server, level, player.getGameProfile(), player.clientInformation());
                ServerPlayer serverPlayer = player;
                Level fromWorld = player.level();
                player.wonGame = false;
                // CraftBukkit end
        """);
        source.replace("after PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/call getMainArm", "after PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/if [1/4]", """
                // CraftBukkit - not required, just copies old location into reused entity
                // if (!teleportTransition.missingRespawnBlock()) {
                //     serverPlayer.copyRespawnPosition(player);
                // }
        """);
        source.replace("after PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/enhanced_for_loop", "before PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/vec3", """
                // Paper start - Add PlayerPostRespawnEvent
                boolean isBedSpawn = false;
                boolean isRespawn = false;
                // Paper end - Add PlayerPostRespawnEvent

                // CraftBukkit start - fire PlayerRespawnEvent
                TeleportTransition teleportTransition;
                if (location == null) {
                    teleportTransition = player.findRespawnPositionAndUseSpawnBlock(!keepInventory, TeleportTransition.DO_NOTHING, eventReason);

                    if (!keepInventory) player.reset(); // SPIGOT-4785
                   // Paper start - Add PlayerPostRespawnEvent
                   if (teleportTransition == null) return player; // Early exit, mirrors belows early return for disconnected players in respawn event
                   isRespawn = true;
                   location = org.bukkit.craftbukkit.util.CraftLocation.toBukkit(teleportTransition.position(), teleportTransition.newLevel().getWorld(), teleportTransition.yRot(), teleportTransition.xRot());
                   // Paper end - Add PlayerPostRespawnEvent
                } else {
                    teleportTransition = new TeleportTransition(((org.bukkit.craftbukkit.CraftWorld) location.getWorld()).getHandle(), org.bukkit.craftbukkit.util.CraftLocation.toVec3D(location), Vec3.ZERO, location.getYaw(), location.getPitch(), TeleportTransition.DO_NOTHING);
                }
                // Spigot start
                if (teleportTransition == null) { // Paper - Add PlayerPostRespawnEvent - diff on change - spigot early returns if respawn pos is null, that is how they handle disconnected player in respawn event
                    return player;
                }
                // Spigot end
                ServerLevel level = teleportTransition.newLevel();
                serverPlayer.spawnIn(level);
                serverPlayer.unsetRemoved();
                serverPlayer.setShiftKeyDown(false);
        """);
        source.replace("PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/access x", """
                serverPlayer.forceSetPositionRotation(vec3.x, vec3.y, vec3.z, teleportTransition.yRot(), teleportTransition.xRot());
                level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.POST_TELEPORT, new net.minecraft.world.level.ChunkPos(net.minecraft.util.Mth.floor(vec3.x()) >> 4, net.minecraft.util.Mth.floor(vec3.z()) >> 4), 1, player.getId()); // Paper - post teleport ticket type
                // CraftBukkit end
        """);
        source.insert("after PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/new ClientboundGameEventPacket", """
                    serverPlayer.setRespawnPosition(null, null, 0f, false, false, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.PLAYER_RESPAWN); // CraftBukkit - SPIGOT-5988: Clear respawn location when obstructed // Paper - PlayerSetSpawnEvent
        """);
        source.replace("PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/call getXRot", """
                // serverPlayer.connection.teleport(serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), serverPlayer.getYRot(), serverPlayer.getXRot());
                serverPlayer.connection.send(new ClientboundSetChunkCacheRadiusPacket(serverLevel.spigotConfig.viewDistance)); // Spigot
                serverPlayer.connection.send(new ClientboundSetSimulationDistancePacket(serverLevel.spigotConfig.simulationDistance)); // Spigot
                serverPlayer.connection.teleport(org.bukkit.craftbukkit.util.CraftLocation.toBukkit(serverPlayer.position(), serverLevel.getWorld(), serverPlayer.getYRot(), serverPlayer.getXRot())); // CraftBukkit
        """);
        source.replace("before PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/call addRespawnedPlayer", "after PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/call initInventoryMenu", """
                if (!serverPlayer.connection.isDisconnected()) {
                    level.addRespawnedPlayer(serverPlayer);
                    this.players.add(serverPlayer);
                    this.playersByName.put(serverPlayer.getScoreboardName().toLowerCase(java.util.Locale.ROOT), serverPlayer); // Spigot
                    this.playersByUUID.put(serverPlayer.getUUID(), serverPlayer);
                }
                // serverPlayer.initInventoryMenu();
        """);
        source.insert("tail PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/block [5/6]", """
                    // Paper start - Add PlayerPostRespawnEvent
                    if (blockState.is(net.minecraft.tags.BlockTags.BEDS) && !teleportTransition.missingRespawnBlock()) {
                        isBedSpawn = true;
                    }
                    // Paper end - Add PlayerPostRespawnEvent
                }
                // Added from changeDimension
                this.sendAllPlayerInfo(player); // Update health, etc...
                player.onUpdateAbilities();
                for (MobEffectInstance mobEffect : player.getActiveEffects()) {
                    player.connection.send(new ClientboundUpdateMobEffectPacket(player.getId(), mobEffect, false)); // blend = false
                }

                // Fire advancement trigger
                player.triggerDimensionChangeTriggers(level);

                // Don't fire on respawn
                if (fromWorld != level) {
                    org.bukkit.event.player.PlayerChangedWorldEvent event = new org.bukkit.event.player.PlayerChangedWorldEvent(player.getBukkitEntity(), fromWorld.getWorld());
                    this.server.server.getPluginManager().callEvent(event);
        """);
        source.insert("before PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/return", """
                // Save player file again if they were disconnected
                if (player.connection.isDisconnected()) {
                    this.save(player);
                }

                // Paper start - Add PlayerPostRespawnEvent
                if (isRespawn) {
                    cserver.getPluginManager().callEvent(new com.destroystokyo.paper.event.player.PlayerPostRespawnEvent(player.getBukkitEntity(), location, isBedSpawn));
                }
                // Paper end - Add PlayerPostRespawnEvent

                // CraftBukkit end

        """);
        source.insert("head PlayerList/sendActiveEffects(LivingEntity, ServerGamePacketListenerImpl)", """
                // Paper start - collect packets
                this.sendActiveEffects(entity, connection::send);
            }
            public void sendActiveEffects(LivingEntity entity, java.util.function.Consumer<Packet<? super net.minecraft.network.protocol.game.ClientGamePacketListener>> packetConsumer) {
                // Paper end - collect packets
        """);
        source.replace("PlayerList/sendActiveEffects(LivingEntity, ServerGamePacketListenerImpl)/call send", """
                    packetConsumer.accept(new ClientboundUpdateMobEffectPacket(entity.getId(), mobEffectInstance, false)); // Paper - collect packets
        """);
        source.insert("head PlayerList/sendPlayerPermissionLevel(ServerPlayer)", """
            // Paper start - avoid recalculating permissions if possible
                this.sendPlayerPermissionLevel(player, true);
            }

            public void sendPlayerPermissionLevel(ServerPlayer player, boolean recalculatePermissions) {
            // Paper end - avoid recalculating permissions if possible
        """);
        source.replace("before PlayerList/sendPlayerPermissionLevel(ServerPlayer)/expression_statement", "tail PlayerList/sendPlayerPermissionLevel(ServerPlayer)", """
                this.sendPlayerPermissionLevel(player, profilePermissions, recalculatePermissions); // Paper - avoid recalculating permissions if possible
        """);
        source.replace("PlayerList/tick()/call of", """
                    // CraftBukkit start
                    for (int i = 0; i < this.players.size(); ++i) {
                        final ServerPlayer target = this.players.get(i);

                        target.connection.send(new ClientboundPlayerInfoUpdatePacket(EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LATENCY), com.google.common.collect.Collections2.filter(this.players, t -> target.getBukkitEntity().canSee(t.getBukkitEntity()))));
                    }
                    // CraftBukkit end
        """);
        source.insert("before PlayerList/broadcastAll(Packet<?>)", """
            // CraftBukkit start - add a world/entity limited version
            public void broadcastAll(Packet packet, net.minecraft.world.entity.player.Player entityhuman) {
                for (int i = 0; i < this.players.size(); ++i) {
                    ServerPlayer entityplayer =  this.players.get(i);
                    if (entityhuman != null && !entityplayer.getBukkitEntity().canSee(entityhuman.getBukkitEntity())) {
                        continue;
                    }
                    ((ServerPlayer) this.players.get(i)).connection.send(packet);
                }
            }

            public void broadcastAll(Packet packet, Level world) {
                for (int i = 0; i < world.players().size(); ++i) {
                    ((ServerPlayer) world.players().get(i)).connection.send(packet);
                }

            }
            // CraftBukkit end

        """);
        source.insert("head PlayerList/sendPlayerPermissionLevel(ServerPlayer, int)", """
                // Paper start - Add sendOpLevel API
                this.sendPlayerPermissionLevel(player, permLevel, true);
            }
            public void sendPlayerPermissionLevel(ServerPlayer player, int permLevel, boolean recalculatePermissions) {
                // Paper end - Add sendOpLevel API
        """);
        source.insert("before PlayerList/sendPlayerPermissionLevel(ServerPlayer, int)/use this", """
                if (recalculatePermissions) { // Paper - Add sendOpLevel API
                player.getBukkitEntity().recalculatePermissions(); // CraftBukkit
        """);
        source.insert("tail PlayerList/sendPlayerPermissionLevel(ServerPlayer, int)", """
                } // Paper - Add sendOpLevel API
        """);
        source.replace("head PlayerList/isWhiteListed(GameProfile)", "tail PlayerList/isWhiteListed(GameProfile)", """
                // Paper start - ProfileWhitelistVerifyEvent
                return this.isWhiteListed(profile, null);
            }
            public boolean isWhiteListed(GameProfile gameprofile, @Nullable org.bukkit.event.player.PlayerLoginEvent loginEvent) {
                boolean isOp = this.ops.contains(gameprofile);
                boolean isWhitelisted = !this.doWhiteList || isOp || this.whitelist.contains(gameprofile);
                final com.destroystokyo.paper.event.profile.ProfileWhitelistVerifyEvent event;

                final net.kyori.adventure.text.Component configuredMessage = net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(org.spigotmc.SpigotConfig.whitelistMessage);
                event = new com.destroystokyo.paper.event.profile.ProfileWhitelistVerifyEvent(com.destroystokyo.paper.profile.CraftPlayerProfile.asBukkitMirror(gameprofile), this.doWhiteList, isWhitelisted, isOp, configuredMessage);
                event.callEvent();
                if (!event.isWhitelisted()) {
                    if (loginEvent != null) {
                        loginEvent.disallow(org.bukkit.event.player.PlayerLoginEvent.Result.KICK_WHITELIST, event.kickMessage() == null ? configuredMessage : event.kickMessage());
                    }
                    return false;
                }
                return true;
                // Paper end - ProfileWhitelistVerifyEvent
        """);
        source.replace("before PlayerList/getPlayerByName(String)/size", "tail PlayerList/getPlayerByName(String)", """
                return this.playersByName.get(username.toLowerCase(java.util.Locale.ROOT)); // Spigot
        """);
        source.insert("before PlayerList/broadcast(Player, double, double, double, double, ResourceKey<Level>, Packet<?>)/equal_to", """
                    // CraftBukkit start - Test if player receiving packet can see the source of the packet
                    if (except != null && !serverPlayer.getBukkitEntity().canSee(except.getBukkitEntity())) {
                       continue;
                    }
                    // CraftBukkit end
        """);
        source.insert("head PlayerList/saveAll()", """
                // Paper start - Incremental chunk and player saving
                this.saveAll(-1);
            }

            public void saveAll(final int interval) {
                io.papermc.paper.util.MCUtil.ensureMain("Save Players" , () -> { // Paper - Ensure main
                int numSaved = 0;
                final long now = MinecraftServer.currentTick;
        """);
        source.replace("PlayerList/saveAll()/call get", """
                    final ServerPlayer player = this.players.get(i);
                    if (interval == -1 || now - player.lastSave >= interval) {
                        this.save(player);
                        if (interval != -1 && ++numSaved >= io.papermc.paper.configuration.GlobalConfiguration.get().playerAutoSave.maxPerTick()) {
                            break;
                        }
                    }
                    // Paper end - Incremental chunk and player saving
        """);
        source.insert("tail PlayerList/saveAll()", """
                return null; }); // Paper - ensure main
        """);
        source.replace("head PlayerList/sendLevelInfo(ServerPlayer, ServerLevel)", "after PlayerList/sendLevelInfo(ServerPlayer, ServerLevel)/worldBorder", """
                WorldBorder worldBorder = player.level().getWorldBorder(); // CraftBukkit
        """);
        source.replace("before PlayerList/sendLevelInfo(ServerPlayer, ServerLevel)/access START_RAINING", "after PlayerList/sendLevelInfo(ServerPlayer, ServerLevel)/call getThunderLevel", """
                    // CraftBukkit start - handle player weather
                    // player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.START_RAINING, 0.0F));
                    // player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, level.getRainLevel(1.0F)));
                    // player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, level.getThunderLevel(1.0F)));
                    player.setPlayerWeather(org.bukkit.WeatherType.DOWNFALL, false);
                    player.updateWeather(-level.rainLevel, level.rainLevel, -level.thunderLevel, level.thunderLevel);
                    // CraftBukkit end
        """);
        source.replace("PlayerList/sendAllPlayerInfo(ServerPlayer)/call resetSentInfo", """
                // entityplayer.resetSentInfo();
                player.getBukkitEntity().updateScaledHealth(); // CraftBukkit - Update scaled health on respawn and worldchange
                player.refreshEntityData(player); // CraftBukkkit - SPIGOT-7218: sync metadata
        """);
        source.insert("tail PlayerList/sendAllPlayerInfo(ServerPlayer)", """
                // CraftBukkit start - from GameRules
                int i = player.serverLevel().getGameRules().getBoolean(GameRules.RULE_REDUCEDDEBUGINFO) ? 22 : 23;
                player.connection.send(new ClientboundEntityEventPacket(player, (byte) i));
                float immediateRespawn = player.serverLevel().getGameRules().getBoolean(GameRules.RULE_DO_IMMEDIATE_RESPAWN) ? 1.0F: 0.0F;
                player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.IMMEDIATE_RESPAWN, immediateRespawn));
                // CraftBukkit end
        """);
        source.insert("head PlayerList/setUsingWhiteList(boolean)", """
                new com.destroystokyo.paper.event.server.WhitelistToggleEvent(whitelistEnabled).callEvent(); // Paper - WhitelistToggleEvent
        """);
        source.replace("head PlayerList/removeAll()", "after PlayerList/removeAll()/call get", """
                // Paper start - Extract method to allow for restarting flag
                this.removeAll(false);
            }

            public void removeAll(boolean isRestarting) {
                // Paper end
                // CraftBukkit start - disconnect safely
                for (ServerPlayer player : this.players) {
                    if (isRestarting) player.connection.disconnect(net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(org.spigotmc.SpigotConfig.restartMessage), org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN); else // Paper - kick event cause (cause is never used here)
                    player.connection.disconnect(java.util.Objects.requireNonNullElseGet(this.server.server.shutdownMessage(), net.kyori.adventure.text.Component::empty)); // CraftBukkit - add custom shutdown message // Paper - Adventure
        """);
        source.insert("tail PlayerList/removeAll()", """
                // CraftBukkit end

                // Paper start - Configurable player collision; Remove collideRule team if it exists
                if (this.collideRuleTeamName != null) {
                    final net.minecraft.world.scores.Scoreboard scoreboard = this.getServer().getLevel(Level.OVERWORLD).getScoreboard();
                    final PlayerTeam team = scoreboard.getPlayersTeam(this.collideRuleTeamName);
                    if (team != null) scoreboard.removePlayerTeam(team);
                }
                // Paper end - Configurable player collision
        """);
        source.insert("before PlayerList/broadcastSystemMessage(Component, boolean)", """
            // CraftBukkit start
            public void broadcastMessage(Component[] iChatBaseComponents) {
                for (Component component : iChatBaseComponents) {
                    this.broadcastSystemMessage(component, false);
                }
            }
            // CraftBukkit end

        """);
        source.replace("head PlayerList/broadcastChatMessage(PlayerChatMessage, ServerPlayer, ChatType.Bound)", "tail PlayerList/broadcastChatMessage(PlayerChatMessage, ServerPlayer, ChatType.Bound)", """
                // Paper start
                this.broadcastChatMessage(message, sender, boundChatType, null);
            }
            public void broadcastChatMessage(PlayerChatMessage message, ServerPlayer sender, ChatType.Bound boundChatType, @Nullable Function<net.kyori.adventure.audience.Audience, Component> unsignedFunction) {
                // Paper end
                this.broadcastChatMessage(message, sender::shouldFilterMessageTo, sender, boundChatType, unsignedFunction); // Paper
        """);
        source.insert("before PlayerList/broadcastChatMessage(PlayerChatMessage, Predicate<ServerPlayer>, ServerPlayer, ChatType.Bound)/flag", """
                // Paper start
                this.broadcastChatMessage(message, shouldFilterMessageTo, sender, boundChatType, null);
            }
            public void broadcastChatMessage(PlayerChatMessage message, Predicate<ServerPlayer> shouldFilterMessageTo, @Nullable ServerPlayer sender, ChatType.Bound boundChatType, @Nullable Function<net.kyori.adventure.audience.Audience, Component> unsignedFunction) {
                // Paper end
        """);
        source.replace("PlayerList/broadcastChatMessage(PlayerChatMessage, Predicate<ServerPlayer>, ServerPlayer, ChatType.Bound)/use flag", """
                this.server.logChatMessage((unsignedFunction == null ? message.decoratedContent() : unsignedFunction.apply(this.server.console)), boundChatType, flag ? null : "Not Secure"); // Paper
        """);
        source.insert("before PlayerList/broadcastChatMessage(PlayerChatMessage, Predicate<ServerPlayer>, ServerPlayer, ChatType.Bound)/serverPlayer", """
                Packet<?> disguised = sender != null && unsignedFunction == null ? new net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket(outgoingChatMessage.content(), boundChatType) : null; // Paper - don't send player chat packets from vanished players
        """);
        source.replace("PlayerList/broadcastChatMessage(PlayerChatMessage, Predicate<ServerPlayer>, ServerPlayer, ChatType.Bound)/call sendChatMessage", """
                    // Paper start - don't send player chat packets from vanished players
                    if (sender != null && !serverPlayer.getBukkitEntity().canSee(sender.getBukkitEntity())) {
                        serverPlayer.connection.send(unsignedFunction != null
                            ? new net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket(unsignedFunction.apply(serverPlayer.getBukkitEntity()), boundChatType)
                            : disguised);
                        continue;
                    }
                    serverPlayer.sendChatMessage(outgoingChatMessage, flag2, boundChatType, unsignedFunction == null ? null : unsignedFunction.apply(serverPlayer.getBukkitEntity()));
                    // Paper end
        """);
        source.replace("before PlayerList/verifyChatTrusted(PlayerChatMessage)", "after PlayerList/verifyChatTrusted(PlayerChatMessage)/message", """
            public boolean verifyChatTrusted(PlayerChatMessage message) { // Paper - private -> public
        """);
        source.replace("before PlayerList/getPlayerStats(Player)", "after PlayerList/getPlayerStats(Player)/call get", """
            // CraftBukkit start
            public ServerStatsCounter getPlayerStats(ServerPlayer player) {
                ServerStatsCounter serverstatisticmanager = player.getStats();
                return serverstatisticmanager == null ? this.getPlayerStats(player.getUUID(), player.getGameProfile().getName()) : serverstatisticmanager; // Paper - use username and not display name
            }

            public ServerStatsCounter getPlayerStats(UUID uuid, String displayName) {
                ServerPlayer player = this.getPlayer(uuid);
                ServerStatsCounter serverStatsCounter = player == null ? null : player.getStats();
                // CraftBukkit end
        """);
        source.replace("PlayerList/getPlayerStats(Player)/file2", """
                        File file2 = new File(file, displayName + ".json"); // CraftBukkit
        """);
        source.replace("PlayerList/getPlayerStats(Player)/call put", """
                    // this.stats.put(uuid, serverStatsCounter); // CraftBukkit
        """);
        source.replace("PlayerList/getPlayerAdvancements(ServerPlayer)/call get", """
                PlayerAdvancements playerAdvancements = player.getAdvancements(); // CraftBukkit
        """);
        source.replace("PlayerList/getPlayerAdvancements(ServerPlayer)/call put", """
                    // this.advancements.put(uuid, playerAdvancements); // CraftBukkit
        """);
        source.replace("PlayerList/setViewDistance(int)/call broadcastAll", """
                //this.broadcastAll(new ClientboundSetChunkCacheRadiusPacket(viewDistance)); // Paper - rewrite chunk system
        """);
        source.replace("PlayerList/setSimulationDistance(int)/call broadcastAll", """
                //this.broadcastAll(new ClientboundSetSimulationDistancePacket(simulationDistance));  // Paper - rewrite chunk system
        """);
        source.replace("head PlayerList/reloadResources()", "after PlayerList/reloadResources()/call reload", """
                // Paper start - API for updating recipes on clients
                this.reloadAdvancementData();
                this.reloadTagData();
                this.reloadRecipes();
            }
            public void reloadAdvancementData() {
                // Paper end - API for updating recipes on clients
                // CraftBukkit start
                // for (PlayerAdvancements playerAdvancements : this.advancements.values()) {
                //     playerAdvancements.reload(this.server.getAdvancements());
                // }
                for (ServerPlayer player : this.players) {
                    player.getAdvancements().reload(this.server.getAdvancements());
                    player.getAdvancements().flushDirty(player); // CraftBukkit - trigger immediate flush of advancements
        """);
        source.insert("after PlayerList/reloadResources()/block [2/3]", """
                // CraftBukkit end
        """);
        source.insert("before PlayerList/reloadResources()/access registries", """
                // Paper start - API for updating recipes on clients
            }
            public void reloadTagData() {
        """);
        source.insert("before PlayerList/reloadResources()/recipeManager", """
                // CraftBukkit start
                // this.reloadRecipes(); // Paper - do not reload recipes just because tag data was reloaded
                // Paper end - API for updating recipes on clients
            }

            public void reloadRecipes() {
                // CraftBukkit end
        """);
    }
}
