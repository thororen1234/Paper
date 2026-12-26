package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerGamePacketListenerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ServerGamePacketListenerImpl", """
        // CraftBukkit start
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        import net.minecraft.world.inventory.Slot;
        import net.minecraft.world.phys.HitResult;
        import org.bukkit.Location;
        import org.bukkit.NamespacedKey;
        import org.bukkit.craftbukkit.entity.CraftEntity;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.craftbukkit.util.CraftLocation;
        import org.bukkit.event.Event;
        import org.bukkit.event.block.Action;
        import org.bukkit.event.inventory.ClickType;
        import org.bukkit.event.inventory.CraftItemEvent;
        import org.bukkit.event.inventory.InventoryAction;
        import org.bukkit.event.inventory.InventoryClickEvent;
        import org.bukkit.event.inventory.InventoryCreativeEvent;
        import org.bukkit.event.inventory.InventoryType.SlotType;
        import org.bukkit.event.inventory.SmithItemEvent;
        import org.bukkit.event.player.PlayerCommandPreprocessEvent;
        import org.bukkit.event.player.PlayerInputEvent;
        import org.bukkit.event.player.PlayerInteractAtEntityEvent;
        import org.bukkit.event.player.PlayerItemHeldEvent;
        import org.bukkit.event.player.PlayerMoveEvent;
        import org.bukkit.event.player.PlayerRespawnEvent.RespawnReason;
        import org.bukkit.event.player.PlayerSwapHandItemsEvent;
        import org.bukkit.event.player.PlayerTeleportEvent;
        import org.bukkit.event.player.PlayerToggleFlightEvent;
        import org.bukkit.event.player.PlayerToggleSprintEvent;
        // CraftBukkit end

        """);
        source.insert("before ServerGamePacketListenerImpl/firstGoodX", """
            private final TickThrottler tabSpamThrottler = new TickThrottler(io.papermc.paper.configuration.GlobalConfiguration.get().spamLimiter.tabSpamIncrement, io.papermc.paper.configuration.GlobalConfiguration.get().spamLimiter.tabSpamLimit); // Paper - configurable tab spam limits
            private final TickThrottler recipeSpamPackets = new TickThrottler(io.papermc.paper.configuration.GlobalConfiguration.get().spamLimiter.recipeSpamIncrement, io.papermc.paper.configuration.GlobalConfiguration.get().spamLimiter.recipeSpamLimit);
        """);
        source.insert("before ServerGamePacketListenerImpl/chatSession", """
            // CraftBukkit start - add fields
            private int lastTick = MinecraftServer.currentTick;
            private int allowedPlayerTicks = 1;
            private int lastDropTick = MinecraftServer.currentTick;
            private int lastBookTick = MinecraftServer.currentTick;
            private int dropCount = 0;

            private boolean hasMoved = false;
            private double lastPosX = Double.MAX_VALUE;
            private double lastPosY = Double.MAX_VALUE;
            private double lastPosZ = Double.MAX_VALUE;
            private float lastYRot = Float.MAX_VALUE;
            private float lastXRot = Float.MAX_VALUE;
            private boolean justTeleported = false;
            // CraftBukkit end
        """);
        source.insert("before ServerGamePacketListenerImpl/signedMessageDecoder", """
            private boolean hasLoggedExpiry = false; // Paper - Prevent causing expired keys from impacting new joins
        """);
        source.insert("after ServerGamePacketListenerImpl/vehiclePositionLastResetAt", """
            private static final int MAX_SIGN_LINE_LENGTH = Integer.getInteger("Paper.maxSignLength", 80); // Paper - Limit client sign length
            private final io.papermc.paper.event.packet.ClientTickEndEvent tickEndEvent; // Paper - add client tick end event
            public final io.papermc.paper.connection.PaperPlayerGameConnection playerGameConnection; // Paper
        """);
        source.replace("ServerGamePacketListenerImpl/<init>(MinecraftServer, Connection, ServerPlayer, CommonListenerCookie)/new FutureChain", """
                this.chatMessageChain = new FutureChain(server.chatExecutor); // CraftBukkit - async chat
        """);
        source.insert("after ServerGamePacketListenerImpl/<init>(MinecraftServer, Connection, ServerPlayer, CommonListenerCookie)/new ServerCommandSuggestionsProvider", """
                this.tickEndEvent = new io.papermc.paper.event.packet.ClientTickEndEvent(player.getBukkitEntity()); // Paper - add client tick end event
                this.playerGameConnection = new io.papermc.paper.connection.PaperPlayerGameConnection(this); // Paper
            }

            // Paper start - configuration phase API
            @Override
            public io.papermc.paper.connection.PlayerCommonConnection getApiConnection() {
                return this.playerGameConnection;
            }

            @Override
            public net.kyori.adventure.audience.Audience getAudience() {
                return this.getCraftPlayer();
        """);
        source.insert("after ServerGamePacketListenerImpl/<init>(MinecraftServer, Connection, ServerPlayer, CommonListenerCookie)", """
            // Paper end - configuration phase API
        """);
        source.insert("before ServerGamePacketListenerImpl/tick()/long_literal", """
                    this.tabSpamThrottler.tick(); // Paper - configurable tab spam limits
                    this.recipeSpamPackets.tick(); // Paper - auto recipe limit
        """);
        source.replace("ServerGamePacketListenerImpl/tick()/call disconnect", """
                        this.disconnect(Component.translatable("multiplayer.disconnect.idling"), org.bukkit.event.player.PlayerKickEvent.Cause.IDLING); // Paper - kick event cause
        """);
        source.replace("before ServerGamePacketListenerImpl/tickPlayer()/call warn [1/2]", "after ServerGamePacketListenerImpl/tickPlayer()/call disconnect [1/2]", """
                        // LOGGER.warn("{} was kicked for floating too long!", this.player.getPlainTextName()); // Paper - Logging moved to net.minecraft.server.network.ServerCommonPacketListenerImpl.disconnect()
                        this.disconnect(io.papermc.paper.configuration.GlobalConfiguration.get().messages.kick.flyingPlayer, org.bukkit.event.player.PlayerKickEvent.Cause.FLYING_PLAYER); // Paper - use configurable kick message & kick event cause
        """);
        source.replace("before ServerGamePacketListenerImpl/tickPlayer()/call warn [2/2]", "after ServerGamePacketListenerImpl/tickPlayer()/call disconnect [2/2]", """
                            // LOGGER.warn("{} was kicked for floating a vehicle too long!", this.player.getPlainTextName()); // Paper - Logging moved to net.minecraft.server.network.ServerCommonPacketListenerImpl.disconnect()
                            this.disconnect(io.papermc.paper.configuration.GlobalConfiguration.get().messages.kick.flyingVehicle, org.bukkit.event.player.PlayerKickEvent.Cause.FLYING_VEHICLE); // Paper - use configurable kick message & kick event cause
        """);
        source.insert("before ServerGamePacketListenerImpl/tickPlayer()/return [3/3]", """
                // Paper start - Prevent causing expired keys from impacting new joins
                if (!this.hasLoggedExpiry && this.chatSession != null && this.chatSession.profilePublicKey().data().hasExpired()) {
                    LOGGER.info("Player profile key for {} has expired!", this.player.getPlainTextName());
                    this.hasLoggedExpiry = true;
                }
                // Paper end - Prevent causing expired keys from impacting new joins
        """);
        source.insert("before ServerGamePacketListenerImpl/handlePlayerInput(ServerboundPlayerInputPacket)/call setLastClientInput", """
                // CraftBukkit start
                if (!packet.input().equals(this.player.getLastClientInput())) {
                    PlayerInputEvent event = new PlayerInputEvent(this.player.getBukkitEntity(), new org.bukkit.craftbukkit.CraftInput(packet.input()));
                    this.cserver.getPluginManager().callEvent(event);
                }
                // CraftBukkit end
                // Paper start - PlayerToggleSneakEvent
                net.minecraft.world.entity.player.Input lastInput = this.player.getLastClientInput();
                if (lastInput.shift() != packet.input().shift()) {
                    // Has sneak changed
                    org.bukkit.event.player.PlayerToggleSneakEvent event = new org.bukkit.event.player.PlayerToggleSneakEvent(this.getCraftPlayer(), packet.input().shift());
                    this.cserver.getPluginManager().callEvent(event);

                    // Technically the player input and the flag is desynced, but this is previous behavior.. so should be fine?
                    if (!event.isCancelled() && this.hasClientLoaded()) {
                        // Only set the shift key status if the shift input has changed and the event has not been cancelled
                        this.player.setShiftKeyDown(packet.input().shift());
                    }
                }
                // Paper end - PlayerToggleSneakEvent
        """);
        source.replace("ServerGamePacketListenerImpl/handlePlayerInput(ServerboundPlayerInputPacket)/call shift", """
                    // this.player.setShiftKeyDown(packet.input().shift()); // Paper - move up and only set if event is not cancelled.
        """);
        source.insert("after ServerGamePacketListenerImpl/handlePlayerInput(ServerboundPlayerInputPacket)/if", """
                // Paper start - Add option to make parrots stay
                if (packet.input().shift() && this.player.level().paperConfig().entities.behavior.parrotsAreUnaffectedByPlayerMovement) {
                    this.player.removeEntitiesOnShoulder();
                }
                // Paper end - Add option to make parrots stay

        """);
        source.replace("ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/call disconnect", """
                    this.disconnect(Component.translatable("multiplayer.disconnect.invalid_vehicle_movement"), org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_VEHICLE_MOVEMENT); // Paper - kick event cause
        """);
        source.insert("before ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/equal_to", """
                    // Paper start - Don't allow vehicle movement from players while teleporting
                    if (this.awaitingPositionFromClient != null || this.player.isImmobile() || vehicle.isRemoved()) {
                        return;
                    }
                    // Paper end - Don't allow vehicle movement from players while teleporting
        """);
        source.insert("before ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/oldX", """
                        // CraftBukkit - store current player position
                        float startYRot = this.player.getYRot();
                        float startXRot = this.player.getXRot();
                        double startX = this.player.getX();
                        double startY = this.player.getY();
                        double startZ = this.player.getZ();
                        // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/call isSingleplayerOwner", """
                            // Paper start - fix large move vectors killing the server
                            double currDeltaX = targetX - oldX;
                            double currDeltaY = targetY - oldY;
                            double currDeltaZ = targetZ - oldZ;
                            movedDist = Math.max(movedDist, (currDeltaX * currDeltaX + currDeltaY * currDeltaY + currDeltaZ * currDeltaZ) - 1);
                            double otherFieldX = targetX - this.vehicleLastGoodX;
                            double otherFieldY = targetY - this.vehicleLastGoodY;
                            double otherFieldZ = targetZ - this.vehicleLastGoodZ;
                            movedDist = Math.max(movedDist, (otherFieldX * otherFieldX + otherFieldY * otherFieldY + otherFieldZ * otherFieldZ) - 1);
                            // Paper end - fix large move vectors killing the server

                            this.allowedPlayerTicks += (System.currentTimeMillis() / 50) - this.lastTick;
                            this.allowedPlayerTicks = Math.max(this.allowedPlayerTicks, 1);
                            this.lastTick = (int) (System.currentTimeMillis() / 50);

                            ++this.receivedMovePacketCount;
                            int i = this.receivedMovePacketCount - this.knownMovePacketCount;
                            if (i > Math.max(this.allowedPlayerTicks, 5)) {
                                ServerGamePacketListenerImpl.LOGGER.debug(this.player.getScoreboardName() + " is sending move packets too frequently (" + i + " packets since last tick)");
                                i = 1;
                            }

                            if (movedDist > 0) {
                                this.allowedPlayerTicks -= 1;
                            } else {
                                this.allowedPlayerTicks = 20;
                            }
                            double speed;
                            if (this.player.getAbilities().flying) {
                                speed = this.player.getAbilities().getFlyingSpeed() * 20f;
                            } else {
                                speed = this.player.getAbilities().getWalkingSpeed() * 10f;
                            }
                            speed *= 2f; // TODO: Get the speed of the vehicle instead of the player

                            // Paper start - Prevent moving into unloaded chunks
                            if (this.player.level().paperConfig().chunks.preventMovingIntoUnloadedChunks && (
                                !level.areChunksLoadedForMove(this.player.getBoundingBox().expandTowards(new Vec3(targetX, targetY, targetZ).subtract(this.player.position()))) ||
                                    !level.areChunksLoadedForMove(vehicle.getBoundingBox().expandTowards(new Vec3(targetX, targetY, targetZ).subtract(vehicle.position())))
                            )) {
                                this.connection.send(ClientboundMoveVehiclePacket.fromEntity(vehicle));
                                return;
                            }
                            // Paper end - Prevent moving into unloaded chunks
                            if (movedDist - expectedDist > Math.max(100.0, Mth.square(org.spigotmc.SpigotConfig.movedTooQuicklyMultiplier * (float) i * speed)) && !this.isSingleplayerOwner()) {
                                // CraftBukkit end
            """);
        } else {
            source.replace("ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/call isSingleplayerOwner", """
                            // Paper start - fix large move vectors killing the server
                            double currDeltaX = targetX - oldX;
                            double currDeltaY = targetY - oldY;
                            double currDeltaZ = targetZ - oldZ;
                            double singleMoveDist = (currDeltaX * currDeltaX + currDeltaY * currDeltaY + currDeltaZ * currDeltaZ) - 1;
                            double otherFieldX = targetX - this.vehicleLastGoodX;
                            double otherFieldY = targetY - this.vehicleLastGoodY;
                            double otherFieldZ = targetZ - this.vehicleLastGoodZ;
                            singleMoveDist = Math.max(singleMoveDist, (otherFieldX * otherFieldX + otherFieldY * otherFieldY + otherFieldZ * otherFieldZ) - 1);
                            movedDist = Math.max(movedDist, singleMoveDist);
                            // Paper end - fix large move vectors killing the server

                            this.allowedPlayerTicks += (System.currentTimeMillis() / 50) - this.lastTick;
                            this.allowedPlayerTicks = Math.max(this.allowedPlayerTicks, 1);
                            this.lastTick = (int) (System.currentTimeMillis() / 50);

                            ++this.receivedMovePacketCount;
                            int i = this.receivedMovePacketCount - this.knownMovePacketCount;
                            if (i > Math.max(this.allowedPlayerTicks, 5)) {
                                ServerGamePacketListenerImpl.LOGGER.debug(this.player.getScoreboardName() + " is sending move packets too frequently (" + i + " packets since last tick)");
                                i = 1;
                            }

                            if (movedDist > 0) {
                                this.allowedPlayerTicks -= 1;
                            } else {
                                this.allowedPlayerTicks = 20;
                            }
                            double speed;
                            if (this.player.getAbilities().flying) {
                                speed = this.player.getAbilities().getFlyingSpeed() * 20f;
                            } else {
                                speed = this.player.getAbilities().getWalkingSpeed() * 10f;
                            }
                            speed *= 2f; // TODO: Get the speed of the vehicle instead of the player

                            // Paper start - Prevent moving into unloaded chunks
                            if (this.player.level().paperConfig().chunks.preventMovingIntoUnloadedChunks && (
                                !level.areChunksLoadedForMove(this.player.getBoundingBox().expandTowards(new Vec3(targetX, targetY, targetZ).subtract(this.player.position()))) ||
                                    !level.areChunksLoadedForMove(vehicle.getBoundingBox().expandTowards(new Vec3(targetX, targetY, targetZ).subtract(vehicle.position())))
                            )) {
                                this.connection.send(ClientboundMoveVehiclePacket.fromEntity(vehicle));
                                return;
                            }
                            // Paper end - Prevent moving into unloaded chunks
                            if ((movedDist - expectedDist > Math.max(100.0, Mth.square(io.papermc.paper.configuration.GlobalConfiguration.get().anticheat.movedTooQuicklyMultiplier * (float) i * speed))
                                || singleMoveDist - expectedDist > Math.max(100.0, Mth.square(io.papermc.paper.configuration.GlobalConfiguration.get().anticheat.movedTooQuicklyMultiplier * Math.min(i, 5) * speed))) // Paper - don't scale single moves with saved up packets
                                && !this.isSingleplayerOwner()) {
                                // CraftBukkit end
            """);
        }
        source.replace("after ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/call getBoundingBox", "before ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/vehicleRestsOnSomething", """
                        xDist = targetX - this.vehicleLastGoodX; // Paper - diff on change, used for checking large move vectors above
                        yDist = targetY - this.vehicleLastGoodY; // Paper - diff on change, used for checking large move vectors above
                        zDist = targetZ - this.vehicleLastGoodZ; // Paper - diff on change, used for checking large move vectors above
        """);
        source.insert("before ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/oyDist", """
                        final boolean didCollide = targetX != vehicle.getX() || targetY != vehicle.getY() || targetZ != vehicle.getZ(); // Paper - needed here as the difference in Y can be reset - also note: this is only a guess at whether collisions took place, floating point errors can make this true when it shouldn't be...
        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/greater_than [3/4]", """
                            if (movedDist > org.spigotmc.SpigotConfig.movedWronglyThreshold) { // Spigot
            """);
        } else {
            source.replace("ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/greater_than [3/4]", """
                            if (movedDist > io.papermc.paper.configuration.GlobalConfiguration.get().anticheat.movedWronglyThreshold) { // Spigot
            """);
        }
        source.replace("ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/call noCollision", """
                        // Paper start - optimise out extra getCubes
                        boolean teleportBack = fail;
                        if (!teleportBack) {
                            // note: only call after setLocation, or else getBoundingBox is wrong
                            final AABB newBox = vehicle.getBoundingBox();
                            if (didCollide || !oldAABB.equals(newBox)) {
                                teleportBack = this.hasNewCollision(level, vehicle, oldAABB, newBox);
                            } // else: no collision at all detected, why do we care?
                        }
                        if (teleportBack) {
                        // Paper end - optimise out extra getCubes
        """);
        source.insert("before ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/call getChunkSource", """
                        // CraftBukkit start - fire PlayerMoveEvent TODO: this should be removed.
                        this.player.absSnapTo(targetX, targetY, targetZ, this.player.getYRot(), this.player.getXRot()); // Paper - TODO: This breaks alot of stuff
                        org.bukkit.entity.Player player = this.getCraftPlayer();
                        if (!this.hasMoved) {
                            this.lastPosX = startX;
                            this.lastPosY = startY;
                            this.lastPosZ = startZ;
                            this.lastYRot = startYRot;
                            this.lastXRot = startXRot;
                            this.hasMoved = true;
                        }
                        Location from = new Location(player.getWorld(), this.lastPosX, this.lastPosY, this.lastPosZ, this.lastYRot, this.lastXRot); // Get the Players previous Event location.
                        Location to = new Location(player.getWorld(), targetX, targetY, targetZ, targetYRot, targetXRot);

                        // Prevent 40 event-calls for less than a single pixel of movement >.>
                        double delta = Mth.square(this.lastPosX - to.getX()) + Mth.square(this.lastPosY - to.getY()) + Mth.square(this.lastPosZ - to.getZ());
                        float deltaAngle = Math.abs(Mth.wrapDegrees(this.lastYRot - to.getYaw())) + Math.abs(this.lastXRot - to.getPitch());

                        if ((delta > 1.0F / 256 || deltaAngle > 10.0F) && !this.player.isImmobile()) {
                            this.lastPosX = to.getX();
                            this.lastPosY = to.getY();
                            this.lastPosZ = to.getZ();
                            this.lastYRot = to.getYaw();
                            this.lastXRot = to.getPitch();

                            Location oldTo = to.clone();
                            PlayerMoveEvent event = new PlayerMoveEvent(player, from, to);
                            this.cserver.getPluginManager().callEvent(event);

                            // If the event is cancelled we move the player back to their old location.
                            if (event.isCancelled()) {
                                this.internalTeleport(from);
                                return;
                            }

                            // If a Plugin has changed the To destination then we teleport the Player
                            // there to avoid any 'Moved wrongly' or 'Moved too quickly' errors.
                            // We only do this if the Event was not cancelled.
                            if (!oldTo.equals(event.getTo()) && !event.isCancelled()) {
                                this.player.getBukkitEntity().teleport(event.getTo(), PlayerTeleportEvent.TeleportCause.PLUGIN);
                                return;
                            }

                            // Check to see if the Players Location has some how changed during the call of the event.
                            // This can happen due to a plugin teleporting the player instead of using .setTo()
                            if (!from.equals(this.getCraftPlayer().getLocation()) && this.justTeleported) {
                                this.justTeleported = false;
                                return;
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("before ServerGamePacketListenerImpl/noBlocksAround(Entity)/call inflate", "after ServerGamePacketListenerImpl/noBlocksAround(Entity)/call level", """
                // Paper start - stop using streams, this is already a known fixed problem in Entity#move
                final AABB box = entity.getBoundingBox().inflate(0.0625).expandTowards(0.0, -0.55, 0.0);
                final int minX = Mth.floor(box.minX);
                final int minY = Mth.floor(box.minY);
                final int minZ = Mth.floor(box.minZ);
                final int maxX = Mth.floor(box.maxX);
                final int maxY = Mth.floor(box.maxY);
                final int maxZ = Mth.floor(box.maxZ);

                final Level level = entity.level();
                final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

                for (int y = minY; y <= maxY; ++y) {
                    for (int z = minZ; z <= maxZ; ++z) {
                        for (int x = minX; x <= maxX; ++x) {
                            pos.set(x, y, z);
                            final BlockState blockState = level.getBlockStateIfLoaded(pos);
                            if (blockState != null && !blockState.isAir()) {
                                return false;
                            }
                        }
                    }
                }

                return true;
                // Paper end - stop using streams, this is already a known fixed problem in Entity#move
        """);
        source.replace("ServerGamePacketListenerImpl/handleAcceptTeleportPacket(ServerboundAcceptTeleportationPacket)/call disconnect", """
                        this.disconnect(Component.translatable("multiplayer.disconnect.invalid_player_movement"), org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PLAYER_MOVEMENT); // Paper - kick event cause
        """);
        if (source.version().equals("26.4.1")) {
            source.insert("before ServerGamePacketListenerImpl/handleAcceptTeleportPacket(ServerboundAcceptTeleportationPacket)/call handlePlayerPositionChange", """
                        // Paper start - match handleMovePlayer initial tick guard
                        if (this.tickCount == 0) {
                            this.resetPosition();
                        }
                        // Paper end - match handleMovePlayer initial tick guard
            """);
        }
        source.replace("ServerGamePacketListenerImpl/handleAcceptPlayerLoad(ServerboundPlayerLoadedPacket)/call markClientLoaded", """
                this.markClientLoaded(false); // Paper - Add PlayerLoadedWorldEvent
        """);
        source.insert("before ServerGamePacketListenerImpl/handleBundleItemSelectedPacket(ServerboundSelectBundleItemPacket)/call slotId", """
                CraftEventFactory.callPlayerBundleItemSelectEvent(this.player, packet.slotId(), packet.selectedItemIndex()); // Paper - PlayerBundleItemSelectEvent
        """);
        source.insert("before ServerGamePacketListenerImpl/handleRecipeBookChangeSettingsPacket(ServerboundRecipeBookChangeSettingsPacket)/call isOpen", """
                CraftEventFactory.callRecipeBookSettingsEvent(this.player, packet.getBookType(), packet.isOpen(), packet.isFiltering()); // CraftBukkit
        """);
        source.insert("before ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)", """
            // Paper start - AsyncTabCompleteEvent
            private static final java.util.concurrent.ExecutorService TAB_COMPLETE_EXECUTOR = java.util.concurrent.Executors.newFixedThreadPool(4,
                new com.google.common.util.concurrent.ThreadFactoryBuilder().setDaemon(true).setNameFormat("Async Tab Complete Thread - #%d").setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(MinecraftServer.LOGGER)).build());
            // Paper end - AsyncTabCompleteEvent

        """);
        if (source.version().equals("26.3")) {
            source.insert("before ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/call id", """
                    // Paper start - throttle tab completions
                    if (!this.tabSpamThrottler.isIncrementAndUnderThreshold() && !this.server.getPlayerList().isOp(this.player.nameAndId()) && !this.server.isSingleplayerOwner(this.player.nameAndId())) {
                        this.disconnectAsync(Component.translatable("disconnect.spam"), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM);
                        return;
                    }
                    if (org.spigotmc.SpigotConfig.tabComplete < 0) {
                        return;
                    }
                    final int index;
                    if (packet.command().length() > 64 && ((index = packet.command().indexOf(' ')) == -1 || index >= 64)) {
                        this.disconnectAsync(Component.translatable("disconnect.spam"), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM);
                        return;
                    }
                    // Paper end - throttle tab completions
                    // Paper start - AsyncTabCompleteEvent
                    TAB_COMPLETE_EXECUTOR.execute(() -> callAndHandleAsyncTabCompleteEvent(packet));
                }
                public void callAndHandleAsyncTabCompleteEvent(final ServerboundCommandSuggestionPacket packet) {
                    final com.destroystokyo.paper.event.server.AsyncTabCompleteEvent event = new com.destroystokyo.paper.event.server.AsyncTabCompleteEvent(
                        this.getCraftPlayer(), packet.command(), true, null
                    );
                    event.callEvent();
                    final List<com.destroystokyo.paper.event.server.AsyncTabCompleteEvent.Completion> completions = event.isCancelled()
                        ? com.google.common.collect.ImmutableList.of()
                        : event.completions();
                    // If the event isn't handled, we can assume that we have no completions, and so we'll ask the server
                    if (!event.isHandled()) {
                        if (event.isCancelled()) {
                            return;
                        }

                        this.sendServerSuggestions(packet); // This method will schedule work onto the main thread.
                    } else if (!completions.isEmpty()) {
                        // Handle non-recoverable exceptions
                        com.mojang.brigadier.StringReader reader = new com.mojang.brigadier.StringReader(packet.command());
                        if (reader.canRead() && reader.peek() == '/') {
                            reader.skip();
                        }

                        CommandDispatcher<CommandSourceStack> dispatcher = server.getCommands().getDispatcher();
                        ParseResults<CommandSourceStack> parse = dispatcher.parse(reader, this.player.createCommandSourceStack());
                        if (!parse.getExceptions().isEmpty()
                            && parse.getExceptions().values().stream().anyMatch(e -> e instanceof io.papermc.paper.brigadier.TagParseCommandSyntaxException)) {
                            this.player.connection.disconnect(Component.translatable("disconnect.spam"), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM);
                            return;
                        }

                        final com.mojang.brigadier.suggestion.SuggestionsBuilder builder0 = new com.mojang.brigadier.suggestion.SuggestionsBuilder(packet.command(), packet.command().length());
                        final com.mojang.brigadier.suggestion.SuggestionsBuilder builder = builder0.createOffset(builder0.getInput().lastIndexOf(' ') + 1);
                        for (final com.destroystokyo.paper.event.server.AsyncTabCompleteEvent.Completion completion : completions) {
                            final Integer intSuggestion = com.google.common.primitives.Ints.tryParse(completion.suggestion());
                            if (intSuggestion != null) {
                                builder.suggest(intSuggestion, PaperAdventure.asVanilla(completion.tooltip()));
                            } else {
                                builder.suggest(completion.suggestion(), PaperAdventure.asVanilla(completion.tooltip()));
                            }
                        }
                        com.mojang.brigadier.suggestion.Suggestions suggestions = builder.buildFuture().join();
                        com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent suggestEvent = new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent(this.getCraftPlayer(), suggestions, packet.command());
                        if (suggestEvent.callEvent() && !suggestEvent.getSuggestions().isEmpty()) { // prevents [<args>] from showing for plugins with nothing more to offer
                            this.connection.send(new ClientboundCommandSuggestionsPacket(
                                packet.id(), ServerCommandSuggestionsProvider.limitSuggestionCount(suggestEvent.getSuggestions())
                            ));
                        }
                    }
                }
                public void sendServerSuggestions(final ServerboundCommandSuggestionPacket packet) {
                    // Paper end - Async TabComplete Event
            """);
        } else {
            source.insert("before ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/call id", """
                    // Paper start - throttle tab completions
                    if (!this.tabSpamThrottler.isIncrementAndUnderThreshold() && !this.server.getPlayerList().isOp(this.player.nameAndId()) && !this.server.isSingleplayerOwner(this.player.nameAndId())) {
                        this.disconnectAsync(Component.translatable("disconnect.spam"), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM);
                        return;
                    }
                    if (!io.papermc.paper.configuration.GlobalConfiguration.get().commands.tabCompletion) {
                        return;
                    }
                    final int index;
                    if (packet.command().length() > 64 && ((index = packet.command().indexOf(' ')) == -1 || index >= 64)) {
                        this.disconnectAsync(Component.translatable("disconnect.spam"), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM);
                        return;
                    }
                    // Paper end - throttle tab completions
                    // Paper start - AsyncTabCompleteEvent
                    TAB_COMPLETE_EXECUTOR.execute(() -> callAndHandleAsyncTabCompleteEvent(packet));
                }
                public void callAndHandleAsyncTabCompleteEvent(final ServerboundCommandSuggestionPacket packet) {
                    final com.destroystokyo.paper.event.server.AsyncTabCompleteEvent event = new com.destroystokyo.paper.event.server.AsyncTabCompleteEvent(
                        this.getCraftPlayer(), packet.command(), true, null
                    );
                    event.callEvent();
                    final List<com.destroystokyo.paper.event.server.AsyncTabCompleteEvent.Completion> completions = event.isCancelled()
                        ? com.google.common.collect.ImmutableList.of()
                        : event.completions();
                    // If the event isn't handled, we can assume that we have no completions, and so we'll ask the server
                    if (!event.isHandled()) {
                        if (event.isCancelled()) {
                            return;
                        }

                        this.sendServerSuggestions(packet); // This method will schedule work onto the main thread.
                    } else if (!completions.isEmpty()) {
                        // Handle non-recoverable exceptions
                        com.mojang.brigadier.StringReader reader = new com.mojang.brigadier.StringReader(packet.command());
                        if (reader.canRead() && reader.peek() == '/') {
                            reader.skip();
                        }

                        ParseBox dispatcher = server.getCommands().parseBox();
                        final net.minecraft.commands.ParseBox.Result parse = dispatcher.parse(reader, net.minecraft.commands.ParseContext.of(player));
                        if (!parse.parseResults.getExceptions().isEmpty()
                            && parse.parseResults.getExceptions().values().stream().anyMatch(e -> e instanceof io.papermc.paper.brigadier.TagParseCommandSyntaxException)) {
                            this.player.connection.disconnect(Component.translatable("disconnect.spam"), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM);
                            return;
                        }

                        final com.mojang.brigadier.suggestion.SuggestionsBuilder builder0 = new com.mojang.brigadier.suggestion.SuggestionsBuilder(packet.command(), packet.command().length());
                        final com.mojang.brigadier.suggestion.SuggestionsBuilder builder = builder0.createOffset(builder0.getInput().lastIndexOf(' ') + 1);
                        for (final com.destroystokyo.paper.event.server.AsyncTabCompleteEvent.Completion completion : completions) {
                            final Integer intSuggestion = com.google.common.primitives.Ints.tryParse(completion.suggestion());
                            if (intSuggestion != null) {
                                builder.suggest(intSuggestion, PaperAdventure.asVanilla(completion.tooltip()));
                            } else {
                                builder.suggest(completion.suggestion(), PaperAdventure.asVanilla(completion.tooltip()));
                            }
                        }
                        com.mojang.brigadier.suggestion.Suggestions suggestions = builder.buildFuture().join();
                        com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent suggestEvent = new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent(this.getCraftPlayer(), suggestions, packet.command());
                        if (suggestEvent.callEvent() && !suggestEvent.getSuggestions().isEmpty()) { // prevents [<args>] from showing for plugins with nothing more to offer
                            this.connection.send(new ClientboundCommandSuggestionsPacket(
                                packet.id(), ServerCommandSuggestionsProvider.limitSuggestionCount(suggestEvent.getSuggestions())
                            ));
                        }
                    }
                }
                public void sendServerSuggestions(final ServerboundCommandSuggestionPacket packet) {
                    // Paper end - Async TabComplete Event
            """);
        }
        source.replace("ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/call send", """
                    .thenAccept(suggestions -> {
                        // Paper start
                        com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent suggestEvent = new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent(this.getCraftPlayer(), suggestions, packet.command());
                        if (suggestEvent.callEvent() && !suggestEvent.getSuggestions().isEmpty()) { // prevents [<args>] from showing for plugins with nothing more to offer
                            this.send(new ClientboundCommandSuggestionsPacket(clientId, ServerCommandSuggestionsProvider.limitSuggestionCount(suggestEvent.getSuggestions())));
                        }
                        // Paper end
                    });
        """);
        source.replace("ServerGamePacketListenerImpl/handleSetCommandBlock(ServerboundSetCommandBlockPacket)/call canUseGameMasterBlocks", """
                if (!this.player.canUseGameMasterBlocks() && (!this.player.isCreative() || !this.player.getBukkitEntity().hasPermission("minecraft.commandblock"))) { // Paper - command block permission
        """);
        source.replace("ServerGamePacketListenerImpl/handleSetCommandMinecart(ServerboundSetCommandMinecartPacket)/call canUseGameMasterBlocks", """
                if (!this.player.canUseGameMasterBlocks() && (!this.player.isCreative() || !this.player.getBukkitEntity().hasPermission("minecraft.commandblock"))) { // Paper - command block permission
        """);
        source.replace("ServerGamePacketListenerImpl/handlePickItemFromBlock(ServerboundPickItemFromBlockPacket)/use includeData [2/2]", """
                            if (includeData && this.player.getBukkitEntity().hasPermission("minecraft.nbt.copy")) { // Spigot
        """);
        source.replace("ServerGamePacketListenerImpl/handlePickItemFromBlock(ServerboundPickItemFromBlockPacket)/call tryPickItem", """
                            this.tryPickItem(itemStack, pos, null, packet.includeData()); // Paper - Extend PlayerPickItemEvent API
        """);
        source.replace("ServerGamePacketListenerImpl/handlePickItemFromEntity(ServerboundPickItemFromEntityPacket)/call tryPickItem", """
                        this.tryPickItem(itemStack, null, entity, packet.includeData()); // Paper - Extend PlayerPickItemEvent API
        """);
        source.replace("ServerGamePacketListenerImpl/tryPickItem(ItemStack)/itemStack", """
            private void tryPickItem(ItemStack itemStack, @Nullable BlockPos blockPos, @Nullable Entity entity, boolean includeData) { // Paper - Extend PlayerPickItemEvent API
        """);
        source.insert("before ServerGamePacketListenerImpl/tryPickItem(ItemStack)/not_equal_to", """
                    // Paper start - Add PlayerPickItemEvent
                    final org.bukkit.inventory.ItemStack bukkitItem = CraftItemStack.asBukkitCopy(itemStack);
                    final int sourceSlot = slotWithExistingItem;
                    final int targetSlot = Inventory.isHotbarSlot(sourceSlot) ? sourceSlot : inventory.getSuitableHotbarSlot();
                    final org.bukkit.entity.Player bukkitPlayer = this.player.getBukkitEntity();
                    final io.papermc.paper.event.player.PlayerPickItemEvent event = entity != null
                        ? new io.papermc.paper.event.player.PlayerPickEntityEvent(bukkitPlayer, entity.getBukkitEntity(), bukkitItem, includeData, targetSlot, sourceSlot)
                        : new io.papermc.paper.event.player.PlayerPickBlockEvent(bukkitPlayer, org.bukkit.craftbukkit.block.CraftBlock.at(this.player.level(), blockPos), bukkitItem, includeData, targetSlot, sourceSlot);
                    if (!event.callEvent()) {
                        return;
                    }
                    slotWithExistingItem = event.getSourceSlot();
                    // Paper end - Add PlayerPickItemEvent
        """);
        source.replace("before ServerGamePacketListenerImpl/tryPickItem(ItemStack)/call isHotbarSlot", "after ServerGamePacketListenerImpl/tryPickItem(ItemStack)/call setSelectedSlot", """
                        if (Inventory.isHotbarSlot(slotWithExistingItem) && Inventory.isHotbarSlot(event.getTargetSlot())) { // Paper - Add PlayerPickItemEvent
                            inventory.setSelectedSlot(event.getTargetSlot()); // Paper - Add PlayerPickItemEvent
        """);
        source.replace("ServerGamePacketListenerImpl/tryPickItem(ItemStack)/call pickSlot", """
                            inventory.pickSlot(slotWithExistingItem, event.getTargetSlot()); // Paper - Add PlayerPickItemEvent
        """);
        source.replace("ServerGamePacketListenerImpl/tryPickItem(ItemStack)/call addAndPickItem", """
                        inventory.addAndPickItem(itemStack, event.getTargetSlot()); // Paper - Add PlayerPickItemEvent
        """);
        source.insert("after ServerGamePacketListenerImpl/tryPickItem(ItemStack)/call broadcastChanges", """
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) this.player.detectEquipmentUpdates(); // Paper - Force update attributes.
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("ServerGamePacketListenerImpl/handleRenameItem(ServerboundRenameItemPacket)/call stillValid", """
                        if (!menu.stillValidWithApi(this.player)) { // Paper - InventoryViewBuilder#validator
            """);
            source.replace("ServerGamePacketListenerImpl/handleSetBeaconPacket(ServerboundSetBeaconPacket)/call stillValid", """
                        if (!this.player.containerMenu.stillValidWithApi(this.player)) { // Paper - InventoryViewBuilder#validator
            """);
        }
        source.replace("ServerGamePacketListenerImpl/handleSetBeaconPacket(ServerboundSetBeaconPacket)/call disconnect", """
                        this.disconnect(Component.translatable("multiplayer.disconnect.generic"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // Paper - kick event cause
        """);
        source.replace("ServerGamePacketListenerImpl/handleSetGameRule(ServerboundSetGameRulePacket)/call permissions", """
                if (!this.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER) && !this.player.getBukkitEntity().hasPermission("minecraft.command.gamerule")) { // Paper - add permission check
        """);
        source.replace("ServerGamePacketListenerImpl/setGameRuleValue(GameRules, GameRule<T>, String)/call set", """
                    parsedValue = org.bukkit.craftbukkit.event.CraftEventFactory.handleGameRuleSet(rule, parsedValue, this.player.level(), this.player.getBukkitEntity()).value(); // Paper - per-world game rules and event
        """);
        if (source.version().equals("26.3")) {
            source.insert("before ServerGamePacketListenerImpl/handleSelectTrade(ServerboundSelectTradePacket)/call stillValid", """
                        // CraftBukkit start
                        final org.bukkit.event.inventory.TradeSelectEvent tradeSelectEvent = CraftEventFactory.callTradeSelectEvent(selection, menu);
                        if (tradeSelectEvent.isCancelled()) {
                            this.player.containerMenu.sendAllDataToRemote();
                            return;
                        }
                        // CraftBukkit end
            """);
        } else {
            source.replace("ServerGamePacketListenerImpl/handleSelectTrade(ServerboundSelectTradePacket)/call stillValid", """
                        // CraftBukkit start
                        final org.bukkit.event.inventory.TradeSelectEvent tradeSelectEvent = CraftEventFactory.callTradeSelectEvent(selection, menu);
                        if (tradeSelectEvent.isCancelled()) {
                            this.player.containerMenu.sendAllDataToRemote();
                            return;
                        }
                        // CraftBukkit end
                        if (!menu.stillValidWithApi(this.player)) { // Paper - InventoryViewBuilder#validator
            """);
        }
        source.insert("before ServerGamePacketListenerImpl/handleEditBook(ServerboundEditBookPacket)/call slot", """
                // Paper start - Book size limits
                final io.papermc.paper.configuration.type.number.IntOr.Disabled pageMax = io.papermc.paper.configuration.GlobalConfiguration.get().itemValidation.bookSize.pageMax;
                if (!this.cserver.isPrimaryThread() && pageMax.enabled()) {
                    final List<String> pageList = packet.pages();
                    long byteTotal = 0;
                    final int maxBookPageSize = pageMax.intValue();
                    final double multiplier = Math.clamp(io.papermc.paper.configuration.GlobalConfiguration.get().itemValidation.bookSize.totalMultiplier, 0.3D, 1D);
                    long byteAllowed = maxBookPageSize;
                    for (final String page : pageList) {
                        final int byteLength = page.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
                        byteTotal += byteLength;
                        final int length = page.length();
                        int multiByteCharacters = 0;
                        if (byteLength != length) {
                            // Count the number of multi byte characters
                            for (final char c : page.toCharArray()) {
                                if (c > 127) {
                                    multiByteCharacters++;
                                }
                            }
                        }

                        // Allow pages with fewer characters to consume less of the allowed byte quota
                        byteAllowed += maxBookPageSize * Math.clamp((double) length / 255D, 0.1D, 1) * multiplier;

                        if (multiByteCharacters > 1) {
                            // Penalize multibyte characters
                            byteAllowed -= multiByteCharacters;
                        }
                    }

                    if (byteTotal > byteAllowed) {
                        ServerGamePacketListenerImpl.LOGGER.warn("{} tried to send a book too large. Book size: {} - Allowed: {} - Pages: {}", this.player.getScoreboardName(), byteTotal, byteAllowed, pageList.size());
                        this.disconnectAsync(Component.literal("Book too large!"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // Paper - kick event cause // Paper - add proper async disconnect
                        return;
                    }
                }
                // Paper end - Book size limits
                // CraftBukkit start
                if (this.lastBookTick + 20 > MinecraftServer.currentTick) {
                    this.disconnectAsync(Component.literal("Book edited too quickly!"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // Paper - kick event cause // Paper - add proper async disconnect
                    return;
                }
                this.lastBookTick = MinecraftServer.currentTick;
                // CraftBukkit end
        """);
        source.replace("ServerGamePacketListenerImpl/updateBookContents(List<FilteredText>, int)/call getItem", """
                // CraftBukkit start
                ItemStack handItem = this.player.getInventory().getItem(slot);
                ItemStack carried = handItem.copy();
                // CraftBukkit end
        """);
        source.insert("after ServerGamePacketListenerImpl/updateBookContents(List<FilteredText>, int)/call set", """
                    this.player.getInventory().setItem(slot, CraftEventFactory.handleEditBookEvent(this.player, slot, handItem, carried)); // CraftBukkit // Paper - Don't ignore result (see other callsite for handleEditBookEvent)
        """);
        source.replace("ServerGamePacketListenerImpl/signBook(FilteredText, List<FilteredText>, int)/call setItem", """
                    CraftEventFactory.handleEditBookEvent(this.player, slot, carried, writtenBook); // CraftBukkit
                    this.player.getInventory().setItem(slot, carried); // CraftBukkit - event factory updates the hand book
        """);
        source.replace("ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/call disconnect [1/2]", """
                    this.disconnect(Component.translatable("multiplayer.disconnect.invalid_player_movement"), org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PLAYER_MOVEMENT); // Paper - kick event cause
        """);
        source.replace("ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/call disconnect [2/2]", """
                            this.disconnect(Component.translatable("multiplayer.disconnect.invalid_player_movement"), org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PLAYER_MOVEMENT); // Paper - kick event cause
        """);
        source.replace("ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/logical_complement", """
                    if (!this.player.wonGame && !this.player.isImmobile()) { // CraftBukkit
        """);
        source.insert("before ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/block [3/18]", """
                    this.allowedPlayerTicks = 20; // CraftBukkit
        """);
        if (source.version().equals("26.3")) {
            source.insert("before ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/startX", """
                        // CraftBukkit - Make sure the move is valid but then reset it for plugins to modify
                        float startYRot = this.player.getYRot();
                        float startXRot = this.player.getXRot();
                        // CraftBukkit end
            """);
            source.insert("after ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/movedDist", """
                        // Paper start - fix large move vectors killing the server
                        double currDeltaX = targetX - startX;
                        double currDeltaY = targetY - startY;
                        double currDeltaZ = targetZ - startZ;
                        movedDist = Math.max(movedDist, (currDeltaX * currDeltaX + currDeltaY * currDeltaY + currDeltaZ * currDeltaZ) - 1);
                        double otherFieldX = targetX - this.lastGoodX;
                        double otherFieldY = targetY - this.lastGoodY;
                        double otherFieldZ = targetZ - this.lastGoodZ;
                        movedDist = Math.max(movedDist, (otherFieldX * otherFieldX + otherFieldY * otherFieldY + otherFieldZ * otherFieldZ) - 1);
                        // Paper end - fix large move vectors killing the server
            """);
        } else {
            source.insert("before ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/start", """
                        // CraftBukkit - Make sure the move is valid but then reset it for plugins to modify
                        float startYRot = this.player.getYRot();
                        float startXRot = this.player.getXRot();
                        // CraftBukkit end
            """);
            source.insert("after ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/movedDist", """
                        // Paper start - fix large move vectors killing the server
                        double currDeltaX = targetX - start.x();
                        double currDeltaY = targetY - start.y();
                        double currDeltaZ = targetZ - start.z();
                        double singleMoveDist = (currDeltaX * currDeltaX + currDeltaY * currDeltaY + currDeltaZ * currDeltaZ) - 1;
                        double otherFieldX = targetX - this.lastGoodX;
                        double otherFieldY = targetY - this.lastGoodY;
                        double otherFieldZ = targetZ - this.lastGoodZ;
                        singleMoveDist = Math.max(singleMoveDist, (otherFieldX * otherFieldX + otherFieldY * otherFieldY + otherFieldZ * otherFieldZ) - 1);
                        movedDist = Math.max(movedDist, singleMoveDist);
                        // Paper end - fix large move vectors killing the server
            """);
        }
        source.replace("ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/greater_than [2/6]", """
                            // CraftBukkit start - handle custom speeds and skipped ticks
                            this.allowedPlayerTicks += (System.currentTimeMillis() / 50) - this.lastTick;
                            this.allowedPlayerTicks = Math.max(this.allowedPlayerTicks, 1);
                            this.lastTick = (int) (System.currentTimeMillis() / 50);

                            if (deltaPackets > Math.max(this.allowedPlayerTicks, 5)) {
                            // CraftBukkit end - handle custom speeds and skipped ticks
        """);
        source.insert("after ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/if [5/14]", """
                            // CraftBukkit start - handle custom speeds and skipped ticks
                            if (startYRot != targetYRot | startXRot != targetXRot | movedDist > 0) {
                                this.allowedPlayerTicks -= 1;
                            } else {
                                this.allowedPlayerTicks = 20;
                            }
                            double speed;
                            if (this.player.getAbilities().flying) {
                                speed = this.player.getAbilities().getFlyingSpeed() * 20f;
                            } else {
                                speed = this.player.getAbilities().getWalkingSpeed() * 10f;
                            }
                            // Paper start - Prevent moving into unloaded chunks
                            if (this.player.level().paperConfig().chunks.preventMovingIntoUnloadedChunks && (this.player.getX() != targetX || this.player.getZ() != targetZ) && !level.areChunksLoadedForMove(this.player.getBoundingBox().expandTowards(new Vec3(targetX, targetY, targetZ).subtract(this.player.position())))) {
                                // Paper start - Add fail move event
                                io.papermc.paper.event.player.PlayerFailMoveEvent event = fireFailMove(io.papermc.paper.event.player.PlayerFailMoveEvent.FailReason.MOVED_INTO_UNLOADED_CHUNK,
                                    targetX, targetY, targetZ, targetYRot, targetXRot, false);
                                if (!event.isAllowed()) {
                                    this.internalTeleport(PositionMoveRotation.of(this.player), Collections.emptySet());
                                    return;
                                }
                                // Paper end - Add fail move event
                            }
                            // Paper end - Prevent moving into unloaded chunks
        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/use expectedDist", """
                                    if (movedDist - expectedDist > Math.max(metersPerTick, Mth.square(org.spigotmc.SpigotConfig.movedTooQuicklyMultiplier * (float) deltaPackets * speed))) { // CraftBukkit - moved to quickly multiplier
                                        // Paper start - Add fail move event
                                        io.papermc.paper.event.player.PlayerFailMoveEvent event = fireFailMove(io.papermc.paper.event.player.PlayerFailMoveEvent.FailReason.MOVED_TOO_QUICKLY,
                                            targetX, targetY, targetZ, targetYRot, targetXRot, true);
                                        if (!event.isAllowed()) {
                                        if (event.getLogWarning())
            """);
        } else {
            source.replace("ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/use expectedDist", """
                                    if (movedDist - expectedDist > Math.max(metersPerTick, Mth.square(io.papermc.paper.configuration.GlobalConfiguration.get().anticheat.movedTooQuicklyMultiplier * (float) deltaPackets * speed)) // CraftBukkit - moved to quickly multiplier
                                        || singleMoveDist - expectedDist > Math.max(metersPerTick, Mth.square(io.papermc.paper.configuration.GlobalConfiguration.get().anticheat.movedTooQuicklyMultiplier * Math.min(deltaPackets, 5) * speed))) { // Paper - don't scale single moves with saved up packets
                                        // Paper start - Add fail move event
                                        io.papermc.paper.event.player.PlayerFailMoveEvent event = fireFailMove(io.papermc.paper.event.player.PlayerFailMoveEvent.FailReason.MOVED_TOO_QUICKLY,
                                            targetX, targetY, targetZ, targetYRot, targetXRot, true);
                                        if (!event.isAllowed()) {
                                        if (event.getLogWarning())
            """);
        }
        source.insert("after ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/return", """
                                    }
                                    // Paper end - Add fail move event
        """);
        source.replace("before ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/call getBoundingBox", "before ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/movedUpwards", """
                        AABB oldAABB = this.player.getBoundingBox(); // Paper - diff on change, should be old AABB
                        xDist = targetX - this.lastGoodX; // Paper - diff on change, used for checking large move vectors above
                        yDist = targetY - this.lastGoodY; // Paper - diff on change, used for checking large move vectors above
                        zDist = targetZ - this.lastGoodZ; // Paper - diff on change, used for checking large move vectors above
        """);
        source.replace("ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/call jumpFromGround", """
                            // Paper start - Add PlayerJumpEvent
                            org.bukkit.entity.Player player = this.getCraftPlayer();
                            Location from = new Location(player.getWorld(), this.lastPosX, this.lastPosY, this.lastPosZ, this.lastYRot, this.lastXRot); // Get the Players previous Event location.
                            Location to = new Location(player.getWorld(), targetX, targetY, targetZ, targetYRot, targetXRot);

                            com.destroystokyo.paper.event.player.PlayerJumpEvent event = new com.destroystokyo.paper.event.player.PlayerJumpEvent(player, from, to);

                            if (event.callEvent()) {
                                this.player.jumpFromGround();
                            } else {
                                from = event.getFrom();
                                this.internalTeleport(new PositionMoveRotation(org.bukkit.craftbukkit.util.CraftLocation.toVec3(from), Vec3.ZERO, from.getYaw(), from.getPitch()), Collections.emptySet());
                                return;
                            }
                            // Paper end - Add PlayerJumpEvent
        """);
        if (source.version().equals("26.3")) {
            source.insert("before ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/oyDist", """
                            this.player.onGround = isOnGround; // CraftBukkit - SPIGOT-5810, SPIGOT-5835, SPIGOT-6828: reset by this.player.move
                            final boolean didCollide = targetX != this.player.getX() || targetY != this.player.getY() || targetZ != this.player.getZ(); // Paper - needed here as the difference in Y can be reset - also note: this is only a guess at whether collisions took place, floating point errors can make this true when it shouldn't be...
                            // Paper start - prevent position desync
                            if (this.awaitingPositionFromClient != null) {
                                return; // ... thanks Mojang for letting move calls teleport across dimensions.
                            }
                            // Paper end - prevent position desync
            """);
        } else {
            source.insert("after ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/new Vec3", """
                            this.player.onGround = isOnGround; // CraftBukkit - SPIGOT-5810, SPIGOT-5835, SPIGOT-6828: reset by this.player.move
                            final boolean didCollide = targetX != this.player.getX() || targetY != this.player.getY() || targetZ != this.player.getZ(); // Paper - needed here as the difference in Y can be reset - also note: this is only a guess at whether collisions took place, floating point errors can make this true when it shouldn't be...
                            // Paper start - prevent position desync
                            if (this.awaitingPositionFromClient != null) {
                                return; // ... thanks Mojang for letting move calls teleport across dimensions.
                            }
                            // Paper end - prevent position desync
            """);
        }
        source.replace("ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/fail", """
                        boolean movedWrongly = false; // Paper - Add fail move event; rename
        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/greater_than [6/6]", """
                                && movedDist > org.spigotmc.SpigotConfig.movedWronglyThreshold // Spigot
            """);
        } else {
            source.replace("ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/greater_than [6/6]", """
                                && movedDist > io.papermc.paper.configuration.GlobalConfiguration.get().anticheat.movedWronglyThreshold // Spigot
            """);
        }
        source.replace("ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/use fail [1/2]", """
                            // Paper start - Add fail move event
                            io.papermc.paper.event.player.PlayerFailMoveEvent event = fireFailMove(io.papermc.paper.event.player.PlayerFailMoveEvent.FailReason.MOVED_WRONGLY,
                                targetX, targetY, targetZ, targetYRot, targetXRot, true);
                            if (!event.isAllowed()) {
                                movedWrongly = true;
                                if (event.getLogWarning())
                            // Paper end - Add fail move event
        """);
        if (source.version().equals("26.3")) {
            source.insert("after ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/call warn [2/2]", """
                                } // Paper - Add fail move event
            """);
            source.replace("ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/parenthesized [12/15]", """
                            // Paper start - Add fail move event
                            // Paper start - optimise out extra getCubes
                            boolean allowMovement = this.player.noPhysics || this.player.isSleeping() || !movedWrongly;
                            this.player.absSnapTo(targetX, targetY, targetZ, targetYRot, targetXRot); // prevent desync by tping to the set position, dropped for unknown reasons by mojang
                            if (!this.player.noPhysics && !this.player.isSleeping() && allowMovement) {
                                final AABB newBox = this.player.getBoundingBox();
                                if (didCollide || !oldAABB.equals(newBox)) {
                                    // note: only call after setLocation, or else getBoundingBox is wrong
                                    allowMovement = !this.hasNewCollision(level, this.player, oldAABB, newBox);
                                } // else: no collision at all detected, why do we care?
                            }
                            // Paper end - optimise out extra getCubes
                            if (!allowMovement) {
                                io.papermc.paper.event.player.PlayerFailMoveEvent event = fireFailMove(io.papermc.paper.event.player.PlayerFailMoveEvent.FailReason.CLIPPED_INTO_BLOCK,
                                    targetX, targetY, targetZ, targetYRot, targetXRot, false);
                                if (event.isAllowed()) {
                                    allowMovement = true;
                                }
                            }
                            if (allowMovement) {
                                // Paper end - Add fail move event
                                // CraftBukkit start - fire PlayerMoveEvent
                                // Reset to old location first
                                this.player.absSnapTo(startX, startY, startZ, startYRot, startXRot);

                                org.bukkit.entity.Player player = this.getCraftPlayer();
                                if (!this.hasMoved) {
                                    this.lastPosX = startX;
                                    this.lastPosY = startY;
                                    this.lastPosZ = startZ;
                                    this.lastYRot = startYRot;
                                    this.lastXRot = startXRot;
                                    this.hasMoved = true;
                                }
                                Location from = new Location(player.getWorld(), this.lastPosX, this.lastPosY, this.lastPosZ, this.lastYRot, this.lastXRot); // Get the Players previous Event location.
                                Location to = new Location(player.getWorld(), targetX, targetY, targetZ, targetYRot, targetXRot);

                                // Prevent 40 event-calls for less than a single pixel of movement >.>
                                double delta = Mth.square(this.lastPosX - to.getX()) + Mth.square(this.lastPosY - to.getY()) + Mth.square(this.lastPosZ - to.getZ());
                                float deltaAngle = Math.abs(Mth.wrapDegrees(this.lastYRot - to.getYaw())) + Math.abs(this.lastXRot - to.getPitch());

                                if ((delta > 1.0F / 256 || deltaAngle > 10.0F) && !this.player.isImmobile()) {
                                    this.lastPosX = to.getX();
                                    this.lastPosY = to.getY();
                                    this.lastPosZ = to.getZ();
                                    this.lastYRot = to.getYaw();
                                    this.lastXRot = to.getPitch();

                                    Location oldTo = to.clone();
                                    PlayerMoveEvent event = new PlayerMoveEvent(player, from, to);
                                    this.cserver.getPluginManager().callEvent(event);

                                    // If the event is cancelled we move the player back to their old location.
                                    if (event.isCancelled()) {
                                        this.internalTeleport(from);
                                        return;
                                    }

                                    // If a Plugin has changed the To destination then we teleport the Player
                                    // there to avoid any 'Moved wrongly' or 'Moved too quickly' errors.
                                    // We only do this if the Event was not cancelled.
                                    if (!oldTo.equals(event.getTo()) && !event.isCancelled()) {
                                        this.player.getBukkitEntity().teleport(event.getTo(), PlayerTeleportEvent.TeleportCause.PLUGIN);
                                        return;
                                    }

                                    // Check to see if the Players Location has some how changed during the call of the event.
                                    // This can happen due to a plugin teleporting the player instead of using .setTo()
                                    if (!from.equals(this.getCraftPlayer().getLocation()) && this.justTeleported) {
                                        this.justTeleported = false;
                                        return;
                                    }
                                }
                                // Paper end
            """);
            source.replace("ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/call teleport [3/3]", """
                                this.internalTeleport(startX, startY, startZ, targetYRot, targetXRot); // CraftBukkit - SPIGOT-1807: Don't call teleport event, when the client thinks the player is falling, because the chunks are not loaded on the client yet.
            """);
        } else {
            source.insert("after ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/call warn [2/2]", """
                                } // Paper - Add fail move event
                            }

                            // Paper start - Add fail move event
                            // Paper start - optimise out extra getCubes
                            boolean allowMovement = this.player.noPhysics || this.player.isSleeping() || !movedWrongly;
                            this.player.absSnapTo(targetX, targetY, targetZ, targetYRot, targetXRot); // prevent desync by tping to the set position, dropped for unknown reasons by mojang
                            if (!this.player.noPhysics && !this.player.isSleeping() && allowMovement) {
                                final AABB newBox = this.player.getBoundingBox();
                                if (didCollide || !oldAABB.equals(newBox)) {
                                    // note: only call after setLocation, or else getBoundingBox is wrong
                                    allowMovement = !this.hasNewCollision(level, this.player, oldAABB, newBox);
                                } // else: no collision at all detected, why do we care?
            """);
            source.insert("after ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/if [11/14]", """
                            // Paper end - optimise out extra getCubes
                            if (!allowMovement) {
                                io.papermc.paper.event.player.PlayerFailMoveEvent event = fireFailMove(io.papermc.paper.event.player.PlayerFailMoveEvent.FailReason.CLIPPED_INTO_BLOCK,
                                    targetX, targetY, targetZ, targetYRot, targetXRot, false);
                                if (event.isAllowed()) {
                                    allowMovement = true;
                                }
                            }
                            if (allowMovement) {
                                // Paper end - Add fail move event
                                // CraftBukkit start - fire PlayerMoveEvent
                                // Reset to old location first
                                this.player.absSnapTo(start.x(), start.y(), start.z(), startYRot, startXRot);

                                org.bukkit.entity.Player player = this.getCraftPlayer();
                                if (!this.hasMoved) {
                                    this.lastPosX = start.x();
                                    this.lastPosY = start.y();
                                    this.lastPosZ = start.z();
                                    this.lastYRot = startYRot;
                                    this.lastXRot = startXRot;
                                    this.hasMoved = true;
                                }
                                Location from = new Location(player.getWorld(), this.lastPosX, this.lastPosY, this.lastPosZ, this.lastYRot, this.lastXRot); // Get the Players previous Event location.
                                Location to = new Location(player.getWorld(), targetX, targetY, targetZ, targetYRot, targetXRot);

                                // Prevent 40 event-calls for less than a single pixel of movement >.>
                                double delta = Mth.square(this.lastPosX - to.getX()) + Mth.square(this.lastPosY - to.getY()) + Mth.square(this.lastPosZ - to.getZ());
                                float deltaAngle = Math.abs(Mth.wrapDegrees(this.lastYRot - to.getYaw())) + Math.abs(this.lastXRot - to.getPitch());

                                if ((delta > 1.0F / 256 || deltaAngle > 10.0F) && !this.player.isImmobile()) {
                                    this.lastPosX = to.getX();
                                    this.lastPosY = to.getY();
                                    this.lastPosZ = to.getZ();
                                    this.lastYRot = to.getYaw();
                                    this.lastXRot = to.getPitch();

                                    Location oldTo = to.clone();
                                    PlayerMoveEvent event = new PlayerMoveEvent(player, from, to);
                                    this.cserver.getPluginManager().callEvent(event);

                                    // If the event is cancelled we move the player back to their old location.
                                    if (event.isCancelled()) {
                                        this.internalTeleport(from);
                                        return;
                                    }
            """);
            source.replace("ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/parenthesized [12/15]", """
                                    // If a Plugin has changed the To destination then we teleport the Player
                                    // there to avoid any 'Moved wrongly' or 'Moved too quickly' errors.
                                    // We only do this if the Event was not cancelled.
                                    if (!oldTo.equals(event.getTo()) && !event.isCancelled()) {
                                        this.player.getBukkitEntity().teleport(event.getTo(), PlayerTeleportEvent.TeleportCause.PLUGIN);
                                        return;
                                    }

                                    // Check to see if the Players Location has some how changed during the call of the event.
                                    // This can happen due to a plugin teleporting the player instead of using .setTo()
                                    if (!from.equals(this.getCraftPlayer().getLocation()) && this.justTeleported) {
                                        this.justTeleported = false;
                                        return;
                                    }
                                }
                                // Paper end
            """);
            source.replace("ServerGamePacketListenerImpl/handlePlayerPositionChange(double, double, double, float, float, boolean, boolean)/call teleport [3/3]", """
                                this.internalTeleport(start.x, start.y, start.z, targetYRot, targetXRot); // CraftBukkit - SPIGOT-1807: Don't call teleport event, when the client thinks the player is falling, because the chunks are not loaded on the client yet.
            """);
        }
        source.replace("ServerGamePacketListenerImpl/forceSendPlayerSupportBlocks()/call info", """
                    // LOGGER.info("Player {} standing on air - force-sending blocks below", this.player.getPlainTextName()); // Paper - Remove debug-like logging
        """);
        source.replace("ServerGamePacketListenerImpl/updateAwaitingTeleport()/minus", """
                    if (false && this.tickCount - this.awaitingTeleportTime > 20) { // Paper - this will greatly screw with clients with > 1000ms RTT
        """);
        source.insert("after ServerGamePacketListenerImpl/updateAwaitingTeleport()/if [2/2]", "            this.allowedPlayerTicks = 20; // CraftBukkit\n");
        source.insert("before ServerGamePacketListenerImpl/isEntityCollidingWithAnythingNew(LevelReader, Entity, AABB, double, double, double)", """
            // Paper start - optimise out extra getCubes
            private boolean hasNewCollision(final ServerLevel level, final Entity entity, final AABB oldBox, final AABB newBox) {
                final List<AABB> collisionsBB = new java.util.ArrayList<>();
                final List<VoxelShape> collisionsVoxel = new java.util.ArrayList<>();

                int flags = ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_FLAG_CHECK_BORDER;
                if (level.paperConfig().chunks.preventMovingIntoUnloadedChunks) {
                    flags |= ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_FLAG_COLLIDE_WITH_UNLOADED_CHUNKS;
                }
                final AABB deflatedNewBox = newBox.deflate(1.0E-5F);
                ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.getCollisions(
                    level, entity, deflatedNewBox, collisionsVoxel, collisionsBB,
                    flags,
                    null, null
                );

                final AABB deflatedOldBox = oldBox.deflate(1.0E-5F);
                for (int i = 0, len = collisionsBB.size(); i < len; ++i) {
                    final AABB box = collisionsBB.get(i);
                    if (!ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.voxelShapeIntersect(box, deflatedOldBox)) {
                        return true;
                    }
                }

                for (int i = 0, len = collisionsVoxel.size(); i < len; ++i) {
                    final VoxelShape voxel = collisionsVoxel.get(i);
                    if (!ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.voxelShapeIntersectNoEmpty(voxel, deflatedOldBox)) {
                        return true;
                    }
                }

                return false;
            }
            // Paper end - optimise out extra getCubes

        """);
        source.replace("ServerGamePacketListenerImpl/teleport(double, double, double, float, float)/call teleport", """
                // CraftBukkit start
                this.teleport(x, y, z, yRot, xRot, PlayerTeleportEvent.TeleportCause.UNKNOWN);
            }

            public boolean teleport(double x, double y, double z, float yRot, float xRot, PlayerTeleportEvent.TeleportCause cause) {
                return this.teleport(new PositionMoveRotation(new Vec3(x, y, z), Vec3.ZERO, yRot, xRot), Collections.emptySet(), cause);
                // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.insert("before ServerGamePacketListenerImpl/teleport(PositionMoveRotation, Set<Relative>)/access tickCount", """
                    // CraftBukkit start
                    this.teleport(destination, relatives, PlayerTeleportEvent.TeleportCause.UNKNOWN);
                }

                public boolean teleport(PositionMoveRotation destination, Set<Relative> relatives, PlayerTeleportEvent.TeleportCause cause) { // CraftBukkit - Return event status
                    org.bukkit.entity.Player player = this.getCraftPlayer();
                    Location from = player.getLocation();
                    PositionMoveRotation absolutePosition = PositionMoveRotation.calculateAbsolute(PositionMoveRotation.of(this.player), destination, relatives);
                    Location to = CraftLocation.toBukkit(absolutePosition.position(), this.player.level(), absolutePosition.yRot(), absolutePosition.xRot());
                    // SPIGOT-5171: Triggered on join
                    if (from.equals(to)) {
                        this.internalTeleport(destination, relatives);
                        return true; // CraftBukkit - Return event status
                    }

                    // Paper start - Teleport API
                    final Set<io.papermc.paper.entity.TeleportFlag.Relative> relativeFlags = java.util.EnumSet.noneOf(io.papermc.paper.entity.TeleportFlag.Relative.class);
                    for (final Relative relativeArgument : relatives) {
                        final io.papermc.paper.entity.TeleportFlag.Relative flag = org.bukkit.craftbukkit.entity.CraftEntity.deltaRelativeToAPI(relativeArgument);
                        if (flag != null) relativeFlags.add(flag);
                    }
                    PlayerTeleportEvent event = new PlayerTeleportEvent(player, from.clone(), to.clone(), cause, java.util.Set.copyOf(relativeFlags));
                    // Paper end - Teleport API
                    this.cserver.getPluginManager().callEvent(event);

                    if (event.isCancelled() || !to.equals(event.getTo())) {
                        relatives = Set.of(); // target pos is absolute
                        to = event.isCancelled() ? event.getFrom() : event.getTo();
                        destination = new PositionMoveRotation(CraftLocation.toVec3(to), Vec3.ZERO, to.getYaw(), to.getPitch());
                    }

                    this.internalTeleport(destination, relatives);
                    return !event.isCancelled(); // CraftBukkit - Return event status
                }

                public void internalTeleport(Location dest) {
                    this.internalTeleport(dest.getX(), dest.getY(), dest.getZ(), dest.getYaw(), dest.getPitch());
                }

                public void internalTeleport(double x, double y, double z, float yRot, float xRot) {
                    this.internalTeleport(new PositionMoveRotation(new Vec3(x, y, z), Vec3.ZERO, yRot, xRot), Collections.emptySet());
                }

                public void internalTeleport(PositionMoveRotation destination, Set<Relative> relatives) {
                    org.spigotmc.AsyncCatcher.catchOp("teleport"); // Paper
                    // Paper start - Prevent teleporting dead entities
                    if (this.player.isRemoved()) {
                        LOGGER.info("Attempt to teleport removed player {} restricted", this.player.getScoreboardName());
                        if (this.server.isDebugging()) io.papermc.paper.util.TraceUtil.dumpTraceForThread("Attempt to teleport removed player");
                        return;
                    }
                    // Paper end - Prevent teleporting dead entities
                    if (Float.isNaN(destination.yRot())) {
                        destination = new PositionMoveRotation(destination.position(), destination.deltaMovement(), 0, destination.xRot());
                    }
                    if (Float.isNaN(destination.xRot())) {
                        destination = new PositionMoveRotation(destination.position(), destination.deltaMovement(), destination.yRot(), 0);
                    }

                    this.justTeleported = true;
                    // CraftBukkit end
            """);
        } else {
            source.insert("before ServerGamePacketListenerImpl/teleport(PositionMoveRotation, Set<Relative>)/access tickCount", """
                    // CraftBukkit start
                    this.teleport(destination, relatives, PlayerTeleportEvent.TeleportCause.UNKNOWN);
                }

                public boolean teleport(PositionMoveRotation destination, Set<Relative> relatives, PlayerTeleportEvent.TeleportCause cause) { // CraftBukkit - Return event status
                    org.bukkit.entity.Player player = this.getCraftPlayer();
                    Location from = player.getLocation();
                    PositionMoveRotation absolutePosition = PositionMoveRotation.calculateAbsolute(PositionMoveRotation.of(this.player), destination, relatives);
                    Location to = CraftLocation.toBukkit(absolutePosition.position(), this.player.level(), absolutePosition.yRot(), absolutePosition.xRot());
                    // SPIGOT-5171: Triggered on join
                    if (from.equals(to)) {
                        this.internalTeleport(destination, relatives);
                        return true; // CraftBukkit - Return event status
                    }

                    // Paper start - Teleport API
                    PlayerTeleportEvent event = new PlayerTeleportEvent(player, from.clone(), to.clone(), cause, org.bukkit.craftbukkit.entity.CraftEntity.relativesToAPI(relatives));
                    // Paper end - Teleport API
                    this.cserver.getPluginManager().callEvent(event);

                    if (event.isCancelled() || !to.equals(event.getTo())) {
                        relatives = Set.of(); // target pos is absolute
                        to = event.isCancelled() ? event.getFrom() : event.getTo();
                        destination = new PositionMoveRotation(CraftLocation.toVec3(to), Vec3.ZERO, to.getYaw(), to.getPitch());
                    }

                    this.internalTeleport(destination, relatives);
                    return !event.isCancelled(); // CraftBukkit - Return event status
                }

                public void internalTeleport(Location dest) {
                    this.internalTeleport(dest.getX(), dest.getY(), dest.getZ(), dest.getYaw(), dest.getPitch());
                }

                public void internalTeleport(double x, double y, double z, float yRot, float xRot) {
                    this.internalTeleport(new PositionMoveRotation(new Vec3(x, y, z), Vec3.ZERO, yRot, xRot), Collections.emptySet());
                }

                public void internalTeleport(PositionMoveRotation destination, Set<Relative> relatives) {
                    org.spigotmc.AsyncCatcher.catchOp("teleport"); // Paper
                    // Paper start - Prevent teleporting dead entities
                    if (this.player.isRemoved()) {
                        LOGGER.info("Attempt to teleport removed player {} restricted", this.player.getScoreboardName());
                        if (this.server.isDebugging()) io.papermc.paper.util.TraceUtil.dumpTraceForThread("Attempt to teleport removed player");
                        return;
                    }
                    // Paper end - Prevent teleporting dead entities
                    if (Float.isNaN(destination.yRot())) {
                        destination = new PositionMoveRotation(destination.position(), destination.deltaMovement(), 0, destination.xRot());
                    }
                    if (Float.isNaN(destination.xRot())) {
                        destination = new PositionMoveRotation(destination.position(), destination.deltaMovement(), destination.yRot(), 0);
                    }

                    this.justTeleported = true;
                    // CraftBukkit end
            """);
            source.insert("before ServerGamePacketListenerImpl/teleport(PositionMoveRotation, Set<Relative>)/call position", """
                    // Paper start - Sync entity tracker on teleport - riders move with the player now, as on its next tick; their old chunk may stop ticking first
                    if (this.player.valid) { // not while changing level: a rider kept by a cancelled dismount is still in the old one
                        for (final net.minecraft.world.entity.Entity passenger : this.player.getIndirectPassengers()) {
                            passenger.getVehicle().positionRider(passenger);
                        }
                    }
                    // Paper end - Sync entity tracker on teleport
            """);
        }
        source.insert("before ServerGamePacketListenerImpl/teleport(PositionMoveRotation, Set<Relative>)/call of", """
                // CraftBukkit start - update last location
                this.lastPosX = this.awaitingPositionFromClient.x;
                this.lastPosY = this.awaitingPositionFromClient.y;
                this.lastPosZ = this.awaitingPositionFromClient.z;
                this.lastYRot = this.player.getYRot();
                this.lastXRot = this.player.getXRot();
                // CraftBukkit end
        """);
        source.insert("before ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/call hasClientLoaded", """
                if (this.player.isImmobile()) return; // CraftBukkit
        """);
        source.replace("after ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/swap", "after ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/use swap", """
                                // CraftBukkit start - inspiration taken from DispenserRegistry (See SpigotCraft#394)
                                org.bukkit.inventory.ItemStack mainHand = CraftItemStack.asBukkitMirror(swap);
                                org.bukkit.inventory.ItemStack offHand = CraftItemStack.asBukkitMirror(this.player.getItemInHand(InteractionHand.MAIN_HAND));
                                PlayerSwapHandItemsEvent swapItemsEvent = new PlayerSwapHandItemsEvent(this.getCraftPlayer(), mainHand.clone(), offHand.clone());
                                this.cserver.getPluginManager().callEvent(swapItemsEvent);
                                if (swapItemsEvent.isCancelled()) {
                                    return;
                                }
                                if (swapItemsEvent.getOffHandItem().equals(offHand)) {
                                    this.player.setItemInHand(InteractionHand.OFF_HAND, this.player.getItemInHand(InteractionHand.MAIN_HAND));
                                } else {
                                    this.player.setItemInHand(InteractionHand.OFF_HAND, CraftItemStack.asNMSCopy(swapItemsEvent.getOffHandItem()));
                                }
                                if (swapItemsEvent.getMainHandItem().equals(mainHand)) {
                                    this.player.setItemInHand(InteractionHand.MAIN_HAND, swap);
                                } else {
                                    this.player.setItemInHand(InteractionHand.MAIN_HAND, CraftItemStack.asNMSCopy(swapItemsEvent.getMainHandItem()));
                                }
                                // CraftBukkit end
        """);
        source.insert("after ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/call stopUsingItem", """
                                if (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) this.player.detectEquipmentUpdates(); // Paper - Force update attributes.
        """);
        source.insert("before ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/call drop [1/2]", """
                                // limit how quickly items can be dropped
                                // If the ticks aren't the same then the count starts from 0 and we update the lastDropTick.
                                if (this.lastDropTick != MinecraftServer.currentTick) {
                                    this.dropCount = 0;
                                    this.lastDropTick = MinecraftServer.currentTick;
                                } else {
                                    // Else we increment the drop count and check the amount.
                                    this.dropCount++;
                                    if (this.dropCount >= 20) {
                                        ServerGamePacketListenerImpl.LOGGER.warn(this.player.getScoreboardName() + " dropped their items too quickly!");
                                        this.disconnect(Component.literal("You dropped your items too quickly (Hacking?)"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // Paper - kick event cause
                                        return;
                                    }
                                }
                                // CraftBukkit end
        """);
        source.insert("after ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/call drop [1/2]", """
                                if (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) this.player.detectEquipmentUpdates(); // Paper - Force update attributes.
        """);
        source.insert("after ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/call drop [2/2]", """
                                if (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) this.player.detectEquipmentUpdates(); // Paper - Force update attributes.
        """);
        source.insert("after ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/call releaseUsingItem", """
                            if (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) this.player.detectEquipmentUpdates(); // Paper - Force update attributes.
        """);
        if (source.version().equals("26.4.1")) {
            source.insert("after ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/call cancelUsingItem", """
                                if (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) this.player.detectEquipmentUpdates(); // Paper - Force update attributes.
            """);
        }
        source.insert("before ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/call getMaxY", """
                            // Paper start - Don't allow digging into unloaded chunks
                            if (this.player.level().getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4) == null || !this.player.isWithinBlockInteractionRange(pos, 1.0)) {
                                this.player.connection.ackBlockChangesUpTo(packet.getSequence());
                                return;
                            }
                            // Paper end - Don't allow digging into unloaded chunks
                            // Paper start - Send block entities after destroy prediction
                            this.player.gameMode.capturedBlockEntity = false;
                            this.player.gameMode.captureSentBlockEntities = true;
                            // Paper end - Send block entities after destroy prediction
        """);
        source.insert("after ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/call ackBlockChangesUpTo", """
                            // Paper start - Send block entities after destroy prediction
                            this.player.gameMode.captureSentBlockEntities = false;
                            // If a block entity was modified speedup the block change ack to avoid the block entity
                            // being overridden.
                            if (this.player.gameMode.capturedBlockEntity) {
                                // manually tick
                                this.send(new ClientboundBlockChangedAckPacket(this.ackBlockChangesUpTo));
                                this.player.connection.ackBlockChangesUpTo = -1;

                                this.player.gameMode.capturedBlockEntity = false;
                                BlockEntity blockEntity = this.player.level().getBlockEntity(pos);
                                if (blockEntity != null) {
                                    this.player.connection.send(blockEntity.getUpdatePacket());
                                }
                            }
                            // Paper end - Send block entities after destroy prediction
                            if (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) this.player.detectEquipmentUpdates(); // Paper - Force update attributes.
        """);
        source.insert("before ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)", """
            // Paper start - limit place/interactions
            private int limitedPackets;
            private long lastLimitedPacket = -1;

            private boolean checkLimit(long timestamp) {
                if (!io.papermc.paper.configuration.GlobalConfiguration.get().spamLimiter.incomingPacketThreshold.enabled()) {
                    return true;
                }

                final int threshold = io.papermc.paper.configuration.GlobalConfiguration.get().spamLimiter.incomingPacketThreshold.intValue();

                if (this.lastLimitedPacket != -1 && timestamp - this.lastLimitedPacket < threshold && this.limitedPackets++ >= 8) {
                    return false;
                }

                if (this.lastLimitedPacket == -1 || timestamp - this.lastLimitedPacket >= threshold) {
                    this.lastLimitedPacket = timestamp;
                    this.limitedPackets = 0;
                    return true;
                }

                return true;
            }
            // Paper end - limit place/interactions

        """);
        source.insert("before ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/call hasClientLoaded", """
                if (this.player.isImmobile()) return; // CraftBukkit
                if (!this.checkLimit(packet.timestamp())) return; // Spigot - check limit
        """);
        source.insert("before ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/pos", """
                        // Paper start - improve distance check
                        if (!location.isFinite()) {
                            return;
                        }
                        // Paper end - improve distance check
        """);
        source.replace("ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/call isUnderSpawnProtection", """
                                    // Paper start - Allow using signs inside spawn protection
                                    final boolean passthroughSignInteraction = (level.paperConfig().spawn.allowUsingSignsInsideSpawnProtection && level.getBlockState(pos).getBlock() instanceof net.minecraft.world.level.block.SignBlock);
                                    if (!passthroughSignInteraction && this.server.isUnderSpawnProtection(level, pos, this.player)) {
        """);
        source.replace("ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/call mayInteract", """
                                    } else if (this.awaitingPositionFromClient == null && (level.mayInteract(this.player, pos) || passthroughSignInteraction)) {
                                        // Paper end - Allow using signs inside spawn protection
                                        this.player.stopUsingItem(); // CraftBukkit - SPIGOT-4706
        """);
        source.replace("ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/call shouldSwing [1/2]", """
                                        } else if (interactionResult instanceof InteractionResult.Success success && success.shouldSwing() && !this.player.gameMode.interactResult) { // Paper - Call interact event
        """);
        source.replace("ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/call shouldSwing [2/2]", """
                                        } else if (interactionResult instanceof InteractionResult.Success success && success.shouldSwing() && !this.player.gameMode.interactResult) { // Paper - Call interact event
        """);
        source.insert("before ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/block [18/19]", """
                                    // Paper start - Fix inventory desync; MC-99075
                                    // From level.mayInteract(this.player, pos)
                                    } else if (this.server.isUnderSpawnProtection(level, pos, player)) {
                                        if (io.papermc.paper.util.MCUtil.clientPredictsInteraction(this.player, level.getBlockState(pos), itemStack)) {
                                            this.player.containerMenu.sendAllDataToRemote();
                                        } else {
                                            this.player.containerMenu.forceHeldSlot(hand);
                                        }
                                    // Paper end - Fix inventory desync
        """);
        source.replace("ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/call sendBuildLimitMessage [6/6]", """
                                        // this.player.sendBuildLimitMessage(true, maxY); // Paper - Fix MC-306582: Fix build limit message being sent when it shouldn't be
        """);
        source.replace("before ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/block [19/19]", "after ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/call warn", """
                                if (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) this.player.detectEquipmentUpdates(); // Paper - Force update attributes.
                                // Paper - Remove unused warning
        """);
        source.insert("before ServerGamePacketListenerImpl/handleUseItem(ServerboundUseItemPacket)/call hasClientLoaded", """
                if (this.player.isImmobile()) return; // CraftBukkit
                if (!this.checkLimit(packet.timestamp())) return; // Spigot - check limit
        """);
        source.insert("before ServerGamePacketListenerImpl/handleUseItem(ServerboundUseItemPacket)/call useItem", """
                        // CraftBukkit start
                        // Raytrace to look for 'rogue armswings'
                        Vec3 from = this.player.getEyePosition();
                        Vec3 delta = this.player.getViewVector(1.0F).scale(this.player.blockInteractionRange());
                        Vec3 to = from.add(delta);
                        BlockHitResult hitResult = this.player.level().clip(new net.minecraft.world.level.ClipContext(from, to, net.minecraft.world.level.ClipContext.Block.OUTLINE, net.minecraft.world.level.ClipContext.Fluid.NONE, this.player));

                        boolean cancelled;
                        if (hitResult == null || hitResult.getType() != HitResult.Type.BLOCK) {
                            org.bukkit.event.player.PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(this.player, Action.RIGHT_CLICK_AIR, itemStack, hand);
                            cancelled = event.useItemInHand() == Event.Result.DENY;
                        } else {
                            if (this.player.gameMode.firedInteract && this.player.gameMode.interactPosition.equals(hitResult.getBlockPos()) && this.player.gameMode.interactHand == hand && ItemStack.isSameItemSameComponents(this.player.gameMode.interactItemStack, itemStack)) {
                                cancelled = this.player.gameMode.interactResult;
                            } else {
                                org.bukkit.event.player.PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(this.player, Action.RIGHT_CLICK_BLOCK, hitResult.getBlockPos(), hitResult.getDirection(), itemStack, true, hand, hitResult.getLocation());
                                cancelled = event.useItemInHand() == Event.Result.DENY;
                            }
                            this.player.gameMode.firedInteract = false;
                        }

                        if (cancelled) {
                            this.player.resyncUsingItem(this.player); // Paper - Properly cancel usable items
                            // Paper start - Fix inventory desync; SPIGOT-2524
                            if (io.papermc.paper.util.MCUtil.clientPredictsInteraction(this.player, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), itemStack)) {
                                this.player.containerMenu.sendAllDataToRemote();
                            } else {
                                this.player.containerMenu.forceHeldSlotAndArmor(hand);
                            }
                            // Paper end - Fix inventory desync
                            return;
                        }
                        itemStack = this.player.getItemInHand(hand); // Update in case it was changed in the event
                        if (itemStack.isEmpty()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("ServerGamePacketListenerImpl/handleTeleportToEntityPacket(ServerboundTeleportToEntityPacket)/call of", """
                            this.player.teleportTo(level, entity.getX(), entity.getY(), entity.getZ(), Set.of(), entity.getYRot(), entity.getXRot(), true, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.SPECTATE); // CraftBukkit
        """);
        source.replace("ServerGamePacketListenerImpl/onDisconnect(DisconnectionDetails)/call removePlayerFromWorld", """
                // Paper start - Fix kick event leave message not being sent
                if (!this.waitingForSwitchToConfig) this.removePlayerFromWorld(details); // Paper - Don't remove player twice when disconnected during config switch
                // Paper end - Fix kick event leave message not being sent
        """);
        source.insert("before ServerGamePacketListenerImpl/removePlayerFromWorld()/call close", """
                // Paper start - Fix kick event leave message not being sent
                this.removePlayerFromWorld(null);
            }

            private void removePlayerFromWorld(final @Nullable DisconnectionDetails details) {
                // Paper end - Fix kick event leave message not being sent
        """);
        source.insert("before ServerGamePacketListenerImpl/removePlayerFromWorld()/call invalidateStatus", """
                // CraftBukkit start - Replace vanilla quit message handling with our own.
                /*
        """);
        source.insert("before ServerGamePacketListenerImpl/removePlayerFromWorld()/call disconnect", "         */\n");
        source.replace("ServerGamePacketListenerImpl/removePlayerFromWorld()/call remove", """
                // Paper start - Adventure
                net.kyori.adventure.text.Component quitMessage;
                if (details == null || details.disconnectionReason().isEmpty()) {
                    quitMessage = net.kyori.adventure.text.Component.translatable(
                        "multiplayer.player.left",
                        net.kyori.adventure.text.format.NamedTextColor.YELLOW,
                        io.papermc.paper.configuration.GlobalConfiguration.get().messages.useDisplayNameInQuitMessage
                            ? this.player.getBukkitEntity().displayName() : io.papermc.paper.adventure.PaperAdventure.asAdventure(this.player.getDisplayName())
                    );
                } else {
                    quitMessage = details.quitMessage().map(io.papermc.paper.adventure.PaperAdventure::asAdventure).orElse(null);
                }
                quitMessage = this.server.getPlayerList().remove(this.player, quitMessage); // Paper - pass in quitMessage to fix kick message not being used
                if ((quitMessage != null) && !quitMessage.equals(net.kyori.adventure.text.Component.empty())) {
                    this.server.getPlayerList().broadcastSystemMessage(PaperAdventure.asVanilla(quitMessage), false);
                    // Paper end - Adventure
                }
                // CraftBukkit end
        """);
        source.insert("before ServerGamePacketListenerImpl/ackBlockChangesUpTo(int)/throw", """
                    this.disconnect(Component.literal("Expected packet sequence nr >= 0"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // Paper - Treat sequence violations like they should be
        """);
        source.insert("before ServerGamePacketListenerImpl/handleSetCarriedItem(ServerboundSetCarriedItemPacket)/call getSelectionSize", """
                if (this.player.isImmobile()) return; // CraftBukkit
        """);
        source.insert("before ServerGamePacketListenerImpl/handleSetCarriedItem(ServerboundSetCarriedItemPacket)/call getSelectedSlot", """
                    if (packet.getSlot() == this.player.getInventory().getSelectedSlot()) { return; } // Paper - don't fire itemheldevent when there wasn't a slot change
                    PlayerItemHeldEvent event = new PlayerItemHeldEvent(this.getCraftPlayer(), this.player.getInventory().getSelectedSlot(), packet.getSlot());
                    this.cserver.getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        this.send(new ClientboundSetHeldSlotPacket(this.player.getInventory().getSelectedSlot()));
                        this.player.resetLastActionTime();
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("after ServerGamePacketListenerImpl/handleSetCarriedItem(ServerboundSetCarriedItemPacket)/call resetLastActionTime", """
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) this.player.detectEquipmentUpdates(); // Paper - Force update attributes.
        """);
        source.insert("after ServerGamePacketListenerImpl/handleSetCarriedItem(ServerboundSetCarriedItemPacket)/call warn", """
                    this.disconnect(Component.literal("Invalid hotbar selection (Hacking?)"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // CraftBukkit // Paper - kick event cause
        """);
        source.insert("before ServerGamePacketListenerImpl/handleChat(ServerboundChatPacket)/call lastSeenMessages", """
                // CraftBukkit start - async chat
                // SPIGOT-3638
                if (this.server.isStopped()) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("before ServerGamePacketListenerImpl/handleChat(ServerboundChatPacket)/call signedContent", "after ServerGamePacketListenerImpl/handleChat(ServerboundChatPacket)/call mask", """
                        CompletableFuture<FilteredText> filteredFuture = this.filterTextPacket(signedMessage.signedContent()).thenApplyAsync(java.util.function.Function.identity(), this.server.chatExecutor); // CraftBukkit - async chat
                        CompletableFuture<Component> decoratedFuture = this.server.getChatDecorator().decorate(this.player, null, signedMessage.decoratedContent()); // Paper - Adventure

                        this.chatMessageChain.append(CompletableFuture.allOf(filteredFuture, decoratedFuture), ($) -> { // Paper - Adventure
                            PlayerChatMessage filteredMessage = signedMessage.withUnsignedContent(decoratedFuture.join()).filter(filteredFuture.join().mask()); // Paper - Adventure
        """);
        source.replace("after ServerGamePacketListenerImpl/handleChat(ServerboundChatPacket)/call append", "after ServerGamePacketListenerImpl/handleChat(ServerboundChatPacket)/call tryHandleChat", """
                    }, false); // CraftBukkit - async chat
        """);
        source.insert("before ServerGamePacketListenerImpl/handleChatCommand(ServerboundChatCommandPacket)/call performUnsignedChatCommand", """
                    // CraftBukkit start - SPIGOT-7346: Prevent disconnected players from executing commands
                    if (this.player.hasDisconnected()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("before ServerGamePacketListenerImpl/handleChatCommand(ServerboundChatCommandPacket)/call detectCommandRateSpam", "after ServerGamePacketListenerImpl/handleChatCommand(ServerboundChatCommandPacket)/call tryHandleChat", """
                    this.detectCommandRateSpam(packet.command()); // Spigot - spam exclusions
                }, true); // CraftBukkit - sync commands
        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerGamePacketListenerImpl/performUnsignedChatCommand(String)/command", """
                // CraftBukkit start
                private void performUnsignedChatCommand(String command) {
                    String prefixedCommand = "/" + command;
                    if (org.spigotmc.SpigotConfig.logCommands) { // Paper - Add missing SpigotConfig logCommands check
                        LOGGER.info("{} issued server command: {}", this.player.getScoreboardName(), prefixedCommand);
                    }

                    PlayerCommandPreprocessEvent event = new PlayerCommandPreprocessEvent(this.getCraftPlayer(), prefixedCommand, new org.bukkit.craftbukkit.util.LazyPlayerSet(this.server));
                    this.cserver.getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return;
                    }
                    command = event.getMessage().substring(1);
                    // CraftBukkit end
            """);
        } else {
            source.replace("ServerGamePacketListenerImpl/performUnsignedChatCommand(String)/command", """
                // CraftBukkit start
                private void performUnsignedChatCommand(String command) {
                    String prefixedCommand = "/" + command;
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().logging.commandExecution) { // Paper - Add missing SpigotConfig logCommands check
                        LOGGER.info("{} issued server command: {}", this.player.getScoreboardName(), prefixedCommand);
                    }

                    PlayerCommandPreprocessEvent event = new PlayerCommandPreprocessEvent(this.getCraftPlayer(), prefixedCommand, new org.bukkit.craftbukkit.util.LazyPlayerSet(this.server));
                    this.cserver.getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return;
                    }
                    command = event.getMessage().substring(1);
                    // CraftBukkit end
            """);
        }
        source.insert("before ServerGamePacketListenerImpl/handleSignedChatCommand(ServerboundChatCommandSignedPacket)/call get", """
                        // CraftBukkit start - SPIGOT-7346: Prevent disconnected players from executing commands
                        if (this.player.hasDisconnected()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("before ServerGamePacketListenerImpl/handleSignedChatCommand(ServerboundChatCommandSignedPacket)/call detectCommandRateSpam", "after ServerGamePacketListenerImpl/handleSignedChatCommand(ServerboundChatCommandSignedPacket)/call tryHandleChat", """
                        this.detectCommandRateSpam(packet.command()); // Spigot - spam exclusions
                    }, true); // CraftBukkit - sync commands
        """);
        if (source.version().equals("26.3")) {
            source.insert("before ServerGamePacketListenerImpl/performSignedChatCommand(ServerboundChatCommandSignedPacket, LastSeenMessages)/call parseCommand", """
                    // CraftBukkit start
                    String commandString = "/" + packet.command();
                    if (org.spigotmc.SpigotConfig.logCommands) { // Paper - Add missing SpigotConfig logCommands check
                        LOGGER.info("{} issued server command: {}", this.player.getScoreboardName(), commandString);
                    } // Paper - Add missing SpigotConfig logCommands check

                    PlayerCommandPreprocessEvent event = new PlayerCommandPreprocessEvent(this.getCraftPlayer(), commandString, new org.bukkit.craftbukkit.util.LazyPlayerSet(this.server));
                    this.cserver.getPluginManager().callEvent(event);
                    commandString = event.getMessage().substring(1);

            """);
            source.insert("before ServerGamePacketListenerImpl/performSignedChatCommand(ServerboundChatCommandSignedPacket, LastSeenMessages)/call of", """
                        // Paper - Always parse the original command to add to the chat chain
            """);
        } else {
            source.insert("before ServerGamePacketListenerImpl/performSignedChatCommand(ServerboundChatCommandSignedPacket, LastSeenMessages)/call parseCommand", """
                    // CraftBukkit start
                    String commandString = "/" + packet.command();
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().logging.commandExecution) { // Paper - Add missing SpigotConfig logCommands check
                        LOGGER.info("{} issued server command: {}", this.player.getScoreboardName(), commandString);
                    } // Paper - Add missing SpigotConfig logCommands check

                    PlayerCommandPreprocessEvent event = new PlayerCommandPreprocessEvent(this.getCraftPlayer(), commandString, new org.bukkit.craftbukkit.util.LazyPlayerSet(this.server));
                    this.cserver.getPluginManager().callEvent(event);
                    commandString = event.getMessage().substring(1);

            """);
            source.insert("before ServerGamePacketListenerImpl/performSignedChatCommand(ServerboundChatCommandSignedPacket, LastSeenMessages)/call signables", """
                        // Paper - Always parse the original command to add to the chat chain
            """);
        }
        source.insert("before ServerGamePacketListenerImpl/performSignedChatCommand(ServerboundChatCommandSignedPacket, LastSeenMessages)/signingContext", """
                // Paper start - Fix cancellation and message changing
                if (event.isCancelled()) {
                    // Only now are we actually good to return
                    return;
                }

                // Remove signed parts if the command was changed
                if (!commandString.equals(packet.command())) {
                    command = this.parseCommand(commandString);
                    signedArguments = Collections.emptyMap();
                }
                // Paper end - Fix cancellation and message changing

        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerGamePacketListenerImpl/performSignedChatCommand(ServerboundChatCommandSignedPacket, LastSeenMessages)/call getCommands", """
                    this.server.getCommands().performCommand(command, commandString); // CraftBukkit
            """);
        } else {
            source.replace("ServerGamePacketListenerImpl/performSignedChatCommand(ServerboundChatCommandSignedPacket, LastSeenMessages)/call performCommand", """
                    Commands.performCommand(executionContext, command, commandString); // CraftBukkit
            """);
        }
        source.replace("ServerGamePacketListenerImpl/tryHandleChat(String, boolean, Runnable)/message", """
            private void tryHandleChat(final String message, final boolean isCommand, final Runnable chatHandler, final boolean sync) { // CraftBukkit
        """);
        source.replace("before ServerGamePacketListenerImpl/tryHandleChat(String, boolean, Runnable)/call disconnect", "after ServerGamePacketListenerImpl/tryHandleChat(String, boolean, Runnable)/call getChatVisibility", """
                    this.disconnectAsync(Component.translatable("multiplayer.disconnect.illegal_characters"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_CHARACTERS); // Paper - add proper async disconnect
                } else if (this.player.isRemoved() || (!isCommand && this.player.getChatVisibility() == ChatVisiblity.HIDDEN)) { // CraftBukkit - dead men tell no tales
        """);
        source.replace("ServerGamePacketListenerImpl/tryHandleChat(String, boolean, Runnable)/call execute", """
                    // CraftBukkit start
                    if (sync) {
                        this.server.execute(chatHandler);
                    } else {
                        chatHandler.run();
                    }
                    // CraftBukkit end
        """);
        source.replace("ServerGamePacketListenerImpl/unpackAndApplyLastSeen(LastSeenMessages.Update)/call disconnect", """
                        this.disconnectAsync(CHAT_VALIDATION_FAILED, org.bukkit.event.player.PlayerKickEvent.Cause.CHAT_VALIDATION_FAILED); // Paper - kick event causes & add proper async disconnect
        """);
        source.insert("before ServerGamePacketListenerImpl/getSignedMessage(ServerboundChatPacket, LastSeenMessages)", """
            // CraftBukkit start
            public void chat(String msg, PlayerChatMessage original, boolean async) {
                if (msg.isEmpty() || this.player.getChatVisibility() == ChatVisiblity.HIDDEN) {
                    return;
                }

                if (this.player.getChatVisibility() == ChatVisiblity.SYSTEM) {
                    // Do nothing, this is coming from a plugin
                    // Paper start
                } else {
                    if (!async && !org.bukkit.Bukkit.isPrimaryThread()) {
                        org.spigotmc.AsyncCatcher.catchOp("Asynchronous player chat is not allowed here");
                    }
                    new io.papermc.paper.adventure.ChatProcessor(this.server, this.player, original, async).process();
                    // Paper end
                }
            }

            @Deprecated // Paper
            public void handleCommand(String command) {
                // Paper start - Remove all this old duplicated logic
                if (command.startsWith("/")) {
                    command = command.substring(1);
                }
                /*
                It should be noted that this represents the "legacy" command execution path.
                Api can call commands even if there is no additional context provided.
                This method should ONLY be used if you need to execute a command WITHOUT
                an actual player's input.
                */
                this.performUnsignedChatCommand(command);
                // Paper end
            }
            // CraftBukkit end

        """);
        source.replace("before ServerGamePacketListenerImpl/broadcastChatMessage(PlayerChatMessage)/call bind", "after ServerGamePacketListenerImpl/broadcastChatMessage(PlayerChatMessage)/call detectChatRateSpam", """
                // CraftBukkit start
                String rawMessage = message.signedContent();
                if (rawMessage.isEmpty()) {
                    LOGGER.warn("{} tried to send an empty message", this.player.getScoreboardName());
                } else if (this.getCraftPlayer().isConversing()) {
                    final String conversationInput = rawMessage;
                    this.server.processQueue.add(() -> ServerGamePacketListenerImpl.this.getCraftPlayer().acceptConversationInput(conversationInput));
                } else if (this.player.getChatVisibility() == ChatVisiblity.SYSTEM) { // Re-add "Command Only" flag check
                    this.send(new ClientboundSystemChatPacket(Component.translatable("chat.cannotSend").withStyle(ChatFormatting.RED), false));
                } else {
                    this.chat(rawMessage, message, true);
                }
                // this.server.getPlayerList().broadcastChatMessage(message, this.player, ChatType.bind(ChatType.CHAT, this.player));
                // CraftBukkit end
                this.detectChatRateSpam(rawMessage); // Spigot - spam exclusions
        """);
        if (source.version().equals("26.3")) {
            source.replace("before ServerGamePacketListenerImpl/detectRateSpam(TickThrottler)", "after ServerGamePacketListenerImpl/detectRateSpam(TickThrottler)/call isUnderThreshold", """
                // Spigot start - spam exclusions
                private void detectRateSpam(final TickThrottler throttler, final String message) {
                    if (org.spigotmc.SpigotConfig.enableSpamExclusions) {
                        for (String exclude : org.spigotmc.SpigotConfig.spamExclusions) {
                            if (exclude != null && message.startsWith(exclude)) {
                                return;
                            }
                        }
                    }
                    // Spigot end - spam exclusions

                    // CraftBukkit start - replaced with thread safe throttle
                    // throttler.increment();
                    if (!throttler.isIncrementAndUnderThreshold()
                    // CraftBukkit end - replaced with thread safe throttle
            """);
        } else {
            source.replace("before ServerGamePacketListenerImpl/detectRateSpam(TickThrottler)", "after ServerGamePacketListenerImpl/detectRateSpam(TickThrottler)/call isUnderThreshold", """
                // Spigot start - spam exclusions
                private void detectRateSpam(final TickThrottler throttler, final String message) {
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().spamLimiter.commands.enabled) {
                        for (String exclude : io.papermc.paper.configuration.GlobalConfiguration.get().spamLimiter.commands.exclusions) {
                            if (exclude != null && message.startsWith(exclude)) {
                                return;
                            }
                        }
                    }
                    // Spigot end - spam exclusions

                    // CraftBukkit start - replaced with thread safe throttle
                    // throttler.increment();
                    if (!throttler.isIncrementAndUnderThreshold()
                    // CraftBukkit end - replaced with thread safe throttle
            """);
        }
        source.replace("ServerGamePacketListenerImpl/detectRateSpam(TickThrottler)/call disconnect", """
                    this.disconnectAsync(Component.translatable("disconnect.spam"), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM); // Paper - kick event cause & add proper async disconnect
        """);
        source.replace("before ServerGamePacketListenerImpl/detectCommandRateSpam()", "after ServerGamePacketListenerImpl/detectCommandRateSpam()/call detectRateSpam", """
            private void detectCommandRateSpam(final String command) { // Spigot - spam exclusions
                this.detectRateSpam(this.commandSpamThrottler, "/" + command); // Spigot - spam exclusions
        """);
        source.replace("before ServerGamePacketListenerImpl/detectChatRateSpam()", "after ServerGamePacketListenerImpl/detectChatRateSpam()/call detectRateSpam", """
            private void detectChatRateSpam(final String message) { // Spigot - spam exclusions
                this.detectRateSpam(this.chatSpamThrottler, message); // Spigot - spam exclusions
        """);
        source.replace("ServerGamePacketListenerImpl/handleChatAck(ServerboundChatAckPacket)/call disconnect", """
                        this.disconnectAsync(ServerGamePacketListenerImpl.CHAT_VALIDATION_FAILED, org.bukkit.event.player.PlayerKickEvent.Cause.CHAT_VALIDATION_FAILED); // Paper - kick event causes & add proper async disconnect
        """);
        source.insert("before ServerGamePacketListenerImpl/handlePunch(ServerboundPunchPacket)/call resetLastActionTime", """
                if (this.player.isImmobile()) return; // CraftBukkit
        """);
        source.insert("before ServerGamePacketListenerImpl/handlePunch(ServerboundPunchPacket)/call getItemInHand", """
                // CraftBukkit start - Raytrace to look for 'rogue armswings'
                Location origin = CraftLocation.toBukkit(this.player.getEyePosition(), this.player.level(), this.player.getYRot(), this.player.getXRot());
                double maxRange = Math.max(this.player.blockInteractionRange(), this.player.entityInteractionRange()); // todo flawed
                // SPIGOT-5607: Only call interact event if no block or entity is being clicked. Use bukkit ray trace method, because it handles blocks and entities at the same time
                // SPIGOT-7429: Make sure to call PlayerInteractEvent for spectators and non-pickable entities
                org.bukkit.util.RayTraceResult result = this.player.level().getWorld().rayTrace(origin, origin.getDirection(), maxRange, org.bukkit.FluidCollisionMode.NEVER, false, 0.0, entity -> { // Paper - Call interact event; change raySize from 0.1 to 0.0
                    Entity handle = ((CraftEntity) entity).getHandle();
                    return entity != this.player.getBukkitEntity() && this.player.getBukkitEntity().canSee(entity) && !handle.isSpectator() && handle.isPickable() && !handle.isPassengerOfSameVehicle(this.player);
                });
                if (result == null) {
                    CraftEventFactory.callPlayerInteractEvent(this.player, Action.LEFT_CLICK_AIR, this.player.getInventory().getSelectedItem(), InteractionHand.MAIN_HAND);
                } else { // Paper start - Call interact event
                    GameType gameType = this.player.gameMode.getGameModeForPlayer();
                    if (gameType == GameType.ADVENTURE && result.getHitBlock() != null) {
                        CraftEventFactory.callPlayerInteractEvent(this.player, Action.LEFT_CLICK_BLOCK, ((org.bukkit.craftbukkit.block.CraftBlock) result.getHitBlock()).getPosition(), org.bukkit.craftbukkit.block.CraftBlock.blockFaceToNotch(result.getHitBlockFace()), this.player.getInventory().getSelectedItem(), InteractionHand.MAIN_HAND);
                    } else if (gameType != GameType.CREATIVE && result.getHitEntity() != null && origin.toVector().distanceSquared(result.getHitPosition()) > this.player.entityInteractionRange() * this.player.entityInteractionRange()) {
                        CraftEventFactory.callPlayerInteractEvent(this.player, Action.LEFT_CLICK_AIR, this.player.getInventory().getSelectedItem(), InteractionHand.MAIN_HAND);
                    }
                } // Paper end - Call interact event

                // Arm swing animation
                io.papermc.paper.event.player.PlayerArmSwingEvent event = new io.papermc.paper.event.player.PlayerArmSwingEvent(this.getCraftPlayer(), org.bukkit.inventory.EquipmentSlot.HAND); // Paper - Add PlayerArmSwingEvent
                if (!event.callEvent()) return;
                // CraftBukkit end
        """);
        source.insert("before ServerGamePacketListenerImpl/handlePlayerCommand(ServerboundPlayerCommandPacket)/call resetLastActionTime", """
                    // CraftBukkit start
                    if (this.player.isRemoved()) return;
                    switch (packet.getAction()) {
                        case START_SPRINTING:
                        case STOP_SPRINTING: {
                            PlayerToggleSprintEvent event = new PlayerToggleSprintEvent(this.getCraftPlayer(), packet.getAction() == ServerboundPlayerCommandPacket.Action.START_SPRINTING);
                            this.cserver.getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                return;
                            }
                            break;
                        }
                    }
                    // CraftBukkit end
        """);
        source.insert("before ServerGamePacketListenerImpl/sendPlayerChatMessage(PlayerChatMessage, ChatType.Bound)/call send", """
                // CraftBukkit start - SPIGOT-7262: if hidden we have to send as disguised message. Query whether we should send at all (but changing this may not be expected).
                if (!this.getCraftPlayer().canSeePlayer(message.link().sender())) {
                    this.sendDisguisedChatMessage(message.decoratedContent(), chatType);
                    return;
                }
                // CraftBukkit end
                // Paper start - Ensure that client receives chat packets in the same order that we add into the message signature cache
                synchronized (this.messageSignatureCache) {
        """);
        source.replace("ServerGamePacketListenerImpl/sendPlayerChatMessage(PlayerChatMessage, ChatType.Bound)/call disconnect", """
                        this.disconnectAsync(Component.translatable("multiplayer.disconnect.too_many_pending_chats"), org.bukkit.event.player.PlayerKickEvent.Cause.TOO_MANY_PENDING_CHATS); // Paper - kick event cause & add proper async disconnect
        """);
        source.insert("tail ServerGamePacketListenerImpl/sendPlayerChatMessage(PlayerChatMessage, ChatType.Bound)", """
                }
                // Paper end - Ensure that client receives chat packets in the same order that we add into the message signature cache
        """);
        source.insert("before ServerGamePacketListenerImpl/switchToConfig()", """
            // Spigot start
            public SocketAddress getRawAddress() {
                // Paper start - Unix domain socket support; this can be nullable in the case of a Unix domain socket, so if it is, fake something
                if (this.connection.channel.remoteAddress() == null) {
                    return new java.net.InetSocketAddress(java.net.InetAddress.getLoopbackAddress(), 0);
                }
                // Paper end - Unix domain socket support
                return this.connection.channel.remoteAddress();
            }
            // Spigot end

        """);
        source.insert("before ServerGamePacketListenerImpl/handleAttack(ServerboundAttackPacket)/call isSpectator", """
                if (this.player.isImmobile()) return; // Paper
        """);
        source.insert("before ServerGamePacketListenerImpl/handleAttack(ServerboundAttackPacket)/call resetLastActionTime", """
                    // Spigot start
                    if (target == this.player) {
                        this.disconnect(Component.literal("Cannot interact with self!"), org.bukkit.event.player.PlayerKickEvent.Cause.SELF_INTERACTION); // Paper - kick event cause
                        return;
                    }
                    // Spigot end
        """);
        source.replace("ServerGamePacketListenerImpl/handleAttack(ServerboundAttackPacket)/call isWithinAttackRange", """
                        if (this.player.isWithinAttackRange(mainHandItem, targetBounds, io.papermc.paper.configuration.GlobalConfiguration.get().misc.clientInteractionLeniencyDistance.or(3.0))) { // Paper - configurable lenience
        """);
        source.replace("ServerGamePacketListenerImpl/handleAttack(ServerboundAttackPacket)/call disconnect", """
                                    this.disconnect(Component.translatable("multiplayer.disconnect.invalid_entity_attacked"), org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_ENTITY_ATTACKED); // Paper - add cause
        """);
        source.insert("after ServerGamePacketListenerImpl/handleAttack(ServerboundAttackPacket)/if [2/6]", """
                    // Paper start - PlayerUseUnknownEntityEvent
                    else if (target == null) {
                        CraftEventFactory.callPlayerUseUnknownEntityEvent(ServerGamePacketListenerImpl.this.player, packet.entityId(), true, net.minecraft.world.InteractionHand.MAIN_HAND, null);
                    }
                    // Paper end - PlayerUseUnknownEntityEvent
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) this.player.detectEquipmentUpdates(); // Paper - Force update attributes.
        """);
        source.insert("before ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/call hasClientLoaded", """
                if (this.player.isImmobile()) return; // CraftBukkit
        """);
        source.insert("before ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/call resetLastActionTime", """
                    // Spigot start
                    if (target == this.player && !this.player.isSpectator()) {
                        this.disconnect(Component.literal("Cannot interact with self!"), org.bukkit.event.player.PlayerKickEvent.Cause.SELF_INTERACTION); // Paper - kick event cause
                        return;
                    }
                    // Spigot end
        """);
        source.replace("ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/call isWithinEntityInteractionRange", """
                        if (this.player.isWithinEntityInteractionRange(targetBounds, io.papermc.paper.configuration.GlobalConfiguration.get().misc.clientInteractionLeniencyDistance.or(3.0))) { // Paper - configurable lenience value for interact range
        """);
        source.insert("before ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/call interactOn", """
                                // CraftBukkit start
                                final Item itemType = tool.getItem();
                                boolean triggerLeashUpdate = usedItemStack.is(Items.LEAD) && target instanceof net.minecraft.world.entity.Leashable;

                                final PlayerInteractAtEntityEvent event = new PlayerInteractAtEntityEvent(
                                    ServerGamePacketListenerImpl.this.getCraftPlayer(), target.getBukkitEntity(),
                                    org.bukkit.craftbukkit.util.CraftVector.toBukkit(location), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand)
                                );
                                ServerGamePacketListenerImpl.this.cserver.getPluginManager().callEvent(event);
                                final boolean resendData = event.isCancelled() || !ServerGamePacketListenerImpl.this.player.getItemInHand(hand).is(itemType);

                                // Entity in bucket - SPIGOT-4048 and SPIGOT-6859
                                if (itemType == Items.WATER_BUCKET && target instanceof net.minecraft.world.entity.Bucketable && target instanceof LivingEntity && resendData) {
                                    target.resendPossiblyDesyncedEntityData(ServerGamePacketListenerImpl.this.player); // Paper - The entire mob gets deleted, so resend it
                                }

                                // Paper start - Fix inventory desync
                                if (resendData) {
                                    if (io.papermc.paper.util.MCUtil.clientPredictsInteraction(ServerGamePacketListenerImpl.this.player, target, tool)) {
                                        ServerGamePacketListenerImpl.this.player.containerMenu.sendAllDataToRemote();
                                    } else {
                                        ServerGamePacketListenerImpl.this.player.containerMenu.forceHeldSlot(hand);
                                    }
                                }
                                // Paper end - Fix inventory desync

                                if (triggerLeashUpdate && resendData) {
                                    // Refresh the current leash state
                                    ServerGamePacketListenerImpl.this.send(new net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket(target, ((net.minecraft.world.entity.Leashable) target).getLeashHolder()));
                                }

                                if (resendData) {
                                    // Refresh the current entity metadata
                                    target.refreshEntityData(ServerGamePacketListenerImpl.this.player);
                                    // SPIGOT-7136 - Allays
                                    if (target instanceof net.minecraft.world.entity.animal.allay.Allay || target instanceof net.minecraft.world.entity.animal.equine.AbstractHorse) { // Paper - Fix horse armor desync
                                        ServerGamePacketListenerImpl.this.send(new net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket(
                                            target.getId(), java.util.Arrays.stream(net.minecraft.world.entity.EquipmentSlot.values())
                                            .map((slot) -> com.mojang.datafixers.util.Pair.of(slot, ((LivingEntity) target).getItemBySlot(slot).copy()))
                                            .collect(Collectors.toList()), true)); // Paper - sanitize
                                        player.containerMenu.sendAllDataToRemote();
                                    } else {
                                        ServerGamePacketListenerImpl.this.player.containerMenu.forceHeldSlot(hand); // Paper - fix slot desync (is this needed?)
                                    }
                                }

                                if (event.isCancelled()) {
                                    return;
                                }
                                // CraftBukkit end
        """);
        source.insert("after ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/if [2/6]", """
                    // Paper start - PlayerUseUnknownEntityEvent
                    else if (target == null) {
                        CraftEventFactory.callPlayerUseUnknownEntityEvent(ServerGamePacketListenerImpl.this.player, packet.entityId(), false, packet.hand(), packet.location());
                    }
                    // Paper end - PlayerUseUnknownEntityEvent
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) this.player.detectEquipmentUpdates(); // Paper - Force update attributes.
        """);
        source.replace("ServerGamePacketListenerImpl/handleSpectatorAction(ServerboundSpectatorActionPacket)/call getBoundingBox", """
                            if (this.player.isWithinEntityInteractionRange(target.getBoundingBox(), io.papermc.paper.configuration.GlobalConfiguration.get().misc.clientInteractionLeniencyDistance.or(3.0))) { // Paper - configurable lenience
        """);
        source.replace("ServerGamePacketListenerImpl/handleClientCommand(ServerboundClientCommandPacket)/call respawn [1/2]", """
                            this.player = this.server.getPlayerList().respawn(this.player, true, Entity.RemovalReason.CHANGED_DIMENSION, RespawnReason.END_PORTAL); // CraftBukkit
        """);
        source.replace("ServerGamePacketListenerImpl/handleClientCommand(ServerboundClientCommandPacket)/access KILLED", """
                            this.player = this.server.getPlayerList().respawn(this.player, false, Entity.RemovalReason.KILLED, RespawnReason.DEATH); // CraftBukkit
        """);
        source.replace("ServerGamePacketListenerImpl/handleClientCommand(ServerboundClientCommandPacket)/call setGameMode", """
                                this.player.setGameMode(GameType.SPECTATOR, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.HARDCORE_DEATH, null); // Paper - Expand PlayerGameModeChangeEvent
        """);
        source.replace("ServerGamePacketListenerImpl/sendGameRuleValues()/call permissions", """
                if (!this.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER) && !this.player.getBukkitEntity().hasPermission("minecraft.command.gamerule")) { // Paper - add permission check
        """);
        source.insert("before ServerGamePacketListenerImpl/handleContainerClose(ServerboundContainerClosePacket)/call level", """
                // Paper start - Inventory close reason
                this.handleContainerClose(packet, org.bukkit.event.inventory.InventoryCloseEvent.Reason.PLAYER);
            }

            public void handleContainerClose(ServerboundContainerClosePacket packet, org.bukkit.event.inventory.InventoryCloseEvent.Reason reason) {
                // Paper end - Inventory close reason
        """);
        source.insert("before ServerGamePacketListenerImpl/handleContainerClose(ServerboundContainerClosePacket)/call doCloseContainer", """

                if (this.player.isImmobile()) return; // CraftBukkit
                CraftEventFactory.handleInventoryCloseEvent(this.player, reason); // CraftBukkit // Paper
        """);
        source.insert("before ServerGamePacketListenerImpl/handleContainerClick(ServerboundContainerClickPacket)/call resetLastActionTime", """
                if (this.player.isImmobile()) return; // CraftBukkit
        """);
        if (source.version().equals("26.3")) {
            source.replace("before ServerGamePacketListenerImpl/handleContainerClick(ServerboundContainerClickPacket)/call containerId", "after ServerGamePacketListenerImpl/handleContainerClick(ServerboundContainerClickPacket)/call isSpectator", """
                    if (this.player.containerMenu.containerId == packet.containerId() && this.player.containerMenu.stillValid(this.player)) { // CraftBukkit
                        boolean cancelled = this.player.isSpectator(); // CraftBukkit - pre cancelled when in spectator
                        if ((false && this.player.isSpectator()) || this.player.isDeadOrDying()) { // CraftBukkit
            """);
        } else {
            source.replace("before ServerGamePacketListenerImpl/handleContainerClick(ServerboundContainerClickPacket)/call containerId", "after ServerGamePacketListenerImpl/handleContainerClick(ServerboundContainerClickPacket)/call isSpectator", """
                    if (this.player.containerMenu.containerId == packet.containerId() && this.player.containerMenu.stillValidWithApi(this.player)) { // CraftBukkit // Paper - InventoryViewBuilder#validator
                        boolean cancelled = this.player.isSpectator(); // CraftBukkit - pre cancelled when in spectator
                        if ((false && this.player.isSpectator()) || this.player.isDeadOrDying()) { // CraftBukkit
            """);
            source.replace("ServerGamePacketListenerImpl/handleContainerClick(ServerboundContainerClickPacket)/call stillValid", """
                        } else if (!this.player.containerMenu.stillValidWithApi(this.player)) { // Paper - InventoryViewBuilder#validator
            """);
        }
        source.replace("ServerGamePacketListenerImpl/handleContainerClick(ServerboundContainerClickPacket)/call clicked", """
                            // CraftBukkit start - Call InventoryClickEvent
                            if (slotIndex < -1 && slotIndex != net.minecraft.world.inventory.AbstractContainerMenu.SLOT_CLICKED_OUTSIDE) {
                                return;
                            }

                            org.bukkit.inventory.InventoryView inventory = this.player.containerMenu.getBukkitView();
                            SlotType type = inventory.getSlotType(slotIndex);

                            InventoryClickEvent event;
                            ClickType click = ClickType.UNKNOWN;
                            InventoryAction action = InventoryAction.UNKNOWN;

                            switch (packet.containerInput()) {
                                case PICKUP:
                                    if (packet.buttonNum() == 0) {
                                        click = ClickType.LEFT;
                                    } else if (packet.buttonNum() == 1) {
                                        click = ClickType.RIGHT;
                                    }
                                    if (packet.buttonNum() == 0 || packet.buttonNum() == 1) {
                                        action = InventoryAction.NOTHING; // Don't want to repeat ourselves
                                        if (slotIndex == net.minecraft.world.inventory.AbstractContainerMenu.SLOT_CLICKED_OUTSIDE) {
                                            if (!this.player.containerMenu.getCarried().isEmpty()) {
                                                action = packet.buttonNum() == 0 ? InventoryAction.DROP_ALL_CURSOR : InventoryAction.DROP_ONE_CURSOR;
                                            }
                                        } else if (slotIndex < 0) {
                                            action = InventoryAction.NOTHING;
                                        } else {
                                            Slot slot = this.player.containerMenu.getSlot(slotIndex);
                                            if (slot != null) {
                                                ItemStack clickedItem = slot.getItem();
                                                ItemStack cursor = this.player.containerMenu.getCarried();
                                                if (clickedItem.isEmpty()) {
                                                    if (!cursor.isEmpty()) {
                                                        if (cursor.getItem() instanceof net.minecraft.world.item.BundleItem && cursor.has(DataComponents.BUNDLE_CONTENTS) && packet.buttonNum() != 0) {
                                                            action = cursor.get(DataComponents.BUNDLE_CONTENTS).isEmpty() ? InventoryAction.NOTHING : InventoryAction.PLACE_FROM_BUNDLE;
                                                        } else {
                                                            action = packet.buttonNum() == 0 ? InventoryAction.PLACE_ALL : InventoryAction.PLACE_ONE;
                                                        }
                                                    }
                                                } else if (slot.mayPickup(this.player)) {
                                                    if (cursor.isEmpty()) {
                                                        if (slot.getItem().getItem() instanceof net.minecraft.world.item.BundleItem && slot.getItem().has(DataComponents.BUNDLE_CONTENTS) && packet.buttonNum() != 0) {
                                                            action = slot.getItem().get(DataComponents.BUNDLE_CONTENTS).isEmpty() ? InventoryAction.NOTHING : InventoryAction.PICKUP_FROM_BUNDLE;
                                                        } else {
                                                            action = packet.buttonNum() == 0 ? InventoryAction.PICKUP_ALL : InventoryAction.PICKUP_HALF;
                                                        }
                                                    } else if (slot.mayPlace(cursor)) {
                                                        if (ItemStack.isSameItemSameComponents(clickedItem, cursor)) {
                                                            int toPlace = packet.buttonNum() == 0 ? cursor.getCount() : 1;
                                                            toPlace = Math.min(toPlace, clickedItem.getMaxStackSize() - clickedItem.getCount());
                                                            toPlace = Math.min(toPlace, slot.container.getMaxStackSize() - clickedItem.getCount());
                                                            if (toPlace == 1) {
                                                                action = InventoryAction.PLACE_ONE;
                                                            } else if (toPlace == cursor.getCount()) {
                                                                action = InventoryAction.PLACE_ALL;
                                                            } else if (toPlace < 0) {
                                                                action = toPlace != -1 ? InventoryAction.PICKUP_SOME : InventoryAction.PICKUP_ONE; // this happens with oversized stacks
                                                            } else if (toPlace != 0) {
                                                                action = InventoryAction.PLACE_SOME;
                                                            }
                                                        } else if (cursor.getCount() <= slot.getMaxStackSize()) {
                                                            if (cursor.getItem() instanceof net.minecraft.world.item.BundleItem && cursor.has(DataComponents.BUNDLE_CONTENTS) && packet.buttonNum() == 0) {
                                                                int toPickup = cursor.get(DataComponents.BUNDLE_CONTENTS).getMaxAmountToAdd(slot.getItem());
                                                                if (toPickup >= slot.getItem().getCount()) {
                                                                    action = InventoryAction.PICKUP_ALL_INTO_BUNDLE;
                                                                } else if (toPickup == 0) {
                                                                    action = InventoryAction.NOTHING;
                                                                } else {
                                                                    action = InventoryAction.PICKUP_SOME_INTO_BUNDLE;
                                                                }
                                                            } else if (slot.getItem().getItem() instanceof net.minecraft.world.item.BundleItem && slot.getItem().has(DataComponents.BUNDLE_CONTENTS) && packet.buttonNum() == 0) {
                                                                int toPickup = slot.getItem().get(DataComponents.BUNDLE_CONTENTS).getMaxAmountToAdd(cursor);
                                                                if (toPickup >= cursor.getCount()) {
                                                                    action = InventoryAction.PLACE_ALL_INTO_BUNDLE;
                                                                } else if (toPickup == 0) {
                                                                    action = InventoryAction.NOTHING;
                                                                } else {
                                                                    action = InventoryAction.PLACE_SOME_INTO_BUNDLE;
                                                                }
                                                            } else {
                                                                action = InventoryAction.SWAP_WITH_CURSOR;
                                                            }
                                                        }
                                                    } else if (ItemStack.isSameItemSameComponents(cursor, clickedItem)) {
                                                        if (clickedItem.getCount() >= 0) {
                                                            if (clickedItem.getCount() + cursor.getCount() <= cursor.getMaxStackSize()) {
                                                                // As of 1.5, this is result slots only
                                                                action = InventoryAction.PICKUP_ALL;
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    break;
                                // TODO check on updates
                                case QUICK_MOVE:
                                    if (packet.buttonNum() == 0) {
                                        click = ClickType.SHIFT_LEFT;
                                    } else if (packet.buttonNum() == 1) {
                                        click = ClickType.SHIFT_RIGHT;
                                    }
                                    if (packet.buttonNum() == 0 || packet.buttonNum() == 1) {
                                        if (slotIndex < 0) {
                                            action = InventoryAction.NOTHING;
                                        } else {
                                            Slot slot = this.player.containerMenu.getSlot(slotIndex);
                                            if (slot != null && slot.mayPickup(this.player) && slot.hasItem()) {
                                                action = InventoryAction.MOVE_TO_OTHER_INVENTORY;
                                            } else {
                                                action = InventoryAction.NOTHING;
                                            }
                                        }
                                    }
                                    break;
                                case SWAP:
                                    if ((packet.buttonNum() >= 0 && packet.buttonNum() < 9) || packet.buttonNum() == Inventory.SLOT_OFFHAND) {
                                        // Paper start - Add slot sanity checks to container clicks
                                        if (slotIndex < 0) {
                                            action = InventoryAction.NOTHING;
                                            break;
                                        }
                                        // Paper end - Add slot sanity checks to container clicks
                                        click = (packet.buttonNum() == Inventory.SLOT_OFFHAND) ? ClickType.SWAP_OFFHAND : ClickType.NUMBER_KEY;
                                        Slot clickedSlot = this.player.containerMenu.getSlot(slotIndex);
                                        if (clickedSlot.mayPickup(this.player)) {
                                            ItemStack hotbar = this.player.getInventory().getItem(packet.buttonNum());
                                            if ((!hotbar.isEmpty() && clickedSlot.mayPlace(hotbar)) || (hotbar.isEmpty() && clickedSlot.hasItem())) { // Paper - modernify this logic (no such thing as a "hotbar move and readd"
                                                action = InventoryAction.HOTBAR_SWAP;
                                            } else {
                                                action = InventoryAction.NOTHING;
                                            }
                                        } else {
                                            action = InventoryAction.NOTHING;
                                        }
                                    }
                                    break;
                                case CLONE:
                                    if (packet.buttonNum() == 0 || packet.buttonNum() == 2) { // Paper - See #11465, workaround for rebound middle clicks in survival, regular middle clicks still don't send a packet
                                        click = ClickType.MIDDLE;
                                        if (slotIndex < 0) {
                                            action = InventoryAction.NOTHING;
                                        } else {
                                            Slot slot = this.player.containerMenu.getSlot(slotIndex);
                                            if (slot != null && slot.hasItem() && this.player.getAbilities().instabuild && this.player.containerMenu.getCarried().isEmpty()) {
                                                action = InventoryAction.CLONE_STACK;
                                            } else {
                                                action = InventoryAction.NOTHING;
                                            }
                                        }
                                    } else {
                                        click = ClickType.UNKNOWN;
                                        action = InventoryAction.UNKNOWN;
                                    }
                                    break;
                                case THROW:
                                    if (slotIndex >= 0) {
                                        if (packet.buttonNum() == 0) {
                                            click = ClickType.DROP;
                                            Slot slot = this.player.containerMenu.getSlot(slotIndex);
                                            if (slot != null && slot.hasItem() && slot.mayPickup(this.player) && !slot.getItem().isEmpty() && slot.getItem().getItem() != Items.AIR) {
                                                action = InventoryAction.DROP_ONE_SLOT;
                                            } else {
                                                action = InventoryAction.NOTHING;
                                            }
                                        } else if (packet.buttonNum() == 1) {
                                            click = ClickType.CONTROL_DROP;
                                            Slot slot = this.player.containerMenu.getSlot(slotIndex);
                                            if (slot != null && slot.hasItem() && slot.mayPickup(this.player) && !slot.getItem().isEmpty() && slot.getItem().getItem() != Items.AIR) {
                                                action = InventoryAction.DROP_ALL_SLOT;
                                            } else {
                                                action = InventoryAction.NOTHING;
                                            }
                                        }
                                    } else {
                                        // Sane default (because this happens when they are holding nothing. Don't ask why.)
                                        click = ClickType.LEFT;
                                        if (packet.buttonNum() == 1) {
                                            click = ClickType.RIGHT;
                                        }
                                        action = InventoryAction.NOTHING;
                                    }
                                    break;
                                case QUICK_CRAFT:
                                    // Paper start - Fix CraftBukkit drag system
                                    net.minecraft.world.inventory.AbstractContainerMenu containerMenu = this.player.containerMenu;
                                    int currentStatus = this.player.containerMenu.quickcraftStatus;
                                    int newStatus = net.minecraft.world.inventory.AbstractContainerMenu.getQuickcraftHeader(packet.buttonNum());
                                    if ((currentStatus != net.minecraft.world.inventory.AbstractContainerMenu.QUICKCRAFT_HEADER_CONTINUE || newStatus != net.minecraft.world.inventory.AbstractContainerMenu.QUICKCRAFT_HEADER_END && currentStatus != newStatus)) {
                                    } else if (containerMenu.getCarried().isEmpty()) {
                                    } else if (newStatus == net.minecraft.world.inventory.AbstractContainerMenu.QUICKCRAFT_HEADER_START) {
                                    } else if (newStatus == net.minecraft.world.inventory.AbstractContainerMenu.QUICKCRAFT_HEADER_CONTINUE) {
                                    } else if (newStatus == net.minecraft.world.inventory.AbstractContainerMenu.QUICKCRAFT_HEADER_END) {
                                        if (!this.player.containerMenu.quickcraftSlots.isEmpty()) {
                                            if (this.player.containerMenu.quickcraftSlots.size() == 1) {
                                                int index = containerMenu.quickcraftSlots.iterator().next().index;
                                                containerMenu.resetQuickCraft();
                                                this.handleContainerClick(new ServerboundContainerClickPacket(packet.containerId(), packet.stateId(), (short) index, (byte) containerMenu.quickcraftType, net.minecraft.world.inventory.ContainerInput.PICKUP, packet.changedSlots(), packet.carriedItem()));
                                                return;
                                            }
                                        }
                                    }
                                    // Paper end - Fix CraftBukkit drag system
                                    this.player.containerMenu.clicked(slotIndex, packet.buttonNum(), packet.containerInput(), this.player);
                                    break;
                                case PICKUP_ALL:
                                    click = ClickType.DOUBLE_CLICK;
                                    action = InventoryAction.NOTHING;
                                    if (slotIndex >= 0 && !this.player.containerMenu.getCarried().isEmpty()) {
                                        ItemStack cursor = this.player.containerMenu.getCarried();
                                        action = InventoryAction.NOTHING;
                                        // Quick check for if we have any of the item
                                        if (inventory.getTopInventory().contains(org.bukkit.craftbukkit.inventory.CraftItemType.minecraftToBukkit(cursor.getItem())) || inventory.getBottomInventory().contains(org.bukkit.craftbukkit.inventory.CraftItemType.minecraftToBukkit(cursor.getItem()))) {
                                            action = InventoryAction.COLLECT_TO_CURSOR;
                                        }
                                    }
                                    break;
                                default:
                                    break;
                            }

                            if (packet.containerInput() != net.minecraft.world.inventory.ContainerInput.QUICK_CRAFT) {
                                // If a non quick craft packet is emitted by the client while in quick crafting, the server will reset quick crafting and
                                // discard any further packet action.
                                if (this.player.containerMenu.quickcraftStatus != 0) {
                                    action = InventoryAction.NOTHING;
                                }

                                if (click == ClickType.NUMBER_KEY) {
                                    event = new InventoryClickEvent(inventory, type, slotIndex, click, action, packet.buttonNum());
                                } else {
                                    event = new InventoryClickEvent(inventory, type, slotIndex, click, action);
                                }

                                org.bukkit.inventory.Inventory top = inventory.getTopInventory();
                                if (slotIndex == 0 && top instanceof final org.bukkit.inventory.CraftingInventory craftingInv) {
                                    org.bukkit.inventory.Recipe recipe = craftingInv.getRecipe();
                                    if (recipe != null) {
                                        if (click == ClickType.NUMBER_KEY) {
                                            event = new CraftItemEvent(recipe, inventory, type, slotIndex, click, action, packet.buttonNum());
                                        } else {
                                            event = new CraftItemEvent(recipe, inventory, type, slotIndex, click, action);
                                        }
                                    }
                                }

                                if (slotIndex == 3 && top instanceof final org.bukkit.inventory.SmithingInventory smithingInv) {
                                    org.bukkit.inventory.ItemStack result = smithingInv.getResult();
                                    if (result != null) {
                                        if (click == ClickType.NUMBER_KEY) {
                                            event = new SmithItemEvent(inventory, type, slotIndex, click, action, packet.buttonNum());
                                        } else {
                                            event = new SmithItemEvent(inventory, type, slotIndex, click, action);
                                        }
                                    }
                                }

                                // Paper start - cartography item event
                                if (slotIndex == net.minecraft.world.inventory.CartographyTableMenu.RESULT_SLOT && top instanceof org.bukkit.inventory.CartographyInventory cartographyInventory) {
                                    org.bukkit.inventory.ItemStack result = cartographyInventory.getResult();
                                    if (result != null && !result.isEmpty()) {
                                        if (click == ClickType.NUMBER_KEY) {
                                            event = new io.papermc.paper.event.player.CartographyItemEvent(inventory, type, slotIndex, click, action, packet.buttonNum());
                                        } else {
                                            event = new io.papermc.paper.event.player.CartographyItemEvent(inventory, type, slotIndex, click, action);
                                        }
                                    }
                                }
                                // Paper end - cartography item event

                                event.setCancelled(cancelled);
                                net.minecraft.world.inventory.AbstractContainerMenu oldContainer = this.player.containerMenu; // SPIGOT-1224
                                this.cserver.getPluginManager().callEvent(event);
                                if (this.player.containerMenu != oldContainer) {
                                    this.player.containerMenu.resumeRemoteUpdates();
                                    this.player.containerMenu.broadcastFullState();
                                    return;
                                }

                                if (event.getResult() != org.bukkit.event.Event.Result.DENY) { // if denied, synchronizing is fully handled by broadcastChanges at the end
                                    this.player.containerMenu.clicked(slotIndex, packet.buttonNum(), packet.containerInput(), this.player);
                                }

                                if (event instanceof CraftItemEvent || event instanceof SmithItemEvent) {
                                    // Need to update the inventory on crafting to
                                    // correctly support custom recipes
                                    this.player.containerMenu.sendAllDataToRemote();
                                }
                            }
                            // CraftBukkit end
        """);
        source.insert("after ServerGamePacketListenerImpl/handleContainerClick(ServerboundContainerClickPacket)/if [4/4]", """
                            if (packet.buttonNum() == Inventory.SLOT_OFFHAND && this.player.containerMenu != this.player.inventoryMenu) this.player.containerSynchronizer.sendOffHandSlotChange(); // Paper - update offhand data when the player is clicking in an inventory not their own as the sychronizer does not include offhand slots
                            if (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) this.player.detectEquipmentUpdates(); // Paper - Force update attributes.
        """);
        source.insert("before ServerGamePacketListenerImpl/handlePlaceRecipe(ServerboundPlaceRecipePacket)/call ensureRunningOnSameThread", """
                // Paper start - auto recipe limit
                if (!org.bukkit.Bukkit.isPrimaryThread()) {
                    if (!this.recipeSpamPackets.isIncrementAndUnderThreshold()) {
                        this.disconnectAsync(net.minecraft.network.chat.Component.translatable("disconnect.spam"), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM); // Paper - kick event cause // Paper - add proper async disconnect
                        return;
                    }
                }
                // Paper end - auto recipe limit
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("ServerGamePacketListenerImpl/handlePlaceRecipe(ServerboundPlaceRecipePacket)/call stillValid", """
                        if (!this.player.containerMenu.stillValidWithApi(this.player)) { // Paper - InventoryViewBuilder#validator
            """);
        }
        source.insert("before ServerGamePacketListenerImpl/handlePlaceRecipe(ServerboundPlaceRecipePacket)/call handlePlacement", """
                                    // Paper start - Add PlayerRecipeBookClickEvent
                                    NamespacedKey recipeName = org.bukkit.craftbukkit.util.CraftNamespacedKey.fromMinecraft(recipe.id().identifier());
                                    boolean makeAll = packet.useMaxItems();
                                    com.destroystokyo.paper.event.player.PlayerRecipeBookClickEvent paperEvent = new com.destroystokyo.paper.event.player.PlayerRecipeBookClickEvent(
                                        this.player.getBukkitEntity(), recipeName, makeAll
                                    );
                                    if (!paperEvent.callEvent()) {
                                        return;
                                    }
                                    recipeName = paperEvent.getRecipe();
                                    makeAll = paperEvent.isMakeAll();
                                    if (org.bukkit.event.player.PlayerRecipeBookClickEvent.getHandlerList().getRegisteredListeners().length > 0) {
                                        // Paper end - Add PlayerRecipeBookClickEvent
                                        // CraftBukkit start - implement PlayerRecipeBookClickEvent
                                        org.bukkit.inventory.Recipe bukkitRecipe = this.cserver.getRecipe(recipeName); // Paper - Add PlayerRecipeBookClickEvent - forward to legacy event
                                        if (bukkitRecipe == null) {
                                            return;
                                        }
                                        // Paper start - Add PlayerRecipeBookClickEvent - forward to legacy event
                                        org.bukkit.event.player.PlayerRecipeBookClickEvent event = CraftEventFactory.callRecipeBookClickEvent(this.player, bukkitRecipe, makeAll);
                                        recipeName = ((org.bukkit.Keyed) event.getRecipe()).getKey();
                                        makeAll = event.isShiftClick();
                                    }
                                    if (!(this.player.containerMenu instanceof RecipeBookMenu)) {
                                        return;
                                    }
                                    // Paper end - Add PlayerRecipeBookClickEvent - forward to legacy event

                                    // Cast to keyed should be safe as the recipe will never be a MerchantRecipe.
                                    recipe = this.server.getRecipeManager().byKey(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, org.bukkit.craftbukkit.util.CraftNamespacedKey.toMinecraft(recipeName))).orElse(null); // Paper - Add PlayerRecipeBookClickEvent - forward to legacy event
                                    if (recipe == null) {
                                        return;
                                    }

        """);
        source.replace("ServerGamePacketListenerImpl/handlePlaceRecipe(ServerboundPlaceRecipePacket)/call isCreative", """
                                        makeAll, this.player.isCreative(), recipe, this.player.level(), this.player.getInventory()
        """);
        source.insert("before ServerGamePacketListenerImpl/handlePlaceRecipe(ServerboundPlaceRecipePacket)/use postPlaceAction", """
                                    // CraftBukkit end
        """);
        source.insert("before ServerGamePacketListenerImpl/handleContainerButtonClick(ServerboundContainerButtonClickPacket)/call resetLastActionTime", """
                if (this.player.isImmobile()) return; // CraftBukkit
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("ServerGamePacketListenerImpl/handleContainerButtonClick(ServerboundContainerButtonClickPacket)/call stillValid", """
                        if (!this.player.containerMenu.stillValidWithApi(this.player)) { // Paper - InventoryViewBuilder#validator
            """);
        }
        source.insert("after ServerGamePacketListenerImpl/handleContainerButtonClick(ServerboundContainerButtonClickPacket)/if [3/3]", """
                        if (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) this.player.detectEquipmentUpdates(); // Paper - Force update attributes.
        """);
        source.insert("before ServerGamePacketListenerImpl/handleSetCreativeModeSlot(ServerboundSetCreativeModeSlotPacket)/use validSlot", """
                    if (drop || (validSlot && !ItemStack.matches(this.player.inventoryMenu.getSlot(packet.slotNum()).getItem(), packet.itemStack()))) { // Insist on valid slot
                        // CraftBukkit start - Call click event
                        org.bukkit.inventory.InventoryView inventory = this.player.inventoryMenu.getBukkitView();
                        org.bukkit.inventory.ItemStack item = CraftItemStack.asBukkitCopy(packet.itemStack());

                        SlotType type = SlotType.QUICKBAR;
                        if (drop) {
                            type = SlotType.OUTSIDE;
                        } else if (packet.slotNum() < 36) {
                            if (packet.slotNum() >= 5 && packet.slotNum() < 9) {
                                type = SlotType.ARMOR;
                            } else {
                                type = SlotType.CONTAINER;
                            }
                        }
                        InventoryCreativeEvent event = new InventoryCreativeEvent(inventory, type, drop ? net.minecraft.world.inventory.AbstractContainerMenu.SLOT_CLICKED_OUTSIDE : packet.slotNum(), item);
                        this.cserver.getPluginManager().callEvent(event);

                        itemStack = CraftItemStack.asNMSCopy(event.getCursor());

                        switch (event.getResult()) {
                            case ALLOW:
                                // Plugin cleared the id / stacksize checks
                                validData = true;
                                break;
                            case DEFAULT:
                                break;
                            case DENY:
                                // Reset the slot
                                if (packet.slotNum() >= 0) {
                                    this.player.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket(this.player.inventoryMenu.containerId, this.player.inventoryMenu.incrementStateId(), packet.slotNum(), this.player.inventoryMenu.getSlot(packet.slotNum()).getItem()));
                                    this.player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCursorItemPacket(ItemStack.EMPTY.copy())); // Paper - correctly set cursor
                                }
                                return;
                        }
                    }
                    // CraftBukkit end
        """);
        source.insert("before ServerGamePacketListenerImpl/handleSetCreativeModeSlot(ServerboundSetCreativeModeSlotPacket)/use drop", """
                        if (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) this.player.detectEquipmentUpdates(); // Paper - Force update attributes.
        """);
        source.replace("ServerGamePacketListenerImpl/handleSignUpdate(ServerboundSignUpdatePacket)/call map", """
                // Paper start - limit client sign length
                final java.util.function.UnaryOperator<String> lineLimiter = line -> {
                    if (MAX_SIGN_LINE_LENGTH <= 0) return line;
                    final int maxLength = line.codePoints().limit(MAX_SIGN_LINE_LENGTH).map(Character::charCount).sum();
                    if (line.length() > maxLength) return line.substring(0, maxLength);
                    return line;
                };
                List<String> lines = packet.lines().stream().map(lineLimiter).map(ChatFormatting::stripFormatting).collect(Collectors.toList());
                // Paper end - limit client sign length
        """);
        source.insert("before ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<FilteredText>)/call resetLastActionTime", """
                if (this.player.isImmobile()) return; // CraftBukkit
        """);
        source.insert("before ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<FilteredText>)/call getBlockEntity", """
                    // Paper start - Add API for client-side signs
                    if (!new io.papermc.paper.event.packet.UncheckedSignChangeEvent(
                        this.player.getBukkitEntity(),
                        io.papermc.paper.util.MCUtil.toPosition(pos),
                        org.bukkit.craftbukkit.block.sign.CraftSignSide.fromVanilla(packet.slot()),
                        lines.stream().<net.kyori.adventure.text.Component>map(line -> net.kyori.adventure.text.Component.text(line.raw())).toList())
                        .callEvent()) {
                        return;
                    }
                    // Paper end - Add API for client-side signs
        """);
        source.replace("ServerGamePacketListenerImpl/handlePlayerAbilities(ServerboundPlayerAbilitiesPacket)/call isFlying", """
                // CraftBukkit start
                if (this.player.getAbilities().mayfly && this.player.getAbilities().flying != packet.isFlying()) {
                    PlayerToggleFlightEvent event = new PlayerToggleFlightEvent(this.player.getBukkitEntity(), packet.isFlying());
                    this.cserver.getPluginManager().callEvent(event);
                    if (!event.isCancelled()) {
                        this.player.getAbilities().flying = packet.isFlying(); // Actually set the player's flying status
                    } else {
                        this.player.onUpdateAbilities(); // Tell the player their ability was reverted
                    }
                }
                // CraftBukkit end
        """);
        source.insert("before ServerGamePacketListenerImpl/handleClientInformation(ServerboundClientInformationPacket)/wasHatShown", """
                // Paper start - do not accept invalid information
                if (packet.information().viewDistance() < 0) {
                    LOGGER.warn("Disconnecting {} for invalid view distance: {}", this.player.getScoreboardName(), packet.information().viewDistance());
                    this.disconnect(Component.literal("Invalid client settings"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION);
                    return;
                }
                // Paper end - do not accept invalid information
        """);
        source.insert("before ServerGamePacketListenerImpl/handleClientInformation(ServerboundClientInformationPacket)/not_equal_to", """
                this.connection.channel.attr(io.papermc.paper.adventure.PaperAdventure.LOCALE_ATTRIBUTE).set(net.kyori.adventure.translation.Translator.parseLocale(packet.information().language())); // Paper
        """);
        source.replace("ServerGamePacketListenerImpl/handleChangeDifficulty(ServerboundChangeDifficultyPacket)/call setDifficulty", """
                    // this.server.setDifficulty(packet.difficulty(), false); // Paper - per level difficulty; don't allow clients to change this
        """);
        source.replace("ServerGamePacketListenerImpl/handleChangeGameMode(ServerboundChangeGameModePacket)/call check", """
                if (!GameModeCommand.PERMISSION_CHECK.check(this.player.permissions()) && !this.player.getBukkitEntity().hasPermission("minecraft.command.gamemode")) { // Paper - add permission check
        """);
        source.replace("ServerGamePacketListenerImpl/handleChangeGameMode(ServerboundChangeGameModePacket)/call setGameMode", """
                    GameModeCommand.setGameMode(this.player.createCommandSourceStack(), this.player, packet.mode(), org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.GAMEMODE_SWITCHER); // Paper - add cause
        """);
        source.replace("ServerGamePacketListenerImpl/handleChatSessionUpdate(ServerboundChatSessionUpdatePacket)/access EXPIRED_PROFILE_PUBLIC_KEY", """
                        this.disconnect(ProfilePublicKey.EXPIRED_PROFILE_PUBLIC_KEY, org.bukkit.event.player.PlayerKickEvent.Cause.EXPIRED_PROFILE_PUBLIC_KEY); // Paper - kick event causes
        """);
        source.replace("before ServerGamePacketListenerImpl/handleChatSessionUpdate(ServerboundChatSessionUpdatePacket)/call error", "after ServerGamePacketListenerImpl/handleChatSessionUpdate(ServerboundChatSessionUpdatePacket)/call getComponent", """
                            // LOGGER.error("Failed to validate profile key", e); // Paper - Improve logging and errors
                            this.disconnect(e.getComponent(), e.kickCause); // Paper - kick event causes
        """);
        source.insert("before ServerGamePacketListenerImpl/handleConfigurationAcknowledged(ServerboundConfigurationAcknowledgedPacket)/call setupInboundProtocol", """
                final ServerConfigurationPacketListenerImpl listener = new ServerConfigurationPacketListenerImpl(this.server, this.connection, this.createCookie(this.player.clientInformation())); // Paper
        """);
        source.replace("ServerGamePacketListenerImpl/handleConfigurationAcknowledged(ServerboundConfigurationAcknowledgedPacket)/call createCookie", """
                        listener // Paper
        """);
        source.insert("after ServerGamePacketListenerImpl/handleConfigurationAcknowledged(ServerboundConfigurationAcknowledgedPacket)/call setupInboundProtocol", """
                new io.papermc.paper.event.connection.configuration.PlayerConnectionReconfigureEvent(listener.paperConnection).callEvent(); // Paper
        """);
        source.insert("before ServerGamePacketListenerImpl/resetPlayerChatState(RemoteChatSession)/call getUUID", """
                this.hasLoggedExpiry = false; // Paper - Prevent causing expired keys from impacting new joins
        """);
        source.insert("before ServerGamePacketListenerImpl/resetPlayerChatState(RemoteChatSession)/call setChatSession", """
                            this.server.executeBlocking(() -> { // Paper - Broadcast chat session update sync
        """);
        source.replace("ServerGamePacketListenerImpl/resetPlayerChatState(RemoteChatSession)/call of", """
                                    new ClientboundPlayerInfoUpdatePacket(EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.INITIALIZE_CHAT), List.of(this.player)), this.player // Paper - Use single player info update packet on join
        """);
        source.insert("after ServerGamePacketListenerImpl/resetPlayerChatState(RemoteChatSession)/call broadcastAll", "                    });\n");
        if (source.version().equals("26.3")) {
            source.insert("after ServerGamePacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/packet", """
                    super.handleCustomPayload(packet); // Paper
            """);
        }
        source.insert("before ServerGamePacketListenerImpl/handleClientTickEnd(ServerboundClientTickEndPacket)/logical_complement", """
                this.tickEndEvent.callEvent(); // Paper - add client tick end event
        """);
        source.replace("ServerGamePacketListenerImpl/tickClientLoadTimeout()/greater_than", """
                if (this.clientLoadedTimeoutTimer > 1) { // Paper - Add PlayerLoadedWorldEvent - only reduce till 1, let the below else-if call #markClientLoaded to trigger event and reduce to 0
        """);
        source.replace("after ServerGamePacketListenerImpl/tickClientLoadTimeout()/postfix_decrement", "after ServerGamePacketListenerImpl/tickClientLoadTimeout()/if", """
                } else if (this.clientLoadedTimeoutTimer == 1) this.markClientLoaded(true); // Paper - Add PlayerLoadedWorldEvent - decrement by calling #markClientLoaded which will set the value to 0 *and* call the event.
        """);
        source.insert("before ServerGamePacketListenerImpl/markClientLoaded()", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Add PlayerLoadedWorldEvent
        """);
        source.insert("before ServerGamePacketListenerImpl/markClientLoaded()/use this", """
                // Paper start - Add PlayerLoadedWorldEvent
                this.markClientLoaded(false);
            }

            private void markClientLoaded(boolean timeout) {
                if (!hasClientLoaded()) {
                    final io.papermc.paper.event.player.PlayerClientLoadedWorldEvent event = new io.papermc.paper.event.player.PlayerClientLoadedWorldEvent(this.player.getBukkitEntity(), timeout);
                    event.callEvent();
                }
                // Paper end - Add PlayerLoadedWorldEvent
        """);
        source.insert("after ServerGamePacketListenerImpl/restartClientLoadTimerAfterRespawn()", """

            // Paper start - Add fail move event
            private io.papermc.paper.event.player.PlayerFailMoveEvent fireFailMove(io.papermc.paper.event.player.PlayerFailMoveEvent.FailReason failReason,
                                                                                   double targetX, double targetY, double targetZ, float targetYRot, float targetXRot, boolean logWarning) {
                org.bukkit.entity.Player player = this.getCraftPlayer();
                Location from = new Location(player.getWorld(), this.lastPosX, this.lastPosY, this.lastPosZ, this.lastYRot, this.lastXRot);
                Location to = new Location(player.getWorld(), targetX, targetY, targetZ, targetYRot, targetXRot);
                io.papermc.paper.event.player.PlayerFailMoveEvent event = new io.papermc.paper.event.player.PlayerFailMoveEvent(player, failReason,
                    false, logWarning, from, to);
                event.callEvent();
                return event;
            }
            // Paper end - Add fail move event

            // Paper start - add utilities
            public org.bukkit.craftbukkit.entity.CraftPlayer getCraftPlayer() {
                return this.player == null ? null : this.player.getBukkitEntity();
            }

            @Override
            public void disconnectAsync(final net.minecraft.network.DisconnectionDetails disconnectionInfo) {
                if (this.cserver.isPrimaryThread()) {
                    this.disconnect(disconnectionInfo);
                    return;
                }

                this.connection.setReadOnly();
                this.server.scheduleOnMain(() -> {
                    this.disconnect(disconnectionInfo);
                    if (this.player.quitReason == null) {
                        // cancelled
                        this.connection.enableAutoRead();
                    }
                });
            }

            public final boolean isDisconnected() {
                return (!this.player.joining && !this.connection.isConnected());
            }

            @Override
            public void handleResourcePackResponse(final net.minecraft.network.protocol.common.ServerboundResourcePackPacket packet) {
                super.handleResourcePackResponse(packet);
                // Paper start - store last pack status
                org.bukkit.event.player.PlayerResourcePackStatusEvent.Status packStatus = org.bukkit.event.player.PlayerResourcePackStatusEvent.Status.values()[packet.action().ordinal()];
                this.connection.resourcePackStatus = packStatus;
                this.cserver.getPluginManager().callEvent(new org.bukkit.event.player.PlayerResourcePackStatusEvent(this.getCraftPlayer(), packet.id(), packStatus)); // CraftBukkit
                // Paper end - store last pack status
            }

            // Paper start - adventure
            public void disconnect(final net.kyori.adventure.text.Component reason) {
                this.disconnect(reason, org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN);
            }

            public void disconnect(final net.kyori.adventure.text.Component reason, org.bukkit.event.player.PlayerKickEvent.Cause cause) {
                this.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(reason), io.papermc.paper.connection.DisconnectionReason.game(cause));
            }

            public void disconnect(final Component reason, org.bukkit.event.player.PlayerKickEvent.Cause cause) {
                this.disconnect(reason, io.papermc.paper.connection.DisconnectionReason.game(cause));
            }

            public void disconnectAsync(net.kyori.adventure.text.Component reason, org.bukkit.event.player.PlayerKickEvent.Cause cause) {
                this.disconnectAsync(io.papermc.paper.adventure.PaperAdventure.asVanilla(reason), cause);
            }

            public void disconnectAsync(Component reason, org.bukkit.event.player.PlayerKickEvent.Cause cause) {
                this.disconnectAsync(reason, io.papermc.paper.connection.DisconnectionReason.game(cause));
            }

            @Override
            public io.papermc.paper.connection.PaperPlayerGameConnection paperConnection() {
                return this.playerGameConnection;
            }
            // Paper end
        """);
    }
}
