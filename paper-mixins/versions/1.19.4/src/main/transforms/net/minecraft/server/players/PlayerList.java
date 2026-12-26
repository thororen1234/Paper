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
        source.insert("before access Team", """
        import net.minecraft.world.scores.Scoreboard; // Paper
        """);
        source.replace("PlayerList/maxPlayers", """
            protected int maxPlayers; public final void setMaxPlayers(int maxPlayers) { this.maxPlayers = maxPlayers; } // Paper - remove final and add setter
        """);
        source.insert("after PlayerList/playersByName", """
            public @Nullable String collideRuleTeamName; // Paper - Team name used for collideRule
        """);
        source.replace("after PlayerList/<init>(MinecraftServer, LayeredRegistryAccess<RegistryLayer>, PlayerDataStorage, int)/type_cast", "after PlayerList/<init>(MinecraftServer, LayeredRegistryAccess<RegistryLayer>, PlayerDataStorage, int)/call addCompleter", """
                server.console = new com.destroystokyo.paper.console.TerminalConsoleCommandSender(); // Paper
        """);
        source.insert("after PlayerList/<init>(MinecraftServer, LayeredRegistryAccess<RegistryLayer>, PlayerDataStorage, int)", """
            abstract public void loadAndSaveFiles(); // Paper - moved from DedicatedPlayerList constructor
        """);
        source.insert("head PlayerList/placeNewPlayer(Connection, ServerPlayer)", """
                player.isRealPlayer = true; // Paper
                player.loginTime = System.currentTimeMillis(); // Paper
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
                // Paper start
                if (nbttagcompound == null) {
                    player.spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT; // set Player SpawnReason to DEFAULT on first login
                    player.fudgeSpawnLocation(worldserver1); // only move to spawn on first login, otherwise, stay where you are....
                }
                // Paper end
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer)/call toString", """
                    s1 = io.papermc.paper.configuration.GlobalConfiguration.get().logging.logPlayerIpAddresses ? connection.getRemoteAddress().toString() : "<ip address withheld>"; // Paper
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
                playerconnection.send(new ClientboundLoginPacket(player.getId(), worlddata.isHardcore(), player.gameMode.getGameModeForPlayer(), player.gameMode.getPreviousGameModeForPlayer(), this.server.levelKeys(), this.synchronizedRegistries, worldserver1.dimensionTypeId(), worldserver1.dimension(), BiomeManager.obfuscateSeed(worldserver1.getSeed()), this.getMaxPlayers(), worldserver1.getChunkSource().chunkMap.playerChunkManager.getTargetSendDistance(), worldserver1.getChunkSource().chunkMap.playerChunkManager.getTargetTickViewDistance(), flag1, !flag, worldserver1.isDebug(), worldserver1.isFlat(), player.getLastDeathLocation())); // Paper - replace old player chunk management
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer)/joinMessage", """
                Component joinMessage = ichatmutablecomponent; // Paper - Adventure
        """);
        source.replace("before PlayerList/placeNewPlayer(Connection, ServerPlayer)/call send [9/12]", "before PlayerList/placeNewPlayer(Connection, ServerPlayer)/call add [2/2]", """
                // player.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(this.players)); // Paper
        """);
        source.replace("after PlayerList/placeNewPlayer(Connection, ServerPlayer)/access playersByUUID", "before PlayerList/placeNewPlayer(Connection, ServerPlayer)/bukkitPlayer", """
                // this.broadcastAll(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(entityplayer))); // CraftBukkit - replaced with loop below

                // Paper start - correctly register player BEFORE PlayerJoinEvent, so the entity is valid and doesn't require tick delay hacks
                player.supressTrackerForLogin = true;
                worldserver1.addNewPlayer(player);
                this.server.getCustomBossEvents().onPlayerConnect(player); // see commented out section below worldserver.addPlayerJoin(entityplayer);
                mountSavedVehicle(player, worldserver1, nbttagcompound);
                // Paper end
                // CraftBukkit start
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer)/playerJoinEvent", """
                PlayerJoinEvent playerJoinEvent = new PlayerJoinEvent(bukkitPlayer, PaperAdventure.asAdventure(ichatmutablecomponent)); // Paper - Adventure
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer)/call getJoinMessage", """
                final net.kyori.adventure.text.Component jm = playerJoinEvent.joinMessage();
        """);
        source.replace("before PlayerList/placeNewPlayer(Connection, ServerPlayer)/call length", "after PlayerList/placeNewPlayer(Connection, ServerPlayer)/enhanced_for_loop", """
                if (jm != null && !jm.equals(net.kyori.adventure.text.Component.empty())) { // Paper - Adventure
                    joinMessage = PaperAdventure.asVanilla(jm); // Paper - Adventure
                    this.server.getPlayerList().broadcastSystemMessage(joinMessage, false); // Paper - Adventure
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer)/i", """
                final List<ServerPlayer> onlinePlayers = Lists.newArrayListWithExpectedSize(this.players.size() - 1); // Paper - use single player info update packet
        """);
        source.replace("before PlayerList/placeNewPlayer(Connection, ServerPlayer)/if [10/17]", "before PlayerList/placeNewPlayer(Connection, ServerPlayer)/continue", """
                    if (entityplayer1 == player || !bukkitPlayer.canSee(entityplayer1.getBukkitEntity())) { // Paper - don't include joining player
        """);
        source.replace("before PlayerList/placeNewPlayer(Connection, ServerPlayer)/call of [2/2]", "tail PlayerList/placeNewPlayer(Connection, ServerPlayer)/block [14/30]", """
                    onlinePlayers.add(entityplayer1); // Paper - use single player info update packet
        """);
        source.insert("after PlayerList/placeNewPlayer(Connection, ServerPlayer)/for_loop", """
                // Paper start - use single player info update packet
                if (!onlinePlayers.isEmpty()) {
                    player.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(onlinePlayers));
                }
                // Paper end
        """);
        source.insert("after PlayerList/placeNewPlayer(Connection, ServerPlayer)/access sentListPacket", """
                player.supressTrackerForLogin = false; // Paper
                ((ServerLevel)player.level).getChunkSource().chunkMap.addEntity(player); // Paper - track entity now
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer)/call refresh", """
                //player.getEntityData().refresh(player); // CraftBukkit - BungeeCord#2321, send complete data to self on spawn Paper - THIS IS NOT NEEDED ANYMORE
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer)/if [12/17]", """
                // Paper start - move vehicle into method so it can be called above - short circuit around that code
                onPlayerJoinFinish(player, worldserver1, s1);
                // Paper start - Send empty chunk, so players aren't stuck in the world loading screen with our chunk system not sending chunks when dead
                if (player.isDeadOrDying()) {
                    net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> plains = worldserver1.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BIOME)
                        .getHolderOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS);
                    player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket(
                        new net.minecraft.world.level.chunk.EmptyLevelChunk(worldserver1, player.chunkPosition(), plains),
                        worldserver1.getLightEngine(), null, null, true, false)
                    );
                }
                // Paper end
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
                player.lastSave = MinecraftServer.currentTick; // Paper
        """);
        source.replace("before PlayerList/remove(ServerPlayer)", "head PlayerList/remove(ServerPlayer)", """
            public net.kyori.adventure.text.Component remove(ServerPlayer entityplayer) { // Paper - return Component
                // Paper start
                return this.remove(entityplayer, net.kyori.adventure.text.Component.translatable("multiplayer.player.left", net.kyori.adventure.text.format.NamedTextColor.YELLOW, io.papermc.paper.configuration.GlobalConfiguration.get().messages.useDisplayNameInQuitMessage ? entityplayer.getBukkitEntity().displayName() : PaperAdventure.asAdventure(entityplayer.getDisplayName())));
            }
            public net.kyori.adventure.text.Component remove(ServerPlayer entityplayer, net.kyori.adventure.text.Component leaveMessage) {
                // Paper end
        """);
        source.replace("PlayerList/remove(ServerPlayer)/call closeContainer", """
                    entityplayer.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.DISCONNECT); // Paper
        """);
        source.replace("PlayerList/remove(ServerPlayer)/plus", """
                PlayerQuitEvent playerQuitEvent = new PlayerQuitEvent(entityplayer.getBukkitEntity(), leaveMessage, entityplayer.quitReason); // Paper - Adventure & quit reason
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
        source.replace("before PlayerList/remove(ServerPlayer)/return", "tail PlayerList/remove(ServerPlayer)", """
                return playerQuitEvent.quitMessage(); // Paper - Adventure
        """);
        source.replace("before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/call equals", "before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/call add", """
                    if (entityplayer.getUUID().equals(uuid) || (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.isProxyOnlineMode() && entityplayer.getGameProfile().getName().equalsIgnoreCase(gameprofile.getName()))) { // Paper - validate usernames
        """);
        source.replace("after PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/call save", "tail PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/block [4/12]", """
                    entityplayer.connection.disconnect(Component.translatable("multiplayer.disconnect.duplicate_login", new Object[0]), org.bukkit.event.player.PlayerKickEvent.Cause.DUPLICATE_LOGIN); // Paper - kick event cause
        """);
        source.replace("before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/call getBans", "after PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/gameprofilebanentry", """
                // Paper start - Fix MC-158900
                UserBanListEntry gameprofilebanentry;
                if (getBans().isBanned(gameprofile) && (gameprofilebanentry = getBans().get(gameprofile)) != null) {
                    // Paper end
        """);
        source.replace("before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/call disallow [1/4]", "before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/ipbanentry", """
                    event.disallow(PlayerLoginEvent.Result.KICK_BANNED, PaperAdventure.asAdventure(ichatmutablecomponent)); // Paper - Adventure
                } else if (!this.isWhiteListed(gameprofile, event)) { // Paper
                    //ichatmutablecomponent = Component.translatable("multiplayer.disconnect.not_whitelisted"); // Paper
                    //event.disallow(PlayerLoginEvent.Result.KICK_WHITELIST, net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(org.spigotmc.SpigotConfig.whitelistMessage)); // Spigot // Paper - Adventure - moved to isWhitelisted
                } else if (this.getIpBans().isBanned(socketaddress) && getIpBans().get(socketaddress) != null && !this.getIpBans().get(socketaddress).hasExpired()) { // Paper - fix NPE with temp ip bans
        """);
        source.replace("before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/call disallow [3/4]", "tail PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/block [8/12]", """
                    event.disallow(PlayerLoginEvent.Result.KICK_BANNED, PaperAdventure.asAdventure(ichatmutablecomponent)); // Paper - Adventure
        """);
        source.replace("after PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/greater_than_equal", "after PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/access KICK_FULL", """
                        event.disallow(PlayerLoginEvent.Result.KICK_FULL, net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(org.spigotmc.SpigotConfig.serverFullMessage)); // Spigot // Paper - Adventure
        """);
        source.replace("after PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/call getResult", "after PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/call getKickMessage", """
                    loginlistener.disconnect(PaperAdventure.asVanilla(event.kickMessage())); // Paper - Adventure
        """);
        source.insert("head PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)", """
                // Paper start
                return respawn(entityplayer, worldserver, flag, location, avoidSuffocation, reason, new org.bukkit.event.player.PlayerRespawnEvent.RespawnFlag[0]);
            }

            public ServerPlayer respawn(ServerPlayer entityplayer, ServerLevel worldserver, boolean flag, Location location, boolean avoidSuffocation, RespawnReason reason, org.bukkit.event.player.PlayerRespawnEvent.RespawnFlag...respawnFlags) {
                // Paper end
        """);
        source.replace("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/flag2", "before PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/if [1/13]", """

                // Paper start
                boolean isBedSpawn = false;
                boolean isAnchorSpawn = false;
                boolean isRespawn = false;
                boolean isLocAltered = false; // Paper - Fix SPIGOT-5989
                // Paper end

                // CraftBukkit start - fire PlayerRespawnEvent
        """);
        source.replace("PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/isBedSpawn", """
                    // boolean isBedSpawn = false; // Paper - moved up
        """);
        source.replace("PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/call findRespawnPositionAndUseSpawnBlock", """
                            optional = net.minecraft.world.entity.player.Player.findRespawnPositionAndUseSpawnBlock(worldserver1, blockposition, f, flag1, true); // Paper - Fix SPIGOT-5989
        """);
        source.insert("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/flag3", """
                            isAnchorSpawn = flag3; // Paper - Fix anchor respawn acting as a bed respawn from the end portal
        """);
        source.replace("PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/call setRespawnPosition", """
                            entityplayer1.setRespawnPosition(null, null, 0f, false, false, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.PLAYER_RESPAWN); // CraftBukkit - SPIGOT-5988: Clear respawn location when obstructed // Paper - PlayerSetSpawnEvent
        """);
        source.replace("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/call getSpawnPoint", "tail PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/block [11/19]", """
                        location = CraftLocation.toBukkit(blockposition, worldserver1.getWorld(), worldserver1.levelData.getSpawnAngle(), 0.0F).add(0.5F, 0.1F, 0.5F); // Paper - use world spawn angle
        """);
        source.replace("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/respawnPlayer", "after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/respawnEvent", """
                    PlayerRespawnEvent respawnEvent = new PlayerRespawnEvent(respawnPlayer, location, isBedSpawn && !isAnchorSpawn, isAnchorSpawn, reason, com.google.common.collect.ImmutableSet.<org.bukkit.event.player.PlayerRespawnEvent.RespawnFlag>builder().add(respawnFlags)); // Paper - Fix anchor respawn acting as a bed respawn from the end portal
        """);
        source.replace("before PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/call getRespawnLocation", "before PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/call reset", """
                    // Paper start - Fix SPIGOT-5989
                    if (!location.equals(respawnEvent.getRespawnLocation()) ) {
                        location = respawnEvent.getRespawnLocation();
                        isLocAltered = true;
                    }
                    // Paper end
        """);
        source.insert("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/call reset", """
                    isRespawn = true; // Paper
        """);
        source.replace("before PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/less_than", "before PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/plus", """
                worldserver1.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.POST_TELEPORT, new net.minecraft.world.level.ChunkPos(location.getBlockX() >> 4, location.getBlockZ() >> 4), 1, entityplayer.getId()); // Paper
                while (avoidSuffocation && !worldserver1.noCollision(entityplayer1, entityplayer1.getBoundingBox(), true) && entityplayer1.getY() < (double) worldserver1.getMaxBuildHeight()) { // Paper - make sure this loads chunks, we default to NOT loading now
        """);
        source.replace("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/call isFlat", "before PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/call spawnIn", """
                entityplayer1.connection.send(new ClientboundSetChunkCacheRadiusPacket(worldserver1.getChunkSource().chunkMap.playerChunkManager.getTargetSendDistance())); // Spigot // Paper - replace old player chunk management
                entityplayer1.connection.send(new ClientboundSetSimulationDistancePacket(worldserver1.getChunkSource().chunkMap.playerChunkManager.getTargetTickViewDistance())); // Spigot // Paper - replace old player chunk management
        """);
        source.replace("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/call setHealth", "after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/call nextLong", """
                // Paper start - Fix SPIGOT-5989
                if (flag2 && !isLocAltered) {
                    if (!flag1) {
                        BlockState data = worldserver1.getBlockState(blockposition);
                        worldserver1.setBlock(blockposition, data.setValue(net.minecraft.world.level.block.RespawnAnchorBlock.CHARGE, data.getValue(net.minecraft.world.level.block.RespawnAnchorBlock.CHARGE) - 1), 3);
                    }
                    entityplayer1.connection.send(new ClientboundSoundPacket(SoundEvents.RESPAWN_ANCHOR_DEPLETE, SoundSource.BLOCKS, (double) location.getX(), (double) location.getY(), (double) location.getZ(), 1.0F, 1.0F, worldserver1.getRandom().nextLong()));
                // Paper end
        """);
        source.insert("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/if [13/13]", """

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
        source.replace("head PlayerList/isWhiteListed(GameProfile)", "tail PlayerList/isWhiteListed(GameProfile)", """
                // Paper start
                return isWhiteListed(profile, null);
            }
            public boolean isWhiteListed(GameProfile gameprofile, org.bukkit.event.player.PlayerLoginEvent loginEvent) {
                boolean isOp = this.ops.contains(gameprofile);
                boolean isWhitelisted = !this.doWhiteList || isOp || this.whitelist.contains(gameprofile);
                final com.destroystokyo.paper.event.profile.ProfileWhitelistVerifyEvent event;
                event = new com.destroystokyo.paper.event.profile.ProfileWhitelistVerifyEvent(io.papermc.paper.util.MCUtil.toBukkit(gameprofile), this.doWhiteList, isWhitelisted, isOp, org.spigotmc.SpigotConfig.whitelistMessage);
                event.callEvent();
                if (!event.isWhitelisted()) {
                    if (loginEvent != null) {
                        loginEvent.disallow(PlayerLoginEvent.Result.KICK_WHITELIST, net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(event.getKickMessage() == null ? org.spigotmc.SpigotConfig.whitelistMessage : event.getKickMessage()));
                    }
                    return false;
                }
                return true;
                // Paper end
        """);
        source.insert("head PlayerList/saveAll()", """
                // Paper start - incremental player saving
                this.saveAll(-1);
            }

            public void saveAll(int interval) {
                io.papermc.paper.util.MCUtil.ensureMain("Save Players" , () -> { // Paper - Ensure main
                MinecraftTimings.savePlayers.startTiming(); // Paper
                int numSaved = 0;
                long now = MinecraftServer.currentTick;
        """);
        source.replace("after PlayerList/saveAll()/i", "after PlayerList/saveAll()/call get", """
                    ServerPlayer entityplayer = this.players.get(i);
                    if (interval == -1 || now - entityplayer.lastSave >= interval) {
                        this.save(entityplayer);
                        if (interval != -1 && ++numSaved >= io.papermc.paper.configuration.GlobalConfiguration.get().playerAutoSave.maxPerTick()) { break; }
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
        source.insert("head PlayerList/broadcastChatMessage(PlayerChatMessage, ServerPlayer, ChatType.Bound)", """
                // Paper start
                this.broadcastChatMessage(message, sender, params, null);
            }
            public void broadcastChatMessage(PlayerChatMessage message, ServerPlayer sender, ChatType.Bound params, @Nullable Function<net.kyori.adventure.audience.Audience, Component> unsignedFunction) {
                // Paper end
        """);
        source.replace("before PlayerList/broadcastChatMessage(PlayerChatMessage, ServerPlayer, ChatType.Bound)/member_reference", "tail PlayerList/broadcastChatMessage(PlayerChatMessage, ServerPlayer, ChatType.Bound)", """
                this.broadcastChatMessage(message, sender::shouldFilterMessageTo, sender, params, unsignedFunction); // Paper
        """);
        source.insert("head PlayerList/broadcastChatMessage(PlayerChatMessage, Predicate<ServerPlayer>, ServerPlayer, ChatType.Bound)", """
                // Paper start
                this.broadcastChatMessage(message, shouldSendFiltered, sender, params, null);
            }
            public void broadcastChatMessage(PlayerChatMessage message, Predicate<ServerPlayer> shouldSendFiltered, @Nullable ServerPlayer sender, ChatType.Bound params, @Nullable Function<net.kyori.adventure.audience.Audience, Component> unsignedFunction) {
                // Paper end
        """);
        source.replace("before PlayerList/broadcastChatMessage(PlayerChatMessage, Predicate<ServerPlayer>, ServerPlayer, ChatType.Bound)/string_literal", "before PlayerList/broadcastChatMessage(PlayerChatMessage, Predicate<ServerPlayer>, ServerPlayer, ChatType.Bound)/call create", """
                this.server.logChatMessage((unsignedFunction == null ? message.decoratedContent() : unsignedFunction.apply(this.server.console)), params, flag ? null : "Not Secure"); // Paper
        """);
        source.insert("after PlayerList/broadcastChatMessage(PlayerChatMessage, Predicate<ServerPlayer>, ServerPlayer, ChatType.Bound)/flag2", """
                Packet<?> disguised = sender != null && unsignedFunction == null ? new net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket(outgoingchatmessage.content(), params.toNetwork(sender.level.registryAccess())) : null; // Paper - don't send player chat packets from vanished players
        """);
        source.replace("after PlayerList/broadcastChatMessage(PlayerChatMessage, Predicate<ServerPlayer>, ServerPlayer, ChatType.Bound)/call test", "after PlayerList/broadcastChatMessage(PlayerChatMessage, Predicate<ServerPlayer>, ServerPlayer, ChatType.Bound)/call sendChatMessage", """
                    // Paper start - don't send player chat packets from vanished players
                    if (sender != null && !entityplayer1.getBukkitEntity().canSee(sender.getBukkitEntity())) {
                        entityplayer1.connection.send(unsignedFunction != null
                            ? new net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket(unsignedFunction.apply(entityplayer1.getBukkitEntity()), params.toNetwork(sender.level.registryAccess()))
                            : disguised);
                        continue;
                    }
                    // Paper end
                    entityplayer1.sendChatMessage(outgoingchatmessage, flag2, params, unsignedFunction == null ? null : unsignedFunction.apply(entityplayer1.getBukkitEntity())); // Paper
        """);
        source.replace("before PlayerList/verifyChatTrusted(PlayerChatMessage)", "head PlayerList/verifyChatTrusted(PlayerChatMessage)", """
            public boolean verifyChatTrusted(PlayerChatMessage message) { // Paper - private -> public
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
