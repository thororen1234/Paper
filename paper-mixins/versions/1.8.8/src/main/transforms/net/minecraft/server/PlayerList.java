package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PlayerList", """
        // CraftBukkit start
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

        """);
        source.insert("head PlayerList/<init>(MinecraftServer)", """
                this.cserver = minecraftserver.server = new CraftServer(minecraftserver, this);
                minecraftserver.console = org.bukkit.craftbukkit.command.ColouredConsoleSender.getInstance();
                minecraftserver.reader.addCompleter(new org.bukkit.craftbukkit.command.ConsoleCommandCompleter(minecraftserver.server));
                // CraftBukkit end
        \s\s\s\s\s\s\s\s
        """);
        source.insert("after PlayerList/a(NetworkManager, EntityPlayer)/nbttagcompound", """
                // CraftBukkit start - Better rename detection
                if (nbttagcompound != null && nbttagcompound.hasKey("bukkit")) {
                    NBTTagCompound bukkit = nbttagcompound.getCompound("bukkit");
                    s = bukkit.hasKeyOfType("lastKnownName", 8) ? bukkit.getString("lastKnownName") : s;
                }
                // CraftBukkit end

                // PaperSpigot start - support PlayerInitialSpawnEvent
                Location originalLoc = new Location(entityplayer.world.getWorld(), entityplayer.locX, entityplayer.locY, entityplayer.locZ, entityplayer.yaw, entityplayer.pitch);
                org.bukkit.event.player.PlayerInitialSpawnEvent event = new org.bukkit.event.player.PlayerInitialSpawnEvent(entityplayer.getBukkitEntity(), originalLoc);
                this.server.server.getPluginManager().callEvent(event);

                Location newLoc = event.getSpawnLocation();
                entityplayer.world = ((CraftWorld) newLoc.getWorld()).getHandle();
                entityplayer.locX = newLoc.getX();
                entityplayer.locY = newLoc.getY();
                entityplayer.locZ = newLoc.getZ();
                entityplayer.yaw = newLoc.getYaw();
                entityplayer.pitch = newLoc.getPitch();
                entityplayer.dimension = ((CraftWorld) newLoc.getWorld()).getHandle().dimension;
                entityplayer.spawnWorld = entityplayer.world.worldData.getName();
                // PaperSpigot end
        """);
        source.replace("PlayerList/a(NetworkManager, EntityPlayer)/plus", """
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
                // PlayerList.f.info(entityplayer.getName() + "[" + s1 + "] logged in with entity id " + entityplayer.getId() + " at (" + entityplayer.locX + ", " + entityplayer.locY + ", " + entityplayer.locZ + ")");
        """);
        source.replace("PlayerList/a(NetworkManager, EntityPlayer)/call getType", """
                playerconnection.sendPacket(new PacketPlayOutLogin(entityplayer.getId(), entityplayer.playerInteractManager.getGameMode(), worlddata.isHardcore(), worldserver.worldProvider.getDimension(), worldserver.getDifficulty(), Math.min(this.getMaxPlayers(), 60), worlddata.getType(), worldserver.getGameRules().getBoolean("reducedDebugInfo"))); // CraftBukkit - cap player list to 60
                entityplayer.getBukkitEntity().sendSupportedChannels(); // CraftBukkit
        """);
        source.replace("after PlayerList/a(NetworkManager, EntityPlayer)/call aH", "after PlayerList/a(NetworkManager, EntityPlayer)/chatmessage", """
                // CraftBukkit start - login message is handled in the event
                // ChatMessage chatmessage;
        """);
        source.insert("before PlayerList/a(NetworkManager, EntityPlayer)/logical_complement", """
                String joinMessage;
        """);
        source.replace("after PlayerList/a(NetworkManager, EntityPlayer)/logical_complement", "tail PlayerList/a(NetworkManager, EntityPlayer)/block [3/8]", """
                    // chatmessage = new ChatMessage("multiplayer.player.joined.renamed", new Object[] { entityplayer.getScoreboardDisplayName(), s});
                    joinMessage = "\\u00A7e" + LocaleI18n.a("multiplayer.player.joined.renamed", entityplayer.getName(), s);
        """);
        source.replace("head PlayerList/a(NetworkManager, EntityPlayer)/block [4/8]", "tail PlayerList/a(NetworkManager, EntityPlayer)/block [4/8]", """
                    // chatmessage = new ChatMessage("multiplayer.player.joined", new Object[] { entityplayer.getScoreboardDisplayName()});
                    joinMessage = "\\u00A7e" + LocaleI18n.a("multiplayer.player.joined", entityplayer.getName());
        """);
        source.replace("before PlayerList/a(NetworkManager, EntityPlayer)/call setColor", "after PlayerList/a(NetworkManager, EntityPlayer)/call onPlayerJoin", """
                // chatmessage.getChatModifier().setColor(EnumChatFormat.YELLOW);
                // this.sendMessage(chatmessage);
                this.onPlayerJoin(entityplayer, joinMessage);
                // CraftBukkit end
                worldserver = server.getWorldServer(entityplayer.dimension);  // CraftBukkit - Update in case join event changed it
        """);
        source.insert("tail PlayerList/a(NetworkManager, EntityPlayer)", """
                // CraftBukkit - Moved from above, added world
                PlayerList.f.info(entityplayer.getName() + "[" + s1 + "] logged in with entity id " + entityplayer.getId() + " at ([" + entityplayer.world.worldData.getName() + "]" + entityplayer.locX + ", " + entityplayer.locY + ", " + entityplayer.locZ + ")");
        """);
        source.insert("head PlayerList/setPlayerFileData(WorldServer[])", """
                if (playerFileData != null) return; // CraftBukkit
        """);
        source.replace("head PlayerList/a(EntityPlayer)", "after PlayerList/a(EntityPlayer)/call i", """
                NBTTagCompound nbttagcompound = this.server.worlds.get(0).getWorldData().i(); // CraftBukkit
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
        source.replace("before PlayerList/onPlayerJoin(EntityPlayer)/call addEntity", "after PlayerList/onPlayerJoin(EntityPlayer)/call a", """
                // CraftBukkit start
                PlayerJoinEvent playerJoinEvent = new PlayerJoinEvent(cserver.getPlayer(entityplayer), joinMessage);
                cserver.getPluginManager().callEvent(playerJoinEvent);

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
        """);
        source.insert("before PlayerList/onPlayerJoin(EntityPlayer)/call sendPacket", """
                    if (entityplayer1.getBukkitEntity().canSee(entityplayer.getBukkitEntity())) {
                        entityplayer1.playerConnection.sendPacket(packet);
                    }

                    if (!entityplayer.getBukkitEntity().canSee(entityplayer1.getBukkitEntity())) {
                        continue;
                    }

        """);
        source.insert("after PlayerList/onPlayerJoin(EntityPlayer)/for_loop", """
                // CraftBukkit end
        """);
        source.insert("tail PlayerList/onPlayerJoin(EntityPlayer)", """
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
        source.insert("after PlayerList/disconnect(EntityPlayer)/call b", """

                // CraftBukkit start - Quitting must be before we do final save of data, in case plugins need to modify it
                org.bukkit.craftbukkit.event.CraftEventFactory.handleInventoryCloseEvent(entityplayer);

                PlayerQuitEvent playerQuitEvent = new PlayerQuitEvent(cserver.getPlayer(entityplayer), "\\u00A7e" + entityplayer.getName() + " left the game.");
                cserver.getPluginManager().callEvent(playerQuitEvent);
                entityplayer.getBukkitEntity().disconnect(playerQuitEvent.getQuitMessage());
                // CraftBukkit end
        \s\s\s\s\s\s\s\s
        """);
        source.replace("PlayerList/disconnect(EntityPlayer)/not_equal_to", """
                if (entityplayer.vehicle != null && !(entityplayer.vehicle instanceof EntityPlayer)) { // CraftBukkit - Don't remove players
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
                // CraftBukkit end\s
        """);
        source.insert("before PlayerList/moveToWorld(EntityPlayer, int, boolean)", """
            // CraftBukkit start
        """);
        source.insert("head PlayerList/moveToWorld(EntityPlayer, int, boolean)", """
                return this.moveToWorld(entityplayer, i, flag, null, true);
            }
            public EntityPlayer moveToWorld(EntityPlayer entityplayer, int i, boolean flag, Location location, boolean avoidSuffocation) {
        """);
        source.replace("after PlayerList/moveToWorld(EntityPlayer, int, boolean)/call untrackPlayer", "after PlayerList/moveToWorld(EntityPlayer, int, boolean)/call untrackEntity", """
                // entityplayer.u().getTracker().untrackEntity(entityplayer); // CraftBukkit
        """);
        source.insert("after PlayerList/moveToWorld(EntityPlayer, int, boolean)/call remove", """
                this.playersByName.remove(entityplayer.getName()); // Spigot
        """);
        source.insert("before PlayerList/moveToWorld(EntityPlayer, int, boolean)/use i", """
                /* CraftBukkit start
        """);
        source.replace("after PlayerList/moveToWorld(EntityPlayer, int, boolean)/entityplayer1", "before PlayerList/moveToWorld(EntityPlayer, int, boolean)/assignment [4/6]", """
                // */
                EntityPlayer entityplayer1 = entityplayer;
                org.bukkit.World fromWorld = entityplayer.getBukkitEntity().getWorld();
                entityplayer.viewingCredits = false;
                // CraftBukkit end
        \s\s\s\s\s\s\s\s
        """);
        source.replace("after PlayerList/moveToWorld(EntityPlayer, int, boolean)/call o", "after PlayerList/moveToWorld(EntityPlayer, int, boolean)/worldserver", """
                // WorldServer worldserver = this.server.getWorldServer(entityplayer.dimension);  // CraftBukkit - handled later
        """);
        source.replace("before PlayerList/moveToWorld(EntityPlayer, int, boolean)/call a [1/2]", "before PlayerList/moveToWorld(EntityPlayer, int, boolean)/blockposition1", """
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
                            location = new Location(cworld, blockposition1.getX() + 0.5, blockposition1.getY(), blockposition1.getZ() + 0.5);
                        } else {
                            entityplayer1.setRespawnPosition(null, true);
                            entityplayer1.playerConnection.sendPacket(new PacketPlayOutGameStateChange(0, 0.0F));
                        }
                    }

                    if (location == null) {
                        cworld = (CraftWorld) this.server.server.getWorlds().get(0);
                        blockposition = cworld.getHandle().getSpawn();
                        location = new Location(cworld, blockposition.getX() + 0.5, blockposition.getY(), blockposition.getZ() + 0.5);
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
                }
                WorldServer worldserver = ((CraftWorld) location.getWorld()).getHandle();
                entityplayer1.setLocation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
                // CraftBukkit end

                worldserver.chunkProviderServer.getChunkAt((int) entityplayer1.locX >> 4, (int) entityplayer1.locZ >> 4);

                while (avoidSuffocation && !worldserver.getCubes(entityplayer1, entityplayer1.getBoundingBox()).isEmpty() && entityplayer1.locY < 256.0D) {
                    entityplayer1.setPosition(entityplayer1.locX, entityplayer1.locY + 1.0D, entityplayer1.locZ);
                }
                // CraftBukkit start
                byte actualDimension = (byte) (worldserver.getWorld().getEnvironment().getId());
                // Force the client to refresh their chunk cache
                if (fromWorld.getEnvironment() == worldserver.getWorld().getEnvironment()) {
                    entityplayer1.playerConnection.sendPacket(new PacketPlayOutRespawn((byte) (actualDimension >= 0 ? -1 : 0), worldserver.getDifficulty(), worldserver.getWorldData().getType(), entityplayer.playerInteractManager.getGameMode()));
                }
                entityplayer1.playerConnection.sendPacket(new PacketPlayOutRespawn(actualDimension, worldserver.getDifficulty(), worldserver.getWorldData().getType(), entityplayer1.playerInteractManager.getGameMode()));
                entityplayer1.spawnIn(worldserver);
                entityplayer1.dead = false;
                entityplayer1.playerConnection.teleport(new Location(worldserver.getWorld(), entityplayer1.locX, entityplayer1.locY, entityplayer1.locZ, entityplayer1.yaw, entityplayer1.pitch));
                entityplayer1.setSneaking(false);
                blockposition1 = worldserver.getSpawn();
                // entityplayer1.playerConnection.a(entityplayer1.locX, entityplayer1.locY, entityplayer1.locZ, entityplayer1.yaw, entityplayer1.pitch);
                entityplayer1.playerConnection.sendPacket(new PacketPlayOutSpawnPosition(blockposition1));
                entityplayer1.playerConnection.sendPacket(new PacketPlayOutExperience(entityplayer1.exp, entityplayer1.expTotal, entityplayer1.expLevel));
                this.b(entityplayer1, worldserver);

                if (!entityplayer.playerConnection.isDisconnected()) {
                    worldserver.getPlayerChunkMap().addPlayer(entityplayer1);
                    worldserver.addEntity(entityplayer1);
                    this.players.add(entityplayer1);
                    this.playersByName.put(entityplayer1.getName(), entityplayer1); // Spigot
                    this.j.put(entityplayer1.getUniqueID(), entityplayer1);
                }
                // Added from changeDimension
                updateClient(entityplayer); // Update health, etc...
                entityplayer.updateAbilities();
                for (Object o1 : entityplayer.getEffects()) {
                    MobEffect mobEffect = (MobEffect) o1;
                    entityplayer.playerConnection.sendPacket(new PacketPlayOutEntityEffect(entityplayer.getId(), mobEffect));
                }
                // entityplayer1.syncInventory();
                // CraftBukkit end
                entityplayer1.setHealth(entityplayer1.getHealth());

                // CraftBukkit start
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
                return entityplayer1;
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
        """);
        source.replace("before PlayerList/moveToWorld(EntityPlayer, int, boolean)/right_shift", "after PlayerList/moveToWorld(EntityPlayer, int, boolean)/call setPosition", """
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
        """);
        source.replace("before PlayerList/moveToWorld(EntityPlayer, int, boolean)/call getType", "after PlayerList/moveToWorld(EntityPlayer, int, boolean)", """
                TravelAgent agent = exit != null ? (TravelAgent) ((CraftWorld) exit.getWorld()).getHandle().getTravelAgent() : org.bukkit.craftbukkit.CraftTravelAgent.DEFAULT; // return arbitrary TA to compensate for implementation dependent plugins
                agent.setCanCreatePortal(cause != TeleportCause.END_PORTAL); // PaperSpigot - Configurable end credits, don't allow End Portals to create portals
        """);
        source.replace("before PlayerList/changeDimension(EntityPlayer, int)", "after PlayerList/changeDimension(EntityPlayer, int)/call getId", """
                PlayerPortalEvent event = new PlayerPortalEvent(entityplayer.getBukkitEntity(), enter, exit, agent, cause);
                event.useTravelAgent(useTravelAgent);
                Bukkit.getServer().getPluginManager().callEvent(event);
                if (event.isCancelled() || event.getTo() == null) {
                    return;
        """);
        source.insert("tail PlayerList/changeDimension(EntityPlayer, int)", """
                // PaperSpigot - Configurable end credits, if a plugin sets to use a travel agent even if the cause is an end portal, ignore it
                exit = cause != TeleportCause.END_PORTAL && event.useTravelAgent() ? event.getPortalTravelAgent().findOrCreate(event.getTo()) : event.getTo();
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
                boolean before = exitWorld.chunkProviderServer.forceChunkLoad;
                exitWorld.chunkProviderServer.forceChunkLoad = true;
                exitWorld.getTravelAgent().adjustExit(entityplayer, exit, velocity);
                exitWorld.chunkProviderServer.forceChunkLoad = before;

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
        source.insert("before PlayerList/changeWorld(Entity, int, WorldServer, WorldServer)/if [1/8]", """
                */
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

                // worldserver.methodProfiler.b();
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

                    worldserver.methodProfiler.b();
                    */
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

                worldserver.methodProfiler.a("moving");
                */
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
        source.replace("head PlayerList/changeWorld(Entity, int, WorldServer, WorldServer)/block [11/11]", "before PlayerList/changeWorld(Entity, int, WorldServer, WorldServer)/call addEntity", """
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
        """);
        source.insert("tail PlayerList/changeWorld(Entity, int, WorldServer, WorldServer)", """
                // CraftBukkit end
        """);
        source.insert("after PlayerList/sendAll(Packet)", """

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
                return this.operators.d(gameprofile) || this.server.T() && this.server.worlds.get(0).getWorldData().v() && this.server.S().equalsIgnoreCase(gameprofile.getName()) || this.t; // CraftBukkit
        """);
        source.replace("head PlayerList/getPlayer(String)", "tail PlayerList/getPlayer(String)", """
                return this.playersByName.get(s); // Spigot
        """);
        source.insert("after PlayerList/sendPacketNearby(EntityHuman, double, double, double, double, int, Packet)/call get", """

                    // CraftBukkit start - Test if player receiving packet can see the source of the packet
                    if (entityhuman != null && entityhuman instanceof EntityPlayer && !entityplayer.getBukkitEntity().canSee(((EntityPlayer) entityhuman).getBukkitEntity())) {
                       continue;
                    }
                    // CraftBukkit end
        """);
        source.replace("head PlayerList/b(EntityPlayer, WorldServer)", "after PlayerList/b(EntityPlayer, WorldServer)/worldborder", """
                WorldBorder worldborder = entityplayer.world.getWorldBorder(); // CraftBukkit
        """);
        source.replace("after PlayerList/b(EntityPlayer, WorldServer)/call S", "after PlayerList/b(EntityPlayer, WorldServer)/call h", """
                    // CraftBukkit start - handle player weather
                    // entityplayer.playerConnection.sendPacket(new PacketPlayOutGameStateChange(1, 0.0F));
                    // entityplayer.playerConnection.sendPacket(new PacketPlayOutGameStateChange(7, worldserver.j(1.0F)));
                    // entityplayer.playerConnection.sendPacket(new PacketPlayOutGameStateChange(8, worldserver.h(1.0F)));
                    entityplayer.setPlayerWeather(org.bukkit.WeatherType.DOWNFALL, false);
                    entityplayer.updateWeather(-worldserver.p, worldserver.p, -worldserver.r, worldserver.r);
                    // CraftBukkit end
        """);
        source.replace("after PlayerList/updateClient(EntityPlayer)/call updateInventory", "before PlayerList/updateClient(EntityPlayer)/call sendPacket", """
                // entityplayer.triggerHealthUpdate();
                entityplayer.getBukkitEntity().updateScaledHealth(); // CraftBukkit - Update scaled health on respawn and worldchange
        """);
        source.replace("head PlayerList/getSeenPlayers()", "tail PlayerList/getSeenPlayers()", """
                return this.server.worlds.get(0).getDataManager().getPlayerFileData().getSeenPlayers(); // CraftBukkit
        """);
        source.replace("after PlayerList/u()/i", "after PlayerList/u()/call get", """
                    ((EntityPlayer) this.players.get(i)).playerConnection.disconnect(this.server.server.getShutdownMessage()); // CraftBukkit - add custom shutdown message
        """);
        source.insert("after PlayerList/u()", """

            // CraftBukkit start
            public void sendMessage(IChatBaseComponent[] iChatBaseComponents) {
                for (IChatBaseComponent component : iChatBaseComponents) {
                    sendMessage(component, true);
                }
            }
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
