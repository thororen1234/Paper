package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Connection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access login", """
        import net.minecraft.server.MinecraftServer;
        """);
        source.insert("before Connection", """

        import io.netty.util.concurrent.AbstractEventExecutor; // Paper
        """);
        //? if >= 1.18.2 {
        source.replace("Connection/new NioEventLoopGroup", """
                return new NioEventLoopGroup(0, (new ThreadFactoryBuilder()).setNameFormat("Netty Client IO #%d").setDaemon(true).setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(LOGGER)).build()); // Paper
        """);
        source.replace("Connection/new EpollEventLoopGroup", """
                return new EpollEventLoopGroup(0, (new ThreadFactoryBuilder()).setNameFormat("Netty Epoll Client IO #%d").setDaemon(true).setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(LOGGER)).build()); // Paper
        """);
        source.replace("Connection/new DefaultEventLoopGroup", """
                return new DefaultEventLoopGroup(0, (new ThreadFactoryBuilder()).setNameFormat("Netty Local Client IO #%d").setDaemon(true).setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(LOGGER)).build()); // Paper
        """);
        //?}
        source.insert("after Connection/handlingFault", """
            // Paper start - NetworkClient implementation
            public int protocolVersion;
            public java.net.InetSocketAddress virtualHost;
            private static boolean enableExplicitFlush = Boolean.getBoolean("paper.explicit-flush");
            // Optimize network
            public boolean isPending = true;
            public boolean queueImmunity = false;
            public ConnectionProtocol protocol;
            // Paper end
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
            protected final io.papermc.paper.util.IntervalledCounter allPacketCounts = com.destroystokyo.paper.PaperConfig.allPacketsLimit != null ? new io.papermc.paper.util.IntervalledCounter(
                    (long)(com.destroystokyo.paper.PaperConfig.allPacketsLimit.packetLimitInterval * 1.0e9)
            ) : null;
            protected final java.util.Map<Class<? extends net.minecraft.network.protocol.Packet<?>>, io.papermc.paper.util.IntervalledCounter> packetSpecificLimits = new java.util.HashMap<>();

            private boolean stopReadingPackets;
            private void killForPacketSpam() {
                this.sendPacket(new ClientboundDisconnectPacket(org.bukkit.craftbukkit.util.CraftChatMessage.fromString(com.destroystokyo.paper.PaperConfig.kickMessage, true)[0]), (future) -> {
                    this.disconnect(org.bukkit.craftbukkit.util.CraftChatMessage.fromString(com.destroystokyo.paper.PaperConfig.kickMessage, true)[0]);
                });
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
                if (throwable instanceof io.netty.handler.codec.EncoderException && throwable.getCause() instanceof PacketEncoder.PacketTooLargeException) {
                    if (((PacketEncoder.PacketTooLargeException) throwable.getCause()).getPacket().packetTooLarge(this)) {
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
        source.insert("before Connection/channelRead0(ChannelHandlerContext, Packet<?>)/try", """
                    // Paper start - packet limiter
                    if (this.stopReadingPackets) {
                        return;
                    }
                    if (this.allPacketCounts != null ||
                            com.destroystokyo.paper.PaperConfig.packetSpecificLimits.containsKey(packet.getClass())) {
                        long time = System.nanoTime();
                        synchronized (PACKET_LIMIT_LOCK) {
                            if (this.allPacketCounts != null) {
                                this.allPacketCounts.updateAndAdd(1, time);
                                if (this.allPacketCounts.getRate() >= com.destroystokyo.paper.PaperConfig.allPacketsLimit.maxPacketRate) {
                                    this.killForPacketSpam();
                                    return;
                                }
                            }

                            for (Class<?> check = packet.getClass(); check != Object.class; check = check.getSuperclass()) {
                                com.destroystokyo.paper.PaperConfig.PacketLimit packetSpecificLimit =
                                    com.destroystokyo.paper.PaperConfig.packetSpecificLimits.get(check);
                                if (packetSpecificLimit == null) {
                                    continue;
                                }
                                io.papermc.paper.util.IntervalledCounter counter = this.packetSpecificLimits.computeIfAbsent((Class)check, (clazz) -> {
                                    return new io.papermc.paper.util.IntervalledCounter((long)(packetSpecificLimit.packetLimitInterval * 1.0e9));
                                });
                                counter.updateAndAdd(1, time);
                                if (counter.getRate() >= packetSpecificLimit.maxPacketRate) {
                                    switch (packetSpecificLimit.violateAction) {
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
            public net.minecraft.server.level.ServerPlayer getPlayer() {
                if (packetListener instanceof ServerGamePacketListenerImpl) {
                    return ((ServerGamePacketListenerImpl) packetListener).player;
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
                        packet instanceof net.minecraft.network.protocol.game.ClientboundChatPacket ||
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
        source.replace("head Connection/send(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)", "after Connection/send(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/call sendPacket", """
                // Paper start - handle oversized packets better
                boolean connected = this.isConnected();
                if (!connected && !preparing) {
                    return; // Do nothing
                }
                packet.onPacketDispatch(getPlayer());
                if (connected && (InnerUtil.canSendImmediate(this, packet) || (
                    net.minecraft.server.MCUtil.isMainThread() && packet.isReady() && this.queue.isEmpty() &&
                    (packet.getExtraPackets() == null || packet.getExtraPackets().isEmpty())
                ))) {
                    this.writePacket(packet, callback, null); // Paper
                    return;
                }
                // write the packets to the queue, then flush - antixray hooks there already
                java.util.List<Packet> extraPackets = InnerUtil.buildExtraPackets(packet);
                boolean hasExtraPackets = extraPackets != null && !extraPackets.isEmpty();
                if (!hasExtraPackets) {
                    this.queue.add(new Connection.PacketHolder(packet, callback));
        """);
        source.replace("Connection/send(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/call add", """
                    java.util.List<Connection.PacketHolder> packets = new java.util.ArrayList<>(1 + extraPackets.size());
                    packets.add(new Connection.PacketHolder(packet, null)); // delay the future listener until the end of the extra packets

                    for (int i = 0, len = extraPackets.size(); i < len;) {
                        Packet extra = extraPackets.get(i);
                        boolean end = ++i == len;
                        packets.add(new Connection.PacketHolder(extra, end ? callback : null)); // append listener to the end
                    }
                    this.queue.addAll(packets); // atomic
        """);
        source.replace("after Connection/send(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/if", "tail Connection/send(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)", """
                this.flushQueue();
                // Paper end
        """);
        source.insert("head Connection/sendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)", """
                // Paper start - add flush parameter
                this.writePacket(packet, callback, Boolean.TRUE);
            }
            private void writePacket(Packet<?> packet, @Nullable GenericFutureListener<? extends Future<? super Void>> callback, Boolean flushConditional) {
                this.packetWrites.getAndIncrement(); // must be befeore using canFlush
                boolean effectiveFlush = flushConditional == null ? this.canFlush : flushConditional.booleanValue();
                final boolean flush = effectiveFlush || packet instanceof net.minecraft.network.protocol.game.ClientboundKeepAlivePacket || packet instanceof ClientboundDisconnectPacket; // no delay for certain packets
                // Paper end - add flush parameter
        """);
        source.replace("after Connection/sendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/call inEventLoop", "tail Connection/sendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/block [3/5]", """
                    this.doSendPacket(packet, callback, enumprotocol, enumprotocol1, flush); // Paper - add flush parameter
        """);
        source.insert("before Connection/sendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/call execute", """
                    // Paper start - optimise packets that are not flushed
                    // note: since the type is not dynamic here, we need to actually copy the old executor code
                    // into two branches. On conflict, just re-copy - no changes were made inside the executor code.
                    if (!flush) {
                        AbstractEventExecutor.LazyRunnable run = () -> {
                            this.doSendPacket(packet, callback, enumprotocol, enumprotocol1, flush); // Paper - add flush parameter
                        };
                        this.channel.eventLoop().execute(run);
                    } else { // Paper end - optimise packets that are not flushed
        """);
        source.replace("after Connection/sendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/access execute", "tail Connection/sendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/block [5/5]", """
                        this.doSendPacket(packet, callback, enumprotocol, enumprotocol1, flush); // Paper - add flush parameter // Paper - diff on change
        """);
        source.insert("after Connection/sendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/call execute", """
                    } // Paper
        """);
        source.insert("head Connection/doSendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>, ConnectionProtocol, ConnectionProtocol)",
        //? if >= 1.18.2 {
            """
                // Paper start - add flush parameter
                this.doSendPacket(packet, callback, packetState, currentState, true);
            }
            private void doSendPacket(Packet<?> packet, @Nullable GenericFutureListener<? extends Future<? super Void>> callback, ConnectionProtocol packetState, ConnectionProtocol currentState, boolean flush) {
                // Paper end - add flush parameter
        """);
        //?} else {
        /*    """
                // Paper start - add flush parameter
                this.doSendPacket(packet, callback, enumprotocol, enumprotocol1, true);
            }
            private void doSendPacket(Packet<?> packet, @Nullable GenericFutureListener<? extends Future<? super Void>> callback, ConnectionProtocol enumprotocol, ConnectionProtocol enumprotocol1, boolean flush) {
                // Paper end - add flush parameter
        """);
        *///?}
        source.replace("Connection/doSendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>, ConnectionProtocol, ConnectionProtocol)/channelfuture", """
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
        source.insert("after Connection/doSendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>, ConnectionProtocol, ConnectionProtocol)/if [2/2]", """
                // Paper start
                if (packet.hasFinishListener()) {
                    channelfuture.addListener((ChannelFutureListener) channelFuture -> packet.onPacketDispatchFinish(player, channelFuture));
                }
                // Paper end
        """);
        source.insert("tail Connection/doSendPacket(Packet<?>, GenericFutureListener<? extends Future<? super Void>>, ConnectionProtocol, ConnectionProtocol)", """
                // Paper start
                } catch (Exception e) {
                    LOGGER.error("NetworkException: " + player, e);
                    disconnect(new net.minecraft.network.chat.TranslatableComponent("disconnect.genericReason", "Internal Exception: " + e.getMessage()));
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
                if (net.minecraft.server.MCUtil.isMainThread()) {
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
                        this.writePacket(packet, queued.listener, (!iterator.hasNext() && (needsFlush || this.canFlush)) ? Boolean.TRUE : Boolean.FALSE); // Paper - make only one flush call per sendPacketQueue() call
                        hasWrotePacket = true; // Paper - make only one flush call per sendPacketQueue() call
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

            private static final int MAX_PER_TICK = com.destroystokyo.paper.PaperConfig.maxJoinsPerTick; // Paper
            private static int joinAttemptsThisTick; // Paper
            private static int currTick; // Paper
        """);
        source.insert("after Connection/tick()/call flushQueue", """
                // Paper start
                if (currTick != MinecraftServer.currentTick) {
                    currTick = MinecraftServer.currentTick;
                    joinAttemptsThisTick = 0;
                }
                // Paper end
        """);
        source.insert("head Connection/tick()/block [2/6]", """
                    if ( ((ServerLoginPacketListenerImpl) this.packetListener).state != ServerLoginPacketListenerImpl.State.READY_TO_ACCEPT // Paper
                             || (joinAttemptsThisTick++ < MAX_PER_TICK)) { // Paper - limit the number of joins which can be processed each tick
        """);
        source.insert("tail Connection/tick()/block [2/6]", """
                    } // Paper
        """);
        source.insert("head Connection/tick()/block [3/6]", """
                    // Paper start - detailed watchdog information
                    net.minecraft.network.protocol.PacketUtils.packetProcessing.push(this.packetListener);
                    try {
                    // Paper end - detailed watchdog information
        """);
        source.insert("tail Connection/tick()/block [3/6]", """
                    } finally { // Paper start - detailed watchdog information
                        net.minecraft.network.protocol.PacketUtils.packetProcessing.pop();
                    } // Paper start - detailed watchdog information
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
        source.replace("Connection/handleDisconnection()/call warn", """
                        //Connection.LOGGER.warn("handleDisconnection() called twice"); // Paper - Do not log useless message
        """);
        source.replace("Connection/handleDisconnection()/call clear",
        //? if >= 1.18.2 {
            """
                        clearPacketQueue(); // Paper
                        // Paper start - Add PlayerConnectionCloseEvent
                        final PacketListener packetListener = this.getPacketListener();
                        if (packetListener instanceof ServerGamePacketListenerImpl) {
                            /* Player was logged in */
                            final ServerGamePacketListenerImpl playerConnection = (ServerGamePacketListenerImpl) packetListener;
                            new com.destroystokyo.paper.event.player.PlayerConnectionCloseEvent(playerConnection.player.getUUID(),
                                playerConnection.player.getScoreboardName(), ((java.net.InetSocketAddress)address).getAddress(), false).callEvent();
                        } else if (packetListener instanceof ServerLoginPacketListenerImpl) {
                            /* Player is login stage */
                            final ServerLoginPacketListenerImpl loginListener = (ServerLoginPacketListenerImpl) packetListener;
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
        //?} else {
        /*    """
                        clearPacketQueue(); // Paper
                        // Paper start - Add PlayerConnectionCloseEvent
                        final PacketListener packetListener = this.getPacketListener();
                        if (packetListener instanceof ServerGamePacketListenerImpl) {
                            /^ Player was logged in ^/
                            final ServerGamePacketListenerImpl playerConnection = (ServerGamePacketListenerImpl) packetListener;
                            new com.destroystokyo.paper.event.player.PlayerConnectionCloseEvent(playerConnection.player.getUUID(),
                                playerConnection.player.getScoreboardName(), ((java.net.InetSocketAddress)address).getAddress(), false).callEvent();
                        } else if (packetListener instanceof ServerLoginPacketListenerImpl) {
                            /^ Player is login stage ^/
                            final ServerLoginPacketListenerImpl loginListener = (ServerLoginPacketListenerImpl) packetListener;
                            switch (loginListener.state) {
                                case READY_TO_ACCEPT:
                                case DELAY_ACCEPT:
                                case ACCEPTED:
                                    final com.mojang.authlib.GameProfile profile = loginListener.getGameProfile(); /^ Should be non-null at this stage ^/
                                    new com.destroystokyo.paper.event.player.PlayerConnectionCloseEvent(profile.getId(), profile.getName(),
                                        ((java.net.InetSocketAddress)address).getAddress(), false).callEvent();
                            }
                        }
                        // Paper end
        """);
        *///?}
        source.insert("head Connection/getRawAddress()/block", """
                // Paper start - this can be nullable in the case of a Unix domain socket, so if it is, fake something
                if (this.channel.remoteAddress() == null) {
                    return new java.net.InetSocketAddress(java.net.InetAddress.getLoopbackAddress(), 0);
                }
                // Paper end
        """);
    }
}
