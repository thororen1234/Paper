package io.papermc.paper.transforms.net.minecraft.server.network.config;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PrepareSpawnTask implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PrepareSpawnTask/<init>(MinecraftServer, NameAndId)/server", """
            // Paper start - passthrough profile and packet listener
            private final com.mojang.authlib.GameProfile profile;
            private final net.minecraft.server.network.ServerConfigurationPacketListenerImpl listener;
            private boolean newPlayer;

            public PrepareSpawnTask(final MinecraftServer server, final com.mojang.authlib.GameProfile profile, final net.minecraft.server.network.ServerConfigurationPacketListenerImpl listener) {
                this.profile = profile;
                this.listener = listener;
                // Paper end - passthrough profile and packet listener
        """);
        source.replace("before PrepareSpawnTask/<init>(MinecraftServer, NameAndId)/use nameAndId", "after PrepareSpawnTask/<init>(MinecraftServer, NameAndId)/call getLevelLoadListener", """
                this.nameAndId = new net.minecraft.server.players.NameAndId(profile); // Paper - passthrough profile and packet listener - create from profile
                this.loadListener = LevelLoadListener.noop(); // Paper - per level load listener - this is already a no-op on dedicated server, but we moved it to Level
        """);
        source.insert("before PrepareSpawnTask/start(Consumer<Packet<?>>)/call read", """
                    // Paper start - move logic in Entity to here, to use bukkit supplied world UUID & reset to main world spawn if no valid world is found
                    this.newPlayer = loadedData.isEmpty(); // New players don't have saved data!
                    net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> resourceKey = null; // Paper
                    boolean[] invalidPlayerWorld = {false};
                    bukkitData: if (loadedData.isPresent()) {
                        // The main way for bukkit worlds to store the world is the world UUID despite mojang adding custom worlds
                        final org.bukkit.World bWorld;
                        final ValueInput playerData = loadedData.get();
                        // TODO maybe convert this to a codec and use compoundTag#read, we need silent variants of that method first.
                        final Optional<Long> worldUUIDMost = playerData.getLong("WorldUUIDMost");
                        final Optional<Long> worldUUIDLeast = playerData.getLong("WorldUUIDLeast");
                        final java.util.Optional<String> worldName = playerData.getString("world");
                        if (worldUUIDMost.isPresent() && worldUUIDLeast.isPresent()) {
                            bWorld = org.bukkit.Bukkit.getServer().getWorld(new java.util.UUID(worldUUIDMost.get(), worldUUIDLeast.get()));
                        } else if (worldName.isPresent()) { // Paper - legacy bukkit world name
                            bWorld = org.bukkit.Bukkit.getServer().getWorld(worldName.get());
                        } else {
                            break bukkitData; // if neither of the bukkit data points exist, proceed to the vanilla migration section
                        }
                        if (bWorld != null) {
                            resourceKey = ((org.bukkit.craftbukkit.CraftWorld) bWorld).getHandle().dimension();
                        } else {
                            resourceKey = net.minecraft.world.level.Level.OVERWORLD;
                            invalidPlayerWorld[0] = true;
                        }
                    }
        """);
        source.replace("PrepareSpawnTask/start(Consumer<Packet<?>>)/spawnLevel", """
                    if (resourceKey == null) { // only run the vanilla logic if we haven't found a world from the bukkit data
                        // Below is the vanilla way of getting the dimension, this is for migration from vanilla servers
                        resourceKey = loadedPosition.dimension().orElse(null);
                    }
                    ServerLevel spawnDataLevel = this.server.getLevel(respawnData.dimension());
                    if (spawnDataLevel == null) {
                        spawnDataLevel = this.server.overworld();
                    }
                    ServerLevel spawnLevel;
                    if (resourceKey == null) {
                        spawnLevel = spawnDataLevel;
                    } else {
                        spawnLevel = this.server.getLevel(resourceKey);
                        if (spawnLevel == null) {
                            LOGGER.warn("Unknown respawn dimension {}, defaulting to overworld", resourceKey);
                            spawnLevel = spawnDataLevel;
                        }
                    }
                    final ServerLevel finalSpawnLevel = spawnLevel;
        """);
        source.replace("PrepareSpawnTask/start(Consumer<Packet<?>>)/call pos", """
                        .orElseGet(() -> PlayerSpawnFinder.findSpawn(finalSpawnLevel, respawnData.pos()));
                    // Paper end - move logic in Entity to here, to use bukkit supplied world UUID & reset to main world spawn if no valid world is found
        """);
        source.replace("before PrepareSpawnTask/Preparing/spawnLevel", "after PrepareSpawnTask/Preparing/spawnAngle", """
                private ServerLevel spawnLevel; // Paper - remove final
                private CompletableFuture<Vec3> spawnPosition; // Paper - remove final
                private Vec2 spawnAngle; // Paper - remove final
        """);
        source.replace("PrepareSpawnTask/Preparing/chunkLoadCounter", """
                private @Nullable CompletableFuture<org.bukkit.Location> eventFuture; // Paper
                private final ChunkLoadCounter chunkLoadCounter = new ca.spottedleaf.moonrise.patches.chunk_system.MoonriseChunkLoadCounter(); // Paper - rewrite chunk system
        """);
        source.replace("before PrepareSpawnTask/Preparing/tick()/call containing", "after PrepareSpawnTask/Preparing/tick()/call getChunkSource", """
                        // Paper start - PlayerSpawnLocationEvent
                        if (this.eventFuture == null && org.spigotmc.event.player.PlayerSpawnLocationEvent.getHandlerList().getRegisteredListeners().length != 0) {
                            ServerPlayer player;
                            if (PrepareSpawnTask.this.listener.connection.savedPlayerForLegacyEvents != null) {
                                player = PrepareSpawnTask.this.listener.connection.savedPlayerForLegacyEvents;
                            } else {
                                player = new ServerPlayer(
                                    PrepareSpawnTask.this.server,
                                    PrepareSpawnTask.this.server.overworld(),
                                    PrepareSpawnTask.this.profile,
                                    net.minecraft.server.level.ClientInformation.createDefault()
                                );
                                PrepareSpawnTask.this.listener.connection.savedPlayerForLegacyEvents = player;
                            }
                            org.spigotmc.event.player.PlayerSpawnLocationEvent ev = new org.spigotmc.event.player.PlayerSpawnLocationEvent(
                                player.getBukkitEntity(),
                                org.bukkit.craftbukkit.util.CraftLocation.toBukkit(spawnPosition, this.spawnLevel, this.spawnAngle.x, this.spawnAngle.y)
        """);
        source.insert("before PrepareSpawnTask/Preparing/tick()/call start", """
                            ev.callEvent();
                            spawnPosition = io.papermc.paper.util.MCUtil.toVec3(ev.getSpawnLocation());
                            if (ev.getSpawnLocation().getWorld() != null) this.spawnLevel = ((org.bukkit.craftbukkit.CraftWorld) ev.getSpawnLocation().getWorld()).getHandle();
                            this.spawnPosition = CompletableFuture.completedFuture(spawnPosition);
                            this.spawnAngle = new Vec2(ev.getSpawnLocation().getYaw(), ev.getSpawnLocation().getPitch());
                        }

                        if (this.eventFuture == null && io.papermc.paper.event.player.AsyncPlayerSpawnLocationEvent.getHandlerList().getRegisteredListeners().length != 0) {
                            final Vec3 spawnPositionFinal = spawnPosition;
                            this.eventFuture = CompletableFuture.supplyAsync(() -> {
                                io.papermc.paper.event.player.AsyncPlayerSpawnLocationEvent ev = new io.papermc.paper.event.player.AsyncPlayerSpawnLocationEvent(
                                    PrepareSpawnTask.this.listener.paperConnection,
                                    org.bukkit.craftbukkit.util.CraftLocation.toBukkit(spawnPositionFinal, this.spawnLevel, this.spawnAngle.x, this.spawnAngle.y),
                                    PrepareSpawnTask.this.newPlayer
                                );
                                ev.callEvent();
                                return ev.getSpawnLocation();
                            }, io.papermc.paper.connection.PaperConfigurationTask.CONFIGURATION_POOL);
                        }
                        if (this.eventFuture != null) {
                            if (!this.eventFuture.isDone()) {
                                return null;
                            }
                            org.bukkit.Location location = this.eventFuture.join();
                            spawnPosition = io.papermc.paper.util.MCUtil.toVec3(location);
                            this.spawnLevel = ((org.bukkit.craftbukkit.CraftWorld) location.getWorld()).getHandle();
                            this.spawnPosition = CompletableFuture.completedFuture(spawnPosition);
                            this.spawnAngle = new Vec2(location.getYaw(), location.getPitch());
                        }
                        // Paper end - PlayerSpawnLocationEvent
                        ChunkPos spawnChunk = ChunkPos.containing(BlockPos.containing(spawnPosition));
                        this.chunkLoadFuture = ((ca.spottedleaf.moonrise.patches.chunk_system.MoonriseChunkLoadCounter)this.chunkLoadCounter).trackLoadWithRadius(this.spawnLevel, spawnChunk, 3, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, ca.spottedleaf.concurrentutil.util.Priority.HIGH, () -> { Preparing.this.spawnLevel.getChunkSource().addTicketWithRadius(TicketType.PLAYER_SPAWN, spawnChunk, 3); }); // Paper - rewrite chunk system
        """);
        source.replace("PrepareSpawnTask/Ready/spawn(Connection, CommonListenerCookie)/call gameProfile", """
                    // Paper start - configuration api - possibly use legacy saved server player instance
                    ServerPlayer player;
                    if (connection.savedPlayerForLegacyEvents != null) {
                        player = connection.savedPlayerForLegacyEvents;
                        connection.savedPlayerForLegacyEvents = null;
                        // Update the existing instance
                        player.gameProfile = cookie.gameProfile();
                        player.updateOptionsNoEvents(cookie.clientInformation());
                        player.setServerLevel(this.spawnLevel);
                    } else {
                        player = new ServerPlayer(PrepareSpawnTask.this.server, this.spawnLevel, cookie.gameProfile(), cookie.clientInformation());
                    }
                    // Paper end - configuration api - possibly use legacy saved server player instance
                    PrepareSpawnTask.this.listener.paperConnection.applyPendingEntityId(player); // Paper - internal entity id api - possibly override player network id if plugins used internal API to configure it.
        """);
        source.insert("before PrepareSpawnTask/Ready/spawn(Connection, CommonListenerCookie)/call create", """
                            // CraftBukkit start
                            .map(tag -> {
                                org.bukkit.craftbukkit.entity.CraftPlayer craftPlayer = player.getBukkitEntity();
                                // Only update first played if it is older than the one we have
                                long modified = new java.io.File(PrepareSpawnTask.this.server.getPlayerList().playerIo.getPlayerDir(), player.getStringUUID() + ".dat").lastModified();
                                if (modified < craftPlayer.getFirstPlayed()) {
                                    craftPlayer.setFirstPlayed(modified);
                                }
                                return tag;
                            })
                            // CraftBukkit end
        """);
        source.insert("before PrepareSpawnTask/Ready/spawn(Connection, CommonListenerCookie)/call snapTo", """
                        // CraftBukkit start - Better rename detection
                        if (input.isPresent()) {
                            player.lastKnownName = input.flatMap(t -> t.child("bukkit")).flatMap(t -> t.getString("lastKnownName")).orElse(null);
                        }
                        // CraftBukkit end - Better rename detection
                        // Paper start - Entity#getEntitySpawnReason
                        if (input.isEmpty()) {
                            player.spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT; // set Player SpawnReason to DEFAULT on first login
                        }
                        // Paper end - Entity#getEntitySpawnReason
        """);
    }
}
