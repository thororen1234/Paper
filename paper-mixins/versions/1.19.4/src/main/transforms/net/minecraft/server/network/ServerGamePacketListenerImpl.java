package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerGamePacketListenerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Pair", """
        import io.papermc.paper.adventure.ChatProcessor; // Paper
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        """);
        source.insert("after access InventoryClickEvent", """
        import org.bukkit.event.inventory.InventoryCloseEvent; // Paper
        """);
        source.replace("before ServerGamePacketListenerImpl/connection", "before ServerGamePacketListenerImpl/server", """
            public final Connection connection; // Paper
        """);
        source.replace("ServerGamePacketListenerImpl/keepAliveTime", """
            private long keepAliveTime = Util.getMillis();
        """);
        source.insert("after ServerGamePacketListenerImpl/chatSpamTickCount", """
            private final java.util.concurrent.atomic.AtomicInteger tabSpamLimiter = new java.util.concurrent.atomic.AtomicInteger(); // Paper - configurable tab spam limits
            private final java.util.concurrent.atomic.AtomicInteger recipeSpamPackets =  new java.util.concurrent.atomic.AtomicInteger(); // Paper - auto recipe limit
        """);
        source.insert("after ServerGamePacketListenerImpl/chatSession", """
            private boolean hasLoggedExpiry = false; // Paper
        """);
        source.insert("after ServerGamePacketListenerImpl/chatMessageChain", """
            private static final long KEEPALIVE_LIMIT = Long.getLong("paper.playerconnection.keepalive", 30) * 1000; // Paper - provide property to set keepalive limit
            private static final int MAX_SIGN_LINE_LENGTH = Integer.getInteger("Paper.maxSignLength", 80); // Paper

            private String clientBrandName = null; // Paper - Brand name
        """);
        source.replace("after ServerGamePacketListenerImpl/tick()/modifiers", "after ServerGamePacketListenerImpl/tick()/call startTiming", "");
        source.replace("after ServerGamePacketListenerImpl/tick()/call warn [1/2]", "before ServerGamePacketListenerImpl/tick()/return [1/2]", """
                        this.disconnect(io.papermc.paper.configuration.GlobalConfiguration.get().messages.kick.flyingPlayer, org.bukkit.event.player.PlayerKickEvent.Cause.FLYING_PLAYER); // Paper - use configurable kick message & kick event cause
        """);
        source.replace("after ServerGamePacketListenerImpl/tick()/call warn [2/2]", "before ServerGamePacketListenerImpl/tick()/return [2/2]", """
                            this.disconnect(io.papermc.paper.configuration.GlobalConfiguration.get().messages.kick.flyingVehicle, org.bukkit.event.player.PlayerKickEvent.Cause.FLYING_VEHICLE); // Paper - use configurable kick message & kick event cause
        """);
        source.replace("ServerGamePacketListenerImpl/tick()/i", """
                // Paper Start - give clients a longer time to respond to pings as per pre 1.12.2 timings
                // This should effectively place the keepalive handling back to "as it was" before 1.12.2
                long currentTime = Util.getMillis();
                long elapsedTime = currentTime - this.keepAliveTime;
        """);
        source.replace("before ServerGamePacketListenerImpl/tick()/greater_than_equal", "head ServerGamePacketListenerImpl/tick()/block [13/15]", """
                if (this.keepAlivePending) {
                    if (!this.processedDisconnect && elapsedTime >= KEEPALIVE_LIMIT) { // check keepalive limit, don't fire if already disconnected
                        ServerGamePacketListenerImpl.LOGGER.warn("{} was kicked due to keepalive timeout!", this.player.getScoreboardName()); // more info
                        this.disconnect(Component.translatable("disconnect.timeout", new Object[0]), org.bukkit.event.player.PlayerKickEvent.Cause.TIMEOUT); // Paper - kick event cause
                    }
                } else {
                    if (elapsedTime >= 15000L) { // 15 seconds
        """);
        source.replace("after ServerGamePacketListenerImpl/tick()/assignment [20/23]", "before ServerGamePacketListenerImpl/tick()/new ClientboundKeepAlivePacket", """
                        this.keepAliveTime = currentTime;
                        this.keepAliveChallenge = currentTime;
        """);
        source.insert("after ServerGamePacketListenerImpl/tick()/if [7/10]", """
                // Paper end
        """);
        source.insert("after ServerGamePacketListenerImpl/tick()/spam", """
                if (tabSpamLimiter.get() > 0) tabSpamLimiter.getAndDecrement(); // Paper - split to seperate variable
                if (recipeSpamPackets.get() > 0) recipeSpamPackets.getAndDecrement(); // Paper
        """);
        source.replace("ServerGamePacketListenerImpl/tick()/multiply", """
                if (this.player.getLastActionTime() > 0L && this.server.getPlayerIdleTimeout() > 0 && Util.getMillis() - this.player.getLastActionTime() > (long) (this.server.getPlayerIdleTimeout() * 1000 * 60) && !this.player.wonGame) { // Paper - Prevent AFK kick while watching end credits.
        """);
        source.replace("after ServerGamePacketListenerImpl/tick()/call resetLastActionTime", "tail ServerGamePacketListenerImpl/tick()/block [15/15]", """
                    this.disconnect(Component.translatable("multiplayer.disconnect.idling"), org.bukkit.event.player.PlayerKickEvent.Cause.IDLING); // Paper - kick event cause
        """);
        source.replace("ServerGamePacketListenerImpl/tick()/call stopTiming", """

                // Paper start
                if (!hasLoggedExpiry && this.chatSession != null && this.chatSession.profilePublicKey().data().hasExpired()) {
                    LOGGER.info("Player profile key for {} has expired!", this.player.getName().getString());
                    hasLoggedExpiry = true;
                }
                // Paper end
        """);
        source.replace("after ServerGamePacketListenerImpl/isSingleplayerOwner()", "tail ServerGamePacketListenerImpl/disconnect(Component)", """

            @io.papermc.paper.annotation.DoNotUse // Paper
            public void disconnect(String s) {
                // Paper start
                this.disconnect(net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(s), org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN);
        """);
        source.replace("after ServerGamePacketListenerImpl/disconnect(Component)", "before ServerGamePacketListenerImpl/disconnect(String)", """

        """);
        source.replace("before ServerGamePacketListenerImpl/disconnect(String)", "head ServerGamePacketListenerImpl/disconnect(String)", """
            public void disconnect(String s, PlayerKickEvent.Cause cause) {
                this.disconnect(net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(s), cause);
            }

            @io.papermc.paper.annotation.DoNotUse // Paper
            public void disconnect(final Component reason) {
                this.disconnect(PaperAdventure.asAdventure(reason), org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN);
            }

            public void disconnect(final Component reason, PlayerKickEvent.Cause cause) {
                this.disconnect(PaperAdventure.asAdventure(reason), cause);
            }

            public void disconnect(net.kyori.adventure.text.Component reason, org.bukkit.event.player.PlayerKickEvent.Cause cause) {
                // Paper end
        """);
        source.replace("head ServerGamePacketListenerImpl/disconnect(String)/anonymous/evaluate()/block", "before ServerGamePacketListenerImpl/disconnect(String)/anonymous/evaluate()/return", """
                            ServerGamePacketListenerImpl.this.disconnect(reason, cause); // Paper - adventure, kick event cause
        """);
        source.replace("ServerGamePacketListenerImpl/disconnect(String)/plus", """
                net.kyori.adventure.text.Component leaveMessage = net.kyori.adventure.text.Component.translatable("multiplayer.player.left", net.kyori.adventure.text.format.NamedTextColor.YELLOW, io.papermc.paper.configuration.GlobalConfiguration.get().messages.useDisplayNameInQuitMessage ? this.player.getBukkitEntity().displayName() : net.kyori.adventure.text.Component.text(this.player.getScoreboardName())); // Paper - Adventure
        """);
        source.replace("ServerGamePacketListenerImpl/disconnect(String)/event", """
                PlayerKickEvent event = new PlayerKickEvent(this.player.getBukkitEntity(), reason, leaveMessage, cause); // Paper - Adventure & kick event reason
        """);
        source.replace("ServerGamePacketListenerImpl/disconnect(String)/assignment", "");
        source.replace("ServerGamePacketListenerImpl/disconnect(String)/int_literal", """
                final Component ichatbasecomponent = PaperAdventure.asVanilla(event.reason()); // Paper - Adventure
        """);
        source.insert("before ServerGamePacketListenerImpl/disconnect(String)/call send", """
                this.player.quitReason = org.bukkit.event.player.PlayerQuitEvent.QuitReason.KICKED; // Paper
        """);
        source.replace("after ServerGamePacketListenerImpl/disconnect(String)/call send", "after ServerGamePacketListenerImpl/disconnect(String)/call onDisconnect", """
                this.onDisconnect(ichatbasecomponent, event.leaveMessage()); // CraftBukkit - fire quit instantly // Paper - use kick event leave message
        """);
        source.replace("before ServerGamePacketListenerImpl/disconnect(String)/member_reference", "tail ServerGamePacketListenerImpl/disconnect(String)", """
                minecraftserver.scheduleOnMain(networkmanager::handleDisconnection); // Paper
        """);
        source.replace("ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/call disconnect", """
                    this.disconnect(Component.translatable("multiplayer.disconnect.invalid_vehicle_movement"), org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_VEHICLE_MOVEMENT); // Paper - kick event cause
        """);
        source.insert("before ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/equal_to", """
                    // Paper start
                    if (this.awaitingPositionFromClient != null || this.player.isImmobile() || entity.isRemoved()) {
                        return;
                    }
                    // Paper end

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
                        // Paper end - fix large move vectors killing the server
        """);
        source.replace("after ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/d10", "before ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/plus_assignment", """

                        // Paper start - fix large move vectors killing the server
                        double otherFieldX = d3 - this.vehicleLastGoodX;
                        double otherFieldY = d4 - this.vehicleLastGoodY - 1.0E-6D;
                        double otherFieldZ = d5 - this.vehicleLastGoodZ;
                        d10 = Math.max(d10, (otherFieldX * otherFieldX + otherFieldY * otherFieldY + otherFieldZ * otherFieldZ) - 1);
                        // Paper end - fix large move vectors killing the server

                        // CraftBukkit start - handle custom speeds and skipped ticks
        """);
        source.insert("before ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/call isSingleplayerOwner", """
                        // Paper start - Prevent moving into unloaded chunks
                        if (player.level.paperConfig().chunks.preventMovingIntoUnloadedChunks && (
                            !worldserver.areChunksLoadedForMove(this.player.getBoundingBox().expandTowards(new Vec3(toX, toY, toZ).subtract(this.player.position()))) ||
                                !worldserver.areChunksLoadedForMove(entity.getBoundingBox().expandTowards(new Vec3(toX, toY, toZ).subtract(entity.position())))
                            )) {
                            this.connection.send(new ClientboundMoveVehiclePacket(entity));
                            return;
                        }
                        // Paper end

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

                Level world = entity.level;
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
        source.replace("before ServerGamePacketListenerImpl/handleAcceptTeleportPacket(ServerboundAcceptTeleportationPacket)/string_literal", "before ServerGamePacketListenerImpl/handleAcceptTeleportPacket(ServerboundAcceptTeleportationPacket)/return", """
                        this.disconnect(Component.translatable("multiplayer.disconnect.invalid_player_movement"), org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PLAYER_MOVEMENT); // Paper - kick event cause
        """);
        source.replace("ServerGamePacketListenerImpl/handleAcceptTeleportPacket(ServerboundAcceptTeleportationPacket)/call getYRot", """
                    this.player.moveTo(this.awaitingPositionFromClient.x, this.awaitingPositionFromClient.y, this.awaitingPositionFromClient.z, this.player.getYRot(), this.player.getXRot()); // Paper - use proper moveTo for teleportation
        """);
        source.insert("before ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)", """
            // Paper start
            private static final java.util.concurrent.ExecutorService TAB_COMPLETE_EXECUTOR = java.util.concurrent.Executors.newFixedThreadPool(4,
                new com.google.common.util.concurrent.ThreadFactoryBuilder().setDaemon(true).setNameFormat("Async Tab Complete Thread - #%d").setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(net.minecraft.server.MinecraftServer.LOGGER)).build());
            // Paper end
        """);
        source.replace("after ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/packet", "after ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/call getLevel", """
                // PacketUtils.ensureRunningOnSameThread(packet, this, this.player.getLevel()); // Paper - run this async
        """);
        source.replace("before ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/call isOp", "after ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/string_literal", """
                if (this.chatSpamTickCount.addAndGet(io.papermc.paper.configuration.GlobalConfiguration.get().spamLimiter.tabSpamIncrement) > io.papermc.paper.configuration.GlobalConfiguration.get().spamLimiter.tabSpamLimit && !this.server.getPlayerList().isOp(this.player.getGameProfile())) { // Paper start - split and make configurable
                    server.scheduleOnMain(() -> this.disconnect(Component.translatable("disconnect.spam", new Object[0]), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM)); // Paper - kick event cause
        """);
        source.insert("after ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/if [1/3]", """
                // Paper start
                String str = packet.getCommand(); int index = -1;
                if (str.length() > 64 && ((index = str.indexOf(' ')) == -1 || index >= 64)) {
                    server.scheduleOnMain(() -> this.disconnect(Component.translatable("disconnect.spam", new Object[0]), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM)); // Paper - kick event cause
                    return;
                }
                // Paper end
        """);
        source.insert("before ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/stringreader", """
                // Paper start - Don't suggest if tab-complete is disabled
                if (org.spigotmc.SpigotConfig.tabComplete < 0) {
                    return;
                }
                // Paper end - Don't suggest if tab-complete is disabled
                // Paper start - async tab completion
                TAB_COMPLETE_EXECUTOR.execute(() -> {
        """);
        source.insert("after ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/if [2/3]", """
                    final String command = packet.getCommand();
                    final com.destroystokyo.paper.event.server.AsyncTabCompleteEvent event = new com.destroystokyo.paper.event.server.AsyncTabCompleteEvent(this.getCraftPlayer(), command, true, null);
                    event.callEvent();
                    final java.util.List<com.destroystokyo.paper.event.server.AsyncTabCompleteEvent.Completion> completions = event.isCancelled() ? com.google.common.collect.ImmutableList.of() : event.completions();
                    // If the event isn't handled, we can assume that we have no completions, and so we'll ask the server
                    if (!event.isHandled()) {
                        if (!event.isCancelled()) {
        """);
        source.replace("ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/call parse", """
                            this.server.scheduleOnMain(() -> { // This needs to be on main
                                ParseResults<CommandSourceStack> parseresults = this.server.getCommands().getDispatcher().parse(stringreader, this.player.createCommandSourceStack());
        """);
        source.replace("before ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/suggestions", "after ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/call send", """
                                this.server.getCommands().getDispatcher().getCompletionSuggestions(parseresults).thenAccept((suggestions) -> {
                                    // Paper start - Brigadier API
                                    com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent suggestEvent = new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent(this.getCraftPlayer(), suggestions, command);
                                    suggestEvent.setCancelled(suggestions.isEmpty());
                                    if (!suggestEvent.callEvent()) return;
                                    this.connection.send(new ClientboundCommandSuggestionsPacket(packet.getId(), suggestEvent.getSuggestions()));
                                    // Paper end - Brigadier API
                                });
                            });
                        }
                    } else if (!completions.isEmpty()) {
                        final com.mojang.brigadier.suggestion.SuggestionsBuilder builder0 = new com.mojang.brigadier.suggestion.SuggestionsBuilder(command, stringreader.getTotalLength());
                        final com.mojang.brigadier.suggestion.SuggestionsBuilder builder = builder0.createOffset(builder0.getInput().lastIndexOf(' ') + 1);
                        completions.forEach(completion -> {
                            final Integer intSuggestion = com.google.common.primitives.Ints.tryParse(completion.suggestion());
                            if (intSuggestion != null) {
                                builder.suggest(intSuggestion, PaperAdventure.asVanilla(completion.tooltip()));
                            } else {
                                builder.suggest(completion.suggestion(), PaperAdventure.asVanilla(completion.tooltip()));
                            }
                        });
                        // Paper start - Brigadier API
                        com.mojang.brigadier.suggestion.Suggestions suggestions = builder.buildFuture().join();
                        com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent suggestEvent = new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent(this.getCraftPlayer(), suggestions, command);
                        suggestEvent.setCancelled(suggestions.isEmpty());
                        if (!suggestEvent.callEvent()) return;
                        this.connection.send(new ClientboundCommandSuggestionsPacket(packet.getId(), suggestEvent.getSuggestions()));
                        // Paper end - Brigadier API
                    }
        """);
        source.insert("tail ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)", """
                // Paper end - async tab completion
        """);
        source.replace("ServerGamePacketListenerImpl/handleSetCommandBlock(ServerboundSetCommandBlockPacket)/call canUseGameMasterBlocks", """
                } else if (!this.player.canUseGameMasterBlocks() && (!this.player.isCreative() || !this.player.getBukkitEntity().hasPermission("minecraft.commandblock"))) { // Paper - command block permission
        """);
        source.replace("ServerGamePacketListenerImpl/handleSetCommandMinecart(ServerboundSetCommandMinecartPacket)/call canUseGameMasterBlocks", """
                } else if (!this.player.canUseGameMasterBlocks() && (!this.player.isCreative() || !this.player.getBukkitEntity().hasPermission("minecraft.commandblock"))) { // Paper - command block permission
        """);
        source.replace("after ServerGamePacketListenerImpl/handlePickItem(ServerboundPickItemPacket)/call getLevel", "after ServerGamePacketListenerImpl/handlePickItem(ServerboundPickItemPacket)/call pickSlot", """
                // Paper start - validate pick item position
                if (!(packet.getSlot() >= 0 && packet.getSlot() < this.player.getInventory().items.size())) {
                    ServerGamePacketListenerImpl.LOGGER.warn("{} tried to set an invalid carried item", this.player.getName().getString());
                    this.disconnect("Invalid hotbar selection (Hacking?)", org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // Paper - kick event cause
                    return;
                }
                this.player.getInventory().pickSlot(packet.getSlot()); // Paper - Diff above if changed
                // Paper end
        """);
        source.insert("after ServerGamePacketListenerImpl/handleEditBook(ServerboundEditBookPacket)/packet", """
                // Paper start
                if (!this.cserver.isPrimaryThread()) {
                    List<String> pageList = packet.getPages();
                    long byteTotal = 0;
                    int maxBookPageSize = io.papermc.paper.configuration.GlobalConfiguration.get().itemValidation.bookSize.pageMax;
                    double multiplier = Math.max(0.3D, Math.min(1D, io.papermc.paper.configuration.GlobalConfiguration.get().itemValidation.bookSize.totalMultiplier));
                    long byteAllowed = maxBookPageSize;
                    for (String testString : pageList) {
                        int byteLength = testString.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
                        if (byteLength > 256 * 4) {
                            ServerGamePacketListenerImpl.LOGGER.warn(this.player.getScoreboardName() + " tried to send a book with with a page too large!");
                            server.scheduleOnMain(() -> this.disconnect("Book too large!", org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION)); // Paper - kick event cause
                            return;
                        }
                        byteTotal += byteLength;
                        int length = testString.length();
                        int multibytes = 0;
                        if (byteLength != length) {
                            for (char c : testString.toCharArray()) {
                                if (c > 127) {
                                    multibytes++;
                                }
                            }
                        }
                        byteAllowed += (maxBookPageSize * Math.min(1, Math.max(0.1D, (double) length / 255D))) * multiplier;

                        if (multibytes > 1) {
                            // penalize MB
                            byteAllowed -= multibytes;
                        }
                    }

                    if (byteTotal > byteAllowed) {
                        ServerGamePacketListenerImpl.LOGGER.warn(this.player.getScoreboardName() + " tried to send too large of a book. Book Size: " + byteTotal + " - Allowed:  "+ byteAllowed + " - Pages: " + pageList.size());
                        server.scheduleOnMain(() -> this.disconnect("Book too large!", org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION)); // Paper - kick event cause
                        return;
                    }
                }
                // Paper end
        """);
        source.replace("after ServerGamePacketListenerImpl/handleEditBook(ServerboundEditBookPacket)/plus", "before ServerGamePacketListenerImpl/handleEditBook(ServerboundEditBookPacket)/return", """
                    server.scheduleOnMain(() -> this.disconnect("Book edited too quickly!", org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION)); // Paper - kick event cause // Paper - Also ensure this is called on main
        """);
        source.replace("before ServerGamePacketListenerImpl/updateBookPages(List<FilteredText>, UnaryOperator<String>, ItemStack, int, ItemStack)/call handleEditBookEvent", "tail ServerGamePacketListenerImpl/updateBookPages(List<FilteredText>, UnaryOperator<String>, ItemStack, int, ItemStack)", """
                this.player.getInventory().setItem(slot, CraftEventFactory.handleEditBookEvent(player, slot, handItem, itemstack)); // CraftBukkit // Paper - Don't ignore result (see other callsite for handleEditBookEvent)
        """);
        source.replace("ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/call disconnect", """
                    this.disconnect(Component.translatable("multiplayer.disconnect.invalid_player_movement"), org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PLAYER_MOVEMENT); // Paper - kick event cause
        """);
        source.replace("after ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/null_literal", "head ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/block [7/33]", """
                            if (false && this.tickCount - this.awaitingTeleportTime > 20) { // Paper - this will greatly screw with clients with > 1000ms RTT
        """);
        source.replace("before ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/d0", "after ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/d2", """
                            double d0 = ServerGamePacketListenerImpl.clampHorizontal(packet.getX(this.player.getX())); final double toX = d0; // Paper - OBFHELPER
                            double d1 = ServerGamePacketListenerImpl.clampVertical(packet.getY(this.player.getY())); final double toY = d1;
                            double d2 = ServerGamePacketListenerImpl.clampHorizontal(packet.getZ(this.player.getZ())); final double toZ = d2; // Paper - OBFHELPER
        """);
        source.replace("after ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/d10", "after ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/d11", """
                                // Paper start - fix large move vectors killing the server
                                double currDeltaX = toX - prevX;
                                double currDeltaY = toY - prevY;
                                double currDeltaZ = toZ - prevZ;
                                double d11 = Math.max(d7 * d7 + d8 * d8 + d9 * d9, (currDeltaX * currDeltaX + currDeltaY * currDeltaY + currDeltaZ * currDeltaZ) - 1);
                                // Paper end - fix large move vectors killing the server
                                // Paper start - fix large move vectors killing the server
                                double otherFieldX = d0 - this.lastGoodX;
                                double otherFieldY = d1 - this.lastGoodY;
                                double otherFieldZ = d2 - this.lastGoodZ;
                                d11 = Math.max(d11, (otherFieldX * otherFieldX + otherFieldY * otherFieldY + otherFieldZ * otherFieldZ) - 1);
                                // Paper end - fix large move vectors killing the server
        """);
        source.insert("after ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/if [11/25]", """
                                    // Paper start - Prevent moving into unloaded chunks
                                    if (player.level.paperConfig().chunks.preventMovingIntoUnloadedChunks && (this.player.getX() != toX || this.player.getZ() != toZ) && !worldserver.areChunksLoadedForMove(this.player.getBoundingBox().expandTowards(new Vec3(toX, toY, toZ).subtract(this.player.position())))) {
                                        this.internalTeleport(this.player.getX(), this.player.getY(), this.player.getZ(), this.player.getYRot(), this.player.getXRot(), Collections.emptySet());
                                        return;
                                    }
                                    // Paper end
        """);
        source.replace("ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/axisalignedbb", """
                                    AABB axisalignedbb = this.player.getBoundingBox(); // Paper - diff on change, should be old AABB
        """);
        source.replace("before ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/minus [8/18]", "before ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/flag", """
                                    d7 = d0 - this.lastGoodX; // Paper - diff on change, used for checking large move vectors above
                                    d8 = d1 - this.lastGoodY; // Paper - diff on change, used for checking large move vectors above
                                    d9 = d2 - this.lastGoodZ; // Paper - diff on change, used for checking large move vectors above
        """);
        source.replace("ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/call jumpFromGround", """
                                        // Paper start - Add player jump event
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
                                        // Paper end
        """);
        source.insert("after ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/new Vec3", """
                                    boolean didCollide = toX != this.player.getX() || toY != this.player.getY() || toZ != this.player.getZ(); // Paper - needed here as the difference in Y can be reset - also note: this is only a guess at whether collisions took place, floating point errors can make this true when it shouldn't be...
        """);
        source.insert("before ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/d12", """
                                    // Paper start - prevent position desync
                                    if (this.awaitingPositionFromClient != null) {
                                        return; // ... thanks Mojang for letting move calls teleport across dimensions.
                                    }
                                    // Paper end - prevent position desync
        """);
        source.replace("after ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/call isCreative", "before ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/call warn [2/2]", """
                                        flag2 = true; // Paper - diff on change, this should be moved wrongly
        """);
        source.replace("before ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/call noCollision", "before ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/call emptySet", """
                                    // Paper start - optimise out extra getCubes
                                    // Original for reference:
                                    // boolean teleportBack = flag2 && worldserver.getCubes(this.player, axisalignedbb) || (didCollide && this.a((IWorldReader) worldserver, axisalignedbb));
                                    boolean teleportBack = flag2; // violating this is always a fail
                                    if (!this.player.noPhysics && !this.player.isSleeping() && !teleportBack) {
                                        AABB newBox = this.player.getBoundingBox();
                                        if (didCollide || !axisalignedbb.equals(newBox)) {
                                            // note: only call after setLocation, or else getBoundingBox is wrong
                                            teleportBack = this.hasNewCollision(worldserver, this.player, axisalignedbb, newBox);
                                        } // else: no collision at all detected, why do we care?
                                    }
                                    if (!this.player.noPhysics && !this.player.isSleeping() && teleportBack) { // Paper end - optimise out extra getCubes
        """);
        source.insert("before ServerGamePacketListenerImpl/isPlayerCollidingWithAnythingNew(LevelReader, AABB)", """
            // Paper start - optimise out extra getCubes
            private boolean hasNewCollision(final ServerLevel world, final Entity entity, final AABB oldBox, final AABB newBox) {
                final List<AABB> collisions = io.papermc.paper.util.CachedLists.getTempCollisionList();
                try {
                    io.papermc.paper.util.CollisionUtil.getCollisions(world, entity, newBox, collisions, false, true,
                        true, false, null, null);

                    for (int i = 0, len = collisions.size(); i < len; ++i) {
                        final AABB box = collisions.get(i);
                        if (!io.papermc.paper.util.CollisionUtil.voxelShapeIntersect(box, oldBox)) {
                            return true;
                        }
                    }

                    return false;
                } finally {
                    io.papermc.paper.util.CachedLists.returnTempCollisionList(collisions);
                }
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
                // Paper end
        """);
        source.replace("ServerGamePacketListenerImpl/teleport(double, double, double, float, float, Set<RelativeMovement>, PlayerTeleportEvent.TeleportCause)/call clear", """
                    //set.clear(); // Can't relative teleport // Paper - Teleport API: Now you can!
        """);
        source.replace("before ServerGamePacketListenerImpl/internalTeleport(double, double, double, float, float, Set<RelativeMovement>)", "head ServerGamePacketListenerImpl/internalTeleport(double, double, double, float, float, Set<RelativeMovement>)", """
            public void internalTeleport(double d0, double d1, double d2, float f, float f1, Set<RelativeMovement> set) { // Paper
                org.spigotmc.AsyncCatcher.catchOp("teleport"); // Paper
                // Paper start
                if (player.isRemoved()) {
                    LOGGER.info("Attempt to teleport removed player {} restricted", player.getScoreboardName());
                    if (server.isDebugging()) io.papermc.paper.util.TraceUtil.dumpTraceForThread("Attempt to teleport removed player");
                    return;
                }
                // Paper end
        """);
        source.replace("before ServerGamePacketListenerImpl/internalTeleport(double, double, double, float, float, Set<RelativeMovement>)/call absMoveTo", "before ServerGamePacketListenerImpl/internalTeleport(double, double, double, float, float, Set<RelativeMovement>)/minus", """
                this.player.moveTo(d0, d1, d2, f, f1); // Paper - use proper moveTo for teleportation
        """);
        source.replace("after ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/plus", "after ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/call disconnect", """
                                    this.disconnect("You dropped your items too quickly (Hacking?)", org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // Paper - kick event cause
        """);
        source.insert("before ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/call getDirection", """
                        // Paper start - Don't allow digging in unloaded chunks
                        if (this.player.level.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4) == null) {
                            this.player.connection.ackBlockChangesUpTo(packet.getSequence());
                            return;
                        }
                        // Paper end - Don't allow digging in unloaded chunks
                        // Paper start - send block entities after prediction
                        this.player.gameMode.capturedBlockEntity = false;
                        this.player.gameMode.captureSentBlockEntities = true;
                        // Paper end - send block entities after prediction
        """);
        source.insert("after ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/call ackBlockChangesUpTo", """
                        // Paper start - send block entities after prediction
                        this.player.gameMode.captureSentBlockEntities = false;
                        // If a block entity was modified speedup the block change ack to avoid the block entity
                        // being overriden.
                        if (this.player.gameMode.capturedBlockEntity) {
                            // manually tick
                            this.send(new ClientboundBlockChangedAckPacket(this.ackBlockChangesUpTo));
                            this.player.connection.ackBlockChangesUpTo = -1;

                            this.player.gameMode.capturedBlockEntity = false;
                            BlockEntity tileentity = this.player.level.getBlockEntity(blockposition);
                            if (tileentity != null) {
                                this.player.connection.send(tileentity.getUpdatePacket());
                            }
                        }
                        // Paper end - send block entities after prediction
        """);
        source.insert("after ServerGamePacketListenerImpl/lastLimitedPacket", """
            private static final int THRESHOLD = io.papermc.paper.configuration.GlobalConfiguration.get().spamLimiter.incomingPacketThreshold; // Paper - Configurable threshold
        """);
        source.replace("head ServerGamePacketListenerImpl/checkLimit(long)", "after ServerGamePacketListenerImpl/checkLimit(long)/less_than", """
                if (this.lastLimitedPacket != -1 && timestamp - this.lastLimitedPacket < THRESHOLD && this.limitedPackets++ >= 8) { // Paper - Use threshold, raise packet limit to 8
        """);
        source.replace("ServerGamePacketListenerImpl/checkLimit(long)/equal_to", """
                if (this.lastLimitedPacket == -1 || timestamp - this.lastLimitedPacket >= THRESHOLD) { // Paper
        """);
        source.insert("after ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/vec3d", """
                    // Paper start - improve distance check
                    if (!Double.isFinite(vec3d.x) || !Double.isFinite(vec3d.y) || !Double.isFinite(vec3d.z)) {
                        return;
                    }
                    // Paper end
        """);
        source.replace("ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/plus", """
                            if (this.awaitingPositionFromClient == null && this.player.distanceToSqr((double) blockposition.getX() + 0.5D, (double) blockposition.getY() + 0.5D, (double) blockposition.getZ() + 0.5D) < 64.0D && (worldserver.mayInteract(this.player, blockposition)  || (worldserver.paperConfig().spawn.allowUsingSignsInsideSpawnProtection && worldserver.getBlockState(blockposition).getBlock() instanceof net.minecraft.world.level.block.SignBlock))) { // Paper - sign check
        """);
        source.replace("before ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/call shouldSwing", "before ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/call swing", """
                                } else if (enuminteractionresult.shouldSwing() && !this.player.gameMode.interactResult) { // Paper
        """);
        source.replace("after ServerGamePacketListenerImpl/handleResourcePackResponse(ServerboundResourcePackPacket)/equal_to", "after ServerGamePacketListenerImpl/handleResourcePackResponse(ServerboundResourcePackPacket)/call disconnect", """
                    ServerGamePacketListenerImpl.LOGGER.info("Disconnecting {} due to resource pack rejection", this.player.getGameProfile().getName()); // Paper - Don't print component in resource pack rejection message
                    this.disconnect(Component.translatable("multiplayer.requiredTexturePrompt.disconnect"), org.bukkit.event.player.PlayerKickEvent.Cause.RESOURCE_PACK_REJECTION); // Paper - add cause
        """);
        source.replace("after ServerGamePacketListenerImpl/handleResourcePackResponse(ServerboundResourcePackPacket)/if", "tail ServerGamePacketListenerImpl/handleResourcePackResponse(ServerboundResourcePackPacket)", """
                // Paper start
                PlayerResourcePackStatusEvent.Status packStatus = PlayerResourcePackStatusEvent.Status.values()[packet.action.ordinal()];
                player.getBukkitEntity().setResourcePackStatus(packStatus);
                this.cserver.getPluginManager().callEvent(new PlayerResourcePackStatusEvent(this.getCraftPlayer(), packStatus)); // CraftBukkit
                // Paper end
        """);
        source.insert("after ServerGamePacketListenerImpl/onDisconnect(Component)/reason", """
                // Paper start
                this.onDisconnect(reason, null);
            }
            public void onDisconnect(Component reason, @Nullable net.kyori.adventure.text.Component quitMessage) {
                // Paper end
        """);
        source.replace("before ServerGamePacketListenerImpl/onDisconnect(Component)/quitMessage", "after ServerGamePacketListenerImpl/onDisconnect(Component)/call fromString", """
                // Paper start - Adventure
                quitMessage = quitMessage == null ? this.server.getPlayerList().remove(this.player) : this.server.getPlayerList().remove(this.player, quitMessage); // Paper - pass in quitMessage to fix kick message not being used
                if ((quitMessage != null) && !quitMessage.equals(net.kyori.adventure.text.Component.empty())) {
                    this.server.getPlayerList().broadcastSystemMessage(PaperAdventure.asVanilla(quitMessage), false);
                    // Paper end
        """);
        source.insert("before ServerGamePacketListenerImpl/ackBlockChangesUpTo(int)/throw", """
                    this.disconnect("Expected packet sequence nr >= 0", org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // Paper
        """);
        source.insert("before ServerGamePacketListenerImpl/handleSetCarriedItem(ServerboundSetCarriedItemPacket)/event", """
                    if (packet.getSlot() == this.player.getInventory().selected) { return; } // Paper - don't fire itemheldevent when there wasn't a slot change
        """);
        source.replace("after ServerGamePacketListenerImpl/handleSetCarriedItem(ServerboundSetCarriedItemPacket)/call warn", "after ServerGamePacketListenerImpl/handleSetCarriedItem(ServerboundSetCarriedItemPacket)/call disconnect", """
                    this.disconnect("Invalid hotbar selection (Hacking?)", org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // CraftBukkit // Paper - kick event cause
        """);
        source.replace("ServerGamePacketListenerImpl/handleChat(ServerboundChatPacket)/string_literal", """
                    this.server.scheduleOnMain(() -> { // Paper - push to main for event firing
                    this.disconnect(Component.translatable("multiplayer.disconnect.illegal_characters"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_CHARACTERS); // Paper - add cause
                    }); // Paper - push to main for event firing
        """);
        source.replace("ServerGamePacketListenerImpl/handleChat(ServerboundChatPacket)/call decorate", """
                            CompletableFuture<net.minecraft.network.chat.ChatDecorator.Result> completablefuture1 = this.server.getChatDecorator().decorate(this.player, null, playerchatmessage.decoratedContent()); // Paper
        """);
        source.replace("after ServerGamePacketListenerImpl/handleChat(ServerboundChatPacket)/ovoid", "after ServerGamePacketListenerImpl/handleChat(ServerboundChatPacket)/call join", """
                                    PlayerChatMessage playerchatmessage1 = playerchatmessage.filter(((FilteredText) completablefuture.join()).mask()).withResult(completablefuture1.join()); // Paper
        """);
        source.replace("ServerGamePacketListenerImpl/handleChatCommand(ServerboundChatCommandPacket)/call disconnect", """
                    this.server.scheduleOnMain(() -> { // Paper - push to main for event firing
                    this.disconnect(Component.translatable("multiplayer.disconnect.illegal_characters"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_CHARACTERS); // Paper
                    }); // Paper - push to main for event firing
        """);
        source.insert("after ServerGamePacketListenerImpl/performChatCommand(ServerboundChatCommandPacket, LastSeenMessages)/command", """
                if (org.spigotmc.SpigotConfig.logCommands) { // Paper
        """);
        source.insert("after ServerGamePacketListenerImpl/performChatCommand(ServerboundChatCommandPacket, LastSeenMessages)/call info", """
                } // Paper
        """);
        source.replace("after ServerGamePacketListenerImpl/handleMessageDecodeFailure(SignedMessageChain.DecodeException)/parenthesized", "after ServerGamePacketListenerImpl/handleMessageDecodeFailure(SignedMessageChain.DecodeException)/call disconnect", """
                    this.disconnect(exception.getComponent(), exception.kickCause); // Paper - kick event causes
        """);
        source.replace("before ServerGamePacketListenerImpl/tryHandleChat(String, Instant, LastSeenMessages.Update)/call warn", "after ServerGamePacketListenerImpl/tryHandleChat(String, Instant, LastSeenMessages.Update)/call disconnect", """
                    ServerGamePacketListenerImpl.LOGGER.warn("{} sent out-of-order chat: '{}': {} > {}", this.player.getName().getString(), message, this.lastChatTimeStamp.get().getEpochSecond(), timestamp.getEpochSecond()); // Paper
                    this.server.scheduleOnMain(() -> { // Paper - push to main
                    this.disconnect(Component.translatable("multiplayer.disconnect.out_of_order_chat"), org.bukkit.event.player.PlayerKickEvent.Cause.OUT_OF_ORDER_CHAT); // Paper - kick event ca
                    }); // Paper - push to main
        """);
        source.replace("after ServerGamePacketListenerImpl/tryHandleChat(String, Instant, LastSeenMessages.Update)/equal_to", "after ServerGamePacketListenerImpl/tryHandleChat(String, Instant, LastSeenMessages.Update)/call send", """
                        this.send(new ClientboundSystemChatPacket(PaperAdventure.asAdventure(Component.translatable("chat.disabled.options").withStyle(ChatFormatting.RED)), false)); // Paper - Adventure
        """);
        source.replace("after ServerGamePacketListenerImpl/unpackAndApplyLastSeen(LastSeenMessages.Update)/call warn", "after ServerGamePacketListenerImpl/unpackAndApplyLastSeen(LastSeenMessages.Update)/call disconnect", """
                        this.disconnect(ServerGamePacketListenerImpl.CHAT_VALIDATION_FAILED, org.bukkit.event.player.PlayerKickEvent.Cause.CHAT_VALIDATION_FAILED); // Paper - kick event causes
        """);
        source.replace("before ServerGamePacketListenerImpl/isChatMessageIllegal(String)", "head ServerGamePacketListenerImpl/isChatMessageIllegal(String)", """
            public static boolean isChatMessageIllegal(String message) { // Paper - private -> public
        """);
        source.replace("ServerGamePacketListenerImpl/chat(String, PlayerChatMessage, boolean)/call startsWith", """
                if (false && !async && s.startsWith("/")) { // Paper - don't handle commands in chat logic
        """);
        source.replace("tail ServerGamePacketListenerImpl/chat(String, PlayerChatMessage, boolean)/block [4/19]", "before ServerGamePacketListenerImpl/chat(String, PlayerChatMessage, boolean)/player", """
                // Paper start
                } else if (true) {
                    final ChatProcessor cp = new ChatProcessor(this.server, this.player, original, async);
                    cp.process();
                    // Paper end
                } else if (false) { // Paper
        """);
        source.replace("before ServerGamePacketListenerImpl/handleCommand(String)", "after ServerGamePacketListenerImpl/handleCommand(String)/call startTiming", """
            public void handleCommand(String s) { // Paper - private -> public
                // Paper Start
                if (!org.spigotmc.AsyncCatcher.shuttingDown && !org.bukkit.Bukkit.isPrimaryThread()) {
                    LOGGER.error("Command Dispatched Async: " + s);
                    LOGGER.error("Please notify author of plugin causing this execution to fix this bug! see: http://bit.ly/1oSiM6C", new Throwable());
                    Waitable<Void> wait = new Waitable<>() {
                        @Override
                        protected Void evaluate() {
                            ServerGamePacketListenerImpl.this.handleCommand(s);
                            return null;
                        }
                    };
                    server.processQueue.add(wait);
                    try {
                        wait.get();
                        return;
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt(); // This is proper habit for java. If we aren't handling it, pass it on!
                    } catch (Exception e) {
                        throw new RuntimeException("Exception processing chat command", e.getCause());
                    }
                }
                // Paper End
                co.aikar.timings.MinecraftTimings.playerCommandTimer.startTiming(); // Paper
        """);
        source.replace("after ServerGamePacketListenerImpl/handleCommand(String)/call isCancelled", "before ServerGamePacketListenerImpl/handleCommand(String)/return [1/3]", """
                    co.aikar.timings.MinecraftTimings.playerCommandTimer.stopTiming(); // Paper
        """);
        source.replace("after ServerGamePacketListenerImpl/handleCommand(String)/catch", "tail ServerGamePacketListenerImpl/handleCommand(String)/block [6/6]", """
                    co.aikar.timings.MinecraftTimings.playerCommandTimer.stopTiming(); // Paper
        """);
        source.replace("after ServerGamePacketListenerImpl/broadcastChatMessage(PlayerChatMessage)/equal_to", "after ServerGamePacketListenerImpl/broadcastChatMessage(PlayerChatMessage)/call send", """
                    this.send(new ClientboundSystemChatPacket(PaperAdventure.asAdventure(Component.translatable("chat.cannotSend").withStyle(ChatFormatting.RED)), false)); // Paper - Adventure
        """);
        source.replace("ServerGamePacketListenerImpl/detectRateSpam(String)/call isOp", """
                if (counted && this.chatSpamTickCount.addAndGet(20) > 200 && !this.server.getPlayerList().isOp(this.player.getGameProfile())) { // Paper - exclude from SpigotConfig.spamExclusions
        """);
        source.replace("ServerGamePacketListenerImpl/detectRateSpam(String)/string_literal", """
                    this.disconnect(Component.translatable("disconnect.spam"), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM); // Paper - kick event cause
        """);
        source.replace("after ServerGamePacketListenerImpl/handleChatAck(ServerboundChatAckPacket)/call warn", "after ServerGamePacketListenerImpl/handleChatAck(ServerboundChatAckPacket)/call disconnect", """
                        this.disconnect(ServerGamePacketListenerImpl.CHAT_VALIDATION_FAILED, org.bukkit.event.player.PlayerKickEvent.Cause.CHAT_VALIDATION_FAILED); // Paper - kick event causes
        """);
        source.replace("ServerGamePacketListenerImpl/handleAnimate(ServerboundSwingPacket)/null_literal", """
                if (result == null || this.player.gameMode.getGameModeForPlayer() == GameType.ADVENTURE) { // Paper - call PlayerInteractEvent when left-clicking on a block in adventure mode
        """);
        source.replace("ServerGamePacketListenerImpl/handleAnimate(ServerboundSwingPacket)/event", """
                io.papermc.paper.event.player.PlayerArmSwingEvent event = new io.papermc.paper.event.player.PlayerArmSwingEvent(this.getCraftPlayer(), packet.getHand() == InteractionHand.MAIN_HAND ? org.bukkit.inventory.EquipmentSlot.HAND : org.bukkit.inventory.EquipmentSlot.OFF_HAND); // Paper
        """);
        source.insert("before ServerGamePacketListenerImpl/handlePlayerCommand(ServerboundPlayerCommandPacket)/break [3/11]", """

                        // Paper start - Hang on!
                        if (this.player.level.paperConfig().entities.behavior.parrotsAreUnaffectedByPlayerMovement) {
                            this.player.removeEntitiesOnShoulder();
                        }
                        // Paper end

        """);
        source.replace("after ServerGamePacketListenerImpl/addPendingMessage(PlayerChatMessage)/int_literal", "after ServerGamePacketListenerImpl/addPendingMessage(PlayerChatMessage)/string_literal", """
                        this.disconnect(Component.translatable("multiplayer.disconnect.too_many_pending_chats"), org.bukkit.event.player.PlayerKickEvent.Cause.TOO_MANY_PENDING_CHATS); // Paper - kick event cause
        """);
        source.insert("head ServerGamePacketListenerImpl/getRawAddress()/block", """
                // Paper start - this can be nullable in the case of a Unix domain socket, so if it is, fake something
                if (connection.channel.remoteAddress() == null) {
                    return new java.net.InetSocketAddress(java.net.InetAddress.getLoopbackAddress(), 0);
                }
                // Paper end
        """);
        source.replace("ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/string_literal", """
                    this.disconnect( "Cannot interact with self!", org.bukkit.event.player.PlayerKickEvent.Cause.SELF_INTERACTION ); // Paper - add cause
        """);
        source.replace("after ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/anonymous/performInteraction(InteractionHand, ServerGamePacketListenerImpl.EntityInteraction, PlayerInteractEntityEvent)/call asItem", "after ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/anonymous/performInteraction(InteractionHand, ServerGamePacketListenerImpl.EntityInteraction, PlayerInteractEntityEvent)/new ClientboundAddEntityPacket", """
                                        entity.getEntityData().resendPossiblyDesyncedEntity(player); // Paper - The entire mob gets deleted, so resend it.
        """);
        source.replace("before ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/anonymous/performInteraction(InteractionHand, ServerGamePacketListenerImpl.EntityInteraction, PlayerInteractEntityEvent)/use Allay", "after ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/anonymous/performInteraction(InteractionHand, ServerGamePacketListenerImpl.EntityInteraction, PlayerInteractEntityEvent)/slot", """
                                        if (entity instanceof Allay allay) { // Paper
                                            ServerGamePacketListenerImpl.this.send(new ClientboundSetEquipmentPacket(entity.getId(), Arrays.stream(net.minecraft.world.entity.EquipmentSlot.values()).map((slot) -> Pair.of(slot, allay.stripMeta(allay.getItemBySlot(slot), true))).collect(Collectors.toList()))); // Paper - remove unnecessary item meta
        """);
        source.insert("before ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/anonymous/performInteraction(InteractionHand, ServerGamePacketListenerImpl.EntityInteraction, PlayerInteractEntityEvent)/return", """
                                    ServerGamePacketListenerImpl.this.player.containerMenu.sendAllDataToRemote(); // Paper - Refresh player inventory
        """);
        source.replace("before ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/anonymous/onAttack()/call disconnect", "before ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/anonymous/onAttack()/call warn", """
                                    ServerGamePacketListenerImpl.this.disconnect(Component.translatable("multiplayer.disconnect.invalid_entity_attacked"),  org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_ENTITY_ATTACKED); // Paper - add cause
        """);
        source.insert("after ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/if [3/5]", """
                // Paper start - fire event
                else {
                    packet.dispatch(new net.minecraft.network.protocol.game.ServerboundInteractPacket.Handler() {
                        @Override
                        public void onInteraction(net.minecraft.world.InteractionHand hand) {
                            ServerGamePacketListenerImpl.this.callPlayerUseUnknownEntityEvent(packet, hand);
                        }

                        @Override
                        public void onInteraction(net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.Vec3 pos) {
                            ServerGamePacketListenerImpl.this.callPlayerUseUnknownEntityEvent(packet, hand);
                        }

                        @Override
                        public void onAttack() {
                            ServerGamePacketListenerImpl.this.callPlayerUseUnknownEntityEvent(packet, net.minecraft.world.InteractionHand.MAIN_HAND);
                        }
                    });
                }
        """);
        source.insert("after ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)", """

            private void callPlayerUseUnknownEntityEvent(ServerboundInteractPacket packet, InteractionHand hand) {
                this.cserver.getPluginManager().callEvent(new com.destroystokyo.paper.event.player.PlayerUseUnknownEntityEvent(
                    this.getCraftPlayer(),
                    packet.getEntityId(),
                    packet.getActionType() == ServerboundInteractPacket.ActionType.ATTACK,
                    hand == InteractionHand.MAIN_HAND ? EquipmentSlot.HAND : EquipmentSlot.OFF_HAND
                ));
            }
            // Paper end
        """);
        source.replace("before ServerGamePacketListenerImpl/handleClientCommand(ServerboundClientCommandPacket)/access END_PORTAL", "before ServerGamePacketListenerImpl/handleClientCommand(ServerboundClientCommandPacket)/call trigger", """
                            this.player = this.server.getPlayerList().respawn(this.player, this.server.getLevel(this.player.getRespawnDimension()), true, null, true, RespawnReason.END_PORTAL, org.bukkit.event.player.PlayerRespawnEvent.RespawnFlag.END_PORTAL); // Paper - add isEndCreditsRespawn argument
        """);
        source.replace("after ServerGamePacketListenerImpl/handleClientCommand(ServerboundClientCommandPacket)/call isHardcore", "after ServerGamePacketListenerImpl/handleClientCommand(ServerboundClientCommandPacket)/call set", """
                                this.player.setGameMode(GameType.SPECTATOR, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.HARDCORE_DEATH, null); // Paper
                                ((GameRules.BooleanValue) this.player.getLevel().getGameRules().getRule(GameRules.RULE_SPECTATORSGENERATECHUNKS)).set(false, this.player.getLevel()); // Paper
        """);
        source.insert("head ServerGamePacketListenerImpl/handleContainerClose(ServerboundContainerClosePacket)/block", """
                // Paper start
                handleContainerClose(packet, InventoryCloseEvent.Reason.PLAYER);
            }
            public void handleContainerClose(ServerboundContainerClosePacket packet, InventoryCloseEvent.Reason reason) {
                // Paper end
        """);
        source.replace("after ServerGamePacketListenerImpl/handleContainerClose(ServerboundContainerClosePacket)/if", "after ServerGamePacketListenerImpl/handleContainerClose(ServerboundContainerClosePacket)/call handleInventoryCloseEvent", """
                CraftEventFactory.handleInventoryCloseEvent(this.player, reason); // CraftBukkit // Paper
        """);
        source.insert("after ServerGamePacketListenerImpl/handlePlaceRecipe(ServerboundPlaceRecipePacket)/packet", """
                // Paper start
                if (!org.bukkit.Bukkit.isPrimaryThread()) {
                    if (recipeSpamPackets.addAndGet(io.papermc.paper.configuration.GlobalConfiguration.get().spamLimiter.recipeSpamIncrement) > io.papermc.paper.configuration.GlobalConfiguration.get().spamLimiter.recipeSpamLimit) {
                        server.scheduleOnMain(() -> this.disconnect(net.minecraft.network.chat.Component.translatable("disconnect.spam", new Object[0]), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM)); // Paper - kick event cause
                        return;
                    }
                }
                // Paper end
        """);
        source.replace("before ServerGamePacketListenerImpl/handlePlaceRecipe(ServerboundPlaceRecipePacket)/irecipe", "after ServerGamePacketListenerImpl/handlePlaceRecipe(ServerboundPlaceRecipePacket)/call ifPresent", """
                        // Paper start - fire event for clicking recipes in the recipe book
                        com.destroystokyo.paper.event.player.PlayerRecipeBookClickEvent event = new com.destroystokyo.paper.event.player.PlayerRecipeBookClickEvent(
                            player.getBukkitEntity(), org.bukkit.craftbukkit.util.CraftNamespacedKey.fromMinecraft(packet.getRecipe()), packet.isShiftDown());
                        if (event.callEvent() && this.player.containerMenu instanceof RecipeBookMenu<?> recipeBookMenu) { // check if inventory changed during event handling
                            this.server.getRecipeManager().byKey(org.bukkit.craftbukkit.util.CraftNamespacedKey.toMinecraft(event.getRecipe())).ifPresent((irecipe) -> {
                                recipeBookMenu.handlePlacement(event.isMakeAll(), irecipe, this.player);
                            });
                        }
                        // Paper end
        """);
        source.replace("ServerGamePacketListenerImpl/handleSetCreativeModeSlot(ServerboundSetCreativeModeSlotPacket)/tileentity", """
                            // Paper start
                            BlockEntity tileentity = null;
                            if (this.player.distanceToSqr(blockposition.getX(), blockposition.getY(), blockposition.getZ()) < 32 * 32 && this.player.getLevel().isLoadedAndInBounds(blockposition)) {
                                tileentity = this.player.level.getBlockEntity(blockposition);
                            }
                            // Paper end
        """);
        source.replace("ServerGamePacketListenerImpl/handleSignUpdate(ServerboundSignUpdatePacket)/list", """
                // Paper start - cap line length - modified clients can send longer data than normal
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
                // Paper end
        """);
        source.insert("after ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<FilteredText>)/call warn", """
                        if (this.player.distanceToSqr(blockposition.getX(), blockposition.getY(), blockposition.getZ()) < 32 * 32) // Paper
        """);
        source.replace("after ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<FilteredText>)/if [4/6]", "before ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<FilteredText>)/player", """

                    // CraftBukkit start // Paper start - Adventure
        """);
        source.replace("after ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<FilteredText>)/z", "after ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<FilteredText>)/lines", """
                    List<net.kyori.adventure.text.Component> lines = new java.util.ArrayList<>();
        """);
        source.replace("ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<FilteredText>)/call filteredOrEmpty", """
                            lines.add(net.kyori.adventure.text.Component.text(SharedConstants.filterText(filteredtext.filteredOrEmpty()))); // Paper - adventure
        """);
        source.replace("ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<FilteredText>)/call raw", """
                            lines.add(net.kyori.adventure.text.Component.text(SharedConstants.filterText(filteredtext.raw()))); // Paper - adventure
        """);
        source.replace("before ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<FilteredText>)/components", "after ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<FilteredText>)/call setMessage", """
                        for (int i = 0; i < 4; i++) {
                            tileentitysign.setMessage(i, PaperAdventure.asVanilla(event.line(i)));
        """);
        source.insert("before ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<FilteredText>)/boolean_literal", """
                        // Paper end
        """);
        source.replace("after ServerGamePacketListenerImpl/handleKeepAlive(ServerboundKeepAlivePacket)/packet", "before ServerGamePacketListenerImpl/handleKeepAlive(ServerboundKeepAlivePacket)/equal_to", """
                //PacketUtils.ensureRunningOnSameThread(packet, this, this.player.getLevel()); // CraftBukkit // Paper - This shouldn't be on the main thread
        """);
        source.replace("ServerGamePacketListenerImpl/handleKeepAlive(ServerboundKeepAlivePacket)/string_literal", """
                    // Paper start - This needs to be handled on the main thread for plugins
                    server.submit(() -> {
                    this.disconnect(Component.translatable("disconnect.timeout"), org.bukkit.event.player.PlayerKickEvent.Cause.TIMEOUT); // Paper - kick event cause
                    });
                    // Paper end
        """);
        source.insert("after ServerGamePacketListenerImpl/handleClientInformation(ServerboundClientInformationPacket)/call getLevel", """
                // Paper start - do not accept invalid information
                if (packet.viewDistance() < 0) {
                    LOGGER.warn("Disconnecting " + this.player.getScoreboardName() + " for invalid view distance: " + packet.viewDistance());
                    this.disconnect("Invalid client settings", PlayerKickEvent.Cause.ILLEGAL_ACTION);
                    return;
                }
                // Paper end - do not accept invalid information
        """);
        source.insert("after ServerGamePacketListenerImpl/CUSTOM_UNREGISTER", """

            private static final ResourceLocation MINECRAFT_BRAND = new ResourceLocation("brand"); // Paper - Brand support
        """);
        source.replace("after ServerGamePacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/call error [1/3]", "tail ServerGamePacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/block [5/12]", """
                        this.disconnect("Invalid payload REGISTER!", org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PAYLOAD); // Paper - kick event cause
        """);
        source.replace("after ServerGamePacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/call error [2/3]", "tail ServerGamePacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/block [9/12]", """
                        this.disconnect("Invalid payload UNREGISTER!", org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PAYLOAD); // Paper - kick event cause
        """);
        source.insert("after ServerGamePacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/call readBytes", """
                        // Paper start - Brand support
                        if (packet.identifier.equals(MINECRAFT_BRAND)) {
                            try {
                                this.clientBrandName = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.copiedBuffer(data)).readUtf(256);
                            } catch (StringIndexOutOfBoundsException ex) {
                                this.clientBrandName = "illegal";
                            }
                        }
                        // Paper end
        """);
        source.replace("after ServerGamePacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/call error [3/3]", "tail ServerGamePacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/block [12/12]", """
                        this.disconnect("Invalid custom payload!", org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PAYLOAD); // Paper - kick event cause
        """);
        source.insert("before ServerGamePacketListenerImpl/isDisconnected()", """
            // Paper start - brand support
            public String getClientBrandName() {
                return clientBrandName;
            }
            // Paper end

        """);
        source.replace("head ServerGamePacketListenerImpl/isDisconnected()", "tail ServerGamePacketListenerImpl/isDisconnected()", """
                return (!this.player.joining && !this.connection.isConnected()) || this.processedDisconnect; // Paper
        """);
        source.replace("after ServerGamePacketListenerImpl/handleChangeDifficulty(ServerboundChangeDifficultyPacket)/int_literal", "after ServerGamePacketListenerImpl/handleChangeDifficulty(ServerboundChangeDifficultyPacket)/boolean_literal", """
                    // this.server.setDifficulty(packet.getDifficulty(), false); // Paper - don't allow clients to change this
        """);
        source.replace("after ServerGamePacketListenerImpl/handleChatSessionUpdate(ServerboundChatSessionUpdatePacket)/call isBefore", "after ServerGamePacketListenerImpl/handleChatSessionUpdate(ServerboundChatSessionUpdatePacket)/access EXPIRED_PROFILE_PUBLIC_KEY", """
                        this.disconnect(ProfilePublicKey.EXPIRED_PROFILE_PUBLIC_KEY, org.bukkit.event.player.PlayerKickEvent.Cause.EXPIRED_PROFILE_PUBLIC_KEY); // Paper - kick event causes
        """);
        source.replace("before ServerGamePacketListenerImpl/handleChatSessionUpdate(ServerboundChatSessionUpdatePacket)/call error", "after ServerGamePacketListenerImpl/handleChatSessionUpdate(ServerboundChatSessionUpdatePacket)/call getComponent", """
                            // ServerGamePacketListenerImpl.LOGGER.error("Failed to validate profile key: {}", profilepublickey_b.getMessage()); // Paper - unnecessary log
                            this.disconnect(profilepublickey_b.getComponent(), profilepublickey_b.kickCause); // Paper - kick event causes
        """);
        source.insert("before ServerGamePacketListenerImpl/resetPlayerChatState(RemoteChatSession)/call getUUID", """
                this.hasLoggedExpiry = false; // Paper
        """);
        source.replace("ServerGamePacketListenerImpl/resetPlayerChatState(RemoteChatSession)/call of", """
                    this.server.getPlayerList().broadcastAll(new ClientboundPlayerInfoUpdatePacket(EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.INITIALIZE_CHAT), List.of(this.player)), this.player); // Paper
        """);
    }
}
