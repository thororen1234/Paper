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
        source.insert("before access PacketPlayOutLogin", """
        import net.minecraft.network.protocol.game.PacketPlayOutKickDisconnect;
        """);
        source.insert("before access MinecraftServer", """
        import net.minecraft.server.MCUtil;
        """);
        source.insert("after access EntityPlayer", """
        import net.minecraft.server.level.PlayerChunk;
        import net.minecraft.server.level.PlayerChunkMap;
        """);
        source.insert("before access WorldServer", """
        import net.minecraft.server.level.TicketType;
        """);
        source.insert("before access player", """
        import net.minecraft.world.entity.npc.EntityVillagerAbstract;
        """);
        source.insert("after access player", """
        import net.minecraft.world.item.ItemStack;
        import net.minecraft.world.level.ChunkCoordIntPair;
        """);
        source.insert("after access biome", """
        import net.minecraft.world.level.block.BlockRespawnAnchor;
        """);
        source.insert("after access phys", """
        import net.minecraft.world.scores.Scoreboard;
        """);
        source.insert("after access Logger", """

        // CraftBukkit start
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        import com.google.common.base.Predicate;
        import com.google.common.collect.Iterables;

        import net.minecraft.network.protocol.game.PacketPlayOutEntityMetadata;
        import net.minecraft.server.dedicated.DedicatedServer;
        import net.minecraft.server.network.LoginListener;

        import org.bukkit.craftbukkit.CraftServer;
        import org.bukkit.craftbukkit.CraftWorld;

        import org.bukkit.Location;
        import org.bukkit.craftbukkit.util.CraftChatMessage;
        import org.bukkit.entity.Player;
        import org.bukkit.event.player.PlayerChangedWorldEvent;
        import org.bukkit.event.player.PlayerJoinEvent;
        import org.bukkit.event.player.PlayerLoginEvent;
        import org.bukkit.event.player.PlayerQuitEvent;
        import org.bukkit.event.player.PlayerRespawnEvent;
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
        source.replace("after PlayerList/s", "after PlayerList/maxPlayers", """
            protected int maxPlayers; public final void setMaxPlayers(int maxPlayers) { this.maxPlayers = maxPlayers; } // Paper - remove final and add setter
        """);
        source.insert("before PlayerList/<init>(MinecraftServer, IRegistryCustom.Dimension, WorldNBTStorage, int)", """
            // CraftBukkit start
            private CraftServer cserver;
            private final Map<String,EntityPlayer> playersByName = new java.util.HashMap<>();
            public @Nullable String collideRuleTeamName; // Paper - Team name used for collideRule

        """);
        source.insert("head PlayerList/<init>(MinecraftServer, IRegistryCustom.Dimension, WorldNBTStorage, int)", """
                this.cserver = minecraftserver.server = new CraftServer((DedicatedServer) minecraftserver, this);
                minecraftserver.console = new com.destroystokyo.paper.console.TerminalConsoleCommandSender(); // Paper
                // CraftBukkit end

        """);
        source.replace("after PlayerList/<init>(MinecraftServer, IRegistryCustom.Dimension, WorldNBTStorage, int)/new WhiteList", "after PlayerList/<init>(MinecraftServer, IRegistryCustom.Dimension, WorldNBTStorage, int)/access p", """
                // CraftBukkit start
                // this.o = Maps.newHashMap();
                // this.p = Maps.newHashMap();
                // CraftBukkit end
        """);
        source.insert("after PlayerList/<init>(MinecraftServer, IRegistryCustom.Dimension, WorldNBTStorage, int)", """
            abstract public void loadAndSaveFiles(); // Paper - moved from DedicatedPlayerList constructor
        """);
        source.insert("head PlayerList/a(NetworkManager, EntityPlayer)", """
                EntityPlayer prev = pendingPlayers.put(entityplayer.getUniqueID(), entityplayer);// Paper
                if (prev != null) {
                    disconnectPendingPlayer(prev);
                }
                entityplayer.networkManager = networkmanager; // Paper
                entityplayer.loginTime = System.currentTimeMillis(); // Paper
        """);
        source.insert("after PlayerList/a(NetworkManager, EntityPlayer)/resourcekey", """
                // CraftBukkit start - Better rename detection
                if (nbttagcompound != null && nbttagcompound.hasKey("bukkit")) {
                    NBTTagCompound bukkit = nbttagcompound.getCompound("bukkit");
                    s = bukkit.hasKeyOfType("lastKnownName", 8) ? bukkit.getString("lastKnownName") : s;
                }String lastKnownName = s; // Paper
                // CraftBukkit end
        """);
        source.replace("before PlayerList/a(NetworkManager, EntityPlayer)/if [1/11]", "before PlayerList/a(NetworkManager, EntityPlayer)/dataresult", """
                // Paper start - move logic in Entity to here, to use bukkit supplied world UUID.
                if (nbttagcompound != null && nbttagcompound.hasKey("WorldUUIDMost") && nbttagcompound.hasKey("WorldUUIDLeast")) {
                    UUID uid = new UUID(nbttagcompound.getLong("WorldUUIDMost"), nbttagcompound.getLong("WorldUUIDLeast"));
                    org.bukkit.World bWorld = org.bukkit.Bukkit.getServer().getWorld(uid);
                    if (bWorld != null) {
                        resourcekey = ((CraftWorld) bWorld).getHandle().getDimensionKey();
                    } else {
                        resourcekey = World.OVERWORLD;
                    }
                } else if (nbttagcompound != null) {
                    // Vanilla migration support
                    // Paper end
        """);
        source.insert("before PlayerList/a(NetworkManager, EntityPlayer)/call spawnIn", """
                if (nbttagcompound == null) entityplayer.moveToSpawn(worldserver1); // Paper - only move to spawn on first login, otherwise, stay where you are....

        """);
        source.replace("PlayerList/a(NetworkManager, EntityPlayer)/call info", """
                // Spigot start - spawn location event
                Player bukkitPlayer = entityplayer.getBukkitEntity();
                org.spigotmc.event.player.PlayerSpawnLocationEvent ev = new com.destroystokyo.paper.event.player.PlayerInitialSpawnEvent(bukkitPlayer, bukkitPlayer.getLocation()); // Paper use our duplicate event
                cserver.getPluginManager().callEvent(ev);

                Location loc = ev.getSpawnLocation();
                worldserver1 = ((CraftWorld) loc.getWorld()).getHandle();

                entityplayer.spawnIn(worldserver1);
                entityplayer.playerInteractManager.a((WorldServer) entityplayer.world);
                // Paper start - set raw so we aren't fully joined to the world (not added to chunk or world)
                entityplayer.setPositionRaw(loc.getX(), loc.getY(), loc.getZ());
                entityplayer.setYawPitch(loc.getYaw(), loc.getPitch());
                // Paper end
                // Spigot end

                // CraftBukkit - Moved message to after join
                // PlayerList.LOGGER.info("{}[{}] logged in with entity id {} at ({}, {}, {})", entityplayer.getDisplayName().getString(), s1, entityplayer.getId(), entityplayer.locX(), entityplayer.locY(), entityplayer.locZ());
        """);
        source.replace("PlayerList/a(NetworkManager, EntityPlayer)/call F", """
                // Spigot - view distance
                playerconnection.sendPacket(new PacketPlayOutLogin(entityplayer.getId(), entityplayer.playerInteractManager.getGameMode(), entityplayer.playerInteractManager.c(), BiomeManager.a(worldserver1.getSeed()), worlddata.isHardcore(), this.server.F(), this.s, worldserver1.getDimensionManager(), worldserver1.getDimensionKey(), this.getMaxPlayers(), worldserver1.getChunkProvider().playerChunkMap.getLoadViewDistance(), flag1, !flag, worldserver1.isDebugWorld(), worldserver1.isFlatWorld())); // Paper - no-tick view distance
                entityplayer.getBukkitEntity().sendSupportedChannels(); // CraftBukkit
        """);
        source.insert("before PlayerList/a(NetworkManager, EntityPlayer)/call d", """
                playerconnection.sendPacket(new PacketPlayOutEntityStatus(entityplayer, (byte) (worldserver1.getGameRules().getBoolean(GameRules.REDUCED_DEBUG_INFO) ? 22 : 23))); // Paper - fix this rule not being initialized on the client
        """);
        source.insert("before PlayerList/a(NetworkManager, EntityPlayer)/chatmessage", """
                // Paper start - async load spawn in chunk
                WorldServer finalWorldserver = worldserver1;
                int chunkX = loc.getBlockX() >> 4;
                int chunkZ = loc.getBlockZ() >> 4;
                final ChunkCoordIntPair pos = new ChunkCoordIntPair(chunkX, chunkZ);
                PlayerChunkMap playerChunkMap = worldserver1.getChunkProvider().playerChunkMap;
                playerChunkMap.getChunkDistanceManager().addTicketAtLevel(TicketType.LOGIN, pos, 31, pos.pair());
                worldserver1.getChunkProvider().markAreaHighPriority(pos, 28, 3);
                worldserver1.getChunkProvider().getChunkAtAsynchronously(chunkX, chunkZ, true, false).thenApply(chunk -> {
                    PlayerChunk updatingChunk = playerChunkMap.getUpdatingChunk(pos.pair());
                    if (updatingChunk != null) {
                        return updatingChunk.getEntityTickingFuture();
                    } else {
                        return java.util.concurrent.CompletableFuture.completedFuture(chunk);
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

            public EntityPlayer getActivePlayer(UUID uuid) {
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

            private void postChunkLoadJoin(EntityPlayer entityplayer, WorldServer worldserver1, NetworkManager networkmanager, PlayerConnection playerconnection, NBTTagCompound nbttagcompound, String s1, String s) {
                pendingPlayers.remove(entityplayer.getUniqueID(), entityplayer);
                if (!networkmanager.isConnected()) {
                    return;
                }
                entityplayer.didPlayerJoinEvent = true;
                // Paper end
        """);
        source.insert("after PlayerList/a(NetworkManager, EntityPlayer)/if [4/11]", """
                // CraftBukkit start
                chatmessage.a(EnumChatFormat.YELLOW);
                IChatBaseComponent joinMessage = chatmessage; // Paper - Adventure
        """);
        source.replace("PlayerList/a(NetworkManager, EntityPlayer)/call sendMessage", "");
        source.insert("after PlayerList/a(NetworkManager, EntityPlayer)/call add", """
                this.playersByName.put(entityplayer.getName().toLowerCase(java.util.Locale.ROOT), entityplayer); // Spigot
        """);
        source.replace("after PlayerList/a(NetworkManager, EntityPlayer)/call put", "after PlayerList/a(NetworkManager, EntityPlayer)/call sendAll", """
                // this.sendAll(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER, new EntityPlayer[]{entityplayer})); // CraftBukkit - replaced with loop below

                // Paper start - correctly register player BEFORE PlayerJoinEvent, so the entity is valid and doesn't require tick delay hacks
                entityplayer.supressTrackerForLogin = true;
                worldserver1.addPlayerJoin(entityplayer);
                this.server.getBossBattleCustomData().a(entityplayer); // see commented out section below worldserver.addPlayerJoin(entityplayer);
                mountSavedVehicle(entityplayer, worldserver1, nbttagcompound);
                // Paper end
                // CraftBukkit start
                PlayerJoinEvent playerJoinEvent = new org.bukkit.event.player.PlayerJoinEvent(cserver.getPlayer(entityplayer), PaperAdventure.asAdventure(chatmessage)); // Paper - Adventure
                cserver.getPluginManager().callEvent(playerJoinEvent);

                if (!entityplayer.playerConnection.networkManager.isConnected()) {
                    return;
                }

                final net.kyori.adventure.text.Component jm = playerJoinEvent.joinMessage();

                if (jm != null && !jm.equals(net.kyori.adventure.text.Component.empty())) { // Paper - Adventure
                    joinMessage = PaperAdventure.asVanilla(jm); // Paper - Adventure
                    // Paper start - Removed sendAll for loop and broadcasted to console also
                    server.getPlayerList().sendMessage(joinMessage); // Paper - Adventure
                    // Paper end
                }
                // CraftBukkit end

                // CraftBukkit start - sendAll above replaced with this loop
                PacketPlayOutPlayerInfo packet = new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER, entityplayer);
        """);
        source.replace("after PlayerList/a(NetworkManager, EntityPlayer)/i", "after PlayerList/a(NetworkManager, EntityPlayer)/access playerConnection", """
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
                ((WorldServer)entityplayer.world).getChunkProvider().playerChunkMap.addEntity(entityplayer); // Paper - track entity now
                // CraftBukkit end

                entityplayer.playerConnection.sendPacket(new PacketPlayOutEntityMetadata(entityplayer.getId(), entityplayer.getDataWatcher(), true)); // CraftBukkit - BungeeCord#2321, send complete data to self on spawn

                // CraftBukkit start - Only add if the player wasn't moved in the event
                if (entityplayer.world == worldserver1 && !worldserver1.getPlayers().contains(entityplayer)) {
                    worldserver1.addPlayerJoin(entityplayer);
                    this.server.getBossBattleCustomData().a(entityplayer);
        """);
        source.replace("before PlayerList/a(NetworkManager, EntityPlayer)/call addPlayerJoin", "after PlayerList/a(NetworkManager, EntityPlayer)/call getBossBattleCustomData", """
                worldserver1 = entityplayer.getWorldServer();  // CraftBukkit - Update in case join event changed it
                // CraftBukkit end
        """);
        source.insert("before PlayerList/a(NetworkManager, EntityPlayer)/conditional_and", """
                // Paper start - move vehicle into method so it can be called above - short circuit around that code
                onPlayerJoinFinish(entityplayer, worldserver1, s1);
            }
            private void mountSavedVehicle(EntityPlayer entityplayer, WorldServer worldserver1, NBTTagCompound nbttagcompound) {
                // Paper end
        """);
        source.replace("before PlayerList/a(NetworkManager, EntityPlayer)/entity", "after PlayerList/a(NetworkManager, EntityPlayer)/return", """
                    // CraftBukkit start
                    WorldServer finalWorldServer = worldserver1;
                    Entity entity = EntityTypes.a(nbttagcompound1.getCompound("Entity"), finalWorldServer, (entity1) -> {
                        return !finalWorldServer.addEntitySerialized(entity1, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.MOUNT) ? null : entity1; // Paper
                        // CraftBukkit end
        """);
        source.insert("before PlayerList/a(NetworkManager, EntityPlayer)/call syncInventory", """
                // Paper start
            }
            public void onPlayerJoinFinish(EntityPlayer entityplayer, WorldServer worldserver1, String s1) {
                // Paper end
        """);
        source.insert("tail PlayerList/a(NetworkManager, EntityPlayer)", """
                // Paper start - Add to collideRule team if needed
                final Scoreboard scoreboard = this.getServer().getWorldServer(World.OVERWORLD).getScoreboard();
                final ScoreboardTeam collideRuleTeam = scoreboard.getTeam(collideRuleTeamName);
                if (this.collideRuleTeamName != null && collideRuleTeam != null && entityplayer.getScoreboardTeam() == null) {
                    scoreboard.addPlayerToTeam(entityplayer.getName(), collideRuleTeam);
                }
                // Paper end
                // CraftBukkit - Moved from above, added world
                PlayerList.LOGGER.info("{}[{}] logged in with entity id {} at ([{}]{}, {}, {})", entityplayer.getDisplayName().getString(), s1, entityplayer.getId(), worldserver1.worldDataServer.getName(), entityplayer.locX(), entityplayer.locY(), entityplayer.locZ());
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
                entityplayer.lastSave = MinecraftServer.currentTick; // Paper
        """);
        source.replace("PlayerList/savePlayerFile(EntityPlayer)/serverstatisticmanager", """
                ServerStatisticManager serverstatisticmanager = (ServerStatisticManager) entityplayer.getStatisticManager(); // CraftBukkit
        """);
        source.replace("PlayerList/savePlayerFile(EntityPlayer)/advancementdataplayer", """
                AdvancementDataPlayer advancementdataplayer = (AdvancementDataPlayer) entityplayer.getAdvancementData(); // CraftBukkit
        """);
        source.replace("before PlayerList/disconnect(EntityPlayer)", "head PlayerList/disconnect(EntityPlayer)", """
            public net.kyori.adventure.text.Component disconnect(EntityPlayer entityplayer) { // Paper - return Component
        """);
        source.insert("before PlayerList/disconnect(EntityPlayer)/call savePlayerFile", """

                // CraftBukkit start - Quitting must be before we do final save of data, in case plugins need to modify it
                // See SPIGOT-5799, SPIGOT-6145
                if (entityplayer.activeContainer != entityplayer.defaultContainer) {
                    entityplayer.closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.DISCONNECT); // Paper
                }

                PlayerQuitEvent playerQuitEvent = new PlayerQuitEvent(cserver.getPlayer(entityplayer), net.kyori.adventure.text.Component.translatable("multiplayer.player.left", net.kyori.adventure.text.format.NamedTextColor.YELLOW, com.destroystokyo.paper.PaperConfig.useDisplayNameInQuit ? entityplayer.getBukkitEntity().displayName() : net.kyori.adventure.text.Component.text(entityplayer.getName())), entityplayer.quitReason); // Paper - quit reason
                if (entityplayer.didPlayerJoinEvent) cserver.getPluginManager().callEvent(playerQuitEvent); // Paper - if we disconnected before join ever fired, don't fire quit
                entityplayer.getBukkitEntity().disconnect(playerQuitEvent.getQuitMessage());

                if (server.isMainThread()) entityplayer.playerTick(); // SPIGOT-924 // Paper - don't tick during emergency shutdowns (Watchdog)
                // CraftBukkit end

                // Paper start - Remove from collideRule team if needed
                if (this.collideRuleTeamName != null) {
                    final Scoreboard scoreBoard = this.server.getWorldServer(World.OVERWORLD).getScoreboard();
                    final ScoreboardTeam team = scoreBoard.getTeam(this.collideRuleTeamName);
                    if (entityplayer.getScoreboardTeam() == team && team != null) {
                        scoreBoard.removePlayerFromTeam(entityplayer.getName(), team);
                    }
                }
                // Paper end

                // Paper - Drop carried item when player has disconnected
                if (!entityplayer.inventory.getCarried().isEmpty()) {
                    ItemStack carried = entityplayer.inventory.getCarried();
                    entityplayer.inventory.setCarried(ItemStack.NULL_ITEM);
                    entityplayer.drop(carried, false);
                }
                // Paper end

        """);
        source.insert("after PlayerList/disconnect(EntityPlayer)/call next", """
                            // Paper start
                            if (entity1 instanceof EntityVillagerAbstract) {
                                final EntityVillagerAbstract villager = (EntityVillagerAbstract) entity1;
                                final EntityHuman human = villager.getTrader();
                                if (human != null) {
                                    villager.setTradingPlayer(null);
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
                // this.sendAll(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.REMOVE_PLAYER, new EntityPlayer[]{entityplayer}));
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

                return entityplayer.didPlayerJoinEvent ? playerQuitEvent.quitMessage() : null; // CraftBukkit // Paper - Adventure // Paper - don't print quit if we never printed join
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
                    entityplayer.playerConnection.disconnect(new ChatMessage("multiplayer.disconnect.duplicate_login", new Object[0]), org.bukkit.event.player.PlayerKickEvent.Cause.DUPLICATE_LOGIN); // Paper - kick event cause
        """);
        source.replace("before PlayerList/disconnect(EntityPlayer)/new_array", "after PlayerList/disconnect(EntityPlayer)", """
                // Instead of kicking then returning, we need to store the kick reason
                // in the event, check with plugins to see if it's ok, and THEN kick
                // depending on the outcome.
                SocketAddress socketaddress = loginlistener.networkManager.getSocketAddress();
        """);
        source.replace("before PlayerList/attemptLogin(SocketAddress, GameProfile)", "after PlayerList/attemptLogin(SocketAddress, GameProfile)/chatmessage", """
                EntityPlayer entity = new EntityPlayer(this.server, this.server.getWorldServer(World.OVERWORLD), gameprofile, new PlayerInteractManager(this.server.getWorldServer(World.OVERWORLD)));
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
                    if (!gameprofilebanentry.hasExpired()) event.disallow(PlayerLoginEvent.Result.KICK_BANNED, PaperAdventure.asAdventure(chatmessage)); // Spigot // Paper - Adventure
                } else if (!this.isWhitelisted(gameprofile, event)) { // Paper
                    //chatmessage = new ChatMessage("multiplayer.disconnect.not_whitelisted"); // Paper
                    //event.disallow(PlayerLoginEvent.Result.KICK_WHITELIST, org.spigotmc.SpigotConfig.whitelistMessage); // Spigot // Paper - moved to isWhitelisted
                } else if (getIPBans().isBanned(socketaddress) && getIPBans().get(socketaddress) != null && !getIPBans().get(socketaddress).hasExpired()) { // Paper - fix NPE with temp ip bans
        """);
        source.replace("before PlayerList/attemptLogin(SocketAddress, GameProfile)/return [3/4]", "tail PlayerList/attemptLogin(SocketAddress, GameProfile)/block [5/7]", """
                    // return chatmessage;
                    event.disallow(PlayerLoginEvent.Result.KICK_BANNED, PaperAdventure.asAdventure(chatmessage)); // Paper - Adventure
        """);
        source.replace("PlayerList/attemptLogin(SocketAddress, GameProfile)/call f", """
                    // return this.players.size() >= this.maxPlayers && !this.f(gameprofile) ? new ChatMessage("multiplayer.disconnect.server_full") : null;
                    if (this.players.size() >= this.maxPlayers && !this.f(gameprofile)) {
                        event.disallow(PlayerLoginEvent.Result.KICK_FULL, PaperAdventure.LEGACY_SECTION_UXRC.deserialize(org.spigotmc.SpigotConfig.serverFullMessage)); // Spigot // Paper - Adventure
                    }
        """);
        source.insert("tail PlayerList/attemptLogin(SocketAddress, GameProfile)", """

                cserver.getPluginManager().callEvent(event);
                if (event.getResult() != PlayerLoginEvent.Result.ALLOWED) {
                    loginlistener.disconnect(PaperAdventure.asVanilla(event.kickMessage())); // Paper - Adventure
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
        source.insert("before PlayerList/moveToWorld(EntityPlayer, boolean)", """
            // CraftBukkit start
        """);
        source.insert("head PlayerList/moveToWorld(EntityPlayer, boolean)", """
                return this.moveToWorld(entityplayer, this.server.getWorldServer(entityplayer.getSpawnDimension()), flag, null, true);
            }

            // Paper start
            public EntityPlayer moveToWorld(EntityPlayer entityplayer, WorldServer worldserver, boolean flag, Location location, boolean avoidSuffocation) {
                return moveToWorld(entityplayer, worldserver, flag, location, avoidSuffocation, new org.bukkit.event.player.PlayerRespawnEvent.RespawnFlag[0]);
            }

            public EntityPlayer moveToWorld(EntityPlayer entityplayer, WorldServer worldserver, boolean flag, Location location, boolean avoidSuffocation, org.bukkit.event.player.PlayerRespawnEvent.RespawnFlag...respawnFlags) {
                // Paper end
                entityplayer.stopRiding(); // CraftBukkit
        """);
        source.insert("after PlayerList/moveToWorld(EntityPlayer, boolean)/call remove", """
                this.playersByName.remove(entityplayer.getName().toLowerCase(java.util.Locale.ROOT)); // Spigot
        """);
        source.insert("after PlayerList/moveToWorld(EntityPlayer, boolean)/flag1", """
                /* CraftBukkit start
        """);
        source.insert("after PlayerList/moveToWorld(EntityPlayer, boolean)/entityplayer1", """
                // */
                EntityPlayer entityplayer1 = entityplayer;
                org.bukkit.World fromWorld = entityplayer.getBukkitEntity().getWorld();
                entityplayer.viewingCredits = false;
                // CraftBukkit end
        """);
        source.replace("before PlayerList/moveToWorld(EntityPlayer, boolean)/call a [2/7]", "before PlayerList/moveToWorld(EntityPlayer, boolean)/flag2", """
                // this.a(entityplayer1, entityplayer, worldserver1); // CraftBukkit - removed
        """);
        source.replace("before PlayerList/moveToWorld(EntityPlayer, boolean)/if [3/6]", "after PlayerList/moveToWorld(EntityPlayer, boolean)/f1", """
                // Paper start
                boolean isBedSpawn = false;
                boolean isAnchorSpawn = false;
                boolean isRespawn = false;
                boolean isLocAltered = false; // Paper - Fix SPIGOT-5989
                // Paper end
        """);
        source.replace("before PlayerList/moveToWorld(EntityPlayer, boolean)/use Tag", "after PlayerList/moveToWorld(EntityPlayer, boolean)/vec3d1", """
                // CraftBukkit start - fire PlayerRespawnEvent
                if (location == null) {
                    // boolean isBedSpawn = false; // Paper - moved up
                    WorldServer worldserver1 = this.server.getWorldServer(entityplayer.getSpawnDimension());
                    if (worldserver1 != null) {
                        Optional optional;
        """);
        source.replace("PlayerList/moveToWorld(EntityPlayer, boolean)/minus", """
                        if (blockposition != null) {
                            optional = EntityHuman.getBed(worldserver1, blockposition, f, flag1, true); // Paper - Fix SPIGOT-5989
                        } else {
                            optional = Optional.empty();
                        }

                        if (optional.isPresent()) {
                            IBlockData iblockdata = worldserver1.getType(blockposition);
                            boolean flag3 = iblockdata.a(Blocks.RESPAWN_ANCHOR);
                            isAnchorSpawn = flag3; // Paper - Fix anchor respawn acting as a bed respawn from the end portal
                            Vec3D vec3d = (Vec3D) optional.get();
                            float f1;

                            if (!iblockdata.a((Tag) TagsBlock.BEDS) && !flag3) {
                                f1 = f;
                            } else {
                                Vec3D vec3d1 = Vec3D.c((BaseBlockPosition) blockposition).d(vec3d).d();

                                f1 = (float) MathHelper.g(MathHelper.d(vec3d1.z, vec3d1.x) * 57.2957763671875D - 90.0D);
                            }

                            entityplayer1.setRespawnPosition(worldserver1.getDimensionKey(), blockposition, f, flag1, false);
                            flag2 = !flag && flag3;
                            isBedSpawn = true;
                            location = new Location(worldserver1.getWorld(), vec3d.x, vec3d.y, vec3d.z, f1, 0.0F);
                        } else if (blockposition != null) {
                            entityplayer1.playerConnection.sendPacket(new PacketPlayOutGameStateChange(PacketPlayOutGameStateChange.a, 0.0F));
                        }
        """);
        source.replace("before PlayerList/moveToWorld(EntityPlayer, boolean)/call setPositionRotation", "after PlayerList/moveToWorld(EntityPlayer, boolean)/new PacketPlayOutGameStateChange", """
                    if (location == null) {
                        worldserver1 = this.server.getWorldServer(World.OVERWORLD);
                        blockposition = entityplayer1.getSpawnPoint(worldserver1);
                        location = new Location(worldserver1.getWorld(), (double) ((float) blockposition.getX() + 0.5F), (double) ((float) blockposition.getY() + 0.1F), (double) ((float) blockposition.getZ() + 0.5F), worldserver1.worldData.getSpawnAngle(), 0.0F); // Paper - use world spawn angle
                    }

                    Player respawnPlayer = cserver.getPlayer(entityplayer1);
                    PlayerRespawnEvent respawnEvent = new PlayerRespawnEvent(respawnPlayer, location, isBedSpawn && !isAnchorSpawn, isAnchorSpawn, com.google.common.collect.ImmutableSet.<org.bukkit.event.player.PlayerRespawnEvent.RespawnFlag>builder().add(respawnFlags)); // Paper - Fix anchor respawn acting as a bed respawn from the end portal
                    cserver.getPluginManager().callEvent(respawnEvent);
                    // Spigot Start
                    if (entityplayer.playerConnection.isDisconnected()) {
                        return entityplayer;
                    }
                    // Spigot End

                    // Paper start - Fix SPIGOT-5989
                    if (!location.equals(respawnEvent.getRespawnLocation()) ) {
                        location = respawnEvent.getRespawnLocation();
                        isLocAltered = true;
                    }
                    // Paper end
                    if (!flag) entityplayer.reset(); // SPIGOT-4785
                    isRespawn = true; // Paper
                } else {
                    location.setWorld(worldserver.getWorld());
        """);
        source.insert("after PlayerList/moveToWorld(EntityPlayer, boolean)/if [3/6]", """
                WorldServer worldserver1 = ((CraftWorld) location.getWorld()).getHandle();
                entityplayer1.forceSetPositionRotation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
                // CraftBukkit end
        """);
        source.replace("before PlayerList/moveToWorld(EntityPlayer, boolean)/less_than", "before PlayerList/moveToWorld(EntityPlayer, boolean)/plus", """
                worldserver1.getChunkProvider().addTicket(TicketType.POST_TELEPORT, new ChunkCoordIntPair(location.getBlockX() >> 4, location.getBlockZ() >> 4), 1, entityplayer.getId()); // Paper
                entityplayer1.forceCheckHighPriority(); // Player
                while (avoidSuffocation && !worldserver1.getCubes(entityplayer1) && entityplayer1.locY() < 256.0D) {
        """);
        source.insert("after PlayerList/moveToWorld(EntityPlayer, boolean)/block [11/12]", """
                // CraftBukkit start
                WorldData worlddata = worldserver1.getWorldData();
                entityplayer1.playerConnection.sendPacket(new PacketPlayOutRespawn(worldserver1.getDimensionManager(), worldserver1.getDimensionKey(), BiomeManager.a(worldserver1.getSeed()), entityplayer1.playerInteractManager.getGameMode(), entityplayer1.playerInteractManager.c(), worldserver1.isDebugWorld(), worldserver1.isFlatWorld(), flag));
                entityplayer1.playerConnection.sendPacket(new PacketPlayOutViewDistance(worldserver1.getChunkProvider().playerChunkMap.getLoadViewDistance())); // Spigot // Paper - no-tick view distance
                entityplayer1.spawnIn(worldserver1);
                entityplayer1.dead = false;
                entityplayer1.playerConnection.teleport(new Location(worldserver1.getWorld(), entityplayer1.locX(), entityplayer1.locY(), entityplayer1.locZ(), entityplayer1.yaw, entityplayer1.pitch));
                entityplayer1.setSneaking(false);
        """);
        source.replace("before PlayerList/moveToWorld(EntityPlayer, boolean)/worlddata", "before PlayerList/moveToWorld(EntityPlayer, boolean)/call v", """
                // entityplayer1.playerConnection.a(entityplayer1.locX(), entityplayer1.locY(), entityplayer1.locZ(), entityplayer1.yaw, entityplayer1.pitch);
        """);
        source.replace("before PlayerList/moveToWorld(EntityPlayer, boolean)/call addPlayerRespawn", "before PlayerList/moveToWorld(EntityPlayer, boolean)/call setHealth", """
                if (!entityplayer.playerConnection.isDisconnected()) {
                    worldserver1.addPlayerRespawn(entityplayer1);
                    this.players.add(entityplayer1);
                    this.playersByName.put(entityplayer1.getName().toLowerCase(java.util.Locale.ROOT), entityplayer1); // Spigot
                    this.j.put(entityplayer1.getUniqueID(), entityplayer1);
                }
                // entityplayer1.syncInventory();
        """);
        source.replace("after PlayerList/moveToWorld(EntityPlayer, boolean)/call setHealth", "after PlayerList/moveToWorld(EntityPlayer, boolean)/call getX", """
                // Paper start - Fix SPIGOT-5989
                if (flag2 && !isLocAltered) {
                    IBlockData data = worldserver1.getType(blockposition);
                    worldserver1.setTypeAndData(blockposition, data.set(BlockRespawnAnchor.a, data.get(BlockRespawnAnchor.a) - 1), 3);
                    entityplayer1.playerConnection.sendPacket(new PacketPlayOutNamedSoundEffect(SoundEffects.BLOCK_RESPAWN_ANCHOR_DEPLETE, SoundCategory.BLOCKS, (double) location.getX(), (double) location.getY(), (double) location.getZ(), 1.0F, 1.0F));
                // Paper end
                }
                // Added from changeDimension
                updateClient(entityplayer); // Update health, etc...
                entityplayer.updateAbilities();
                for (Object o1 : entityplayer.getEffects()) {
                    MobEffect mobEffect = (MobEffect) o1;
                    entityplayer.playerConnection.sendPacket(new PacketPlayOutEntityEffect(entityplayer.getId(), mobEffect));
        """);
        source.insert("before PlayerList/moveToWorld(EntityPlayer, boolean)/return", """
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
        source.insert("head PlayerList/a(EntityPlayer, int)", """
                // Paper start - add recalculatePermissions parameter
                this.sendPlayerOperatorStatus(entityplayer, i, true);
            }
            public void sendPlayerOperatorStatus(EntityPlayer entityplayer, int i, boolean recalculatePermissions) {
                // Paper end
        """);
        source.insert("before PlayerList/a(EntityPlayer, int)/call a", """
                if (recalculatePermissions) { // Paper
                entityplayer.getBukkitEntity().recalculatePermissions(); // CraftBukkit
        """);
        source.insert("tail PlayerList/a(EntityPlayer, int)", """
                } // Paper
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
                        loginEvent.disallow(PlayerLoginEvent.Result.KICK_WHITELIST, PaperAdventure.LEGACY_SECTION_UXRC.deserialize(event.getKickMessage() == null ? org.spigotmc.SpigotConfig.whitelistMessage : event.getKickMessage()));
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
        source.replace("head PlayerList/sendPacketNearby(EntityHuman, double, double, double, double, ResourceKey<World>, Packet<?>)", "after PlayerList/sendPacketNearby(EntityHuman, double, double, double, double, ResourceKey<World>, Packet<?>)/call get", """
                WorldServer world = null;
                if (entityhuman != null && entityhuman.world instanceof WorldServer) {
                    world = (WorldServer) entityhuman.world;
                }
        """);
        source.replace("before PlayerList/sendPacketNearby(EntityHuman, double, double, double, double, ResourceKey<World>, Packet<?>)/equal_to", "before PlayerList/sendPacketNearby(EntityHuman, double, double, double, double, ResourceKey<World>, Packet<?>)/d4", """
                // Paper start
                if (world == null) {
                    world = server.getWorldServer(resourcekey);
                }
                PlayerChunkMap chunkMap = world != null ? world.getChunkProvider().playerChunkMap : null;
                Object[] backingSet;
                if (chunkMap == null) {
                    // Really shouldn't happen...
                    backingSet = world != null ? world.players.toArray() : players.toArray();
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
                    //if (entityhuman != null && entityhuman instanceof EntityPlayer && !entityplayer.getBukkitEntity().canSee(((EntityPlayer) entityhuman).getBukkitEntity())) { // Paper
                       //continue; // Paper
                    //} // Paper
                    // CraftBukkit end

                    if (entityplayer != entityhuman && entityplayer.world.getDimensionKey() == resourcekey && (!(entityhuman instanceof EntityPlayer) || entityplayer.getBukkitEntity().canSee(((EntityPlayer) entityhuman).getBukkitEntity()))) { // Paper
        """);
        source.insert("head PlayerList/savePlayers()", """
                // Paper start - incremental player saving
                savePlayers(null);
            }
            public void savePlayers(Integer interval) {
                MCUtil.ensureMain("Save Players" , () -> { // Paper - Ensure main
                MinecraftTimings.savePlayers.startTiming(); // Paper
                int numSaved = 0;
                long now = MinecraftServer.currentTick;
        """);
        source.replace("after PlayerList/savePlayers()/i", "after PlayerList/savePlayers()/call get", """
                    EntityPlayer entityplayer = this.players.get(i);
                    if (interval == null || now - entityplayer.lastSave >= interval) {
                        this.savePlayerFile(entityplayer);
                        if (interval != null && ++numSaved <= com.destroystokyo.paper.PaperConfig.maxPlayerAutoSavePerTick) { break; }
                    }
                    // Paper end
        """);
        source.replace("after PlayerList/savePlayers()/for_loop", "tail PlayerList/savePlayers()", """
                MinecraftTimings.savePlayers.stopTiming(); // Paper
                return null; }); // Paper - ensure main
        """);
        source.replace("head PlayerList/a(EntityPlayer, WorldServer)", "after PlayerList/a(EntityPlayer, WorldServer)/call E", """
                WorldBorder worldborder = entityplayer.world.getWorldBorder(); // CraftBukkit
        """);
        source.replace("after PlayerList/a(EntityPlayer, WorldServer)/parenthesized", "after PlayerList/a(EntityPlayer, WorldServer)/call b", """
                    // CraftBukkit start - handle player weather
                    // entityplayer.playerConnection.sendPacket(new PacketPlayOutGameStateChange(PacketPlayOutGameStateChange.b, 0.0F));
                    // entityplayer.playerConnection.sendPacket(new PacketPlayOutGameStateChange(PacketPlayOutGameStateChange.h, worldserver.d(1.0F)));
                    // entityplayer.playerConnection.sendPacket(new PacketPlayOutGameStateChange(PacketPlayOutGameStateChange.i, worldserver.b(1.0F)));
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
                entityplayer.playerConnection.sendPacket(new PacketPlayOutGameStateChange(PacketPlayOutGameStateChange.l, immediateRespawn));
                // CraftBukkit end
        """);
        source.insert("head PlayerList/setHasWhitelist(boolean)", """
                new com.destroystokyo.paper.event.server.WhitelistToggleEvent(flag).callEvent();
        """);
        source.replace("before PlayerList/a(EntityPlayer, EntityPlayer, WorldServer)/call b", "tail PlayerList/a(EntityPlayer, EntityPlayer, WorldServer)", """
                entityplayer.playerInteractManager.b(worldserver.worldDataServer.getGameType()); // CraftBukkit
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
                    if (isRestarting) player.playerConnection.disconnect(org.spigotmc.SpigotConfig.restartMessage, org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN); else // Paper - kick event cause (cause is never used here)
                    player.playerConnection.disconnect(this.server.server.shutdownMessage(), org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN); // CraftBukkit - add custom shutdown message // Paper - Adventure & KickEventCause (cause is never used here)
        """);
        source.insert("after PlayerList/shutdown()/for_loop", """
                // CraftBukkit end
        """);
        source.insert("tail PlayerList/shutdown()", """
                // Paper start - Remove collideRule team if it exists
                if (this.collideRuleTeamName != null) {
                    final Scoreboard scoreboard = this.getServer().getWorldServer(World.OVERWORLD).getScoreboard();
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
                    sendMessage(component, ChatMessageType.SYSTEM, SystemUtils.b);
                }
            }
            // CraftBukkit end
        """);
        source.replace("before PlayerList/sendMessage(IChatBaseComponent, ChatMessageType, UUID)/call sendAll", "tail PlayerList/sendMessage(IChatBaseComponent, ChatMessageType, UUID)", """
                // CraftBukkit start - we run this through our processor first so we can get web links etc
                this.sendAll(new PacketPlayOutChat(CraftChatMessage.fixComponent(ichatbasecomponent), chatmessagetype, uuid));
                // CraftBukkit end
        """);
        source.replace("before PlayerList/getStatisticManager(EntityHuman)", "after PlayerList/getStatisticManager(EntityHuman)/call get", """
            public void sendMessage(IChatBaseComponent ichatbasecomponent) {
                this.sendMessage(ichatbasecomponent, ChatMessageType.SYSTEM, SystemUtils.b);
            }

            // CraftBukkit start
            public ServerStatisticManager getStatisticManager(EntityPlayer entityhuman) {
                ServerStatisticManager serverstatisticmanager = entityhuman.getStatisticManager();
                return serverstatisticmanager == null ? getStatisticManager(entityhuman.getUniqueID(), entityhuman.getDisplayName().getString()) : serverstatisticmanager;
            }

            public ServerStatisticManager getStatisticManager(UUID uuid, String displayName) {
                EntityPlayer entityhuman = this.getPlayer(uuid);
                ServerStatisticManager serverstatisticmanager = entityhuman == null ? null : (ServerStatisticManager) entityhuman.getStatisticManager();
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
        source.insert("after PlayerList/reload()/call getAdvancementData", """
                }*/

                for (EntityPlayer player : players) {
                    player.getAdvancementData().a(this.server.getAdvancementData());
                    player.getAdvancementData().b(player); // CraftBukkit - trigger immediate flush of advancements
        """);
        source.insert("after PlayerList/reload()/block [2/3]", """
                // CraftBukkit end
        """);
    }
}
