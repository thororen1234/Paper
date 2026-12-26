package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerCommonPacketListenerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ServerCommonPacketListenerImpl", "after ServerCommonPacketListenerImpl/use ServerCommonPacketListener", """
        public abstract class ServerCommonPacketListenerImpl implements ServerCommonPacketListener, org.bukkit.craftbukkit.entity.CraftPlayer.TransferCookieConnection { // CraftBukkit
        """);
        source.replace("ServerCommonPacketListenerImpl/connection", """
            public final Connection connection; // Paper
        """);
        source.replace("ServerCommonPacketListenerImpl/keepAliveTime", """
            private long keepAliveTime = Util.getMillis(); // Paper
        """);
        source.insert("after ServerCommonPacketListenerImpl/suspendFlushingOnServerThread", """
            // CraftBukkit start
            protected final net.minecraft.server.level.ServerPlayer player;
            protected final org.bukkit.craftbukkit.CraftServer cserver;
            public boolean processedDisconnect;
            // CraftBukkit end
            public final java.util.Map<java.util.UUID, net.kyori.adventure.resource.ResourcePackCallback> packCallbacks = new java.util.concurrent.ConcurrentHashMap<>(); // Paper - adventure resource pack callbacks
            private static final long KEEPALIVE_LIMIT = Long.getLong("paper.playerconnection.keepalive", 30) * 1000; // Paper - provide property to set keepalive limit
            protected static final net.minecraft.resources.ResourceLocation MINECRAFT_BRAND = net.minecraft.resources.ResourceLocation.withDefaultNamespace("brand"); // Paper - Brand support
        """);
        source.replace("before ServerCommonPacketListenerImpl/<init>(MinecraftServer, Connection, CommonListenerCookie)", "after ServerCommonPacketListenerImpl/<init>(MinecraftServer, Connection, CommonListenerCookie)/cookie", """
            public ServerCommonPacketListenerImpl(MinecraftServer server, Connection connection, CommonListenerCookie cookie, net.minecraft.server.level.ServerPlayer player) { // CraftBukkit
        """);
        source.insert("tail ServerCommonPacketListenerImpl/<init>(MinecraftServer, Connection, CommonListenerCookie)", """
                // CraftBukkit start - add fields and methods
                this.player = player;
                this.player.transferCookieConnection = this;
                this.cserver = server.server;
        """);
        source.insert("before ServerCommonPacketListenerImpl/close()", """
            public org.bukkit.craftbukkit.entity.CraftPlayer getCraftPlayer() {
                return this.player == null ? null : this.player.getBukkitEntity();
            }

            @Override
            public boolean isTransferred() {
                return this.transferred;
            }

            @Override
            public net.minecraft.network.ConnectionProtocol getProtocol() {
                return this.protocol();
            }

            @Override
            public void sendPacket(Packet<?> packet) {
                this.send(packet);
            }

            @Override
            public void kickPlayer(Component reason, org.bukkit.event.player.PlayerKickEvent.Cause cause) { // Paper - kick event causes
                this.disconnect(reason, cause); // Paper - kick event causes
            }
            // CraftBukkit end

        """);
        source.insert("before ServerCommonPacketListenerImpl/onDisconnect(DisconnectionDetails)/if", """
                // Paper start - Fix kick event leave message not being sent
                this.onDisconnect(details, null);
            }

            public void onDisconnect(DisconnectionDetails info, @Nullable net.kyori.adventure.text.Component quitMessage) {
                // Paper end - Fix kick event leave message not being sent
        """);
        source.replace("ServerCommonPacketListenerImpl/handleKeepAlive(ServerboundKeepAlivePacket)/call disconnect", """
                    this.disconnectAsync(TIMEOUT_DISCONNECTION_MESSAGE, org.bukkit.event.player.PlayerKickEvent.Cause.TIMEOUT); // Paper - add proper async disconnect
        """);
        source.insert("before ServerCommonPacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)", """
            private static final net.minecraft.resources.ResourceLocation CUSTOM_REGISTER = net.minecraft.resources.ResourceLocation.withDefaultNamespace("register"); // CraftBukkit
            private static final net.minecraft.resources.ResourceLocation CUSTOM_UNREGISTER = net.minecraft.resources.ResourceLocation.withDefaultNamespace("unregister"); // CraftBukkit

        """);
        source.insert("tail ServerCommonPacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)", """
                // CraftBukkit start
                // Paper start - Brand support
                if (packet.payload() instanceof net.minecraft.network.protocol.common.custom.BrandPayload(String brand)) {
                    this.player.clientBrandName = brand;
                }
                // Paper end - Brand support
                if (!(packet.payload() instanceof final net.minecraft.network.protocol.common.custom.DiscardedPayload discardedPayload)) {
                    return;
                }
                PacketUtils.ensureRunningOnSameThread(packet, this, this.player.serverLevel());
                net.minecraft.resources.ResourceLocation identifier = packet.payload().type().id();
                io.netty.buffer.ByteBuf payload = discardedPayload.data();

                if (identifier.equals(ServerCommonPacketListenerImpl.CUSTOM_REGISTER)) {
                    try {
                        String channels = payload.toString(com.google.common.base.Charsets.UTF_8);
                        for (String channel : channels.split("\\0")) {
                            this.getCraftPlayer().addChannel(channel);
                        }
                    } catch (Exception ex) {
                        ServerGamePacketListenerImpl.LOGGER.error("Couldn't register custom payload", ex);
                        this.disconnect(Component.literal("Invalid payload REGISTER!"), org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PAYLOAD); // Paper - kick event cause
                    }
                } else if (identifier.equals(ServerCommonPacketListenerImpl.CUSTOM_UNREGISTER)) {
                    try {
                        String channels = payload.toString(com.google.common.base.Charsets.UTF_8);
                        for (String channel : channels.split("\\0")) {
                            this.getCraftPlayer().removeChannel(channel);
                        }
                    } catch (Exception ex) {
                        ServerGamePacketListenerImpl.LOGGER.error("Couldn't unregister custom payload", ex);
                        this.disconnect(Component.literal("Invalid payload UNREGISTER!"), org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PAYLOAD); // Paper - kick event cause
                    }
                } else {
                    try {
                        byte[] data = new byte[payload.readableBytes()];
                        payload.readBytes(data);
                        // Paper start - Brand support; Retain this incase upstream decides to 'break' the new mechanism in favour of backwards compat...
                        if (identifier.equals(MINECRAFT_BRAND)) {
                            try {
                                this.player.clientBrandName = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.copiedBuffer(data)).readUtf(256);
                            } catch (StringIndexOutOfBoundsException ex) {
                                this.player.clientBrandName = "illegal";
                            }
                        }
                        // Paper end - Brand support
                        this.cserver.getMessenger().dispatchIncomingMessage(this.player.getBukkitEntity(), identifier.toString(), data);
                    } catch (Exception ex) {
                        ServerGamePacketListenerImpl.LOGGER.error("Couldn't dispatch custom payload", ex);
                        this.disconnect(Component.literal("Invalid custom payload!"), org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PAYLOAD); // Paper - kick event cause
                    }
                }
            }

            public final boolean isDisconnected() {
                return (!this.player.joining && !this.connection.isConnected()) || this.processedDisconnect; // Paper - Fix duplication bugs
        """);
        source.insert("after ServerCommonPacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)", """
            // CraftBukkit end
        """);
        source.replace("ServerCommonPacketListenerImpl/handleResourcePackResponse(ServerboundResourcePackPacket)/use Component", """
                    this.disconnect(Component.translatable("multiplayer.requiredTexturePrompt.disconnect"), org.bukkit.event.player.PlayerKickEvent.Cause.RESOURCE_PACK_REJECTION); // Paper - kick event cause
        """);
        source.insert("tail ServerCommonPacketListenerImpl/handleResourcePackResponse(ServerboundResourcePackPacket)", """
                // Paper start - adventure pack callbacks
                // call the callbacks before the previously-existing event so the event has final say
                final net.kyori.adventure.resource.ResourcePackCallback callback;
                if (packet.action().isTerminal()) {
                    callback = this.packCallbacks.remove(packet.id());
                } else {
                    callback = this.packCallbacks.get(packet.id());
                }
                if (callback != null) {
                    callback.packEventReceived(packet.id(), net.kyori.adventure.resource.ResourcePackStatus.valueOf(packet.action().name()), this.getCraftPlayer());
                }
                // Paper end
                // Paper start - store last pack status
                org.bukkit.event.player.PlayerResourcePackStatusEvent.Status packStatus = org.bukkit.event.player.PlayerResourcePackStatusEvent.Status.values()[packet.action().ordinal()];
                this.player.getBukkitEntity().resourcePackStatus = packStatus;
                this.cserver.getPluginManager().callEvent(new org.bukkit.event.player.PlayerResourcePackStatusEvent(this.getCraftPlayer(), packet.id(), packStatus)); // CraftBukkit
                // Paper end - store last pack status
        """);
        source.replace("head ServerCommonPacketListenerImpl/handleCookieResponse(ServerboundCookieResponsePacket)/block", "tail ServerCommonPacketListenerImpl/handleCookieResponse(ServerboundCookieResponsePacket)", """
                // CraftBukkit start
                PacketUtils.ensureRunningOnSameThread(packet, this, this.server);
                if (this.player.getBukkitEntity().handleCookieResponse(packet)) {
                    return;
                }
                // CraftBukkit end
                this.disconnect(DISCONNECT_UNEXPECTED_QUERY, org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_COOKIE); // Paper - kick event cause
        """);
        source.replace("before ServerCommonPacketListenerImpl/keepConnectionAlive()/minus", "after ServerCommonPacketListenerImpl/keepConnectionAlive()/call disconnect", """
                // Paper start - give clients a longer time to respond to pings as per pre 1.12.2 timings
                // This should effectively place the keepalive handling back to "as it was" before 1.12.2
                final long elapsedTime = millis - this.keepAliveTime;
                if (!this.isSingleplayerOwner() && elapsedTime >= 15000L) { // use vanilla's 15000L between keep alive packets
                    if (this.keepAlivePending && !this.processedDisconnect && elapsedTime >= KEEPALIVE_LIMIT) { // check keepalive limit, don't fire if already disconnected
                        // Paper end - give clients a longer time to respond to pings as per pre 1.12.2 timings
                        this.disconnect(TIMEOUT_DISCONNECTION_MESSAGE, org.bukkit.event.player.PlayerKickEvent.Cause.TIMEOUT); // Paper - kick event cause
        """);
        source.replace("ServerCommonPacketListenerImpl/checkIfClosed(long)/call disconnect", """
                        this.disconnect(TIMEOUT_DISCONNECTION_MESSAGE, org.bukkit.event.player.PlayerKickEvent.Cause.TIMEOUT); // Paper - kick event cause
        """);
        source.insert("head ServerCommonPacketListenerImpl/send(Packet<?>, PacketSendListener)", """
                // CraftBukkit start
                if (packet == null || this.processedDisconnect) { // Spigot
                    return;
                } else if (packet instanceof net.minecraft.network.protocol.game.ClientboundSetDefaultSpawnPositionPacket defaultSpawnPositionPacket) {
                    this.player.compassTarget = org.bukkit.craftbukkit.util.CraftLocation.toBukkit(defaultSpawnPositionPacket.getPos(), this.getCraftPlayer().getWorld());
                }
                // CraftBukkit end
        """);
        source.insert("before ServerCommonPacketListenerImpl/disconnect(Component)", """
            // Paper start - adventure
            public void disconnect(final net.kyori.adventure.text.Component reason) {
                this.disconnect(reason, org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN);
            }

            public void disconnect(final net.kyori.adventure.text.Component reason, org.bukkit.event.player.PlayerKickEvent.Cause cause) {
                this.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(reason), cause);
            }
            // Paper end - adventure

            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - kick event causes
        """);
        source.replace("head ServerCommonPacketListenerImpl/disconnect(Component)", "tail ServerCommonPacketListenerImpl/disconnect(Component)", """
                // Paper start - kick event causes
                this.disconnect(reason, org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN);
            }

            public void disconnect(final Component reason, org.bukkit.event.player.PlayerKickEvent.Cause cause) {
                this.disconnect(new DisconnectionDetails(reason), cause);
                // Paper end - kick event causes
        """);
        source.replace("before ServerCommonPacketListenerImpl/disconnect(DisconnectionDetails)", "after ServerCommonPacketListenerImpl/disconnect(DisconnectionDetails)/modifiers", """
            public void disconnect(DisconnectionDetails disconnectionDetails, org.bukkit.event.player.PlayerKickEvent.Cause cause) { // Paper - kick event cause
                // CraftBukkit start - fire PlayerKickEvent
                if (this.processedDisconnect) {
                    return;
                }
                if (!this.cserver.isPrimaryThread()) {
                    org.bukkit.craftbukkit.util.Waitable waitable = new org.bukkit.craftbukkit.util.Waitable() {
                        @Override
                        protected Object evaluate() {
                            ServerCommonPacketListenerImpl.this.disconnect(disconnectionDetails, cause); // Paper - kick event causes
                            return null;
                        }
                    };

                    this.server.processQueue.add(waitable);

                    try {
                        waitable.get();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } catch (java.util.concurrent.ExecutionException e) {
                        throw new RuntimeException(e);
                    }
                    return;
                }

                net.kyori.adventure.text.Component leaveMessage = net.kyori.adventure.text.Component.translatable("multiplayer.player.left", net.kyori.adventure.text.format.NamedTextColor.YELLOW, io.papermc.paper.configuration.GlobalConfiguration.get().messages.useDisplayNameInQuitMessage ? this.player.getBukkitEntity().displayName() : net.kyori.adventure.text.Component.text(this.player.getScoreboardName())); // Paper - Adventure

                org.bukkit.event.player.PlayerKickEvent event = new org.bukkit.event.player.PlayerKickEvent(this.player.getBukkitEntity(), io.papermc.paper.adventure.PaperAdventure.asAdventure(disconnectionDetails.reason()), leaveMessage, cause); // Paper - adventure & kick event causes

                if (this.cserver.getServer().isRunning()) {
                    this.cserver.getPluginManager().callEvent(event);
                }

                if (event.isCancelled()) {
                    // Do not kick the player
                    return;
                }
                // Send the possibly modified leave message
                this.disconnect0(new DisconnectionDetails(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.reason()), disconnectionDetails.report(), disconnectionDetails.bugReportLink()), event.leaveMessage()); // Paper - Adventure & use kick event leave message
            }

            private void disconnect0(DisconnectionDetails disconnectionDetails, @Nullable net.kyori.adventure.text.Component leaveMessage) { // Paper - use kick event leave message
                // CraftBukkit end
                this.player.quitReason = org.bukkit.event.player.PlayerQuitEvent.QuitReason.KICKED; // Paper - Add API for quit reason
        """);
        source.insert("before ServerCommonPacketListenerImpl/disconnect(DisconnectionDetails)/call setReadOnly", """
                this.onDisconnect(disconnectionDetails, leaveMessage); // CraftBukkit - fire quit instantly // Paper - use kick event leave message
        """);
        source.replace("before ServerCommonPacketListenerImpl/disconnect(DisconnectionDetails)/access server", "tail ServerCommonPacketListenerImpl/disconnect(DisconnectionDetails)", """
                // CraftBukkit - Don't wait
                this.server.scheduleOnMain(this.connection::handleDisconnection); // Paper
            }

            // Paper start - add proper async disconnect
            public void disconnectAsync(net.kyori.adventure.text.Component reason, org.bukkit.event.player.PlayerKickEvent.Cause cause) {
                this.disconnectAsync(io.papermc.paper.adventure.PaperAdventure.asVanilla(reason), cause);
            }

            public void disconnectAsync(Component reason, org.bukkit.event.player.PlayerKickEvent.Cause cause) {
                this.disconnectAsync(new DisconnectionDetails(reason), cause);
            }

            public void disconnectAsync(DisconnectionDetails disconnectionInfo, org.bukkit.event.player.PlayerKickEvent.Cause cause) {
                if (this.cserver.isPrimaryThread()) {
                    this.disconnect(disconnectionInfo, cause);
                    return;
                }

                this.connection.setReadOnly();
                this.server.scheduleOnMain(() -> {
                    ServerCommonPacketListenerImpl.this.disconnect(disconnectionInfo, cause);
                    if (ServerCommonPacketListenerImpl.this.player.quitReason == null) {
                        // cancelled
                        ServerCommonPacketListenerImpl.this.connection.enableAutoRead();
                    }
                });
        """);
        source.insert("after ServerCommonPacketListenerImpl/disconnect(DisconnectionDetails)", """
            // Paper end - add proper async disconnect
        """);
    }
}
