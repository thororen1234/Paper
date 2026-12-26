package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class PlayerListEdits {

    private PlayerListEdits() {
    }

    public static void broadcastToWorld(final Source source, final String location) {
        source.insert(location, """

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
    }

    public static void changeDimension(final Source source) {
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
    }

    public static void checkLogin(final Source source) {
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
    }

    public static void detectRenamedPlayers(final Source source) {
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
    }

    public static void handleDimensionChange(final Source source) {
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
    }

    public static void handleDisconnect(final Source source) {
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
    }

    public static void repositionLegacyEntity(final Source source) {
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
    }

    public static void splitWorldTransfer(final Source source) {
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
    }
}
