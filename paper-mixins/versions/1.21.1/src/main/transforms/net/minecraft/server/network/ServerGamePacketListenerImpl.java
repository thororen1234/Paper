package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerGamePacketListenerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access ChatType", """
        import net.minecraft.network.chat.ChatDecorator;
        """);
        source.insert("before access Pair", """
        import io.papermc.paper.adventure.ChatProcessor; // Paper
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        """);
        source.insert("after ServerGamePacketListenerImpl/chatSpamTickCount", """
            private final java.util.concurrent.atomic.AtomicInteger tabSpamLimiter = new java.util.concurrent.atomic.AtomicInteger(); // Paper - configurable tab spam limits
            private final java.util.concurrent.atomic.AtomicInteger recipeSpamPackets =  new java.util.concurrent.atomic.AtomicInteger(); // Paper - auto recipe limit
        """);
        source.insert("after ServerGamePacketListenerImpl/chatSession", """
            private boolean hasLoggedExpiry = false; // Paper - Prevent causing expired keys from impacting new joins
        """);
        source.insert("after ServerGamePacketListenerImpl/waitingForSwitchToConfig", """
            private static final int MAX_SIGN_LINE_LENGTH = Integer.getInteger("Paper.maxSignLength", 80); // Paper - Limit client sign length
        """);
        source.replace("after ServerGamePacketListenerImpl/tick()/modifiers", "after ServerGamePacketListenerImpl/tick()/call startTiming", "");
        source.replace("after ServerGamePacketListenerImpl/tick()/call warn [1/2]", "before ServerGamePacketListenerImpl/tick()/return [1/2]", """
                        this.disconnect(io.papermc.paper.configuration.GlobalConfiguration.get().messages.kick.flyingPlayer, org.bukkit.event.player.PlayerKickEvent.Cause.FLYING_PLAYER); // Paper - use configurable kick message & kick event cause
        """);
        source.replace("after ServerGamePacketListenerImpl/tick()/call warn [2/2]", "before ServerGamePacketListenerImpl/tick()/return [2/2]", """
                            this.disconnect(io.papermc.paper.configuration.GlobalConfiguration.get().messages.kick.flyingVehicle, org.bukkit.event.player.PlayerKickEvent.Cause.FLYING_VEHICLE); // Paper - use configurable kick message & kick event cause
        """);
        source.insert("after ServerGamePacketListenerImpl/tick()/spam", """
                if (tabSpamLimiter.get() > 0) tabSpamLimiter.getAndDecrement(); // Paper - configurable tab spam limits
                if (recipeSpamPackets.get() > 0) recipeSpamPackets.getAndDecrement(); // Paper - auto recipe limit
        """);
        source.replace("ServerGamePacketListenerImpl/tick()/multiply", """
                if (this.player.getLastActionTime() > 0L && this.server.getPlayerIdleTimeout() > 0 && Util.getMillis() - this.player.getLastActionTime() > (long) this.server.getPlayerIdleTimeout() * 1000L * 60L && !this.player.wonGame) { // Paper - Prevent AFK kick while watching end credits
        """);
        source.replace("after ServerGamePacketListenerImpl/tick()/call resetLastActionTime", "tail ServerGamePacketListenerImpl/tick()/block [12/12]", """
                    this.disconnect((Component) Component.translatable("multiplayer.disconnect.idling"), org.bukkit.event.player.PlayerKickEvent.Cause.IDLING); // Paper - kick event cause
        """);
        source.replace("ServerGamePacketListenerImpl/tick()/call stopTiming", """

                // Paper start - Prevent causing expired keys from impacting new joins
                if (!hasLoggedExpiry && this.chatSession != null && this.chatSession.profilePublicKey().data().hasExpired()) {
                    LOGGER.info("Player profile key for {} has expired!", this.player.getName().getString());
                    hasLoggedExpiry = true;
                }
                // Paper end - Prevent causing expired keys from impacting new joins
        """);
        source.replace("ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/call disconnect", """
                    this.disconnect((Component) Component.translatable("multiplayer.disconnect.invalid_vehicle_movement"), org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_VEHICLE_MOVEMENT); // Paper - kick event cause
        """);
        source.insert("after ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/entity", """
                    // Paper start - Don't allow vehicle movement from players while teleporting
                    if (this.awaitingPositionFromClient != null || this.player.isImmobile() || entity.isRemoved()) {
                        return;
                    }
                    // Paper end - Don't allow vehicle movement from players while teleporting
        """);
        source.replace("before ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/d0", "after ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/d5", """
                        double d0 = entity.getX();final double fromX = d0; // Paper - OBFHELPER
                        double d1 = entity.getY();final double fromY = d1; // Paper - OBFHELPER
                        double d2 = entity.getZ();final double fromZ = d2; // Paper - OBFHELPER
                        double d3 = ServerGamePacketListenerImpl.clampHorizontal(packet.getX()); final double toX = d3; // Paper - OBFHELPER
                        double d4 = ServerGamePacketListenerImpl.clampVertical(packet.getY()); final double toY = d4; // Paper - OBFHELPER
                        double d5 = ServerGamePacketListenerImpl.clampHorizontal(packet.getZ()); final double toZ = d5; // Paper - OBFHELPER
        """);
        source.replace("after ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/d9", "after ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/d10", """
                        // Paper start - fix large move vectors killing the server
                        double currDeltaX = toX - fromX;
                        double currDeltaY = toY - fromY;
                        double currDeltaZ = toZ - fromZ;
                        double d10 = Math.max(d6 * d6 + d7 * d7 + d8 * d8, (currDeltaX * currDeltaX + currDeltaY * currDeltaY + currDeltaZ * currDeltaZ) - 1);
                        double otherFieldX = d3 - this.vehicleLastGoodX;
                        double otherFieldY = d4 - this.vehicleLastGoodY - 1.0E-6D;
                        double otherFieldZ = d5 - this.vehicleLastGoodZ;
                        d10 = Math.max(d10, (otherFieldX * otherFieldX + otherFieldY * otherFieldY + otherFieldZ * otherFieldZ) - 1);
                        // Paper end - fix large move vectors killing the server
        """);
        source.insert("before ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/call isSingleplayerOwner", """
                        // Paper start - Prevent moving into unloaded chunks
                        if (this.player.level().paperConfig().chunks.preventMovingIntoUnloadedChunks && (
                            !worldserver.areChunksLoadedForMove(this.player.getBoundingBox().expandTowards(new Vec3(toX, toY, toZ).subtract(this.player.position()))) ||
                                !worldserver.areChunksLoadedForMove(entity.getBoundingBox().expandTowards(new Vec3(toX, toY, toZ).subtract(entity.position())))
                            )) {
                            this.connection.send(new ClientboundMoveVehiclePacket(entity));
                            return;
                        }
                        // Paper end - Prevent moving into unloaded chunks

        """);
        source.replace("ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/flag", """
                        AABB oldBox = entity.getBoundingBox(); // Paper - copy from player movement packet
        """);
        source.replace("before ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/minus [7/15]", "before ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/flag1", """
                        d6 = d3 - this.vehicleLastGoodX; // Paper - diff on change, used for checking large move vectors above
                        d7 = d4 - this.vehicleLastGoodY - 1.0E-6D; // Paper - diff on change, used for checking large move vectors above
                        d8 = d5 - this.vehicleLastGoodZ; // Paper - diff on change, used for checking large move vectors above
        """);
        source.insert("before ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/d11", """
                        boolean didCollide = toX != entity.getX() || toY != entity.getY() || toZ != entity.getZ(); // Paper - needed here as the difference in Y can be reset - also note: this is only a guess at whether collisions took place, floating point errors can make this true when it shouldn't be...
        """);
        source.replace("after ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/access movedWronglyThreshold", "before ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/call sqrt", """
                            flag2 = true; // Paper - diff on change, this should be moved wrongly
        """);
        source.replace("ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/flag3", "");
        source.replace("ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/use flag", """
                        // Paper start - optimise out extra getCubes
                        boolean teleportBack = flag2; // violating this is always a fail
                        if (!teleportBack) {
                            // note: only call after setLocation, or else getBoundingBox is wrong
                            AABB newBox = entity.getBoundingBox();
                            if (didCollide || !oldBox.equals(newBox)) {
                                teleportBack = this.hasNewCollision(worldserver, entity, oldBox, newBox);
                            } // else: no collision at all detected, why do we care?
                        }
                        if (teleportBack) { // Paper end - optimise out extra getCubes
        """);
        source.replace("head ServerGamePacketListenerImpl/noBlocksAround(Entity)", "tail ServerGamePacketListenerImpl/noBlocksAround(Entity)", """
                // Paper start - stop using streams, this is already a known fixed problem in Entity#move
                AABB box = entity.getBoundingBox().inflate(0.0625D).expandTowards(0.0D, -0.55D, 0.0D);
                int minX = Mth.floor(box.minX);
                int minY = Mth.floor(box.minY);
                int minZ = Mth.floor(box.minZ);
                int maxX = Mth.floor(box.maxX);
                int maxY = Mth.floor(box.maxY);
                int maxZ = Mth.floor(box.maxZ);

                Level world = entity.level();
                BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

                for (int y = minY; y <= maxY; ++y) {
                    for (int z = minZ; z <= maxZ; ++z) {
                        for (int x = minX; x <= maxX; ++x) {
                            pos.set(x, y, z);
                            BlockState type = world.getBlockStateIfLoaded(pos);
                            if (type != null && !type.isAir()) {
                                return false;
                            }
                        }
                    }
                }

                return true;
                // Paper end - stop using streams, this is already a known fixed problem in Entity#move
        """);
        source.replace("before ServerGamePacketListenerImpl/handleAcceptTeleportPacket(ServerboundAcceptTeleportationPacket)/type_cast", "before ServerGamePacketListenerImpl/handleAcceptTeleportPacket(ServerboundAcceptTeleportationPacket)/return", """
                        this.disconnect((Component) Component.translatable("multiplayer.disconnect.invalid_player_movement"), org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PLAYER_MOVEMENT); // Paper - kick event cause
        """);
        source.replace("ServerGamePacketListenerImpl/handleAcceptTeleportPacket(ServerboundAcceptTeleportationPacket)/call getYRot", """
                    this.player.moveTo(this.awaitingPositionFromClient.x, this.awaitingPositionFromClient.y, this.awaitingPositionFromClient.z, this.player.getYRot(), this.player.getXRot()); // Paper - Fix Entity Teleportation and cancel velocity if teleported
        """);
        source.insert("before ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)", """
            // Paper start - AsyncTabCompleteEvent
            private static final java.util.concurrent.ExecutorService TAB_COMPLETE_EXECUTOR = java.util.concurrent.Executors.newFixedThreadPool(4,
                new com.google.common.util.concurrent.ThreadFactoryBuilder().setDaemon(true).setNameFormat("Async Tab Complete Thread - #%d").setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(net.minecraft.server.MinecraftServer.LOGGER)).build());
            // Paper end - AsyncTabCompleteEvent
        """);
        source.replace("after ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/packet", "after ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/call serverLevel", """
                // PacketUtils.ensureRunningOnSameThread(packet, this, this.player.serverLevel()); // Paper - AsyncTabCompleteEvent; run this async
        """);
        source.replace("before ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/call isOp", "after ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/string_literal", """
                if (this.chatSpamTickCount.addAndGet(io.papermc.paper.configuration.GlobalConfiguration.get().spamLimiter.tabSpamIncrement) > io.papermc.paper.configuration.GlobalConfiguration.get().spamLimiter.tabSpamLimit && !this.server.getPlayerList().isOp(this.player.getGameProfile())) { // Paper - configurable tab spam limits
                    this.disconnectAsync(Component.translatable("disconnect.spam"), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM); // Paper - Kick event cause // Paper - add proper async disconnect
        """);
        source.insert("before ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/stringreader", """
                // Paper start - Don't suggest if tab-complete is disabled
                if (org.spigotmc.SpigotConfig.tabComplete < 0) {
                    return;
                }
                // Paper end - Don't suggest if tab-complete is disabled
                // Paper start
                final int index;
                if (packet.getCommand().length() > 64 && ((index = packet.getCommand().indexOf(' ')) == -1 || index >= 64)) {
                    this.disconnectAsync(Component.translatable("disconnect.spam"), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM); // Paper - add proper async disconnect
                    return;
                }
                // Paper end
                // Paper start - AsyncTabCompleteEvent
                TAB_COMPLETE_EXECUTOR.execute(() -> this.handleCustomCommandSuggestions0(packet));
            }

            private void handleCustomCommandSuggestions0(final ServerboundCommandSuggestionPacket packet) {
        """);
        source.insert("before ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/call parse", """
                final com.destroystokyo.paper.event.server.AsyncTabCompleteEvent event = new com.destroystokyo.paper.event.server.AsyncTabCompleteEvent(this.getCraftPlayer(), packet.getCommand(), true, null);
                event.callEvent();
                final List<com.destroystokyo.paper.event.server.AsyncTabCompleteEvent.Completion> completions = event.isCancelled() ? com.google.common.collect.ImmutableList.of() : event.completions();
                // If the event isn't handled, we can assume that we have no completions, and so we'll ask the server
                if (!event.isHandled()) {
                    if (event.isCancelled()) {
                        return;
                    }

                    // This needs to be on main
                    this.server.scheduleOnMain(() -> this.sendServerSuggestions(packet, stringreader));
                } else if (!completions.isEmpty()) {
                    final com.mojang.brigadier.suggestion.SuggestionsBuilder builder0 = new com.mojang.brigadier.suggestion.SuggestionsBuilder(packet.getCommand(), stringreader.getTotalLength());
                    final com.mojang.brigadier.suggestion.SuggestionsBuilder builder = builder0.createOffset(builder0.getInput().lastIndexOf(' ') + 1);
                    for (final com.destroystokyo.paper.event.server.AsyncTabCompleteEvent.Completion completion : completions) {
                        final Integer intSuggestion = com.google.common.primitives.Ints.tryParse(completion.suggestion());
                        if (intSuggestion != null) {
                            builder.suggest(intSuggestion, PaperAdventure.asVanilla(completion.tooltip()));
                        } else {
                            builder.suggest(completion.suggestion(), PaperAdventure.asVanilla(completion.tooltip()));
                        }
                    }
                    // Paper start - Brigadier API
                    com.mojang.brigadier.suggestion.Suggestions suggestions = builder.buildFuture().join();
                    com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent suggestEvent = new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent(this.getCraftPlayer(), suggestions, packet.getCommand());
                    suggestEvent.setCancelled(suggestions.isEmpty());
                    if (suggestEvent.callEvent()) {
                        this.connection.send(new ClientboundCommandSuggestionsPacket(packet.getId(), limitTo(suggestEvent.getSuggestions(), ServerGamePacketListenerImpl.MAX_COMMAND_SUGGESTIONS)));
                    }
                    // Paper end - Brigadier API
                }
            }
            // Paper start - brig API
            private static Suggestions limitTo(final Suggestions suggestions, final int size) {
                return suggestions.getList().size() <= size ? suggestions : new Suggestions(suggestions.getRange(), suggestions.getList().subList(0, size));
            }
            // Paper end - brig API

            private void sendServerSuggestions(final ServerboundCommandSuggestionPacket packet, final StringReader stringreader) {
                // Paper end - AsyncTabCompleteEvent
        """);
        source.insert("after ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/call parse", """
                // Paper start - Handle non-recoverable exceptions
                if (!parseresults.getExceptions().isEmpty()
                    && parseresults.getExceptions().values().stream().anyMatch(e -> e instanceof io.papermc.paper.brigadier.TagParseCommandSyntaxException)) {
                    this.disconnect(Component.translatable("disconnect.spam"), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM);
                    return;
                }
                // Paper end - Handle non-recoverable exceptions
        """);
        source.replace("after ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/suggestions", "after ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/call send", """
                    // Paper start - Don't tab-complete namespaced commands if send-namespaced is false
                    if (!org.spigotmc.SpigotConfig.sendNamespaced && suggestions.getRange().getStart() <= 1) {
                        suggestions.getList().removeIf(suggestion -> suggestion.getText().contains(":"));
                    }
                    // Paper end - Don't tab-complete namespaced commands if send-namespaced is false
                    // Paper start - Brigadier API
                    com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent suggestEvent = new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent(this.getCraftPlayer(), suggestions, packet.getCommand());
                    suggestEvent.setCancelled(suggestions.isEmpty());
                    if (suggestEvent.callEvent()) {
                        this.send(new ClientboundCommandSuggestionsPacket(packet.getId(), limitTo(suggestEvent.getSuggestions(), ServerGamePacketListenerImpl.MAX_COMMAND_SUGGESTIONS)));
                    }
                    // Paper end - Brigadier API
        """);
        source.replace("ServerGamePacketListenerImpl/handleSetCommandBlock(ServerboundSetCommandBlockPacket)/call canUseGameMasterBlocks", """
                } else if (!this.player.canUseGameMasterBlocks() && (!this.player.isCreative() || !this.player.getBukkitEntity().hasPermission("minecraft.commandblock"))) { // Paper - command block permission
        """);
        source.replace("ServerGamePacketListenerImpl/handleSetCommandMinecart(ServerboundSetCommandMinecartPacket)/call canUseGameMasterBlocks", """
                } else if (!this.player.canUseGameMasterBlocks() && (!this.player.isCreative() || !this.player.getBukkitEntity().hasPermission("minecraft.commandblock"))) { // Paper - command block permission
        """);
        source.replace("ServerGamePacketListenerImpl/handlePickItem(ServerboundPickItemPacket)/call pickSlot", """
                // Paper start - validate pick item position
                if (!(packet.getSlot() >= 0 && packet.getSlot() < this.player.getInventory().items.size())) {
                    ServerGamePacketListenerImpl.LOGGER.warn("{} tried to set an invalid carried item", this.player.getName().getString());
                    this.disconnect(Component.literal("Invalid hotbar selection (Hacking?)"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // Paper - kick event cause
                    return;
                }
                // Paper end - validate pick item position
                // Paper start - Add PlayerPickItemEvent
                Player bukkitPlayer = this.player.getBukkitEntity();
                int targetSlot = this.player.getInventory().getSuitableHotbarSlot();
                int sourceSlot = packet.getSlot();

                io.papermc.paper.event.player.PlayerPickItemEvent event = new io.papermc.paper.event.player.PlayerPickItemEvent(bukkitPlayer, targetSlot, sourceSlot);
                if (!event.callEvent()) return;

                this.player.getInventory().pickSlot(event.getSourceSlot(), event.getTargetSlot());
                // Paper end - Add PlayerPickItemEvent
        """);
        source.insert("after ServerGamePacketListenerImpl/handleEditBook(ServerboundEditBookPacket)/packet", """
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
        """);
        source.replace("after ServerGamePacketListenerImpl/handleEditBook(ServerboundEditBookPacket)/plus", "before ServerGamePacketListenerImpl/handleEditBook(ServerboundEditBookPacket)/return", """
                    this.disconnectAsync(Component.literal("Book edited too quickly!"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // Paper - kick event cause // Paper - add proper async disconnect
        """);
        source.replace("after ServerGamePacketListenerImpl/updateBookContents(List<FilteredText>, int)/call set", "after ServerGamePacketListenerImpl/updateBookContents(List<FilteredText>, int)/call handleEditBookEvent", """
                    this.player.getInventory().setItem(slotId, CraftEventFactory.handleEditBookEvent(this.player, slotId, handItem, itemstack)); // CraftBukkit // Paper - Don't ignore result (see other callsite for handleEditBookEvent)
        """);
        source.replace("ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/call disconnect", """
                    this.disconnect((Component) Component.translatable("multiplayer.disconnect.invalid_player_movement"), org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PLAYER_MOVEMENT); // Paper - kick event cause
        """);
        source.replace("before ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/d0", "after ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/f1", """
                            double d0 = ServerGamePacketListenerImpl.clampHorizontal(packet.getX(this.player.getX())); final double toX = d0; // Paper - OBFHELPER
                            double d1 = ServerGamePacketListenerImpl.clampVertical(packet.getY(this.player.getY())); final double toY = d1; // Paper - OBFHELPER
                            double d2 = ServerGamePacketListenerImpl.clampHorizontal(packet.getZ(this.player.getZ())); final double toZ = d2; // Paper - OBFHELPER
                            float f = Mth.wrapDegrees(packet.getYRot(this.player.getYRot())); final float toYaw = f; // Paper - OBFHELPER
                            float f1 = Mth.wrapDegrees(packet.getXRot(this.player.getXRot())); final float toPitch = f1; // Paper - OBFHELPER
        """);
        source.replace("after ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/d9", "after ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/d10", """
                                // Paper start - fix large move vectors killing the server
                                double currDeltaX = toX - prevX;
                                double currDeltaY = toY - prevY;
                                double currDeltaZ = toZ - prevZ;
                                double d10 = Math.max(d6 * d6 + d7 * d7 + d8 * d8, (currDeltaX * currDeltaX + currDeltaY * currDeltaY + currDeltaZ * currDeltaZ) - 1);
                                double otherFieldX = d0 - this.lastGoodX;
                                double otherFieldY = d1 - this.lastGoodY;
                                double otherFieldZ = d2 - this.lastGoodZ;
                                d10 = Math.max(d10, (otherFieldX * otherFieldX + otherFieldY * otherFieldY + otherFieldZ * otherFieldZ) - 1);
                                // Paper end - fix large move vectors killing the server
        """);
        source.insert("after ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/if [11/26]", """
                                        // Paper start - Prevent moving into unloaded chunks
                                        if (this.player.level().paperConfig().chunks.preventMovingIntoUnloadedChunks && (this.player.getX() != toX || this.player.getZ() != toZ) && !worldserver.areChunksLoadedForMove(this.player.getBoundingBox().expandTowards(new Vec3(toX, toY, toZ).subtract(this.player.position())))) {
                                            // Paper start - Add fail move event
                                            io.papermc.paper.event.player.PlayerFailMoveEvent event = fireFailMove(io.papermc.paper.event.player.PlayerFailMoveEvent.FailReason.MOVED_INTO_UNLOADED_CHUNK,
                                                toX, toY, toZ, toYaw, toPitch, false);
                                            if (!event.isAllowed()) {
                                                this.internalTeleport(this.player.getX(), this.player.getY(), this.player.getZ(), this.player.getYRot(), this.player.getXRot(), Collections.emptySet());
                                                return;
                                            }
                                            // Paper end - Add fail move event
                                        }
                                        // Paper end - Prevent moving into unloaded chunks
        """);
        source.replace("before ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/new_array", "tail ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/block [19/33]", """
                                                // Paper start - Add fail move event
                                                io.papermc.paper.event.player.PlayerFailMoveEvent event = fireFailMove(io.papermc.paper.event.player.PlayerFailMoveEvent.FailReason.MOVED_TOO_QUICKLY,
                                                    toX, toY, toZ, toYaw, toPitch, true);
                                                if (!event.isAllowed()) {
                                                    if (event.getLogWarning())
                                                        ServerGamePacketListenerImpl.LOGGER.warn("{} moved too quickly! {},{},{}", new Object[]{this.player.getName().getString(), d6, d7, d8});
                                                    this.teleport(this.player.getX(), this.player.getY(), this.player.getZ(), this.player.getYRot(), this.player.getXRot());
                                                    return;
                                                }
                                                // Paper end - Add fail move event
        """);
        source.replace("ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/axisalignedbb", """
                                    AABB axisalignedbb = this.player.getBoundingBox(); // Paper - diff on change, should be old AABB
        """);
        source.replace("before ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/minus [7/18]", "before ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/flag1", """
                                    d6 = d0 - this.lastGoodX; // Paper - diff on change, used for checking large move vectors above
                                    d7 = d1 - this.lastGoodY; // Paper - diff on change, used for checking large move vectors above
                                    d8 = d2 - this.lastGoodZ; // Paper - diff on change, used for checking large move vectors above
        """);
        source.replace("after ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/call onGround", "after ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/call jumpFromGround", """
                                        // Paper start - Add PlayerJumpEvent
                                        Player player = this.getCraftPlayer();
                                        Location from = new Location(player.getWorld(), lastPosX, lastPosY, lastPosZ, lastYaw, lastPitch); // Get the Players previous Event location.
                                        Location to = player.getLocation().clone(); // Start off the To location as the Players current location.

                                        // If the packet contains movement information then we update the To location with the correct XYZ.
                                        if (packet.hasPos) {
                                            to.setX(packet.x);
                                            to.setY(packet.y);
                                            to.setZ(packet.z);
                                        }

                                        // If the packet contains look information then we update the To location with the correct Yaw & Pitch.
                                        if (packet.hasRot) {
                                            to.setYaw(packet.yRot);
                                            to.setPitch(packet.xRot);
                                        }

                                        com.destroystokyo.paper.event.player.PlayerJumpEvent event = new com.destroystokyo.paper.event.player.PlayerJumpEvent(player, from, to);

                                        if (event.callEvent()) {
                                            this.player.jumpFromGround();
                                        } else {
                                            from = event.getFrom();
                                            this.internalTeleport(from.getX(), from.getY(), from.getZ(), from.getYaw(), from.getPitch(), Collections.emptySet());
                                            return;
                                        }
                                        // Paper end - Add PlayerJumpEvent
        """);
        source.insert("before ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/d11", """
                                    boolean didCollide = toX != this.player.getX() || toY != this.player.getY() || toZ != this.player.getZ(); // Paper - needed here as the difference in Y can be reset - also note: this is only a guess at whether collisions took place, floating point errors can make this true when it shouldn't be...
                                    // Paper start - prevent position desync
                                    if (this.awaitingPositionFromClient != null) {
                                        return; // ... thanks Mojang for letting move calls teleport across dimensions.
                                    }
                                    // Paper end - prevent position desync
        """);
        source.replace("ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/flag3", """
                                    boolean movedWrongly = false; // Paper - Add fail move event; rename
        """);
        source.replace("after ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/call isCreative", "before ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/call warn [2/2]", """
                                        // Paper start - Add fail move event
                                        io.papermc.paper.event.player.PlayerFailMoveEvent event = fireFailMove(io.papermc.paper.event.player.PlayerFailMoveEvent.FailReason.MOVED_WRONGLY,
                                            toX, toY, toZ, toYaw, toPitch, true);
                                        if (!event.isAllowed()) {
                                            movedWrongly = true;
                                            if (event.getLogWarning())
                                        // Paper end
        """);
        source.insert("tail ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/block [22/33]", """
                                        } // Paper
        """);
        source.replace("before ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/call noCollision", "before ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/call emptySet", """
                                    // Paper start - Add fail move event
                                    // Paper start - optimise out extra getCubes
                                    boolean teleportBack = !this.player.noPhysics && !this.player.isSleeping() && movedWrongly;
                                    this.player.absMoveTo(d0, d1, d2, f, f1); // prevent desync by tping to the set position, dropped for unknown reasons by mojang
                                    if (!this.player.noPhysics && !this.player.isSleeping() && !teleportBack) {
                                        AABB newBox = this.player.getBoundingBox();
                                        if (didCollide || !axisalignedbb.equals(newBox)) {
                                            // note: only call after setLocation, or else getBoundingBox is wrong
                                            teleportBack = this.hasNewCollision(worldserver, this.player, axisalignedbb, newBox);
                                        } // else: no collision at all detected, why do we care?
                                    }
                                    // Paper end - optimise out extra getCubes
                                    if (teleportBack) {
                                        io.papermc.paper.event.player.PlayerFailMoveEvent event = fireFailMove(io.papermc.paper.event.player.PlayerFailMoveEvent.FailReason.CLIPPED_INTO_BLOCK,
                                            toX, toY, toZ, toYaw, toPitch, false);
                                        if (event.isAllowed()) {
                                            teleportBack = false;
                                        }
                                    }
                                    if (teleportBack) {
                                    // Paper end - Add fail move event
        """);
        source.replace("ServerGamePacketListenerImpl/updateAwaitingTeleport()/minus", """
                    if (false && this.tickCount - this.awaitingTeleportTime > 20) { // Paper - this will greatly screw with clients with > 1000ms RTT
        """);
        source.insert("before ServerGamePacketListenerImpl/isPlayerCollidingWithAnythingNew(LevelReader, AABB, double, double, double)", """
            // Paper start - optimise out extra getCubes
            private boolean hasNewCollision(final ServerLevel world, final Entity entity, final AABB oldBox, final AABB newBox) {
                final List<AABB> collisionsBB = new java.util.ArrayList<>();
                final List<VoxelShape> collisionsVoxel = new java.util.ArrayList<>();
                ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.getCollisions(
                    world, entity, newBox, collisionsVoxel, collisionsBB,
                    ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_FLAG_COLLIDE_WITH_UNLOADED_CHUNKS | ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_FLAG_CHECK_BORDER,
                    null, null
                );

                for (int i = 0, len = collisionsBB.size(); i < len; ++i) {
                    final AABB box = collisionsBB.get(i);
                    if (!ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.voxelShapeIntersect(box, oldBox)) {
                        return true;
                    }
                }

                for (int i = 0, len = collisionsVoxel.size(); i < len; ++i) {
                    final VoxelShape voxel = collisionsVoxel.get(i);
                    if (!ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.voxelShapeIntersectNoEmpty(voxel, oldBox)) {
                        return true;
                    }
                }

                return false;
            }
            // Paper end - optimise out extra getCubes
        """);
        source.replace("ServerGamePacketListenerImpl/teleport(double, double, double, float, float, Set<RelativeMovement>, PlayerTeleportEvent.TeleportCause)/event", """
                // Paper start - Teleport API
                Set<io.papermc.paper.entity.TeleportFlag.Relative> relativeFlags = java.util.EnumSet.noneOf(io.papermc.paper.entity.TeleportFlag.Relative.class);
                for (RelativeMovement relativeArgument : set) {
                    relativeFlags.add(org.bukkit.craftbukkit.entity.CraftPlayer.toApiRelativeFlag(relativeArgument));
                }
                PlayerTeleportEvent event = new PlayerTeleportEvent(player, from.clone(), to.clone(), cause, java.util.Set.copyOf(relativeFlags));
                // Paper end - Teleport API
        """);
        source.replace("after ServerGamePacketListenerImpl/teleport(double, double, double, float, float, Set<RelativeMovement>, PlayerTeleportEvent.TeleportCause)/conditional_or", "after ServerGamePacketListenerImpl/teleport(double, double, double, float, float, Set<RelativeMovement>, PlayerTeleportEvent.TeleportCause)/call emptySet", """
                    // set = Collections.emptySet(); // Can't relative teleport // Paper - Teleport API; Now you can!
        """);
        source.replace("before ServerGamePacketListenerImpl/internalTeleport(double, double, double, float, float, Set<RelativeMovement>)", "head ServerGamePacketListenerImpl/internalTeleport(double, double, double, float, float, Set<RelativeMovement>)", """
            public void internalTeleport(double d0, double d1, double d2, float f, float f1, Set<RelativeMovement> set) { // Paper
                org.spigotmc.AsyncCatcher.catchOp("teleport"); // Paper
                // Paper start - Prevent teleporting dead entities
                if (player.isRemoved()) {
                    LOGGER.info("Attempt to teleport removed player {} restricted", player.getScoreboardName());
                    if (server.isDebugging()) io.papermc.paper.util.TraceUtil.dumpTraceForThread("Attempt to teleport removed player");
                    return;
                }
                // Paper end - Prevent teleporting dead entities
        """);
        source.replace("before ServerGamePacketListenerImpl/internalTeleport(double, double, double, float, float, Set<RelativeMovement>)/call absMoveTo", "before ServerGamePacketListenerImpl/internalTeleport(double, double, double, float, float, Set<RelativeMovement>)/minus", """
                this.player.moveTo(d0, d1, d2, f, f1); // Paper - Fix Entity Teleportation and cancel velocity if teleported
        """);
        source.replace("after ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/plus", "after ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/call literal", """
                                    this.disconnect(Component.literal("You dropped your items too quickly (Hacking?)"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // Paper - kick event cause
        """);
        source.insert("before ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/call level", """
                        // Paper start - Don't allow digging into unloaded chunks
                        if (this.player.level().getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4) == null) {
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
                        // being overriden.
                        if (this.player.gameMode.capturedBlockEntity) {
                            // manually tick
                            this.send(new ClientboundBlockChangedAckPacket(this.ackBlockChangesUpTo));
                            this.player.connection.ackBlockChangesUpTo = -1;

                            this.player.gameMode.capturedBlockEntity = false;
                            BlockEntity tileentity = this.player.level().getBlockEntity(blockposition);
                            if (tileentity != null) {
                                this.player.connection.send(tileentity.getUpdatePacket());
                            }
                        }
                        // Paper end - Send block entities after destroy prediction
        """);
        source.insert("after ServerGamePacketListenerImpl/lastLimitedPacket", """
            private static int getSpamThreshold() { return io.papermc.paper.configuration.GlobalConfiguration.get().spamLimiter.incomingPacketThreshold; } // Paper - Configurable threshold
        """);
        source.replace("head ServerGamePacketListenerImpl/checkLimit(long)", "after ServerGamePacketListenerImpl/checkLimit(long)/less_than", """
                if (this.lastLimitedPacket != -1 && timestamp - this.lastLimitedPacket < getSpamThreshold() && this.limitedPackets++ >= 8) { // Paper - Configurable threshold; raise packet limit to 8
        """);
        source.replace("ServerGamePacketListenerImpl/checkLimit(long)/equal_to", """
                if (this.lastLimitedPacket == -1 || timestamp - this.lastLimitedPacket >= getSpamThreshold()) { // Paper - Configurable threshold
        """);
        source.insert("after ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/vec3d", """
                    // Paper start - improve distance check
                    if (!Double.isFinite(vec3d.x) || !Double.isFinite(vec3d.y) || !Double.isFinite(vec3d.z)) {
                        return;
                    }
                    // Paper end - improve distance check
        """);
        source.replace("before ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/null_literal", "before ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/call useItemOn", """
                                if (this.awaitingPositionFromClient == null && (worldserver.mayInteract(this.player, blockposition) || (worldserver.paperConfig().spawn.allowUsingSignsInsideSpawnProtection && worldserver.getBlockState(blockposition).getBlock() instanceof net.minecraft.world.level.block.SignBlock))) { // Paper - Allow using signs inside spawn protection
        """);
        source.replace("before ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/call shouldSwing", "before ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/call swing", """
                                    } else if (enuminteractionresult.shouldSwing() && !this.player.gameMode.interactResult) { // Paper - Call interact event
        """);
        source.replace("after ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/if [9/9]", "after ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/if [7/9]", """
                                } else { this.player.containerMenu.sendAllDataToRemote(); } // Paper - Fix inventory desync; MC-99075
        """);
        source.insert("before ServerGamePacketListenerImpl/handleUseItem(ServerboundUseItemPacket)/call updateInventory", """
                        this.player.resyncUsingItem(this.player); // Paper - Properly cancel usable items
        """);
        source.insert("after ServerGamePacketListenerImpl/onDisconnect(DisconnectionDetails)/info", """
                // Paper start - Fix kick event leave message not being sent
                this.onDisconnect(info, null);
            }
            @Override
            public void onDisconnect(DisconnectionDetails info, @Nullable net.kyori.adventure.text.Component quitMessage) {
                // Paper end - Fix kick event leave message not being sent
        """);
        source.replace("after ServerGamePacketListenerImpl/onDisconnect(DisconnectionDetails)/call info", "tail ServerGamePacketListenerImpl/onDisconnect(DisconnectionDetails)", """
                this.removePlayerFromWorld(quitMessage); // Paper - Fix kick event leave message not being sent
                super.onDisconnect(info, quitMessage); // Paper - Fix kick event leave message not being sent
        """);
        source.insert("before ServerGamePacketListenerImpl/removePlayerFromWorld()", """
            // Paper start - Fix kick event leave message not being sent
        """);
        source.insert("head ServerGamePacketListenerImpl/removePlayerFromWorld()", """
                this.removePlayerFromWorld(null);
            }

            private void removePlayerFromWorld(@Nullable net.kyori.adventure.text.Component quitMessage) {
                // Paper end - Fix kick event leave message not being sent
        """);
        source.replace("before ServerGamePacketListenerImpl/removePlayerFromWorld()/quitMessage", "after ServerGamePacketListenerImpl/removePlayerFromWorld()/call fromString", """
                // Paper start - Adventure
                quitMessage = quitMessage == null ? this.server.getPlayerList().remove(this.player) : this.server.getPlayerList().remove(this.player, quitMessage); // Paper - pass in quitMessage to fix kick message not being used
                if ((quitMessage != null) && !quitMessage.equals(net.kyori.adventure.text.Component.empty())) {
                    this.server.getPlayerList().broadcastSystemMessage(PaperAdventure.asVanilla(quitMessage), false);
                    // Paper end
        """);
        source.insert("before ServerGamePacketListenerImpl/ackBlockChangesUpTo(int)/throw", """
                    this.disconnect(Component.literal("Expected packet sequence nr >= 0"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // Paper - Treat sequence violations like they should be
        """);
        source.insert("before ServerGamePacketListenerImpl/handleSetCarriedItem(ServerboundSetCarriedItemPacket)/event", """
                    if (packet.getSlot() == this.player.getInventory().selected) { return; } // Paper - don't fire itemheldevent when there wasn't a slot change
        """);
        source.replace("after ServerGamePacketListenerImpl/handleSetCarriedItem(ServerboundSetCarriedItemPacket)/call warn", "after ServerGamePacketListenerImpl/handleSetCarriedItem(ServerboundSetCarriedItemPacket)/call literal", """
                    this.disconnect(Component.literal("Invalid hotbar selection (Hacking?)"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // CraftBukkit // Paper - kick event cause
        """);
        source.replace("after ServerGamePacketListenerImpl/handleChat(ServerboundChatPacket)/call identity", "after ServerGamePacketListenerImpl/handleChat(ServerboundChatPacket)/call decorate", """
                        CompletableFuture<Component> componentFuture = this.server.getChatDecorator().decorate(this.player, null, playerchatmessage.decoratedContent()); // Paper - Adventure
        """);
        source.replace("before ServerGamePacketListenerImpl/handleChat(ServerboundChatPacket)/call append", "after ServerGamePacketListenerImpl/handleChat(ServerboundChatPacket)/call mask", """
                        this.chatMessageChain.append(CompletableFuture.allOf(completablefuture, componentFuture), (filteredtext) -> { // Paper - Adventure
                            PlayerChatMessage playerchatmessage1 = playerchatmessage.withUnsignedContent(componentFuture.join()).filter(completablefuture.join().mask()); // Paper - Adventure
        """);
        source.insert("after ServerGamePacketListenerImpl/performUnsignedChatCommand(String)/command1", """
                if (org.spigotmc.SpigotConfig.logCommands) { // Paper - Add missing SpigotConfig logCommands check
        """);
        source.insert("after ServerGamePacketListenerImpl/performUnsignedChatCommand(String)/call info", """
                }
        """);
        source.insert("after ServerGamePacketListenerImpl/performSignedChatCommand(ServerboundChatCommandSignedPacket, LastSeenMessages)/command", """
                if (org.spigotmc.SpigotConfig.logCommands) { // Paper - Add missing SpigotConfig logCommands check
        """);
        source.insert("after ServerGamePacketListenerImpl/performSignedChatCommand(ServerboundChatCommandSignedPacket, LastSeenMessages)/call info", """
                } // Paper - Add missing SpigotConfig logCommands check
        """);
        source.replace("after ServerGamePacketListenerImpl/performSignedChatCommand(ServerboundChatCommandSignedPacket, LastSeenMessages)/call callEvent", "after ServerGamePacketListenerImpl/performSignedChatCommand(ServerboundChatCommandSignedPacket, LastSeenMessages)/if", "");
        source.replace("before ServerGamePacketListenerImpl/performSignedChatCommand(ServerboundChatCommandSignedPacket, LastSeenMessages)/parseresults", "before ServerGamePacketListenerImpl/performSignedChatCommand(ServerboundChatCommandSignedPacket, LastSeenMessages)/map", """
                // Paper start - Fix cancellation and message changing
                ParseResults<CommandSourceStack> parseresults = this.parseCommand(packet.command());

        """);
        source.replace("before ServerGamePacketListenerImpl/performSignedChatCommand(ServerboundChatCommandSignedPacket, LastSeenMessages)/map", "before ServerGamePacketListenerImpl/performSignedChatCommand(ServerboundChatCommandSignedPacket, LastSeenMessages)/try", """
                Map<String, PlayerChatMessage> map;
        """);
        source.replace("before ServerGamePacketListenerImpl/performSignedChatCommand(ServerboundChatCommandSignedPacket, LastSeenMessages)/call of", "before ServerGamePacketListenerImpl/performSignedChatCommand(ServerboundChatCommandSignedPacket, LastSeenMessages)/catch", """
                    // Always parse the original command to add to the chat chain
                    map = this.collectSignedArguments(packet, SignableCommand.of(parseresults), lastSeenMessages);
        """);
        source.insert("after ServerGamePacketListenerImpl/performSignedChatCommand(ServerboundChatCommandSignedPacket, LastSeenMessages)/try", """

                if (event.isCancelled()) {
                    // Only now are we actually good to return
                    return;
                }

                // Remove signed parts if the command was changed
                if (!command.equals(packet.command())) {
                    parseresults = this.parseCommand(command);
                    map = Collections.emptyMap();
                }
                // Paper end - Fix cancellation and message changing
        """);
        source.replace("ServerGamePacketListenerImpl/tryHandleChat(String, Runnable, boolean)/type_cast", """
                    this.disconnectAsync((Component) Component.translatable("multiplayer.disconnect.illegal_characters"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_CHARACTERS); // Paper // Paper - add proper async disconnect
        """);
        source.replace("after ServerGamePacketListenerImpl/unpackAndApplyLastSeen(LastSeenMessages.Update)/call warn", "after ServerGamePacketListenerImpl/unpackAndApplyLastSeen(LastSeenMessages.Update)/call disconnect", """
                        this.disconnectAsync(ServerGamePacketListenerImpl.CHAT_VALIDATION_FAILED, org.bukkit.event.player.PlayerKickEvent.Cause.CHAT_VALIDATION_FAILED); // Paper - kick event causes // Paper - add proper async disconnect
        """);
        source.replace("ServerGamePacketListenerImpl/chat(String, PlayerChatMessage, boolean)/call startsWith", """
                if (false && !async && s.startsWith("/")) { // Paper - Don't handle commands in chat logic
        """);
        source.replace("tail ServerGamePacketListenerImpl/chat(String, PlayerChatMessage, boolean)/block [4/18]", "before ServerGamePacketListenerImpl/chat(String, PlayerChatMessage, boolean)/player", """
                // Paper start
                } else if (true) {
                    if (!async && !org.bukkit.Bukkit.isPrimaryThread()) {
                        org.spigotmc.AsyncCatcher.catchOp("Asynchronous player chat is not allowed here");
                    }
                    final ChatProcessor cp = new ChatProcessor(this.server, this.player, original, async);
                    cp.process();
                    // Paper end
                } else if (false) { // Paper
        """);
        source.replace("before ServerGamePacketListenerImpl/handleCommand(String)", "tail ServerGamePacketListenerImpl/handleCommand(String)/block [2/6]", """
            @Deprecated // Paper
            public void handleCommand(String s) { // Paper - private -> public
                // Paper start - Remove all this old duplicated logic
                if (s.startsWith("/")) {
                    s = s.substring(1);
        """);
        source.replace("after ServerGamePacketListenerImpl/handleCommand(String)/if [2/3]", "tail ServerGamePacketListenerImpl/handleCommand(String)", """
                /*
                It should be noted that this represents the "legacy" command execution path.
                Api can call commands even if there is no additional context provided.
                This method should ONLY be used if you need to execute a command WITHOUT
                an actual player's input.
                */
                this.performUnsignedChatCommand(s);
                // Paper end
        """);
        source.replace("ServerGamePacketListenerImpl/detectRateSpam(String)/call isOp", """
                if (counted && this.chatSpamTickCount.addAndGet(20) > 200 && !this.server.getPlayerList().isOp(this.player.getGameProfile()) && !this.server.isSingleplayerOwner(this.player.getGameProfile())) { // Paper - exclude from SpigotConfig.spamExclusions
        """);
        source.replace("ServerGamePacketListenerImpl/detectRateSpam(String)/type_cast", """
                    this.disconnectAsync((Component) Component.translatable("disconnect.spam"), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM); // Paper - kick event cause // Paper - add proper async disconnect
        """);
        source.replace("after ServerGamePacketListenerImpl/handleChatAck(ServerboundChatAckPacket)/call warn", "after ServerGamePacketListenerImpl/handleChatAck(ServerboundChatAckPacket)/call disconnect", """
                        this.disconnectAsync(ServerGamePacketListenerImpl.CHAT_VALIDATION_FAILED, org.bukkit.event.player.PlayerKickEvent.Cause.CHAT_VALIDATION_FAILED); // Paper - kick event causes // Paper - add proper async disconnect
        """);
        source.replace("before ServerGamePacketListenerImpl/handleAnimate(ServerboundSwingPacket)/result", "after ServerGamePacketListenerImpl/handleAnimate(ServerboundSwingPacket)/entity", """
                org.bukkit.util.RayTraceResult result = this.player.level().getWorld().rayTrace(origin, origin.getDirection(), d3, org.bukkit.FluidCollisionMode.NEVER, false, 0.0, entity -> { // Paper - Call interact event; change raySize from 0.1 to 0.0
        """);
        source.replace("after ServerGamePacketListenerImpl/handleAnimate(ServerboundSwingPacket)/call getSelected", "after ServerGamePacketListenerImpl/handleAnimate(ServerboundSwingPacket)/if [2/3]", """
                } else { // Paper start - Call interact event
                    GameType gameType = this.player.gameMode.getGameModeForPlayer();
                    if (gameType == GameType.ADVENTURE && result.getHitBlock() != null) {
                        CraftEventFactory.callPlayerInteractEvent(this.player, Action.LEFT_CLICK_BLOCK, ((org.bukkit.craftbukkit.block.CraftBlock) result.getHitBlock()).getPosition(), org.bukkit.craftbukkit.block.CraftBlock.blockFaceToNotch(result.getHitBlockFace()), this.player.getInventory().getSelected(), InteractionHand.MAIN_HAND);
                    } else if (gameType != GameType.CREATIVE && result.getHitEntity() != null && origin.toVector().distanceSquared(result.getHitPosition()) > this.player.entityInteractionRange() * this.player.entityInteractionRange()) {
                        CraftEventFactory.callPlayerInteractEvent(this.player, Action.LEFT_CLICK_AIR, this.player.getInventory().getSelected(), InteractionHand.MAIN_HAND);
                    }
                } // Paper end - Call interact event
        """);
        source.replace("ServerGamePacketListenerImpl/handleAnimate(ServerboundSwingPacket)/event", """
                io.papermc.paper.event.player.PlayerArmSwingEvent event = new io.papermc.paper.event.player.PlayerArmSwingEvent(this.getCraftPlayer(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(packet.getHand())); // Paper - Add PlayerArmSwingEvent
        """);
        source.insert("before ServerGamePacketListenerImpl/handlePlayerCommand(ServerboundPlayerCommandPacket)/break [3/11]", """

                        // Paper start - Add option to make parrots stay
                        if (this.player.level().paperConfig().entities.behavior.parrotsAreUnaffectedByPlayerMovement) {
                            this.player.removeEntitiesOnShoulder();
                        }
                        // Paper end - Add option to make parrots stay

        """);
        source.replace("ServerGamePacketListenerImpl/addPendingMessage(PlayerChatMessage)/type_cast", """
                        this.disconnectAsync((Component) Component.translatable("multiplayer.disconnect.too_many_pending_chats"), org.bukkit.event.player.PlayerKickEvent.Cause.TOO_MANY_PENDING_CHATS); // Paper - kick event cause // Paper - add proper async disconnect
        """);
        source.insert("before ServerGamePacketListenerImpl/sendPlayerChatMessage(PlayerChatMessage, ChatType.Bound)/call send", """
                // Paper start - Ensure that client receives chat packets in the same order that we add into the message signature cache
                synchronized (this.messageSignatureCache) {
        """);
        source.insert("tail ServerGamePacketListenerImpl/sendPlayerChatMessage(PlayerChatMessage, ChatType.Bound)", """
                }
                // Paper end - Ensure that client receives chat packets in the same order that we add into the message signature cache
        """);
        source.insert("head ServerGamePacketListenerImpl/getRawAddress()/block", """
                // Paper start - Unix domain socket support; this can be nullable in the case of a Unix domain socket, so if it is, fake something
                if (connection.channel.remoteAddress() == null) {
                    return new java.net.InetSocketAddress(java.net.InetAddress.getLoopbackAddress(), 0);
                }
                // Paper end - Unix domain socket support
        """);
        source.replace("ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/call literal", """
                    this.disconnect( Component.literal( "Cannot interact with self!" ), org.bukkit.event.player.PlayerKickEvent.Cause.SELF_INTERACTION ); // Paper - kick event cause
        """);
        source.replace("before ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/double_literal", "before ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/anonymous", """
                    if (this.player.canInteractWithEntity(axisalignedbb, io.papermc.paper.configuration.GlobalConfiguration.get().misc.clientInteractionLeniencyDistance.or(1.0D))) { // Paper - configurable lenience value for interact range
        """);
        source.replace("after ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/anonymous/performInteraction(InteractionHand, ServerGamePacketListenerImpl.EntityInteraction, PlayerInteractEntityEvent)/call asItem", "after ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/anonymous/performInteraction(InteractionHand, ServerGamePacketListenerImpl.EntityInteraction, PlayerInteractEntityEvent)/call update", """
                                        entity.resendPossiblyDesyncedEntityData(ServerGamePacketListenerImpl.this.player); // Paper - The entire mob gets deleted, so resend it
        """);
        source.replace("before ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/anonymous/performInteraction(InteractionHand, ServerGamePacketListenerImpl.EntityInteraction, PlayerInteractEntityEvent)/use Allay", "tail ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/anonymous/performInteraction(InteractionHand, ServerGamePacketListenerImpl.EntityInteraction, PlayerInteractEntityEvent)/block [6/10]", """
                                        if (entity instanceof Allay || entity instanceof net.minecraft.world.entity.animal.horse.AbstractHorse) { // Paper - Fix horse armor desync
                                            ServerGamePacketListenerImpl.this.send(new ClientboundSetEquipmentPacket(entity.getId(), Arrays.stream(net.minecraft.world.entity.EquipmentSlot.values()).map((slot) -> Pair.of(slot, ((LivingEntity) entity).getItemBySlot(slot).copy())).collect(Collectors.toList()), true)); // Paper - sanitize
        """);
        source.insert("after ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/anonymous/performInteraction(InteractionHand, ServerGamePacketListenerImpl.EntityInteraction, PlayerInteractEntityEvent)/if [5/9]", """

                                        ServerGamePacketListenerImpl.this.player.containerMenu.sendAllDataToRemote(); // Paper - fix slot desync - always refresh player inventory
        """);
        source.replace("before ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/anonymous/onAttack()/call disconnect", "before ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/anonymous/onAttack()/call warn", """
                                ServerGamePacketListenerImpl.this.disconnect((Component) Component.translatable("multiplayer.disconnect.invalid_entity_attacked"), org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_ENTITY_ATTACKED); // Paper - add cause
        """);
        source.insert("after ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/if [3/5]", """
                // Paper start - PlayerUseUnknownEntityEvent
                else {
                    packet.dispatch(new net.minecraft.network.protocol.game.ServerboundInteractPacket.Handler() {
                        @Override
                        public void onInteraction(net.minecraft.world.InteractionHand hand) {
                            CraftEventFactory.callPlayerUseUnknownEntityEvent(ServerGamePacketListenerImpl.this.player, packet, hand, null);
                        }
        """);
        source.insert("tail ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)", """
                        @Override
                        public void onInteraction(net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.Vec3 pos) {
                            CraftEventFactory.callPlayerUseUnknownEntityEvent(ServerGamePacketListenerImpl.this.player, packet, hand, pos);
                        }

                        @Override
                        public void onAttack() {
                            CraftEventFactory.callPlayerUseUnknownEntityEvent(ServerGamePacketListenerImpl.this.player, packet, net.minecraft.world.InteractionHand.MAIN_HAND, null);
                        }
                    });
                }
                // Paper end - PlayerUseUnknownEntityEvent
        """);
        source.replace("after ServerGamePacketListenerImpl/handleClientCommand(ServerboundClientCommandPacket)/call isHardcore", "before ServerGamePacketListenerImpl/handleClientCommand(ServerboundClientCommandPacket)/call set", """
                                this.player.setGameMode(GameType.SPECTATOR, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.HARDCORE_DEATH, null); // Paper - Expand PlayerGameModeChangeEvent
        """);
        source.insert("head ServerGamePacketListenerImpl/handleContainerClose(ServerboundContainerClosePacket)/block", """
                // Paper start - Inventory close reason
                this.handleContainerClose(packet, org.bukkit.event.inventory.InventoryCloseEvent.Reason.PLAYER);
            }
            public void handleContainerClose(ServerboundContainerClosePacket packet, org.bukkit.event.inventory.InventoryCloseEvent.Reason reason) {
                // Paper end - Inventory close reason
        """);
        source.replace("after ServerGamePacketListenerImpl/handleContainerClose(ServerboundContainerClosePacket)/if", "after ServerGamePacketListenerImpl/handleContainerClose(ServerboundContainerClosePacket)/call handleInventoryCloseEvent", """
                CraftEventFactory.handleInventoryCloseEvent(this.player, reason); // CraftBukkit // Paper
        """);
        source.insert("before ServerGamePacketListenerImpl/handleContainerClick(ServerboundContainerClickPacket)/access SWAP_OFFHAND", """
                                        // Paper start - Add slot sanity checks to container clicks
                                        if (packet.getSlotNum() < 0) {
                                            action = InventoryAction.NOTHING;
                                            break;
                                        }
                                        // Paper end - Add slot sanity checks to container clicks
        """);
        source.replace("after ServerGamePacketListenerImpl/handleContainerClick(ServerboundContainerClickPacket)/hotbar", "head ServerGamePacketListenerImpl/handleContainerClick(ServerboundContainerClickPacket)/block [43/78]", """
                                            if ((!hotbar.isEmpty() && clickedSlot.mayPlace(hotbar)) || (hotbar.isEmpty() && clickedSlot.hasItem())) { // Paper - modernify this logic (no such thing as a "hotbar move and readd"
        """);
        source.insert("after ServerGamePacketListenerImpl/handleContainerClick(ServerboundContainerClickPacket)/use QUICK_CRAFT", """
                                    // Paper start - Fix CraftBukkit drag system
                                    AbstractContainerMenu containerMenu = this.player.containerMenu;
                                    int currentStatus = this.player.containerMenu.quickcraftStatus;
                                    int newStatus = AbstractContainerMenu.getQuickcraftHeader(packet.getButtonNum());
                                    if ((currentStatus != 1 || newStatus != 2 && currentStatus != newStatus)) {
                                    } else if (containerMenu.getCarried().isEmpty()) {
                                    } else if (newStatus == 0) {
                                    } else if (newStatus == 1) {
                                    } else if (newStatus == 2) {
                                        if (!this.player.containerMenu.quickcraftSlots.isEmpty()) {
                                            if (this.player.containerMenu.quickcraftSlots.size() == 1) {
                                                int index = containerMenu.quickcraftSlots.iterator().next().index;
                                                containerMenu.resetQuickCraft();
                                                this.handleContainerClick(new ServerboundContainerClickPacket(packet.getContainerId(), packet.getStateId(), index, containerMenu.quickcraftType, net.minecraft.world.inventory.ClickType.PICKUP, packet.getCarriedItem(), packet.getChangedSlots()));
                                                return;
                                            }
                                        }
                                    }
                                    // Paper end - Fix CraftBukkit drag system
        """);
        source.insert("after ServerGamePacketListenerImpl/handleContainerClick(ServerboundContainerClickPacket)/if [47/52]", """

                                // Paper start - cartography item event
                                if (packet.getSlotNum() == net.minecraft.world.inventory.CartographyTableMenu.RESULT_SLOT && top instanceof org.bukkit.inventory.CartographyInventory cartographyInventory) {
                                    org.bukkit.inventory.ItemStack result = cartographyInventory.getResult();
                                    if (result != null && !result.isEmpty()) {
                                        if (click == ClickType.NUMBER_KEY) {
                                            event = new io.papermc.paper.event.player.CartographyItemEvent(inventory, type, packet.getSlotNum(), click, action, packet.getButtonNum());
                                        } else {
                                            event = new io.papermc.paper.event.player.CartographyItemEvent(inventory, type, packet.getSlotNum(), click, action);
                                        }
                                    }
                                }
                                // Paper end - cartography item event
        """);
        source.insert("after ServerGamePacketListenerImpl/handlePlaceRecipe(ServerboundPlaceRecipePacket)/packet", """
                // Paper start - auto recipe limit
                if (!org.bukkit.Bukkit.isPrimaryThread()) {
                    if (this.recipeSpamPackets.addAndGet(io.papermc.paper.configuration.GlobalConfiguration.get().spamLimiter.recipeSpamIncrement) > io.papermc.paper.configuration.GlobalConfiguration.get().spamLimiter.recipeSpamLimit) {
                        this.disconnectAsync(net.minecraft.network.chat.Component.translatable("disconnect.spam"), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM); // Paper - kick event cause // Paper - add proper async disconnect
                        return;
                    }
                }
                // Paper end - auto recipe limit
        """);
        source.insert("head ServerGamePacketListenerImpl/handlePlaceRecipe(ServerboundPlaceRecipePacket)/block [4/6]", """
                        // Paper start - Add PlayerRecipeBookClickEvent
                        ResourceLocation recipeName = packet.getRecipe();
                        boolean makeAll = packet.isShiftDown();
                        com.destroystokyo.paper.event.player.PlayerRecipeBookClickEvent paperEvent = new com.destroystokyo.paper.event.player.PlayerRecipeBookClickEvent(
                            this.player.getBukkitEntity(), org.bukkit.craftbukkit.util.CraftNamespacedKey.fromMinecraft(recipeName), makeAll
                        );
                        if (!paperEvent.callEvent()) {
                            return;
                        }
                        recipeName = CraftNamespacedKey.toMinecraft(paperEvent.getRecipe());
                        makeAll = paperEvent.isMakeAll();
                        if (org.bukkit.event.player.PlayerRecipeBookClickEvent.getHandlerList().getRegisteredListeners().length > 0) {
                        // Paper end - Add PlayerRecipeBookClickEvent
        """);
        source.replace("ServerGamePacketListenerImpl/handlePlaceRecipe(ServerboundPlaceRecipePacket)/recipe", """
                        org.bukkit.inventory.Recipe recipe = this.cserver.getRecipe(CraftNamespacedKey.fromMinecraft(recipeName)); // Paper
        """);
        source.replace("ServerGamePacketListenerImpl/handlePlaceRecipe(ServerboundPlaceRecipePacket)/event", """
                        // Paper start - Add PlayerRecipeBookClickEvent
                        org.bukkit.event.player.PlayerRecipeBookClickEvent event = CraftEventFactory.callRecipeBookClickEvent(this.player, recipe, makeAll);
                        recipeName = CraftNamespacedKey.toMinecraft(((org.bukkit.Keyed) event.getRecipe()).getKey());
                        makeAll = event.isShiftClick();
                        }
                        if (!(this.player.containerMenu instanceof RecipeBookMenu<?, ?> recipeBookMenu)) {
                            return;
                        }
                        // Paper end - Add PlayerRecipeBookClickEvent
        """);
        source.replace("before ServerGamePacketListenerImpl/handlePlaceRecipe(ServerboundPlaceRecipePacket)/call byKey", "after ServerGamePacketListenerImpl/handlePlaceRecipe(ServerboundPlaceRecipePacket)/call isShiftClick", """
                        // Paper start - Add PlayerRecipeBookClickEvent
                        final boolean finalMakeAll = makeAll;
                        this.server.getRecipeManager().byKey(recipeName).ifPresent((recipeholder) -> {
                            recipeBookMenu.handlePlacement(finalMakeAll, recipeholder, this.player);
                            // Paper end - Add PlayerRecipeBookClickEvent
        """);
        source.replace("ServerGamePacketListenerImpl/handleSetCreativeModeSlot(ServerboundSetCreativeModeSlotPacket)/tileentity", """
                            // Paper start - Prevent tile entity copies loading chunks
                            BlockEntity tileentity = null;
                            if (this.player.distanceToSqr(blockposition.getX(), blockposition.getY(), blockposition.getZ()) < 32 * 32 && this.player.serverLevel().isLoadedAndInBounds(blockposition)) {
                                tileentity = this.player.level().getBlockEntity(blockposition);
                            }
                            // Paper end - Prevent tile entity copies loading chunks
        """);
        source.replace("ServerGamePacketListenerImpl/handleSignUpdate(ServerboundSignUpdatePacket)/list", """
                // Paper start - Limit client sign length
                String[] lines = packet.getLines();
                for (int i = 0; i < lines.length; ++i) {
                    if (MAX_SIGN_LINE_LENGTH > 0 && lines[i].length() > MAX_SIGN_LINE_LENGTH) {
                        // This handles multibyte characters as 1
                        int offset = lines[i].codePoints().limit(MAX_SIGN_LINE_LENGTH).map(Character::charCount).sum();
                        if (offset < lines[i].length()) {
                            lines[i] = lines[i].substring(0, offset); // this will break any filtering, but filtering is NYI as of 1.17
                        }
                    }
                }
                List<String> list = (List) Stream.of(lines).map(ChatFormatting::stripFormatting).collect(Collectors.toList());
                // Paper end - Limit client sign length
        """);
        source.insert("after ServerGamePacketListenerImpl/handleClientInformation(ServerboundClientInformationPacket)/call serverLevel", """
                // Paper start - do not accept invalid information
                if (packet.information().viewDistance() < 0) {
                    LOGGER.warn("Disconnecting " + this.player.getScoreboardName() + " for invalid view distance: " + packet.information().viewDistance());
                    this.disconnect(Component.literal("Invalid client settings"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION);
                    return;
                }
                // Paper end - do not accept invalid information
        """);
        source.insert("tail ServerGamePacketListenerImpl/handleClientInformation(ServerboundClientInformationPacket)", """
                this.connection.channel.attr(io.papermc.paper.adventure.PaperAdventure.LOCALE_ATTRIBUTE).set(net.kyori.adventure.translation.Translator.parseLocale(packet.information().language())); // Paper
        """);
        source.replace("after ServerGamePacketListenerImpl/handleChangeDifficulty(ServerboundChangeDifficultyPacket)/int_literal", "after ServerGamePacketListenerImpl/handleChangeDifficulty(ServerboundChangeDifficultyPacket)/boolean_literal", """
                    // this.server.setDifficulty(packet.getDifficulty(), false); // Paper - per level difficulty; don't allow clients to change this
        """);
        source.replace("after ServerGamePacketListenerImpl/handleChatSessionUpdate(ServerboundChatSessionUpdatePacket)/call isBefore", "after ServerGamePacketListenerImpl/handleChatSessionUpdate(ServerboundChatSessionUpdatePacket)/access EXPIRED_PROFILE_PUBLIC_KEY", """
                        this.disconnect(ProfilePublicKey.EXPIRED_PROFILE_PUBLIC_KEY, org.bukkit.event.player.PlayerKickEvent.Cause.EXPIRED_PROFILE_PUBLIC_KEY); // Paper - kick event causes
        """);
        source.replace("before ServerGamePacketListenerImpl/handleChatSessionUpdate(ServerboundChatSessionUpdatePacket)/call error", "after ServerGamePacketListenerImpl/handleChatSessionUpdate(ServerboundChatSessionUpdatePacket)/call getComponent", """
                            // ServerGamePacketListenerImpl.LOGGER.error("Failed to validate profile key: {}", profilepublickey_b.getMessage()); // Paper - Improve logging and errors
                            this.disconnect(profilepublickey_b.getComponent(), profilepublickey_b.kickCause); // Paper - kick event causes
        """);
        source.insert("before ServerGamePacketListenerImpl/resetPlayerChatState(RemoteChatSession)/call getUUID", """
                this.hasLoggedExpiry = false; // Paper - Prevent causing expired keys from impacting new joins
        """);
        source.replace("ServerGamePacketListenerImpl/resetPlayerChatState(RemoteChatSession)/call of", """
                    this.server.getPlayerList().broadcastAll(new ClientboundPlayerInfoUpdatePacket(EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.INITIALIZE_CHAT), List.of(this.player)), this.player); // Paper - Use single player info update packet on join
        """);
        source.insert("tail ServerGamePacketListenerImpl", """

            // Paper start - Add fail move event
            private io.papermc.paper.event.player.PlayerFailMoveEvent fireFailMove(io.papermc.paper.event.player.PlayerFailMoveEvent.FailReason failReason,
                                                                                   double toX, double toY, double toZ, float toYaw, float toPitch, boolean logWarning) {
                Player player = this.getCraftPlayer();
                Location from = new Location(player.getWorld(), this.lastPosX, this.lastPosY, this.lastPosZ, this.lastYaw, this.lastPitch);
                Location to = new Location(player.getWorld(), toX, toY, toZ, toYaw, toPitch);
                io.papermc.paper.event.player.PlayerFailMoveEvent event = new io.papermc.paper.event.player.PlayerFailMoveEvent(player, failReason,
                    false, logWarning, from, to);
                event.callEvent();
                return event;
            }
            // Paper end - Add fail move event
        """);
    }
}
