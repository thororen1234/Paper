package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Connection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Connection", """

        import io.netty.util.concurrent.AbstractEventExecutor; // Paper
        """);
        source.replace("Connection/new NioEventLoopGroup", """
                return new NioEventLoopGroup(0, (new ThreadFactoryBuilder()).setNameFormat("Netty Client IO #%d").setDaemon(true).setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(LOGGER)).build()); // Paper
        """);
        source.replace("Connection/new EpollEventLoopGroup", """
                return new EpollEventLoopGroup(0, (new ThreadFactoryBuilder()).setNameFormat("Netty Epoll Client IO #%d").setDaemon(true).setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(LOGGER)).build()); // Paper
        """);
        source.replace("Connection/new DefaultEventLoopGroup", """
                return new DefaultEventLoopGroup(0, (new ThreadFactoryBuilder()).setNameFormat("Netty Local Client IO #%d").setDaemon(true).setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(LOGGER)).build()); // Paper
        """);
        source.insert("after Connection/hostname", """
            // Paper start - add pending task queue
            private final Queue<Runnable> pendingTasks = new java.util.concurrent.ConcurrentLinkedQueue<>();
            public void execute(final Runnable run) {
                if (this.channel == null || !this.channel.isRegistered()) {
                    run.run();
                    return;
                }
                final boolean queue = !this.queue.isEmpty();
                if (!queue) {
                    this.channel.eventLoop().execute(run);
                } else {
                    this.pendingTasks.add(run);
                    if (this.queue.isEmpty()) {
                        // something flushed async, dump tasks now
                        Runnable r;
                        while ((r = this.pendingTasks.poll()) != null) {
                            this.channel.eventLoop().execute(r);
                        }
                    }
                }
            }
            // Paper end - add pending task queue
            // Paper start - NetworkClient implementation
            public int protocolVersion;
            public java.net.InetSocketAddress virtualHost;
            private static boolean enableExplicitFlush = Boolean.getBoolean("paper.explicit-flush");
            // Optimize network
            public boolean isPending = true;
            public boolean queueImmunity = false;
            public ConnectionProtocol protocol;
            // Paper end

            // Paper start - allow controlled flushing
            volatile boolean canFlush = true;
            private final java.util.concurrent.atomic.AtomicInteger packetWrites = new java.util.concurrent.atomic.AtomicInteger();
            private int flushPacketsStart;
            private final Object flushLock = new Object();

            public void disableAutomaticFlush() {
                synchronized (this.flushLock) {
                    this.flushPacketsStart = this.packetWrites.get(); // must be volatile and before canFlush = false
                    this.canFlush = false;
                }
            }

            public void enableAutomaticFlush() {
                synchronized (this.flushLock) {
                    this.canFlush = true;
                    if (this.packetWrites.get() != this.flushPacketsStart) { // must be after canFlush = true
                        this.flush(); // only make the flush call if we need to
                    }
                }
            }

            private final void flush() {
                if (this.channel.eventLoop().inEventLoop()) {
                    this.channel.flush();
                } else {
                    this.channel.eventLoop().execute(() -> {
                        this.channel.flush();
                    });
                }
            }
            // Paper end - allow controlled flushing
            // Paper start - packet limiter
            protected final Object PACKET_LIMIT_LOCK = new Object();
            protected final @Nullable io.papermc.paper.util.IntervalledCounter allPacketCounts = io.papermc.paper.configuration.GlobalConfiguration.get().packetLimiter.allPackets.isEnabled() ? new io.papermc.paper.util.IntervalledCounter(
                    (long)(io.papermc.paper.configuration.GlobalConfiguration.get().packetLimiter.allPackets.interval() * 1.0e9)
            ) : null;
            protected final java.util.Map<Class<? extends net.minecraft.network.protocol.Packet<?>>, io.papermc.paper.util.IntervalledCounter> packetSpecificLimits = new java.util.HashMap<>();

            private boolean stopReadingPackets;
            private void killForPacketSpam() {
                this.sendPacket(new ClientboundDisconnectPacket(io.papermc.paper.adventure.PaperAdventure.asVanilla(io.papermc.paper.configuration.GlobalConfiguration.get().packetLimiter.kickMessage)), PacketSendListener.thenRun(() -> {
                    this.disconnect(io.papermc.paper.adventure.PaperAdventure.asVanilla(io.papermc.paper.configuration.GlobalConfiguration.get().packetLimiter.kickMessage));
                }));
                this.setReadOnly();
                this.stopReadingPackets = true;
            }
            // Paper end - packet limiter
        """);
        source.insert("head Connection/setProtocol(ConnectionProtocol)", """
                protocol = state; // Paper
        """);
        source.insert("head Connection/exceptionCaught(ChannelHandlerContext, Throwable)", """
                // Paper start
                if (throwable instanceof io.netty.handler.codec.EncoderException && throwable.getCause() instanceof PacketEncoder.PacketTooLargeException packetTooLargeException) {
                    if (packetTooLargeException.getPacket().packetTooLarge(this)) {
                        return;
                    } else if (packetTooLargeException.getPacket().isSkippable()) {
                        Connection.LOGGER.debug("Skipping packet due to errors", throwable.getCause());
                        return;
                    } else {
                        throwable = throwable.getCause();
                    }
                }
                // Paper end
        """);
        source.insert("after Connection/exceptionCaught(ChannelHandlerContext, Throwable)/call isOpen", """
                        net.minecraft.server.level.ServerPlayer player = this.getPlayer(); // Paper
        """);
        source.insert("after Connection/exceptionCaught(ChannelHandlerContext, Throwable)/call debug [2/4]", """
                            if (player != null) player.quitReason = org.bukkit.event.player.PlayerQuitEvent.QuitReason.TIMED_OUT; // Paper
        """);
        source.insert("before Connection/exceptionCaught(ChannelHandlerContext, Throwable)/use flag", """
                            if (player != null) player.quitReason = org.bukkit.event.player.PlayerQuitEvent.QuitReason.ERRONEOUS_STATE; // Paper
        """);
        source.replace("before Connection/exceptionCaught(ChannelHandlerContext, Throwable)/call getServer", "tail Connection/exceptionCaught(ChannelHandlerContext, Throwable)", """
                if (net.minecraft.server.MinecraftServer.getServer().isDebugging()) io.papermc.paper.util.TraceUtil.printStackTrace(throwable); // Spigot // Paper
        """);
        source.insert("before Connection/channelRead0(ChannelHandlerContext, Packet<?>)/try", """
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
                                            this.killForPacketSpam();
                                            return;
                                    }
                                }
                            }
                        }
                    }
                    // Paper end - packet limiter
        """);
        source.insert("after Connection/setListener(PacketListener)", """
            // Paper start
            public @Nullable net.minecraft.server.level.ServerPlayer getPlayer() {
                if (packetListener instanceof net.minecraft.server.network.ServerGamePacketListenerImpl serverGamePacketListener) {
                    return serverGamePacketListener.player;
                } else {
                    return null;
                }
            }
            private static class InnerUtil { // Attempt to hide these methods from ProtocolLib so it doesn't accidently pick them up.
                private static java.util.List<Packet> buildExtraPackets(Packet packet) {
                    java.util.List<Packet> extra = packet.getExtraPackets();
                    if (extra == null || extra.isEmpty()) {
                        return null;
                    }
                    java.util.List<Packet> ret = new java.util.ArrayList<>(1 + extra.size());
                    buildExtraPackets0(extra, ret);
                    return ret;
                }

                private static void buildExtraPackets0(java.util.List<Packet> extraPackets, java.util.List<Packet> into) {
                    for (Packet extra : extraPackets) {
                        into.add(extra);
                        java.util.List<Packet> extraExtra = extra.getExtraPackets();
                        if (extraExtra != null && !extraExtra.isEmpty()) {
                            buildExtraPackets0(extraExtra, into);
                        }
                    }
                }
                // Paper start
                private static boolean canSendImmediate(Connection networkManager, Packet<?> packet) {
                    return networkManager.isPending || networkManager.protocol != ConnectionProtocol.PLAY ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundKeepAlivePacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundPlayerChatPacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundClearTitlesPacket ||
                        packet instanceof net.minecraft.network.protocol.game.ClientboundBossEventPacket;
                }
                // Paper end
            }
            // Paper end
        """);
        source.replace("head Connection/send(Packet<?>, PacketSendListener)", "after Connection/send(Packet<?>, PacketSendListener)/call sendPacket", """
                // Paper start - handle oversized packets better
                boolean connected = this.isConnected();
                if (!connected && !preparing) {
                    return; // Do nothing
                }
                packet.onPacketDispatch(getPlayer());
                if (connected && (InnerUtil.canSendImmediate(this, packet) || (
                    io.papermc.paper.util.MCUtil.isMainThread() && packet.isReady() && this.queue.isEmpty() &&
                    (packet.getExtraPackets() == null || packet.getExtraPackets().isEmpty())
                ))) {
                    this.sendPacket(packet, callbacks, null); // Paper
                    return;
                }
                // write the packets to the queue, then flush - antixray hooks there already
                java.util.List<Packet> extraPackets = InnerUtil.buildExtraPackets(packet);
                boolean hasExtraPackets = extraPackets != null && !extraPackets.isEmpty();
                if (!hasExtraPackets) {
                    this.queue.add(new Connection.PacketHolder(packet, callbacks));
        """);
        source.replace("Connection/send(Packet<?>, PacketSendListener)/call add", """
                    java.util.List<Connection.PacketHolder> packets = new java.util.ArrayList<>(1 + extraPackets.size());
                    packets.add(new Connection.PacketHolder(packet, null)); // delay the future listener until the end of the extra packets

                    for (int i = 0, len = extraPackets.size(); i < len;) {
                        Packet extra = extraPackets.get(i);
                        boolean end = ++i == len;
                        packets.add(new Connection.PacketHolder(extra, end ? callbacks : null)); // append listener to the end
                    }
                    this.queue.addAll(packets); // atomic
        """);
        source.replace("after Connection/send(Packet<?>, PacketSendListener)/if", "tail Connection/send(Packet<?>, PacketSendListener)", """
                this.flushQueue();
                // Paper end
        """);
        source.insert("head Connection/sendPacket(Packet<?>, PacketSendListener)", """
                // Paper start - add flush parameter
                this.sendPacket(packet, callbacks, Boolean.TRUE);
            }
            private void sendPacket(Packet<?> packet, @Nullable PacketSendListener callbacks, Boolean flushConditional) {
                this.packetWrites.getAndIncrement(); // must be befeore using canFlush
                boolean effectiveFlush = flushConditional == null ? this.canFlush : flushConditional.booleanValue();
                final boolean flush = effectiveFlush || packet instanceof net.minecraft.network.protocol.game.ClientboundKeepAlivePacket || packet instanceof ClientboundDisconnectPacket; // no delay for certain packets
                // Paper end - add flush parameter
        """);
        source.replace("after Connection/sendPacket(Packet<?>, PacketSendListener)/call inEventLoop", "tail Connection/sendPacket(Packet<?>, PacketSendListener)/block [4/6]", """
                    this.doSendPacket(packet, callbacks, enumprotocol, enumprotocol1, flush); // Paper
        """);
        source.insert("before Connection/sendPacket(Packet<?>, PacketSendListener)/call execute", """
                    // Paper start - optimise packets that are not flushed
                    // note: since the type is not dynamic here, we need to actually copy the old executor code
                    // into two branches. On conflict, just re-copy - no changes were made inside the executor code.
                    if (!flush) {
                        AbstractEventExecutor.LazyRunnable run = () -> {
                            this.doSendPacket(packet, callbacks, enumprotocol, enumprotocol1, flush); // Paper - add flush parameter
                        };
                        this.channel.eventLoop().execute(run);
                    } else { // Paper end - optimise packets that are not flushed
        """);
        source.replace("after Connection/sendPacket(Packet<?>, PacketSendListener)/access execute", "tail Connection/sendPacket(Packet<?>, PacketSendListener)/block [6/6]", """
                        this.doSendPacket(packet, callbacks, enumprotocol, enumprotocol1, flush); // Paper - add flush parameter // Paper - diff on change
        """);
        source.insert("after Connection/sendPacket(Packet<?>, PacketSendListener)/call execute", """
                    } // Paper
        """);
        source.insert("head Connection/doSendPacket(Packet<?>, PacketSendListener, ConnectionProtocol, ConnectionProtocol)", """
                // Paper start - add flush parameter
                this.doSendPacket(packet, callbacks, packetState, currentState, true);
            }
            private void doSendPacket(Packet<?> packet, @Nullable PacketSendListener callbacks, ConnectionProtocol packetState, ConnectionProtocol currentState, boolean flush) {
                // Paper end - add flush parameter
        """);
        source.replace("Connection/doSendPacket(Packet<?>, PacketSendListener, ConnectionProtocol, ConnectionProtocol)/channelfuture", """
                // Paper start
                net.minecraft.server.level.ServerPlayer player = getPlayer();
                if (!isConnected()) {
                    packet.onPacketDispatchFinish(player, null);
                    return;
                }

                try {
                    // Paper end
                ChannelFuture channelfuture = flush ? this.channel.writeAndFlush(packet) : this.channel.write(packet); // Paper - add flush parameter
        """);
        source.insert("after Connection/doSendPacket(Packet<?>, PacketSendListener, ConnectionProtocol, ConnectionProtocol)/if [2/4]", """
                // Paper start
                if (packet.hasFinishListener()) {
                    channelfuture.addListener((ChannelFutureListener) channelFuture -> packet.onPacketDispatchFinish(player, channelFuture));
                }
                // Paper end
        """);
        source.insert("tail Connection/doSendPacket(Packet<?>, PacketSendListener, ConnectionProtocol, ConnectionProtocol)", """
                // Paper start
                } catch (Exception e) {
                    LOGGER.error("NetworkException: " + player, e);
                    disconnect(Component.translatable("disconnect.genericReason", "Internal Exception: " + e.getMessage()));
                    packet.onPacketDispatchFinish(player, null);
                }
                // Paper end
        """);
        source.replace("before Connection/flushQueue()", "before Connection/flushQueue()/synchronized", """
            // Paper start - rewrite this to be safer if ran off main thread
            private boolean flushQueue() { // void -> boolean
                if (!isConnected()) {
                    return true;
                }
                if (io.papermc.paper.util.MCUtil.isMainThread()) {
                    return processQueue();
                } else if (isPending) {
                    // Should only happen during login/status stages
        """);
        source.replace("before Connection/flushQueue()/networkmanager_queuedpacket", "tail Connection/flushQueue()/block [3/4]", """
                        return this.processQueue();
        """);
        source.insert("tail Connection/flushQueue()", """
                return false;
        """);
        source.insert("after Connection/flushQueue()", """
            private boolean processQueue() {
                try { // Paper - add pending task queue
                if (this.queue.isEmpty()) return true;
                // Paper start - make only one flush call per sendPacketQueue() call
                final boolean needsFlush = this.canFlush;
                boolean hasWrotePacket = false;
                // Paper end - make only one flush call per sendPacketQueue() call
                // If we are on main, we are safe here in that nothing else should be processing queue off main anymore
                // But if we are not on main due to login/status, the parent is synchronized on packetQueue
                java.util.Iterator<PacketHolder> iterator = this.queue.iterator();
                while (iterator.hasNext()) {
                    PacketHolder queued = iterator.next(); // poll -> peek
        """);
        source.insert("before Connection/tick()", """
                    // Fix NPE (Spigot bug caused by handleDisconnection())
                    if (false && queued == null) { // Paper - diff on change, this logic is redundant: iterator guarantees ret of an element - on change, hook the flush logic here
                        return true;
                    }

                    // Paper start - checking isConsumed flag and skipping packet sending
                    if (queued.isConsumed()) {
                        continue;
                    }
                    // Paper end - checking isConsumed flag and skipping packet sending

                    Packet<?> packet = queued.packet;
                    if (!packet.isReady()) {
                        // Paper start - make only one flush call per sendPacketQueue() call
                        if (hasWrotePacket && (needsFlush || this.canFlush)) {
                            this.flush();
                        }
                        // Paper end - make only one flush call per sendPacketQueue() call
                        return false;
                    } else {
                        iterator.remove();
                        if (queued.tryMarkConsumed()) { // Paper - try to mark isConsumed flag for de-duplicating packet
                            this.sendPacket(packet, queued.listener, (!iterator.hasNext() && (needsFlush || this.canFlush)) ? Boolean.TRUE : Boolean.FALSE); // Paper - make only one flush call per sendPacketQueue() call
                            hasWrotePacket = true; // Paper - make only one flush call per sendPacketQueue() call
                        }
                    }
                }
                return true;
                } finally { // Paper start - add pending task queue
                    Runnable r;
                    while ((r = this.pendingTasks.poll()) != null) {
                        this.channel.eventLoop().execute(r);
                    }
                } // Paper end - add pending task queue
            }
            // Paper end

            private static final int MAX_PER_TICK = io.papermc.paper.configuration.GlobalConfiguration.get().misc.maxJoinsPerTick; // Paper
            private static int joinAttemptsThisTick; // Paper
            private static int currTick; // Paper
        """);
        source.insert("after Connection/tick()/call flushQueue", """
                // Paper start
                if (Connection.currTick != net.minecraft.server.MinecraftServer.currentTick) {
                    Connection.currTick = net.minecraft.server.MinecraftServer.currentTick;
                    Connection.joinAttemptsThisTick = 0;
                }
                // Paper end
        """);
        source.insert("before Connection/tick()/call tick", """
                    // Paper start - limit the number of joins which can be processed each tick
                    if (!(this.packetListener instanceof net.minecraft.server.network.ServerLoginPacketListenerImpl loginPacketListener)
                        || loginPacketListener.state != net.minecraft.server.network.ServerLoginPacketListenerImpl.State.READY_TO_ACCEPT
                        || Connection.joinAttemptsThisTick++ < MAX_PER_TICK) {
                    // Paper start - detailed watchdog information
                    net.minecraft.network.protocol.PacketUtils.packetProcessing.push(this.packetListener);
                    try { // Paper end - detailed watchdog information
        """);
        source.insert("after Connection/tick()/call tick", """
                    } finally { // Paper start - detailed watchdog information
                        net.minecraft.network.protocol.PacketUtils.packetProcessing.pop();
                    } // Paper end - detailed watchdog information
                    }
                    // Paper end
        """);
        source.replace("Connection/tick()/call flush", """
                    if (enableExplicitFlush) this.channel.eventLoop().execute(() -> this.channel.flush()); // Paper - we don't need to explicit flush here, but allow opt in incase issues are found to a better version
        """);
        source.insert("before Connection/disconnect(Component)", """
            // Paper start
            public void clearPacketQueue() {
                net.minecraft.server.level.ServerPlayer player = getPlayer();
                queue.forEach(queuedPacket -> {
                    Packet<?> packet = queuedPacket.packet;
                    if (packet.hasFinishListener()) {
                        packet.onPacketDispatchFinish(player, null);
                    }
                });
                queue.clear();
            }
            // Paper end
        """);
        source.insert("after Connection/disconnect(Component)/boolean_literal", """
                clearPacketQueue(); // Paper
        """);
        source.replace("before Connection/setEncryptionKey(Cipher, Cipher)", "tail Connection/setEncryptionKey(Cipher, Cipher)", """
            // Paper start
        //    public void setEncryptionKey(Cipher decryptionCipher, Cipher encryptionCipher) {
        //        this.encrypted = true;
        //        this.channel.pipeline().addBefore("splitter", "decrypt", new CipherDecoder(decryptionCipher));
        //        this.channel.pipeline().addBefore("prepender", "encrypt", new CipherEncoder(encryptionCipher));
        //    }

            public void setupEncryption(javax.crypto.SecretKey key) throws net.minecraft.util.CryptException {
                if (!this.encrypted) {
                    try {
                        com.velocitypowered.natives.encryption.VelocityCipher decryption = com.velocitypowered.natives.util.Natives.cipher.get().forDecryption(key);
                        com.velocitypowered.natives.encryption.VelocityCipher encryption = com.velocitypowered.natives.util.Natives.cipher.get().forEncryption(key);

                        this.encrypted = true;
                        this.channel.pipeline().addBefore("splitter", "decrypt", new CipherDecoder(decryption));
                        this.channel.pipeline().addBefore("prepender", "encrypt", new CipherEncoder(encryption));
                    } catch (java.security.GeneralSecurityException e) {
                        throw new net.minecraft.util.CryptException(e);
                    }
                }
        """);
        source.insert("after Connection/setEncryptionKey(Cipher, Cipher)", """
            // Paper end
        """);
        source.insert("after Connection/setupCompression(int, boolean)/int_literal", """
                    com.velocitypowered.natives.compression.VelocityCompressor compressor = com.velocitypowered.natives.util.Natives.compress.get().create(-1); // Paper
        """);
        source.replace("Connection/setupCompression(int, boolean)/new CompressionDecoder", """
                        this.channel.pipeline().addBefore("decoder", "decompress", new CompressionDecoder(compressor, compressionThreshold, rejectsBadPackets)); // Paper
        """);
        source.replace("Connection/setupCompression(int, boolean)/new CompressionEncoder", """
                        this.channel.pipeline().addBefore("encoder", "compress", new CompressionEncoder(compressor, compressionThreshold)); // Paper
        """);
        source.insert("after Connection/setupCompression(int, boolean)/if [3/5]", """
                    this.channel.pipeline().fireUserEventTriggered(io.papermc.paper.network.ConnectionEvent.COMPRESSION_THRESHOLD_SET); // Paper
        """);
        source.insert("after Connection/setupCompression(int, boolean)/if [5/5]", """
                    this.channel.pipeline().fireUserEventTriggered(io.papermc.paper.network.ConnectionEvent.COMPRESSION_DISABLED); // Paper
        """);
        source.replace("Connection/handleDisconnection()/call warn", """
                        //Connection.LOGGER.warn("handleDisconnection() called twice"); // Paper - Do not log useless message
        """);
        source.replace("Connection/handleDisconnection()/call clear", """
                        clearPacketQueue(); // Paper
                        // Paper start - Add PlayerConnectionCloseEvent
                        final PacketListener packetListener = this.getPacketListener();
                        if (packetListener instanceof net.minecraft.server.network.ServerGamePacketListenerImpl) {
                            /* Player was logged in */
                            final net.minecraft.server.network.ServerGamePacketListenerImpl playerConnection = (net.minecraft.server.network.ServerGamePacketListenerImpl) packetListener;
                            new com.destroystokyo.paper.event.player.PlayerConnectionCloseEvent(playerConnection.player.getUUID(),
                                playerConnection.player.getScoreboardName(), ((java.net.InetSocketAddress)address).getAddress(), false).callEvent();
                        } else if (packetListener instanceof net.minecraft.server.network.ServerLoginPacketListenerImpl) {
                            /* Player is login stage */
                            final net.minecraft.server.network.ServerLoginPacketListenerImpl loginListener = (net.minecraft.server.network.ServerLoginPacketListenerImpl) packetListener;
                            switch (loginListener.state) {
                                case READY_TO_ACCEPT:
                                case DELAY_ACCEPT:
                                case ACCEPTED:
                                    final com.mojang.authlib.GameProfile profile = loginListener.gameProfile; /* Should be non-null at this stage */
                                    new com.destroystokyo.paper.event.player.PlayerConnectionCloseEvent(profile.getId(), profile.getName(),
                                        ((java.net.InetSocketAddress)address).getAddress(), false).callEvent();
                            }
                        }
                        // Paper end
        """);
        source.insert("before Connection/PacketHolder/<init>(Packet<?>, PacketSendListener)", """
                // Paper start - isConsumed flag for the connection
                private java.util.concurrent.atomic.AtomicBoolean isConsumed = new java.util.concurrent.atomic.AtomicBoolean(false);

                public boolean tryMarkConsumed() {
                    return isConsumed.compareAndSet(false, true);
                }

                public boolean isConsumed() {
                    return isConsumed.get();
                }
                // Paper end - isConsumed flag for the connection

        """);
    }
}
