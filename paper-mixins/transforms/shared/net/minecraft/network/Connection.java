package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Connection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("Connection/call newConcurrentLinkedQueue", """
                private final Queue<WrappedConsumer> pendingActions = Queues.newConcurrentLinkedQueue(); // Paper - Optimize network
            """);
        } else {
            source.replace("Connection/pendingActions", """
                private final Queue<WrappedConsumer> pendingActions = new ConcurrentLinkedQueue<>(); // Paper - Optimize network
            """);
        }
        source.insert("before Connection/disconnectListener", """
            // Spigot start
            public java.util.UUID spoofedUUID;
            public com.mojang.authlib.properties.Property[] spoofedProfile;
            public boolean preparing = true;
            // Spigot end
        """);
        source.insert("after Connection/bandwidthDebugMonitor", """
            public String hostname = ""; // CraftBukkit - add field
            public boolean handleConnectionDisconnectOnNextTick = false; // Paper - Force kill connection ticking
            // Paper start - NetworkClient implementation
            public int protocolVersion;
            public java.net.InetSocketAddress virtualHost;
            private static boolean enableExplicitFlush = Boolean.getBoolean("paper.explicit-flush"); // Paper - Disable explicit connection flushing
            // Paper end
            // Paper start - add utility methods
            public final net.minecraft.server.level.ServerPlayer getPlayer() {
                if (this.packetListener instanceof net.minecraft.server.network.ServerGamePacketListenerImpl impl) {
                    return impl.player;
                } else if (this.packetListener instanceof net.minecraft.server.network.ServerCommonPacketListenerImpl impl) {
                    return null;
                }
                return null;
            }
            // Paper end - add utility methods
            // Paper start - packet limiter
            protected final Object PACKET_LIMIT_LOCK = new Object();
            protected final io.papermc.paper.util.@Nullable IntervalledCounter allPacketCounts = io.papermc.paper.configuration.GlobalConfiguration.get().packetLimiter.allPackets.isEnabled() ? new io.papermc.paper.util.IntervalledCounter(
                (long)(io.papermc.paper.configuration.GlobalConfiguration.get().packetLimiter.allPackets.interval() * 1.0e9)
            ) : null;
            protected final java.util.Map<Class<? extends net.minecraft.network.protocol.Packet<?>>, io.papermc.paper.util.IntervalledCounter> packetSpecificLimits = new java.util.HashMap<>();

            private boolean stopReadingPackets;
            private void killForPacketSpam() {
                this.sendPacket(new ClientboundDisconnectPacket(io.papermc.paper.adventure.PaperAdventure.asVanilla(io.papermc.paper.configuration.GlobalConfiguration.get().packetLimiter.kickMessage)), PacketSendListener.thenRun(() -> {
                    this.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(io.papermc.paper.configuration.GlobalConfiguration.get().packetLimiter.kickMessage));
                }), true);
                this.setReadOnly();
                this.stopReadingPackets = true;
            }
            // Paper end - packet limiter
            @Nullable public SocketAddress haProxyAddress; // Paper - Add API to get player's proxy address
            public java.util.@Nullable Optional<net.minecraft.network.chat.Component> legacySavedLoginEventResultOverride; // Paper - playerloginevent
            public boolean handledLegacyLoginEvent; // Paper - playerloginevent
            public net.minecraft.server.level.@Nullable ServerPlayer savedPlayerForLegacyEvents; // Paper - playerloginevent & PlayerSpawnLocationEvent
            public org.bukkit.event.player.PlayerResourcePackStatusEvent.@Nullable Status resourcePackStatus; // Paper
            // Paper start - Optimize network
            public boolean isPending = true;
            public boolean queueImmunity;
            // Paper end - Optimize network
        """);
        source.insert("before Connection/channelActive(ChannelHandlerContext)/not_equal_to", "        this.preparing = false; // Spigot\n");
        source.replace("Connection/exceptionCaught(ChannelHandlerContext, Throwable)/ctx", """
            // Paper start - Handle large packets disconnecting client
            public void exceptionCaught(final ChannelHandlerContext ctx, Throwable cause) {
                if (cause instanceof io.netty.handler.codec.EncoderException && cause.getCause() instanceof PacketEncoder.PacketTooLargeException packetTooLargeException) {
                    final Packet<?> packet = packetTooLargeException.getPacket();
                    if (packet.packetTooLarge(this)) {
                        ProtocolSwapHandler.handleOutboundTerminalPacket(ctx, packet);
                        return;
                    } else if (packet.isSkippable()) {
                        Connection.LOGGER.debug("Skipping packet due to errors", cause.getCause());
                        ProtocolSwapHandler.handleOutboundTerminalPacket(ctx, packet);
                        return;
                    } else {
                        cause = cause.getCause();
                    }
                }
                // Paper end - Handle large packets disconnecting client
        """);
        source.insert("before Connection/exceptionCaught(ChannelHandlerContext, Throwable)/call getCause", """
                    // Paper start - packet limiter
                    if (cause instanceof SkipPacketDecoderException && !this.stopReadingPackets) {
                        this.receivedPackets++;
                        if (this.allPacketCounts != null) {
                            synchronized (this.PACKET_LIMIT_LOCK) {
                                this.allPacketCounts.updateAndAdd(1, System.nanoTime());
                                if (this.allPacketCounts.getRate() >= io.papermc.paper.configuration.GlobalConfiguration.get().packetLimiter.allPackets.maxPacketRate()) {
                                    this.killForPacketSpam();
                                }
                            }
                        }
                    }
                    // Paper end - packet limiter
        """);
        source.insert("before Connection/exceptionCaught(ChannelHandlerContext, Throwable)/use TimeoutException", """
                        net.minecraft.server.level.ServerPlayer player = this.getPlayer(); // Paper - Add API for quit reason
        """);
        source.insert("before Connection/exceptionCaught(ChannelHandlerContext, Throwable)/call disconnect [1/4]", """
                            if (player != null) player.quitReason = org.bukkit.event.player.PlayerQuitEvent.QuitReason.TIMED_OUT; // Paper - Add API for quit reason
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("Connection/exceptionCaught(ChannelHandlerContext, Throwable)/plus", """
                                Component reason = Component.translatable("disconnect.genericReason", "Internal Exception: " + org.apache.commons.lang3.StringUtils.abbreviate(cause.toString(), 512)); // Paper - limit length
            """);
        }
        source.insert("before Connection/exceptionCaught(ChannelHandlerContext, Throwable)/use isFirstFault", """
                            if (player != null) player.quitReason = org.bukkit.event.player.PlayerQuitEvent.QuitReason.ERRONEOUS_STATE; // Paper - Add API for quit reason
        """);
        if (source.version().equals("26.3")) {
            source.replace("Connection/exceptionCaught(ChannelHandlerContext, Throwable)/call getSending", """
                                    boolean doesDisconnectExist = this.packetListener.protocol() != ConnectionProtocol.STATUS && this.packetListener.protocol() != ConnectionProtocol.HANDSHAKING; // Paper
                                    if (this.getSending() == PacketFlow.CLIENTBOUND && doesDisconnectExist) { // Paper
            """);
        } else {
            source.replace("after Connection/exceptionCaught(ChannelHandlerContext, Throwable)/if [7/7]", "before Connection/exceptionCaught(ChannelHandlerContext, Throwable)/call setReadOnly", "");
        }
        source.insert("tail Connection/exceptionCaught(ChannelHandlerContext, Throwable)", """
                if (net.minecraft.server.MinecraftServer.getServer().isDebugging()) io.papermc.paper.util.TraceUtil.printStackTrace(cause); // Spigot // Paper
        """);
        source.insert("after Connection/channelRead0(ChannelHandlerContext, Packet<?>)/if [2/3]", """
                    // Paper start - packet limiter
                    if (this.stopReadingPackets) {
                        return;
                    }
                    if (this.allPacketCounts != null ||
                        io.papermc.paper.configuration.GlobalConfiguration.get().packetLimiter.overrides.containsKey(packet.getClass())) {
                        long time = System.nanoTime();
                        synchronized (PACKET_LIMIT_LOCK) {
                            if (this.allPacketCounts != null) {
                                this.allPacketCounts.updateAndAdd(1, time);
                                if (this.allPacketCounts.getRate() >= io.papermc.paper.configuration.GlobalConfiguration.get().packetLimiter.allPackets.maxPacketRate()) {
                                    this.killForPacketSpam();
                                    return;
                                }
                            }
        """);
        source.insert("before Connection/channelRead0(ChannelHandlerContext, Packet<?>)/call shouldHandleMessage", """
                            for (Class<?> check = packet.getClass(); check != Object.class; check = check.getSuperclass()) {
                                io.papermc.paper.configuration.GlobalConfiguration.PacketLimiter.PacketLimit packetSpecificLimit =
                                    io.papermc.paper.configuration.GlobalConfiguration.get().packetLimiter.overrides.get(check);
                                if (packetSpecificLimit == null || !packetSpecificLimit.isEnabled()) {
                                    continue;
                                }
                                io.papermc.paper.util.IntervalledCounter counter = this.packetSpecificLimits.computeIfAbsent((Class)check, (clazz) -> {
                                    return new io.papermc.paper.util.IntervalledCounter((long)(packetSpecificLimit.interval() * 1.0e9));
                                });
                                counter.updateAndAdd(1, time);
                                if (counter.getRate() >= packetSpecificLimit.maxPacketRate()) {
                                    switch (packetSpecificLimit.action()) {
                                        case DROP:
                                            return;
                                        case KICK:
                                            String deobfedPacketName = check.getName();

                                            String playerName;
                                            if (this.packetListener instanceof net.minecraft.server.network.ServerCommonPacketListenerImpl impl) {
                                                playerName = impl.getOwner().name();
                                            } else {
                                                playerName = this.getLoggableAddress(net.minecraft.server.MinecraftServer.getServer().logIPs());
                                            }

                                            Connection.LOGGER.warn("{} kicked for packet spamming: {}", playerName, deobfedPacketName.substring(deobfedPacketName.lastIndexOf(".") + 1));
                                            this.killForPacketSpam();
                                            return;
                                    }
                                }
                            }
                        }
                    }
                    // Paper end - packet limiter
        """);
        source.insert("before Connection/channelRead0(ChannelHandlerContext, Packet<?>)/ignored", """
                        } catch (io.papermc.paper.util.ServerStopRejectedExecutionException ignored) { // Paper - do not prematurely disconnect players on stop
        """);
        source.replace("before Connection/send(Packet<?>, ChannelFutureListener, boolean)/call isConnected", "after Connection/send(Packet<?>, ChannelFutureListener, boolean)/call flushQueue", """
                // Paper start - Optimize network: Handle oversized packets better
                final boolean connected = this.isConnected();
                if (!connected && !this.preparing) {
                    return;
                }

                packet.onPacketDispatch(this.getPlayer());
                if (connected && (InnerUtil.canSendImmediate(this, packet)
                    || (io.papermc.paper.util.MCUtil.isMainThread() && packet.isReady() && this.pendingActions.isEmpty()
                    && (packet.getExtraPackets() == null || packet.getExtraPackets().isEmpty())))) {
        """);
        source.replace("Connection/send(Packet<?>, ChannelFutureListener, boolean)/call add", """
                    // Write the packets to the queue, then flush - antixray hooks there already
                    final java.util.List<Packet<?>> extraPackets = InnerUtil.buildExtraPackets(packet);
                    final boolean hasExtraPackets = extraPackets != null && !extraPackets.isEmpty();
                    if (!hasExtraPackets) {
                        this.pendingActions.add(new PacketSendAction(packet, listener, flush));
                    } else {
                        final java.util.List<PacketSendAction> actions = new java.util.ArrayList<>(1 + extraPackets.size());
                        actions.add(new PacketSendAction(packet, null, false)); // Delay the future listener until the end of the extra packets

                        for (int i = 0, len = extraPackets.size(); i < len;) {
                            final Packet<?> extraPacket = extraPackets.get(i);
                            final boolean end = ++i == len;
                            actions.add(new PacketSendAction(extraPacket, end ? listener : null, end)); // Append listener to the end
                        }

                        this.pendingActions.addAll(actions);
                    }

                    this.flushQueue();
                    // Paper end - Optimize network
        """);
        source.replace("Connection/runOnceConnected(Consumer<Connection>)/call add", """
                    this.pendingActions.add(new WrappedConsumer(action)); // Paper - Optimize network
        """);
        if (source.version().equals("26.3")) {
            source.insert("before Connection/sendPacket(Packet<?>, ChannelFutureListener, boolean)", """
                // Paper start - Add netty task scheduling helper
                /**
                 * Schedules a task on the channel's event loop after all currently queued packets have been submitted for writing.
                 * This allows the compression packet to be written and compression to be enabled in the same event-loop task.
                 * Vanilla enables compression from a write-future listener, which may run after another packet has already been
                 * queued without compression.
                 *
                 * @see <a href="https://mojira.dev/MC-308621">MC-308621</a>
                 */
                private void scheduleNettyTask(final Runnable task) {
                    final boolean connected = this.isConnected();
                    if (!connected && !this.preparing) {
                        return;
                    }

                    if (connected && this.pendingActions.isEmpty()) {
                        this.channel.eventLoop().execute(task);
                    } else {
                        this.pendingActions.add(new WrappedConsumer(connection -> connection.channel.eventLoop().execute(task)));
                        this.flushQueue();
                    }
                }

                /**
                 * Schedules a task on the channel's event loop after all currently queued packets have been submitted for writing.
                 * This allows the compression packet to be written and compression to be enabled in the same event-loop task.
                 * Vanilla enables compression from a write-future listener, which may run after another packet has already been
                 * queued without compression.
                 *
                 * @see <a href="https://mojira.dev/MC-308621">MC-308621</a>
                 */
                public void sendPacketAndScheduleNettyTask(final Packet<?> packet, final boolean flush, final Runnable after) {
                    this.scheduleNettyTask(() -> {
                        Connection.this.sendPacket(packet, null, flush);
                        if (after != null) {
                            after.run();
                        }
                    });
                }
                // Paper end - Add netty task scheduling helper

            """);
        }
        source.insert("before Connection/doSendPacket(Packet<?>, ChannelFutureListener, boolean)/not_equal_to", """
                // Paper start - Optimize network
                final net.minecraft.server.level.ServerPlayer player = this.getPlayer();
                if (!this.isConnected()) {
                    packet.onPacketDispatchFinish(player, null);
                    return;
                }
                try {
                final ChannelFuture future;
                // Paper end - Optimize network
        """);
        source.replace("Connection/doSendPacket(Packet<?>, ChannelFutureListener, boolean)/future", """
                    future = flush ? this.channel.writeAndFlush(packet) : this.channel.write(packet); // Paper - Optimize network
        """);
        source.replace("Connection/doSendPacket(Packet<?>, ChannelFutureListener, boolean)/call voidPromise [1/2]", """
                    future = this.channel.writeAndFlush(packet, this.channel.voidPromise()); // Paper - Optimize network
        """);
        if (source.version().equals("26.3")) {
            source.replace("Connection/doSendPacket(Packet<?>, ChannelFutureListener, boolean)/call write [2/2]", """
                        future = this.channel.write(packet, this.channel.voidPromise()); // Paper - Optimize network
                    }

                    // Paper start - Optimize network
                    if (packet.hasFinishListener()) {
                        future.addListener((ChannelFutureListener) f -> packet.onPacketDispatchFinish(player, f));
                    }
                    } catch (final Exception e) {
                        LOGGER.error("NetworkException: {}", player, e);
                        Component reason = Component.translatable("disconnect.genericReason", "Internal Exception: " + e.getMessage());
                        this.send(new ClientboundDisconnectPacket(reason), PacketSendListener.thenRun(() -> this.disconnect(reason)));
                        packet.onPacketDispatchFinish(player, null);
            """);
            source.insert("after Connection/doSendPacket(Packet<?>, ChannelFutureListener, boolean)/if", "        // Paper end - Optimize network\n");
        } else {
            source.replace("Connection/doSendPacket(Packet<?>, ChannelFutureListener, boolean)/call write [2/2]", """
                        future = this.channel.write(packet, this.channel.voidPromise()); // Paper - Optimize network
            """);
            source.insert("after Connection/doSendPacket(Packet<?>, ChannelFutureListener, boolean)/if", """

                    // Paper start - Optimize network
                    if (packet.hasFinishListener()) {
                        future.addListener((ChannelFutureListener) f -> packet.onPacketDispatchFinish(player, f));
                    }
                    } catch (final Exception e) {
                        LOGGER.error("NetworkException: {}", player, e);
                        Component reason = Component.translatable("disconnect.genericReason", "Internal Exception: " + e.getMessage());
                        this.send(new ClientboundDisconnectPacket(reason), PacketSendListener.thenRun(() -> this.disconnect(reason)));
                        packet.onPacketDispatchFinish(player, null);
                    }
                    // Paper end - Optimize network
            """);
        }
        source.replace("Connection/flushChannel()/call add", """
                    this.pendingActions.add(new WrappedConsumer(Connection::flush)); // Paper - Optimize network
        """);
        source.replace("before Connection/flushQueue()", "after Connection/flushQueue()/call isOpen", """
            // Paper start - Optimize network: Rewrite this to be safer if ran off main thread
            private boolean flushQueue() {
                if (!this.isConnected()) {
                    return true;
                }
                if (io.papermc.paper.util.MCUtil.isMainThread()) {
                    return this.processQueue();
                } else if (this.isPending) {
                    // Should only happen during login/status stages
        """);
        source.replace("before Connection/flushQueue()/pendingAction", "after Connection/flushQueue()/call accept", """
                        return this.processQueue();
                    }
                }
                return false;
            }

            private boolean processQueue() {
                if (this.pendingActions.isEmpty()) {
                    return true;
                }

                // If we are on main, we are safe here in that nothing else should be processing queue off main anymore
                // But if we are not on main due to login/status, the parent is synchronized on packetQueue
                final java.util.Iterator<WrappedConsumer> iterator = this.pendingActions.iterator();
                while (iterator.hasNext()) {
                    final WrappedConsumer queued = iterator.next(); // poll -> peek

                    // Fix NPE (Spigot bug caused by handleDisconnection())
                    if (queued == null) {
                        return true;
                    }

                    if (queued.isConsumed()) {
                        continue;
                    }

                    if (queued instanceof PacketSendAction packetSendAction) {
                        final Packet<?> packet = packetSendAction.packet;
                        if (!packet.isReady()) {
                            return false;
        """);
        source.insert("after Connection/flushQueue()/synchronized", """

                    iterator.remove();
                    if (queued.tryMarkConsumed()) {
                        queued.accept(this);
                    }
        """);
        source.insert("after Connection/flushQueue()/if", "        return true;\n");
        source.insert("after Connection/flushQueue()", "    // Paper end - Optimize network\n");
        source.insert("before Connection/tick()", """
            private static final int MAX_PER_TICK = io.papermc.paper.configuration.GlobalConfiguration.get().misc.maxJoinsPerTick; // Paper - Buffer joins to world
            private static int joinAttemptsThisTick; // Paper - Buffer joins to world
            private static int currTick; // Paper - Buffer joins to world
        """);
        source.insert("before Connection/tick()/tickable", """
                // Paper start - Buffer joins to world
                if (Connection.currTick != net.minecraft.server.MinecraftServer.currentTick) {
                    Connection.currTick = net.minecraft.server.MinecraftServer.currentTick;
                    Connection.joinAttemptsThisTick = 0;
                }
                // Paper end - Buffer joins to world
        """);
        if (source.version().equals("26.3")) {
            source.insert("before Connection/tick()/use tickable", """
                        // Paper start - Buffer joins to world
                        if (!(this.packetListener instanceof net.minecraft.server.network.ServerLoginPacketListenerImpl loginPacketListener)
                            || loginPacketListener.state != net.minecraft.server.network.ServerLoginPacketListenerImpl.State.VERIFYING
                            || Connection.joinAttemptsThisTick++ < MAX_PER_TICK) {
                        // Paper start - detailed watchdog information
                        net.minecraft.network.PacketProcessor.packetProcessing.push(this.packetListener);
                        try {
            """);
            source.insert("after Connection/tick()/use tickable", """
                        } finally {
                            net.minecraft.network.PacketProcessor.packetProcessing.pop();
                        } // Paper end - detailed watchdog information
                        } // Paper end - Buffer joins to world
            """);
        } else {
            source.replace("Connection/tick()/use tickable", """
                        // Paper start - Buffer joins to world
                        if (!(this.packetListener instanceof net.minecraft.server.network.ServerLoginPacketListenerImpl loginPacketListener)
                            || loginPacketListener.state != net.minecraft.server.network.ServerLoginPacketListenerImpl.State.VERIFYING
                            || Connection.joinAttemptsThisTick++ < MAX_PER_TICK) {
                            // Paper start - detailed watchdog information
                            net.minecraft.network.PacketProcessor.packetProcessing.push(this.packetListener);
                            try {
                                tickable.tick();
                            } finally {
                                net.minecraft.network.PacketProcessor.packetProcessing.pop();
                            } // Paper end - detailed watchdog information
                        } // Paper end - Buffer joins to world
            """);
        }
        source.replace("Connection/tick()/call flush", """
                    if (enableExplicitFlush) this.channel.eventLoop().execute(() -> this.channel.flush()); // Paper - Disable explicit connection flushing; we don't need to explicit flush here, but allow opt in incase issues are found to a better version
        """);
        source.insert("before Connection/disconnect(DisconnectionDetails)/equal_to", """
                this.preparing = false; // Spigot
                this.clearPacketQueue(); // Paper - Optimize network
        """);
        if (source.version().equals("26.3")) {
            source.replace("before Connection/setEncryptionKey(Cipher, Cipher)", "after Connection/setEncryptionKey(Cipher, Cipher)/new CipherEncoder", """
                // Paper start - Use Velocity cipher
                private boolean encrypted;

                public void setEncryptionKey(final javax.crypto.SecretKey key) throws net.minecraft.util.CryptException {
                    if (!this.encrypted) {
                        try {
                            final com.velocitypowered.natives.encryption.VelocityCipher decryptionCipher = com.velocitypowered.natives.util.Natives.cipher.get().forDecryption(key);
                            final com.velocitypowered.natives.encryption.VelocityCipher encryptionCipher = com.velocitypowered.natives.util.Natives.cipher.get().forEncryption(key);

                            this.encrypted = true;
                            this.channel.pipeline().addBefore(HandlerNames.SPLITTER, HandlerNames.DECRYPT, new CipherDecoder(decryptionCipher));
                            this.channel.pipeline().addBefore(HandlerNames.PREPENDER, HandlerNames.ENCRYPT, new CipherEncoder(encryptionCipher));
                        } catch (final java.security.GeneralSecurityException e) {
                            throw new net.minecraft.util.CryptException(e);
                        }
                    }
            """);
            source.insert("after Connection/setEncryptionKey(Cipher, Cipher)", "    // Paper end - Use Velocity cipher\n");
        } else {
            source.insert("before Connection/disconnectNonBlocking(DisconnectionDetails)/equal_to", "        this.preparing = false; // Spigot\n");
            source.replace("before Connection/setEncryptionKey(Cipher, Cipher)", "after Connection/setOutboundEncryptionKey(Cipher)/call pipeline", """
                // Paper start - Use crumple cipher
                private boolean encrypted;

                public void setEncryptionKey(
                    final javax.crypto.SecretKey inboundKey, final javax.crypto.spec.IvParameterSpec inboundIv,
                    final javax.crypto.SecretKey outboundKey, final javax.crypto.spec.IvParameterSpec outboundIv
                ) throws net.minecraft.util.crypto.CryptException {
                    if (!this.encrypted) {
                        try {
                            final io.papermc.crumple.encryption.CrumpleCipher decryptionCipher = io.papermc.crumple.Crumple.cipher().factory().forDecryption(inboundKey, inboundIv.getIV());
                            final io.papermc.crumple.encryption.CrumpleCipher encryptionCipher = io.papermc.crumple.Crumple.cipher().factory().forEncryption(outboundKey, outboundIv.getIV());

                            this.encrypted = true;
                            this.channel.pipeline().addBefore(HandlerNames.SPLITTER, HandlerNames.DECRYPT, new CipherDecoder(decryptionCipher));
                            this.channel.pipeline().addBefore(HandlerNames.PREPENDER, HandlerNames.ENCRYPT, new CipherEncoder(encryptionCipher));
                        } catch (final java.security.GeneralSecurityException e) {
                            throw new net.minecraft.util.crypto.CryptException(e);
                        }
                    }
            """);
            source.insert("after Connection/setOutboundEncryptionKey(Cipher)", "    // Paper end - Use crumple cipher\n");
        }
        source.insert("before Connection/setupCompression(int, boolean)", """
            // Paper start - add proper async disconnect
            public void enableAutoRead() {
                if (this.channel != null) {
                    this.channel.config().setAutoRead(true);
                }
            }
            // Paper end - add proper async disconnect

        """);
        if (source.version().equals("26.3")) {
            source.insert("before Connection/setupCompression(int, boolean)/compressionDecoder", """
                        com.velocitypowered.natives.compression.VelocityCompressor compressor = com.velocitypowered.natives.util.Natives.compress.get().create(io.papermc.paper.configuration.GlobalConfiguration.get().misc.compressionLevel.or(-1)); // Paper - Use Velocity cipher
            """);
            source.replace("Connection/setupCompression(int, boolean)/use compressionDecoder", """
                            compressionDecoder.setThreshold(compressor, threshold, validateDecompressed); // Paper - Use Velocity cipher
            """);
            source.replace("Connection/setupCompression(int, boolean)/new CompressionDecoder", """
                            this.channel.pipeline().addAfter(HandlerNames.SPLITTER, HandlerNames.DECOMPRESS, new CompressionDecoder(compressor, threshold, validateDecompressed)); // Paper - Use Velocity cipher
            """);
            source.replace("Connection/setupCompression(int, boolean)/new CompressionEncoder", """
                            this.channel.pipeline().addAfter(HandlerNames.PREPENDER, HandlerNames.COMPRESS, new CompressionEncoder(compressor, threshold)); // Paper - Use Velocity cipher
            """);
            source.insert("before Connection/setupCompression(int, boolean)/block [7/9]", """
                        this.channel.pipeline().fireUserEventTriggered(io.papermc.paper.network.ConnectionEvent.COMPRESSION_THRESHOLD_SET); // Paper - Add Channel initialization listeners
            """);
            source.insert("after Connection/setupCompression(int, boolean)/if [5/5]", """
                        this.channel.pipeline().fireUserEventTriggered(io.papermc.paper.network.ConnectionEvent.COMPRESSION_DISABLED); // Paper - Add Channel initialization listeners
            """);
            source.replace("Connection/handleDisconnection()/call warn", """
                            // LOGGER.warn("handleDisconnection() called twice"); // Paper - Don't log useless message
            """);
            source.insert("after Connection/handleDisconnection()/if [3/3]", """
                            this.clearPacketQueue(); // Paper - Optimize network
                            // Paper start - Add PlayerConnectionCloseEvent
                            if (packetListener instanceof net.minecraft.server.network.ServerCommonPacketListenerImpl commonPacketListener) {
                                /* Player was logged in, either game listener or configuration listener */
                                final com.mojang.authlib.GameProfile profile = commonPacketListener.getOwner();
                                new com.destroystokyo.paper.event.player.PlayerConnectionCloseEvent(profile.id(),
                                    profile.name(), this.address, false).callEvent();
                            } else if (packetListener instanceof net.minecraft.server.network.ServerLoginPacketListenerImpl loginListener) {
                                /* Player is login stage */
                                switch (loginListener.state) {
                                    case VERIFYING:
                                    case WAITING_FOR_DUPE_DISCONNECT:
                                    case PROTOCOL_SWITCHING:
                                    case ACCEPTED:
                                        final com.mojang.authlib.GameProfile profile = loginListener.authenticatedProfile; /* Should be non-null at this stage */
                                        new com.destroystokyo.paper.event.player.PlayerConnectionCloseEvent(profile.id(), profile.name(),
                                            this.address, false).callEvent();
                                }
                            }
                            // Paper end - Add PlayerConnectionCloseEvent
            """);
            source.insert("after Connection/setBandwidthLogger(LocalSampleLogger)", """

                // Paper start - Optimize network
                public void clearPacketQueue() {
                    final net.minecraft.server.level.ServerPlayer player = getPlayer();
                    for (final Consumer<Connection> queuedAction : this.pendingActions) {
                        if (queuedAction instanceof PacketSendAction packetSendAction) {
                            final Packet<?> packet = packetSendAction.packet;
                            if (packet.hasFinishListener()) {
                                packet.onPacketDispatchFinish(player, null);
                            }
                        }
                    }
                    this.pendingActions.clear();
                }

                private static final class InnerUtil { // Attempt to hide these methods from ProtocolLib, so it doesn't accidently pick them up.

                    private static java.util.@Nullable List<Packet<?>> buildExtraPackets(final Packet<?> packet) {
                        final java.util.List<Packet<?>> extra = packet.getExtraPackets();
                        if (extra == null || extra.isEmpty()) {
                            return null;
                        }

                        final java.util.List<Packet<?>> ret = new java.util.ArrayList<>(1 + extra.size());
                        buildExtraPackets0(extra, ret);
                        return ret;
                    }

                    private static void buildExtraPackets0(final java.util.List<Packet<?>> extraPackets, final java.util.List<Packet<?>> into) {
                        for (final Packet<?> extra : extraPackets) {
                            into.add(extra);
                            final java.util.List<Packet<?>> extraExtra = extra.getExtraPackets();
                            if (extraExtra != null && !extraExtra.isEmpty()) {
                                buildExtraPackets0(extraExtra, into);
                            }
                        }
                    }

                    private static boolean canSendImmediate(final Connection connection, final net.minecraft.network.protocol.Packet<?> packet) {
                        return connection.isPending || connection.packetListener.protocol() != ConnectionProtocol.PLAY ||
                            packet instanceof net.minecraft.network.protocol.common.ClientboundKeepAlivePacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundPlayerChatPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundClearTitlesPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundSoundPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundSoundEntityPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundStopSoundPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundBossEventPacket ||
                            packet instanceof net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;
                    }
                }

                private static class WrappedConsumer implements Consumer<Connection> {
                    private final Consumer<Connection> delegate;
                    private final java.util.concurrent.atomic.AtomicBoolean consumed = new java.util.concurrent.atomic.AtomicBoolean(false);

                    private WrappedConsumer(final Consumer<Connection> delegate) {
                        this.delegate = delegate;
                    }

                    @Override
                    public void accept(final Connection connection) {
                        this.delegate.accept(connection);
                    }

                    public boolean tryMarkConsumed() {
                        return consumed.compareAndSet(false, true);
                    }

                    public boolean isConsumed() {
                        return consumed.get();
                    }
                }

                private static final class PacketSendAction extends WrappedConsumer {
                    private final Packet<?> packet;

                    private PacketSendAction(final Packet<?> packet, @Nullable final ChannelFutureListener channelFutureListener, final boolean flush) {
                        super(connection -> connection.sendPacket(packet, channelFutureListener, flush));
                        this.packet = packet;
                    }
                }
                // Paper end - Optimize network
            """);
        } else {
            source.replace("before Connection/setupCompression(int, boolean)/call setupInboundCompression", "after Connection/setupCompression(int, boolean)/call setupOutboundCompression", """
                        // Paper start - Use crumple compression
                        final io.papermc.crumple.compression.CrumpleCompressor compressor = io.papermc.crumple.Crumple.compress().factory().create(io.papermc.paper.configuration.GlobalConfiguration.get().misc.compressionLevel.or(-1));
                        this.setupInboundCompression(compressor, threshold, validateDecompressed);
                        this.setupOutboundCompression(compressor, threshold);
                        // Paper end - Use crumple compression
                        this.channel.pipeline().fireUserEventTriggered(io.papermc.paper.network.ConnectionEvent.COMPRESSION_THRESHOLD_SET); // Paper - Add Channel initialization listeners
            """);
            source.insert("after Connection/setupCompression(int, boolean)/if [3/3]", """
                        this.channel.pipeline().fireUserEventTriggered(io.papermc.paper.network.ConnectionEvent.COMPRESSION_DISABLED); // Paper - Add Channel initialization listeners
            """);
            source.insert("before Connection/setupInboundCompression(int, boolean)/call get", """
                    // Paper start - Use crumple compression
                    this.setupInboundCompression(null, threshold, validateDecompressed);
                }

                private void setupInboundCompression(final io.papermc.crumple.compression.@Nullable CrumpleCompressor compressor, final int threshold, final boolean validateDecompressed) {
                    // Paper end - Use crumple compression
            """);
            source.replace("Connection/setupInboundCompression(int, boolean)/call setThreshold", """
                        compressionDecoder.setThreshold(compressor, threshold, validateDecompressed); // Paper - Use crumple compression
            """);
            source.replace("Connection/setupInboundCompression(int, boolean)/call addAfter", """
                        this.channel.pipeline().addAfter(HandlerNames.SPLITTER, HandlerNames.DECOMPRESS, new CompressionDecoder(compressor, threshold, validateDecompressed)); // Paper - Use crumple compression
            """);
            source.insert("before Connection/setupOutboundCompression(int)/call get", """
                    // Paper start - Use crumple compression
                    this.setupOutboundCompression(null, threshold);
                }

                private void setupOutboundCompression(final io.papermc.crumple.compression.@Nullable CrumpleCompressor compressor, final int threshold) {
                    // Paper end - Use crumple compression
            """);
            source.replace("Connection/setupOutboundCompression(int)/call addAfter", """
                        this.channel.pipeline().addAfter(HandlerNames.PREPENDER, HandlerNames.COMPRESS, new CompressionEncoder(compressor, threshold)); // Paper - Use crumple compression
            """);
            source.replace("Connection/handleDisconnection(boolean)/call warn", """
                            // LOGGER.warn("handleDisconnection() called twice"); // Paper - Don't log useless message
            """);
            source.insert("after Connection/handleDisconnection(boolean)/if [3/3]", """
                            this.clearPacketQueue(); // Paper - Optimize network
                            // Paper start - Add PlayerConnectionCloseEvent
                            if (packetListener instanceof net.minecraft.server.network.ServerCommonPacketListenerImpl commonPacketListener) {
                                /* Player was logged in, either game listener or configuration listener */
                                final com.mojang.authlib.GameProfile profile = commonPacketListener.getOwner();
                                new com.destroystokyo.paper.event.player.PlayerConnectionCloseEvent(profile.id(),
                                    profile.name(), this.address, false).callEvent();
                            } else if (packetListener instanceof net.minecraft.server.network.ServerLoginPacketListenerImpl loginListener) {
                                /* Player is login stage */
                                switch (loginListener.state) {
                                    case VERIFYING:
                                    case WAITING_FOR_DUPE_DISCONNECT:
                                    case PROTOCOL_SWITCHING:
                                    case ACCEPTED:
                                        final com.mojang.authlib.GameProfile profile = loginListener.resolvedUserProfile; /* Should be non-null at this stage */
                                        new com.destroystokyo.paper.event.player.PlayerConnectionCloseEvent(profile.id(), profile.name(),
                                            this.address, false).callEvent();
                                }
                            }
                            // Paper end - Add PlayerConnectionCloseEvent
            """);
            source.insert("after Connection/ClientboundDisconnectPacketType", """

                // Paper start - Optimize network
                public void clearPacketQueue() {
                    final net.minecraft.server.level.ServerPlayer player = getPlayer();
                    for (final Consumer<Connection> queuedAction : this.pendingActions) {
                        if (queuedAction instanceof PacketSendAction packetSendAction) {
                            final Packet<?> packet = packetSendAction.packet;
                            if (packet.hasFinishListener()) {
                                packet.onPacketDispatchFinish(player, null);
                            }
                        }
                    }
                    this.pendingActions.clear();
                }

                private static final class InnerUtil { // Attempt to hide these methods from ProtocolLib, so it doesn't accidently pick them up.

                    private static java.util.@Nullable List<Packet<?>> buildExtraPackets(final Packet<?> packet) {
                        final java.util.List<Packet<?>> extra = packet.getExtraPackets();
                        if (extra == null || extra.isEmpty()) {
                            return null;
                        }

                        final java.util.List<Packet<?>> ret = new java.util.ArrayList<>(1 + extra.size());
                        buildExtraPackets0(extra, ret);
                        return ret;
                    }

                    private static void buildExtraPackets0(final java.util.List<Packet<?>> extraPackets, final java.util.List<Packet<?>> into) {
                        for (final Packet<?> extra : extraPackets) {
                            into.add(extra);
                            final java.util.List<Packet<?>> extraExtra = extra.getExtraPackets();
                            if (extraExtra != null && !extraExtra.isEmpty()) {
                                buildExtraPackets0(extraExtra, into);
                            }
                        }
                    }

                    private static boolean canSendImmediate(final Connection connection, final net.minecraft.network.protocol.Packet<?> packet) {
                        return connection.isPending || connection.packetListener.protocol() != ConnectionProtocol.PLAY ||
                            packet instanceof net.minecraft.network.protocol.common.ClientboundKeepAlivePacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundPlayerChatPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundClearTitlesPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundSoundPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundSoundEntityPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundStopSoundPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket ||
                            packet instanceof net.minecraft.network.protocol.game.ClientboundBossEventPacket ||
                            packet instanceof net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;
                    }
                }

                private static class WrappedConsumer implements Consumer<Connection> {
                    private final Consumer<Connection> delegate;
                    private final java.util.concurrent.atomic.AtomicBoolean consumed = new java.util.concurrent.atomic.AtomicBoolean(false);

                    private WrappedConsumer(final Consumer<Connection> delegate) {
                        this.delegate = delegate;
                    }

                    @Override
                    public void accept(final Connection connection) {
                        this.delegate.accept(connection);
                    }

                    public boolean tryMarkConsumed() {
                        return consumed.compareAndSet(false, true);
                    }

                    public boolean isConsumed() {
                        return consumed.get();
                    }
                }

                private static final class PacketSendAction extends WrappedConsumer {
                    private final Packet<?> packet;

                    private PacketSendAction(final Packet<?> packet, @Nullable final ChannelFutureListener channelFutureListener, final boolean flush) {
                        super(connection -> connection.sendPacket(packet, channelFutureListener, flush));
                        this.packet = packet;
                    }
                }
                // Paper end - Optimize network
            """);
        }
    }
}
