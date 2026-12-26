package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("PlayerList/call newArrayList", """
                private final List<ServerPlayer> players = new java.util.concurrent.CopyOnWriteArrayList(); // CraftBukkit - ArrayList -> CopyOnWriteArrayList: Iterator safety
            """);
            source.replace("before PlayerList/stats", "after PlayerList/advancements", """
                // CraftBukkit start
                // private final Map<UUID, ServerStatsCounter> stats = Maps.newHashMap();
                // private final Map<UUID, PlayerAdvancements> advancements = Maps.newHashMap();
                // CraftBukkit end
            """);
        } else {
            source.replace("PlayerList/players", """
                private final List<ServerPlayer> players = new java.util.concurrent.CopyOnWriteArrayList(); // CraftBukkit - ArrayList -> CopyOnWriteArrayList: Iterator safety
            """);
            source.replace("before PlayerList/stats", "after PlayerList/advancements", """
                // CraftBukkit start
                // private final Map<UUID, ServerStatsCounter> stats = new HashMap<>();
                // private final Map<UUID, PlayerAdvancements> advancements = new HashMap<>();
                // CraftBukkit end
            """);
        }
        source.insert("before PlayerList/<init>(MinecraftServer, LayeredRegistryAccess<RegistryLayer>, PlayerDataStorage, NotificationService)", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.CraftServer cserver;
            private final Map<String,ServerPlayer> playersByName = new java.util.HashMap<>();
            public @Nullable String collideRuleTeamName; // Paper - Configurable player collision

        """);
        source.insert("before PlayerList/<init>(MinecraftServer, LayeredRegistryAccess<RegistryLayer>, PlayerDataStorage, NotificationService)/use server", """
                this.cserver = server.server = new org.bukkit.craftbukkit.CraftServer((net.minecraft.server.dedicated.DedicatedServer) server, this);
                server.console = new com.destroystokyo.paper.console.TerminalConsoleCommandSender(); // Paper
                // CraftBukkit end
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)", """
            abstract public void loadAndSaveFiles(); // Paper - fix converting txt to json file; moved from DedicatedPlayerList constructor

        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call nameAndId", """
                player.isRealPlayer = true; // Paper
                player.loginTime = System.currentTimeMillis(); // Paper - Replace OfflinePlayer#getLastPlayed
        """);
        source.insert("after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call map", """
                if (player.lastKnownName != null) { oldName = player.lastKnownName; player.lastKnownName = null; } // CraftBukkit - Better rename detection
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call info", "");
        source.replace("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call getViewDistance", "after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call getSimulationDistance", """
                        io.papermc.paper.FeatureHooks.getViewDistance(level), // Paper - view distance
                        io.papermc.paper.FeatureHooks.getSimulationDistance(level), // Paper - simulation distance
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call getDifficulty", """
                player.getBukkitEntity().sendSupportedChannels(); // CraftBukkit
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call withStyle", """
                // CraftBukkit start
                component.withStyle(ChatFormatting.YELLOW);
                Component joinMessage = component; // Paper - Adventure
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/access connection", """
                // player.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(this.players)); // CraftBukkit - replaced with loop below
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call put", """
                this.playersByName.put(player.getScoreboardName().toLowerCase(java.util.Locale.ROOT), player); // Spigot
        """);
        if (source.version().equals("26.3")) {
            source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call of", """
                    // this.broadcastAll(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(player))); // CraftBukkit - replaced with loop below
                    // Paper start - Fire PlayerJoinEvent when Player is actually ready; correctly register player BEFORE PlayerJoinEvent, so the entity is valid and doesn't require tick delay hacks
                    player.suppressTrackerForLogin = true;
            """);
            source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call onPlayerConnect", """
                    this.server.getCustomBossEvents().onPlayerConnect(player); // see commented out section below serverLevel.addPlayerJoin(player);
                    // Paper end - Fire PlayerJoinEvent when Player is actually ready
                    player.initInventoryMenu();
                    // CraftBukkit start
                    org.bukkit.craftbukkit.entity.CraftPlayer bukkitPlayer = player.getBukkitEntity();

                    // Ensure that player inventory is populated with its viewer
                    player.containerMenu.transferTo(player.containerMenu, bukkitPlayer);

                    org.bukkit.event.player.PlayerJoinEvent playerJoinEvent = new org.bukkit.event.player.PlayerJoinEvent(bukkitPlayer, io.papermc.paper.adventure.PaperAdventure.asAdventure(component)); // Paper - Adventure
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
                    player.suppressTrackerForLogin = false; // Paper - Fire PlayerJoinEvent when Player is actually ready
                    player.level().getChunkSource().addEntity(player); // Paper - Fire PlayerJoinEvent when Player is actually ready; track entity now
                    // CraftBukkit end

                    //player.refreshEntityData(player); // CraftBukkit - BungeeCord#2321, send complete data to self on spawn // Paper - THIS IS NOT NEEDED ANYMORE

                    this.sendLevelInfo(player, level);

                    // CraftBukkit start - Only add if the player wasn't moved in the event
                    if (player.level() == level && !level.players().contains(player)) {
                        level.addNewPlayer(player);
                        this.server.getCustomBossEvents().onPlayerConnect(player);
                    }

                    level = player.level(); // CraftBukkit - Update in case join event changed it
                    // CraftBukkit end
            """);
        } else {
            source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call of", """
                    this.server.invalidateConsoleCommandData(); // Paper - Console command view
                    // this.broadcastAll(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(player))); // CraftBukkit - replaced with loop below
                    // Paper start - Fire PlayerJoinEvent when Player is actually ready; correctly register player BEFORE PlayerJoinEvent, so the entity is valid and doesn't require tick delay hacks
                    player.suppressTrackerForLogin = true;
            """);
            source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call onPlayerConnect", """
                    this.server.getCustomBossEvents().onPlayerConnect(player); // see commented out section below serverLevel.addPlayerJoin(player);
                    // Paper end - Fire PlayerJoinEvent when Player is actually ready
                    player.initInventoryMenu();
                    // CraftBukkit start
                    org.bukkit.craftbukkit.entity.CraftPlayer bukkitPlayer = player.getBukkitEntity();

                    // Ensure that player inventory is populated with its viewer
                    player.containerMenu.transferTo(player.containerMenu, bukkitPlayer);

                    org.bukkit.event.player.PlayerJoinEvent playerJoinEvent = new org.bukkit.event.player.PlayerJoinEvent(bukkitPlayer, io.papermc.paper.adventure.PaperAdventure.asAdventure(component)); // Paper - Adventure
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

                    final List<ServerPlayer> onlinePlayers = com.google.common.collect.Lists.newArrayListWithExpectedSize(this.players.size() - 1); // Paper - Use single player info update packet on join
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
                    player.suppressTrackerForLogin = false; // Paper - Fire PlayerJoinEvent when Player is actually ready
                    player.level().getChunkSource().addEntity(player); // Paper - Fire PlayerJoinEvent when Player is actually ready; track entity now
                    // CraftBukkit end

                    //player.refreshEntityData(player); // CraftBukkit - BungeeCord#2321, send complete data to self on spawn // Paper - THIS IS NOT NEEDED ANYMORE

                    this.sendLevelInfo(player, level);

                    // CraftBukkit start - Only add if the player wasn't moved in the event
                    if (player.level() == level && !level.players().contains(player)) {
                        level.addNewPlayer(player);
                        this.server.getCustomBossEvents().onPlayerConnect(player);
                    }

                    level = player.level(); // CraftBukkit - Update in case join event changed it
                    // CraftBukkit end
            """);
        }
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call initInventoryMenu", """
                // Paper - move loading pearls / parent vehicle up
        """);
        if (source.version().equals("26.4.1")) {
            source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call resumeFlushing", """
                    playerConnection.resetPosition(); // Paper - ensure initial position is set before client can acknowledge join teleport
            """);
        }
        source.insert("after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call resumeFlushing", """
                // Paper start - Configurable player collision; Add to collideRule team if needed
                final net.minecraft.world.scores.Scoreboard scoreboard = this.getServer().getLevel(Level.OVERWORLD).getScoreboard();
                final PlayerTeam collideRuleTeam = scoreboard.getPlayerTeam(this.collideRuleTeamName);
                if (this.collideRuleTeamName != null && collideRuleTeam != null && player.getTeam() == null) {
                    scoreboard.addPlayerToTeam(player.getScoreboardName(), collideRuleTeam);
                }
                // Paper end - Configurable player collision
                // CraftBukkit start - moved down
                LOGGER.info(
                    "{}[{}] logged in with entity id {} at ([{}]{}, {}, {})", // Paper - add world identifier
                    player.getPlainTextName(),
                    address,
                    player.getId(),
                    level.dimension().identifier(), // Paper - add world identifier
                    player.getX(),
                    player.getY(),
                    player.getZ()
                );
                // CraftBukkit end - moved down
                // Paper start - Send empty chunk, so players aren't stuck in the world loading screen with our chunk system not sending chunks when dead
                if (player.isDeadOrDying()) {
                    net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> plains = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME)
                        .getOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS);
                    player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket(
                        new net.minecraft.world.level.chunk.EmptyLevelChunk(level, player.chunkPosition(), plains),
                        level.getLightEngine(), (java.util.BitSet)null, (java.util.BitSet) null, true) // Paper - Anti-Xray
                    );
                }
                // Paper end - Send empty chunk
        """);
        source.insert("before PlayerList/addWorldborderListener(ServerLevel)", """
            // Paper start - virtual world border API
            private void broadcastWorldborder(Packet<?> packet, ResourceKey<Level> dimension) {
                for (ServerPlayer serverPlayer : this.players) {
                    if (serverPlayer.level().dimension() == dimension && serverPlayer.getBukkitEntity().getWorldBorder() == null) {
                        serverPlayer.connection.send(packet);
                    }
                }
            }
            // Paper end - virtual world border API
        """);
        source.replace("PlayerList/addWorldborderListener(ServerLevel)/anonymous/onSetSize(WorldBorder, double)/call dimension", """
                        PlayerList.this.broadcastWorldborder(new ClientboundSetBorderSizePacket(border), level.dimension()); // Paper - virtual world border API
        """);
        source.replace("PlayerList/addWorldborderListener(ServerLevel)/anonymous/onLerpSize(WorldBorder, double, double, long, long)/call dimension", """
                        PlayerList.this.broadcastWorldborder(new ClientboundSetBorderLerpSizePacket(border), level.dimension()); // Paper - virtual world border API
        """);
        source.replace("PlayerList/addWorldborderListener(ServerLevel)/anonymous/onSetCenter(WorldBorder, double, double)/call dimension", """
                        PlayerList.this.broadcastWorldborder(new ClientboundSetBorderCenterPacket(border), level.dimension()); // Paper - virtual world border API
        """);
        source.replace("PlayerList/addWorldborderListener(ServerLevel)/anonymous/onSetWarningTime(WorldBorder, int)/call dimension", """
                        PlayerList.this.broadcastWorldborder(new ClientboundSetBorderWarningDelayPacket(border), level.dimension()); // Paper - virtual world border API
        """);
        source.replace("PlayerList/addWorldborderListener(ServerLevel)/anonymous/onSetWarningBlocks(WorldBorder, int)/call dimension", """
                        PlayerList.this.broadcastWorldborder(new ClientboundSetBorderWarningDistancePacket(border), level.dimension()); // Paper - virtual world border API
        """);
        source.insert("before PlayerList/save(ServerPlayer)/access playerIo", """
                if (!player.getBukkitEntity().isPersistent()) return; // CraftBukkit
                player.lastSave = MinecraftServer.currentTick; // Paper - Incremental chunk and player saving
        """);
        source.replace("PlayerList/save(ServerPlayer)/stats", "        ServerStatsCounter stats = player.getStats(); // CraftBukkit\n");
        source.replace("PlayerList/save(ServerPlayer)/advancements", "        PlayerAdvancements advancements = player.getAdvancements(); // CraftBukkit\n");
        source.replace("PlayerList/remove(ServerPlayer)/player", """
            public net.kyori.adventure.text.@Nullable Component remove(final ServerPlayer player) { // Paper - return Component
                // Paper start - Fix kick event leave message not being sent
                return this.remove(player, net.kyori.adventure.text.Component.translatable("multiplayer.player.left", net.kyori.adventure.text.format.NamedTextColor.YELLOW, io.papermc.paper.configuration.GlobalConfiguration.get().messages.useDisplayNameInQuitMessage ? player.getBukkitEntity().displayName() : io.papermc.paper.adventure.PaperAdventure.asAdventure(player.getDisplayName())));
            }
            public net.kyori.adventure.text.@Nullable Component remove(final ServerPlayer player, final net.kyori.adventure.text.@Nullable Component leaveMessage) {
                // Paper end - Fix kick event leave message not being sent
        """);
        if (source.version().equals("26.3")) {
            source.insert("before PlayerList/remove(ServerPlayer)/call save", """
                    // CraftBukkit start - Quitting must be before we do final save of data, in case plugins need to modify it
                    // See SPIGOT-5799, SPIGOT-6145
                    if (player.containerMenu != player.inventoryMenu) {
                        player.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.DISCONNECT); // Paper - Inventory close reason
                    }

                    org.bukkit.event.player.PlayerQuitEvent playerQuitEvent = new org.bukkit.event.player.PlayerQuitEvent(player.getBukkitEntity(), leaveMessage, player.quitReason); // Paper - Adventure & Add API for quit reason
                    this.cserver.getPluginManager().callEvent(playerQuitEvent);
                    player.getBukkitEntity().disconnect();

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
                        player.drop(carried, false, net.minecraft.util.Prediction.PREDICTED);
                    }
                    // Paper end - Drop carried item when player has disconnected
            """);
        } else {
            source.insert("before PlayerList/remove(ServerPlayer)/call save", """
                    // CraftBukkit start - Quitting must be before we do final save of data, in case plugins need to modify it
                    // See SPIGOT-5799, SPIGOT-6145
                    if (player.containerMenu != player.inventoryMenu) {
                        player.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.DISCONNECT); // Paper - Inventory close reason
                    }

                    org.bukkit.event.player.PlayerQuitEvent playerQuitEvent = new org.bukkit.event.player.PlayerQuitEvent(player.getBukkitEntity(), leaveMessage, player.quitReason); // Paper - Adventure & Add API for quit reason
                    this.cserver.getPluginManager().callEvent(playerQuitEvent);
                    player.getBukkitEntity().disconnect();

                    // CraftBukkit end

                    // Paper start - Configurable player collision; Remove from collideRule team if needed
                    if (this.collideRuleTeamName != null) {
                        final net.minecraft.world.scores.Scoreboard scoreBoard = this.server.getLevel(Level.OVERWORLD).getScoreboard();
                        final PlayerTeam team = scoreBoard.getPlayerTeam(this.collideRuleTeamName);
                        if (player.getTeam() == team && team != null) {
                            scoreBoard.removePlayerFromTeam(player.getScoreboardName(), team);
                        }
                    }
                    // Paper end - Configurable player collision

                    // Paper - Drop carried item when player has disconnected
                    if (!player.containerMenu.getCarried().isEmpty()) {
                        net.minecraft.world.item.ItemStack carried = player.containerMenu.getCarried();
                        player.containerMenu.setCarried(net.minecraft.world.item.ItemStack.EMPTY);
                        player.drop(carried, false, net.minecraft.util.Prediction.PREDICTED);
                    }
                    // Paper end - Drop carried item when player has disconnected
            """);
        }
        source.replace("PlayerList/remove(ServerPlayer)/call forEach", """
                        vehicle.getPassengersAndSelf().forEach(e -> {
                            // Paper start - Fix villager boat exploit
                            if (e instanceof net.minecraft.world.entity.npc.villager.AbstractVillager villager) {
                                final net.minecraft.world.entity.player.Player human = villager.getTradingPlayer();
                                if (human != null) {
                                    villager.setTradingPlayer(null);
                                }
                            }
                            // Paper end - Fix villager boat exploit
                            e.setRemoved(Entity.RemovalReason.UNLOADED_WITH_PLAYER, org.bukkit.event.entity.EntityRemoveEvent.Cause.PLAYER_QUIT); // CraftBukkit - add Bukkit remove cause
                        });
        """);
        source.replace("PlayerList/remove(ServerPlayer)/use enderpearl", """
                    // Paper start - Allow using old ender pearl behavior
                    if (!enderpearl.level().paperConfig().misc.legacyEnderPearlBehavior) {
                        enderpearl.setRemoved(Entity.RemovalReason.UNLOADED_WITH_PLAYER, org.bukkit.event.entity.EntityRemoveEvent.Cause.PLAYER_QUIT); // CraftBukkit - add Bukkit remove cause
                    }
                    // Paper end - Allow using old ender pearl behavior
        """);
        source.insert("before PlayerList/remove(ServerPlayer)/call clearTriggers", "        player.retireScheduler(); // Paper - Folia schedulers\n");
        if (source.version().equals("26.3")) {
            source.insert("before PlayerList/remove(ServerPlayer)/call onPlayerDisconnect", """
                    this.playersByName.remove(player.getScoreboardName().toLowerCase(java.util.Locale.ROOT)); // Spigot
            """);
        } else {
            source.insert("before PlayerList/remove(ServerPlayer)/call onPlayerDisconnect", """
                    this.playersByName.remove(player.getScoreboardName().toLowerCase(java.util.Locale.ROOT)); // Spigot
                    this.server.invalidateConsoleCommandData(); // Paper - Console command view
            """);
        }
        source.replace("before PlayerList/remove(ServerPlayer)/access stats", "after PlayerList/remove(ServerPlayer)/access advancements", """
                    // CraftBukkit start
                    // this.stats.remove(uuid);
                    // this.advancements.remove(uuid);
                    // CraftBukkit end
        """);
        source.replace("PlayerList/remove(ServerPlayer)/call of", """
                // CraftBukkit start
                // this.broadcastAll(new ClientboundPlayerInfoRemovePacket(List.of(player.getUUID())));
                ClientboundPlayerInfoRemovePacket packet = new ClientboundPlayerInfoRemovePacket(List.of(player.getUUID()));
                for (int i = 0; i < this.players.size(); i++) {
                    ServerPlayer otherPlayer = this.players.get(i);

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
        source.replace("before PlayerList/canPlayerLogin(SocketAddress, NameAndId)", "after PlayerList/canPlayerLogin(SocketAddress, NameAndId)/use UserBanListEntry", """
            // Paper start - PlayerLoginEvent
            public record LoginResult(@Nullable Component message, org.bukkit.event.player.PlayerLoginEvent.Result result) {
                public static LoginResult ALLOW = new net.minecraft.server.players.PlayerList.LoginResult(null, org.bukkit.event.player.PlayerLoginEvent.Result.ALLOWED);

                public boolean isAllowed() {
                    return this == ALLOW;
                }
            }
            // Paper end - PlayerLoginEvent
            public LoginResult canPlayerLogin(final SocketAddress address, final NameAndId nameAndId) { // Paper - PlayerLoginEvent
                LoginResult whitelistEventResult; // Paper
                // Paper start - Fix MC-158900
                UserBanListEntry ban1;
                if (this.bans.isBanned(nameAndId) && (ban1 = this.bans.get(nameAndId)) != null) {
                    UserBanListEntry ban = ban1;
                    // Paper end - Fix MC-158900
        """);
        source.replace("PlayerList/canPlayerLogin(SocketAddress, NameAndId)/use reason [2/4]", """
                    return new LoginResult(reason, org.bukkit.event.player.PlayerLoginEvent.Result.KICK_BANNED); // Paper - PlayerLoginEvent
        """);
        source.replace("before PlayerList/canPlayerLogin(SocketAddress, NameAndId)/call isWhiteListed", "after PlayerList/canPlayerLogin(SocketAddress, NameAndId)/call translatable [3/6]", """
                    if ((whitelistEventResult = this.isWhiteListedLogin(nameAndId)).result == org.bukkit.event.player.PlayerLoginEvent.Result.KICK_WHITELIST) { // Paper - whitelist event
                        return whitelistEventResult; // Paper - whitelist event
        """);
        source.replace("PlayerList/canPlayerLogin(SocketAddress, NameAndId)/use reason [4/4]", """
                        return new LoginResult(reason, org.bukkit.event.player.PlayerLoginEvent.Result.KICK_BANNED); // Paper - PlayerLoginEvent
        """);
        if (source.version().equals("26.3")) {
            source.replace("PlayerList/canPlayerLogin(SocketAddress, NameAndId)/conditional_expression", """
                            return this.canBypassFullServerLogin(nameAndId, new LoginResult(Component.translatable("multiplayer.disconnect.server_full"), org.bukkit.event.player.PlayerLoginEvent.Result.KICK_FULL)); // Paper - PlayerServerFullCheckEvent
            """);
        } else {
            source.replace("PlayerList/canPlayerLogin(SocketAddress, NameAndId)/conditional_expression", """
                            return this.canBypassFullServerLogin(nameAndId, new LoginResult(io.papermc.paper.adventure.PaperAdventure.asVanilla(io.papermc.paper.configuration.GlobalConfiguration.get().messages.kick.serverFull), org.bukkit.event.player.PlayerLoginEvent.Result.KICK_FULL)); // Paper - PlayerServerFullCheckEvent
            """);
        }
        source.replace("PlayerList/disconnectAllPlayersWithProfile(UUID)/playerId", """
            public boolean disconnectAllPlayersWithProfile(final GameProfile profile) { // Paper - validate usernames
                UUID playerId = profile.id(); // Paper - validate usernames
        """);
        source.replace("PlayerList/disconnectAllPlayersWithProfile(UUID)/call equals", """
                    if (player.getUUID().equals(playerId) || (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.isProxyOnlineMode() && player.getGameProfile().name().equalsIgnoreCase(profile.name()))) { // Paper - validate usernames
        """);
        source.replace("PlayerList/disconnectAllPlayersWithProfile(UUID)/call disconnect", """
                    player.connection.disconnect(DUPLICATE_LOGIN_DISCONNECT_MESSAGE, io.papermc.paper.connection.DisconnectionReason.DUPLICATE_LOGIN_MESSAGE); // Paper - disconnect API
        """);
        source.replace("before PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)", "after PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/call findRespawnPositionAndUseSpawnBlock", """
            // Paper start - respawn event
            public ServerPlayer respawn(final ServerPlayer serverPlayer, final boolean keepAllPlayerData, final Entity.RemovalReason removalReason, final org.bukkit.event.player.PlayerRespawnEvent.RespawnReason respawnReason) {
                ServerPlayer.RespawnResult result = serverPlayer.findRespawnPositionAndUseSpawnBlock0(!keepAllPlayerData, TeleportTransition.DO_NOTHING, respawnReason);
                if (result == null) { // disconnected player during the respawn event
                    return serverPlayer;
                }
                TeleportTransition respawnInfo = result.transition();
                Level fromLevel = serverPlayer.level();
                // Paper end - respawn event
        """);
        source.insert("before PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/call removePlayerImmediately", """
                this.playersByName.remove(serverPlayer.getScoreboardName().toLowerCase(java.util.Locale.ROOT)); // Paper
        """);
        source.replace("PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/call getGameProfile", """
                ServerPlayer player = serverPlayer; // Paper - TODO - recreate instance
        """);
        source.replace("PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/call missingRespawnBlock [1/2]", """
                if (false && !respawnInfo.missingRespawnBlock()) { // Paper - Once we not reuse the player entity, this can be flipped again but without the events being fired
        """);
        source.insert("before PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/call position", """
                // Paper start - Once we not reuse the player entity we can remove this.
                if (!keepAllPlayerData) serverPlayer.reset();
                player.setServerLevel(level);
                player.unsetRemoved();
                player.setShiftKeyDown(false);
                player.connection.restartClientLoadTimerAfterRespawn();
                // Paper end
        """);
        source.insert("after PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/call yRot", """
                player.connection.resetPosition(); // Paper - Fix SPIGOT-1903, MC-98153
                level.getChunkSource().addTicketWithRadius(net.minecraft.server.level.TicketType.POST_TELEPORT, new net.minecraft.world.level.ChunkPos(net.minecraft.util.Mth.floor(pos.x()) >> 4, net.minecraft.util.Mth.floor(pos.z()) >> 4), 1); // Paper - post teleport ticket type
        """);
        source.insert("after PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/new ClientboundGameEventPacket", """
                    player.setRespawnPosition(null, false, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.PLAYER_RESPAWN); // CraftBukkit - SPIGOT-5988: Clear respawn location when obstructed
        """);
        source.replace("PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/call getYRot", """
                player.connection.internalTeleport(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot()); // Paper
        """);
        source.insert("before PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/call put", """
                this.playersByName.put(player.getScoreboardName().toLowerCase(java.util.Locale.ROOT), player); // Paper
        """);
        source.insert("before PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/call getRespawnConfig", """
                // Paper start - Once we not reuse the player entity we can remove this.
                // But we have to resend the player info as it's not marked as dirty
                this.sendAllPlayerInfo(serverPlayer); // Update health
                serverPlayer.onUpdateAbilities(); // Update inventory, etc
                // Paper end
        """);
        source.insert("before PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason)/return", """
                // Paper start
                // Save player file again if they were disconnected
                if (player.connection.isDisconnected()) {
                    this.save(player);
                }

                // It's possible for respawn to be in a diff dimension
                if (fromLevel != level) {
                    new org.bukkit.event.player.PlayerChangedWorldEvent(player.getBukkitEntity(), fromLevel.getWorld()).callEvent();
                    player.triggerDimensionChangeTriggers(level);
                }

                // Call post respawn event
                new com.destroystokyo.paper.event.player.PlayerPostRespawnEvent(
                    player.getBukkitEntity(),
                    org.bukkit.craftbukkit.util.CraftLocation.toBukkit(respawnInfo.position(), level, respawnInfo.yRot(), respawnInfo.xRot()),
                    result.isBedSpawn(),
                    result.isAnchorSpawn(),
                    respawnInfo.missingRespawnBlock(),
                    respawnReason
                ).callEvent();
                // Paper end

        """);
        source.insert("before PlayerList/sendActiveEffects(LivingEntity, ServerGamePacketListenerImpl)/call getActiveEffects", """
                // Paper start - collect packets
                this.sendActiveEffects(livingEntity, connection::send);
            }
            public void sendActiveEffects(final LivingEntity livingEntity, final java.util.function.Consumer<Packet<? super net.minecraft.network.protocol.game.ClientGamePacketListener>> packetConsumer) {
                // Paper end - collect packets
        """);
        source.replace("PlayerList/sendActiveEffects(LivingEntity, ServerGamePacketListenerImpl)/call send", """
                    packetConsumer.accept(new ClientboundUpdateMobEffectPacket(livingEntity.getId(), effect, false)); // Paper - collect packets
        """);
        source.insert("before PlayerList/sendPlayerPermissionLevel(ServerPlayer)/call nameAndId", """
                // Paper start - avoid recalculating permissions if possible
                this.sendPlayerPermissionLevel(player, true);
            }

            public void sendPlayerPermissionLevel(final ServerPlayer player, final boolean recalculatePermissions) {
                // Paper end - avoid recalculating permissions if possible
        """);
        source.replace("PlayerList/sendPlayerPermissionLevel(ServerPlayer)/call sendPlayerPermissionLevel", """
                this.sendPlayerPermissionLevel(player, permissions, recalculatePermissions); // Paper - avoid recalculating permissions if possible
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
                for (ServerPlayer entityplayer : this.players) { // Paper - replace for i with for each for thread safety
                    if (entityhuman != null && !entityplayer.getBukkitEntity().canSee(entityhuman.getBukkitEntity())) {
                        continue;
                    }
                    ((ServerPlayer) entityplayer).connection.send(packet); // Paper - replace for i with for each for thread safety
                }
            }

            public void broadcastAll(Packet packet, Level world) {
                for (int i = 0; i < world.players().size(); ++i) {
                    ((ServerPlayer) world.players().get(i)).connection.send(packet);
                }

            }
            // CraftBukkit end

        """);
        source.insert("before PlayerList/sendPlayerPermissionLevel(ServerPlayer, LevelBasedPermissionSet)/not_equal_to", """
                // Paper start - Add sendOpLevel API
                this.sendPlayerPermissionLevel(player, permissions, true);
            }

            public void sendPlayerPermissionLevel(final ServerPlayer player, final LevelBasedPermissionSet permissions, final boolean recalculatePermissions) {
                // Paper end - Add sendOpLevel API
        """);
        source.insert("before PlayerList/sendPlayerPermissionLevel(ServerPlayer, LevelBasedPermissionSet)/call getCommands", """
                if (recalculatePermissions) { // Paper - Add sendOpLevel API
                player.getBukkitEntity().recalculatePermissions(); // CraftBukkit
        """);
        if (source.version().equals("26.3")) {
            source.insert("after PlayerList/sendPlayerPermissionLevel(ServerPlayer, LevelBasedPermissionSet)/call getCommands", """
                    } // Paper - Add sendOpLevel API
                }

                // Paper start - whitelist verify event / login event
                public LoginResult canBypassFullServerLogin(final NameAndId nameAndId, final LoginResult currentResult) {
                    final boolean shouldKick = this.players.size() >= this.getMaxPlayers() && !this.canBypassPlayerLimit(nameAndId);
                    final io.papermc.paper.event.player.PlayerServerFullCheckEvent fullCheckEvent = new io.papermc.paper.event.player.PlayerServerFullCheckEvent(
                        new com.destroystokyo.paper.profile.CraftPlayerProfile(nameAndId),
                        io.papermc.paper.adventure.PaperAdventure.asAdventure(currentResult.message),
                        shouldKick
                    );

                    fullCheckEvent.callEvent();
                    if (fullCheckEvent.isAllowed()) {
                        return net.minecraft.server.players.PlayerList.LoginResult.ALLOW;
                    } else {
                        return new net.minecraft.server.players.PlayerList.LoginResult(
                            io.papermc.paper.adventure.PaperAdventure.asVanilla(fullCheckEvent.kickMessage()), currentResult.result
                        );
                    }
                }

                public LoginResult isWhiteListedLogin(NameAndId nameAndId) {
                    boolean isOp = this.ops.contains(nameAndId);
                    boolean isWhitelisted = !this.isUsingWhitelist() || isOp || this.whitelist.contains(nameAndId);

                    final net.kyori.adventure.text.Component configuredMessage = net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(org.spigotmc.SpigotConfig.whitelistMessage);
                    final com.destroystokyo.paper.event.profile.ProfileWhitelistVerifyEvent event
                        = new com.destroystokyo.paper.event.profile.ProfileWhitelistVerifyEvent(new com.destroystokyo.paper.profile.CraftPlayerProfile(nameAndId), this.isUsingWhitelist(), isWhitelisted, isOp, configuredMessage);
                    event.callEvent();
                    if (!event.isWhitelisted()) {
                        return new net.minecraft.server.players.PlayerList.LoginResult(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.kickMessage() == null ? configuredMessage : event.kickMessage()), org.bukkit.event.player.PlayerLoginEvent.Result.KICK_WHITELIST);
                    }

                    return net.minecraft.server.players.PlayerList.LoginResult.ALLOW;
            """);
        } else {
            source.insert("after PlayerList/sendPlayerPermissionLevel(ServerPlayer, LevelBasedPermissionSet)/call getCommands", """
                    } // Paper - Add sendOpLevel API
                }

                // Paper start - whitelist verify event / login event
                public LoginResult canBypassFullServerLogin(final NameAndId nameAndId, final LoginResult currentResult) {
                    final boolean shouldKick = this.players.size() >= this.getMaxPlayers() && !this.canBypassPlayerLimit(nameAndId);
                    final io.papermc.paper.event.player.PlayerServerFullCheckEvent fullCheckEvent = new io.papermc.paper.event.player.PlayerServerFullCheckEvent(
                        new com.destroystokyo.paper.profile.CraftPlayerProfile(nameAndId),
                        io.papermc.paper.adventure.PaperAdventure.asAdventure(currentResult.message),
                        shouldKick
                    );

                    fullCheckEvent.callEvent();
                    if (fullCheckEvent.isAllowed()) {
                        return net.minecraft.server.players.PlayerList.LoginResult.ALLOW;
                    } else {
                        return new net.minecraft.server.players.PlayerList.LoginResult(
                            io.papermc.paper.adventure.PaperAdventure.asVanilla(fullCheckEvent.kickMessage()), currentResult.result
                        );
                    }
                }

                public LoginResult isWhiteListedLogin(NameAndId nameAndId) {
                    boolean isOp = this.ops.contains(nameAndId);
                    boolean isWhitelisted = !this.isUsingWhitelist() || isOp || this.whitelist.contains(nameAndId);

                    final net.kyori.adventure.text.Component configuredMessage = io.papermc.paper.configuration.GlobalConfiguration.get().messages.kick.whitelist;
                    final com.destroystokyo.paper.event.profile.ProfileWhitelistVerifyEvent event
                        = new com.destroystokyo.paper.event.profile.ProfileWhitelistVerifyEvent(new com.destroystokyo.paper.profile.CraftPlayerProfile(nameAndId), this.isUsingWhitelist(), isWhitelisted, isOp, configuredMessage);
                    event.callEvent();
                    if (!event.isWhitelisted()) {
                        return new net.minecraft.server.players.PlayerList.LoginResult(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.kickMessage() == null ? configuredMessage : event.kickMessage()), org.bukkit.event.player.PlayerLoginEvent.Result.KICK_WHITELIST);
                    }

                    return net.minecraft.server.players.PlayerList.LoginResult.ALLOW;
            """);
        }
        source.insert("after PlayerList/sendPlayerPermissionLevel(ServerPlayer, LevelBasedPermissionSet)", "    // Paper end\n");
        source.insert("before PlayerList/isWhiteListed(NameAndId)", "    @io.papermc.paper.annotation.DoNotUse // Paper\n");
        source.replace("before PlayerList/getPlayerByName(String)/call size", "after PlayerList/getPlayerByName(String)/null_literal", """
                return this.playersByName.get(name.toLowerCase(java.util.Locale.ROOT)); // Spigot
        """);
        source.insert("before PlayerList/broadcast(Player, double, double, double, double, ResourceKey<Level>, Packet<?>)/call level", """
                    // CraftBukkit start - Test if player receiving packet can see the source of the packet
                    if (except != null && !player.getBukkitEntity().canSee(except.getBukkitEntity())) {
                       continue;
                    }
                    // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.replace("PlayerList/saveAll()/for_loop", """
                    // Paper start - Incremental chunk and player saving
                    this.saveAll(-1);
                }
                public void saveAll(final int interval) {
                    // Paper end - Incremental chunk and player saving
                    io.papermc.paper.util.MCUtil.ensureMain("Save Players" , () -> { // Paper - Ensure main
                    // Paper start - Incremental chunk and player saving
                        int numSaved = 0;
                        final long now = MinecraftServer.currentTick;
                        for (final ServerPlayer player : this.players) {
                        if (interval == -1 || now - player.lastSave >= interval) {
                            this.save(player);
                            if (interval != -1 && ++numSaved >= io.papermc.paper.configuration.GlobalConfiguration.get().playerAutoSave.maxPerTick()) {
                                break;
                            }
                        }
                        }
                    // Paper end - Incremental chunk and player saving
                    return null; }); // Paper - ensure main
            """);
        } else {
            source.replace("PlayerList/saveAll()/for_loop", """
                    // Paper start - Incremental chunk and player saving
                    this.saveAll(-1);
                }
                public void saveAll(final int interval) {
                    // Paper end - Incremental chunk and player saving
                    io.papermc.paper.util.MCUtil.ensureMain("Save Players" , () -> { // Paper - Ensure main
                    // Paper start - Incremental chunk and player saving
                        int numSaved = 0;
                        final long now = MinecraftServer.currentTick;
                        for (final ServerPlayer player : this.players) {
                        if (interval == -1 || now - player.lastSave >= interval) {
                            this.save(player);
                            if (interval != -1 && ++numSaved >= io.papermc.paper.configuration.GlobalConfiguration.get().players.autoSave.maxPerTick()) {
                                break;
                            }
                        }
                        }
                    // Paper end - Incremental chunk and player saving
                    return null; }); // Paper - ensure main
            """);
        }
        source.replace("PlayerList/sendLevelInfo(ServerPlayer, ServerLevel)/call clockManager", """
                player.connection.send(level.clockManager().createFullSyncPacket(player)); // Paper - per-world time; per-player time
        """);
        source.insert("before PlayerList/sendLevelInfo(ServerPlayer, ServerLevel)/call isRaining", """
                // Paper start - view distances
                //player.connection.send(new ClientboundSetChunkCacheRadiusPacket(io.papermc.paper.FeatureHooks.getViewDistance(level))); // Paper - rewrite chunk system
                //player.connection.send(new ClientboundSetSimulationDistancePacket(io.papermc.paper.FeatureHooks.getSimulationDistance(level))); // Paper - rewrite chunk system
                // Paper end - view distances
        """);
        source.replace("before PlayerList/sendLevelInfo(ServerPlayer, ServerLevel)/access START_RAINING", "after PlayerList/sendLevelInfo(ServerPlayer, ServerLevel)/call getThunderLevel", """
                    // CraftBukkit start - handle player weather
                    // player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.START_RAINING, 0.0F));
                    // player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, level.getRainLevel(1.0F)));
                    // player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, level.getThunderLevel(1.0F)));
                    player.setPlayerWeather(org.bukkit.WeatherType.DOWNFALL, false);
                    player.updateWeather(-level.rainLevel, level.rainLevel, -level.thunderLevel, level.thunderLevel);
                } else {
                    player.setPlayerWeather(org.bukkit.WeatherType.CLEAR, false);
                    player.updateWeather(-1.0F, level.rainLevel, -1.0F, level.thunderLevel);
                    // CraftBukkit end
        """);
        source.replace("PlayerList/sendAllPlayerInfo(ServerPlayer)/call resetSentInfo", """
                // entityplayer.resetSentInfo();
                // Paper start - send all attributes
                // needs to be done because the ServerPlayer instance is being reused on respawn instead of getting replaced like on vanilla
                java.util.Collection<net.minecraft.world.entity.ai.attributes.AttributeInstance> syncableAttributes = player.getAttributes().getSyncableAttributes();
                player.getBukkitEntity().injectScaledMaxHealth(syncableAttributes, true);
                player.connection.send(new net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket(player.getId(), syncableAttributes));
                // Paper end - send all attributes
                player.refreshEntityData(player); // CraftBukkit - SPIGOT-7218: sync metadata
        """);
        source.insert("after PlayerList/sendAllPlayerInfo(ServerPlayer)/call send", """
                // CraftBukkit start - from GameRules
                int i = player.level().getGameRules().get(GameRules.REDUCED_DEBUG_INFO) ? 22 : 23;
                player.connection.send(new ClientboundEntityEventPacket(player, (byte) i));
                float immediateRespawn = player.level().getGameRules().get(GameRules.IMMEDIATE_RESPAWN) ? 1.0F: 0.0F;
                player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.IMMEDIATE_RESPAWN, immediateRespawn));
                // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.replace("before PlayerList/removeAll()/call size", "after PlayerList/removeAll()/call get", """
                    // Paper start - Extract method to allow for restarting flag
                    this.removeAll(false);
                }

                public void removeAll(boolean isRestarting) {
                    // Paper end
                    // CraftBukkit start - disconnect safely
                    for (ServerPlayer player : this.players) {
                        if (isRestarting) player.connection.disconnect(net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(org.spigotmc.SpigotConfig.restartMessage), org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN); else // Paper - kick event cause (cause is never used here)
                        player.connection.disconnect(java.util.Objects.requireNonNullElseGet(this.server.server.shutdownMessage(), net.kyori.adventure.text.Component::empty)); // CraftBukkit - add custom shutdown message // Paper - Adventure
                    }
                    // CraftBukkit end

                    // Paper start - Configurable player collision; Remove collideRule team if it exists
                    if (this.collideRuleTeamName != null) {
                        final net.minecraft.world.scores.Scoreboard scoreboard = this.getServer().getLevel(Level.OVERWORLD).getScoreboard();
                        final PlayerTeam team = scoreboard.getPlayersTeam(this.collideRuleTeamName);
                        if (team != null) scoreboard.removePlayerTeam(team);
            """);
            source.insert("after PlayerList/removeAll()/for_loop", "        // Paper end - Configurable player collision\n");
        } else {
            source.insert("before PlayerList/removeAllForShutdown()/call copyOf", """
                    // Paper start - restart reasons
                    removeAllForShutdown(false);
                }
                public void removeAllForShutdown(final boolean isRestarting) {
                    // Paper end - restart reasons
            """);
            source.replace("PlayerList/removeAllForShutdown()/call disconnectForShutdown", """
                        // Paper start - restart reasons
                        final Component reason = io.papermc.paper.adventure.PaperAdventure.asVanilla(
                            java.util.Objects.requireNonNullElseGet(
                                isRestarting
                                    ? io.papermc.paper.configuration.GlobalConfiguration.get().messages.kick.restart
                                    : this.server.server.shutdownMessage(),
                                net.kyori.adventure.text.Component::empty
                            )
                        );
                        final io.papermc.paper.connection.DisconnectionReason disconnectionReason = io.papermc.paper.connection.DisconnectionReason.game(
                            isRestarting ? org.bukkit.event.player.PlayerKickEvent.Cause.RESTART_COMMAND : org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN
                        );
                        final net.minecraft.network.DisconnectionDetails disconnectionDetails = disconnectionReason.toDetails(reason);
                        player.connection.disconnectForShutdown(disconnectionDetails);
                        // Paper end - restart reasons
                    }

                    // Paper start - Configurable player collision; Remove collideRule team if it exists
                    if (this.collideRuleTeamName != null) {
                        final net.minecraft.world.scores.Scoreboard scoreboard = this.getServer().getLevel(Level.OVERWORLD).getScoreboard();
                        final PlayerTeam team = scoreboard.getPlayerTeam(this.collideRuleTeamName);
                        if (team != null) scoreboard.removePlayerTeam(team);
            """);
            source.insert("after PlayerList/removeAllForShutdown()/enhanced_for_loop", "        // Paper end - Configurable player collision\n");
        }
        source.replace("PlayerList/broadcastChatMessage(PlayerChatMessage, ServerPlayer, ChatType.Bound)/call broadcastChatMessage", """
                // Paper start
                this.broadcastChatMessage(message, sender, chatType, null);
            }
            public void broadcastChatMessage(final PlayerChatMessage message, final ServerPlayer sender, final ChatType.Bound chatType, final @Nullable Function<net.kyori.adventure.audience.Audience, Component> unsignedFunction) {
                // Paper end
                this.broadcastChatMessage(message, sender::shouldFilterMessageTo, sender, chatType, unsignedFunction); // Paper
        """);
        source.insert("before PlayerList/broadcastChatMessage(PlayerChatMessage, Predicate<ServerPlayer>, ServerPlayer, ChatType.Bound)/call verifyChatTrusted", """
                // Paper start
                this.broadcastChatMessage(message, isFiltered, senderPlayer, chatType, null);
            }
            public void broadcastChatMessage(final PlayerChatMessage message, final Predicate<ServerPlayer> isFiltered, final @Nullable ServerPlayer senderPlayer, final ChatType.Bound chatType, final @Nullable Function<net.kyori.adventure.audience.Audience, Component> unsignedFunction) {
                // Paper end
        """);
        source.replace("PlayerList/broadcastChatMessage(PlayerChatMessage, Predicate<ServerPlayer>, ServerPlayer, ChatType.Bound)/call logChatMessage", """
                this.server.logChatMessage((unsignedFunction == null ? message.decoratedContent() : unsignedFunction.apply(this.server.console)), chatType, trusted ? null : "Not Secure"); // Paper
        """);
        source.insert("before PlayerList/broadcastChatMessage(PlayerChatMessage, Predicate<ServerPlayer>, ServerPlayer, ChatType.Bound)/player", """
                Packet<?> disguised = senderPlayer != null && unsignedFunction == null ? new net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket(tracked.content(), chatType) : null; // Paper - don't send player chat packets from vanished players
        """);
        source.replace("PlayerList/broadcastChatMessage(PlayerChatMessage, Predicate<ServerPlayer>, ServerPlayer, ChatType.Bound)/call sendChatMessage", """
                    // Paper start - don't send player chat packets from vanished players
                    if (senderPlayer != null && !player.getBukkitEntity().canSee(senderPlayer.getBukkitEntity())) {
                        player.connection.send(unsignedFunction != null
                            ? new net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket(unsignedFunction.apply(player.getBukkitEntity()), chatType)
                            : disguised);
                        continue;
                    }
                    player.sendChatMessage(tracked, filtered, chatType, unsignedFunction == null ? null : unsignedFunction.apply(player.getBukkitEntity()));
                    // Paper end
        """);
        source.replace("PlayerList/getPlayerStats(Player)/player", """
            // CraftBukkit start
            public ServerStatsCounter getPlayerStats(final ServerPlayer player) {
        """);
        source.replace("PlayerList/getPlayerStats(Player)/call id", """
                ServerStatsCounter playerStatsCounter = player.getStats();
                if (playerStatsCounter == null) {
                    return this.getPlayerStats(gameProfile);
                } else {
                    return playerStatsCounter;
                }
            }
            public ServerStatsCounter getPlayerStats(final GameProfile gameProfile) {
        """);
        source.replace("after PlayerList/getPlayerStats(Player)/new ServerStatsCounter", "after PlayerList/getPlayerStats(Player)/call computeIfAbsent", "");
        source.insert("after PlayerList/getPlayerStats(Player)", "    // CraftBukkit end\n");
        source.replace("PlayerList/getPlayerAdvancements(ServerPlayer)/call get", "        PlayerAdvancements result = player.getAdvancements(); // CraftBukkit\n");
        source.replace("PlayerList/getPlayerAdvancements(ServerPlayer)/call put", "            // this.advancements.put(uuid, result); // CraftBukkit\n");
        source.replace("PlayerList/setViewDistance(int)/call broadcastAll", """
                //this.broadcastAll(new ClientboundSetChunkCacheRadiusPacket(viewDistance)); // Paper - rewrite chunk system
        """);
        source.replace("PlayerList/setSimulationDistance(int)/call broadcastAll", """
                //this.broadcastAll(new ClientboundSetSimulationDistancePacket(simulationDistance)); // Paper - rewrite chunk system
        """);
        if (source.version().equals("26.3")) {
            source.replace("before PlayerList/reloadResources()/call values", "after PlayerList/reloadResources()/call reload", """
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
                        player.getAdvancements().flushDirty(player, false); // CraftBukkit - trigger immediate flush of advancements
            """);
        } else {
            source.replace("before PlayerList/reloadResources()/call values", "after PlayerList/reloadResources()/call reload", """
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
                        player.getAdvancements().save(); // Paper - save before reloading, so progress gained since the last save is not lost
                        player.getAdvancements().reload(this.server.getAdvancements());
                        player.getAdvancements().flushDirty(player, false); // CraftBukkit - trigger immediate flush of advancements
            """);
        }
        source.insert("after PlayerList/reloadResources()/enhanced_for_loop [1/2]", "        // CraftBukkit end\n");
        source.insert("before PlayerList/reloadResources()/call broadcastAll", """
                // Paper start - API for updating recipes on clients
            }
            public void reloadTagData() {
        """);
        source.insert("before PlayerList/reloadResources()/call getRecipeManager", """
                // CraftBukkit start
                // this.reloadRecipes(); // Paper - do not reload recipes just because tag data was reloaded
                // Paper end - API for updating recipes on clients
            }

            public void reloadRecipes() {
                // CraftBukkit end
        """);
    }
}
