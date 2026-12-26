package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerCommonPacketListenerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.20.6 {
        source.replace("after ServerCommonPacketListenerImpl/server", "after ServerCommonPacketListenerImpl/connection", """
            public final Connection connection; // Paper
        """);
        source.replace("after ServerCommonPacketListenerImpl/transferred", "after ServerCommonPacketListenerImpl/keepAliveTime", """
            private long keepAliveTime = Util.getMillis(); // Paper
        """);
        source.insert("after ServerCommonPacketListenerImpl/suspendFlushingOnServerThread",
        //?} else {
        /*source.replace("after ServerCommonPacketListenerImpl/server", "after ServerCommonPacketListenerImpl/keepAliveTime", """
            public final Connection connection; // Paper
            private long keepAliveTime = Util.getMillis(); // Paper
        """);
        source.insert("after ServerCommonPacketListenerImpl/boolean_literal",
        *///?}
            """
            public final java.util.Map<java.util.UUID, net.kyori.adventure.resource.ResourcePackCallback> packCallbacks = new java.util.concurrent.ConcurrentHashMap<>(); // Paper - adventure resource pack callbacks
            private static final long KEEPALIVE_LIMIT = Long.getLong("paper.playerconnection.keepalive", 30) * 1000; // Paper - provide property to set keepalive limit
            protected static final ResourceLocation MINECRAFT_BRAND = new ResourceLocation("brand"); // Paper - Brand support
        """);
        source.insert("before ServerCommonPacketListenerImpl/onDisconnect(Component)/if", """
                // Paper start - Fix kick event leave message not being sent
                this.onDisconnect(reason, null);
            }
            public void onDisconnect(Component reason, @Nullable net.kyori.adventure.text.Component quitMessage) {
                // Paper end - Fix kick event leave message not being sent
        """);
        source.replace("after ServerCommonPacketListenerImpl/handleKeepAlive(ServerboundKeepAlivePacket)/packet", "before ServerCommonPacketListenerImpl/handleKeepAlive(ServerboundKeepAlivePacket)/equal_to", """
                //PacketUtils.ensureRunningOnSameThread(packet, this, this.player.serverLevel()); // CraftBukkit // Paper - handle ServerboundKeepAlivePacket async
        """);
        source.replace("ServerCommonPacketListenerImpl/handleKeepAlive(ServerboundKeepAlivePacket)/call disconnect", """
                    // Paper start - This needs to be handled on the main thread for plugins
                    server.submit(() -> {
                        this.disconnect(ServerCommonPacketListenerImpl.TIMEOUT_DISCONNECTION_MESSAGE, org.bukkit.event.player.PlayerKickEvent.Cause.TIMEOUT); // Paper - kick event cause
                    });
                    // Paper end - This needs to be handled on the main thread for plugins
        """);
        source.insert("after ServerCommonPacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/packet", """
                // Paper start - Brand support
                if (packet.payload() instanceof net.minecraft.network.protocol.common.custom.BrandPayload brandPayload) {
                    this.player.clientBrandName = brandPayload.brand();
                }
                // Paper end - Brand support
        """);
        source.replace("after ServerCommonPacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/call error [1/3]", "tail ServerCommonPacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/block [6/13]", """
                        this.disconnect("Invalid payload REGISTER!", org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PAYLOAD); // Paper - kick event cause
        """);
        source.replace("after ServerCommonPacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/call error [2/3]", "tail ServerCommonPacketListenerImpl/handleCustomPayload(ServerboundCustomPayloadPacket)/block [10/13]", """
                        this.disconnect("Invalid payload UNREGISTER!", org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PAYLOAD); // Paper - kick event cause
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
                        this.disconnect("Invalid custom payload!", org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PAYLOAD); // Paper - kick event cause
        """);
        source.replace("head ServerCommonPacketListenerImpl/isDisconnected()", "tail ServerCommonPacketListenerImpl/isDisconnected()", """
                return (!this.player.joining && !this.connection.isConnected()) || this.processedDisconnect; // Paper - Fix duplication bugs
        """);
        source.replace("after ServerCommonPacketListenerImpl/handleResourcePackResponse(ServerboundResourcePackPacket)/call info", "after ServerCommonPacketListenerImpl/handleResourcePackResponse(ServerboundResourcePackPacket)/call disconnect", """
                    this.disconnect(Component.translatable("multiplayer.requiredTexturePrompt.disconnect"), org.bukkit.event.player.PlayerKickEvent.Cause.RESOURCE_PACK_REJECTION); // Paper - kick event cause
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
        //? if >= 1.20.6 {
        source.replace("before ServerCommonPacketListenerImpl/handleCookieResponse(ServerboundCookieResponsePacket)/call disconnect", "tail ServerCommonPacketListenerImpl/handleCookieResponse(ServerboundCookieResponsePacket)", """
                this.disconnect(ServerCommonPacketListenerImpl.DISCONNECT_UNEXPECTED_QUERY, org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_COOKIE); // Paper - kick event cause
        """);
        //?}
        source.replace("ServerCommonPacketListenerImpl/keepConnectionAlive()/i", """
                // Paper start - give clients a longer time to respond to pings as per pre 1.12.2 timings
                // This should effectively place the keepalive handling back to "as it was" before 1.12.2
                long currentTime = Util.getMillis();
                long elapsedTime = currentTime - this.keepAliveTime;
        """);
        source.replace("before ServerCommonPacketListenerImpl/keepConnectionAlive()/minus", "before ServerCommonPacketListenerImpl/keepConnectionAlive()/boolean_literal",
        //? if >= 1.20.6 {
            """
                if (!this.isSingleplayerOwner() && elapsedTime >= 15000L) { // Paper - use vanilla's 15000L between keep alive packets
                    if (this.keepAlivePending && !this.processedDisconnect && elapsedTime >= KEEPALIVE_LIMIT) { // Paper - check keepalive limit, don't fire if already disconnected
                        this.disconnect(ServerCommonPacketListenerImpl.TIMEOUT_DISCONNECTION_MESSAGE, org.bukkit.event.player.PlayerKickEvent.Cause.TIMEOUT); // Paper - kick event cause
                    } else if (this.checkIfClosed(currentTime)) { // Paper
        """);
        //?} else {
        /*    """
                if (this.keepAlivePending) {
                    if (!this.processedDisconnect && elapsedTime >= KEEPALIVE_LIMIT) { // check keepalive limit, don't fire if already disconnected
                        ServerGamePacketListenerImpl.LOGGER.warn("{} was kicked due to keepalive timeout!", this.player.getScoreboardName()); // more info
                        this.disconnect(ServerCommonPacketListenerImpl.TIMEOUT_DISCONNECTION_MESSAGE, org.bukkit.event.player.PlayerKickEvent.Cause.TIMEOUT); // Paper - kick event cause
                    }
                } else {
                    if (elapsedTime >= 15000L) { // 15 seconds
        """);
        *///?}
        source.replace("after ServerCommonPacketListenerImpl/keepConnectionAlive()/boolean_literal", "before ServerCommonPacketListenerImpl/keepConnectionAlive()/call send", """
                        this.keepAliveTime = currentTime;
                        this.keepAliveChallenge = currentTime;
        """);
        source.insert("after ServerCommonPacketListenerImpl/keepConnectionAlive()/if [1/2]", """
                // Paper end - give clients a longer time to respond to pings as per pre 1.12.2 timings
        """);
        //? if >= 1.20.6 {
        source.replace("after ServerCommonPacketListenerImpl/checkIfClosed(long)/minus", "after ServerCommonPacketListenerImpl/checkIfClosed(long)/call disconnect", """
                        this.disconnect(ServerCommonPacketListenerImpl.TIMEOUT_DISCONNECTION_MESSAGE, org.bukkit.event.player.PlayerKickEvent.Cause.TIMEOUT); // Paper - kick event cause
        """);
        //?}
        source.replace("before ServerCommonPacketListenerImpl/disconnect(Component)", "tail ServerCommonPacketListenerImpl/disconnect(Component)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper
            public void disconnect(String s) { // Paper
                this.disconnect(net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(s), org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN); // Paper
        """);
        source.replace("before ServerCommonPacketListenerImpl/disconnect(String)", "head ServerCommonPacketListenerImpl/disconnect(String)", """
            // Paper start - kick event cause
            public void disconnect(String s, PlayerKickEvent.Cause cause) {
                this.disconnect(net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(s), cause);
            }

            // Paper start
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper
            public void disconnect(final Component reason) {
                this.disconnect(io.papermc.paper.adventure.PaperAdventure.asAdventure(reason), org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN);
            }

            public void disconnect(final Component reason, PlayerKickEvent.Cause cause) {
                this.disconnect(io.papermc.paper.adventure.PaperAdventure.asAdventure(reason), cause);
            }

            public void disconnect(net.kyori.adventure.text.Component reason, org.bukkit.event.player.PlayerKickEvent.Cause cause) { // Paper - kick event cause
                // Paper end
        """);
        source.replace("head ServerCommonPacketListenerImpl/disconnect(String)/anonymous/evaluate()/block", "before ServerCommonPacketListenerImpl/disconnect(String)/anonymous/evaluate()/return", """
                            ServerCommonPacketListenerImpl.this.disconnect(reason, cause); // Paper - adventure
        """);
        source.replace("ServerCommonPacketListenerImpl/disconnect(String)/plus", """
                net.kyori.adventure.text.Component leaveMessage = net.kyori.adventure.text.Component.translatable("multiplayer.player.left", net.kyori.adventure.text.format.NamedTextColor.YELLOW, io.papermc.paper.configuration.GlobalConfiguration.get().messages.useDisplayNameInQuitMessage ? this.player.getBukkitEntity().displayName() : net.kyori.adventure.text.Component.text(this.player.getScoreboardName())); // Paper - Adventure
        """);
        source.replace("ServerCommonPacketListenerImpl/disconnect(String)/event", """
                PlayerKickEvent event = new PlayerKickEvent(this.player.getBukkitEntity(), reason, leaveMessage, cause); // Paper - adventure
        """);
        source.replace("ServerCommonPacketListenerImpl/disconnect(String)/assignment", "");
        source.replace("ServerCommonPacketListenerImpl/disconnect(String)/int_literal", """
                final Component ichatbasecomponent = io.papermc.paper.adventure.PaperAdventure.asVanilla(event.reason()); // Paper - Adventure
        """);
        source.insert("before ServerCommonPacketListenerImpl/disconnect(String)/call send", """
                this.player.quitReason = org.bukkit.event.player.PlayerQuitEvent.QuitReason.KICKED; // Paper - Add API for quit reason
        """);
        source.replace("after ServerCommonPacketListenerImpl/disconnect(String)/call send", "after ServerCommonPacketListenerImpl/disconnect(String)/call onDisconnect", """
                this.onDisconnect(ichatbasecomponent, event.leaveMessage()); // CraftBukkit - fire quit instantly // Paper - use kick event leave message
        """);
        source.replace("before ServerCommonPacketListenerImpl/disconnect(String)/member_reference", "tail ServerCommonPacketListenerImpl/disconnect(String)", """
                minecraftserver.scheduleOnMain(networkmanager::handleDisconnection); // Paper
        """);
    }
}
