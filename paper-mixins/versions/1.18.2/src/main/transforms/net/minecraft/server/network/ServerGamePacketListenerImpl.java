package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerGamePacketListenerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access ChatType", """
        import net.minecraft.network.FriendlyByteBuf;
        """);
        source.insert("before access ExecutionException", """
        import io.papermc.paper.adventure.ChatProcessor; // Paper
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        """);
        source.insert("after access InventoryClickEvent", """
        import org.bukkit.event.inventory.InventoryCloseEvent; // Paper
        """);
        source.insert("after access SmithingInventory", """
        import co.aikar.timings.MinecraftTimings; // Paper
        """);
        source.insert("after ServerGamePacketListenerImpl/server", """
            public Runnable playerJoinReady; // Paper
        """);
        source.replace("after ServerGamePacketListenerImpl/tickCount", "after ServerGamePacketListenerImpl/keepAliveTime", """
            private long keepAliveTime = Util.getMillis();
        """);
        source.insert("after ServerGamePacketListenerImpl/chatSpamTickCount", """
            private final java.util.concurrent.atomic.AtomicInteger tabSpamLimiter = new java.util.concurrent.atomic.AtomicInteger(); // Paper - configurable tab spam limits
            private final java.util.concurrent.atomic.AtomicInteger recipeSpamPackets =  new java.util.concurrent.atomic.AtomicInteger(); // Paper - auto recipe limit
        """);
        source.insert("after ServerGamePacketListenerImpl/knownMovePacketCount", """
            private static final int MAX_SIGN_LINE_LENGTH = Integer.getInteger("Paper.maxSignLength", 80);
            private static final long KEEPALIVE_LIMIT = Long.getLong("paper.playerconnection.keepalive", 30) * 1000; // Paper - provide property to set keepalive limit

            private String clientBrandName = null; // Paper - Brand name
        """);
        source.replace("head ServerGamePacketListenerImpl/tick()", "after ServerGamePacketListenerImpl/tick()/call startTiming", """
                // Paper start - login async
                Runnable playerJoinReady = this.playerJoinReady;
                if (playerJoinReady != null) {
                    this.playerJoinReady = null;
                    playerJoinReady.run();
                }
                // Don't tick if not valid (dead), otherwise we load chunks below
                if (this.player.valid) {
                // Paper end
        """);
        source.replace("after ServerGamePacketListenerImpl/tick()/call warn [1/2]", "before ServerGamePacketListenerImpl/tick()/return [1/2]", """
                        this.disconnect(com.destroystokyo.paper.PaperConfig.flyingKickPlayerMessage, org.bukkit.event.player.PlayerKickEvent.Cause.FLYING_PLAYER); // Paper - use configurable kick message & kick event cause
        """);
        source.replace("after ServerGamePacketListenerImpl/tick()/call warn [2/2]", "before ServerGamePacketListenerImpl/tick()/return [2/2]", """
                            this.disconnect(com.destroystokyo.paper.PaperConfig.flyingKickVehicleMessage, org.bukkit.event.player.PlayerKickEvent.Cause.FLYING_VEHICLE); // Paper - use configurable kick message & kick event cause
        """);
        source.replace("tail ServerGamePacketListenerImpl/tick()/block [9/14]", "after ServerGamePacketListenerImpl/tick()/if [3/9]", """
                }} // Paper - end if (valid)
        """);
        source.replace("ServerGamePacketListenerImpl/tick()/i", """
                // Paper Start - give clients a longer time to respond to pings as per pre 1.12.2 timings
                // This should effectively place the keepalive handling back to "as it was" before 1.12.2
                long currentTime = Util.getMillis();
                long elapsedTime = currentTime - this.keepAliveTime;
        """);
        source.replace("before ServerGamePacketListenerImpl/tick()/greater_than_equal", "head ServerGamePacketListenerImpl/tick()/block [12/14]", """
                if (this.keepAlivePending) {
                    if (!this.processedDisconnect && elapsedTime >= KEEPALIVE_LIMIT) { // check keepalive limit, don't fire if already disconnected
                        ServerGamePacketListenerImpl.LOGGER.warn("{} was kicked due to keepalive timeout!", this.player.getScoreboardName()); // more info
                        this.disconnect(new TranslatableComponent("disconnect.timeout", new Object[0]), org.bukkit.event.player.PlayerKickEvent.Cause.TIMEOUT); // Paper - kick event cause
                    }
                } else {
                    if (elapsedTime >= 15000L) { // 15 seconds
        """);
        source.replace("after ServerGamePacketListenerImpl/tick()/assignment [19/22]", "before ServerGamePacketListenerImpl/tick()/call send", """
                        this.keepAliveTime = currentTime;
                        this.keepAliveChallenge = currentTime;
        """);
        source.insert("after ServerGamePacketListenerImpl/tick()/if [6/9]", """
                // Paper end
        """);
        source.insert("after ServerGamePacketListenerImpl/tick()/spam", """
                if (tabSpamLimiter.get() > 0) tabSpamLimiter.getAndDecrement(); // Paper - split to seperate variable
                if (recipeSpamPackets.get() > 0) recipeSpamPackets.getAndDecrement(); // Paper
        """);
        source.replace("ServerGamePacketListenerImpl/tick()/multiply", """
                if (this.player.getLastActionTime() > 0L && this.server.getPlayerIdleTimeout() > 0 && Util.getMillis() - this.player.getLastActionTime() > (long) (this.server.getPlayerIdleTimeout() * 1000 * 60) && !this.player.wonGame) { // Paper - Prevent AFK kick while watching end credits.
        """);
        source.replace("after ServerGamePacketListenerImpl/tick()/call resetLastActionTime", "tail ServerGamePacketListenerImpl/tick()/block [14/14]", """
                    this.disconnect(new TranslatableComponent("multiplayer.disconnect.idling"), org.bukkit.event.player.PlayerKickEvent.Cause.IDLING); // Paper - kick event cause
        """);
        source.replace("ServerGamePacketListenerImpl/tick()/call stopTiming", "");
        source.replace("after ServerGamePacketListenerImpl/isSingleplayerOwner()", "tail ServerGamePacketListenerImpl/disconnect(Component)", """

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

            public void disconnect(final Component reason) {
                this.disconnect(PaperAdventure.asAdventure(reason), org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN);
            }

            public void disconnect(final Component reason, PlayerKickEvent.Cause cause) {
                this.disconnect(PaperAdventure.asAdventure(reason), cause);
            }

            public void disconnect(net.kyori.adventure.text.Component reason, org.bukkit.event.player.PlayerKickEvent.Cause cause) {
                // Paper end
        """);
        source.replace("ServerGamePacketListenerImpl/disconnect(String)/plus", """
                net.kyori.adventure.text.Component leaveMessage = net.kyori.adventure.text.Component.translatable("multiplayer.player.left", net.kyori.adventure.text.format.NamedTextColor.YELLOW, com.destroystokyo.paper.PaperConfig.useDisplayNameInQuit ? this.player.getBukkitEntity().displayName() : net.kyori.adventure.text.Component.text(this.player.getScoreboardName())); // Paper - Adventure
        """);
        source.replace("ServerGamePacketListenerImpl/disconnect(String)/event", """
                PlayerKickEvent event = new PlayerKickEvent(this.player.getBukkitEntity(), reason, leaveMessage, cause); // Paper - Adventure & kick event reason
        """);
        source.replace("ServerGamePacketListenerImpl/disconnect(String)/call getLeaveMessage", "");
        source.replace("before ServerGamePacketListenerImpl/disconnect(String)/call getReason", "after ServerGamePacketListenerImpl/disconnect(String)/int_literal", """
                final Component ichatbasecomponent = PaperAdventure.asVanilla(event.reason()); // Paper - Adventure
        """);
        source.insert("before ServerGamePacketListenerImpl/disconnect(String)/future", """
                this.player.quitReason = org.bukkit.event.player.PlayerQuitEvent.QuitReason.KICKED; // Paper
        """);
        source.replace("after ServerGamePacketListenerImpl/disconnect(String)/call send", "after ServerGamePacketListenerImpl/disconnect(String)/call onDisconnect", """
                this.onDisconnect(ichatbasecomponent, event.leaveMessage()); // CraftBukkit - fire quit instantly // Paper - use kick event leave message
        """);
        source.replace("before ServerGamePacketListenerImpl/disconnect(String)/member_reference", "tail ServerGamePacketListenerImpl/disconnect(String)", """
                minecraftserver.scheduleOnMain(networkmanager::handleDisconnection); // Paper
        """);
        source.replace("ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/call disconnect", """
                    this.disconnect(new TranslatableComponent("multiplayer.disconnect.invalid_vehicle_movement"), org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_VEHICLE_MOVEMENT); // Paper - kick event cause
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
                        if (player.level.paperConfig.preventMovingIntoUnloadedChunks && (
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
        source.replace("after ServerGamePacketListenerImpl/handleAcceptTeleportPacket(ServerboundAcceptTeleportationPacket)/equal_to", "after ServerGamePacketListenerImpl/handleAcceptTeleportPacket(ServerboundAcceptTeleportationPacket)/call getYRot", """
                    this.player.moveTo(this.awaitingPositionFromClient.x, this.awaitingPositionFromClient.y, this.awaitingPositionFromClient.z, this.player.getYRot(), this.player.getXRot()); // Paper - use proper setPositionRotation for teleportation
        """);
        source.replace("after ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/packet", "after ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/call getLevel", """
                // PlayerConnectionUtils.ensureMainThread(packetplayintabcomplete, this, this.player.getWorldServer()); // Paper - run this async
        """);
        source.replace("before ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/call isOp", "after ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/new_array", """
                if (this.chatSpamTickCount.addAndGet(com.destroystokyo.paper.PaperConfig.tabSpamIncrement) > com.destroystokyo.paper.PaperConfig.tabSpamLimit && !this.server.getPlayerList().isOp(this.player.getGameProfile())) { // Paper start - split and make configurable
                    server.scheduleOnMain(() -> this.disconnect(new TranslatableComponent("disconnect.spam", new Object[0]), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM)); // Paper - kick event cause
        """);
        source.insert("after ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/if [1/3]", """
                // Paper start
                String str = packet.getCommand(); int index = -1;
                if (str.length() > 64 && ((index = str.indexOf(' ')) == -1 || index >= 64)) {
                    server.scheduleOnMain(() -> this.disconnect(new TranslatableComponent("disconnect.spam", new Object[0]), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM)); // Paper - kick event cause
                    return;
                }
                // Paper end
        """);
        source.insert("before ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/stringreader", """
                // Paper start - Don't suggest if tab-complete is disabled
                if (org.spigotmc.SpigotConfig.tabComplete < 0) {
                    return;
                }
                // Paper end
        """);
        source.replace("ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/call parse", """
                // Paper start - async tab completion
                com.destroystokyo.paper.event.server.AsyncTabCompleteEvent event;
                String buffer = packet.getCommand();
                event = new com.destroystokyo.paper.event.server.AsyncTabCompleteEvent(this.getCraftPlayer(),
                        buffer, true, null);
                event.callEvent();
                java.util.List<com.destroystokyo.paper.event.server.AsyncTabCompleteEvent.Completion> completions = event.isCancelled() ? com.google.common.collect.ImmutableList.of() : event.completions();
                // If the event isn't handled, we can assume that we have no completions, and so we'll ask the server
                if (!event.isHandled()) {
                    if (!event.isCancelled()) {
        """);
        source.replace("before ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/suggestions", "tail ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)", """
                        this.server.scheduleOnMain(() -> { // Paper - This needs to be on main
                            ParseResults<CommandSourceStack> parseresults = this.server.getCommands().getDispatcher().parse(stringreader, this.player.createCommandSourceStack());

                            this.server.getCommands().getDispatcher().getCompletionSuggestions(parseresults).thenAccept((suggestions) -> {
                                // Paper start
                                com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent suggestEvent = new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent(this.getCraftPlayer(), suggestions, buffer);
                                suggestEvent.setCancelled(suggestions.isEmpty());
                                if (!suggestEvent.callEvent()) return;
                                this.connection.send(new ClientboundCommandSuggestionsPacket(packet.getId(), (com.mojang.brigadier.suggestion.Suggestions) suggestEvent.getSuggestions())); // CraftBukkit - decompile error // Paper
                                // Paper end
                            });
                        });
                    }
                } else if (!completions.isEmpty()) {
                    com.mojang.brigadier.suggestion.SuggestionsBuilder builder0 = new com.mojang.brigadier.suggestion.SuggestionsBuilder(packet.getCommand(), stringreader.getTotalLength());

                    final com.mojang.brigadier.suggestion.SuggestionsBuilder builder = builder0.createOffset(builder0.getInput().lastIndexOf(' ') + 1);
                    completions.forEach(completion -> {
                        final Integer intSuggestion = com.google.common.primitives.Ints.tryParse(completion.suggestion());
                        if (intSuggestion != null) {
                            builder.suggest(intSuggestion, PaperAdventure.asVanilla(completion.tooltip()));
                        } else {
                            builder.suggest(completion.suggestion(), PaperAdventure.asVanilla(completion.tooltip()));
                        }
                    });
                    com.mojang.brigadier.suggestion.Suggestions suggestions = builder.buildFuture().join();
                    com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent suggestEvent = new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent(this.getCraftPlayer(), suggestions, buffer);
                    suggestEvent.setCancelled(suggestions.isEmpty());
                    if (!suggestEvent.callEvent()) return;
                    this.connection.send(new ClientboundCommandSuggestionsPacket(packet.getId(), suggestEvent.getSuggestions()));
                }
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
                    int maxBookPageSize = com.destroystokyo.paper.PaperConfig.maxBookPageSize;
                    double multiplier = Math.max(0.3D, Math.min(1D, com.destroystokyo.paper.PaperConfig.maxBookTotalSizeMultiplier));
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
        source.replace("before ServerGamePacketListenerImpl/updateBookPages(List<TextFilter.FilteredText>, UnaryOperator<String>, ItemStack, int, ItemStack)/call handleEditBookEvent", "tail ServerGamePacketListenerImpl/updateBookPages(List<TextFilter.FilteredText>, UnaryOperator<String>, ItemStack, int, ItemStack)", """
                this.player.getInventory().setItem(slot, CraftEventFactory.handleEditBookEvent(player, slot, handItem, itemstack)); // CraftBukkit // Paper - Don't ignore result (see other callsite for handleEditBookEvent)
        """);
        source.replace("ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/call disconnect", """
                    this.disconnect(new TranslatableComponent("multiplayer.disconnect.invalid_player_movement"), org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PLAYER_MOVEMENT); // Paper - kick event cause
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
                                    if (player.level.paperConfig.preventMovingIntoUnloadedChunks && (this.player.getX() != toX || this.player.getZ() != toZ) && !worldserver.areChunksLoadedForMove(this.player.getBoundingBox().expandTowards(new Vec3(toX, toY, toZ).subtract(this.player.position())))) {
                                        this.internalTeleport(this.player.getX(), this.player.getY(), this.player.getZ(), this.player.getYRot(), this.player.getXRot(), Collections.emptySet(), true);
                                        return;
                                    }
                                    // Paper end
        """);
        source.replace("ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/axisalignedbb", """
                                    AABB axisalignedbb = this.player.getBoundingBox(); // Paper - diff on change, should be old AABB
        """);
        source.replace("before ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/minus [8/17]", "before ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/flag", """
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
                                            this.internalTeleport(from.getX(), from.getY(), from.getZ(), from.getYaw(), from.getPitch(), Collections.emptySet(), false);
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
        source.insert("head ServerGamePacketListenerImpl/internalTeleport(double, double, double, float, float, Set<ClientboundPlayerPositionPacket.RelativeArgument>, boolean)", """
                // Paper start
                if (player.isRemoved()) {
                    LOGGER.info("Attempt to teleport removed player {} restricted", player.getScoreboardName());
                    if (server.isDebugging()) io.papermc.paper.util.TraceUtil.dumpTraceForThread("Attempt to teleport removed player");
                    return;
                }
                // Paper end
        """);
        source.replace("before ServerGamePacketListenerImpl/internalTeleport(double, double, double, float, float, Set<ClientboundPlayerPositionPacket.RelativeArgument>, boolean)/call absMoveTo", "before ServerGamePacketListenerImpl/internalTeleport(double, double, double, float, float, Set<ClientboundPlayerPositionPacket.RelativeArgument>, boolean)/minus", """
                this.player.moveTo(d0, d1, d2, f, f1); // Paper - use proper setPositionRotation for teleportation
        """);
        source.replace("after ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/plus", "after ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/call disconnect", """
                                    this.disconnect("You dropped your items too quickly (Hacking?)", org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // Paper - kick event cause
        """);
        source.insert("before ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/call getDirection", """
                        // Paper start - Don't allow digging in unloaded chunks
                        if (this.player.level.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4) == null) {
                            return;
                        }
        """);
        source.insert("after ServerGamePacketListenerImpl/handlePlayerAction(ServerboundPlayerActionPacket)/call getDirection", """
                        // Paper end - Don't allow digging in unloaded chunks
        """);
        source.insert("after ServerGamePacketListenerImpl/lastLimitedPacket", """
            private static final int THRESHOLD = com.destroystokyo.paper.PaperConfig.packetInSpamThreshold; // Paper - Configurable threshold
        """);
        source.replace("head ServerGamePacketListenerImpl/checkLimit(long)", "after ServerGamePacketListenerImpl/checkLimit(long)/less_than", """
                if (this.lastLimitedPacket != -1 && timestamp - this.lastLimitedPacket < THRESHOLD && this.limitedPackets++ >= 8) { // Paper - Use threshold, raise packet limit to 8
        """);
        source.replace("ServerGamePacketListenerImpl/checkLimit(long)/equal_to", """
                if (this.lastLimitedPacket == -1 || timestamp - this.lastLimitedPacket >= THRESHOLD) { // Paper
        """);
        source.replace("after ServerGamePacketListenerImpl/checkLimit(long)", "before ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)", """
            // Spigot end

            // Paper start
            private static final int SURVIVAL_PLACE_DISTANCE_SQUARED = 6 * 6;
            private static final int CREATIVE_PLACE_DISTANCE_SQUARED = 7 * 7;
            private boolean isOutsideOfReach(double x, double y, double z) {
                Location eyeLoc = this.getCraftPlayer().getEyeLocation();
                double reachDistance = org.bukkit.util.NumberConversions.square(eyeLoc.getX() - x) + org.bukkit.util.NumberConversions.square(eyeLoc.getY() - y) + org.bukkit.util.NumberConversions.square(eyeLoc.getZ() - z);
                return reachDistance > (this.getCraftPlayer().getGameMode() == org.bukkit.GameMode.CREATIVE ? CREATIVE_PLACE_DISTANCE_SQUARED : SURVIVAL_PLACE_DISTANCE_SQUARED);
            }
            // Paper end

        """);
        source.insert("before ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/not_equal_to", """
                // Paper start - improve distance check
                final Vec3 clickedLocation = movingobjectpositionblock.getLocation();
                if (isOutsideOfReach(blockposition.getX() + 0.5D, blockposition.getY() + 0.5D, blockposition.getZ() + 0.5D)
                    || !Double.isFinite(clickedLocation.x) || !Double.isFinite(clickedLocation.y) || !Double.isFinite(clickedLocation.z)
                    || isOutsideOfReach(clickedLocation.x, clickedLocation.y, clickedLocation.z)) {
                    return;
                }
                // Paper end

        """);
        source.replace("ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/plus", """
                            if (this.awaitingPositionFromClient == null && this.player.distanceToSqr((double) blockposition.getX() + 0.5D, (double) blockposition.getY() + 0.5D, (double) blockposition.getZ() + 0.5D) < 64.0D && (worldserver.mayInteract(this.player, blockposition)  || (worldserver.paperConfig.allowUsingSignsInsideSpawnProtection && worldserver.getBlockState(blockposition).getBlock() instanceof net.minecraft.world.level.block.SignBlock))) { // Paper - sign check
        """);
        source.replace("before ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/call shouldSwing", "before ServerGamePacketListenerImpl/handleUseItemOn(ServerboundUseItemOnPacket)/call swing", """
                        } else if (enuminteractionresult.shouldSwing() && !this.player.gameMode.interactResult) {
        """);
        source.insert("before ServerGamePacketListenerImpl/handleUseItem(ServerboundUseItemPacket)/call useItem", """
                    // Paper start
                    itemstack = this.player.getItemInHand(enumhand);
                    if (itemstack.isEmpty()) return;
                    // Paper end
        """);
        source.replace("after ServerGamePacketListenerImpl/handleResourcePackResponse(ServerboundResourcePackPacket)/equal_to", "after ServerGamePacketListenerImpl/handleResourcePackResponse(ServerboundResourcePackPacket)/call disconnect", """
                    ServerGamePacketListenerImpl.LOGGER.info("Disconnecting {} due to resource pack rejection", this.player.getGameProfile().getName()); // Paper - Don't print component in resource pack rejection message
                    this.disconnect(new TranslatableComponent("multiplayer.requiredTexturePrompt.disconnect"), org.bukkit.event.player.PlayerKickEvent.Cause.RESOURCE_PACK_REJECTION); // Paper - add cause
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
                    this.server.getPlayerList().broadcastMessage(PaperAdventure.asVanilla(quitMessage), ChatType.SYSTEM, Util.NIL_UUID);
                    // Paper end
        """);
        source.insert("before ServerGamePacketListenerImpl/handleSetCarriedItem(ServerboundSetCarriedItemPacket)/event", """
                    if (packet.getSlot() == this.player.getInventory().selected) { return; } // Paper - don't fire itemheldevent when there wasn't a slot change
        """);
        source.replace("after ServerGamePacketListenerImpl/handleSetCarriedItem(ServerboundSetCarriedItemPacket)/call warn", "after ServerGamePacketListenerImpl/handleSetCarriedItem(ServerboundSetCarriedItemPacket)/call disconnect", """
                    this.disconnect("Invalid hotbar selection (Hacking?)", org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // CraftBukkit // Paper - kick event cause
        """);
        source.replace("after ServerGamePacketListenerImpl/handleChat(ServerboundChatPacket)/call charAt", "after ServerGamePacketListenerImpl/handleChat(ServerboundChatPacket)/call disconnect", """
                        this.server.scheduleOnMain(() -> { // Paper - push to main for event firing
                        this.disconnect(new TranslatableComponent("multiplayer.disconnect.illegal_characters"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_CHARACTERS); // Paper - add cause
                        }); // Paper - push to main for event firing
        """);
        source.replace("head ServerGamePacketListenerImpl/handleChat(TextFilter.FilteredText)/anonymous/evaluate()/block", "before ServerGamePacketListenerImpl/handleChat(TextFilter.FilteredText)/anonymous/evaluate()/return", """
                                    ServerGamePacketListenerImpl.this.disconnect(new TranslatableComponent("disconnect.spam"), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM); // Paper - kick event cause
        """);
        source.replace("ServerGamePacketListenerImpl/handleChat(TextFilter.FilteredText)/call disconnect", """
                            this.disconnect(new TranslatableComponent("disconnect.spam"), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM); // Paper - kick event cause
        """);
        source.insert("after ServerGamePacketListenerImpl/chat(String, boolean)/conditional_and", """
                    // Paper Start
                    if (!org.spigotmc.AsyncCatcher.shuttingDown && !org.bukkit.Bukkit.isPrimaryThread()) {
                        final String fCommandLine = s;
                        LOGGER.error("Command Dispatched Async: " + fCommandLine);
                        LOGGER.error("Please notify author of plugin causing this execution to fix this bug! see: http://bit.ly/1oSiM6C", new Throwable());
                        Waitable wait = new Waitable() {
                            @Override
                            protected Object evaluate() {
                                chat(fCommandLine, false);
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
        """);
        source.replace("tail ServerGamePacketListenerImpl/chat(String, boolean)/block [4/17]", "before ServerGamePacketListenerImpl/chat(String, boolean)/player", """
                // Paper start
                } else if (true) {
                    final ChatProcessor cp = new ChatProcessor(this.server, this.player, s, async);
                    cp.process();
                    // Paper end
                } else if (false) { // Paper
        """);
        source.replace("head ServerGamePacketListenerImpl/handleCommand(String)", "after ServerGamePacketListenerImpl/handleCommand(String)/call startTiming", """
                MinecraftTimings.playerCommandTimer.startTiming(); // Paper
        """);
        source.replace("after ServerGamePacketListenerImpl/handleCommand(String)/call isCancelled", "before ServerGamePacketListenerImpl/handleCommand(String)/return [1/3]", """
                    MinecraftTimings.playerCommandTimer.stopTiming(); // Paper
        """);
        source.replace("after ServerGamePacketListenerImpl/handleCommand(String)/catch", "tail ServerGamePacketListenerImpl/handleCommand(String)/block [6/6]", """
                    MinecraftTimings.playerCommandTimer.stopTiming(); // Paper
        """);
        source.replace("ServerGamePacketListenerImpl/handleAnimate(ServerboundSwingPacket)/null_literal", """
                if (movingobjectposition == null || movingobjectposition.getType() != HitResult.Type.BLOCK || this.player.gameMode.getGameModeForPlayer() == GameType.ADVENTURE) { // Paper - call PlayerInteractEvent when left-clicking on a block in adventure mode
        """);
        source.replace("ServerGamePacketListenerImpl/handleAnimate(ServerboundSwingPacket)/event", """
                io.papermc.paper.event.player.PlayerArmSwingEvent event = new io.papermc.paper.event.player.PlayerArmSwingEvent(this.getCraftPlayer(), packet.getHand() == InteractionHand.MAIN_HAND ? org.bukkit.inventory.EquipmentSlot.HAND : org.bukkit.inventory.EquipmentSlot.OFF_HAND); // Paper
        """);
        source.insert("before ServerGamePacketListenerImpl/handlePlayerCommand(ServerboundPlayerCommandPacket)/break [3/11]", """

                        // Paper start - Hang on!
                        if (this.player.level.paperConfig.parrotsHangOnBetter) {
                            this.player.removeEntitiesOnShoulder();
                        }
                        // Paper end

        """);
        source.replace("ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/string_literal", """
                    this.disconnect( "Cannot interact with self!", org.bukkit.event.player.PlayerKickEvent.Cause.SELF_INTERACTION ); // Paper - add cause
        """);
        source.replace("ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/anonymous/performInteraction(InteractionHand, ServerGamePacketListenerImpl.EntityInteraction, PlayerInteractEntityEvent)/call getId", """
                                    // Paper start - update entity for all players
                                    ClientboundSetEntityDataPacket packet1 = new ClientboundSetEntityDataPacket(entity.getId(), entity.getEntityData(), true);
                                    if (entity.tracker != null) {
                                        entity.tracker.broadcast(packet1);
                                    } else {
                                        ServerGamePacketListenerImpl.this.send(packet1);
                                    }
                                    // Paper end
        """);
        source.insert("before ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/anonymous/performInteraction(InteractionHand, ServerGamePacketListenerImpl.EntityInteraction, PlayerInteractEntityEvent)/return", """
                                    ServerGamePacketListenerImpl.this.player.containerMenu.sendAllDataToRemote(); // Paper - Refresh player inventory
        """);
        source.replace("before ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/anonymous/onAttack()/call disconnect", "before ServerGamePacketListenerImpl/handleInteract(ServerboundInteractPacket)/anonymous/onAttack()/call warn", """
                                    ServerGamePacketListenerImpl.this.disconnect(new TranslatableComponent("multiplayer.disconnect.invalid_entity_attacked"),  org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_ENTITY_ATTACKED); // Paper - add cause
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
        source.replace("after ServerGamePacketListenerImpl/handleClientCommand(ServerboundClientCommandPacket)/assignment [1/3]", "before ServerGamePacketListenerImpl/handleClientCommand(ServerboundClientCommandPacket)/call trigger", """
                            this.player = this.server.getPlayerList().respawn(this.player, this.server.getLevel(this.player.getRespawnDimension()), true, null, true, org.bukkit.event.player.PlayerRespawnEvent.RespawnFlag.END_PORTAL); // Paper - add isEndCreditsRespawn argument
        """);
        source.replace("after ServerGamePacketListenerImpl/handleClientCommand(ServerboundClientCommandPacket)/call isHardcore", "after ServerGamePacketListenerImpl/handleClientCommand(ServerboundClientCommandPacket)/call set", """
                                this.player.setGameMode(GameType.SPECTATOR, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.HARDCORE_DEATH, null); // Paper
                                ((GameRules.BooleanValue) this.player.getLevel().getGameRules().getRule(GameRules.RULE_SPECTATORSGENERATECHUNKS)).set(false, this.player.getLevel()); // Paper
        """);
        source.replace("head ServerGamePacketListenerImpl/handleContainerClose(ServerboundContainerClosePacket)/block", "after ServerGamePacketListenerImpl/handleContainerClose(ServerboundContainerClosePacket)/call getLevel", """
                // Paper start
                handleContainerClose(packet, InventoryCloseEvent.Reason.PLAYER);
            }
            public void handleContainerClose(ServerboundContainerClosePacket packetplayinclosewindow, InventoryCloseEvent.Reason reason) {
                // Paper end
                PacketUtils.ensureRunningOnSameThread(packetplayinclosewindow, this, this.player.getLevel());
        """);
        source.replace("after ServerGamePacketListenerImpl/handleContainerClose(ServerboundContainerClosePacket)/if", "after ServerGamePacketListenerImpl/handleContainerClose(ServerboundContainerClosePacket)/call handleInventoryCloseEvent", """
                CraftEventFactory.handleInventoryCloseEvent(this.player, reason); // CraftBukkit // Paper
        """);
        source.insert("after ServerGamePacketListenerImpl/handlePlaceRecipe(ServerboundPlaceRecipePacket)/packet", """
                // Paper start
                if (!org.bukkit.Bukkit.isPrimaryThread()) {
                    if (recipeSpamPackets.addAndGet(com.destroystokyo.paper.PaperConfig.autoRecipeIncrement) > com.destroystokyo.paper.PaperConfig.autoRecipeLimit) {
                        server.scheduleOnMain(() -> this.disconnect(new TranslatableComponent("disconnect.spam", new Object[0]), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM)); // Paper - kick event cause
                        return;
                    }
                }
                // Paper end
        """);
        source.replace("after ServerGamePacketListenerImpl/handlePlaceRecipe(ServerboundPlaceRecipePacket)/equal_to", "after ServerGamePacketListenerImpl/handlePlaceRecipe(ServerboundPlaceRecipePacket)/call ifPresent", """
                    // Paper start - fire event for clicking recipes in the recipe book
                    com.destroystokyo.paper.event.player.PlayerRecipeBookClickEvent event = new com.destroystokyo.paper.event.player.PlayerRecipeBookClickEvent(
                        player.getBukkitEntity(), org.bukkit.craftbukkit.util.CraftNamespacedKey.fromMinecraft(packet.getRecipe()), packet.isShiftDown());
                    if (event.callEvent() && this.player.containerMenu instanceof RecipeBookMenu<?> recipeBookMenu) { // check if inventory changed during event handling
                        this.server.getRecipeManager().byKey(org.bukkit.craftbukkit.util.CraftNamespacedKey.toMinecraft(event.getRecipe())).ifPresent((irecipe) -> {
                            recipeBookMenu.handlePlacement(event.isMakeAll(), irecipe, this.player);
                        });
                    } // Paper end
        """);
        source.replace("ServerGamePacketListenerImpl/handleSetCreativeModeSlot(ServerboundSetCreativeModeSlotPacket)/tileentity", """
                        // Paper start
                        BlockEntity tileentity = null;
                        if (this.player.distanceToSqr(blockposition.getX(), blockposition.getY(), blockposition.getZ()) < 32 * 32 && this.player.getLevel().isLoadedAndInBounds(blockposition)) {
                            tileentity = this.player.level.getBlockEntity(blockposition);
                        }
                        // Paper end
        """);
        source.insert("after ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<TextFilter.FilteredText>)/call warn", """
                        if (this.player.distanceToSqr(blockposition.getX(), blockposition.getY(), blockposition.getZ()) < 32 * 32) // Paper
        """);
        source.replace("after ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<TextFilter.FilteredText>)/if [4/6]", "before ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<TextFilter.FilteredText>)/player", """

                    // CraftBukkit start // Paper start - Adventure
        """);
        source.replace("after ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<TextFilter.FilteredText>)/z", "after ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<TextFilter.FilteredText>)/lines", """
                    List<net.kyori.adventure.text.Component> lines = new java.util.ArrayList<>();
        """);
        source.replace("after ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<TextFilter.FilteredText>)/call size", "after ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<TextFilter.FilteredText>)/call get", """
                        TextFilter.FilteredText currentLine = signText.get(i);
                        // Paper start - cap line length - modified clients can send longer data than normal
                        if (MAX_SIGN_LINE_LENGTH > 0 && currentLine.getRaw().length() > MAX_SIGN_LINE_LENGTH) {
                            // This handles multibyte characters as 1
                            int offset = currentLine.getRaw().codePoints().limit(MAX_SIGN_LINE_LENGTH).map(Character::charCount).sum();
                            if (offset < currentLine.getRaw().length()) {
                                signText.set(i, currentLine = net.minecraft.server.network.TextFilter.FilteredText.passThrough(currentLine.getRaw().substring(0, offset))); // this will break any filtering, but filtering is NYI as of 1.17
                            }
                        }
                        // Paper end
        """);
        source.replace("ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<TextFilter.FilteredText>)/call getFiltered", """
                            lines.add(net.kyori.adventure.text.Component.text(SharedConstants.filterText(currentLine.getFiltered())));
        """);
        source.replace("ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<TextFilter.FilteredText>)/call getRaw", """
                            lines.add(net.kyori.adventure.text.Component.text(SharedConstants.filterText(currentLine.getRaw())));
        """);
        source.replace("before ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<TextFilter.FilteredText>)/components", "after ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<TextFilter.FilteredText>)/call setMessage", """
                        for (int i = 0; i < 4; i++) {
                            tileentitysign.setMessage(i, PaperAdventure.asVanilla(event.line(i)));
        """);
        source.insert("before ServerGamePacketListenerImpl/updateSignText(ServerboundSignUpdatePacket, List<TextFilter.FilteredText>)/boolean_literal", """
                        // Paper end
        """);
        source.replace("after ServerGamePacketListenerImpl/handleKeepAlive(ServerboundKeepAlivePacket)/packet", "before ServerGamePacketListenerImpl/handleKeepAlive(ServerboundKeepAlivePacket)/equal_to", """
                //PlayerConnectionUtils.ensureMainThread(packetplayinkeepalive, this, this.player.getWorldServer()); // CraftBukkit // Paper - This shouldn't be on the main thread
        """);
        source.replace("ServerGamePacketListenerImpl/handleKeepAlive(ServerboundKeepAlivePacket)/string_literal", """
                    // Paper start - This needs to be handled on the main thread for plugins
                    server.submit(() -> {
                    this.disconnect(new TranslatableComponent("disconnect.timeout"), org.bukkit.event.player.PlayerKickEvent.Cause.TIMEOUT); // Paper - kick event cause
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
                                this.clientBrandName = new FriendlyByteBuf(io.netty.buffer.Unpooled.copiedBuffer(data)).readUtf(256);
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
                    //this.minecraftServer.a(packetplayindifficultychange.b(), false); // Paper - don't allow clients to change this
        """);
    }
}
