package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import co.aikar.timings.MinecraftTimings;
        """);
        source.insert("after PlayerList/playersByName", """
            public @Nullable String collideRuleTeamName; // Paper - Configurable player collision
        """);
        source.replace("after PlayerList/<init>(MinecraftServer, LayeredRegistryAccess<RegistryLayer>, PlayerDataStorage, int)/type_cast", "after PlayerList/<init>(MinecraftServer, LayeredRegistryAccess<RegistryLayer>, PlayerDataStorage, int)/call addCompleter", """
                server.console = new com.destroystokyo.paper.console.TerminalConsoleCommandSender(); // Paper
        """);
        source.insert("after PlayerList/<init>(MinecraftServer, LayeredRegistryAccess<RegistryLayer>, PlayerDataStorage, int)", """
            abstract public void loadAndSaveFiles(); // Paper - fix converting txt to json file; moved from DedicatedPlayerList constructor
        """);
        source.insert("head PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)", """
                player.isRealPlayer = true; // Paper
                player.loginTime = System.currentTimeMillis(); // Paper - Replace OfflinePlayer#getLastPlayed
        """);
        source.replace("after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call load", "after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/resourcekey", """
                ResourceKey<Level> resourcekey = null; // Paper
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/if [3/17]", """
                // Paper start - move logic in Entity to here, to use bukkit supplied world UUID & reset to main world spawn if no valid world is found
                boolean invalidPlayerWorld = false;
                bukkitData: if (nbttagcompound != null) {
                    // The main way for bukkit worlds to store the world is the world UUID despite mojang adding custom worlds
                    final org.bukkit.World bWorld;
                    if (nbttagcompound.contains("WorldUUIDMost") && nbttagcompound.contains("WorldUUIDLeast")) {
                        bWorld = org.bukkit.Bukkit.getServer().getWorld(new UUID(nbttagcompound.getLong("WorldUUIDMost"), nbttagcompound.getLong("WorldUUIDLeast")));
                    } else if (nbttagcompound.contains("world", net.minecraft.nbt.Tag.TAG_STRING)) { // Paper - legacy bukkit world name
                        bWorld = org.bukkit.Bukkit.getServer().getWorld(nbttagcompound.getString("world"));
                    } else {
                        break bukkitData; // if neither of the bukkit data points exist, proceed to the vanilla migration section
                    }
                    if (bWorld != null) {
                        resourcekey = ((CraftWorld) bWorld).getHandle().dimension();
                    } else {
                        resourcekey = Level.OVERWORLD;
                        invalidPlayerWorld = true;
                    }
                }
                if (resourcekey == null) { // only run the vanilla logic if we haven't found a world from the bukkit data
                // Below is the vanilla way of getting the dimension, this is for migration from vanilla servers
                // Paper end
        """);
        source.replace("after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call requireNonNull", "after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call resultOrPartial", """
                    // Paper start - reset to main world spawn if no valid world is found
                    final Optional<ResourceKey<Level>> result = dataresult.resultOrPartial(logger::error);
                    invalidPlayerWorld = result.isEmpty();
                    resourcekey = result.orElse(Level.OVERWORLD);
                    // Paper end
        """);
        source.replace("head PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/block [6/30]", "tail PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/block [6/30]", """
                    resourcekey = Level.OVERWORLD; // Paper - revert to vanilla default main world, this isn't an "invalid world" since no player data existed
        """);
        source.insert("after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/if [3/17]", """
                } // Paper
        """);
        source.insert("after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call overworld", """
                    invalidPlayerWorld = true; // Paper - reset to main world if no world with parsed value is found
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call setServerLevel", """
                // Paper start - Entity#getEntitySpawnReason
                if (nbttagcompound == null) {
                    player.spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT; // set Player SpawnReason to DEFAULT on first login
                    // Paper start - reset to main world spawn if first spawn or invalid world
                }
                if (nbttagcompound == null || invalidPlayerWorld) {
                    // Paper end - reset to main world spawn if first spawn or invalid world
                    player.fudgeSpawnLocation(worldserver1); // Paper - Don't move existing players to world spawn
                }
                // Paper end - Entity#getEntitySpawnReason
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/ev", """
                org.spigotmc.event.player.PlayerSpawnLocationEvent ev = new com.destroystokyo.paper.event.player.PlayerInitialSpawnEvent(spawnPlayer, spawnPlayer.getLocation()); // Paper use our duplicate event
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call getYaw", """
                // Paper start - set raw so we aren't fully joined to the world (not added to chunk or world)
                player.setPosRaw(loc.getX(), loc.getY(), loc.getZ());
                player.setRot(loc.getYaw(), loc.getPitch());
                // Paper end - set raw so we aren't fully joined to the world
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call levelKeys", """
                playerconnection.send(new ClientboundLoginPacket(player.getId(), worlddata.isHardcore(), this.server.levelKeys(), this.getMaxPlayers(), worldserver1.getWorld().getSendViewDistance(), worldserver1.getWorld().getSimulationDistance(), flag1, !flag, flag2, player.createCommonSpawnInfo(worldserver1))); // Paper - replace old player chunk management
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/joinMessage", """
                Component joinMessage = ichatmutablecomponent; // Paper - Adventure
        """);
        source.replace("after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/access playersByUUID", "before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/bukkitPlayer", """
                // this.broadcastAll(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(entityplayer))); // CraftBukkit - replaced with loop below

                // Paper start - Fire PlayerJoinEvent when Player is actually ready; correctly register player BEFORE PlayerJoinEvent, so the entity is valid and doesn't require tick delay hacks
                player.supressTrackerForLogin = true;
                worldserver1.addNewPlayer(player);
                this.server.getCustomBossEvents().onPlayerConnect(player); // see commented out section below worldserver.addPlayerJoin(entityplayer);
                mountSavedVehicle(player, worldserver1, nbttagcompound);
                // Paper end - Fire PlayerJoinEvent when Player is actually ready
                // CraftBukkit start
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/playerJoinEvent", """
                PlayerJoinEvent playerJoinEvent = new PlayerJoinEvent(bukkitPlayer, io.papermc.paper.adventure.PaperAdventure.asAdventure(ichatmutablecomponent)); // Paper - Adventure
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call getJoinMessage", """
                final net.kyori.adventure.text.Component jm = playerJoinEvent.joinMessage();
        """);
        source.replace("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call length", "after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/enhanced_for_loop", """
                if (jm != null && !jm.equals(net.kyori.adventure.text.Component.empty())) { // Paper - Adventure
                    joinMessage = io.papermc.paper.adventure.PaperAdventure.asVanilla(jm); // Paper - Adventure
                    this.server.getPlayerList().broadcastSystemMessage(joinMessage, false); // Paper - Adventure
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/packet", """
                ClientboundPlayerInfoUpdatePacket packet = ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(player)); // Paper - Add Listing API for Player
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/i", """
                final List<ServerPlayer> onlinePlayers = Lists.newArrayListWithExpectedSize(this.players.size() - 1); // Paper - Use single player info update packet on join
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/use packet", """
                        // Paper start - Add Listing API for Player
                        if (entityplayer1.getBukkitEntity().isListed(bukkitPlayer)) {
                        // Paper end - Add Listing API for Player
        """);
        source.insert("after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/use packet", """
                        // Paper start - Add Listing API for Player
                        } else {
                            entityplayer1.connection.send(ClientboundPlayerInfoUpdatePacket.createSinglePlayerInitializing(player, false));
                        }
                        // Paper end - Add Listing API for Player
        """);
        source.replace("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/if [10/17]", "before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/continue", """
                    if (entityplayer1 == player || !bukkitPlayer.canSee(entityplayer1.getBukkitEntity())) { // Paper - Use single player info update packet on join; Don't include joining player
        """);
        source.replace("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call of [2/2]", "tail PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/block [15/30]", """
                    onlinePlayers.add(entityplayer1); // Paper - Use single player info update packet on join
        """);
        source.insert("after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/for_loop", """
                // Paper start - Use single player info update packet on join
                if (!onlinePlayers.isEmpty()) {
                    player.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(onlinePlayers, player)); // Paper - Add Listing API for Player
                }
                // Paper end - Use single player info update packet on join
        """);
        source.insert("after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/access sentListPacket", """
                player.supressTrackerForLogin = false; // Paper - Fire PlayerJoinEvent when Player is actually ready
                ((ServerLevel)player.level()).getChunkSource().chunkMap.addEntity(player); // Paper - Fire PlayerJoinEvent when Player is actually ready; track entity now
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call refresh", """
                //player.getEntityData().refresh(player); // CraftBukkit - BungeeCord#2321, send complete data to self on spawn Paper - THIS IS NOT NEEDED ANYMORE
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/if [12/17]", """
                // Paper start - Fire PlayerJoinEvent when Player is actually ready; move vehicle into method so it can be called above - short circuit around that code
                onPlayerJoinFinish(player, worldserver1, s1);
                // Paper start - Send empty chunk, so players aren't stuck in the world loading screen with our chunk system not sending chunks when dead
                if (player.isDeadOrDying()) {
                    net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> plains = worldserver1.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BIOME)
                        .getHolderOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS);
                    player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket(
                        new net.minecraft.world.level.chunk.EmptyLevelChunk(worldserver1, player.chunkPosition(), plains),
                        worldserver1.getLightEngine(), (java.util.BitSet)null, (java.util.BitSet) null, true)
                    );
                }
                // Paper end - Send empty chunk
            }
            private void mountSavedVehicle(ServerPlayer player, ServerLevel worldserver1, CompoundTag nbttagcompound) {
                // Paper end - Fire PlayerJoinEvent when Player is actually ready
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call addWithUUID", """
                        return !finalWorldServer.addWithUUID(entity1, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.MOUNT) ? null : entity1; // Paper - Entity#getEntitySpawnReason
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call initInventoryMenu", """
                // Paper start - Fire PlayerJoinEvent when Player is actually ready
            }
            public void onPlayerJoinFinish(ServerPlayer player, ServerLevel worldserver1, String s1) {
                // Paper end - Fire PlayerJoinEvent when Player is actually ready
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call info", """
                // Paper start - Configurable player collision; Add to collideRule team if needed
                final net.minecraft.world.scores.Scoreboard scoreboard = this.getServer().getLevel(Level.OVERWORLD).getScoreboard();
                final PlayerTeam collideRuleTeam = scoreboard.getPlayerTeam(this.collideRuleTeamName);
                if (this.collideRuleTeamName != null && collideRuleTeam != null && player.getTeam() == null) {
                    scoreboard.addPlayerToTeam(player.getScoreboardName(), collideRuleTeam);
                }
                // Paper end - Configurable player collision
        """);
        source.insert("after PlayerList/save(ServerPlayer)/return", """
                player.lastSave = MinecraftServer.currentTick; // Paper - Incremental chunk and player saving
        """);
        source.replace("before PlayerList/remove(ServerPlayer)", "head PlayerList/remove(ServerPlayer)", """
            public net.kyori.adventure.text.Component remove(ServerPlayer entityplayer) { // CraftBukkit - return string // Paper - return Component
                // Paper start - Fix kick event leave message not being sent
                return this.remove(entityplayer, net.kyori.adventure.text.Component.translatable("multiplayer.player.left", net.kyori.adventure.text.format.NamedTextColor.YELLOW, io.papermc.paper.configuration.GlobalConfiguration.get().messages.useDisplayNameInQuitMessage ? entityplayer.getBukkitEntity().displayName() : io.papermc.paper.adventure.PaperAdventure.asAdventure(entityplayer.getDisplayName())));
            }
            public net.kyori.adventure.text.Component remove(ServerPlayer entityplayer, net.kyori.adventure.text.Component leaveMessage) {
                // Paper end - Fix kick event leave message not being sent
        """);
        source.replace("PlayerList/remove(ServerPlayer)/call closeContainer", """
                    entityplayer.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.DISCONNECT); // Paper - Inventory close reason
        """);
        source.replace("PlayerList/remove(ServerPlayer)/plus", """
                PlayerQuitEvent playerQuitEvent = new PlayerQuitEvent(entityplayer.getBukkitEntity(), leaveMessage, entityplayer.quitReason); // Paper - Adventure & Add API for quit reason
        """);
        source.replace("PlayerList/remove(ServerPlayer)/call doTick", """
                if (server.isSameThread()) entityplayer.doTick(); // SPIGOT-924 // Paper - don't tick during emergency shutdowns (Watchdog)
        """);
        source.replace("after PlayerList/remove(ServerPlayer)/call doTick", "before PlayerList/remove(ServerPlayer)/call save", """
                // CraftBukkit end

                // Paper start - Configurable player collision; Remove from collideRule team if needed
                if (this.collideRuleTeamName != null) {
                    final net.minecraft.world.scores.Scoreboard scoreBoard = this.server.getLevel(Level.OVERWORLD).getScoreboard();
                    final PlayerTeam team = scoreBoard.getPlayersTeam(this.collideRuleTeamName);
                    if (entityplayer.getTeam() == team && team != null) {
                        scoreBoard.removePlayerFromTeam(entityplayer.getScoreboardName(), team);
                    }
                }
                // Paper end - Configurable player collision

                // Paper - Drop carried item when player has disconnected
                if (!entityplayer.containerMenu.getCarried().isEmpty()) {
                    net.minecraft.world.item.ItemStack carried = entityplayer.containerMenu.getCarried();
                    entityplayer.containerMenu.setCarried(net.minecraft.world.item.ItemStack.EMPTY);
                    entityplayer.drop(carried, false);
                }
                // Paper end - Drop carried item when player has disconnected

        """);
        source.insert("after PlayerList/remove(ServerPlayer)/entity1", """
                            // Paper start - Fix villager boat exploit
                            if (entity1 instanceof net.minecraft.world.entity.npc.AbstractVillager villager) {
                                final net.minecraft.world.entity.player.Player human = villager.getTradingPlayer();
                                if (human != null) {
                                    villager.setTradingPlayer(null);
                                }
                            }
                            // Paper end - Fix villager boat exploit
        """);
        source.insert("before PlayerList/remove(ServerPlayer)/call stopListening", """
                entityplayer.retireScheduler(); // Paper - Folia schedulers
        """);
        source.replace("before PlayerList/remove(ServerPlayer)/return", "tail PlayerList/remove(ServerPlayer)", """
                return playerQuitEvent.quitMessage(); // Paper - Adventure
        """);
        source.replace("before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/call equals", "before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/call add", """
                    if (entityplayer.getUUID().equals(uuid) || (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.isProxyOnlineMode() && entityplayer.getGameProfile().getName().equalsIgnoreCase(gameprofile.getName()))) { // Paper - validate usernames
        """);
        source.replace("after PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/call save", "tail PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/block [4/12]", """
                    entityplayer.connection.disconnect(Component.translatable("multiplayer.disconnect.duplicate_login"), org.bukkit.event.player.PlayerKickEvent.Cause.DUPLICATE_LOGIN); // Paper - kick event cause
        """);
        source.replace("before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/if [2/8]", "after PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/gameprofilebanentry", """
                // Paper start - Fix MC-158900
                UserBanListEntry gameprofilebanentry;
                if (this.bans.isBanned(gameprofile) && (gameprofilebanentry = this.bans.get(gameprofile)) != null) {
                    // Paper end - Fix MC-158900
        """);
        source.replace("before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/call disallow [1/4]", "before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/ipbanentry", """
                    event.disallow(PlayerLoginEvent.Result.KICK_BANNED, io.papermc.paper.adventure.PaperAdventure.asAdventure(ichatmutablecomponent)); // Paper - Adventure
                } else if (!this.isWhiteListed(gameprofile, event)) { // Paper - ProfileWhitelistVerifyEvent
                    //ichatmutablecomponent = Component.translatable("multiplayer.disconnect.not_whitelisted"); // Paper
                    //event.disallow(PlayerLoginEvent.Result.KICK_WHITELIST, net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(org.spigotmc.SpigotConfig.whitelistMessage)); // Spigot // Paper - Adventure - moved to isWhitelisted
                } else if (this.getIpBans().isBanned(socketaddress) && getIpBans().get(socketaddress) != null && !this.getIpBans().get(socketaddress).hasExpired()) { // Paper - fix NPE with temp ip bans
        """);
        source.replace("before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/call disallow [3/4]", "tail PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/block [8/12]", """
                    event.disallow(PlayerLoginEvent.Result.KICK_BANNED, io.papermc.paper.adventure.PaperAdventure.asAdventure(ichatmutablecomponent)); // Paper - Adventure
        """);
        source.replace("after PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/conditional_and", "after PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/access KICK_FULL", """
                        event.disallow(PlayerLoginEvent.Result.KICK_FULL, net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(org.spigotmc.SpigotConfig.serverFullMessage)); // Spigot // Paper - Adventure
        """);
        source.replace("after PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/call getResult", "after PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/call getKickMessage", """
                    loginlistener.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.kickMessage())); // Paper - Adventure
        """);
        source.insert("head PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)", """
                // Paper start - Expand PlayerRespawnEvent
                return respawn(entityplayer, worldserver, flag, location, avoidSuffocation, reason, new org.bukkit.event.player.PlayerRespawnEvent.RespawnFlag[0]);
            }

            public ServerPlayer respawn(ServerPlayer entityplayer, ServerLevel worldserver, boolean flag, Location location, boolean avoidSuffocation, RespawnReason reason, org.bukkit.event.player.PlayerRespawnEvent.RespawnFlag...respawnFlags) {
                // Paper end - Expand PlayerRespawnEvent
        """);
        source.replace("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/flag2", "before PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/if [1/13]", """

                // Paper start - Add PlayerPostRespawnEvent
                boolean isBedSpawn = false;
                boolean isAnchorSpawn = false; // Paper - Fix PlayerRespawnEvent
                boolean isRespawn = false;
                boolean isLocAltered = false; // Paper - Fix SPIGOT-5989
                // Paper end - Add PlayerPostRespawnEvent

                // CraftBukkit start - fire PlayerRespawnEvent
        """);
        source.replace("PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/isBedSpawn", """
                    // boolean isBedSpawn = false; // Paper - Add PlayerPostRespawnEvent; moved up
        """);
        source.replace("PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/call findRespawnPositionAndUseSpawnBlock", """
                            optional = net.minecraft.world.entity.player.Player.findRespawnPositionAndUseSpawnBlock(worldserver1, blockposition, f, flag1, true); // Paper - Fix SPIGOT-5989
        """);
        source.insert("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/flag3", """
                            isAnchorSpawn = flag3; // Paper - Fix PlayerRespawnEvent
        """);
        source.replace("PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/call setRespawnPosition", """
                            entityplayer1.setRespawnPosition(null, null, 0f, false, false, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.PLAYER_RESPAWN); // CraftBukkit - SPIGOT-5988: Clear respawn location when obstructed // Paper - Add PlayerSetSpawnEvent
        """);
        source.replace("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/call getSpawnPoint", "tail PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/block [11/19]", """
                        location = CraftLocation.toBukkit(blockposition, worldserver1.getWorld(), worldserver1.levelData.getSpawnAngle(), 0.0F).add(0.5F, 0.1F, 0.5F); // Paper - Expose world spawn angle
        """);
        source.replace("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/respawnPlayer", "after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/respawnEvent", """
                    PlayerRespawnEvent respawnEvent = new PlayerRespawnEvent(respawnPlayer, location, isBedSpawn && !isAnchorSpawn, isAnchorSpawn, reason, com.google.common.collect.ImmutableSet.<org.bukkit.event.player.PlayerRespawnEvent.RespawnFlag>builder().add(respawnFlags)); // Paper - PlayerRespawnEvent changes
        """);
        source.replace("before PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/call getRespawnLocation", "before PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/call reset", """
                    // Paper start - Fix SPIGOT-5989
                    if (!location.equals(respawnEvent.getRespawnLocation()) ) {
                        location = respawnEvent.getRespawnLocation();
                        isLocAltered = true;
                    }
                    // Paper end - Fix SPIGOT-5989
        """);
        source.insert("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/call reset", """
                    isRespawn = true; // Paper - Add PlayerPostRespawnEvent
        """);
        source.replace("PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/less_than", """
                worldserver1.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.POST_TELEPORT, new net.minecraft.world.level.ChunkPos(location.getBlockX() >> 4, location.getBlockZ() >> 4), 1, entityplayer.getId()); // Paper
                while (avoidSuffocation && !worldserver1.noCollision(entityplayer1, entityplayer1.getBoundingBox(), true) && entityplayer1.getY() < (double) worldserver1.getMaxBuildHeight()) { // Paper - make sure this loads chunks, we default to NOT loading now
        """);
        source.replace("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/call createCommonSpawnInfo", "before PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/call getYRot", """
                entityplayer1.connection.send(new ClientboundSetChunkCacheRadiusPacket(worldserver1.getWorld().getSendViewDistance())); // Spigot // Paper - replace old player chunk management
                entityplayer1.connection.send(new ClientboundSetSimulationDistancePacket(worldserver1.getWorld().getSimulationDistance())); // Spigot // Paper - replace old player chunk management
        """);
        source.replace("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/call setHealth", "after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/call nextLong", """
                // Paper start - Fix SPIGOT-5989
                if (flag2 && !isLocAltered) {
                    if (!flag1) {
                        BlockState data = worldserver1.getBlockState(blockposition);
                        worldserver1.setBlock(blockposition, data.setValue(net.minecraft.world.level.block.RespawnAnchorBlock.CHARGE, data.getValue(net.minecraft.world.level.block.RespawnAnchorBlock.CHARGE) - 1), 3);
                    }
                    entityplayer1.connection.send(new ClientboundSoundPacket(SoundEvents.RESPAWN_ANCHOR_DEPLETE, SoundSource.BLOCKS, (double) location.getX(), (double) location.getY(), (double) location.getZ(), 1.0F, 1.0F, worldserver1.getRandom().nextLong()));
                // Paper end - Fix SPIGOT-5989
        """);
        source.insert("after PlayerList/respawn(ServerPlayer, ServerLevel, boolean, Location, boolean, RespawnReason)/if [13/13]", """

                // Paper start - Add PlayerPostRespawnEvent
                if (isRespawn) {
                    cserver.getPluginManager().callEvent(new com.destroystokyo.paper.event.player.PlayerPostRespawnEvent(entityplayer.getBukkitEntity(), location, isBedSpawn));
                }
                // Paper end - Add PlayerPostRespawnEvent

        """);
        source.insert("head PlayerList/sendPlayerPermissionLevel(ServerPlayer)", """
            // Paper start - avoid recalculating permissions if possible
                this.sendPlayerPermissionLevel(player, true);
            }

            public void sendPlayerPermissionLevel(ServerPlayer player, boolean recalculatePermissions) {
            // Paper end - avoid recalculating permissions if possible
        """);
        source.replace("before PlayerList/sendPlayerPermissionLevel(ServerPlayer)/expression_statement", "tail PlayerList/sendPlayerPermissionLevel(ServerPlayer)", """
                this.sendPlayerPermissionLevel(player, i, recalculatePermissions); // Paper - avoid recalculating permissions if possible
        """);
        source.insert("head PlayerList/sendPlayerPermissionLevel(ServerPlayer, int)", """
                // Paper start - Add sendOpLevel API
                this.sendPlayerPermissionLevel(player, permissionLevel, true);
            }
            public void sendPlayerPermissionLevel(ServerPlayer player, int permissionLevel, boolean recalculatePermissions) {
                // Paper end - Add sendOpLevel API
        """);
        source.insert("before PlayerList/sendPlayerPermissionLevel(ServerPlayer, int)/call getBukkitEntity", """
                if (recalculatePermissions) { // Paper - Add sendOpLevel API
        """);
        source.insert("tail PlayerList/sendPlayerPermissionLevel(ServerPlayer, int)", """
                } // Paper - Add sendOpLevel API
        """);
        source.replace("head PlayerList/isWhiteListed(GameProfile)", "tail PlayerList/isWhiteListed(GameProfile)", """
                // Paper start - ProfileWhitelistVerifyEvent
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
                // Paper end - ProfileWhitelistVerifyEvent
        """);
        source.insert("head PlayerList/saveAll()", """
                // Paper start - Incremental chunk and player saving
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
                    // Paper end - Incremental chunk and player saving
        """);
        source.replace("after PlayerList/saveAll()/for_loop", "tail PlayerList/saveAll()", """
                MinecraftTimings.savePlayers.stopTiming(); // Paper
                return null; }); // Paper - ensure main
        """);
        source.insert("head PlayerList/setUsingWhiteList(boolean)", """
                new com.destroystokyo.paper.event.server.WhitelistToggleEvent(whitelistEnabled).callEvent(); // Paper - WhitelistToggleEvent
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
                // Paper start - Configurable player collision; Remove collideRule team if it exists
                if (this.collideRuleTeamName != null) {
                    final net.minecraft.world.scores.Scoreboard scoreboard = this.getServer().getLevel(Level.OVERWORLD).getScoreboard();
                    final PlayerTeam team = scoreboard.getPlayersTeam(this.collideRuleTeamName);
                    if (team != null) scoreboard.removePlayerTeam(team);
                }
                // Paper end - Configurable player collision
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
                Packet<?> disguised = sender != null && unsignedFunction == null ? new net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket(outgoingchatmessage.content(), params.toNetwork(sender.level().registryAccess())) : null; // Paper - don't send player chat packets from vanished players
        """);
        source.replace("after PlayerList/broadcastChatMessage(PlayerChatMessage, Predicate<ServerPlayer>, ServerPlayer, ChatType.Bound)/call test", "after PlayerList/broadcastChatMessage(PlayerChatMessage, Predicate<ServerPlayer>, ServerPlayer, ChatType.Bound)/call sendChatMessage", """
                    // Paper start - don't send player chat packets from vanished players
                    if (sender != null && !entityplayer1.getBukkitEntity().canSee(sender.getBukkitEntity())) {
                        entityplayer1.connection.send(unsignedFunction != null
                            ? new net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket(unsignedFunction.apply(entityplayer1.getBukkitEntity()), params.toNetwork(sender.level().registryAccess()))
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
        source.insert("head PlayerList/reloadResources()", """
                // Paper start - API for updating recipes on clients
                this.reloadAdvancementData();
                this.reloadTagData();
                this.reloadRecipeData();
            }
            public void reloadAdvancementData() {
                // Paper end - API for updating recipes on clients
        """);
        source.insert("before PlayerList/reloadResources()/call broadcastAll", """
                // Paper start - API for updating recipes on clients
            }
            public void reloadTagData() {
                // Paper end - API for updating recipes on clients
        """);
        source.insert("before PlayerList/reloadResources()/call getRecipes", """
                // Paper start - API for updating recipes on clients
            }
            public void reloadRecipeData() {
                // Paper end - API for updating recipes on clients
        """);
    }
}
