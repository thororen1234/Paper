package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerCommonPacketListenerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ServerCommonPacketListenerImpl/kickPlayer(Component)", "tail ServerCommonPacketListenerImpl/kickPlayer(Component)", """
            public void kickPlayer(Component reason, org.bukkit.event.player.PlayerKickEvent.Cause cause) { // Paper - kick event causes
                this.disconnect(reason, cause); // Paper - kick event causes
        """);
        source.replace("after ServerCommonPacketListenerImpl/server", "after ServerCommonPacketListenerImpl/connection", """
            public final Connection connection; // Paper
        """);
        source.replace("after ServerCommonPacketListenerImpl/transferred", "after ServerCommonPacketListenerImpl/keepAliveTime", """
            private long keepAliveTime = Util.getMillis(); // Paper
        """);
        source.insert("after ServerCommonPacketListenerImpl/suspendFlushingOnServerThread", """
            public final java.util.Map<java.util.UUID, net.kyori.adventure.resource.ResourcePackCallback> packCallbacks = new java.util.concurrent.ConcurrentHashMap<>(); // Paper - adventure resource pack callbacks
            private static final long KEEPALIVE_LIMIT = Long.getLong("paper.playerconnection.keepalive", 30) * 1000; // Paper - provide property to set keepalive limit
            protected static final ResourceLocation MINECRAFT_BRAND = ResourceLocation.withDefaultNamespace("brand"); // Paper - Brand support
        """);
        source.insert("before ServerCommonPacketListenerImpl/onDisconnect(DisconnectionDetails)/if", """
                // Paper start - Fix kick event leave message not being sent
                this.onDisconnect(info, null);
            }
            public void onDisconnect(DisconnectionDetails info, @Nullable net.kyori.adventure.text.Component quitMessage) {
                // Paper end - Fix kick event leave message not being sent
        """);
        source.replace("after ServerCommonPacketListenerImpl/handleKeepAlive(ServerboundKeepAlivePacket)/packet", "before ServerCommonPacketListenerImpl/handleKeepAlive(ServerboundKeepAlivePacket)/equal_to", """
                //PacketUtils.ensureRunningOnSameThread(packet, this, this.player.serverLevel()); // CraftBukkit // Paper - handle ServerboundKeepAlivePacket async
        """);
        source.replace("ServerCommonPacketListenerImpl/handleKeepAlive(ServerboundKeepAlivePacket)/call disconnect", """
                    this.disconnectAsync(ServerCommonPacketListenerImpl.TIMEOUT_DISCONNECTION_MESSAGE, PlayerKickEvent.Cause.TIMEOUT); // Paper - add proper async disconnect
        """);
        source.insert("after ServerCommonPacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/packet", """
                // Paper start - Brand support
                if (packet.payload() instanceof net.minecraft.network.protocol.common.custom.BrandPayload brandPayload) {
                    this.player.clientBrandName = brandPayload.brand();
                }
                // Paper end - Brand support
        """);
        source.replace("after ServerCommonPacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/call error [1/3]", "tail ServerCommonPacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/block [6/13]", """
                        this.disconnect(Component.literal("Invalid payload REGISTER!"), PlayerKickEvent.Cause.INVALID_PAYLOAD); // Paper - kick event cause
        """);
        source.replace("after ServerCommonPacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/call error [2/3]", "tail ServerCommonPacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/block [10/13]", """
                        this.disconnect(Component.literal("Invalid payload UNREGISTER!"), PlayerKickEvent.Cause.INVALID_PAYLOAD); // Paper - kick event cause
        """);
        source.insert("after ServerCommonPacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/call readBytes", """
                        // Paper start - Brand support; Retain this incase upstream decides to 'break' the new mechanism in favour of backwards compat...
                        if (identifier.equals(MINECRAFT_BRAND)) {
                            try {
                                this.player.clientBrandName = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.copiedBuffer(data)).readUtf(256);
                            } catch (StringIndexOutOfBoundsException ex) {
                                this.player.clientBrandName = "illegal";
                            }
                        }
                        // Paper end - Brand support
        """);
        source.replace("after ServerCommonPacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/call error [3/3]", "tail ServerCommonPacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/block [13/13]", """
                        this.disconnect(Component.literal("Invalid custom payload!"), PlayerKickEvent.Cause.INVALID_PAYLOAD); // Paper - kick event cause
        """);
        source.replace("head ServerCommonPacketListenerImpl/isDisconnected()", "tail ServerCommonPacketListenerImpl/isDisconnected()", """
                return (!this.player.joining && !this.connection.isConnected()) || this.processedDisconnect; // Paper - Fix duplication bugs
        """);
        source.replace("after ServerCommonPacketListenerImpl/handleResourcePackResponse(ServerboundResourcePackPacket)/call info", "after ServerCommonPacketListenerImpl/handleResourcePackResponse(ServerboundResourcePackPacket)/call disconnect", """
                    this.disconnect((Component) Component.translatable("multiplayer.requiredTexturePrompt.disconnect"), PlayerKickEvent.Cause.RESOURCE_PACK_REJECTION); // Paper - kick event cause
        """);
        source.replace("after ServerCommonPacketListenerImpl/handleResourcePackResponse(ServerboundResourcePackPacket)/if", "after ServerCommonPacketListenerImpl/handleResourcePackResponse(ServerboundResourcePackPacket)/call values", """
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
                PlayerResourcePackStatusEvent.Status packStatus = PlayerResourcePackStatusEvent.Status.values()[packet.action().ordinal()];
                player.getBukkitEntity().resourcePackStatus = packStatus;
                this.cserver.getPluginManager().callEvent(new PlayerResourcePackStatusEvent(this.getCraftPlayer(), packet.id(), packStatus)); // CraftBukkit
                // Paper end - store last pack status
        """);
        source.replace("before ServerCommonPacketListenerImpl/handleCookieResponse(ServerboundCookieResponsePacket)/call disconnect", "tail ServerCommonPacketListenerImpl/handleCookieResponse(ServerboundCookieResponsePacket)", """
                this.disconnect(ServerCommonPacketListenerImpl.DISCONNECT_UNEXPECTED_QUERY, PlayerKickEvent.Cause.INVALID_COOKIE); // Paper - kick event cause
        """);
        source.replace("ServerCommonPacketListenerImpl/keepConnectionAlive()/i", """
                // Paper start - give clients a longer time to respond to pings as per pre 1.12.2 timings
                // This should effectively place the keepalive handling back to "as it was" before 1.12.2
                long currentTime = Util.getMillis();
                long elapsedTime = currentTime - this.keepAliveTime;
        """);
        source.replace("before ServerCommonPacketListenerImpl/keepConnectionAlive()/minus", "before ServerCommonPacketListenerImpl/keepConnectionAlive()/boolean_literal", """
                if (!this.isSingleplayerOwner() && elapsedTime >= 15000L) { // Paper - use vanilla's 15000L between keep alive packets
                    if (this.keepAlivePending && !this.processedDisconnect && elapsedTime >= KEEPALIVE_LIMIT) { // Paper - check keepalive limit, don't fire if already disconnected
                        this.disconnect(ServerCommonPacketListenerImpl.TIMEOUT_DISCONNECTION_MESSAGE, PlayerKickEvent.Cause.TIMEOUT); // Paper - kick event cause
                    } else if (this.checkIfClosed(currentTime)) { // Paper
        """);
        source.replace("after ServerCommonPacketListenerImpl/keepConnectionAlive()/boolean_literal", "before ServerCommonPacketListenerImpl/keepConnectionAlive()/call send", """
                        this.keepAliveTime = currentTime;
                        this.keepAliveChallenge = currentTime;
        """);
        source.insert("after ServerCommonPacketListenerImpl/keepConnectionAlive()/if [1/2]", """
                // Paper end - give clients a longer time to respond to pings as per pre 1.12.2 timings
        """);
        source.replace("after ServerCommonPacketListenerImpl/checkIfClosed(long)/minus", "after ServerCommonPacketListenerImpl/checkIfClosed(long)/call disconnect", """
                        this.disconnect(ServerCommonPacketListenerImpl.TIMEOUT_DISCONNECTION_MESSAGE, PlayerKickEvent.Cause.TIMEOUT); // Paper - kick event cause
        """);
        source.insert("before ServerCommonPacketListenerImpl/disconnect(Component)", """
            // Paper start - adventure
            public void disconnect(final net.kyori.adventure.text.Component reason) {
                this.disconnect(reason, PlayerKickEvent.Cause.UNKNOWN);
            }
            public void disconnect(final net.kyori.adventure.text.Component reason, PlayerKickEvent.Cause cause) {
                this.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(reason), cause);
                // Paper end - kick event causes
            }
            // Paper end - adventure

            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - kick event causes
        """);
        source.replace("head ServerCommonPacketListenerImpl/disconnect(Component)", "tail ServerCommonPacketListenerImpl/disconnect(Component)", """
                // Paper start - kick event causes
                this.disconnect(reason, PlayerKickEvent.Cause.UNKNOWN);
            }
            public void disconnect(final Component reason, PlayerKickEvent.Cause cause) {
                this.disconnect(new DisconnectionDetails(reason), cause);
                // Paper end - kick event causes
        """);
        source.replace("before ServerCommonPacketListenerImpl/disconnect(DisconnectionDetails)", "head ServerCommonPacketListenerImpl/disconnect(DisconnectionDetails)", """
            public void disconnect(DisconnectionDetails disconnectionInfo, PlayerKickEvent.Cause cause) { // Paper - kick event cause
        """);
        source.replace("head ServerCommonPacketListenerImpl/disconnect(DisconnectionDetails)/anonymous/evaluate()/block", "before ServerCommonPacketListenerImpl/disconnect(DisconnectionDetails)/anonymous/evaluate()/return", """
                            ServerCommonPacketListenerImpl.this.disconnect(disconnectionInfo, cause); // Paper - kick event causes
        """);
        source.replace("ServerCommonPacketListenerImpl/disconnect(DisconnectionDetails)/plus", """
                net.kyori.adventure.text.Component leaveMessage = net.kyori.adventure.text.Component.translatable("multiplayer.player.left", net.kyori.adventure.text.format.NamedTextColor.YELLOW, io.papermc.paper.configuration.GlobalConfiguration.get().messages.useDisplayNameInQuitMessage ? this.player.getBukkitEntity().displayName() : net.kyori.adventure.text.Component.text(this.player.getScoreboardName())); // Paper - Adventure
        """);
        source.replace("ServerCommonPacketListenerImpl/disconnect(DisconnectionDetails)/event", """
                PlayerKickEvent event = new PlayerKickEvent(this.player.getBukkitEntity(), io.papermc.paper.adventure.PaperAdventure.asAdventure(disconnectionInfo.reason()), leaveMessage, cause); // Paper - adventure & kick event causes
        """);
        source.replace("ServerCommonPacketListenerImpl/disconnect(DisconnectionDetails)/assignment", "");
        source.replace("before ServerCommonPacketListenerImpl/disconnect(DisconnectionDetails)/int_literal", "tail ServerCommonPacketListenerImpl/disconnect(DisconnectionDetails)", """
                this.disconnect0(new DisconnectionDetails(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.reason()), disconnectionInfo.report(), disconnectionInfo.bugReportLink()), event.leaveMessage()); // Paper - Adventure & use kick event leave message
        """);
        source.replace("before ServerCommonPacketListenerImpl/disconnect0(DisconnectionDetails)", "head ServerCommonPacketListenerImpl/disconnect0(DisconnectionDetails)", """
            private void disconnect0(DisconnectionDetails disconnectiondetails, @Nullable net.kyori.adventure.text.Component leaveMessage) { // Paper - use kick event leave message
        """);
        source.insert("before ServerCommonPacketListenerImpl/disconnect0(DisconnectionDetails)/call send", """
                this.player.quitReason = org.bukkit.event.player.PlayerQuitEvent.QuitReason.KICKED; // Paper - Add API for quit reason
        """);
        source.replace("after ServerCommonPacketListenerImpl/disconnect0(DisconnectionDetails)/call send", "after ServerCommonPacketListenerImpl/disconnect0(DisconnectionDetails)/call onDisconnect", """
                this.onDisconnect(disconnectiondetails, leaveMessage); // CraftBukkit - fire quit instantly // Paper - use kick event leave message
        """);
        source.replace("before ServerCommonPacketListenerImpl/disconnect0(DisconnectionDetails)/member_reference", "tail ServerCommonPacketListenerImpl/disconnect0(DisconnectionDetails)", """
                minecraftserver.scheduleOnMain(networkmanager::handleDisconnection); // Paper
        """);
        source.insert("after ServerCommonPacketListenerImpl/disconnect0(DisconnectionDetails)", """

            // Paper start - add proper async disconnect
            public void disconnectAsync(net.kyori.adventure.text.Component reason, PlayerKickEvent.Cause cause) {
                this.disconnectAsync(io.papermc.paper.adventure.PaperAdventure.asVanilla(reason), cause);
            }

            public void disconnectAsync(Component reason, PlayerKickEvent.Cause cause) {
                this.disconnectAsync(new DisconnectionDetails(reason), cause);
            }

            public void disconnectAsync(DisconnectionDetails disconnectionInfo, PlayerKickEvent.Cause cause) {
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
            }
            // Paper end - add proper async disconnect
        """);
    }
}
