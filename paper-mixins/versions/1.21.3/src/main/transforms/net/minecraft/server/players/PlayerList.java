package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PlayerList/use String", """
            public @Nullable String collideRuleTeamName; // Paper - Configurable player collision
        """);
        source.replace("before PlayerList/<init>(MinecraftServer, LayeredRegistryAccess<RegistryLayer>, PlayerDataStorage, int)/access console", "after PlayerList/<init>(MinecraftServer, LayeredRegistryAccess<RegistryLayer>, PlayerDataStorage, int)/access reader", """
                server.console = new com.destroystokyo.paper.console.TerminalConsoleCommandSender(); // Paper
        """);
        source.insert("after PlayerList/<init>(MinecraftServer, LayeredRegistryAccess<RegistryLayer>, PlayerDataStorage, int)", """
            abstract public void loadAndSaveFiles(); // Paper - fix converting txt to json file; moved from DedicatedPlayerList constructor
        """);
        source.insert("head PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)", """
                player.isRealPlayer = true; // Paper
                player.loginTime = System.currentTimeMillis(); // Paper - Replace OfflinePlayer#getLastPlayed
        """);
        source.insert("after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call load", """
                ResourceKey<Level> resourcekey = null; // Paper
        """);
        source.replace("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/resourcekey", "after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/access flatMap", """
                // Paper start - move logic in Entity to here, to use bukkit supplied world UUID & reset to main world spawn if no valid world is found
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
                        resourcekey = ((CraftWorld) bWorld).getHandle().dimension();
                    } else {
                        resourcekey = Level.OVERWORLD;
                        invalidPlayerWorld[0] = true;
                    }
                }
                if (resourcekey == null) { // only run the vanilla logic if we haven't found a world from the bukkit data
                // Below is the vanilla way of getting the dimension, this is for migration from vanilla servers
                resourcekey = optional.flatMap((nbttagcompound) -> {
                    // Paper end
        """);
        source.replace("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/use dataresult", "after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/resourcekey", """
                    // Paper start - reset to main world spawn if no valid world is found
                    final Optional<ResourceKey<Level>> result = dataresult.resultOrPartial(logger::error);
                    invalidPlayerWorld[0] = result.isEmpty();
                    return result;
                }).orElse(Level.OVERWORLD); // Paper - revert to vanilla default main world, this isn't an "invalid world" since no player data existed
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
                    player.moveTo(player.adjustSpawnLocation(worldserver1, worldserver1.getSharedSpawnPos()).getBottomCenter(), worldserver1.getSharedSpawnAngle(), 0.0F); // Paper - MC-200092 - fix first spawn pos yaw being ignored
                }
                // Paper end - Entity#getEntitySpawnReason
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call getYaw", """
                // Paper start - set raw so we aren't fully joined to the world (not added to chunk or world)
                player.setPosRaw(loc.getX(), loc.getY(), loc.getZ());
                player.setRot(loc.getYaw(), loc.getPitch());
                // Paper end - set raw so we aren't fully joined to the world
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/joinMessage", """
                Component joinMessage = ichatmutablecomponent; // Paper - Adventure
        """);
        source.replace("after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call getUUID", "before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/bukkitPlayer", """
                // this.broadcastAll(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(entityplayer))); // CraftBukkit - replaced with loop below

                // Paper start - Fire PlayerJoinEvent when Player is actually ready; correctly register player BEFORE PlayerJoinEvent, so the entity is valid and doesn't require tick delay hacks
                player.supressTrackerForLogin = true;
                worldserver1.addNewPlayer(player);
                this.server.getCustomBossEvents().onPlayerConnect(player); // see commented out section below worldserver.addPlayerJoin(entityplayer);
                player.loadAndSpawnEnderpearls(optional);
                player.loadAndSpawnParentVehicle(optional);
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
        source.replace("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/if [10/11]", "before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/continue", """
                    if (entityplayer1 == player || !bukkitPlayer.canSee(entityplayer1.getBukkitEntity())) { // Paper - Use single player info update packet on join; Don't include joining player
        """);
        source.replace("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call of [2/2]", "tail PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/block [15/18]", """
                    onlinePlayers.add(entityplayer1); // Paper - Use single player info update packet on join
                }
                // Paper start - Use single player info update packet on join
                if (!onlinePlayers.isEmpty()) {
                    player.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(onlinePlayers, player)); // Paper - Add Listing API for Player
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/access sentListPacket", """
                // Paper end - Use single player info update packet on join
        """);
        source.insert("after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/access sentListPacket", """
                player.supressTrackerForLogin = false; // Paper - Fire PlayerJoinEvent when Player is actually ready
                ((ServerLevel)player.level()).getChunkSource().chunkMap.addEntity(player); // Paper - Fire PlayerJoinEvent when Player is actually ready; track entity now
        """);
        source.replace("PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call refreshEntityData", """
                //player.refreshEntityData(player); // CraftBukkit - BungeeCord#2321, send complete data to self on spawn // Paper - THIS IS NOT NEEDED ANYMORE
        """);
        source.replace("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call loadAndSpawnEnderpearls", "after PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/call loadAndSpawnParentVehicle", """
                // Paper - move loading pearls / parent vehicle up
        """);
        source.insert("before PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)/use s1", """
                // Paper start - Configurable player collision; Add to collideRule team if needed
                final net.minecraft.world.scores.Scoreboard scoreboard = this.getServer().getLevel(Level.OVERWORLD).getScoreboard();
                final PlayerTeam collideRuleTeam = scoreboard.getPlayerTeam(this.collideRuleTeamName);
                if (this.collideRuleTeamName != null && collideRuleTeam != null && player.getTeam() == null) {
                    scoreboard.addPlayerToTeam(player.getScoreboardName(), collideRuleTeam);
                }
                // Paper end - Configurable player collision
        """);
        source.insert("tail PlayerList/placeNewPlayer(Connection, ServerPlayer, CommonListenerCookie)", """
                // Paper start - Send empty chunk, so players aren't stuck in the world loading screen with our chunk system not sending chunks when dead
                if (player.isDeadOrDying()) {
                    net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> plains = worldserver1.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME)
                            .getOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS);
                    player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket(
                            new net.minecraft.world.level.chunk.EmptyLevelChunk(worldserver1, player.chunkPosition(), plains),
                            worldserver1.getLightEngine(), (java.util.BitSet)null, (java.util.BitSet) null, true) // Paper - Anti-Xray
                    );
                }
                // Paper end - Send empty chunk
        """);
        source.insert("before PlayerList/save(ServerPlayer)/use this", """
                player.lastSave = MinecraftServer.currentTick; // Paper - Incremental chunk and player saving
        """);
        source.replace("before PlayerList/remove(ServerPlayer)", "after PlayerList/remove(ServerPlayer)/modifiers", """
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
        source.insert("before PlayerList/remove(ServerPlayer)/call save", """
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
        source.insert("before PlayerList/remove(ServerPlayer)/use entity1", """
                            // Paper start - Fix villager boat exploit
                            if (entity1 instanceof net.minecraft.world.entity.npc.AbstractVillager villager) {
                                final net.minecraft.world.entity.player.Player human = villager.getTradingPlayer();
                                if (human != null) {
                                    villager.setTradingPlayer(null);
                                }
                            }
                            // Paper end - Fix villager boat exploit
        """);
        source.insert("before PlayerList/remove(ServerPlayer)/use entityenderpearl", """
                    // Paper start - Allow using old ender pearl behavior
                    if (!entityenderpearl.level().paperConfig().misc.legacyEnderPearlBehavior) {
        """);
        source.insert("after PlayerList/remove(ServerPlayer)/use entityenderpearl", """
                    } else {
                        entityenderpearl.cachedOwner = null;
                    }
                    // Paper end - Allow using old ender pearl behavior
        """);
        source.insert("before PlayerList/remove(ServerPlayer)/call stopListening", """
                entityplayer.retireScheduler(); // Paper - Folia schedulers
        """);
        source.replace("before PlayerList/remove(ServerPlayer)/return", "tail PlayerList/remove(ServerPlayer)", """
                return playerQuitEvent.quitMessage(); // Paper - Adventure
        """);
        source.replace("PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/use uuid", """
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
        source.replace("before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/use event [1/7]", "before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/ipbanentry", """
                    event.disallow(PlayerLoginEvent.Result.KICK_BANNED, io.papermc.paper.adventure.PaperAdventure.asAdventure(ichatmutablecomponent)); // Paper - Adventure
                } else if (!this.isWhiteListed(gameprofile, event)) { // Paper - ProfileWhitelistVerifyEvent
                    //ichatmutablecomponent = Component.translatable("multiplayer.disconnect.not_whitelisted"); // Paper
                    //event.disallow(PlayerLoginEvent.Result.KICK_WHITELIST, net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(org.spigotmc.SpigotConfig.whitelistMessage)); // Spigot // Paper - Adventure - moved to isWhitelisted
                } else if (this.getIpBans().isBanned(socketaddress) && getIpBans().get(socketaddress) != null && !this.getIpBans().get(socketaddress).hasExpired()) { // Paper - fix NPE with temp ip bans
        """);
        source.replace("before PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/use event [3/7]", "tail PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/block [8/12]", """
                    event.disallow(PlayerLoginEvent.Result.KICK_BANNED, io.papermc.paper.adventure.PaperAdventure.asAdventure(ichatmutablecomponent)); // Paper - Adventure
        """);
        source.replace("PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/access KICK_FULL", """
                        event.disallow(PlayerLoginEvent.Result.KICK_FULL, net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(org.spigotmc.SpigotConfig.serverFullMessage)); // Spigot // Paper - Adventure
        """);
        source.replace("PlayerList/canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)/call getKickMessage", """
                    loginlistener.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.kickMessage())); // Paper - Adventure
        """);
        source.insert("after PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason, RespawnReason, Location)/while_loop", """
                // Paper start - Add PlayerPostRespawnEvent
                boolean isBedSpawn = false;
                boolean isRespawn = false;
                // Paper end - Add PlayerPostRespawnEvent
        """);
        source.insert("after PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason, RespawnReason, Location)/call reset", """
                   // Paper start - Add PlayerPostRespawnEvent
                   if (teleporttransition == null) return entityplayer; // Early exit, mirrors belows early return for disconnected players in respawn event
                   isRespawn = true;
                   location = CraftLocation.toBukkit(teleporttransition.position(), teleporttransition.newLevel().getWorld(), teleporttransition.yRot(), teleporttransition.xRot());
                   // Paper end - Add PlayerPostRespawnEvent
        """);
        source.replace("before PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason, RespawnReason, Location)/if [3/9]", "after PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason, RespawnReason, Location)/equal_to [2/2]", """
                if (teleporttransition == null) { // Paper - Add PlayerPostRespawnEvent - diff on change - spigot early returns if respawn pos is null, that is how they handle disconnected player in respawn event
        """);
        source.insert("after PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason, RespawnReason, Location)/access x", """
                worldserver.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.POST_TELEPORT, new net.minecraft.world.level.ChunkPos(net.minecraft.util.Mth.floor(vec3d.x()) >> 4, net.minecraft.util.Mth.floor(vec3d.z()) >> 4), 1, entityplayer.getId()); // Paper
        """);
        source.replace("PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason, RespawnReason, Location)/access Cause", """
                    entityplayer1.setRespawnPosition(null, null, 0f, false, false, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.PLAYER_RESPAWN); // CraftBukkit - SPIGOT-5988: Clear respawn location when obstructed // Paper - PlayerSetSpawnEvent
        """);
        source.insert("tail PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason, RespawnReason, Location)/block [8/12]", """
                    // Paper start - Add PlayerPostRespawnEvent
                    if (iblockdata.is(net.minecraft.tags.BlockTags.BEDS) && !teleporttransition.missingRespawnBlock()) {
                        isBedSpawn = true;
                    }
                    // Paper end - Add PlayerPostRespawnEvent
        """);
        source.insert("after PlayerList/respawn(ServerPlayer, boolean, Entity.RemovalReason, RespawnReason, Location)/if [9/9]", """

                // Paper start - Add PlayerPostRespawnEvent
                if (isRespawn) {
                    cserver.getPluginManager().callEvent(new com.destroystokyo.paper.event.player.PlayerPostRespawnEvent(entityplayer.getBukkitEntity(), location, isBedSpawn));
                }
                // Paper end - Add PlayerPostRespawnEvent

        """);
        source.insert("head PlayerList/sendActiveEffects(LivingEntity, ServerGamePacketListenerImpl)", """
                // Paper start - collect packets
                this.sendActiveEffects(entity, networkHandler::send);
            }
            public void sendActiveEffects(LivingEntity entity, java.util.function.Consumer<Packet<? super net.minecraft.network.protocol.game.ClientGamePacketListener>> packetConsumer) {
                // Paper end - collect packets
        """);
        source.replace("PlayerList/sendActiveEffects(LivingEntity, ServerGamePacketListenerImpl)/call send", """
                    packetConsumer.accept(new ClientboundUpdateMobEffectPacket(entity.getId(), mobeffect, false)); // Paper - collect packets
        """);
        source.insert("head PlayerList/sendPlayerPermissionLevel(ServerPlayer)", """
            // Paper start - avoid recalculating permissions if possible
                this.sendPlayerPermissionLevel(player, true);
            }

            public void sendPlayerPermissionLevel(ServerPlayer player, boolean recalculatePermissions) {
            // Paper end - avoid recalculating permissions if possible
        """);
        source.replace("before PlayerList/sendPlayerPermissionLevel(ServerPlayer)/use i", "tail PlayerList/sendPlayerPermissionLevel(ServerPlayer)", """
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
                        loginEvent.disallow(PlayerLoginEvent.Result.KICK_WHITELIST, event.kickMessage() == null ? configuredMessage : event.kickMessage());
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
                int numSaved = 0;
                long now = MinecraftServer.currentTick;
        """);
        source.replace("PlayerList/saveAll()/call get", """
                    final ServerPlayer player = this.players.get(i);
                    if (interval == -1 || now - player.lastSave >= interval) {
                        this.save(player);
                        if (interval != -1 && ++numSaved >= io.papermc.paper.configuration.GlobalConfiguration.get().playerAutoSave.maxPerTick()) { break; }
                    }
                    // Paper end - Incremental chunk and player saving
        """);
        source.insert("tail PlayerList/saveAll()", """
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
        source.replace("PlayerList/removeAll()/use player", """
                    if (isRestarting) player.connection.disconnect(net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(org.spigotmc.SpigotConfig.restartMessage), org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN); else // Paper - kick event cause (cause is never used here)
                    player.connection.disconnect(java.util.Objects.requireNonNullElseGet(this.server.server.shutdownMessage(), net.kyori.adventure.text.Component::empty)); // CraftBukkit - add custom shutdown message // Paper - Adventure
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
        source.replace("before PlayerList/broadcastChatMessage(PlayerChatMessage, ServerPlayer, ChatType.Bound)/use this", "tail PlayerList/broadcastChatMessage(PlayerChatMessage, ServerPlayer, ChatType.Bound)", """
                this.broadcastChatMessage(message, sender::shouldFilterMessageTo, sender, params, unsignedFunction); // Paper
        """);
        source.insert("head PlayerList/broadcastChatMessage(PlayerChatMessage, Predicate<ServerPlayer>, ServerPlayer, ChatType.Bound)", """
                // Paper start
                this.broadcastChatMessage(message, shouldSendFiltered, sender, params, null);
            }
            public void broadcastChatMessage(PlayerChatMessage message, Predicate<ServerPlayer> shouldSendFiltered, @Nullable ServerPlayer sender, ChatType.Bound params, @Nullable Function<net.kyori.adventure.audience.Audience, Component> unsignedFunction) {
                // Paper end
        """);
        source.replace("PlayerList/broadcastChatMessage(PlayerChatMessage, Predicate<ServerPlayer>, ServerPlayer, ChatType.Bound)/use flag", """
                this.server.logChatMessage((unsignedFunction == null ? message.decoratedContent() : unsignedFunction.apply(this.server.console)), params, flag ? null : "Not Secure"); // Paper
        """);
        source.insert("after PlayerList/broadcastChatMessage(PlayerChatMessage, Predicate<ServerPlayer>, ServerPlayer, ChatType.Bound)/flag2", """
                Packet<?> disguised = sender != null && unsignedFunction == null ? new net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket(outgoingchatmessage.content(), params) : null; // Paper - don't send player chat packets from vanished players
        """);
        source.replace("PlayerList/broadcastChatMessage(PlayerChatMessage, Predicate<ServerPlayer>, ServerPlayer, ChatType.Bound)/call sendChatMessage", """
                    // Paper start - don't send player chat packets from vanished players
                    if (sender != null && !entityplayer1.getBukkitEntity().canSee(sender.getBukkitEntity())) {
                        entityplayer1.connection.send(unsignedFunction != null
                            ? new net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket(unsignedFunction.apply(entityplayer1.getBukkitEntity()), params)
                            : disguised);
                        continue;
                    }
                    // Paper end
                    entityplayer1.sendChatMessage(outgoingchatmessage, flag2, params, unsignedFunction == null ? null : unsignedFunction.apply(entityplayer1.getBukkitEntity())); // Paper
        """);
        source.replace("before PlayerList/verifyChatTrusted(PlayerChatMessage)", "after PlayerList/verifyChatTrusted(PlayerChatMessage)/message", """
            public boolean verifyChatTrusted(PlayerChatMessage message) { // Paper - private -> public
        """);
        source.replace("before PlayerList/getPlayerStats(ServerPlayer)/return", "tail PlayerList/getPlayerStats(ServerPlayer)", """
                return serverstatisticmanager == null ? this.getPlayerStats(entityhuman.getUUID(), entityhuman.getGameProfile().getName()) : serverstatisticmanager; // Paper - use username and not display name
        """);
        source.replace("PlayerList/setViewDistance(int)/call broadcastAll", """
                //this.broadcastAll(new ClientboundSetChunkCacheRadiusPacket(viewDistance)); // Paper - rewrite chunk system
        """);
        source.replace("PlayerList/setSimulationDistance(int)/call broadcastAll", """
                //this.broadcastAll(new ClientboundSetSimulationDistancePacket(simulationDistance)); // Paper - rewrite chunk system
        """);
        source.insert("head PlayerList/reloadResources()", """
                // Paper start - API for updating recipes on clients
                this.reloadAdvancementData();
                this.reloadTagData();
                this.reloadRecipes();
            }
            public void reloadAdvancementData() {
                // Paper end - API for updating recipes on clients
        """);
        source.insert("before PlayerList/reloadResources()/access registries", """
                // Paper start - API for updating recipes on clients
            }
            public void reloadTagData() {
        """);
        source.replace("before PlayerList/reloadResources()/call reloadRecipes", "tail PlayerList/reloadResources()", """
                // this.reloadRecipes(); // Paper - do not reload recipes just because tag data was reloaded
                // Paper end - API for updating recipes on clients
        """);
    }
}
