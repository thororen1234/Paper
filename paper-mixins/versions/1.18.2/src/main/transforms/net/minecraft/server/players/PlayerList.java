package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import co.aikar.timings.MinecraftTimings;
        """);
        source.insert("after use io", """
        import io.papermc.paper.adventure.PaperAdventure;
        """);
        source.insert("before access ClientboundEntityEventPacket", """
        import net.minecraft.network.protocol.game.ClientboundDisconnectPacket;
        """);
        source.insert("after access Blocks", """
        import net.minecraft.world.level.block.RespawnAnchorBlock;
        """);
        source.insert("before access Team", """
        import net.minecraft.world.scores.Scoreboard; // Paper
        """);
        source.insert("before access base", """
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        """);
        source.insert("after PlayerList/whitelist", """
            private final Map<UUID, ServerPlayer> pendingPlayers = Maps.newHashMap(); // Paper
        """);
        source.replace("PlayerList/maxPlayers", """
            protected int maxPlayers; public final void setMaxPlayers(int maxPlayers) { this.maxPlayers = maxPlayers; } // Paper - remove final and add setter
        """);
        source.insert("after PlayerList/playersByName", """
            public @Nullable String collideRuleTeamName; // Paper - Team name used for collideRule
        """);
        source.replace("after PlayerList/<init>(MinecraftServer, RegistryAccess.Frozen, PlayerDataStorage, int)/type_cast", "after PlayerList/<init>(MinecraftServer, RegistryAccess.Frozen, PlayerDataStorage, int)/call addCompleter", """
                server.console = new com.destroystokyo.paper.console.TerminalConsoleCommandSender(); // Paper
        """);
        source.insert("after PlayerList/<init>(MinecraftServer, RegistryAccess.Frozen, PlayerDataStorage, int)", """
            abstract public void loadAndSaveFiles(); // Paper - moved from DedicatedPlayerList constructor
        """);
        source.insert("head PlayerList/placeNewPlayer(Connection, ServerPlayer)", """
                player.isRealPlayer = true; // Paper - Chunk priority
                ServerPlayer prev = pendingPlayers.put(player.getUUID(), player);// Paper
                if (prev != null) {
                    disconnectPendingPlayer(prev);
                }
                player.networkManager = connection; // Paper
                player.loginTime = System.currentTimeMillis(); // Paper
        """);
        source.replace("after PlayerList/placeNewPlayer(Connection, ServerPlayer)/use bukkit", "after PlayerList/placeNewPlayer(Connection, ServerPlayer)/if [1/17]", """
                }String lastKnownName = s; // Paper
        """);
        source.replace("before PlayerList/placeNewPlayer(Connection, ServerPlayer)/if [2/17]", "before PlayerList/placeNewPlayer(Connection, ServerPlayer)/dataresult", """
                // Paper start - move logic in Entity to here, to use bukkit supplied world UUID.
                if (nbttagcompound != null && nbttagcompound.contains("WorldUUIDMost") && nbttagcompound.contains("WorldUUIDLeast")) {
                    UUID uid = new UUID(nbttagcompound.getLong("WorldUUIDMost"), nbttagcompound.getLong("WorldUUIDLeast"));
                    org.bukkit.World bWorld = org.bukkit.Bukkit.getServer().getWorld(uid);
                    if (bWorld != null) {
                        resourcekey = ((CraftWorld) bWorld).getHandle().dimension();
                    } else {
                        resourcekey = Level.OVERWORLD;
                    }
                } else if (nbttagcompound != null) {
                    // Vanilla migration support
                    // Paper end
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer)/call setLevel [1/2]", """
                if (nbttagcompound == null) player.fudgeSpawnLocation(worldserver1); // Paper - only move to spawn on first login, otherwise, stay where you are....

        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer)/s1", """
                // Paper start - make s1 final
                final String s1;
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer)/call toString", """
                    s1 = com.destroystokyo.paper.PaperConfig.logPlayerIpAddresses ? connection.getRemoteAddress().toString() : "<ip address withheld>"; // Paper
                } else {
                    s1 = "local";
        """);
        source.insert("after PlayerList/placeNewPlayer(Connection, ServerPlayer)/if [4/17]", """
                // Paper end
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer)/ev", """
                org.spigotmc.event.player.PlayerSpawnLocationEvent ev = new com.destroystokyo.paper.event.player.PlayerInitialSpawnEvent(spawnPlayer, spawnPlayer.getLocation()); // Paper use our duplicate event
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer)/call getYaw", """
                // Paper start - set raw so we aren't fully joined to the world (not added to chunk or world)
                player.setPosRaw(loc.getX(), loc.getY(), loc.getZ());
                player.setRot(loc.getYaw(), loc.getPitch());
                // Paper end
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer)/call isFlat", """
                playerconnection.send(new ClientboundLoginPacket(player.getId(), worlddata.isHardcore(), player.gameMode.getGameModeForPlayer(), player.gameMode.getPreviousGameModeForPlayer(), this.server.levelKeys(), this.registryHolder, worldserver1.dimensionTypeRegistration(), worldserver1.dimension(), BiomeManager.obfuscateSeed(worldserver1.getSeed()), this.getMaxPlayers(), worldserver1.getChunkSource().chunkMap.playerChunkManager.getTargetSendDistance(), worldserver1.getChunkSource().chunkMap.playerChunkManager.getTargetTickViewDistance(), flag1, !flag, worldserver1.isDebug(), worldserver1.isFlat())); // Paper - replace old player chunk management
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer)/chatmessage", """
                // Paper start - async load spawn in chunk
                ServerLevel finalWorldserver = worldserver1;
                int chunkX = loc.getBlockX() >> 4;
                int chunkZ = loc.getBlockZ() >> 4;
                final net.minecraft.world.level.ChunkPos pos = new net.minecraft.world.level.ChunkPos(chunkX, chunkZ);
                net.minecraft.server.level.ChunkMap playerChunkMap = worldserver1.getChunkSource().chunkMap;
                net.minecraft.server.level.DistanceManager distanceManager = playerChunkMap.distanceManager;
                distanceManager.addTicket(net.minecraft.server.level.TicketType.LOGIN, pos, 31, pos.toLong());
                worldserver1.getChunkSource().markAreaHighPriority(pos, 28, 3); // Paper - Chunk priority
                worldserver1.getChunkSource().getChunkAtAsynchronously(chunkX, chunkZ, true, false).thenApply(chunk -> { // Paper - Chunk priority
                    net.minecraft.server.level.ChunkHolder updatingChunk = playerChunkMap.getUpdatingChunkIfPresent(pos.toLong());
                    if (updatingChunk != null) {
                        return updatingChunk.getEntityTickingChunkFuture();
                    } else {
                        return java.util.concurrent.CompletableFuture.completedFuture(chunk);
                    }
                }).thenAccept(chunk -> {
                    playerconnection.playerJoinReady = () -> {
                        postChunkLoadJoin(
                            player, finalWorldserver, connection, playerconnection,
                            nbttagcompound, s1, lastKnownName
                        );
                    };
                });
            }

            public ServerPlayer getActivePlayer(UUID uuid) {
                ServerPlayer player = this.playersByUUID.get(uuid);
                return player != null ? player : pendingPlayers.get(uuid);
            }

            void disconnectPendingPlayer(ServerPlayer entityplayer) {
                TranslatableComponent msg = new TranslatableComponent("multiplayer.disconnect.duplicate_login", new Object[0]);
                entityplayer.networkManager.send(new ClientboundDisconnectPacket(msg), (future) -> {
                    entityplayer.networkManager.disconnect(msg);
                    entityplayer.networkManager = null;
                });
            }

            private void postChunkLoadJoin(ServerPlayer player, ServerLevel worldserver1, Connection networkmanager, ServerGamePacketListenerImpl playerconnection, CompoundTag nbttagcompound, String s1, String s) {
                pendingPlayers.remove(player.getUUID(), player);
                if (!networkmanager.isConnected()) {
                    return;
                }
                player.didPlayerJoinEvent = true;
                // Paper end
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer)/joinMessage", """
                Component joinMessage = chatmessage; // Paper - Adventure
        """);
        source.replace("after PlayerList/placeNewPlayer(Connection, ServerPlayer)/access playersByUUID", "before PlayerList/placeNewPlayer(Connection, ServerPlayer)/bukkitPlayer", """
                // this.broadcastAll(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER, new EntityPlayer[]{entityplayer})); // CraftBukkit - replaced with loop below

                // Paper start - correctly register player BEFORE PlayerJoinEvent, so the entity is valid and doesn't require tick delay hacks
                player.supressTrackerForLogin = true;
                worldserver1.addNewPlayer(player);
                this.server.getCustomBossEvents().onPlayerConnect(player); // see commented out section below worldserver.addPlayerJoin(entityplayer);
                mountSavedVehicle(player, worldserver1, nbttagcompound);
                // Paper end
                // CraftBukkit start
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer)/playerJoinEvent", """
                PlayerJoinEvent playerJoinEvent = new PlayerJoinEvent(bukkitPlayer, PaperAdventure.asAdventure(chatmessage)); // Paper - Adventure
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer)/call getJoinMessage", """
                final net.kyori.adventure.text.Component jm = playerJoinEvent.joinMessage();
        """);
        source.replace("before PlayerList/placeNewPlayer(Connection, ServerPlayer)/call length", "after PlayerList/placeNewPlayer(Connection, ServerPlayer)/enhanced_for_loop", """
                if (jm != null && !jm.equals(net.kyori.adventure.text.Component.empty())) { // Paper - Adventure
                    joinMessage = PaperAdventure.asVanilla(jm); // Paper - Adventure
                    // Paper start - Removed sendAll for loop and broadcasted to console also
                    this.server.getPlayerList().broadcastMessage(joinMessage, ChatType.SYSTEM, Util.NIL_UUID); // Paper - Adventure
                    // Paper end
        """);
        source.insert("after PlayerList/placeNewPlayer(Connection, ServerPlayer)/access sentListPacket", """
                player.supressTrackerForLogin = false; // Paper
                ((ServerLevel)player.level).getChunkSource().chunkMap.addEntity(player); // Paper - track entity now
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer)/if [12/17]", """
                // Paper start - move vehicle into method so it can be called above - short circuit around that code
                onPlayerJoinFinish(player, worldserver1, s1);
                // Send empty chunk, so players aren't stuck in the world loading screen
                net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> plains = worldserver1.registryAccess().registryOrThrow(net.minecraft.core.Registry.BIOME_REGISTRY)
                    .getHolderOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS);
                player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket(
                    new net.minecraft.world.level.chunk.EmptyLevelChunk(worldserver1, player.chunkPosition(), plains),
                    worldserver1.getLightEngine(), null, null, true, false)
                );
            }
            private void mountSavedVehicle(ServerPlayer player, ServerLevel worldserver1, CompoundTag nbttagcompound) {
                // Paper end
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer)/call addWithUUID", """
                        return !finalWorldServer.addWithUUID(entity1, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.MOUNT) ? null : entity1; // Paper
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer)/call initInventoryMenu", """
                // Paper start
            }
            public void onPlayerJoinFinish(ServerPlayer player, ServerLevel worldserver1, String s1) {
                // Paper end
        """);
        source.insert("after PlayerList/placeNewPlayer(Connection, ServerPlayer)/call initInventoryMenu", """
                // CraftBukkit - Moved from above, added world
                // Paper start - Add to collideRule team if needed
                final Scoreboard scoreboard = this.getServer().getLevel(Level.OVERWORLD).getScoreboard();
                final PlayerTeam collideRuleTeam = scoreboard.getPlayerTeam(this.collideRuleTeamName);
                if (this.collideRuleTeamName != null && collideRuleTeam != null && player.getTeam() == null) {
                    scoreboard.addPlayerToTeam(player.getScoreboardName(), collideRuleTeam);
                }
                // Paper end
        """);
        source.insert("after PlayerList/save(ServerPlayer)/return", """
                if (!player.didPlayerJoinEvent) return; // Paper - If we never fired PJE, we disconnected during login. Data has not changed, and additionally, our saved vehicle is not loaded! If we save now, we will lose our vehicle (CraftBukkit bug)
                player.lastSave = MinecraftServer.currentTick; // Paper
        """);
        source.replace("before PlayerList/remove(ServerPlayer)", "head PlayerList/remove(ServerPlayer)", """
            public net.kyori.adventure.text.Component remove(ServerPlayer entityplayer) { // Paper - return Component
                // Paper start
                return this.remove(entityplayer, net.kyori.adventure.text.Component.translatable("multiplayer.player.left", net.kyori.adventure.text.format.NamedTextColor.YELLOW, com.destroystokyo.paper.PaperConfig.useDisplayNameInQuit ? entityplayer.getBukkitEntity().displayName() : net.kyori.adventure.text.Component.text(entityplayer.getScoreboardName())));
            }
            public net.kyori.adventure.text.Component remove(ServerPlayer entityplayer, net.kyori.adventure.text.Component leaveMessage) {
                // Paper end
        """);
        source.replace("PlayerList/remove(ServerPlayer)/call closeContainer", """
                    entityplayer.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.DISCONNECT); // Paper
        """);
        source.replace("before PlayerList/remove(ServerPlayer)/plus", "after PlayerList/remove(ServerPlayer)/call callEvent", """
                PlayerQuitEvent playerQuitEvent = new PlayerQuitEvent(entityplayer.getBukkitEntity(), leaveMessage, entityplayer.quitReason); // Paper - quit reason
                if (entityplayer.didPlayerJoinEvent) this.cserver.getPluginManager().callEvent(playerQuitEvent); // Paper - if we disconnected before join ever fired, don't fire quit
        """);
        source.replace("PlayerList/remove(ServerPlayer)/call doTick", """
                if (server.isSameThread()) entityplayer.doTick(); // SPIGOT-924 // Paper - don't tick during emergency shutdowns (Watchdog)
        """);
        source.replace("after PlayerList/remove(ServerPlayer)/call doTick", "before PlayerList/remove(ServerPlayer)/call save", """
                // CraftBukkit end

                // Paper start - Remove from collideRule team if needed
                if (this.collideRuleTeamName != null) {
                    final Scoreboard scoreBoard = this.server.getLevel(Level.OVERWORLD).getScoreboard();
                    final PlayerTeam team = scoreBoard.getPlayersTeam(this.collideRuleTeamName);
                    if (entityplayer.getTeam() == team && team != null) {
                        scoreBoard.removePlayerFromTeam(entityplayer.getScoreboardName(), team);
                    }
                }
                // Paper end

                // Paper - Drop carried item when player has disconnected
                if (!entityplayer.containerMenu.getCarried().isEmpty()) {
                    net.minecraft.world.item.ItemStack carried = entityplayer.containerMenu.getCarried();
                    entityplayer.containerMenu.setCarried(net.minecraft.world.item.ItemStack.EMPTY);
                    entityplayer.drop(carried, false);
                }
                // Paper end

        """);
        source.insert("after PlayerList/remove(ServerPlayer)/entity1", """
                            // Paper start
                            if (entity1 instanceof net.minecraft.world.entity.npc.AbstractVillager villager) {
                                final net.minecraft.world.entity.player.Player human = villager.getTradingPlayer();
                                if (human != null) {
                                    villager.setTradingPlayer(null);
                                }
                            }
                            // Paper end
        """);
        source.insert("after PlayerList/remove(ServerPlayer)/if [4/5]", """
                // Paper start
                entityplayer1 = pendingPlayers.get(uuid);
                if (entityplayer1 == entityplayer) {
                    pendingPlayers.remove(uuid);
                }
                entityplayer.networkManager = null;
                // Paper end
        """);
        source.replace("before PlayerList/remove(ServerPlayer)/return", "tail PlayerList/remove(ServerPlayer)", """
                return entityplayer.didPlayerJoinEvent ? playerQuitEvent.quitMessage() : null; // CraftBukkit // Paper - Adventure // Paper - don't print quit if we never printed join
        """);
        source.replace("before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile, String)/call equals", "before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile, String)/call add", """
                    if (entityplayer.getUUID().equals(uuid) || (com.destroystokyo.paper.PaperConfig.isProxyOnlineMode() && entityplayer.getGameProfile().getName().equalsIgnoreCase(gameprofile.getName()))) { // Paper - validate usernames
        """);
        source.insert("after PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile, String)/for_loop", """
                // Paper start - check pending players too
                entityplayer = pendingPlayers.get(uuid);
                if (entityplayer != null) {
                    this.pendingPlayers.remove(uuid);
                    disconnectPendingPlayer(entityplayer);
                }
                // Paper end
        """);
        source.replace("after PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile, String)/call save", "tail PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile, String)/block [4/12]", """
                    entityplayer.connection.disconnect(new TranslatableComponent("multiplayer.disconnect.duplicate_login", new Object[0]), org.bukkit.event.player.PlayerKickEvent.Cause.DUPLICATE_LOGIN); // Paper - kick event cause
        """);
        source.replace("before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile, String)/call getBans", "after PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile, String)/gameprofilebanentry", """
                // Paper start - Fix MC-158900
                UserBanListEntry gameprofilebanentry;
                if (getBans().isBanned(gameprofile) && (gameprofilebanentry = getBans().get(gameprofile)) != null) {
                    // Paper end
        """);
        source.replace("before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile, String)/call disallow [1/4]", "before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile, String)/ipbanentry", """
                    event.disallow(PlayerLoginEvent.Result.KICK_BANNED, PaperAdventure.asAdventure(chatmessage)); // Paper - Adventure
                } else if (!this.isWhitelisted(gameprofile, event)) { // Paper
                    //chatmessage = new ChatMessage("multiplayer.disconnect.not_whitelisted"); // Paper
                    //event.disallow(PlayerLoginEvent.Result.KICK_WHITELIST, org.spigotmc.SpigotConfig.whitelistMessage); // Spigot // Paper - moved to isWhitelisted
                } else if (this.getIpBans().isBanned(socketaddress) && getIpBans().get(socketaddress) != null && !this.getIpBans().get(socketaddress).hasExpired()) { // Paper - fix NPE with temp ip bans
        """);
        source.replace("before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile, String)/call disallow [3/4]", "tail PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile, String)/block [8/12]", """
                    event.disallow(PlayerLoginEvent.Result.KICK_BANNED, PaperAdventure.asAdventure(chatmessage)); // Paper - Adventure
        """);
        source.replace("after PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile, String)/greater_than_equal", "after PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile, String)/access KICK_FULL", """
                        event.disallow(PlayerLoginEvent.Result.KICK_FULL, net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(org.spigotmc.SpigotConfig.serverFullMessage)); // Spigot // Paper - Adventure
        """);
        source.replace("after PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile, String)/call getResult", "after PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile, String)/call getKickMessage", """
                    loginlistener.disconnect(PaperAdventure.asVanilla(event.kickMessage())); // Paper - Adventure
        """);
        source.insert("head PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)", """
                // Paper start
                return respawn(entityplayer, worldserver, flag, location, avoidSuffocation, new org.bukkit.event.player.PlayerRespawnEvent.RespawnFlag[0]);
            }

            public ServerPlayer respawn(ServerPlayer entityplayer, ServerLevel worldserver, boolean flag, Location location, boolean avoidSuffocation, org.bukkit.event.player.PlayerRespawnEvent.RespawnFlag...respawnFlags) {
                // Paper end
        """);
        source.replace("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/flag2", "before PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/if [1/13]", """

                // Paper start
                boolean isBedSpawn = false;
                boolean isAnchorSpawn = false;
                boolean isRespawn = false;
                boolean isLocAltered = false; // Paper - Fix SPIGOT-5989
                // Paper end

                // CraftBukkit start - fire PlayerRespawnEvent
        """);
        source.replace("PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/isBedSpawn", """
                    // boolean isBedSpawn = false; // Paper - moved up
        """);
        source.replace("PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/call findRespawnPositionAndUseSpawnBlock", """
                            optional = net.minecraft.world.entity.player.Player.findRespawnPositionAndUseSpawnBlock(worldserver1, blockposition, f, flag1, true); // Paper - Fix SPIGOT-5989
        """);
        source.insert("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/flag3", """
                            isAnchorSpawn = flag3; // Paper - Fix anchor respawn acting as a bed respawn from the end portal
        """);
        source.replace("before PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/call dimension [1/2]", "before PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/assignment [7/13]", """
                            entityplayer1.setRespawnPosition(worldserver1.dimension(), blockposition, f, flag1, false, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.PLAYER_RESPAWN); // Paper - PlayerSetSpawnEvent
        """);
        source.replace("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/new ClientboundGameEventPacket", "tail PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/block [10/19]", """
                            entityplayer1.setRespawnPosition(null, null, 0f, false, false, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.PLAYER_RESPAWN); // CraftBukkit - SPIGOT-5988: Clear respawn location when obstructed // Paper - PlayerSetSpawnEvent
        """);
        source.replace("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/call getSpawnPoint", "after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/plus [1/2]", """
                        location = new Location(worldserver1.getWorld(), (double) ((float) blockposition.getX() + 0.5F), (double) ((float) blockposition.getY() + 0.1F), (double) ((float) blockposition.getZ() + 0.5F), worldserver1.levelData.getSpawnAngle(), 0.0F); // Paper - use world spawn angle
        """);
        source.replace("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/respawnPlayer", "after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/respawnEvent", """
                    PlayerRespawnEvent respawnEvent = new PlayerRespawnEvent(respawnPlayer, location, isBedSpawn && !isAnchorSpawn, isAnchorSpawn, com.google.common.collect.ImmutableSet.<org.bukkit.event.player.PlayerRespawnEvent.RespawnFlag>builder().add(respawnFlags)); // Paper - Fix anchor respawn acting as a bed respawn from the end portal
        """);
        source.replace("before PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/call getRespawnLocation", "before PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/call reset", """
                    // Paper start - Fix SPIGOT-5989
                    if (!location.equals(respawnEvent.getRespawnLocation()) ) {
                        location = respawnEvent.getRespawnLocation();
                        isLocAltered = true;
                    }
                    // Paper end
        """);
        source.insert("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/call reset", """
                    isRespawn = true; // Paper
        """);
        source.replace("PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/less_than", """
                worldserver1.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.POST_TELEPORT, new net.minecraft.world.level.ChunkPos(location.getBlockX() >> 4, location.getBlockZ() >> 4), 1, entityplayer.getId()); // Paper
                while (avoidSuffocation && !worldserver1.noCollision(entityplayer1, entityplayer1.getBoundingBox(), true) && entityplayer1.getY() < (double) worldserver1.getMaxBuildHeight()) { // Paper - make sure this loads chunks, we default to NOT loading now
        """);
        source.replace("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/call isFlat", "before PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/call spawnIn", """
                entityplayer1.connection.send(new ClientboundSetChunkCacheRadiusPacket(worldserver1.getChunkSource().chunkMap.playerChunkManager.getTargetSendDistance())); // Spigot // Paper - replace old player chunk management
                entityplayer1.connection.send(new ClientboundSetSimulationDistancePacket(worldserver1.getChunkSource().chunkMap.playerChunkManager.getTargetTickViewDistance())); // Spigot // Paper - replace old player chunk management
        """);
        source.replace("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/call setHealth", "after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/new ClientboundSoundPacket", """
                // Paper start - Fix SPIGOT-5989
                if (flag2 && !isLocAltered) {
                    BlockState data = worldserver1.getBlockState(blockposition);
                    worldserver1.setBlock(blockposition, data.setValue(RespawnAnchorBlock.CHARGE, data.getValue(RespawnAnchorBlock.CHARGE) - 1), 3);
                    entityplayer1.connection.send(new ClientboundSoundPacket(SoundEvents.RESPAWN_ANCHOR_DEPLETE, SoundSource.BLOCKS, (double) location.getX(), (double) location.getY(), (double) location.getZ(), 1.0F, 1.0F));
                // Paper end
        """);
        source.insert("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean)/if [13/13]", """

                // Paper start
                if (isRespawn) {
                    cserver.getPluginManager().callEvent(new com.destroystokyo.paper.event.player.PlayerPostRespawnEvent(entityplayer.getBukkitEntity(), location, isBedSpawn));
                }
                // Paper end

        """);
        source.insert("head PlayerList/sendPlayerPermissionLevel(ServerPlayer, int)", """
                // Paper start - add recalculatePermissions parameter
                this.sendPlayerPermissionLevel(player, permissionLevel, true);
            }
            public void sendPlayerPermissionLevel(ServerPlayer player, int permissionLevel, boolean recalculatePermissions) {
                // Paper end
        """);
        source.insert("before PlayerList/sendPlayerPermissionLevel(ServerPlayer, int)/call getBukkitEntity", """
                if (recalculatePermissions) { // Paper
        """);
        source.insert("tail PlayerList/sendPlayerPermissionLevel(ServerPlayer, int)", """
                } // Paper
        """);
        source.insert("before PlayerList/isWhiteListed(GameProfile)", """
            // Paper start
        """);
        source.replace("head PlayerList/isWhiteListed(GameProfile)", "tail PlayerList/isWhiteListed(GameProfile)", """
                return isWhitelisted(profile, null);
        """);
        source.insert("after PlayerList/isWhiteListed(GameProfile)", """
            public boolean isWhitelisted(GameProfile gameprofile, org.bukkit.event.player.PlayerLoginEvent loginEvent) {
                boolean isOp = this.ops.contains(gameprofile);
                boolean isWhitelisted = !this.doWhiteList || isOp || this.whitelist.contains(gameprofile);
                final com.destroystokyo.paper.event.profile.ProfileWhitelistVerifyEvent event;
                event = new com.destroystokyo.paper.event.profile.ProfileWhitelistVerifyEvent(net.minecraft.server.MCUtil.toBukkit(gameprofile), this.doWhiteList, isWhitelisted, isOp, org.spigotmc.SpigotConfig.whitelistMessage);
                event.callEvent();
                if (!event.isWhitelisted()) {
                    if (loginEvent != null) {
                        loginEvent.disallow(PlayerLoginEvent.Result.KICK_WHITELIST, net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(event.getKickMessage() == null ? org.spigotmc.SpigotConfig.whitelistMessage : event.getKickMessage()));
                    }
                    return false;
                }
                return true;
            }
            // Paper end
        """);
        source.insert("head PlayerList/saveAll()", """
                // Paper start - incremental player saving
                this.saveAll(-1);
            }

            public void saveAll(int interval) {
                net.minecraft.server.MCUtil.ensureMain("Save Players" , () -> { // Paper - Ensure main
                MinecraftTimings.savePlayers.startTiming(); // Paper
                int numSaved = 0;
                long now = MinecraftServer.currentTick;
        """);
        source.replace("after PlayerList/saveAll()/i", "after PlayerList/saveAll()/call get", """
                    ServerPlayer entityplayer = this.players.get(i);
                    if (interval == -1 || now - entityplayer.lastSave >= interval) {
                        this.save(entityplayer);
                        if (interval != -1 && ++numSaved <= com.destroystokyo.paper.PaperConfig.maxPlayerAutoSavePerTick) { break; }
                    }
                    // Paper end
        """);
        source.replace("after PlayerList/saveAll()/for_loop", "tail PlayerList/saveAll()", """
                MinecraftTimings.savePlayers.stopTiming(); // Paper
                return null; }); // Paper - ensure main
        """);
        source.insert("head PlayerList/setUsingWhiteList(boolean)", """
                new com.destroystokyo.paper.event.server.WhitelistToggleEvent(whitelistEnabled).callEvent();
        """);
        source.insert("head PlayerList/removeAll()", """
                // Paper start - Extract method to allow for restarting flag
                this.removeAll(false);
            }

            public void removeAll(boolean isRestarting) {
                // Paper end
        """);
        source.replace("after PlayerList/removeAll()/player", "after PlayerList/removeAll()/call disconnect", """
                    if (isRestarting) player.connection.disconnect(org.spigotmc.SpigotConfig.restartMessage, org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN); else // Paper - kick event cause (cause is never used here)
                    player.connection.disconnect(this.server.server.shutdownMessage(), org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN); // CraftBukkit - add custom shutdown message // Paper - Adventure & KickEventCause (cause is never used here)
        """);
        source.insert("tail PlayerList/removeAll()", """
                // Paper start - Remove collideRule team if it exists
                if (this.collideRuleTeamName != null) {
                    final Scoreboard scoreboard = this.getServer().getLevel(Level.OVERWORLD).getScoreboard();
                    final PlayerTeam team = scoreboard.getPlayersTeam(this.collideRuleTeamName);
                    if (team != null) scoreboard.removePlayerTeam(team);
                }
                // Paper end
        """);
        source.replace("before PlayerList/getPlayerStats(ServerPlayer)/return", "tail PlayerList/getPlayerStats(ServerPlayer)", """
                return serverstatisticmanager == null ? this.getPlayerStats(entityhuman.getUUID(), entityhuman.getGameProfile().getName()) : serverstatisticmanager; // Paper - use username and not display name
        """);
        source.replace("after PlayerList/setViewDistance(int)/assignment", "before PlayerList/setViewDistance(int)/iterator", """
                //this.broadcastAll(new ClientboundSetChunkCacheRadiusPacket(viewDistance)); // Paper - move into setViewDistance
        """);
        source.replace("after PlayerList/setSimulationDistance(int)/assignment", "before PlayerList/setSimulationDistance(int)/iterator", """
                //this.broadcastAll(new ClientboundSetSimulationDistancePacket(simulationDistance)); // Paper - handled by playerchunkloader
        """);
    }
}
