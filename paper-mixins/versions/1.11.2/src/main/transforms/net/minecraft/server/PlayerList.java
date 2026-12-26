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
        source.insert("before PlayerList/<init>(MinecraftServer)", """
            // CraftBukkit start
            private CraftServer cserver;
            private final Map<String,EntityPlayer> playersByName = new org.spigotmc.CaseInsensitiveMap<EntityPlayer>();
            @Nullable String collideRuleTeamName; // Paper - Team name used for collideRule

        """);
        source.insert("head PlayerList/<init>(MinecraftServer)", """
                this.cserver = minecraftserver.server = new CraftServer(minecraftserver, this);
                minecraftserver.console = org.bukkit.craftbukkit.command.ColouredConsoleSender.getInstance();
                minecraftserver.reader.addCompleter(new org.bukkit.craftbukkit.command.ConsoleCommandCompleter(minecraftserver.server));
                // CraftBukkit end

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
                // PlayerList.f.info("{}[{}] logged in with entity id {} at ({}, {}, {})", new Object[] { entityplayer.getName(), s1, Integer.valueOf(entityplayer.getId()), Double.valueOf(entityplayer.locX), Double.valueOf(entityplayer.locY), Double.valueOf(entityplayer.locZ)});
        """);
        source.insert("after PlayerList/a(NetworkManager, EntityPlayer)/call getType", """
                entityplayer.getBukkitEntity().sendSupportedChannels(); // CraftBukkit
        """);
        source.insert("before PlayerList/a(NetworkManager, EntityPlayer)/call f", """
                playerconnection.sendPacket(new PacketPlayOutEntityStatus(entityplayer, (byte) (worldserver.getGameRules().getBoolean("reducedDebugInfo") ? 22 : 23))); // Paper - fix this rule not being initialized on the client
        """);
        source.replace("after PlayerList/a(NetworkManager, EntityPlayer)/call aD", "after PlayerList/a(NetworkManager, EntityPlayer)/chatmessage", """
                // CraftBukkit start - login message is handled in the event
                // ChatMessage chatmessage;
        """);
        source.insert("before PlayerList/a(NetworkManager, EntityPlayer)/call equalsIgnoreCase", """
                String joinMessage;
        """);
        source.replace("after PlayerList/a(NetworkManager, EntityPlayer)/call equalsIgnoreCase", "tail PlayerList/a(NetworkManager, EntityPlayer)/block [3/14]", """
                    // chatmessage = new ChatMessage("multiplayer.player.joined", new Object[] { entityplayer.getScoreboardDisplayName()});
                    joinMessage = "\\u00A7e" + LocaleI18n.a("multiplayer.player.joined", entityplayer.getName());
        """);
        source.replace("head PlayerList/a(NetworkManager, EntityPlayer)/block [4/14]", "tail PlayerList/a(NetworkManager, EntityPlayer)/block [4/14]", """
                    // chatmessage = new ChatMessage("multiplayer.player.joined.renamed", new Object[] { entityplayer.getScoreboardDisplayName(), s});
                    joinMessage = "\\u00A7e" + LocaleI18n.a("multiplayer.player.joined.renamed", entityplayer.getName(), s);
        """);
        source.replace("before PlayerList/a(NetworkManager, EntityPlayer)/call setColor", "after PlayerList/a(NetworkManager, EntityPlayer)/call onPlayerJoin", """
                // chatmessage.getChatModifier().setColor(EnumChatFormat.YELLOW);
                // this.sendMessage(chatmessage);
                this.onPlayerJoin(entityplayer, joinMessage);
                // CraftBukkit end
                worldserver = server.getWorldServer(entityplayer.dimension);  // CraftBukkit - Update in case join event changed it
        """);
        source.insert("tail PlayerList/a(NetworkManager, EntityPlayer)", """
                // Paper start - Add to collideRule team if needed
                final Scoreboard scoreboard = this.getServer().getWorld().getScoreboard();
                if (this.collideRuleTeamName != null && scoreboard.getTeam(collideRuleTeamName) != null && entityplayer.getTeam() == null) {
                    scoreboard.addPlayerToTeam(entityplayer.getName(), collideRuleTeamName);
                }
                // Paper end
                // CraftBukkit - Moved from above, added world
                PlayerList.f.info(entityplayer.getName() + "[" + s1 + "] logged in with entity id " + entityplayer.getId() + " at ([" + entityplayer.world.worldData.getName() + "]" + entityplayer.locX + ", " + entityplayer.locY + ", " + entityplayer.locZ + ")");
        """);
        source.insert("head PlayerList/setPlayerFileData(WorldServer[])", """
                if (playerFileData != null) return; // CraftBukkit
        """);
        source.replace("head PlayerList/setPlayerFileData(WorldServer[])/anonymous/a(WorldBorder, double)", "tail PlayerList/setPlayerFileData(WorldServer[])/anonymous/a(WorldBorder, double)", """
                        PlayerList.this.sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_SIZE), worldborder.world);
        """);
        source.replace("head PlayerList/setPlayerFileData(WorldServer[])/anonymous/a(WorldBorder, double, double, long)", "tail PlayerList/setPlayerFileData(WorldServer[])/anonymous/a(WorldBorder, double, double, long)", """
                        PlayerList.this.sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.LERP_SIZE), worldborder.world);
        """);
        source.replace("head PlayerList/setPlayerFileData(WorldServer[])/anonymous/a(WorldBorder, double, double)", "tail PlayerList/setPlayerFileData(WorldServer[])/anonymous/a(WorldBorder, double, double)", """
                        PlayerList.this.sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_CENTER), worldborder.world);
        """);
        source.replace("head PlayerList/setPlayerFileData(WorldServer[])/anonymous/a(WorldBorder, int)", "tail PlayerList/setPlayerFileData(WorldServer[])/anonymous/a(WorldBorder, int)", """
                        PlayerList.this.sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_WARNING_TIME), worldborder.world);
        """);
        source.replace("head PlayerList/setPlayerFileData(WorldServer[])/anonymous/b(WorldBorder, int)", "tail PlayerList/setPlayerFileData(WorldServer[])/anonymous/b(WorldBorder, int)", """
                        PlayerList.this.sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_WARNING_BLOCKS), worldborder.world);
        """);
        source.replace("PlayerList/a(EntityPlayer)/call h", """
                NBTTagCompound nbttagcompound = this.server.worlds.get(0).getWorldData().h(); // CraftBukkit
        """);
        source.insert("head PlayerList/savePlayerFile(EntityPlayer)", """
                entityplayer.lastSave = MinecraftServer.currentTick; // Paper
        """);
        source.replace("before PlayerList/onPlayerJoin(EntityPlayer)", "head PlayerList/onPlayerJoin(EntityPlayer)", """
            public void onPlayerJoin(EntityPlayer entityplayer, String joinMessage) { // CraftBukkit added param
        """);
        source.insert("after PlayerList/onPlayerJoin(EntityPlayer)/call add", """
                this.playersByName.put(entityplayer.getName(), entityplayer); // Spigot
        """);
        source.replace("after PlayerList/onPlayerJoin(EntityPlayer)/call put", "after PlayerList/onPlayerJoin(EntityPlayer)/call sendAll", """
                // this.sendAll(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER, new EntityPlayer[] { entityplayer})); // CraftBukkit - replaced with loop below
        """);
        source.replace("before PlayerList/onPlayerJoin(EntityPlayer)/i", "after PlayerList/onPlayerJoin(EntityPlayer)/call get", """
                // CraftBukkit start
                PlayerJoinEvent playerJoinEvent = new PlayerJoinEvent(cserver.getPlayer(entityplayer), joinMessage);
                cserver.getPluginManager().callEvent(playerJoinEvent);

                joinMessage = playerJoinEvent.getJoinMessage();

                if (joinMessage != null && joinMessage.length() > 0) {
                    for (IChatBaseComponent line : org.bukkit.craftbukkit.util.CraftChatMessage.fromString(joinMessage)) {
                        server.getPlayerList().sendAll(new PacketPlayOutChat(line));
                    }
        """);
        source.replace("before PlayerList/onPlayerJoin(EntityPlayer)/call addEntity", "tail PlayerList/onPlayerJoin(EntityPlayer)", """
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

                // CraftBukkit start - Only add if the player wasn't moved in the event
                if (entityplayer.world == worldserver && !worldserver.players.contains(entityplayer)) {
                    worldserver.addEntity(entityplayer);
                    this.a(entityplayer, (WorldServer) null);
                }
                // CraftBukkit end
        """);
        source.replace("before PlayerList/disconnect(EntityPlayer)", "head PlayerList/disconnect(EntityPlayer)", """
            public String disconnect(EntityPlayer entityplayer) { // CraftBukkit - return string
        """);
        source.insert("before PlayerList/disconnect(EntityPlayer)/call savePlayerFile", """

                // CraftBukkit start - Quitting must be before we do final save of data, in case plugins need to modify it
                org.bukkit.craftbukkit.event.CraftEventFactory.handleInventoryCloseEvent(entityplayer);

                PlayerQuitEvent playerQuitEvent = new PlayerQuitEvent(cserver.getPlayer(entityplayer), "\\u00A7e" + entityplayer.getName() + " left the game");
                cserver.getPluginManager().callEvent(playerQuitEvent);
                entityplayer.getBukkitEntity().disconnect(playerQuitEvent.getQuitMessage());

                entityplayer.playerTick();// SPIGOT-924
                // CraftBukkit end

                // Paper start - Remove from collideRule team if needed
                if (this.collideRuleTeamName != null) {
                    final Scoreboard scoreBoard = this.server.getWorld().getScoreboard();
                    final ScoreboardTeam team = scoreBoard.getTeam(this.collideRuleTeamName);
                    if (entityplayer.getTeam() == team && team != null) {
                        scoreBoard.removePlayerFromTeam(entityplayer.getName(), team);
                    }
                }
                // Paper end

        """);
        source.insert("before PlayerList/disconnect(EntityPlayer)/uuid", """
                this.playersByName.remove(entityplayer.getName()); // Spigot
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
        source.replace("before PlayerList/attemptLogin(SocketAddress, GameProfile)", "head PlayerList/attemptLogin(SocketAddress, GameProfile)", """
            // CraftBukkit start - Whole method, SocketAddress to LoginListener, added hostname to signature, return EntityPlayer
            public EntityPlayer attemptLogin(LoginListener loginlistener, GameProfile gameprofile, String hostname) {
                // Moved from processLogin
                UUID uuid = EntityHuman.a(gameprofile);
                ArrayList arraylist = Lists.newArrayList();

                EntityPlayer entityplayer;

                for (int i = 0; i < this.players.size(); ++i) {
                    entityplayer = (EntityPlayer) this.players.get(i);
                    if (entityplayer.getUniqueID().equals(uuid)) {
                        arraylist.add(entityplayer);
                    }
                }

                Iterator iterator = arraylist.iterator();

                while (iterator.hasNext()) {
                    entityplayer = (EntityPlayer) iterator.next();
                    savePlayerFile(entityplayer); // CraftBukkit - Force the player's inventory to be saved
                    entityplayer.playerConnection.disconnect("You logged in from another location");
                }

                // Instead of kicking then returning, we need to store the kick reason
                // in the event, check with plugins to see if it's ok, and THEN kick
                // depending on the outcome.
                SocketAddress socketaddress = loginlistener.networkManager.getSocketAddress();

                EntityPlayer entity = new EntityPlayer(server, server.getWorldServer(0), gameprofile, new PlayerInteractManager(server.getWorldServer(0)));
                Player player = entity.getBukkitEntity();
                PlayerLoginEvent event = new PlayerLoginEvent(player, hostname, ((java.net.InetSocketAddress) socketaddress).getAddress(), ((java.net.InetSocketAddress) loginlistener.networkManager.getRawAddress()).getAddress());
        """);
        source.replace("before PlayerList/attemptLogin(SocketAddress, GameProfile)/if [1/5]", "before PlayerList/attemptLogin(SocketAddress, GameProfile)/type_cast", """
                if (getProfileBans().isBanned(gameprofile) && !getProfileBans().get(gameprofile).hasExpired()) {
        """);
        source.replace("before PlayerList/attemptLogin(SocketAddress, GameProfile)/return [1/4]", "before PlayerList/attemptLogin(SocketAddress, GameProfile)/call isWhitelisted", """
                    // return s;
                    if (!gameprofilebanentry.hasExpired()) event.disallow(PlayerLoginEvent.Result.KICK_BANNED, s); // Spigot
        """);
        source.replace("after PlayerList/attemptLogin(SocketAddress, GameProfile)/call isWhitelisted", "before PlayerList/attemptLogin(SocketAddress, GameProfile)/ipbanentry", """
                    // return "You are not white-listed on this server!";
                    event.disallow(PlayerLoginEvent.Result.KICK_WHITELIST, org.spigotmc.SpigotConfig.whitelistMessage); // Spigot
                } else if (getIPBans().isBanned(socketaddress) && !getIPBans().get(socketaddress).hasExpired()) {
        """);
        source.replace("before PlayerList/attemptLogin(SocketAddress, GameProfile)/return [3/4]", "tail PlayerList/attemptLogin(SocketAddress, GameProfile)/block [5/7]", """
                    // return s;
                    event.disallow(PlayerLoginEvent.Result.KICK_BANNED, s);
        """);
        source.replace("PlayerList/attemptLogin(SocketAddress, GameProfile)/call f", """
                    // return this.players.size() >= this.maxPlayers && !this.f(gameprofile) ? "The server is full!" : null;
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
        source.insert("before PlayerList/moveToWorld(EntityPlayer, int, boolean)", """
            // CraftBukkit start
        """);
        source.insert("head PlayerList/moveToWorld(EntityPlayer, int, boolean)", """
                return this.moveToWorld(entityplayer, i, flag, null, true);
            }

            public EntityPlayer moveToWorld(EntityPlayer entityplayer, int i, boolean flag, Location location, boolean avoidSuffocation) {
                entityplayer.stopRiding(); // CraftBukkit
        """);
        source.replace("after PlayerList/moveToWorld(EntityPlayer, int, boolean)/call untrackPlayer", "after PlayerList/moveToWorld(EntityPlayer, int, boolean)/call untrackEntity", """
                // entityplayer.x().getTracker().untrackEntity(entityplayer); // CraftBukkit
        """);
        source.insert("after PlayerList/moveToWorld(EntityPlayer, int, boolean)/call remove", """
                this.playersByName.remove(entityplayer.getName()); // Spigot
        """);
        source.insert("before PlayerList/moveToWorld(EntityPlayer, int, boolean)/use i", """
                /* CraftBukkit start
        """);
        source.insert("after PlayerList/moveToWorld(EntityPlayer, int, boolean)/entityplayer1", """
                // */
                EntityPlayer entityplayer1 = entityplayer;
                org.bukkit.World fromWorld = entityplayer.getBukkitEntity().getWorld();
                entityplayer.viewingCredits = false;
                // CraftBukkit end
        """);
        source.replace("PlayerList/moveToWorld(EntityPlayer, int, boolean)/worldserver", """
                // WorldServer worldserver = this.server.getWorldServer(entityplayer.dimension);  // CraftBukkit - handled later
        """);
        source.replace("before PlayerList/moveToWorld(EntityPlayer, int, boolean)/call a [3/4]", "before PlayerList/moveToWorld(EntityPlayer, int, boolean)/blockposition1", """
                // this.a(entityplayer1, entityplayer, worldserver); // CraftBukkit - removed
        """);
        source.replace("before PlayerList/moveToWorld(EntityPlayer, int, boolean)/if [2/3]", "after PlayerList/moveToWorld(EntityPlayer, int, boolean)/new PacketPlayOutGameStateChange", """
                // CraftBukkit start - fire PlayerRespawnEvent
                if (location == null) {
                    boolean isBedSpawn = false;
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
        source.insert("after PlayerList/moveToWorld(EntityPlayer, int, boolean)/if [3/3]", """

                    if (location == null) {
                        cworld = (CraftWorld) this.server.server.getWorlds().get(0);
                        blockposition = cworld.getHandle().getSpawn();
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
                } else {
                    location.setWorld(server.getWorldServer(i).getWorld());
        """);
        source.insert("after PlayerList/moveToWorld(EntityPlayer, int, boolean)/if [2/3]", """
                WorldServer worldserver = ((CraftWorld) location.getWorld()).getHandle();
                entityplayer1.forceSetPositionRotation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
                // CraftBukkit end
        """);
        source.replace("PlayerList/moveToWorld(EntityPlayer, int, boolean)/less_than", """
                while (avoidSuffocation && !worldserver.getCubes(entityplayer1, entityplayer1.getBoundingBox()).isEmpty() && entityplayer1.locY < 256.0D) {
        """);
        source.insert("after PlayerList/moveToWorld(EntityPlayer, int, boolean)/block [8/8]", """
                // CraftBukkit start
                byte actualDimension = (byte) (worldserver.getWorld().getEnvironment().getId());
                // Force the client to refresh their chunk cache
                if (fromWorld.getEnvironment() == worldserver.getWorld().getEnvironment()) {
                    entityplayer1.playerConnection.sendPacket(new PacketPlayOutRespawn((byte) (actualDimension >= 0 ? -1 : 0), worldserver.getDifficulty(), worldserver.getWorldData().getType(), entityplayer.playerInteractManager.getGameMode()));
                }
        """);
        source.replace("PlayerList/moveToWorld(EntityPlayer, int, boolean)/call getType", """
                entityplayer1.playerConnection.sendPacket(new PacketPlayOutRespawn(actualDimension, worldserver.getDifficulty(), worldserver.getWorldData().getType(), entityplayer1.playerInteractManager.getGameMode()));
                entityplayer1.spawnIn(worldserver);
                entityplayer1.dead = false;
                entityplayer1.playerConnection.teleport(new Location(worldserver.getWorld(), entityplayer1.locX, entityplayer1.locY, entityplayer1.locZ, entityplayer1.yaw, entityplayer1.pitch));
                entityplayer1.setSneaking(false);
        """);
        source.replace("after PlayerList/moveToWorld(EntityPlayer, int, boolean)/call getSpawn", "before PlayerList/moveToWorld(EntityPlayer, int, boolean)/new PacketPlayOutSpawnPosition", """
                // entityplayer1.playerConnection.a(entityplayer1.locX, entityplayer1.locY, entityplayer1.locZ, entityplayer1.yaw, entityplayer1.pitch);
        """);
        source.replace("after PlayerList/moveToWorld(EntityPlayer, int, boolean)/call f", "before PlayerList/moveToWorld(EntityPlayer, int, boolean)/call setHealth", """
                if (!entityplayer.playerConnection.isDisconnected()) {
                    worldserver.getPlayerChunkMap().addPlayer(entityplayer1);
                    worldserver.addEntity(entityplayer1);
                    this.players.add(entityplayer1);
                    this.playersByName.put(entityplayer1.getName(), entityplayer1); // Spigot
                    this.j.put(entityplayer1.getUniqueID(), entityplayer1);
                }
                // entityplayer1.syncInventory();
        """);
        source.insert("before PlayerList/moveToWorld(EntityPlayer, int, boolean)/return", """
                // Added from changeDimension
                updateClient(entityplayer); // Update health, etc...
                entityplayer.updateAbilities();
                for (Object o1 : entityplayer.getEffects()) {
                    MobEffect mobEffect = (MobEffect) o1;
                    entityplayer.playerConnection.sendPacket(new PacketPlayOutEntityEffect(entityplayer.getId(), mobEffect));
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
                // CraftBukkit end
        """);
        source.insert("tail PlayerList/moveToWorld(EntityPlayer, int, boolean)", """
            }

            // CraftBukkit start - Replaced the standard handling of portals with a more customised method.
            public void changeDimension(EntityPlayer entityplayer, int i, TeleportCause cause) {
                WorldServer exitWorld = null;
                if (entityplayer.dimension < CraftWorld.CUSTOM_DIMENSION_OFFSET) { // plugins must specify exit from custom Bukkit worlds
                    // only target existing worlds (compensate for allow-nether/allow-end as false)
                    for (WorldServer world : this.server.worlds) {
                        if (world.dimension == i) {
                            exitWorld = world;
                        }
                    }
                }

                Location enter = entityplayer.getBukkitEntity().getLocation();
                Location exit = null;
                boolean useTravelAgent = false; // don't use agent for custom worlds or return from THE_END
                if (exitWorld != null) {
                    if ((cause == TeleportCause.END_PORTAL) && (i == 0)) {
                        // THE_END -> NORMAL; use bed if available, otherwise default spawn
                        exit = ((org.bukkit.craftbukkit.entity.CraftPlayer) entityplayer.getBukkitEntity()).getBedSpawnLocation();
                        if (exit == null || ((CraftWorld) exit.getWorld()).getHandle().dimension != 0) {
                            exit = exitWorld.getWorld().getSpawnLocation();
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
        source.insert("head PlayerList/changeWorld(Entity, int, WorldServer, WorldServer)", """
                // CraftBukkit start - Split into modular functions
                Location exit = calculateTarget(entity.getBukkitEntity().getLocation(), worldserver1);
                repositionEntity(entity, exit, true);
            }

            // Copy of original changeWorld(Entity, int, WorldServer, WorldServer) method with only location calculation logic
            public Location calculateTarget(Location enter, World target) {
                WorldServer worldserver = ((CraftWorld) enter.getWorld()).getHandle();
                WorldServer worldserver1 = ((CraftWorld) target.getWorld()).getHandle();
                int i = worldserver.dimension;

                double y = enter.getY();
                float yaw = enter.getYaw();
                float pitch = enter.getPitch();
                double d0 = enter.getX();
                double d1 = enter.getZ();
                 double d2 = 8.0D;
                /*
        """);
        source.insert("after PlayerList/changeWorld(Entity, int, WorldServer, WorldServer)/f", """
                */
        """);
        source.insert("before PlayerList/changeWorld(Entity, int, WorldServer, WorldServer)/if [1/8]", """
                if (worldserver1.dimension == -1) {
                    d0 = MathHelper.a(d0 / d2, worldserver1.getWorldBorder().b()+ 16.0D, worldserver1.getWorldBorder().d() - 16.0D);
                    d1 = MathHelper.a(d1 / d2, worldserver1.getWorldBorder().c() + 16.0D, worldserver1.getWorldBorder().e() - 16.0D);
                    /*
                    entity.setPositionRotation(d0, entity.locY, d1, entity.yaw, entity.pitch);
                    if (entity.isAlive()) {
                        worldserver.entityJoinedWorld(entity, false);
                    }
                    */
                } else if (worldserver1.dimension == 0) {
                    d0 = MathHelper.a(d0 * d2, worldserver1.getWorldBorder().b() + 16.0D, worldserver1.getWorldBorder().d() - 16.0D);
                    d1 = MathHelper.a(d1 * d2, worldserver1.getWorldBorder().c() + 16.0D, worldserver1.getWorldBorder().e() - 16.0D);
                    /*
                    entity.setPositionRotation(d0, entity.locY, d1, entity.yaw, entity.pitch);
                    if (entity.isAlive()) {
                        worldserver.entityJoinedWorld(entity, false);
                    }
                    */
                } else {
                    BlockPosition blockposition;

                    if (i == 1) {
                        // use default NORMAL world spawn instead of target
                        worldserver1 = this.server.worlds.get(0);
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

                worldserver.methodProfiler.b();
                if (i != 1) {
                    worldserver.methodProfiler.a("placing");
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

                    worldserver.methodProfiler.b();
                }

                // entity.spawnIn(worldserver1);
                return new Location(worldserver1.getWorld(), d0, y, d1, yaw, pitch);
            }

            // copy of original a(Entity, int, WorldServer, WorldServer) method with only entity repositioning logic
            public void repositionEntity(Entity entity, Location exit, boolean portal) {
                WorldServer worldserver = (WorldServer) entity.world;
                WorldServer worldserver1 = ((CraftWorld) exit.getWorld()).getHandle();
                int i = worldserver.dimension;

                /*
                double d0 = entity.locX;
                double d1 = entity.locZ;
                double d2 = 8.0D;
                float f = entity.yaw;
                */

                worldserver.methodProfiler.a("moving");
                entity.setPositionRotation(exit.getX(), exit.getY(), exit.getZ(), exit.getYaw(), exit.getPitch());
                if (entity.isAlive()) {
                    worldserver.entityJoinedWorld(entity, false);
                }
                /*
        """);
        source.insert("before PlayerList/changeWorld(Entity, int, WorldServer, WorldServer)/call getSpawn", """
                        // use default NORMAL world spawn instead of target
                        worldserver1 = this.server.worlds.get(0);
        """);
        source.insert("after PlayerList/changeWorld(Entity, int, WorldServer, WorldServer)/if [1/8]", """
                */
        """);
        source.insert("after PlayerList/changeWorld(Entity, int, WorldServer, WorldServer)/call a [6/7]", """
                    /*
        """);
        source.insert("before PlayerList/changeWorld(Entity, int, WorldServer, WorldServer)/if [8/8]", """
                    */
        """);
        source.replace("head PlayerList/changeWorld(Entity, int, WorldServer, WorldServer)/block [11/11]", "after PlayerList/changeWorld(Entity, int, WorldServer, WorldServer)/call addEntity", """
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
        source.insert("tail PlayerList/changeWorld(Entity, int, WorldServer, WorldServer)", """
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
        source.insert("tail PlayerList/addOp(GameProfile)", """
                // CraftBukkit start
                Player player = server.server.getPlayer(gameprofile.getId());
                if (player != null) {
                   player.recalculatePermissions();
                }
                // CraftBukkit end
        """);
        source.insert("tail PlayerList/removeOp(GameProfile)", """
                // CraftBukkit start
                Player player = server.server.getPlayer(gameprofile.getId());
                if (player != null) {
                    player.recalculatePermissions();
                }
                // CraftBukkit end
        """);
        source.replace("head PlayerList/isOp(GameProfile)", "tail PlayerList/isOp(GameProfile)", """
                return this.operators.d(gameprofile) || this.server.R() && this.server.worlds.get(0).getWorldData().u() && this.server.Q().equalsIgnoreCase(gameprofile.getName()) || this.t; // CraftBukkit
        """);
        source.replace("after PlayerList/getPlayer(String)/s", "tail PlayerList/getPlayer(String)", """
                return this.playersByName.get(s); // Spigot
        """);
        source.insert("after PlayerList/sendPacketNearby(EntityHuman, double, double, double, double, int, Packet<?>)/call get", """

                    // CraftBukkit start - Test if player receiving packet can see the source of the packet
                    if (entityhuman != null && entityhuman instanceof EntityPlayer && !entityplayer.getBukkitEntity().canSee(((EntityPlayer) entityhuman).getBukkitEntity())) {
                       continue;
                    }
                    // CraftBukkit end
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
        """);
        source.replace("after PlayerList/savePlayers()/i", "after PlayerList/savePlayers()/call get", """
                    EntityPlayer entityplayer = this.players.get(i);
                    if (interval == null || now - entityplayer.lastSave >= interval) {
                        this.savePlayerFile(entityplayer);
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
        source.replace("after PlayerList/b(EntityPlayer, WorldServer)/call W", "after PlayerList/b(EntityPlayer, WorldServer)/call h", """
                    // CraftBukkit start - handle player weather
                    // entityplayer.playerConnection.sendPacket(new PacketPlayOutGameStateChange(1, 0.0F));
                    // entityplayer.playerConnection.sendPacket(new PacketPlayOutGameStateChange(7, worldserver.j(1.0F)));
                    // entityplayer.playerConnection.sendPacket(new PacketPlayOutGameStateChange(8, worldserver.h(1.0F)));
                    entityplayer.setPlayerWeather(org.bukkit.WeatherType.DOWNFALL, false);
                    entityplayer.updateWeather(-worldserver.o, worldserver.o, -worldserver.q, worldserver.q);
                    // CraftBukkit end
        """);
        source.replace("after PlayerList/updateClient(EntityPlayer)/call updateInventory", "before PlayerList/updateClient(EntityPlayer)/call sendPacket", """
                // entityplayer.triggerHealthUpdate();
                entityplayer.getBukkitEntity().updateScaledHealth(); // CraftBukkit - Update scaled health on respawn and worldchange
        """);
        source.replace("head PlayerList/getSeenPlayers()", "tail PlayerList/getSeenPlayers()", """
                return this.server.worlds.get(0).getDataManager().getPlayerFileData().getSeenPlayers(); // CraftBukkit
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
                    final Scoreboard scoreboard = this.getServer().getWorld().getScoreboard();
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
        source.replace("before PlayerList/sendMessage(IChatBaseComponent, boolean)/type_cast", "tail PlayerList/sendMessage(IChatBaseComponent, boolean)", """
                // CraftBukkit start - we run this through our processor first so we can get web links etc
                this.sendAll(new PacketPlayOutChat(CraftChatMessage.fixComponent(ichatbasecomponent), (byte) i));
                // CraftBukkit end
        """);
        source.replace("before PlayerList/a(int)/k", "after PlayerList/a(int)/worldserver", """
                    // CraftBukkit start
                    for (int k = 0; k < server.worlds.size(); ++k) {
                        WorldServer worldserver = server.worlds.get(0);
                        // CraftBukkit end
        """);
    }
}
