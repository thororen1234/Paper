package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import co.aikar.timings.MinecraftTimings;
        """);
        source.insert("before use javax", """
        import java.util.concurrent.CompletableFuture;
        """);
        source.insert("after access Logger", """

        // CraftBukkit start
        import com.google.common.base.Predicate;
        import com.google.common.collect.Iterables;

        import org.bukkit.craftbukkit.CraftServer;
        import org.bukkit.craftbukkit.CraftWorld;

        import org.bukkit.Bukkit;
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.util.CraftChatMessage;
        import org.bukkit.entity.Player;
        import org.bukkit.event.player.PlayerChangedWorldEvent;
        import org.bukkit.event.player.PlayerPortalEvent;
        import org.bukkit.event.player.PlayerJoinEvent;
        import org.bukkit.event.player.PlayerLoginEvent;
        import org.bukkit.event.player.PlayerQuitEvent;
        import org.bukkit.event.player.PlayerRespawnEvent;
        import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
        import org.bukkit.util.Vector;
        import org.spigotmc.event.player.PlayerSpawnLocationEvent;
        // CraftBukkit end
        """);
        source.replace("after PlayerList/server", "after PlayerList/j", """
            public final List<EntityPlayer> players = new java.util.concurrent.CopyOnWriteArrayList(); // CraftBukkit - ArrayList -> CopyOnWriteArrayList: Iterator safety
            private final Map<UUID, EntityPlayer> j = Maps.newHashMap();Map<UUID, EntityPlayer> getUUIDMap() { return j; } // Paper - OBFHELPER
        """);
        source.replace("before PlayerList/o", "after PlayerList/p", """
            private final Map<UUID, EntityPlayer> pendingPlayers = Maps.newHashMap(); // Paper
            // CraftBukkit start
            // private final Map<UUID, ServerStatisticManager> o;
            // private final Map<UUID, AdvancementDataPlayer> p;
            // CraftBukkit end
        """);
        source.replace("before PlayerList/hasWhitelist", "before PlayerList/maxPlayers", """
            //private boolean hasWhitelist;
        """);
        source.insert("before PlayerList/<init>(MinecraftServer, int)", """
            // CraftBukkit start
            private CraftServer cserver;
            private final Map<String,EntityPlayer> playersByName = new java.util.HashMap<>();
            @Nullable String collideRuleTeamName; // Paper - Team name used for collideRule

        """);
        source.insert("head PlayerList/<init>(MinecraftServer, int)", """
                this.cserver = minecraftserver.server = new CraftServer((DedicatedServer) minecraftserver, this);
                minecraftserver.console = new com.destroystokyo.paper.console.TerminalConsoleCommandSender(); // Paper
                // CraftBukkit end

        """);
        source.replace("after PlayerList/<init>(MinecraftServer, int)/new WhiteList", "after PlayerList/<init>(MinecraftServer, int)/access p", """
                // CraftBukkit start
                // this.o = Maps.newHashMap();
                // this.p = Maps.newHashMap();
                // CraftBukkit end
        """);
        source.insert("head PlayerList/a(NetworkManager, EntityPlayer)", """
                EntityPlayer prev = pendingPlayers.put(entityplayer.getUniqueID(), entityplayer);// Paper
                if (prev != null) {
                    disconnectPendingPlayer(prev);
                }
                entityplayer.networkManager = networkmanager; // Paper
                entityplayer.loginTime = System.currentTimeMillis(); // Paper
        """);
        source.insert("after PlayerList/a(NetworkManager, EntityPlayer)/worldserver", """
                // CraftBukkit start - Better rename detection
                if (nbttagcompound != null && nbttagcompound.hasKey("bukkit")) {
                    NBTTagCompound bukkit = nbttagcompound.getCompound("bukkit");
                    s = bukkit.hasKeyOfType("lastKnownName", 8) ? bukkit.getString("lastKnownName") : s;
                }String lastKnownName = s; // Paper
                if (nbttagcompound == null) entityplayer.moveToSpawn(worldserver); // Paper - only move to spawn on first login, otherwise, stay where you are....
                // CraftBukkit end
        """);
        source.replace("PlayerList/a(NetworkManager, EntityPlayer)/call info", """
                // Spigot start - spawn location event
                Player bukkitPlayer = entityplayer.getBukkitEntity();
                PlayerSpawnLocationEvent ev = new com.destroystokyo.paper.event.player.PlayerInitialSpawnEvent(bukkitPlayer, bukkitPlayer.getLocation()); // Paper use our duplicate event
                Bukkit.getPluginManager().callEvent(ev);

                Location loc = ev.getSpawnLocation();
                worldserver = ((CraftWorld) loc.getWorld()).getHandle();

                entityplayer.spawnIn(worldserver);
                entityplayer.setPositionRaw(loc.getX(), loc.getY(), loc.getZ()); // Paper - set raw so we aren't fully joined to the world (not added to chunk or world)
                entityplayer.setYawPitch(loc.getYaw(), loc.getPitch());
                // Spigot end

                // CraftBukkit - Moved message to after join
                // PlayerList.LOGGER.info("{}[{}] logged in with entity id {} at ({}, {}, {})", entityplayer.getDisplayName().getString(), s1, entityplayer.getId(), entityplayer.locX(), entityplayer.locY(), entityplayer.locZ());
        """);
        source.replace("PlayerList/a(NetworkManager, EntityPlayer)/call getSeed", """
                // CraftBukkit - getType()
                // Spigot - view distance
                networkmanager.queueImmunity = true; // Paper
                playerconnection.sendPacket(new PacketPlayOutLogin(entityplayer.getId(), entityplayer.playerInteractManager.getGameMode(), WorldData.c(worlddata.getSeed()), worlddata.isHardcore(), worldserver.worldProvider.getDimensionManager().getType(), this.getMaxPlayers(), worlddata.getType(), worldserver.getChunkProvider().playerChunkMap.getLoadViewDistance(), flag1, !flag)); // Paper - no-tick view distance
                entityplayer.getBukkitEntity().sendSupportedChannels(); // CraftBukkit
        """);
        source.insert("before PlayerList/a(NetworkManager, EntityPlayer)/call d", """
                playerconnection.sendPacket(new PacketPlayOutEntityStatus(entityplayer, (byte) (worldserver.getGameRules().getBoolean(GameRules.REDUCED_DEBUG_INFO) ? 22 : 23))); // Paper - fix this rule not being initialized on the client
                networkmanager.queueImmunity = false; // Paper
        """);
        source.insert("before PlayerList/a(NetworkManager, EntityPlayer)/chatmessage", """
                // Paper start - async load spawn in chunk
                WorldServer finalWorldserver = worldserver;
                int chunkX = loc.getBlockX() >> 4;
                int chunkZ = loc.getBlockZ() >> 4;
                final ChunkCoordIntPair pos = new ChunkCoordIntPair(chunkX, chunkZ);
                PlayerChunkMap playerChunkMap = finalWorldserver.getChunkProvider().playerChunkMap;
                playerChunkMap.chunkDistanceManager.addTicketAtLevel(TicketType.LOGIN, pos, 31, pos.pair());
                worldserver.getChunkProvider().markAreaHighPriority(pos, 28, 3);
                worldserver.getChunkProvider().getChunkAtAsynchronously(chunkX, chunkZ, true, false).thenApply(chunk -> {
                    PlayerChunk updatingChunk = playerChunkMap.getUpdatingChunk(pos.pair());
                    if (updatingChunk != null) {
                        return updatingChunk.getEntityTickingFuture();
                    } else {
                        return CompletableFuture.completedFuture(chunk);
                    }
                }).thenAccept(chunk -> {
                    playerconnection.playerJoinReady = () -> {
                        postChunkLoadJoin(
                            entityplayer, finalWorldserver, networkmanager, playerconnection,
                            nbttagcompound, networkmanager.getSocketAddress().toString(), lastKnownName
                        );
                    };
                });
            }

            EntityPlayer getActivePlayer(UUID uuid) {
                EntityPlayer player = this.getUUIDMap().get(uuid);
                return player != null ? player : pendingPlayers.get(uuid);
            }

            void disconnectPendingPlayer(EntityPlayer entityplayer) {
                ChatMessage msg = new ChatMessage("multiplayer.disconnect.duplicate_login", new Object[0]);
                entityplayer.networkManager.sendPacket(new PacketPlayOutKickDisconnect(msg), (future) -> {
                    entityplayer.networkManager.close(msg);
                    entityplayer.networkManager = null;
                });
            }

            private void postChunkLoadJoin(EntityPlayer entityplayer, WorldServer worldserver, NetworkManager networkmanager, PlayerConnection playerconnection, NBTTagCompound nbttagcompound, String s1, String s) {
                pendingPlayers.remove(entityplayer.getUniqueID(), entityplayer);
                if (!networkmanager.isConnected()) {
                    return;
                }
                entityplayer.didPlayerJoinEvent = true;
                // Paper end
        """);
        source.insert("after PlayerList/a(NetworkManager, EntityPlayer)/if [2/8]", """
                // CraftBukkit start
                chatmessage.a(EnumChatFormat.YELLOW);
                String joinMessage = CraftChatMessage.fromComponent(chatmessage);
        """);
        source.replace("PlayerList/a(NetworkManager, EntityPlayer)/call sendMessage", "");
        source.insert("after PlayerList/a(NetworkManager, EntityPlayer)/call add", """
                this.playersByName.put(entityplayer.getName().toLowerCase(java.util.Locale.ROOT), entityplayer); // Spigot
        """);
        source.replace("after PlayerList/a(NetworkManager, EntityPlayer)/call put", "after PlayerList/a(NetworkManager, EntityPlayer)/call sendAll", """
                // this.sendAll(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER, new EntityPlayer[]{entityplayer})); // CraftBukkit - replaced with loop below

                // Paper start - correctly register player BEFORE PlayerJoinEvent, so the entity is valid and doesn't require tick delay hacks
                entityplayer.supressTrackerForLogin = true;
                worldserver.addPlayerJoin(entityplayer);
                this.server.getBossBattleCustomData().a(entityplayer); // see commented out section below worldserver.addPlayerJoin(entityplayer);
                mountSavedVehicle(entityplayer, worldserver, nbttagcompound);
                // Paper end
                // CraftBukkit start
                PlayerJoinEvent playerJoinEvent = new PlayerJoinEvent(cserver.getPlayer(entityplayer), joinMessage);
                cserver.getPluginManager().callEvent(playerJoinEvent);

                if (!entityplayer.playerConnection.networkManager.isConnected()) {
                    return;
                }

                joinMessage = playerJoinEvent.getJoinMessage();

                if (joinMessage != null && joinMessage.length() > 0) {
                    // Paper start - Removed sendAll for loop and broadcasted to console also
                    server.getPlayerList().sendMessage(CraftChatMessage.fromString(joinMessage));
                    // Paper end
                }
                // CraftBukkit end

                // CraftBukkit start - sendAll above replaced with this loop
                PacketPlayOutPlayerInfo packet = new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER, entityplayer);
        """);
        source.replace("after PlayerList/a(NetworkManager, EntityPlayer)/i", "after PlayerList/a(NetworkManager, EntityPlayer)/call get", """
                    EntityPlayer entityplayer1 = (EntityPlayer) this.players.get(i);

                    if (entityplayer1.getBukkitEntity().canSee(entityplayer.getBukkitEntity())) {
                        entityplayer1.playerConnection.sendPacket(packet);
                    }

                    if (!entityplayer.getBukkitEntity().canSee(entityplayer1.getBukkitEntity())) {
                        continue;
                    }

                    entityplayer.playerConnection.sendPacket(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER, new EntityPlayer[] { entityplayer1}));
                }
                entityplayer.sentListPacket = true;
                entityplayer.supressTrackerForLogin = false; // Paper
                // CraftBukkit end

                entityplayer.playerConnection.sendPacket(new PacketPlayOutEntityMetadata(entityplayer.getId(), entityplayer.datawatcher, true)); // CraftBukkit - BungeeCord#2321, send complete data to self on spawn

                // CraftBukkit start - Only add if the player wasn't moved in the event
                if (entityplayer.world == worldserver && !worldserver.getPlayers().contains(entityplayer)) {
                    worldserver.addPlayerJoin(entityplayer);
                    this.server.getBossBattleCustomData().a(entityplayer);
        """);
        source.replace("before PlayerList/a(NetworkManager, EntityPlayer)/call addPlayerJoin", "after PlayerList/a(NetworkManager, EntityPlayer)/call getBossBattleCustomData", """
                worldserver = server.getWorldServer(entityplayer.dimension);  // CraftBukkit - Update in case join event changed it
                // CraftBukkit end
        """);
        source.insert("before PlayerList/a(NetworkManager, EntityPlayer)/conditional_and", """
                // Paper start - move vehicle into method so it can be called above - short circuit around that code
                ((WorldServer)entityplayer.world).getChunkProvider().playerChunkMap.addEntity(entityplayer); // track entity now
                onPlayerJoinFinish(entityplayer, worldserver, s1);
            }
            private void mountSavedVehicle(EntityPlayer entityplayer, WorldServer worldserver, NBTTagCompound nbttagcompound) {
                // Paper end
        """);
        source.replace("before PlayerList/a(NetworkManager, EntityPlayer)/entity", "after PlayerList/a(NetworkManager, EntityPlayer)/return", """
                    // CraftBukkit start
                    WorldServer finalWorldServer = worldserver;
                    Entity entity = EntityTypes.a(nbttagcompound1.getCompound("Entity"), finalWorldServer, (entity1) -> {
                        return !finalWorldServer.addEntitySerialized(entity1, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.MOUNT) ? null : entity1; // Paper
                        // CraftBukkit end
        """);
        source.insert("before PlayerList/a(NetworkManager, EntityPlayer)/call syncInventory", """
                // Paper start
            }
            public void onPlayerJoinFinish(EntityPlayer entityplayer, WorldServer worldserver, String s1) {
                // Paper end
        """);
        source.insert("tail PlayerList/a(NetworkManager, EntityPlayer)", """
                // Paper start - Add to collideRule team if needed
                final Scoreboard scoreboard = this.getServer().getWorldServer(DimensionManager.OVERWORLD).getScoreboard();
                final ScoreboardTeam collideRuleTeam = scoreboard.getTeam(collideRuleTeamName);
                if (this.collideRuleTeamName != null && collideRuleTeam != null && entityplayer.getScoreboardTeam() == null) {
                    scoreboard.addPlayerToTeam(entityplayer.getName(), collideRuleTeam);
                }
                // Paper end
                // CraftBukkit - Moved from above, added world
                PlayerList.LOGGER.info("{}[{}] logged in with entity id {} at ([{}]{}, {}, {})", entityplayer.getDisplayName().getString(), s1, entityplayer.getId(), entityplayer.world.worldData.getName(), entityplayer.locX(), entityplayer.locY(), entityplayer.locZ());
        """);
        source.insert("head PlayerList/setPlayerFileData(WorldServer)", """
                if (playerFileData != null) return; // CraftBukkit
        """);
        source.replace("after PlayerList/setPlayerFileData(WorldServer)/anonymous/a(WorldBorder, double)/d0", "tail PlayerList/setPlayerFileData(WorldServer)/anonymous/a(WorldBorder, double)", """
                        PlayerList.this.sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_SIZE), worldborder.world);
        """);
        source.replace("after PlayerList/setPlayerFileData(WorldServer)/anonymous/a(WorldBorder, double, double, long)/i", "tail PlayerList/setPlayerFileData(WorldServer)/anonymous/a(WorldBorder, double, double, long)", """
                        PlayerList.this.sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.LERP_SIZE), worldborder.world);
        """);
        source.replace("after PlayerList/setPlayerFileData(WorldServer)/anonymous/a(WorldBorder, double, double)/d0", "tail PlayerList/setPlayerFileData(WorldServer)/anonymous/a(WorldBorder, double, double)", """
                        PlayerList.this.sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_CENTER), worldborder.world);
        """);
        source.replace("after PlayerList/setPlayerFileData(WorldServer)/anonymous/a(WorldBorder, int)/i", "tail PlayerList/setPlayerFileData(WorldServer)/anonymous/a(WorldBorder, int)", """
                        PlayerList.this.sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_WARNING_TIME), worldborder.world);
        """);
        source.replace("after PlayerList/setPlayerFileData(WorldServer)/anonymous/b(WorldBorder, int)/i", "tail PlayerList/setPlayerFileData(WorldServer)/anonymous/b(WorldBorder, int)", """
                        PlayerList.this.sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_WARNING_BLOCKS), worldborder.world);
        """);
        source.insert("head PlayerList/savePlayerFile(EntityPlayer)", """
                if (!entityplayer.getBukkitEntity().isPersistent()) return; // CraftBukkit
                if (!entityplayer.didPlayerJoinEvent) return; // Paper - If we never fired PJE, we disconnected during login. Data has not changed, and additionally, our saved vehicle is not loaded! If we save now, we will lose our vehicle (CraftBukkit bug)
        """);
        source.replace("after PlayerList/savePlayerFile(EntityPlayer)/call save", "after PlayerList/savePlayerFile(EntityPlayer)/serverstatisticmanager", """
                ServerStatisticManager serverstatisticmanager = (ServerStatisticManager) entityplayer.getStatisticManager(); // CraftBukkit
        """);
        source.replace("PlayerList/savePlayerFile(EntityPlayer)/advancementdataplayer", """
                AdvancementDataPlayer advancementdataplayer = (AdvancementDataPlayer) entityplayer.getAdvancementData(); // CraftBukkit
        """);
        source.replace("before PlayerList/disconnect(EntityPlayer)", "head PlayerList/disconnect(EntityPlayer)", """
            public String disconnect(EntityPlayer entityplayer) { // CraftBukkit - return string
        """);
        source.insert("before PlayerList/disconnect(EntityPlayer)/call savePlayerFile", """

                // CraftBukkit start - Quitting must be before we do final save of data, in case plugins need to modify it
                entityplayer.closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.DISCONNECT); // Paper

                PlayerQuitEvent playerQuitEvent = new PlayerQuitEvent(cserver.getPlayer(entityplayer), "\\u00A7e" + entityplayer.getName() + " left the game");
                if (entityplayer.didPlayerJoinEvent) cserver.getPluginManager().callEvent(playerQuitEvent); // Paper - if we disconnected before join ever fired, don't fire quit
                entityplayer.getBukkitEntity().disconnect(playerQuitEvent.getQuitMessage());

                if (server.isMainThread()) entityplayer.playerTick(); // SPIGOT-924 // Paper - don't tick during emergency shutdowns (Watchdog)
                // CraftBukkit end

                // Paper start - Remove from collideRule team if needed
                if (this.collideRuleTeamName != null) {
                    final Scoreboard scoreBoard = this.server.getWorldServer(DimensionManager.OVERWORLD).getScoreboard();
                    final ScoreboardTeam team = scoreBoard.getTeam(this.collideRuleTeamName);
                    if (entityplayer.getScoreboardTeam() == team && team != null) {
                        scoreBoard.removePlayerFromTeam(entityplayer.getName(), team);
                    }
                }
                // Paper end

        """);
        source.insert("before PlayerList/disconnect(EntityPlayer)/call b", """
                this.playersByName.remove(entityplayer.getName().toLowerCase(java.util.Locale.ROOT)); // Spigot
        """);
        source.replace("before PlayerList/disconnect(EntityPlayer)/access o", "after PlayerList/disconnect(EntityPlayer)/access p", """
                    // CraftBukkit start
                    // this.o.remove(uuid);
                    // this.p.remove(uuid);
                    // CraftBukkit end
                }
                // Paper start
                entityplayer1 = pendingPlayers.get(uuid);
                if (entityplayer1 == entityplayer) {
                    pendingPlayers.remove(uuid);
                }
                entityplayer.networkManager = null;
                // Paper end

                // CraftBukkit start
                //  this.sendAll(new PacketPlayOutPlayerInfo(EnumPlayerInfoAction.REMOVE_PLAYER, new EntityPlayer[]{entityplayer}));
                PacketPlayOutPlayerInfo packet = new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.REMOVE_PLAYER, entityplayer);
                for (int i = 0; i < players.size(); i++) {
                    EntityPlayer entityplayer2 = (EntityPlayer) this.players.get(i);

                    if (entityplayer2.getBukkitEntity().canSee(entityplayer.getBukkitEntity())) {
                        entityplayer2.playerConnection.sendPacket(packet);
                    } else {
                        entityplayer2.getBukkitEntity().removeDisconnectingPlayer(entityplayer.getBukkitEntity());
                    }
                }
                // This removes the scoreboard (and player reference) for the specific player in the manager
                cserver.getScoreboardManager().removePlayer(entityplayer.getBukkitEntity());
                // CraftBukkit end

                return entityplayer.didPlayerJoinEvent ? playerQuitEvent.getQuitMessage() : null; // CraftBukkit // Paper - don't print quit if we never printed join
            }

            // CraftBukkit start - Whole method, SocketAddress to LoginListener, added hostname to signature, return EntityPlayer
            public EntityPlayer attemptLogin(LoginListener loginlistener, GameProfile gameprofile, String hostname) {
                ChatMessage chatmessage;

                // Moved from processLogin
                UUID uuid = EntityHuman.a(gameprofile);
                List<EntityPlayer> list = Lists.newArrayList();

                EntityPlayer entityplayer;

                for (int i = 0; i < this.players.size(); ++i) {
                    entityplayer = (EntityPlayer) this.players.get(i);
                    if (entityplayer.getUniqueID().equals(uuid)) {
                        list.add(entityplayer);
                    }
                }
                // Paper start - check pending players too
                entityplayer = pendingPlayers.get(uuid);
                if (entityplayer != null) {
                    this.pendingPlayers.remove(uuid);
                    disconnectPendingPlayer(entityplayer);
                }
                // Paper end

                Iterator iterator = list.iterator();

                while (iterator.hasNext()) {
                    entityplayer = (EntityPlayer) iterator.next();
                    savePlayerFile(entityplayer); // CraftBukkit - Force the player's inventory to be saved
                    entityplayer.playerConnection.disconnect(new ChatMessage("multiplayer.disconnect.duplicate_login", new Object[0]));
        """);
        source.replace("before PlayerList/disconnect(EntityPlayer)/new_array", "after PlayerList/disconnect(EntityPlayer)", """
                // Instead of kicking then returning, we need to store the kick reason
                // in the event, check with plugins to see if it's ok, and THEN kick
                // depending on the outcome.
                SocketAddress socketaddress = loginlistener.networkManager.getSocketAddress();
        """);
        source.replace("before PlayerList/attemptLogin(SocketAddress, GameProfile)", "after PlayerList/attemptLogin(SocketAddress, GameProfile)/chatmessage", """
                EntityPlayer entity = new EntityPlayer(this.server, this.server.getWorldServer(DimensionManager.OVERWORLD), gameprofile, new PlayerInteractManager(this.server.getWorldServer(DimensionManager.OVERWORLD)));
                entity.isRealPlayer = true; // Paper
                Player player = entity.getBukkitEntity();
                PlayerLoginEvent event = new PlayerLoginEvent(player, hostname, ((java.net.InetSocketAddress) socketaddress).getAddress(), ((java.net.InetSocketAddress) loginlistener.networkManager.getRawAddress()).getAddress());
        """);
        source.replace("before PlayerList/attemptLogin(SocketAddress, GameProfile)/if [1/5]", "after PlayerList/attemptLogin(SocketAddress, GameProfile)/type_cast", """
                // Paper start - Fix MC-158900
                GameProfileBanEntry gameprofilebanentry;
                if (getProfileBans().isBanned(gameprofile) && (gameprofilebanentry = getProfileBans().get(gameprofile)) != null) {
                    // Paper end
        """);
        source.replace("before PlayerList/attemptLogin(SocketAddress, GameProfile)/return [1/4]", "before PlayerList/attemptLogin(SocketAddress, GameProfile)/ipbanentry", """
                    // return chatmessage;
                    if (!gameprofilebanentry.hasExpired()) event.disallow(PlayerLoginEvent.Result.KICK_BANNED, CraftChatMessage.fromComponent(chatmessage)); // Spigot
                } else if (!this.isWhitelisted(gameprofile, event)) { // Paper
                    chatmessage = new ChatMessage("multiplayer.disconnect.not_whitelisted", new Object[0]);
                    //event.disallow(PlayerLoginEvent.Result.KICK_WHITELIST, org.spigotmc.SpigotConfig.whitelistMessage); // Spigot // Paper - moved to isWhitelisted
                } else if (getIPBans().isBanned(socketaddress) && getIPBans().get(socketaddress) != null && !getIPBans().get(socketaddress).hasExpired()) { // Paper - fix NPE with temp ip bans
        """);
        source.replace("before PlayerList/attemptLogin(SocketAddress, GameProfile)/return [3/4]", "tail PlayerList/attemptLogin(SocketAddress, GameProfile)/block [5/7]", """
                    // return chatmessage;
                    event.disallow(PlayerLoginEvent.Result.KICK_BANNED, CraftChatMessage.fromComponent(chatmessage));
        """);
        source.replace("PlayerList/attemptLogin(SocketAddress, GameProfile)/call f", """
                    // return this.players.size() >= this.maxPlayers && !this.f(gameprofile) ? new ChatMessage("multiplayer.disconnect.server_full", new Object[0]) : null;
                    if (this.players.size() >= this.maxPlayers && !this.f(gameprofile)) {
                        event.disallow(PlayerLoginEvent.Result.KICK_FULL, org.spigotmc.SpigotConfig.serverFullMessage); // Spigot
                    }
        """);
        source.insert("tail PlayerList/attemptLogin(SocketAddress, GameProfile)", """

                cserver.getPluginManager().callEvent(event);
                if (event.getResult() != PlayerLoginEvent.Result.ALLOWED) {
                    loginlistener.disconnect(event.getKickMessage());
                    return null;
                }
                return entity;
        """);
        source.replace("before PlayerList/processLogin(GameProfile)", "head PlayerList/processLogin(GameProfile)", """
            public EntityPlayer processLogin(GameProfile gameprofile, EntityPlayer player) { // CraftBukkit - added EntityPlayer
                /* CraftBukkit startMoved up
        """);
        source.insert("tail PlayerList/processLogin(GameProfile)", """
                */
                return player;
                // CraftBukkit end
        """);
        source.insert("before PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)", """
            // CraftBukkit start
        """);
        source.insert("head PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)", """
                return this.moveToWorld(entityplayer, dimensionmanager, flag, null, true);
            }

            public EntityPlayer moveToWorld(EntityPlayer entityplayer, DimensionManager dimensionmanager, boolean flag, Location location, boolean avoidSuffocation) {
                entityplayer.stopRiding(); // CraftBukkit
        """);
        source.insert("after PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/call remove", """
                this.playersByName.remove(entityplayer.getName().toLowerCase(java.util.Locale.ROOT)); // Spigot
        """);
        source.insert("before PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/use dimensionmanager", """
                /* CraftBukkit start
        """);
        source.insert("after PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/entityplayer1", """
                // */
                EntityPlayer entityplayer1 = entityplayer;
                org.bukkit.World fromWorld = entityplayer.getBukkitEntity().getWorld();
                entityplayer.viewingCredits = false;
                // CraftBukkit end
        """);
        source.replace("PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/worldserver", """
                // WorldServer worldserver = this.server.getWorldServer(entityplayer.dimension);  // CraftBukkit - handled later
        """);
        source.replace("before PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/call a [2/4]", "after PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/optional", """
                // this.a(entityplayer1, entityplayer, worldserver); // CraftBukkit - removed
        """);
        source.replace("before PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/call isPresent", "after PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/vec3d", """
                // Paper start
                boolean isBedSpawn = false;
                boolean isRespawn = false;
                // Paper end
        """);
        source.replace("before PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/call setPositionRotation", "after PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/int_literal", """
                // CraftBukkit start - fire PlayerRespawnEvent
                if (location == null) {
                    //boolean isBedSpawn = false; Paper - moved up
                    CraftWorld cworld = (CraftWorld) this.server.server.getWorld(entityplayer.spawnWorld);
                    if (cworld != null && blockposition != null) {
                    Optional<Vec3D> optional = EntityHuman.getBed(cworld.getHandle(), blockposition, flag1);

                        if (optional.isPresent()) {
                            Vec3D vec3d = (Vec3D) optional.get();

                            isBedSpawn = true;
                            location = new Location(cworld, vec3d.x, vec3d.y, vec3d.z);
                        } else {
                            entityplayer1.setRespawnPosition(null, true, false);
                            entityplayer1.playerConnection.sendPacket(new PacketPlayOutGameStateChange(0, 0.0F));
                        }
        """);
        source.insert("after PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/if [3/3]", """

                    if (location == null) {
                        cworld = (CraftWorld) this.server.server.getWorlds().get(0);
                        blockposition = entityplayer1.getSpawnPoint(cworld.getHandle());
                        location = new Location(cworld, (double) ((float) blockposition.getX() + 0.5F), (double) ((float) blockposition.getY() + 0.1F), (double) ((float) blockposition.getZ() + 0.5F));
                    }

                    Player respawnPlayer = cserver.getPlayer(entityplayer1);
                    PlayerRespawnEvent respawnEvent = new PlayerRespawnEvent(respawnPlayer, location, isBedSpawn);
                    cserver.getPluginManager().callEvent(respawnEvent);
                    // Spigot Start
                    if (entityplayer.playerConnection.isDisconnected()) {
                        return entityplayer;
                    }
                    // Spigot End

                    location = respawnEvent.getRespawnLocation();
                    if (!flag) entityplayer.reset(); // SPIGOT-4785
                    isRespawn = true; // Paper
                } else {
                    location.setWorld(server.getWorldServer(dimensionmanager).getWorld());
                }
                WorldServer worldserver = ((CraftWorld) location.getWorld()).getHandle();
                entityplayer1.forceSetPositionRotation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
                // CraftBukkit end

                worldserver.getChunkProvider().addTicket(TicketType.POST_TELEPORT, new ChunkCoordIntPair(location.getBlockX() >> 4, location.getBlockZ() >> 4), 1, entityplayer.getId()); // Paper
                entityplayer1.forceCheckHighPriority(); // Player
                while (avoidSuffocation && !worldserver.getCubes(entityplayer1) && entityplayer1.locY() < 256.0D) {
                    entityplayer1.setPosition(entityplayer1.locX(), entityplayer1.locY() + 1.0D, entityplayer1.locZ());
                }
                // CraftBukkit start
                // Force the client to refresh their chunk cache
                if (fromWorld.getEnvironment() == worldserver.getWorld().getEnvironment()) {
                    entityplayer1.playerConnection.sendPacket(new PacketPlayOutRespawn(worldserver.worldProvider.getDimensionManager().getDimensionID() >= 0 ? DimensionManager.NETHER : DimensionManager.OVERWORLD, WorldData.c(worldserver.getWorldData().getSeed()), worldserver.getWorldData().getType(), entityplayer.playerInteractManager.getGameMode()));
        """);
        source.replace("before PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/less_than", "after PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/block [8/8]", """
                WorldData worlddata = worldserver.getWorldData();
        """);
        source.replace("before PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/worlddata", "after PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/call c", """
                entityplayer1.playerConnection.sendPacket(new PacketPlayOutRespawn(worldserver.worldProvider.getDimensionManager().getType(),  WorldData.c(worldserver.getWorldData().getSeed()), worldserver.getWorldData().getType(), entityplayer1.playerInteractManager.getGameMode()));
                entityplayer1.playerConnection.sendPacket(new PacketPlayOutViewDistance(worldserver.getChunkProvider().playerChunkMap.getLoadViewDistance())); // Paper - no-tick view distance
                entityplayer1.spawnIn(worldserver);
                entityplayer1.dead = false;
                entityplayer1.playerConnection.teleport(new Location(worldserver.getWorld(), entityplayer1.locX(), entityplayer1.locY(), entityplayer1.locZ(), entityplayer1.yaw, entityplayer1.pitch));
                entityplayer1.setSneaking(false);
        """);
        source.replace("before PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/access yaw", "before PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/new PacketPlayOutSpawnPosition", """
                // entityplayer1.playerConnection.a(entityplayer1.locX(), entityplayer1.locY(), entityplayer1.locZ(), entityplayer1.yaw, entityplayer1.pitch);
        """);
        source.replace("after PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/call d", "before PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/call setHealth", """
                if (!entityplayer.playerConnection.isDisconnected()) {
                    worldserver.addPlayerRespawn(entityplayer1);
                    this.players.add(entityplayer1);
                    this.playersByName.put(entityplayer1.getName().toLowerCase(java.util.Locale.ROOT), entityplayer1); // Spigot
                    this.j.put(entityplayer1.getUniqueID(), entityplayer1);
                }
                // entityplayer1.syncInventory();
        """);
        source.insert("before PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/return", """
                // Added from changeDimension
                updateClient(entityplayer); // Update health, etc...
                entityplayer.updateAbilities();
                for (Object o1 : entityplayer.getEffects()) {
                    MobEffect mobEffect = (MobEffect) o1;
                    entityplayer.playerConnection.sendPacket(new PacketPlayOutEntityEffect(entityplayer.getId(), mobEffect));
                }

                entityplayer.setSneaking(false); // Paper - fix MC-10657

                // Fire advancement trigger
                entityplayer.triggerDimensionAdvancements(((CraftWorld) fromWorld).getHandle());

                // Don't fire on respawn
                if (fromWorld != location.getWorld()) {
                    PlayerChangedWorldEvent event = new PlayerChangedWorldEvent(entityplayer.getBukkitEntity(), fromWorld);
                    server.server.getPluginManager().callEvent(event);
                }

                // Save player file again if they were disconnected
                if (entityplayer.playerConnection.isDisconnected()) {
                    this.savePlayerFile(entityplayer);
                }

                // Paper start
                if (isRespawn) {
                    cserver.getPluginManager().callEvent(new com.destroystokyo.paper.event.player.PlayerPostRespawnEvent(entityplayer.getBukkitEntity(), location, isBedSpawn));
                }
                // Paper end

                // CraftBukkit end
        """);
        source.replace("after PlayerList/tick()/greater_than", "before PlayerList/tick()/assignment", """
                    // CraftBukkit start
                    for (int i = 0; i < this.players.size(); ++i) {
                        final EntityPlayer target = (EntityPlayer) this.players.get(i);

                        target.playerConnection.sendPacket(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.UPDATE_LATENCY, Iterables.filter(this.players, new Predicate<EntityPlayer>() {
                            @Override
                            public boolean apply(EntityPlayer input) {
                                return target.getBukkitEntity().canSee(input.getBukkitEntity());
                            }
                        })));
                    }
                    // CraftBukkit end
        """);
        source.insert("after PlayerList/sendAll(Packet<?>)", """

            // CraftBukkit start - add a world/entity limited version
            public void sendAll(Packet packet, EntityHuman entityhuman) {
                for (int i = 0; i < this.players.size(); ++i) {
                    EntityPlayer entityplayer =  this.players.get(i);
                    if (entityhuman != null && entityhuman instanceof EntityPlayer && !entityplayer.getBukkitEntity().canSee(((EntityPlayer) entityhuman).getBukkitEntity())) {
                        continue;
                    }
                    ((EntityPlayer) this.players.get(i)).playerConnection.sendPacket(packet);
                }
            }

            public void sendAll(Packet packet, World world) {
                for (int i = 0; i < world.getPlayers().size(); ++i) {
                    ((EntityPlayer) world.getPlayers().get(i)).playerConnection.sendPacket(packet);
                }

            }
            // CraftBukkit end
        """);
        source.insert("before PlayerList/a(EntityPlayer, int)/call a", """
                entityplayer.getBukkitEntity().recalculatePermissions(); // CraftBukkit
        """);
        source.insert("before PlayerList/isWhitelisted(GameProfile)", """
            // Paper start
        """);
        source.replace("head PlayerList/isWhitelisted(GameProfile)", "tail PlayerList/isWhitelisted(GameProfile)", """
                return isWhitelisted(gameprofile, null);
        """);
        source.insert("after PlayerList/isWhitelisted(GameProfile)", """
            public boolean isWhitelisted(GameProfile gameprofile, org.bukkit.event.player.PlayerLoginEvent loginEvent) {
                boolean isOp = this.operators.d(gameprofile);
                boolean isWhitelisted = !this.getHasWhitelist() || isOp || this.whitelist.d(gameprofile);
                final com.destroystokyo.paper.event.profile.ProfileWhitelistVerifyEvent event;
                event = new com.destroystokyo.paper.event.profile.ProfileWhitelistVerifyEvent(MCUtil.toBukkit(gameprofile), this.getHasWhitelist(), isWhitelisted, isOp, org.spigotmc.SpigotConfig.whitelistMessage);
                event.callEvent();
                if (!event.isWhitelisted()) {
                    if (loginEvent != null) {
                        loginEvent.disallow(PlayerLoginEvent.Result.KICK_WHITELIST, event.getKickMessage() == null ? org.spigotmc.SpigotConfig.whitelistMessage : event.getKickMessage());
                    }
                    return false;
                }
                return true;
            }
            // Paper end
        """);
        source.replace("after PlayerList/getPlayer(String)/s", "tail PlayerList/getPlayer(String)", """
                return this.playersByName.get(s.toLowerCase(java.util.Locale.ROOT)); // Spigot
        """);
        source.replace("head PlayerList/sendPacketNearby(EntityHuman, double, double, double, double, DimensionManager, Packet<?>)", "after PlayerList/sendPacketNearby(EntityHuman, double, double, double, double, DimensionManager, Packet<?>)/call get", """
                // Paper start - Use world list instead of server list where preferable
                sendPacketNearby(entityhuman, d0, d1, d2, d3, dimensionmanager, null, packet); // Retained for compatibility
            }
        """);
        source.replace("before PlayerList/sendPacketNearby(EntityHuman, double, double, double, double, DimensionManager, Packet<?>)/equal_to", "before PlayerList/sendPacketNearby(EntityHuman, double, double, double, double, DimensionManager, Packet<?>)/d4", """
            public void sendPacketNearby(@Nullable EntityHuman entityhuman, double d0, double d1, double d2, double d3, WorldServer world, Packet<?> packet) {
                sendPacketNearby(entityhuman, d0, d1, d2, d3, world.worldProvider.getDimensionManager(), world, packet);
            }

            public void sendPacketNearby(@Nullable EntityHuman entityhuman, double d0, double d1, double d2, double d3, DimensionManager dimensionmanager, @Nullable WorldServer world, Packet<?> packet) {
                if (world == null && entityhuman != null && entityhuman.world instanceof WorldServer) {
                    world = (WorldServer) entityhuman.world;
                }

                // Paper start
                if ((world == null || world.chunkProvider == null) && dimensionmanager != null) {
                    world = dimensionmanager.world;
                }
                if (world == null) {
                    LOGGER.error("Sending packet to invalid world" + entityhuman + " " + dimensionmanager + " - " + packet.getClass().getName(), new Throwable());
                    return; // ??? shouldn't happen...
                }
                PlayerChunkMap chunkMap = world.chunkMap;
                Object[] backingSet;
                if (chunkMap == null) {
                    // Really shouldn't happen...
                    backingSet = world.players.toArray();
                } else {
                    com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> nearbyPlayers = chunkMap.playerViewDistanceBroadcastMap.getObjectsInRange(MCUtil.fastFloor(d0) >> 4, MCUtil.fastFloor(d2) >> 4);
                    if (nearbyPlayers == null) {
                        return;
                    }
                    backingSet = nearbyPlayers.getBackingSet();
                }

                for (Object object : backingSet) {
                    if (!(object instanceof EntityPlayer)) continue;
                    EntityPlayer entityplayer = (EntityPlayer) object;
                    // Paper end

                    // CraftBukkit start - Test if player receiving packet can see the source of the packet
                    if (entityhuman != null && entityhuman instanceof EntityPlayer && !entityplayer.getBukkitEntity().canSee(((EntityPlayer) entityhuman).getBukkitEntity())) {
                       continue;
                    }
                    // CraftBukkit end

                    if (entityplayer != entityhuman && (world != null || entityplayer.dimension == dimensionmanager)) { // Paper
        """);
        source.insert("head PlayerList/savePlayers()", """
                MCUtil.ensureMain("Save Players" , () -> { // Paper - Ensure main
                MinecraftTimings.savePlayers.startTiming(); // Paper
        """);
        source.replace("after PlayerList/savePlayers()/for_loop", "tail PlayerList/savePlayers()", """
                MinecraftTimings.savePlayers.stopTiming(); // Paper
                return null; }); // Paper - ensure main
        """);
        source.replace("head PlayerList/a(EntityPlayer, WorldServer)", "after PlayerList/a(EntityPlayer, WorldServer)/worldborder", """
                WorldBorder worldborder = entityplayer.world.getWorldBorder(); // CraftBukkit
        """);
        source.replace("after PlayerList/a(EntityPlayer, WorldServer)/parenthesized", "after PlayerList/a(EntityPlayer, WorldServer)/call b", """
                    // CraftBukkit start - handle player weather
                    // entityplayer.playerConnection.sendPacket(new PacketPlayOutGameStateChange(1, 0.0F));
                    // entityplayer.playerConnection.sendPacket(new PacketPlayOutGameStateChange(7, worldserver.d(1.0F)));
                    // entityplayer.playerConnection.sendPacket(new PacketPlayOutGameStateChange(8, worldserver.b(1.0F)));
                    entityplayer.setPlayerWeather(org.bukkit.WeatherType.DOWNFALL, false);
                    entityplayer.updateWeather(-worldserver.rainLevel, worldserver.rainLevel, -worldserver.thunderLevel, worldserver.thunderLevel);
                    // CraftBukkit end
        """);
        source.replace("after PlayerList/updateClient(EntityPlayer)/call updateInventory", "before PlayerList/updateClient(EntityPlayer)/call sendPacket", """
                // entityplayer.triggerHealthUpdate();
                entityplayer.getBukkitEntity().updateScaledHealth(); // CraftBukkit - Update scaled health on respawn and worldchange
        """);
        source.insert("tail PlayerList/updateClient(EntityPlayer)", """
                // CraftBukkit start - from GameRules
                int i = entityplayer.world.getGameRules().getBoolean(GameRules.REDUCED_DEBUG_INFO) ? 22 : 23;
                entityplayer.playerConnection.sendPacket(new PacketPlayOutEntityStatus(entityplayer, (byte) i));
                float immediateRespawn = entityplayer.world.getGameRules().getBoolean(GameRules.DO_IMMEDIATE_RESPAWN) ? 1.0F: 0.0F;
                entityplayer.playerConnection.sendPacket(new PacketPlayOutGameStateChange(11, immediateRespawn));
                // CraftBukkit end
        """);
        source.replace("head PlayerList/getHasWhitelist()", "tail PlayerList/getHasWhitelist()", """
                return this.whitelist.isEnabled(); // Paper
        """);
        source.replace("head PlayerList/setHasWhitelist(boolean)", "tail PlayerList/setHasWhitelist(boolean)", """
                new com.destroystokyo.paper.event.server.WhitelistToggleEvent(flag).callEvent();
                this.whitelist.setEnabled(flag); // Paper
        """);
        source.insert("before PlayerList/shutdown()", """
            // Paper start - Extract method to allow for restarting flag
        """);
        source.replace("head PlayerList/shutdown()", "after PlayerList/shutdown()/call get", """
                this.shutdown(false);
            }

            public void shutdown(boolean isRestarting) {
                // CraftBukkit start - disconnect safely
                for (EntityPlayer player : this.players) {
                    player.playerConnection.disconnect(!isRestarting ? this.server.server.getShutdownMessage() : org.spigotmc.SpigotConfig.restartMessage); // CraftBukkit - add custom shutdown message // Paper - add isRestarting flag
        """);
        source.insert("after PlayerList/shutdown()/for_loop", """
                // CraftBukkit end
        """);
        source.insert("tail PlayerList/shutdown()", """
                // Paper start - Remove collideRule team if it exists
                if (this.collideRuleTeamName != null) {
                    final Scoreboard scoreboard = this.getServer().getWorldServer(DimensionManager.OVERWORLD).getScoreboard();
                    final ScoreboardTeam team = scoreboard.getTeam(this.collideRuleTeamName);
                    if (team != null) scoreboard.removeTeam(team);
                }
                // Paper end
        """);
        source.insert("after PlayerList/shutdown()", """
            // Paper end

            // CraftBukkit start
            public void sendMessage(IChatBaseComponent[] iChatBaseComponents) {
                for (IChatBaseComponent component : iChatBaseComponents) {
                    sendMessage(component, true);
                }
            }
            // CraftBukkit end
        """);
        source.replace("before PlayerList/sendMessage(IChatBaseComponent, boolean)/call sendAll", "tail PlayerList/sendMessage(IChatBaseComponent, boolean)", """
                // CraftBukkit start - we run this through our processor first so we can get web links etc
                this.sendAll(new PacketPlayOutChat(CraftChatMessage.fixComponent(ichatbasecomponent), chatmessagetype));
                // CraftBukkit end
        """);
        source.replace("before PlayerList/getStatisticManager(EntityHuman)", "after PlayerList/getStatisticManager(EntityHuman)/call get", """
            // CraftBukkit start
            public ServerStatisticManager getStatisticManager(EntityPlayer entityhuman) {
                ServerStatisticManager serverstatisticmanager = entityhuman.getStatisticManager();
                return serverstatisticmanager == null ? getStatisticManager(entityhuman.getUniqueID(), entityhuman.getDisplayName().getString()) : serverstatisticmanager;
            }

            public ServerStatisticManager getStatisticManager(UUID uuid, String displayName) {
                EntityPlayer entityHuman = this.a(uuid);
                ServerStatisticManager serverstatisticmanager = entityHuman == null ? null : (ServerStatisticManager) entityHuman.getStatisticManager();
                // CraftBukkit end
        """);
        source.replace("PlayerList/getStatisticManager(EntityHuman)/file2", """
                        File file2 = new File(file, displayName + ".json"); // CraftBukkit
        """);
        source.replace("PlayerList/getStatisticManager(EntityHuman)/call put", """
                    // this.o.put(uuid, serverstatisticmanager); // CraftBukkit
        """);
        source.replace("after PlayerList/f(EntityPlayer)/uuid", "after PlayerList/f(EntityPlayer)/call get", """
                AdvancementDataPlayer advancementdataplayer = (AdvancementDataPlayer) entityplayer.getAdvancementData(); // CraftBukkit
        """);
        source.replace("PlayerList/f(EntityPlayer)/call put", """
                    // this.p.put(uuid, advancementdataplayer); // CraftBukkit
        """);
        source.replace("after PlayerList/a(int)/assignment", "before PlayerList/a(int)/iterator", """
                //this.sendAll(new PacketPlayOutViewDistance(i)); // Paper - move into setViewDistance
        """);
        source.replace("head PlayerList/reload()", "after PlayerList/reload()/iterator", """
                // CraftBukkit start
                /*Iterator iterator = this.p.values().iterator();
        """);
        source.insert("after PlayerList/reload()/use advancementdataplayer", """
                }*/

                for (EntityPlayer player : players) {
                    player.getAdvancementData().b();
                    player.getAdvancementData().b(player); // CraftBukkit - trigger immediate flush of advancements
        """);
        source.insert("after PlayerList/reload()/block [2/3]", """
                // CraftBukkit end
        """);
    }
}
