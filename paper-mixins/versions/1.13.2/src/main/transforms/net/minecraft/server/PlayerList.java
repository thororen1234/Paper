package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import co.aikar.timings.MinecraftTimings;
        """);
        source.insert("before PlayerList", """
        // CraftBukkit start
        import com.google.common.base.Predicate;
        import com.google.common.collect.Iterables;

        import org.bukkit.craftbukkit.CraftServer;
        import org.bukkit.craftbukkit.CraftWorld;
        import org.bukkit.craftbukkit.chunkio.ChunkIOExecutor;

        import org.bukkit.Bukkit;
        import org.bukkit.Location;
        import org.bukkit.TravelAgent;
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
        source.replace("after PlayerList/server", "before PlayerList/j", """
            public final List<EntityPlayer> players = new java.util.concurrent.CopyOnWriteArrayList(); // CraftBukkit - ArrayList -> CopyOnWriteArrayList: Iterator safety
        """);
        source.replace("before PlayerList/o", "after PlayerList/p", """
            // CraftBukkit start
            // private final Map<UUID, ServerStatisticManager> o;
            // private final Map<UUID, AdvancementDataPlayer> p;
            // CraftBukkit end
        """);
        source.replace("before PlayerList/hasWhitelist", "before PlayerList/maxPlayers", """
            //private boolean hasWhitelist; // Paper - moved to whitelist object so not duplicated
        """);
        source.insert("before PlayerList/<init>(MinecraftServer)", """
            // CraftBukkit start
            private CraftServer cserver;
            private final Map<String,EntityPlayer> playersByName = new java.util.HashMap<>();
            @Nullable String collideRuleTeamName; // Paper - Team name used for collideRule

        """);
        source.insert("head PlayerList/<init>(MinecraftServer)", """
                this.cserver = minecraftserver.server = new CraftServer(minecraftserver, this);
                minecraftserver.console = new com.destroystokyo.paper.console.TerminalConsoleCommandSender(); // Paper
                // CraftBukkit end

        """);
        source.replace("after PlayerList/<init>(MinecraftServer)/new WhiteList", "after PlayerList/<init>(MinecraftServer)/access p", """
                // CraftBukkit start
                // this.o = Maps.newHashMap();
                // this.p = Maps.newHashMap();
                // CraftBukkit end
        """);
        source.insert("head PlayerList/a(NetworkManager, EntityPlayer)", """
                entityplayer.loginTime = System.currentTimeMillis(); // Paper
        """);
        source.insert("after PlayerList/a(NetworkManager, EntityPlayer)/nbttagcompound", """
                // CraftBukkit start - Better rename detection
                if (nbttagcompound != null && nbttagcompound.hasKey("bukkit")) {
                    NBTTagCompound bukkit = nbttagcompound.getCompound("bukkit");
                    s = bukkit.hasKeyOfType("lastKnownName", 8) ? bukkit.getString("lastKnownName") : s;
                }
                // CraftBukkit end

                // Paper start - support PlayerInitialSpawnEvent
                Location originalLoc = new Location(entityplayer.world.getWorld(), entityplayer.locX, entityplayer.locY, entityplayer.locZ, entityplayer.yaw, entityplayer.pitch);
                com.destroystokyo.paper.event.player.PlayerInitialSpawnEvent event = new com.destroystokyo.paper.event.player.PlayerInitialSpawnEvent(entityplayer.getBukkitEntity(), originalLoc);
                this.server.server.getPluginManager().callEvent(event);

                Location newLoc = event.getSpawnLocation();
                entityplayer.world = ((CraftWorld) newLoc.getWorld()).getHandle();
                entityplayer.locX = newLoc.getX();
                entityplayer.locY = newLoc.getY();
                entityplayer.locZ = newLoc.getZ();
                entityplayer.yaw = newLoc.getYaw();
                entityplayer.pitch = newLoc.getPitch();
                entityplayer.dimension = ((CraftWorld) newLoc.getWorld()).getHandle().dimension;
                // Paper end
        """);
        source.replace("PlayerList/a(NetworkManager, EntityPlayer)/call info", """
                // Spigot start - spawn location event
                Player bukkitPlayer = entityplayer.getBukkitEntity();
                PlayerSpawnLocationEvent ev = new PlayerSpawnLocationEvent(bukkitPlayer, bukkitPlayer.getLocation());
                Bukkit.getPluginManager().callEvent(ev);

                Location loc = ev.getSpawnLocation();
                WorldServer world = ((CraftWorld) loc.getWorld()).getHandle();

                entityplayer.spawnIn(world);
                entityplayer.setPosition(loc.getX(), loc.getY(), loc.getZ());
                entityplayer.setYawPitch(loc.getYaw(), loc.getPitch());\s
                // Spigot end

                // CraftBukkit - Moved message to after join
                // PlayerList.f.info("{}[{}] logged in with entity id {} at ({}, {}, {})", entityplayer.getDisplayName().getString(), s1, entityplayer.getId(), entityplayer.locX, entityplayer.locY, entityplayer.locZ);
        """);
        source.insert("after PlayerList/a(NetworkManager, EntityPlayer)/call getType", """
                entityplayer.getBukkitEntity().sendSupportedChannels(); // CraftBukkit
        """);
        source.insert("before PlayerList/a(NetworkManager, EntityPlayer)/call f", """
                playerconnection.sendPacket(new PacketPlayOutEntityStatus(entityplayer, (byte) (worldserver.getGameRules().getBoolean("reducedDebugInfo") ? 22 : 23))); // Paper - fix this rule not being initialized on the client
        """);
        source.replace("before PlayerList/a(NetworkManager, EntityPlayer)/call sendMessage", "after PlayerList/a(NetworkManager, EntityPlayer)/call onPlayerJoin", """
                chatmessage.a(EnumChatFormat.YELLOW);
                this.onPlayerJoin(entityplayer, CraftChatMessage.fromComponent(chatmessage, EnumChatFormat.WHITE)); // Paper
                // CraftBukkit end
                worldserver = server.getWorldServer(entityplayer.dimension);  // CraftBukkit - Update in case join event changed it
        """);
        source.replace("PlayerList/a(NetworkManager, EntityPlayer)/entity", """
                    Entity entity = ChunkRegionLoader.spawnEntity(nbttagcompound1.getCompound("Entity"), worldserver, true, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.MOUNT); // Paper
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
                PlayerList.f.info("{}[{}] logged in with entity id {} at ([{}]{}, {}, {})", entityplayer.getDisplayName().getString(), s1, entityplayer.getId(), entityplayer.world.worldData.getName(), entityplayer.locX, entityplayer.locY, entityplayer.locZ);
        """);
        source.insert("head PlayerList/setPlayerFileData(WorldServer)", """
                if (playerFileData != null) return; // CraftBukkit
        """);
        source.replace("head PlayerList/setPlayerFileData(WorldServer)/anonymous/a(WorldBorder, double)", "tail PlayerList/setPlayerFileData(WorldServer)/anonymous/a(WorldBorder, double)", """
                        PlayerList.this.sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_SIZE), worldborder.world);
        """);
        source.replace("head PlayerList/setPlayerFileData(WorldServer)/anonymous/a(WorldBorder, double, double, long)", "tail PlayerList/setPlayerFileData(WorldServer)/anonymous/a(WorldBorder, double, double, long)", """
                        PlayerList.this.sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.LERP_SIZE), worldborder.world);
        """);
        source.replace("head PlayerList/setPlayerFileData(WorldServer)/anonymous/a(WorldBorder, double, double)", "tail PlayerList/setPlayerFileData(WorldServer)/anonymous/a(WorldBorder, double, double)", """
                        PlayerList.this.sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_CENTER), worldborder.world);
        """);
        source.replace("head PlayerList/setPlayerFileData(WorldServer)/anonymous/a(WorldBorder, int)", "tail PlayerList/setPlayerFileData(WorldServer)/anonymous/a(WorldBorder, int)", """
                        PlayerList.this.sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_WARNING_TIME), worldborder.world);
        """);
        source.replace("head PlayerList/setPlayerFileData(WorldServer)/anonymous/b(WorldBorder, int)", "tail PlayerList/setPlayerFileData(WorldServer)/anonymous/b(WorldBorder, int)", """
                        PlayerList.this.sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_WARNING_BLOCKS), worldborder.world);
        """);
        source.insert("head PlayerList/savePlayerFile(EntityPlayer)", """
                if (!entityplayer.getBukkitEntity().isPersistent()) return; // CraftBukkit
                entityplayer.lastSave = MinecraftServer.currentTick; // Paper
        """);
        source.replace("after PlayerList/savePlayerFile(EntityPlayer)/call save", "after PlayerList/savePlayerFile(EntityPlayer)/serverstatisticmanager", """
                ServerStatisticManager serverstatisticmanager = (ServerStatisticManager) entityplayer.getStatisticManager(); // CraftBukkit
        """);
        source.replace("PlayerList/savePlayerFile(EntityPlayer)/advancementdataplayer", """
                AdvancementDataPlayer advancementdataplayer = (AdvancementDataPlayer) entityplayer.getAdvancementData(); // CraftBukkit
        """);
        source.replace("before PlayerList/onPlayerJoin(EntityPlayer)", "head PlayerList/onPlayerJoin(EntityPlayer)", """
            public void onPlayerJoin(EntityPlayer entityplayer, String joinMessage) { // CraftBukkit added param
        """);
        source.insert("after PlayerList/onPlayerJoin(EntityPlayer)/call add", """
                this.playersByName.put(entityplayer.getName().toLowerCase(java.util.Locale.ROOT), entityplayer); // Spigot
        """);
        source.replace("after PlayerList/onPlayerJoin(EntityPlayer)/call put", "after PlayerList/onPlayerJoin(EntityPlayer)/call sendAll", """
                // this.sendAll(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER, new EntityPlayer[] { entityplayer})); // CraftBukkit - replaced with loop below
        """);
        source.replace("before PlayerList/onPlayerJoin(EntityPlayer)/i", "after PlayerList/onPlayerJoin(EntityPlayer)/call get", """
                // CraftBukkit start
                PlayerJoinEvent playerJoinEvent = new PlayerJoinEvent(cserver.getPlayer(entityplayer), joinMessage);
                cserver.getPluginManager().callEvent(playerJoinEvent);

                if (!entityplayer.playerConnection.networkManager.isConnected()) {
                    return;
        """);
        source.replace("before PlayerList/onPlayerJoin(EntityPlayer)/call addEntity", "tail PlayerList/onPlayerJoin(EntityPlayer)", """
                joinMessage = playerJoinEvent.getJoinMessage();

                if (joinMessage != null && joinMessage.length() > 0) {
                    for (IChatBaseComponent line : org.bukkit.craftbukkit.util.CraftChatMessage.fromString(joinMessage)) {
                        server.getPlayerList().sendAll(new PacketPlayOutChat(line));
                    }
                }

                ChunkIOExecutor.adjustPoolSize(getPlayerCount());
                // CraftBukkit end

                // CraftBukkit start - sendAll above replaced with this loop
                PacketPlayOutPlayerInfo packet = new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER, entityplayer);

                for (int i = 0; i < this.players.size(); ++i) {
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
                // CraftBukkit end

                entityplayer.playerConnection.sendPacket(new PacketPlayOutEntityMetadata(entityplayer.getId(), entityplayer.datawatcher, true)); // CraftBukkit - BungeeCord#2321, send complete data to self on spawn

                // CraftBukkit start - Only add if the player wasn't moved in the event
                if (entityplayer.world == worldserver && !worldserver.players.contains(entityplayer)) {
                    worldserver.addEntity(entityplayer);
                    this.a(entityplayer, (WorldServer) null);
                    this.server.getBossBattleCustomData().a(entityplayer);
                }
                // CraftBukkit end
        """);
        source.replace("before PlayerList/disconnect(EntityPlayer)", "head PlayerList/disconnect(EntityPlayer)", """
            public String disconnect(EntityPlayer entityplayer) { // CraftBukkit - return string
        """);
        source.insert("before PlayerList/disconnect(EntityPlayer)/call savePlayerFile", """

                // CraftBukkit start - Quitting must be before we do final save of data, in case plugins need to modify it
                org.bukkit.craftbukkit.event.CraftEventFactory.handleInventoryCloseEvent(entityplayer, org.bukkit.event.inventory.InventoryCloseEvent.Reason.DISCONNECT); // Paper

                PlayerQuitEvent playerQuitEvent = new PlayerQuitEvent(cserver.getPlayer(entityplayer), "\\u00A7e" + entityplayer.getName() + " left the game");
                cserver.getPluginManager().callEvent(playerQuitEvent);
                entityplayer.getBukkitEntity().disconnect(playerQuitEvent.getQuitMessage());

                entityplayer.playerTick();// SPIGOT-924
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
        """);
        source.replace("before PlayerList/disconnect(EntityPlayer)/new_array", "tail PlayerList/disconnect(EntityPlayer)", """
                // CraftBukkit start
                //  this.sendAll(new PacketPlayOutPlayerInfo(EnumPlayerInfoAction.REMOVE_PLAYER, new EntityPlayer[] { entityplayer}));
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

                ChunkIOExecutor.adjustPoolSize(this.getPlayerCount()); // CraftBukkit

                return playerQuitEvent.getQuitMessage(); // CraftBukkit
        """);
        source.replace("before PlayerList/attemptLogin(SocketAddress, GameProfile)", "after PlayerList/attemptLogin(SocketAddress, GameProfile)/modifiers", """
            // CraftBukkit start - Whole method, SocketAddress to LoginListener, added hostname to signature, return EntityPlayer
            public EntityPlayer attemptLogin(LoginListener loginlistener, GameProfile gameprofile, String hostname) {
        """);
        source.replace("before PlayerList/attemptLogin(SocketAddress, GameProfile)/if [1/5]", "before PlayerList/attemptLogin(SocketAddress, GameProfile)/type_cast", """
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

                Iterator iterator = list.iterator();

                while (iterator.hasNext()) {
                    entityplayer = (EntityPlayer) iterator.next();
                    savePlayerFile(entityplayer); // CraftBukkit - Force the player's inventory to be saved
                    entityplayer.playerConnection.disconnect(new ChatMessage("multiplayer.disconnect.duplicate_login", new Object[0]));
                }

                // Instead of kicking then returning, we need to store the kick reason
                // in the event, check with plugins to see if it's ok, and THEN kick
                // depending on the outcome.
                SocketAddress socketaddress = loginlistener.networkManager.getSocketAddress();

                EntityPlayer entity = new EntityPlayer(this.server, this.server.getWorldServer(DimensionManager.OVERWORLD), gameprofile, new PlayerInteractManager(this.server.getWorldServer(DimensionManager.OVERWORLD)));
                Player player = entity.getBukkitEntity();
                PlayerLoginEvent event = new PlayerLoginEvent(player, hostname, ((java.net.InetSocketAddress) socketaddress).getAddress(), ((java.net.InetSocketAddress) loginlistener.networkManager.getRawAddress()).getAddress());

                if (getProfileBans().isBanned(gameprofile) && !getProfileBans().get(gameprofile).hasExpired()) {
        """);
        source.replace("before PlayerList/attemptLogin(SocketAddress, GameProfile)/return [1/4]", "before PlayerList/attemptLogin(SocketAddress, GameProfile)/ipbanentry", """
                    // return chatmessage;
                    if (!gameprofilebanentry.hasExpired()) event.disallow(PlayerLoginEvent.Result.KICK_BANNED, CraftChatMessage.fromComponent(chatmessage)); // Spigot
                } else if (!this.isWhitelisted(gameprofile, event)) { // Paper
                    chatmessage = new ChatMessage("multiplayer.disconnect.not_whitelisted", new Object[0]);
                    //event.disallow(PlayerLoginEvent.Result.KICK_WHITELIST, org.spigotmc.SpigotConfig.whitelistMessage); // Spigot // Paper - moved to isWhitelisted
                } else if (getIPBans().isBanned(socketaddress) && !getIPBans().get(socketaddress).hasExpired()) {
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
        source.replace("after PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/call untrackPlayer", "after PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/call untrackEntity", """
                // entityplayer.getWorldServer().getTracker().untrackEntity(entityplayer); // CraftBukkit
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
        source.replace("before PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/call a [2/3]", "before PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/blockposition1", """
                // this.a(entityplayer1, entityplayer, worldserver); // CraftBukkit - removed
        """);
        source.replace("before PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/if [2/3]", "after PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/new PacketPlayOutGameStateChange", """
                // Paper start
                boolean isBedSpawn = false;
                boolean isRespawn = false;
                // Paper end

                // CraftBukkit start - fire PlayerRespawnEvent
                if (location == null) {
                    //boolean isBedSpawn = false; Paper - moved up
                    CraftWorld cworld = (CraftWorld) this.server.server.getWorld(entityplayer.spawnWorld);
                    if (cworld != null && blockposition != null) {
                        blockposition1 = EntityHuman.getBed(cworld.getHandle(), blockposition, flag1);
                        if (blockposition1 != null) {
                            isBedSpawn = true;
                            location = new Location(cworld, (double) ((float) blockposition1.getX() + 0.5F), (double) ((float) blockposition1.getY() + 0.1F), (double) ((float) blockposition1.getZ() + 0.5F));
                        } else {
                            entityplayer1.setRespawnPosition(null, true);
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
                    entityplayer.reset();
                    isRespawn = true; // Paper
                } else {
                    location.setWorld(server.getWorldServer(dimensionmanager).getWorld());
        """);
        source.insert("after PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/if [2/3]", """
                WorldServer worldserver = ((CraftWorld) location.getWorld()).getHandle();
                entityplayer1.forceSetPositionRotation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
                // CraftBukkit end
        """);
        source.replace("PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/less_than", """
                while (avoidSuffocation && !worldserver.getCubes(entityplayer1, entityplayer1.getBoundingBox()) && entityplayer1.locY < 256.0D) {
        """);
        source.insert("after PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/block [8/8]", """
                // CraftBukkit start
                // Force the client to refresh their chunk cache
                if (fromWorld.getEnvironment() == worldserver.getWorld().getEnvironment()) {
                    entityplayer1.playerConnection.sendPacket(new PacketPlayOutRespawn(worldserver.worldProvider.getDimensionManager().getDimensionID() >= 0 ? DimensionManager.NETHER : DimensionManager.OVERWORLD, worldserver.getDifficulty(), worldserver.getWorldData().getType(), entityplayer.playerInteractManager.getGameMode()));
                }
        """);
        source.replace("PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/call getType", """
                entityplayer1.playerConnection.sendPacket(new PacketPlayOutRespawn(worldserver.worldProvider.getDimensionManager(), worldserver.getDifficulty(), worldserver.getWorldData().getType(), entityplayer1.playerInteractManager.getGameMode()));
                entityplayer1.spawnIn(worldserver);
                entityplayer1.dead = false;
                entityplayer1.playerConnection.teleport(new Location(worldserver.getWorld(), entityplayer1.locX, entityplayer1.locY, entityplayer1.locZ, entityplayer1.yaw, entityplayer1.pitch));
                entityplayer1.setSneaking(false);
        """);
        source.replace("after PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/call getSpawn", "before PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/new PacketPlayOutSpawnPosition", """
                // entityplayer1.playerConnection.a(entityplayer1.locX, entityplayer1.locY, entityplayer1.locZ, entityplayer1.yaw, entityplayer1.pitch);
        """);
        source.replace("after PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/call f", "before PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)/call setHealth", """
                if (!entityplayer.playerConnection.isDisconnected()) {
                    worldserver.getPlayerChunkMap().addPlayer(entityplayer1);
                    worldserver.addEntity(entityplayer1);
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

                // Fire advancement trigger
                CriterionTriggers.v.a(entityplayer, ((CraftWorld) fromWorld).getHandle().worldProvider.getDimensionManager(), worldserver.worldProvider.getDimensionManager());
                if (((CraftWorld) fromWorld).getHandle().worldProvider.getDimensionManager() == DimensionManager.NETHER && worldserver.worldProvider.getDimensionManager() == DimensionManager.OVERWORLD && entityplayer.M() != null) {
                    CriterionTriggers.C.a(entityplayer, entityplayer.M());
                }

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
        source.insert("tail PlayerList/moveToWorld(EntityPlayer, DimensionManager, boolean)", """
            }

            // CraftBukkit start - Replaced the standard handling of portals with a more customised method.
            public void changeDimension(EntityPlayer entityplayer, DimensionManager dimensionManager, TeleportCause cause) {
                WorldServer exitWorld = null;
                if (entityplayer.dimension.getDimensionID() < CraftWorld.CUSTOM_DIMENSION_OFFSET) { // plugins must specify exit from custom Bukkit worlds
                    exitWorld = server.getWorldServer(dimensionManager);
                }

                Location enter = entityplayer.getBukkitEntity().getLocation();
                Location exit = null;
                boolean useTravelAgent = false; // don't use agent for custom worlds or return from THE_END
                if (exitWorld != null) {
                    if ((cause == TeleportCause.END_PORTAL) && (dimensionManager == DimensionManager.OVERWORLD)) {
                        // THE_END -> NORMAL; use bed if available, otherwise default spawn
                        exit = ((org.bukkit.craftbukkit.entity.CraftPlayer) entityplayer.getBukkitEntity()).getBedSpawnLocation();
                        if (exit == null || ((CraftWorld) exit.getWorld()).getHandle().dimension != DimensionManager.OVERWORLD) {
                            BlockPosition randomSpawn = entityplayer.getSpawnPoint(exitWorld);
                            exit = new Location(exitWorld.getWorld(), randomSpawn.getX(), randomSpawn.getY(), randomSpawn.getZ());
                        } else {
                            exit = exit.add(0.5F, 0.1F, 0.5F); // SPIGOT-3879
                        }
                    } else {
                        // NORMAL <-> NETHER or NORMAL -> THE_END
                        exit = this.calculateTarget(enter, exitWorld);
                        useTravelAgent = true;
                    }
                }

                TravelAgent agent = exit != null ? (TravelAgent) ((CraftWorld) exit.getWorld()).getHandle().getTravelAgent() : org.bukkit.craftbukkit.CraftTravelAgent.DEFAULT; // return arbitrary TA to compensate for implementation dependent plugins
                PlayerPortalEvent event = new PlayerPortalEvent(entityplayer.getBukkitEntity(), enter, exit, agent, cause);
                event.useTravelAgent(useTravelAgent);
                Bukkit.getServer().getPluginManager().callEvent(event);
                if (event.isCancelled() || event.getTo() == null) {
                    return;
                }

                exit = event.useTravelAgent() ? event.getPortalTravelAgent().findOrCreate(event.getTo()) : event.getTo();
                if (exit == null) {
                    return;
                }
                exitWorld = ((CraftWorld) exit.getWorld()).getHandle();

                org.bukkit.event.player.PlayerTeleportEvent tpEvent = new org.bukkit.event.player.PlayerTeleportEvent(entityplayer.getBukkitEntity(), enter, exit, cause);
                Bukkit.getServer().getPluginManager().callEvent(tpEvent);
                if (tpEvent.isCancelled() || tpEvent.getTo() == null) {
                    return;
                }

                Vector velocity = entityplayer.getBukkitEntity().getVelocity();
                exitWorld.getTravelAgent().adjustExit(entityplayer, exit, velocity);

                entityplayer.worldChangeInvuln = true; // CraftBukkit - Set teleport invulnerability only if player changing worlds
                this.moveToWorld(entityplayer, exitWorld.dimension, true, exit, false); // Vanilla doesn't check for suffocation when handling portals, so neither should we
                if (entityplayer.motX != velocity.getX() || entityplayer.motY != velocity.getY() || entityplayer.motZ != velocity.getZ()) {
                    entityplayer.getBukkitEntity().setVelocity(velocity);
                }
        """);
        source.insert("head PlayerList/changeWorld(Entity, DimensionManager, WorldServer, WorldServer)", """
                // CraftBukkit start - Split into modular functions
                Location exit = calculateTarget(entity.getBukkitEntity().getLocation(), worldserver1);
                repositionEntity(entity, exit, true);
            }

            // Copy of original changeWorld(Entity, int, WorldServer, WorldServer) method with only location calculation logic
            public Location calculateTarget(Location enter, World target) {
                WorldServer worldserver = ((CraftWorld) enter.getWorld()).getHandle();
                WorldServer worldserver1 = ((CraftWorld) target.getWorld()).getHandle();
                DimensionManager dimensionmanager = worldserver.dimension;

                double y = enter.getY();
                float yaw = enter.getYaw();
                float pitch = enter.getPitch();
                double d0 = enter.getX();
                double d1 = enter.getZ();
                double d2 = 8.0D;
                /*
        """);
        source.insert("after PlayerList/changeWorld(Entity, DimensionManager, WorldServer, WorldServer)/f", """
                */
        """);
        source.insert("before PlayerList/changeWorld(Entity, DimensionManager, WorldServer, WorldServer)/access NETHER", """
                if (worldserver1.dimension == DimensionManager.NETHER) {
                    d0 = MathHelper.a(d0 / 8.0D, worldserver1.getWorldBorder().b() + 16.0D, worldserver1.getWorldBorder().d() - 16.0D);
                    d1 = MathHelper.a(d1 / 8.0D, worldserver1.getWorldBorder().c() + 16.0D, worldserver1.getWorldBorder().e() - 16.0D);
                    /*
                    entity.setPositionRotation(d0, entity.locY, d1, entity.yaw, entity.pitch);
                    if (entity.isAlive()) {
                        worldserver.entityJoinedWorld(entity, false);
                    }
                    */
                } else if (worldserver1.dimension == DimensionManager.OVERWORLD) {
                    d0 = MathHelper.a(d0 * 8.0D, worldserver1.getWorldBorder().b() + 16.0D, worldserver1.getWorldBorder().d() - 16.0D);
                    d1 = MathHelper.a(d1 * 8.0D, worldserver1.getWorldBorder().c() + 16.0D, worldserver1.getWorldBorder().e() - 16.0D);
                    /*
                    entity.setPositionRotation(d0, entity.locY, d1, entity.yaw, entity.pitch);
                    if (entity.isAlive()) {
                        worldserver.entityJoinedWorld(entity, false);
                    }
                    */
                } else {
                    BlockPosition blockposition;

                    if (dimensionmanager == DimensionManager.THE_END) {
                        // use default NORMAL world spawn instead of target
                        worldserver1 = this.server.getWorldServer(DimensionManager.OVERWORLD);
                        blockposition = worldserver1.getSpawn();
                    } else {
                        blockposition = worldserver1.getDimensionSpawn();
                    }

                    d0 = (double) blockposition.getX();
                    y = (double) blockposition.getY();
                    d1 = (double) blockposition.getZ();
                    /*
                    entity.setPositionRotation(d0, entity.locY, d1, 90.0F, 0.0F);
                    if (entity.isAlive()) {
                        worldserver.entityJoinedWorld(entity, false);
                    }
                    */
                }

                worldserver.methodProfiler.exit();
                if (dimensionmanager != DimensionManager.THE_END) {
                    worldserver.methodProfiler.enter("placing");
                    d0 = (double) MathHelper.clamp((int) d0, -29999872, 29999872);
                    d1 = (double) MathHelper.clamp((int) d1, -29999872, 29999872);
                    /*
                    if (entity.isAlive()) {
                        entity.setPositionRotation(d0, entity.locY, d1, entity.yaw, entity.pitch);
                        worldserver1.getTravelAgent().a(entity, f);
                        worldserver1.addEntity(entity);
                        worldserver1.entityJoinedWorld(entity, false);
                    }
                    */

                    worldserver.methodProfiler.exit();
                }

                // entity.spawnIn(worldserver1);
                return new Location(worldserver1.getWorld(), d0, y, d1, yaw, pitch);
            }

            // copy of original a(Entity, int, WorldServer, WorldServer) method with only entity repositioning logic
            public void repositionEntity(Entity entity, Location exit, boolean portal) {
                WorldServer worldserver = (WorldServer) entity.world;
                WorldServer worldserver1 = ((CraftWorld) exit.getWorld()).getHandle();
                DimensionManager dimensionmanager = worldserver.dimension;

                /*
                double d0 = entity.locX;
                double d1 = entity.locZ;
                double d2 = 8.0D;
                float f = entity.yaw;
                */

                worldserver.methodProfiler.enter("moving");
                entity.setPositionRotation(exit.getX(), exit.getY(), exit.getZ(), exit.getYaw(), exit.getPitch());
                if (entity.isAlive()) {
                    worldserver.entityJoinedWorld(entity, false);
                }
                /*
        """);
        source.insert("before PlayerList/changeWorld(Entity, DimensionManager, WorldServer, WorldServer)/call getSpawn", """
                        // use default NORMAL world spawn instead of target
                        worldserver1 = this.server.worlds.get(0);
        """);
        source.insert("after PlayerList/changeWorld(Entity, DimensionManager, WorldServer, WorldServer)/if [1/8]", """
                */
        """);
        source.insert("after PlayerList/changeWorld(Entity, DimensionManager, WorldServer, WorldServer)/call enter [2/2]", """
                    /*
        """);
        source.insert("before PlayerList/changeWorld(Entity, DimensionManager, WorldServer, WorldServer)/if [8/8]", """
                    */
        """);
        source.replace("head PlayerList/changeWorld(Entity, DimensionManager, WorldServer, WorldServer)/block [11/11]", "after PlayerList/changeWorld(Entity, DimensionManager, WorldServer, WorldServer)/call addEntity", """
                        // entity.setPositionRotation(d0, entity.locY, d1, entity.yaw, entity.pitch);
                        // worldserver1.getTravelAgent().a(entity, f);
                        if (portal) {
                            Vector velocity = entity.getBukkitEntity().getVelocity();
                            worldserver1.getTravelAgent().adjustExit(entity, exit, velocity);
                            entity.setPositionRotation(exit.getX(), exit.getY(), exit.getZ(), exit.getYaw(), exit.getPitch());
                            if (entity.motX != velocity.getX() || entity.motY != velocity.getY() || entity.motZ != velocity.getZ()) {
                                entity.getBukkitEntity().setVelocity(velocity);
                            }
                        }
                        // worldserver1.addEntity(entity);
        """);
        source.insert("tail PlayerList/changeWorld(Entity, DimensionManager, WorldServer, WorldServer)", """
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
                for (int i = 0; i < world.players.size(); ++i) {
                    ((EntityPlayer) world.players.get(i)).playerConnection.sendPacket(packet);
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
                sendPacketNearby(entityhuman, d0, d1, d2, d3, world.dimension, world, packet);
            }

            public void sendPacketNearby(@Nullable EntityHuman entityhuman, double d0, double d1, double d2, double d3, DimensionManager dimensionmanager, @Nullable WorldServer world, Packet<?> packet) {
                if (world == null && entityhuman != null && entityhuman.world instanceof WorldServer) {
                    world = (WorldServer) entityhuman.world;
                }

                List<? extends EntityHuman> players1 = world == null ? players : world.players;
                for (int j = 0; j < players1.size(); ++j) {
                    EntityHuman entity = players1.get(j);
                    if (!(entity instanceof EntityPlayer)) continue;
                    EntityPlayer entityplayer = (EntityPlayer) entity;
                    // Paper end

                    // CraftBukkit start - Test if player receiving packet can see the source of the packet
                    if (entityhuman != null && entityhuman instanceof EntityPlayer && !entityplayer.getBukkitEntity().canSee(((EntityPlayer) entityhuman).getBukkitEntity())) {
                       continue;
                    }
                    // CraftBukkit end

                    if (entityplayer != entityhuman && (world != null || entityplayer.dimension == dimensionmanager)) { // Paper
        """);
        source.insert("before PlayerList/savePlayers()", """
            // Paper start
        """);
        source.insert("head PlayerList/savePlayers()", """
                savePlayers(null);
            }

            public void savePlayers(Integer interval) {
                MCUtil.ensureMain("Save Players", () -> { // Paper - ensure main
                long now = MinecraftServer.currentTick;
                MinecraftTimings.savePlayers.startTiming(); // Paper
                int numSaved = 0; // Paper
        """);
        source.replace("after PlayerList/savePlayers()/i", "after PlayerList/savePlayers()/call get", """
                    EntityPlayer entityplayer = this.players.get(i);
                    if (interval == null || now - entityplayer.lastSave >= interval) {
                        this.savePlayerFile(entityplayer);
                        if (interval != null && ++numSaved <= com.destroystokyo.paper.PaperConfig.maxPlayerAutoSavePerTick) { break; } // Paper
                    }
        """);
        source.replace("after PlayerList/savePlayers()/for_loop", "tail PlayerList/savePlayers()", """
                MinecraftTimings.savePlayers.stopTiming(); // Paper
                return null; }); // Paper - ensure main
        """);
        source.insert("after PlayerList/savePlayers()", """
            // Paper end
        """);
        source.replace("head PlayerList/b(EntityPlayer, WorldServer)", "after PlayerList/b(EntityPlayer, WorldServer)/worldborder", """
                WorldBorder worldborder = entityplayer.world.getWorldBorder(); // CraftBukkit
        """);
        source.replace("after PlayerList/b(EntityPlayer, WorldServer)/parenthesized", "after PlayerList/b(EntityPlayer, WorldServer)/call g", """
                    // CraftBukkit start - handle player weather
                    // entityplayer.playerConnection.sendPacket(new PacketPlayOutGameStateChange(1, 0.0F));
                    // entityplayer.playerConnection.sendPacket(new PacketPlayOutGameStateChange(7, worldserver.i(1.0F)));
                    // entityplayer.playerConnection.sendPacket(new PacketPlayOutGameStateChange(8, worldserver.g(1.0F)));
                    entityplayer.setPlayerWeather(org.bukkit.WeatherType.DOWNFALL, false);
                    entityplayer.updateWeather(-worldserver.o, worldserver.o, -worldserver.q, worldserver.q);
                    // CraftBukkit end
        """);
        source.replace("after PlayerList/updateClient(EntityPlayer)/call updateInventory", "before PlayerList/updateClient(EntityPlayer)/call sendPacket", """
                // entityplayer.triggerHealthUpdate();
                entityplayer.getBukkitEntity().updateScaledHealth(); // CraftBukkit - Update scaled health on respawn and worldchange
        """);
        source.insert("tail PlayerList/updateClient(EntityPlayer)", """
                // CraftBukkit start - from GameRules
                int i = entityplayer.world.getGameRules().get("reducedDebugInfo").b() ? 22 : 23;
                entityplayer.playerConnection.sendPacket(new PacketPlayOutEntityStatus(entityplayer, (byte) i));
                // CraftBukkit end
        """);
        source.replace("head PlayerList/getHasWhitelist()", "tail PlayerList/getHasWhitelist()", """
                return this.whitelist.isEnabled(); // Paper
        """);
        source.replace("head PlayerList/setHasWhitelist(boolean)", "tail PlayerList/setHasWhitelist(boolean)", """
                new com.destroystokyo.paper.event.server.WhitelistToggleEvent(flag).callEvent();
                this.whitelist.setEnabled(flag); // Paper
        """);
        source.insert("before PlayerList/u()", """
            // Paper start - Extract method to allow for restarting flag
        """);
        source.replace("head PlayerList/u()", "after PlayerList/u()/call get", """
                u(false);
            }

            public void u(boolean isRestarting) {
                // CraftBukkit start - disconnect safely
                for (EntityPlayer player : this.players) {
                    player.playerConnection.disconnect(!isRestarting ? this.server.server.getShutdownMessage() : org.spigotmc.SpigotConfig.restartMessage); // CraftBukkit - add custom shutdown message // Paper - add isRestarting flag
        """);
        source.insert("after PlayerList/u()/for_loop", """
                // CraftBukkit end
                // Paper start - Remove collideRule team if it exists
                if (this.collideRuleTeamName != null) {
                    final Scoreboard scoreboard = this.getServer().getWorldServer(DimensionManager.OVERWORLD).getScoreboard();
                    final ScoreboardTeam team = scoreboard.getTeam(this.collideRuleTeamName);
                    if (team != null) scoreboard.removeTeam(team);
                }
                // Paper end
            }
            // Paper end
        """);
        source.insert("tail PlayerList/u()", """
            // CraftBukkit start
            public void sendMessage(IChatBaseComponent[] iChatBaseComponents) {
                for (IChatBaseComponent component : iChatBaseComponents) {
                    sendMessage(component, true);
                }
        """);
        source.insert("after PlayerList/u()", """
            // CraftBukkit end
        """);
        source.replace("before PlayerList/sendMessage(IChatBaseComponent, boolean)/call sendAll", "tail PlayerList/sendMessage(IChatBaseComponent, boolean)", """
                // CraftBukkit start - we run this through our processor first so we can get web links etc
                this.sendAll(new PacketPlayOutChat(CraftChatMessage.fixComponent(ichatbasecomponent), chatmessagetype));
                // CraftBukkit end
        """);
        source.replace("before PlayerList/getStatisticManager(EntityHuman)", "head PlayerList/getStatisticManager(EntityHuman)", """
            public ServerStatisticManager getStatisticManager(EntityPlayer entityhuman) {
        """);
        source.replace("after PlayerList/getStatisticManager(EntityHuman)/uuid", "after PlayerList/getStatisticManager(EntityHuman)/call get", """
                ServerStatisticManager serverstatisticmanager = uuid == null ? null : (ServerStatisticManager) entityhuman.getStatisticManager();
                // CraftBukkit end
        """);
        source.replace("PlayerList/getStatisticManager(EntityHuman)/call put", """
                    // this.o.put(uuid, serverstatisticmanager); // CraftBukkit
        """);
        source.replace("after PlayerList/h(EntityPlayer)/uuid", "after PlayerList/h(EntityPlayer)/call get", """
                AdvancementDataPlayer advancementdataplayer = (AdvancementDataPlayer) entityplayer.getAdvancementData(); // CraftBukkit
        """);
        source.replace("PlayerList/h(EntityPlayer)/call put", """
                    // this.p.put(uuid, advancementdataplayer); // CraftBukkit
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
