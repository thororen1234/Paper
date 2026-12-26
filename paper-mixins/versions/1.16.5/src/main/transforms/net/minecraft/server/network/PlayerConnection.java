package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerConnection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import com.destroystokyo.paper.PaperConfig;
        """);
        source.insert("before access Future", """
        import io.netty.buffer.Unpooled;
        """);
        source.insert("after access NetworkManager", """
        import net.minecraft.network.PacketDataSerializer;
        """);
        source.insert("before access Blocks", """
        import net.minecraft.world.level.block.BlockSign;
        """);
        source.insert("before PlayerConnection", """
        // CraftBukkit start
        import io.papermc.paper.adventure.ChatProcessor; // Paper
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        import java.util.concurrent.ExecutionException;
        import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;
        import net.minecraft.network.protocol.game.PacketPlayOutAttachEntity;
        import net.minecraft.network.protocol.game.PacketPlayOutEntityMetadata;
        import net.minecraft.network.protocol.game.PacketPlayOutSpawnEntityLiving;
        import net.minecraft.network.protocol.game.PacketPlayOutSpawnPosition;
        import net.minecraft.util.MathHelper;
        import net.minecraft.world.entity.EntityInsentient;
        import net.minecraft.world.entity.animal.EntityFish;
        import net.minecraft.world.inventory.InventoryClickType;
        import net.minecraft.world.item.crafting.IRecipe;
        import net.minecraft.world.level.RayTrace;
        import net.minecraft.world.phys.MovingObjectPosition;
        import org.bukkit.Bukkit; // Paper
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.entity.CraftPlayer;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.craftbukkit.util.CraftChatMessage;
        import org.bukkit.craftbukkit.util.CraftMagicNumbers;
        import org.bukkit.craftbukkit.util.LazyPlayerSet;
        import org.bukkit.craftbukkit.util.Waitable;
        import org.bukkit.entity.Player;
        import org.bukkit.event.Event;
        import org.bukkit.event.block.Action;
        import org.bukkit.event.block.SignChangeEvent;
        import org.bukkit.event.inventory.ClickType;
        import org.bukkit.event.inventory.CraftItemEvent;
        import org.bukkit.event.inventory.InventoryAction;
        import org.bukkit.event.inventory.InventoryClickEvent;
        import org.bukkit.event.inventory.InventoryCloseEvent; // Paper
        import org.bukkit.event.inventory.InventoryCreativeEvent;
        import org.bukkit.event.inventory.InventoryType.SlotType;
        import org.bukkit.event.inventory.SmithItemEvent;
        import org.bukkit.event.player.AsyncPlayerChatEvent;
        import org.bukkit.event.player.PlayerAnimationEvent;
        import org.bukkit.event.player.PlayerChatEvent;
        import org.bukkit.event.player.PlayerCommandPreprocessEvent;
        import org.bukkit.event.player.PlayerInteractAtEntityEvent;
        import org.bukkit.event.player.PlayerInteractEntityEvent;
        import org.bukkit.event.player.PlayerItemHeldEvent;
        import org.bukkit.event.player.PlayerKickEvent;
        import org.bukkit.event.player.PlayerMoveEvent;
        import org.bukkit.event.player.PlayerResourcePackStatusEvent;
        import org.bukkit.event.player.PlayerSwapHandItemsEvent;
        import org.bukkit.event.player.PlayerTeleportEvent;
        import org.bukkit.event.player.PlayerToggleFlightEvent;
        import org.bukkit.event.player.PlayerToggleSneakEvent;
        import org.bukkit.event.player.PlayerToggleSprintEvent;
        import org.bukkit.inventory.CraftingInventory;
        import org.bukkit.inventory.EquipmentSlot;
        import org.bukkit.inventory.InventoryView;
        import org.bukkit.inventory.SmithingInventory;
        import org.bukkit.util.NumberConversions;
        import co.aikar.timings.MinecraftTimings; // Paper
        // CraftBukkit end

        """);
        source.insert("before PlayerConnection/player", """
            public Runnable playerJoinReady; // Paper
        """);
        source.replace("after PlayerConnection/e", "before PlayerConnection/j", """
            private long lastKeepAlive = SystemUtils.getMonotonicMillis(); private void setLastPing(long lastPing) { this.lastKeepAlive = lastPing;}; private long getLastPing() { return this.lastKeepAlive;}; // Paper - OBFHELPER
            private boolean awaitingKeepAlive; private void setPendingPing(boolean isPending) { this.awaitingKeepAlive = isPending;}; private boolean isPendingPing() { return this.awaitingKeepAlive;}; // Paper - OBFHELPER
            private long h; private void setKeepAliveID(long keepAliveID) { this.h = keepAliveID;}; private long getKeepAliveID() {return this.h; };  // Paper - OBFHELPER
            // CraftBukkit start - multithreaded fields
            private volatile int chatThrottle;
            private static final AtomicIntegerFieldUpdater chatSpamField = AtomicIntegerFieldUpdater.newUpdater(PlayerConnection.class, "chatThrottle");
            private final java.util.concurrent.atomic.AtomicInteger tabSpamLimiter = new java.util.concurrent.atomic.AtomicInteger(); // Paper - configurable tab spam limits
            private final java.util.concurrent.atomic.AtomicInteger recipeSpamPackets =  new java.util.concurrent.atomic.AtomicInteger(); // Paper - auto recipe limit
            // CraftBukkit end
        """);
        source.insert("after PlayerConnection/processedMovePackets", """
            private static final int MAX_SIGN_LINE_LENGTH = Integer.getInteger("Paper.maxSignLength", 80);
            private static final long KEEPALIVE_LIMIT = Long.getLong("paper.playerconnection.keepalive", 30) * 1000; // Paper - provide property to set keepalive limit

            private String clientBrandName = null; // Paper - Brand name
        """);
        source.insert("tail PlayerConnection/<init>(MinecraftServer, NetworkManager, EntityPlayer)", """
                // CraftBukkit start - add fields and methods
                this.server = minecraftserver.server;
        """);
        source.insert("before PlayerConnection/tick()", """
            private final org.bukkit.craftbukkit.CraftServer server;
            public boolean processedDisconnect;
            private int lastTick = MinecraftServer.currentTick;
            private int allowedPlayerTicks = 1;
            private int lastDropTick = MinecraftServer.currentTick;
            private int lastBookTick  = MinecraftServer.currentTick;
            private int dropCount = 0;
            private static final int SURVIVAL_PLACE_DISTANCE_SQUARED = 6 * 6;
            private static final int CREATIVE_PLACE_DISTANCE_SQUARED = 7 * 7;

            // Get position of last block hit for BlockDamageLevel.STOPPED
            private double lastPosX = Double.MAX_VALUE;
            private double lastPosY = Double.MAX_VALUE;
            private double lastPosZ = Double.MAX_VALUE;
            private float lastPitch = Float.MAX_VALUE;
            private float lastYaw = Float.MAX_VALUE;
            private boolean justTeleported = false;
            private boolean hasMoved; // Spigot

            public CraftPlayer getPlayer() {
                return (this.player == null) ? null : (CraftPlayer) this.player.getBukkitEntity();
            }
            // CraftBukkit end

        """);
        source.insert("head PlayerConnection/tick()", """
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
        source.replace("after PlayerConnection/tick()/call warn [1/2]", "before PlayerConnection/tick()/return [1/2]", """
                        this.disconnect(com.destroystokyo.paper.PaperConfig.flyingKickPlayerMessage, org.bukkit.event.player.PlayerKickEvent.Cause.FLYING_PLAYER); // Paper - use configurable kick message & kick event cause
        """);
        source.replace("after PlayerConnection/tick()/call warn [2/2]", "before PlayerConnection/tick()/return [2/2]", """
                            this.disconnect(com.destroystokyo.paper.PaperConfig.flyingKickVehicleMessage, org.bukkit.event.player.PlayerKickEvent.Cause.FLYING_VEHICLE); // Paper - use configurable kick message & kick event cause
        """);
        source.replace("tail PlayerConnection/tick()/block [9/15]", "after PlayerConnection/tick()/if [3/10]", """
                }} // Paper - end if (valid)
        """);
        source.replace("PlayerConnection/tick()/i", """
                // Paper Start - give clients a longer time to respond to pings as per pre 1.12.2 timings
                // This should effectively place the keepalive handling back to "as it was" before 1.12.2
                long currentTime = SystemUtils.getMonotonicMillis();
                long elapsedTime = currentTime - this.getLastPing();
        """);
        source.replace("before PlayerConnection/tick()/greater_than_equal", "after PlayerConnection/tick()/call sendPacket", """
                if (this.isPendingPing()) {
                    if (!this.processedDisconnect && elapsedTime >= KEEPALIVE_LIMIT) { // check keepalive limit, don't fire if already disconnected
                        PlayerConnection.LOGGER.warn("{} was kicked due to keepalive timeout!", this.player.getName()); // more info
                        this.disconnect(new ChatMessage("disconnect.timeout", new Object[0]), org.bukkit.event.player.PlayerKickEvent.Cause.TIMEOUT); // Paper - kick event cause
                    }
                } else {
                    if (elapsedTime >= 15000L) { // 15 seconds
                        this.setPendingPing(true);
                        this.setLastPing(currentTime);
                        this.setKeepAliveID(currentTime);
                        this.sendPacket(new PacketPlayOutKeepAlive(this.getKeepAliveID()));
        """);
        source.insert("after PlayerConnection/tick()/if [6/10]", """
                // Paper end
        """);
        source.insert("after PlayerConnection/tick()/call exit", """
                // CraftBukkit start
                for (int spam; (spam = this.chatThrottle) > 0 && !chatSpamField.compareAndSet(this, spam, spam - 1); ) ;
                if (tabSpamLimiter.get() > 0) tabSpamLimiter.getAndDecrement(); // Paper - split to seperate variable
                if (recipeSpamPackets.get() > 0) recipeSpamPackets.getAndDecrement(); // Paper
                /* Use thread-safe field access instead
        """);
        source.insert("after PlayerConnection/tick()/if [8/10]", """
                */
                // CraftBukkit end
        """);
        source.replace("after PlayerConnection/tick()/call F", "tail PlayerConnection/tick()/block [15/15]", """
                    this.player.resetIdleTimer(); // CraftBukkit - SPIGOT-854
                    this.disconnect(new ChatMessage("multiplayer.disconnect.idling"), org.bukkit.event.player.PlayerKickEvent.Cause.IDLING); // Paper - kick event cause
        """);
        source.replace("before PlayerConnection/disconnect(IChatBaseComponent)", "head PlayerConnection/disconnect(IChatBaseComponent)", """
            public void disconnect(String s) {
                // Paper start
                this.disconnect(PaperAdventure.LEGACY_SECTION_UXRC.deserialize(s), org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN);
            }

            public void disconnect(String s, PlayerKickEvent.Cause cause) {
                this.disconnect(PaperAdventure.LEGACY_SECTION_UXRC.deserialize(s), cause);
            }

            public void disconnect(final IChatBaseComponent reason) {
                this.disconnect(PaperAdventure.asAdventure(reason), org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN);
            }

            public void disconnect(final IChatBaseComponent reason, PlayerKickEvent.Cause cause) {
                this.disconnect(PaperAdventure.asAdventure(reason), cause);
            }

            public void disconnect(net.kyori.adventure.text.Component reason, org.bukkit.event.player.PlayerKickEvent.Cause cause) {
                // Paper end
                // CraftBukkit start - fire PlayerKickEvent
                if (this.processedDisconnect) {
                    return;
                }
                net.kyori.adventure.text.Component leaveMessage = net.kyori.adventure.text.Component.translatable("multiplayer.player.left", net.kyori.adventure.text.format.NamedTextColor.YELLOW, this.player.getBukkitEntity().displayName()); // Paper - Adventure

                PlayerKickEvent event = new PlayerKickEvent(this.server.getPlayer(this.player), reason, leaveMessage, cause); // Paper - Adventure & kick event reason

                if (this.server.getServer().isRunning()) {
                    this.server.getPluginManager().callEvent(event);
                }

                if (event.isCancelled()) {
                    // Do not kick the player
                    return;
                }
                // Send the possibly modified leave message
                final IChatBaseComponent ichatbasecomponent = PaperAdventure.asVanilla(event.reason()); // Paper - Adventure
                // CraftBukkit end

                this.player.quitReason = org.bukkit.event.player.PlayerQuitEvent.QuitReason.KICKED; // Paper
        """);
        source.insert("after PlayerConnection/disconnect(IChatBaseComponent)/call sendPacket", """
                this.a(ichatbasecomponent); // CraftBukkit - fire quit instantly
        """);
        source.replace("after PlayerConnection/disconnect(IChatBaseComponent)/call getClass", "tail PlayerConnection/disconnect(IChatBaseComponent)", """
                // CraftBukkit - Don't wait
                minecraftserver.scheduleOnMain(networkmanager::handleDisconnection); // Paper
        """);
        source.replace("PlayerConnection/a(T, Consumer<T>, BiFunction<ITextFilter, T, CompletableFuture<Optional<T>>>)/optional", """
                    (bifunction.apply(itextfilter, t0)).thenAcceptAsync((optional) -> { // CraftBukkit - decompile error
        """);
        source.replace("after PlayerConnection/a(PacketPlayInVehicleMove)/call b", "after PlayerConnection/a(PacketPlayInVehicleMove)/call disconnect", """
                    this.disconnect(new ChatMessage("multiplayer.disconnect.invalid_vehicle_movement"), org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_VEHICLE_MOVEMENT); // Paper - kick event cause
        """);
        source.replace("before PlayerConnection/a(PacketPlayInVehicleMove)/d0", "after PlayerConnection/a(PacketPlayInVehicleMove)/d5", """
                        double d0 = entity.locX();double fromX = d0; // Paper - OBFHELPER
                        double d1 = entity.locY();double fromY = d1; // Paper - OBFHELPER
                        double d2 = entity.locZ();double fromZ = d2; // Paper - OBFHELPER
                        double d3 = packetplayinvehiclemove.getX();double toX = d3; // Paper - OBFHELPER
                        double d4 = packetplayinvehiclemove.getY();double toY = d4; // Paper - OBFHELPER
                        double d5 = packetplayinvehiclemove.getZ();double toZ = d5; // Paper - OBFHELPER
        """);
        source.replace("after PlayerConnection/a(PacketPlayInVehicleMove)/d9", "after PlayerConnection/a(PacketPlayInVehicleMove)/d10", """
                        // Paper start - fix large move vectors killing the server
                        double currDeltaX = toX - fromX;
                        double currDeltaY = toY - fromY;
                        double currDeltaZ = toZ - fromZ;
                        double d10 = Math.max(d6 * d6 + d7 * d7 + d8 * d8, (currDeltaX * currDeltaX + currDeltaY * currDeltaY + currDeltaZ * currDeltaZ) - 1);
                        // Paper end - fix large move vectors killing the server
        """);
        source.replace("PlayerConnection/a(PacketPlayInVehicleMove)/call isExemptPlayer", """

                        // CraftBukkit start - handle custom speeds and skipped ticks
                        this.allowedPlayerTicks += (System.currentTimeMillis() / 50) - this.lastTick;
                        this.allowedPlayerTicks = Math.max(this.allowedPlayerTicks, 1);
                        this.lastTick = (int) (System.currentTimeMillis() / 50);

                        ++this.receivedMovePackets;
                        int i = this.receivedMovePackets - this.processedMovePackets;
                        if (i > Math.max(this.allowedPlayerTicks, 5)) {
                            PlayerConnection.LOGGER.debug(this.player.getName() + " is sending move packets too frequently (" + i + " packets since last tick)");
                            i = 1;
                        }

                        if (d10 > 0) {
                            allowedPlayerTicks -= 1;
                        } else {
                            allowedPlayerTicks = 20;
                        }
                        double speed;
                        if (player.abilities.isFlying) {
                            speed = player.abilities.flySpeed * 20f;
                        } else {
                            speed = player.abilities.walkSpeed * 10f;
                        }
                        speed *= 2f; // TODO: Get the speed of the vehicle instead of the player

                        // Paper start - Prevent moving into unloaded chunks
                        if (player.world.paperConfig.preventMovingIntoUnloadedChunks && worldserver.getChunkIfLoadedImmediately((int) Math.floor(packetplayinvehiclemove.getX()) >> 4, (int) Math.floor(packetplayinvehiclemove.getZ()) >> 4) == null) {
                            this.networkManager.sendPacket(new PacketPlayOutVehicleMove(entity));
                            return;
                        }
                        // Paper end

                        if (d10 - d9 > Math.max(100.0D, Math.pow((double) (org.spigotmc.SpigotConfig.movedTooQuicklyMultiplier * (float) i * speed), 2)) && !this.isExemptPlayer()) {
                        // CraftBukkit end
        """);
        source.replace("before PlayerConnection/a(PacketPlayInVehicleMove)/if [5/6]", "head PlayerConnection/a(PacketPlayInVehicleMove)/block [7/8]", """
                        if (d10 > org.spigotmc.SpigotConfig.movedWronglyThreshold) { // Spigot
        """);
        source.insert("after PlayerConnection/a(PacketPlayInVehicleMove)/if [5/6]", """
                        Location curPos = this.getPlayer().getLocation(); // Spigot
        """);
        source.insert("before PlayerConnection/a(PacketPlayInVehicleMove)/flag2", """
                        player.setLocation(d3, d4, d5, this.player.yaw, this.player.pitch); // CraftBukkit
        """);
        source.insert("before PlayerConnection/a(PacketPlayInVehicleMove)/call sendPacket [2/2]", """
                            player.setLocation(d0, d1, d2, this.player.yaw, this.player.pitch); // CraftBukkit
        """);
        source.insert("after PlayerConnection/a(PacketPlayInVehicleMove)/if [6/6]", """

                        // CraftBukkit start - fire PlayerMoveEvent
                        Player player = this.getPlayer();
                        // Spigot Start
                        if ( !hasMoved )
                        {
                            lastPosX = curPos.getX();
                            lastPosY = curPos.getY();
                            lastPosZ = curPos.getZ();
                            lastYaw = curPos.getYaw();
                            lastPitch = curPos.getPitch();
                            hasMoved = true;
                        }
                        // Spigot End
                        Location from = new Location(player.getWorld(), lastPosX, lastPosY, lastPosZ, lastYaw, lastPitch); // Get the Players previous Event location.
                        Location to = player.getLocation().clone(); // Start off the To location as the Players current location.

                        // If the packet contains movement information then we update the To location with the correct XYZ.
                        to.setX(packetplayinvehiclemove.getX());
                        to.setY(packetplayinvehiclemove.getY());
                        to.setZ(packetplayinvehiclemove.getZ());


                        // If the packet contains look information then we update the To location with the correct Yaw & Pitch.
                        to.setYaw(packetplayinvehiclemove.getYaw());
                        to.setPitch(packetplayinvehiclemove.getPitch());

                        // Prevent 40 event-calls for less than a single pixel of movement >.>
                        double delta = Math.pow(this.lastPosX - to.getX(), 2) + Math.pow(this.lastPosY - to.getY(), 2) + Math.pow(this.lastPosZ - to.getZ(), 2);
                        float deltaAngle = Math.abs(this.lastYaw - to.getYaw()) + Math.abs(this.lastPitch - to.getPitch());

                        if ((delta > 1f / 256 || deltaAngle > 10f) && !this.player.isFrozen()) {
                            this.lastPosX = to.getX();
                            this.lastPosY = to.getY();
                            this.lastPosZ = to.getZ();
                            this.lastYaw = to.getYaw();
                            this.lastPitch = to.getPitch();

                            // Skip the first time we do this
                            if (true) { // Spigot - don't skip any move events
                                Location oldTo = to.clone();
                                PlayerMoveEvent event = new PlayerMoveEvent(player, from, to);
                                this.server.getPluginManager().callEvent(event);

                                // If the event is cancelled we move the player back to their old location.
                                if (event.isCancelled()) {
                                    teleport(from);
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
                                if (!from.equals(this.getPlayer().getLocation()) && this.justTeleported) {
                                    this.justTeleported = false;
                                    return;
                                }
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("before PlayerConnection/a(PacketPlayInTeleportAccept)/call b", "after PlayerConnection/a(PacketPlayInTeleportAccept)/call setLocation", """
                if (packetplayinteleportaccept.b() == this.teleportAwait && this.teleportPos != null) { // CraftBukkit
                    this.player.setPositionRotation(this.teleportPos.x, this.teleportPos.y, this.teleportPos.z, this.player.yaw, this.player.pitch); // Paper - use proper setPositionRotation for teleportation
        """);
        source.insert("after PlayerConnection/a(PacketPlayInTeleportAccept)/null_literal", """
                    this.player.getWorldServer().getChunkProvider().movePlayer(this.player); // CraftBukkit
        """);
        source.replace("PlayerConnection/a(PacketPlayInRecipeDisplayed)/call b", """
                Optional<? extends IRecipe<?>> optional = this.minecraftServer.getCraftingManager().getRecipe(packetplayinrecipedisplayed.b()); // CraftBukkit - decompile error
        """);
        source.replace("after PlayerConnection/a(PacketPlayInTabComplete)/modifiers", "before PlayerConnection/a(PacketPlayInTabComplete)/call c", """
                // PlayerConnectionUtils.ensureMainThread(packetplayintabcomplete, this, this.player.getWorldServer()); // Paper - run this async
                // CraftBukkit start
                if (tabSpamLimiter.addAndGet(com.destroystokyo.paper.PaperConfig.tabSpamIncrement) > com.destroystokyo.paper.PaperConfig.tabSpamLimit && !this.minecraftServer.getPlayerList().isOp(this.player.getProfile())) { // Paper start - split and make configurable
                    minecraftServer.scheduleOnMain(() -> this.disconnect(new ChatMessage("disconnect.spam", new Object[0]), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM)); // Paper - kick event cause
                    return;
                }
                // Paper start
                String str = packetplayintabcomplete.c(); int index = -1;
                if (str.length() > 64 && ((index = str.indexOf(' ')) == -1 || index >= 64)) {
                    minecraftServer.scheduleOnMain(() -> this.disconnect(new ChatMessage("disconnect.spam", new Object[0]), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM)); // Paper - kick event cause
                    return;
                }
                // Paper end
                // CraftBukkit end
        """);
        source.replace("PlayerConnection/a(PacketPlayInTabComplete)/call parse", """
                // Paper start - async tab completion
                com.destroystokyo.paper.event.server.AsyncTabCompleteEvent event;
                String buffer = packetplayintabcomplete.c();
                event = new com.destroystokyo.paper.event.server.AsyncTabCompleteEvent(this.getPlayer(),
                        buffer, true, null);
                event.callEvent();
                java.util.List<com.destroystokyo.paper.event.server.AsyncTabCompleteEvent.Completion> completions = event.isCancelled() ? com.google.common.collect.ImmutableList.of() : event.completions();
                // If the event isn't handled, we can assume that we have no completions, and so we'll ask the server
                if (!event.isHandled()) {
                    if (!event.isCancelled()) {
        """);
        source.replace("before PlayerConnection/a(PacketPlayInTabComplete)/suggestions", "tail PlayerConnection/a(PacketPlayInTabComplete)", """
                        this.minecraftServer.scheduleOnMain(() -> { // Paper - This needs to be on main
                            ParseResults<CommandListenerWrapper> parseresults = this.minecraftServer.getCommandDispatcher().a().parse(stringreader, this.player.getCommandListener());

                            this.minecraftServer.getCommandDispatcher().a().getCompletionSuggestions(parseresults).thenAccept((suggestions) -> {
                                // Paper start
                                com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent suggestEvent = new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent(this.getPlayer(), suggestions, buffer);
                                suggestEvent.setCancelled(suggestions.isEmpty());
                                if (!suggestEvent.callEvent()) return;
                                this.networkManager.sendPacket(new PacketPlayOutTabComplete(packetplayintabcomplete.b(), (com.mojang.brigadier.suggestion.Suggestions) suggestEvent.getSuggestions())); // CraftBukkit - decompile error // Paper
                                // Paper end
                            });
                        });
                    }
                } else if (!completions.isEmpty()) {
                    com.mojang.brigadier.suggestion.SuggestionsBuilder builder0 = new com.mojang.brigadier.suggestion.SuggestionsBuilder(packetplayintabcomplete.c(), stringreader.getTotalLength());

                    final com.mojang.brigadier.suggestion.SuggestionsBuilder builder = builder0.createOffset(builder0.getInput().lastIndexOf(' ') + 1);
                    completions.forEach(completion -> {
                        if (completion.tooltip() == null) {
                            builder.suggest(completion.suggestion());
                        } else {
                            builder.suggest(completion.suggestion(), PaperAdventure.asVanilla(completion.tooltip()));
                        }
                    });
                    com.mojang.brigadier.suggestion.Suggestions suggestions = builder.buildFuture().join();
                    com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent suggestEvent = new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent(this.getPlayer(), suggestions, buffer);
                    suggestEvent.setCancelled(suggestions.isEmpty());
                    if (!suggestEvent.callEvent()) return;
                    this.networkManager.sendPacket(new PacketPlayOutTabComplete(packetplayintabcomplete.b(), suggestEvent.getSuggestions()));
                }
                // Paper end - async tab completion
        """);
        source.replace("PlayerConnection/a(PacketPlayInSetCommandBlock)/call isCreativeAndOp", """
                } else if (!this.player.isCreativeAndOp() && !this.player.isCreative() && !this.player.getBukkitEntity().hasPermission("minecraft.commandblock")) { // Paper - command block permission
        """);
        source.replace("PlayerConnection/a(PacketPlayInSetCommandMinecart)/call isCreativeAndOp", """
                } else if (!this.player.isCreativeAndOp() && !this.player.isCreative() && !this.player.getBukkitEntity().hasPermission("minecraft.commandblock")) { // Paper - command block permission
        """);
        source.replace("PlayerConnection/a(PacketPlayInPickItem)/call c", """
                // Paper start - validate pick item position
                if (!(packetplayinpickitem.b() >= 0 && packetplayinpickitem.b() < this.player.inventory.items.size())) {
                    PlayerConnection.LOGGER.warn("{} tried to set an invalid carried item", this.player.getDisplayName().getString());
                    this.disconnect("Invalid hotbar selection (Hacking?)", org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // Paper - kick event cause
                    return;
                }
                this.player.inventory.c(packetplayinpickitem.b()); // Paper - Diff above if changed
                // Paper end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInTrSel)/type_cast", """
                    CraftEventFactory.callTradeSelectEvent(this.player, i, containermerchant); // CraftBukkit
        """);
        source.insert("before PlayerConnection/a(PacketPlayInBEdit)/call b", """
                // Paper start
                ItemStack testStack = packetplayinbedit.getBook();
                if (!server.isPrimaryThread() && !testStack.isEmpty() && testStack.getTag() != null) {
                    NBTTagList pageList = testStack.getTag().getList("pages", 8);
                    if (pageList.size() > 100) {
                        PlayerConnection.LOGGER.warn(this.player.getName() + " tried to send a book with too many pages");
                        minecraftServer.scheduleOnMain(() -> this.disconnect("Book too large!", org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION)); // Paper - kick event cause
                        return;
                    }
                    long byteTotal = 0;
                    int maxBookPageSize = com.destroystokyo.paper.PaperConfig.maxBookPageSize;
                    double multiplier = Math.max(0.3D, Math.min(1D, com.destroystokyo.paper.PaperConfig.maxBookTotalSizeMultiplier));
                    long byteAllowed = maxBookPageSize;
                    for (int i = 0; i < pageList.size(); ++i) {
                        String testString = pageList.getString(i);
                        int byteLength = testString.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
                        if (byteLength > 256 * 4) {
                            PlayerConnection.LOGGER.warn(this.player.getName() + " tried to send a book with with a page too large!");
                            minecraftServer.scheduleOnMain(() -> this.disconnect("Book too large!", org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION)); // Paper - kick event cause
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
                        PlayerConnection.LOGGER.warn(this.player.getName() + " tried to send too large of a book. Book Size: " + byteTotal + " - Allowed:  "+ byteAllowed + " - Pages: " + pageList.size());
                        minecraftServer.scheduleOnMain(() -> this.disconnect("Book too large!", org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION)); // Paper - kick event cause
                        return;
                    }
                }
                // Paper end
                // CraftBukkit start
                if (this.lastBookTick + 20 > MinecraftServer.currentTick) {
                    this.disconnect("Book edited too quickly!", org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // Paper - kick event cause
                    return;
                }
                this.lastBookTick = MinecraftServer.currentTick;
                // CraftBukkit end
        """);
        source.replace("PlayerConnection/a(PacketPlayInBEdit)/i", """
                        // CraftBukkit start - decompile error
                        // int i;
        """);
        source.replace("before PlayerConnection/a(PacketPlayInBEdit)/for_loop", "after PlayerConnection/a(PacketPlayInBEdit)/less_than", """
                        for (int i = 0; i < nbttaglist.size(); ++i) {
        """);
        source.replace("before PlayerConnection/a(PacketPlayInBEdit)/call d [1/2]", "before PlayerConnection/a(PacketPlayInBEdit)/conditional_or", """
                        int i = packetplayinbedit.d();
                        // CraftBukkit end
        """);
        source.insert("before PlayerConnection/a(List<String>, int)/call a", """
                    ItemStack old = itemstack.cloneItemStack(); // CraftBukkit
        """);
        source.insert("after PlayerConnection/a(List<String>, int)/call a", """
                    this.player.inventory.setItem(i, CraftEventFactory.handleEditBookEvent(player, i, old, itemstack)); // CraftBukkit // Paper - Don't ignore result (see other callsite for handleEditBookEvent)
        """);
        source.replace("PlayerConnection/a(String, List<String>, int)/call setItem", """
                    this.player.inventory.setItem(i, CraftEventFactory.handleEditBookEvent(player, i, itemstack, itemstack1)); // CraftBukkit
        """);
        source.replace("PlayerConnection/a(PacketPlayInFlying)/call disconnect", """
                    this.disconnect(new ChatMessage("multiplayer.disconnect.invalid_player_movement"), org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PLAYER_MOVEMENT); // Paper - kick event cause
        """);
        source.replace("before PlayerConnection/a(PacketPlayInFlying)/access viewingCredits", "before PlayerConnection/a(PacketPlayInFlying)/equal_to", """
                    if (!this.player.viewingCredits && !this.player.isFrozen()) { // CraftBukkit
        """);
        source.replace("after PlayerConnection/a(PacketPlayInFlying)/if [5/16]", "tail PlayerConnection/a(PacketPlayInFlying)/block [6/22]", """
                            this.allowedPlayerTicks = 20; // CraftBukkit
        """);
        source.insert("tail PlayerConnection/a(PacketPlayInFlying)/block [9/22]", """
                                this.allowedPlayerTicks = 20; // CraftBukkit
        """);
        source.insert("before PlayerConnection/a(PacketPlayInFlying)/d0", """
                                // CraftBukkit - Make sure the move is valid but then reset it for plugins to modify
                                double prevX = player.locX();
                                double prevY = player.locY();
                                double prevZ = player.locZ();
                                float prevYaw = player.yaw;
                                float prevPitch = player.pitch;
                                // CraftBukkit end
        """);
        source.replace("after PlayerConnection/a(PacketPlayInFlying)/d3", "after PlayerConnection/a(PacketPlayInFlying)/d6", """
                                double d4 = packetplayinflying.a(this.player.locX());double toX = d4; // Paper - OBFHELPER
                                double d5 = packetplayinflying.b(this.player.locY());double toY = d5; // Paper - OBFHELPER
                                double d6 = packetplayinflying.c(this.player.locZ());double toZ = d6; // Paper - OBFHELPER
        """);
        source.replace("after PlayerConnection/a(PacketPlayInFlying)/d10", "after PlayerConnection/a(PacketPlayInFlying)/d11", """
                                // Paper start - fix large move vectors killing the server
                                double currDeltaX = toX - prevX;
                                double currDeltaY = toY - prevY;
                                double currDeltaZ = toZ - prevZ;
                                double d11 = Math.max(d7 * d7 + d8 * d8 + d9 * d9, (currDeltaX * currDeltaX + currDeltaY * currDeltaY + currDeltaZ * currDeltaZ) - 1);
                                // Paper end - fix large move vectors killing the server
        """);
        source.replace("before PlayerConnection/a(PacketPlayInFlying)/if [9/16]", "before PlayerConnection/a(PacketPlayInFlying)/call debug", """
                                    // CraftBukkit start - handle custom speeds and skipped ticks
                                    this.allowedPlayerTicks += (System.currentTimeMillis() / 50) - this.lastTick;
                                    this.allowedPlayerTicks = Math.max(this.allowedPlayerTicks, 1);
                                    this.lastTick = (int) (System.currentTimeMillis() / 50);

                                    if (i > Math.max(this.allowedPlayerTicks, 5)) {
        """);
        source.insert("before PlayerConnection/a(PacketPlayInFlying)/call getBoolean", """
                                    if (packetplayinflying.hasLook || d11 > 0) {
                                        allowedPlayerTicks -= 1;
                                    } else {
                                        allowedPlayerTicks = 20;
                                    }
                                    double speed;
                                    if (player.abilities.isFlying) {
                                        speed = player.abilities.flySpeed * 20f;
                                    } else {
                                        speed = player.abilities.walkSpeed * 10f;
                                    }
                                    // Paper start - Prevent moving into unloaded chunks
                                    if (player.world.paperConfig.preventMovingIntoUnloadedChunks && (this.player.locX() != toX || this.player.locZ() != toZ) && worldserver.getChunkIfLoadedImmediately((int) Math.floor(toX) >> 4, (int) Math.floor(toZ) >> 4) == null) { // Paper - use getIfLoadedImmediately
                                        this.internalTeleport(this.player.locX(), this.player.locY(), this.player.locZ(), this.player.yaw, this.player.pitch, Collections.emptySet());
                                        return;
                                    }
                                    // Paper end

        """);
        source.replace("PlayerConnection/a(PacketPlayInFlying)/call isExemptPlayer", """
                                        if (d11 - d10 > Math.max(f2, Math.pow((double) (org.spigotmc.SpigotConfig.movedTooQuicklyMultiplier * (float) i * speed), 2)) && !this.isExemptPlayer()) {
                                        // CraftBukkit end
        """);
        source.replace("PlayerConnection/a(PacketPlayInFlying)/call jump", """
                                        // Paper start - Add player jump event
                                        Player player = this.getPlayer();
                                        Location from = new Location(player.getWorld(), lastPosX, lastPosY, lastPosZ, lastYaw, lastPitch); // Get the Players previous Event location.
                                        Location to = player.getLocation().clone(); // Start off the To location as the Players current location.

                                        // If the packet contains movement information then we update the To location with the correct XYZ.
                                        if (packetplayinflying.hasPos) {
                                            to.setX(packetplayinflying.x);
                                            to.setY(packetplayinflying.y);
                                            to.setZ(packetplayinflying.z);
                                        }

                                        // If the packet contains look information then we update the To location with the correct Yaw & Pitch.
                                        if (packetplayinflying.hasLook) {
                                            to.setYaw(packetplayinflying.yaw);
                                            to.setPitch(packetplayinflying.pitch);
                                        }

                                        com.destroystokyo.paper.event.player.PlayerJumpEvent event = new com.destroystokyo.paper.event.player.PlayerJumpEvent(player, from, to);

                                        if (event.callEvent()) {
                                            this.player.jump();
                                        } else {
                                            from = event.getFrom();
                                            this.internalTeleport(from.getX(), from.getY(), from.getZ(), from.getYaw(), from.getPitch(), Collections.emptySet());
                                            return;
                                        }
                                        // Paper end
        """);
        source.insert("before PlayerConnection/a(PacketPlayInFlying)/d12", """
                                    this.player.setOnGround(packetplayinflying.b()); // CraftBukkit - SPIGOT-5810, SPIGOT-5835: reset by this.player.move
                                    // Paper start - prevent position desync
                                    if (this.teleportPos != null) {
                                        return; // ... thanks Mojang for letting move calls teleport across dimensions.
                                    }
                                    // Paper end - prevent position desync
        """);
        source.replace("PlayerConnection/a(PacketPlayInFlying)/call isCreative", """
                                    if (!this.player.H() && d11 > org.spigotmc.SpigotConfig.movedWronglyThreshold && !this.player.isSleeping() && !this.player.playerInteractManager.isCreative() && this.player.playerInteractManager.getGameMode() != EnumGamemode.SPECTATOR) { // Spigot
        """);
        source.replace("PlayerConnection/a(PacketPlayInFlying)/call hasEffect", """
                                        // CraftBukkit start - fire PlayerMoveEvent
                                        // Rest to old location first
                                        this.player.setLocation(prevX, prevY, prevZ, prevYaw, prevPitch);

                                        Player player = this.getPlayer();
                                        Location from = new Location(player.getWorld(), lastPosX, lastPosY, lastPosZ, lastYaw, lastPitch); // Get the Players previous Event location.
                                        Location to = player.getLocation().clone(); // Start off the To location as the Players current location.

                                        // If the packet contains movement information then we update the To location with the correct XYZ.
                                        if (packetplayinflying.hasPos) {
                                            to.setX(packetplayinflying.x);
                                            to.setY(packetplayinflying.y);
                                            to.setZ(packetplayinflying.z);
                                        }

                                        // If the packet contains look information then we update the To location with the correct Yaw & Pitch.
                                        if (packetplayinflying.hasLook) {
                                            to.setYaw(packetplayinflying.yaw);
                                            to.setPitch(packetplayinflying.pitch);
                                        }

                                        // Prevent 40 event-calls for less than a single pixel of movement >.>
                                        double delta = Math.pow(this.lastPosX - to.getX(), 2) + Math.pow(this.lastPosY - to.getY(), 2) + Math.pow(this.lastPosZ - to.getZ(), 2);
                                        float deltaAngle = Math.abs(this.lastYaw - to.getYaw()) + Math.abs(this.lastPitch - to.getPitch());

                                        if ((delta > 1f / 256 || deltaAngle > 10f) && !this.player.isFrozen()) {
                                            this.lastPosX = to.getX();
                                            this.lastPosY = to.getY();
                                            this.lastPosZ = to.getZ();
                                            this.lastYaw = to.getYaw();
                                            this.lastPitch = to.getPitch();

                                            // Skip the first time we do this
                                            if (from.getX() != Double.MAX_VALUE) {
                                                Location oldTo = to.clone();
                                                PlayerMoveEvent event = new PlayerMoveEvent(player, from, to);
                                                this.server.getPluginManager().callEvent(event);

                                                // If the event is cancelled we move the player back to their old location.
                                                if (event.isCancelled()) {
                                                    teleport(from);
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
                                                if (!from.equals(this.getPlayer().getLocation()) && this.justTeleported) {
                                                    this.justTeleported = false;
                                                    return;
                                                }
                                            }
                                        }
                                        this.player.setLocation(d4, d5, d6, f, f1); // Copied from above

                                        // MC-135989, SPIGOT-5564: isRiptiding
                                        this.B = d12 >= -0.03125D && this.player.playerInteractManager.getGameMode() != EnumGamemode.SPECTATOR && !this.minecraftServer.getAllowFlight() && !this.player.abilities.canFly && !this.player.hasEffect(MobEffects.LEVITATION) && !this.player.isGliding() && this.a((Entity) this.player) && !this.player.isRiptiding();
                                        // CraftBukkit end
        """);
        source.replace("PlayerConnection/a(PacketPlayInFlying)/call setOnGround", """
                                        // this.player.setOnGround(packetplayinflying.b()); // CraftBukkit - moved up
        """);
        source.replace("head PlayerConnection/a(double, double, double, float, float)", "tail PlayerConnection/a(double, double, double, float, float)", """
                this.a(d0, d1, d2, f, f1, Collections.<PacketPlayOutPosition.EnumPlayerTeleportFlags>emptySet());
            }

            // CraftBukkit start - Delegate to teleport(Location)
            public final void teleport(double d0, double d1, double d2, float f, float f1, PlayerTeleportEvent.TeleportCause cause) { this.a(d0, d1, d2, f, f1, cause); } // Paper - OBFHELPER
            public void a(double d0, double d1, double d2, float f, float f1, PlayerTeleportEvent.TeleportCause cause) {
                this.a(d0, d1, d2, f, f1, Collections.<PacketPlayOutPosition.EnumPlayerTeleportFlags>emptySet(), cause);
        """);
        source.insert("head PlayerConnection/a(double, double, double, float, float, Set<PacketPlayOutPosition.EnumPlayerTeleportFlags>)", """
                this.a(d0, d1, d2, f, f1, set, PlayerTeleportEvent.TeleportCause.UNKNOWN);
            }

            public boolean a(double d0, double d1, double d2, float f, float f1, Set<PacketPlayOutPosition.EnumPlayerTeleportFlags> set, PlayerTeleportEvent.TeleportCause cause) { // CraftBukkit - Return event status
                Player player = this.getPlayer();
                Location from = player.getLocation();

                double x = d0;
                double y = d1;
                double z = d2;
                float yaw = f;
                float pitch = f1;

                Location to = new Location(this.getPlayer().getWorld(), x, y, z, yaw, pitch);
                // SPIGOT-5171: Triggered on join
                if (from.equals(to)) {
                    this.internalTeleport(d0, d1, d2, f, f1, set);
                    return false; // CraftBukkit - Return event status
                }

                PlayerTeleportEvent event = new PlayerTeleportEvent(player, from.clone(), to.clone(), cause);
                this.server.getPluginManager().callEvent(event);

                if (event.isCancelled() || !to.equals(event.getTo())) {
                    set.clear(); // Can't relative teleport
                    to = event.isCancelled() ? event.getFrom() : event.getTo();
                    d0 = to.getX();
                    d1 = to.getY();
                    d2 = to.getZ();
                    f = to.getYaw();
                    f1 = to.getPitch();
                }

                this.internalTeleport(d0, d1, d2, f, f1, set);
                return event.isCancelled(); // CraftBukkit - Return event status
            }

            public void teleport(Location dest) {
                internalTeleport(dest.getX(), dest.getY(), dest.getZ(), dest.getYaw(), dest.getPitch(), Collections.<PacketPlayOutPosition.EnumPlayerTeleportFlags>emptySet());
            }

            private void internalTeleport(double d0, double d1, double d2, float f, float f1, Set<PacketPlayOutPosition.EnumPlayerTeleportFlags> set) {
                if (player.dead) {
                    LOGGER.info("Attempt to teleport dead player {} restricted", player.getName());
                    return;
                }
                // CraftBukkit start
                if (Float.isNaN(f)) {
                    f = 0;
                }
                if (Float.isNaN(f1)) {
                    f1 = 0;
                }

                this.justTeleported = true;
                // CraftBukkit end
        """);
        source.insert("before PlayerConnection/a(double, double, double, float, float, Set<PacketPlayOutPosition.EnumPlayerTeleportFlags>)/access A", """
                // CraftBukkit start - update last location
                this.lastPosX = this.teleportPos.x;
                this.lastPosY = this.teleportPos.y;
                this.lastPosZ = this.teleportPos.z;
                this.lastYaw = f;
                this.lastPitch = f1;
                // CraftBukkit end

        """);
        source.replace("before PlayerConnection/a(double, double, double, float, float, Set<PacketPlayOutPosition.EnumPlayerTeleportFlags>)/call setLocation", "before PlayerConnection/a(double, double, double, float, float, Set<PacketPlayOutPosition.EnumPlayerTeleportFlags>)/minus", """
                this.player.setPositionRotation(d0, d1, d2, f, f1); // Paper - use proper setPositionRotation for teleportation
                this.player.forceCheckHighPriority(); // Paper
        """);
        source.insert("before PlayerConnection/a(PacketPlayInBlockDig)/blockposition", """
                if (this.player.isFrozen()) return; // CraftBukkit
        """);
        source.replace("before PlayerConnection/a(PacketPlayInBlockDig)/call b [3/3]", "before PlayerConnection/a(PacketPlayInBlockDig)/call clearActiveItem", """
                            // CraftBukkit start - inspiration taken from DispenserRegistry (See SpigotCraft#394)
                            CraftItemStack mainHand = CraftItemStack.asCraftMirror(itemstack);
                            CraftItemStack offHand = CraftItemStack.asCraftMirror(this.player.b(EnumHand.MAIN_HAND));
                            PlayerSwapHandItemsEvent swapItemsEvent = new PlayerSwapHandItemsEvent(getPlayer(), mainHand.clone(), offHand.clone());
                            this.server.getPluginManager().callEvent(swapItemsEvent);
                            if (swapItemsEvent.isCancelled()) {
                                return;
                            }
                            if (swapItemsEvent.getOffHandItem().equals(offHand)) {
                                this.player.a(EnumHand.OFF_HAND, this.player.b(EnumHand.MAIN_HAND));
                            } else {
                                this.player.a(EnumHand.OFF_HAND, CraftItemStack.asNMSCopy(swapItemsEvent.getOffHandItem()));
                            }
                            if (swapItemsEvent.getMainHandItem().equals(mainHand)) {
                                this.player.a(EnumHand.MAIN_HAND, itemstack);
                            } else {
                                this.player.a(EnumHand.MAIN_HAND, CraftItemStack.asNMSCopy(swapItemsEvent.getMainHandItem()));
                            }
                            // CraftBukkit end
        """);
        source.insert("head PlayerConnection/a(PacketPlayInBlockDig)/block [3/4]", """
                            // limit how quickly items can be dropped
                            // If the ticks aren't the same then the count starts from 0 and we update the lastDropTick.
                            if (this.lastDropTick != MinecraftServer.currentTick) {
                                this.dropCount = 0;
                                this.lastDropTick = MinecraftServer.currentTick;
                            } else {
                                // Else we increment the drop count and check the amount.
                                this.dropCount++;
                                if (this.dropCount >= 20) {
                                    LOGGER.warn(this.player.getName() + " dropped their items too quickly!");
                                    this.disconnect("You dropped your items too quickly (Hacking?)", org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // Paper - kick event cause
                                    return;
                                }
                            }
                            // CraftBukkit end
        """);
        source.insert("before PlayerConnection/a(PacketPlayInBlockDig)/call c", """
                        // Paper start - Don't allow digging in unloaded chunks
                        if (this.player.world.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4) == null) {
                            return;
                        }
                        // Paper end - Don't allow digging in unloaded chunks
        """);
        source.insert("before PlayerConnection/a(PacketPlayInUseItem)", """
            // Spigot start - limit place/interactions
            private int limitedPackets;
            private long lastLimitedPacket = -1;
            private static final int THRESHOLD = com.destroystokyo.paper.PaperConfig.packetInSpamThreshold; // Paper - Configurable threshold

            private boolean checkLimit(long timestamp) {
                if (lastLimitedPacket != -1 && timestamp - lastLimitedPacket < THRESHOLD && limitedPackets++ >= 8) { // Paper - Use threshold, raise packet limit to 8
                    return false;
                }

                if (lastLimitedPacket == -1 || timestamp - lastLimitedPacket >= THRESHOLD) { // Paper
                    lastLimitedPacket = timestamp;
                    limitedPackets = 0;
                    return true;
                }

                return true;
            }
            // Spigot end

        """);
        source.insert("before PlayerConnection/a(PacketPlayInUseItem)/worldserver", """
                if (this.player.isFrozen()) return; // CraftBukkit
                if (!checkLimit(packetplayinuseitem.timestamp)) return; // Spigot - check limit
        """);
        source.insert("before PlayerConnection/a(PacketPlayInUseItem)/call resetIdleTimer", """
                // Paper start - move check up
                Location eyeLoc = this.getPlayer().getEyeLocation();
                double reachDistance = NumberConversions.square(eyeLoc.getX() - blockposition.getX()) + NumberConversions.square(eyeLoc.getY() - blockposition.getY()) + NumberConversions.square(eyeLoc.getZ() - blockposition.getZ());
                if (reachDistance > (this.getPlayer().getGameMode() == org.bukkit.GameMode.CREATIVE ? CREATIVE_PLACE_DISTANCE_SQUARED : SURVIVAL_PLACE_DISTANCE_SQUARED)) {
                    return;
                }
                // Paper end - move check up

        """);
        source.replace("PlayerConnection/a(PacketPlayInUseItem)/plus", """
                    if (this.teleportPos == null && this.player.h((double) blockposition.getX() + 0.5D, (double) blockposition.getY() + 0.5D, (double) blockposition.getZ() + 0.5D) < 64.0D && (worldserver.a((EntityHuman) this.player, blockposition) || (worldserver.paperConfig.allowUsingSignsInsideSpawnProtection && worldserver.getType(blockposition).getBlock() instanceof BlockSign))) { // Paper
                        // CraftBukkit start - Check if we can actually do something over this large a distance
                        // Paper - move check up
                        this.player.clearActiveItem(); // SPIGOT-4706
                        // CraftBukkit end
        """);
        source.replace("after PlayerConnection/a(PacketPlayInUseItem)/use ichatmutablecomponent", "before PlayerConnection/a(PacketPlayInUseItem)/call swingHand", """
                        } else if (enuminteractionresult.b() && !this.player.playerInteractManager.interactResult) {
        """);
        source.insert("before PlayerConnection/a(PacketPlayInBlockPlace)/worldserver", """
                if (this.player.isFrozen()) return; // CraftBukkit
                if (!checkLimit(packetplayinblockplace.timestamp)) return; // Spigot - check limit
        """);
        source.insert("before PlayerConnection/a(PacketPlayInBlockPlace)/call a", """
                    // CraftBukkit start
                    // Raytrace to look for 'rogue armswings'
                    float f1 = this.player.pitch;
                    float f2 = this.player.yaw;
                    double d0 = this.player.locX();
                    double d1 = this.player.locY() + (double) this.player.getHeadHeight();
                    double d2 = this.player.locZ();
                    Vec3D vec3d = new Vec3D(d0, d1, d2);

                    float f3 = MathHelper.cos(-f2 * 0.017453292F - 3.1415927F);
                    float f4 = MathHelper.sin(-f2 * 0.017453292F - 3.1415927F);
                    float f5 = -MathHelper.cos(-f1 * 0.017453292F);
                    float f6 = MathHelper.sin(-f1 * 0.017453292F);
                    float f7 = f4 * f5;
                    float f8 = f3 * f5;
                    double d3 = player.playerInteractManager.getGameMode()== EnumGamemode.CREATIVE ? 5.0D : 4.5D;
                    Vec3D vec3d1 = vec3d.add((double) f7 * d3, (double) f6 * d3, (double) f8 * d3);
                    MovingObjectPosition movingobjectposition = this.player.world.rayTrace(new RayTrace(vec3d, vec3d1, RayTrace.BlockCollisionOption.OUTLINE, RayTrace.FluidCollisionOption.NONE, player));

                    boolean cancelled;
                    if (movingobjectposition == null || movingobjectposition.getType() != MovingObjectPosition.EnumMovingObjectType.BLOCK) {
                        org.bukkit.event.player.PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(this.player, Action.RIGHT_CLICK_AIR, itemstack, enumhand);
                        cancelled = event.useItemInHand() == Event.Result.DENY;
                    } else {
                        MovingObjectPositionBlock movingobjectpositionblock = (MovingObjectPositionBlock) movingobjectposition;
                        if (player.playerInteractManager.firedInteract && player.playerInteractManager.interactPosition.equals(movingobjectpositionblock.getBlockPosition()) && player.playerInteractManager.interactHand == enumhand && ItemStack.equals(player.playerInteractManager.interactItemStack, itemstack)) {
                            cancelled = player.playerInteractManager.interactResult;
                        } else {
                            org.bukkit.event.player.PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, movingobjectpositionblock.getBlockPosition(), movingobjectpositionblock.getDirection(), itemstack, true, enumhand);
                            cancelled = event.useItemInHand() == Event.Result.DENY;
                        }
                        player.playerInteractManager.firedInteract = false;
                    }

                    if (cancelled) {
                        this.player.getBukkitEntity().updateInventory(); // SPIGOT-2524
                        return;
                    }
                    // Paper start
                    itemstack = this.player.getItemInHand(enumhand);
                    if (itemstack.isEmpty()) return;
                    // Paper end
        """);
        source.replace("before PlayerConnection/a(PacketPlayInSpectate)/call locX", "before PlayerConnection/a(PacketPlayInSpectate)/return", """
                            this.player.a(worldserver, entity.locX(), entity.locY(), entity.locZ(), entity.yaw, entity.pitch, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.SPECTATE); // CraftBukkit
        """);
        source.replace("head PlayerConnection/a(PacketPlayInResourcePackStatus)", "after PlayerConnection/a(PacketPlayInResourcePackStatus)", """
            // CraftBukkit start
            public void a(PacketPlayInResourcePackStatus packetplayinresourcepackstatus) {
                PlayerConnectionUtils.ensureMainThread(packetplayinresourcepackstatus, this, this.player.getWorldServer());
                // Paper start
                PlayerResourcePackStatusEvent.Status packStatus = PlayerResourcePackStatusEvent.Status.values()[packetplayinresourcepackstatus.status.ordinal()];
                player.getBukkitEntity().setResourcePackStatus(packStatus);
                this.server.getPluginManager().callEvent(new PlayerResourcePackStatusEvent(getPlayer(), packStatus));
                // Paper end
            }
            // CraftBukkit end
        """);
        source.insert("after PlayerConnection/a(IChatBaseComponent)/modifiers", """
                // CraftBukkit start - Rarely it would send a disconnect line twice
                if (this.processedDisconnect) {
                    return;
                } else {
                    this.processedDisconnect = true;
                }
                // CraftBukkit end
        """);
        source.insert("after PlayerConnection/a(IChatBaseComponent)/call getString", """
                // CraftBukkit start - Replace vanilla quit message handling with our own.
                /*
        """);
        source.insert("after PlayerConnection/a(IChatBaseComponent)/call a", """
                */

        """);
        source.replace("after PlayerConnection/a(IChatBaseComponent)/call p", "before PlayerConnection/a(IChatBaseComponent)/call Q", """
                // Paper start - Adventure
                net.kyori.adventure.text.Component quitMessage = this.minecraftServer.getPlayerList().disconnect(this.player);
                if ((quitMessage != null) && !quitMessage.equals(net.kyori.adventure.text.Component.empty())) {
                    this.minecraftServer.getPlayerList().sendMessage(PaperAdventure.asVanilla(quitMessage));
                    // Paper end
                }
                // CraftBukkit end
        """);
        source.insert("before PlayerConnection/a(Packet<?>, GenericFutureListener<? extends Future<? super Void>>)/try", """
                // CraftBukkit start
                if (packet == null || this.processedDisconnect) { // Spigot
                    return;
                } else if (packet instanceof PacketPlayOutSpawnPosition) {
                    PacketPlayOutSpawnPosition packet6 = (PacketPlayOutSpawnPosition) packet;
                    this.player.compassTarget = new Location(this.getPlayer().getWorld(), packet6.position.getX(), packet6.position.getY(), packet6.position.getZ());
                }
                // CraftBukkit end

        """);
        source.insert("before PlayerConnection/a(PacketPlayInHeldItemSlot)/less_than", """
                if (this.player.isFrozen()) return; // CraftBukkit
        """);
        source.insert("after PlayerConnection/a(PacketPlayInHeldItemSlot)/less_than", """
                    if (packetplayinhelditemslot.getItemInHandIndex() == this.player.inventory.itemInHandIndex) { return; } // Paper - don't fire itemheldevent when there wasn't a slot change
                    PlayerItemHeldEvent event = new PlayerItemHeldEvent(this.getPlayer(), this.player.inventory.itemInHandIndex, packetplayinhelditemslot.b());
                    this.server.getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        this.sendPacket(new PacketPlayOutHeldItemSlot(this.player.inventory.itemInHandIndex));
                        this.player.resetIdleTimer();
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInHeldItemSlot)/call warn", """
                    this.disconnect("Invalid hotbar selection (Hacking?)", org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_ACTION); // CraftBukkit // Paper - kick event cause
        """);
        source.insert("before PlayerConnection/a(PacketPlayInChat)/s", """
                // CraftBukkit start - async chat
                // SPIGOT-3638
                if (this.minecraftServer.isStopped()) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("PlayerConnection/a(PacketPlayInChat)/call a", """
                    this.c(s); // CraftBukkit - filter NYI
        """);
        source.replace("head PlayerConnection/c(String)", "before PlayerConnection/c(String)/call a", """
                if (this.player.dead || this.player.getChatFlags() == EnumChatVisibility.HIDDEN) { // CraftBukkit - dead men tell no tales
        """);
        source.insert("before PlayerConnection/c(String)/i", """
                    boolean isSync = s.startsWith("/"); // CraftBukkit
        """);
        source.replace("after PlayerConnection/c(String)/call charAt", "before PlayerConnection/c(String)/return", """
                            // CraftBukkit start - threadsafety
                            if (!s.startsWith("/")) {
                                Waitable waitable = new Waitable() {
                                    @Override
                                    protected Object evaluate() {
                                        PlayerConnection.this.disconnect(new ChatMessage("multiplayer.disconnect.illegal_characters"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_CHARACTERS); // Paper - kick event cause
                                        return null;
                                    }
                                };

                                this.minecraftServer.processQueue.add(waitable);

                                try {
                                    waitable.get();
                                } catch (InterruptedException e) {
                                    Thread.currentThread().interrupt();
                                } catch (ExecutionException e) {
                                    throw new RuntimeException(e);
                                }
                            } else {
                                this.disconnect(new ChatMessage("multiplayer.disconnect.illegal_characters"), org.bukkit.event.player.PlayerKickEvent.Cause.ILLEGAL_CHARACTERS); // Paper - kick event cause
                            }
                            // CraftBukkit end
        """);
        source.replace("before PlayerConnection/c(String)/call startsWith", "after PlayerConnection/c(String)/call handleCommand", """
                    // CraftBukkit start
                    if (isSync) {
                        try {
                            this.minecraftServer.server.playerCommandState = true;
                            this.handleCommand(s);
                        } finally {
                            this.minecraftServer.server.playerCommandState = false;
                        }
                    } else if (s.isEmpty()) {
                        LOGGER.warn(this.player.getName() + " tried to send an empty message");
                    } else if (getPlayer().isConversing()) {
                        final String conversationInput = s;
                        this.minecraftServer.processQueue.add(new Runnable() {
                            @Override
                            public void run() {
                                getPlayer().acceptConversationInput(conversationInput);
                            }
                        });
                    } else if (this.player.getChatFlags() == EnumChatVisibility.SYSTEM) { // Re-add "Command Only" flag check
                        this.sendPacket(new PacketPlayOutChat((new ChatMessage("chat.cannotSend")).a(EnumChatFormat.RED), ChatMessageType.SYSTEM, SystemUtils.b));
                    } else if (true) {
                        this.chat(s, true);
                        // CraftBukkit end - the below is for reference. :)
        """);
        source.replace("before PlayerConnection/c(String)/plus_assignment", "tail PlayerConnection/c(String)/block [8/8]", """
                    // Spigot start - spam exclusions
                    boolean counted = true;
                    for ( String exclude : org.spigotmc.SpigotConfig.spamExclusions )
                    {
                        if ( exclude != null && s.startsWith( exclude ) )
                        {
                            counted = false;
                            break;
                        }
                    }
                    // Spigot end
                    // CraftBukkit start - replaced with thread safe throttle
                    // this.chatThrottle += 20;
                    if (counted && chatSpamField.addAndGet(this, 20) > 200 && !this.minecraftServer.getPlayerList().isOp(this.player.getProfile())) { // Spigot
                        if (!isSync) {
                            Waitable waitable = new Waitable() {
                                @Override
                                protected Object evaluate() {
                                    PlayerConnection.this.disconnect(new ChatMessage("disconnect.spam"), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM); // Paper - kick event cause
                                    return null;
                                }
                            };

                            this.minecraftServer.processQueue.add(waitable);

                            try {
                                waitable.get();
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            } catch (ExecutionException e) {
                                throw new RuntimeException(e);
                            }
                        } else {
                            this.disconnect(new ChatMessage("disconnect.spam"), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM); // Paper - kick event cause
                        }
                        // CraftBukkit end
        """);
        source.insert("before PlayerConnection/handleCommand(String)", """
            // CraftBukkit start - add method
            public void chat(String s, boolean async) {
                if (s.isEmpty() || this.player.getChatFlags() == EnumChatVisibility.HIDDEN) {
                    return;
                }

                if (!async && s.startsWith("/")) {
                    // Paper Start
                    if (!org.spigotmc.AsyncCatcher.shuttingDown && !org.bukkit.Bukkit.isPrimaryThread()) {
                        final String fCommandLine = s;
                        MinecraftServer.LOGGER.log(org.apache.logging.log4j.Level.ERROR, "Command Dispatched Async: " + fCommandLine);
                        MinecraftServer.LOGGER.log(org.apache.logging.log4j.Level.ERROR, "Please notify author of plugin causing this execution to fix this bug! see: http://bit.ly/1oSiM6C", new Throwable());
                        Waitable wait = new Waitable() {
                            @Override
                            protected Object evaluate() {
                                chat(fCommandLine, false);
                                return null;
                            }
                        };
                        minecraftServer.processQueue.add(wait);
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
                    this.handleCommand(s);
                } else if (this.player.getChatFlags() == EnumChatVisibility.SYSTEM) {
                    // Do nothing, this is coming from a plugin
                // Paper start
                } else if (true) {
                    final ChatProcessor cp = new ChatProcessor(this.minecraftServer, this.player, s, async);
                    cp.process();
                // Paper end
                } else if (false) { // Paper
                    Player player = this.getPlayer(); // Paper
                    AsyncPlayerChatEvent event = new AsyncPlayerChatEvent(async, player, s, new LazyPlayerSet(minecraftServer));
                    this.server.getPluginManager().callEvent(event);

                    if (PlayerChatEvent.getHandlerList().getRegisteredListeners().length != 0) {
                        // Evil plugins still listening to deprecated event
                        final PlayerChatEvent queueEvent = new PlayerChatEvent(player, event.getMessage(), event.getFormat(), event.getRecipients());
                        queueEvent.setCancelled(event.isCancelled());
                        Waitable waitable = new Waitable() {
                            @Override
                            protected Object evaluate() {
                                org.bukkit.Bukkit.getPluginManager().callEvent(queueEvent);

                                if (queueEvent.isCancelled()) {
                                    return null;
                                }

                                String message = String.format(queueEvent.getFormat(), queueEvent.getPlayer().getDisplayName(), queueEvent.getMessage());
                                PlayerConnection.this.minecraftServer.console.sendMessage(message);
                                if (((LazyPlayerSet) queueEvent.getRecipients()).isLazy()) {
                                    for (EntityPlayer recipient : minecraftServer.getPlayerList().players) {
                                        recipient.getBukkitEntity().sendMessage(PlayerConnection.this.player.getUniqueID(), message);
                                    }
                                } else {
                                    for (Player player : queueEvent.getRecipients()) {
                                        player.sendMessage(PlayerConnection.this.player.getUniqueID(), message);
                                    }
                                }
                                return null;
                            }};
                        if (async) {
                            minecraftServer.processQueue.add(waitable);
                        } else {
                            waitable.run();
                        }
                        try {
                            waitable.get();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt(); // This is proper habit for java. If we aren't handling it, pass it on!
                        } catch (ExecutionException e) {
                            throw new RuntimeException("Exception processing chat event", e.getCause());
                        }
                    } else {
                        if (event.isCancelled()) {
                            return;
                        }

                        s = String.format(event.getFormat(), event.getPlayer().getDisplayName(), event.getMessage());
                        minecraftServer.console.sendMessage(s);
                        if (((LazyPlayerSet) event.getRecipients()).isLazy()) {
                            for (EntityPlayer recipient : minecraftServer.getPlayerList().players) {
                                recipient.getBukkitEntity().sendMessage(PlayerConnection.this.player.getUniqueID(), s);
                            }
                        } else {
                            for (Player recipient : event.getRecipients()) {
                                recipient.sendMessage(PlayerConnection.this.player.getUniqueID(), s);
                            }
                        }
                    }
                }
            }
            // CraftBukkit end

        """);
        source.replace("head PlayerConnection/handleCommand(String)", "tail PlayerConnection/handleCommand(String)", """
                MinecraftTimings.playerCommandTimer.startTiming(); // Paper
                // CraftBukkit start - whole method
                if ( org.spigotmc.SpigotConfig.logCommands ) // Spigot
                this.LOGGER.info(this.player.getName() + " issued server command: " + s);

                CraftPlayer player = this.getPlayer();

                PlayerCommandPreprocessEvent event = new PlayerCommandPreprocessEvent(player, s, new LazyPlayerSet(minecraftServer));
                this.server.getPluginManager().callEvent(event);

                if (event.isCancelled()) {
                    MinecraftTimings.playerCommandTimer.stopTiming(); // Paper
                    return;
                }

                try {
                    if (this.server.dispatchCommand(event.getPlayer(), event.getMessage().substring(1))) {
                        return;
                    }
                } catch (org.bukkit.command.CommandException ex) {
                    player.sendMessage(org.bukkit.ChatColor.RED + "An internal error occurred while attempting to perform this command");
                    java.util.logging.Logger.getLogger(PlayerConnection.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
                    return;
                } finally {
                    MinecraftTimings.playerCommandTimer.stopTiming(); // Paper
                }
                // this.minecraftServer.getCommandDispatcher().a(this.player.getCommandListener(), s);
                // CraftBukkit end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInArmAnimation)/call getWorldServer", """
                if (this.player.isFrozen()) return; // CraftBukkit
        """);
        source.insert("before PlayerConnection/a(PacketPlayInArmAnimation)/call b", """
                // CraftBukkit start - Raytrace to look for 'rogue armswings'
                float f1 = this.player.pitch;
                float f2 = this.player.yaw;
                double d0 = this.player.locX();
                double d1 = this.player.locY() + (double) this.player.getHeadHeight();
                double d2 = this.player.locZ();
                Vec3D vec3d = new Vec3D(d0, d1, d2);

                float f3 = MathHelper.cos(-f2 * 0.017453292F - 3.1415927F);
                float f4 = MathHelper.sin(-f2 * 0.017453292F - 3.1415927F);
                float f5 = -MathHelper.cos(-f1 * 0.017453292F);
                float f6 = MathHelper.sin(-f1 * 0.017453292F);
                float f7 = f4 * f5;
                float f8 = f3 * f5;
                double d3 = player.playerInteractManager.getGameMode()== EnumGamemode.CREATIVE ? 5.0D : 4.5D;
                Vec3D vec3d1 = vec3d.add((double) f7 * d3, (double) f6 * d3, (double) f8 * d3);
                MovingObjectPosition movingobjectposition = this.player.world.rayTrace(new RayTrace(vec3d, vec3d1, RayTrace.BlockCollisionOption.OUTLINE, RayTrace.FluidCollisionOption.NONE, player));

                if (movingobjectposition == null || movingobjectposition.getType() != MovingObjectPosition.EnumMovingObjectType.BLOCK || this.player.playerInteractManager.getGameMode() == EnumGamemode.ADVENTURE) { // Paper - call PlayerInteractEvent when left-clicking on a block in adventure mode
                    CraftEventFactory.callPlayerInteractEvent(this.player, Action.LEFT_CLICK_AIR, this.player.inventory.getItemInHand(), EnumHand.MAIN_HAND);
                }

                // Arm swing animation
                io.papermc.paper.event.player.PlayerArmSwingEvent event = new io.papermc.paper.event.player.PlayerArmSwingEvent(this.getPlayer(), packetplayinarmanimation.getHand() == EnumHand.MAIN_HAND ? org.bukkit.inventory.EquipmentSlot.HAND : org.bukkit.inventory.EquipmentSlot.OFF_HAND); // Paper
                this.server.getPluginManager().callEvent(event);

                if (event.isCancelled()) return;
                // CraftBukkit end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInEntityAction)/call getWorldServer", """
                // CraftBukkit start
                if (this.player.dead) return;
                switch (packetplayinentityaction.c()) {
                    case PRESS_SHIFT_KEY:
                    case RELEASE_SHIFT_KEY:
                        PlayerToggleSneakEvent event = new PlayerToggleSneakEvent(this.getPlayer(), packetplayinentityaction.c() == PacketPlayInEntityAction.EnumPlayerAction.PRESS_SHIFT_KEY);
                        this.server.getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return;
                        }
                        break;
                    case START_SPRINTING:
                    case STOP_SPRINTING:
                        PlayerToggleSprintEvent e2 = new PlayerToggleSprintEvent(this.getPlayer(), packetplayinentityaction.c() == PacketPlayInEntityAction.EnumPlayerAction.START_SPRINTING);
                        this.server.getPluginManager().callEvent(e2);

                        if (e2.isCancelled()) {
                            return;
                        }
                        break;
                }
                // CraftBukkit end
        """);
        source.insert("before PlayerConnection/a(PacketPlayInEntityAction)/break [1/9]", """

                    // Paper start - Hang on!
                    if (this.player.world.paperConfig.parrotsHangOnBetter) {
                        this.player.releaseShoulderEntities();
                    }
                    // Paper end

        """);
        source.insert("before PlayerConnection/a(PacketPlayInUseEntity)/worldserver", """
                if (this.player.isFrozen()) return; // CraftBukkit
        """);
        source.insert("after PlayerConnection/a(PacketPlayInUseEntity)/entity", """
                // Spigot Start
                if ( entity == player && !player.isSpectator() )
                {
                    disconnect( "Cannot interact with self!", org.bukkit.event.player.PlayerKickEvent.Cause.SELF_INTERACTION ); // Paper - kick event cause
                    return;
                }
                // Spigot End
        """);
        source.insert("before PlayerConnection/a(PacketPlayInUseEntity)/access INTERACT", """
                        ItemStack itemInHand = this.player.b(packetplayinuseentity.c() == null ? EnumHand.MAIN_HAND : packetplayinuseentity.c()); // CraftBukkit

                        if (packetplayinuseentity.b() == PacketPlayInUseEntity.EnumEntityUseAction.INTERACT
                                || packetplayinuseentity.b() == PacketPlayInUseEntity.EnumEntityUseAction.INTERACT_AT) {
                            // CraftBukkit start
                            boolean triggerLeashUpdate = itemInHand != null && itemInHand.getItem() == Items.LEAD && entity instanceof EntityInsentient;
                            Item origItem = this.player.inventory.getItemInHand() == null ? null : this.player.inventory.getItemInHand().getItem();
                            PlayerInteractEntityEvent event;
                            if (packetplayinuseentity.b() == PacketPlayInUseEntity.EnumEntityUseAction.INTERACT) {
                                event = new PlayerInteractEntityEvent((Player) this.getPlayer(), entity.getBukkitEntity(), (packetplayinuseentity.c() == EnumHand.OFF_HAND) ? EquipmentSlot.OFF_HAND : EquipmentSlot.HAND);
                            } else {
                                Vec3D target = packetplayinuseentity.d();
                                event = new PlayerInteractAtEntityEvent((Player) this.getPlayer(), entity.getBukkitEntity(), new org.bukkit.util.Vector(target.x, target.y, target.z), (packetplayinuseentity.c() == EnumHand.OFF_HAND) ? EquipmentSlot.OFF_HAND : EquipmentSlot.HAND);
                            }
                            this.server.getPluginManager().callEvent(event);

                            // Fish bucket - SPIGOT-4048
                            if ((entity instanceof EntityFish && origItem != null && origItem.getItem() == Items.WATER_BUCKET) && (event.isCancelled() || this.player.inventory.getItemInHand() == null || this.player.inventory.getItemInHand().getItem() != origItem)) {
                                this.sendPacket(new PacketPlayOutSpawnEntityLiving((EntityFish) entity));
                                this.player.updateInventory(this.player.activeContainer);
                            }

                            if (triggerLeashUpdate && (event.isCancelled() || this.player.inventory.getItemInHand() == null || this.player.inventory.getItemInHand().getItem() != origItem)) {
                                // Refresh the current leash state
                                this.sendPacket(new PacketPlayOutAttachEntity(entity, ((EntityInsentient) entity).getLeashHolder()));
                            }

                            if (event.isCancelled() || this.player.inventory.getItemInHand() == null || this.player.inventory.getItemInHand().getItem() != origItem) {
                                // Refresh the current entity metadata
                                // Paper start - update entity for all players
                                PacketPlayOutEntityMetadata packet = new PacketPlayOutEntityMetadata(entity.getId(), entity.getDataWatcher(), true);
                                if (entity.tracker != null) {
                                    entity.tracker.broadcast(packet);
                                } else {
                                    this.sendPacket(packet);
                                }
                                // Paper end
                            }

                            if (event.isCancelled()) {
                                this.player.updateInventory(this.player.activeContainer); // Paper - Refresh player inventory
                                return;
                            }
                            // CraftBukkit end
                        }

        """);
        source.insert("before PlayerConnection/a(PacketPlayInUseEntity)/access INTERACT_AT", """
                            // CraftBukkit start
                            if (!itemInHand.isEmpty() && itemInHand.getCount() <= -1) {
                                this.player.updateInventory(this.player.activeContainer);
                            }
                            // CraftBukkit end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInUseEntity)/call d", """
                            // CraftBukkit start
                            if (!itemInHand.isEmpty() && itemInHand.getCount() <= -1) {
                                this.player.updateInventory(this.player.activeContainer);
                            }
                            // CraftBukkit end
        """);
        source.replace("before PlayerConnection/a(PacketPlayInUseEntity)/instance_of", "before PlayerConnection/a(PacketPlayInUseEntity)/call warn", """
                            if (entity instanceof EntityItem || entity instanceof EntityExperienceOrb || entity instanceof EntityArrow || (entity == this.player && !player.isSpectator())) { // CraftBukkit
                                this.disconnect(new ChatMessage("multiplayer.disconnect.invalid_entity_attacked"), org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_ENTITY_ATTACKED); // Paper - kick event cause
        """);
        source.insert("after PlayerConnection/a(PacketPlayInUseEntity)/call attack", """

                            // CraftBukkit start
                            if (!itemInHand.isEmpty() && itemInHand.getCount() <= -1) {
                                this.player.updateInventory(this.player.activeContainer);
                            }
                            // CraftBukkit end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInUseEntity)/if [1/6]", """
                // Paper start - fire event
                else {
                    this.server.getPluginManager().callEvent(new com.destroystokyo.paper.event.player.PlayerUseUnknownEntityEvent(
                        this.getPlayer(),
                        packetplayinuseentity.getEntityId(),
                        packetplayinuseentity.b() == PacketPlayInUseEntity.EnumEntityUseAction.ATTACK,
                        packetplayinuseentity.c() == EnumHand.MAIN_HAND ? EquipmentSlot.HAND : EquipmentSlot.OFF_HAND
                    ));
                }
                // Paper end
        """);
        source.replace("after PlayerConnection/a(PacketPlayInClientCommand)/assignment [1/3]", "before PlayerConnection/a(PacketPlayInClientCommand)/access v", """
                            this.player = this.minecraftServer.getPlayerList().moveToWorld(this.player, this.minecraftServer.getWorldServer(this.player.getSpawnDimension()), true, null, true, org.bukkit.event.player.PlayerRespawnEvent.RespawnFlag.END_PORTAL); // Paper - add isEndCreditsRespawn argument
        """);
        source.replace("after PlayerConnection/a(PacketPlayInClientCommand)/call isHardcore", "before PlayerConnection/a(PacketPlayInClientCommand)/call get", """
                                this.player.setGamemode(EnumGamemode.SPECTATOR, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.HARDCORE_DEATH, null); // Paper
        """);
        source.insert("head PlayerConnection/a(PacketPlayInCloseWindow)/block", """
                // Paper start
                handleContainerClose(packetplayinclosewindow, InventoryCloseEvent.Reason.PLAYER);
            }
            public void handleContainerClose(PacketPlayInCloseWindow packetplayinclosewindow, InventoryCloseEvent.Reason reason) {
                // Paper end
        """);
        source.insert("before PlayerConnection/a(PacketPlayInCloseWindow)/call o", """

                if (this.player.isFrozen()) return; // CraftBukkit
                CraftEventFactory.handleInventoryCloseEvent(this.player, reason); // CraftBukkit // Paper

        """);
        source.insert("after PlayerConnection/a(PacketPlayInWindowClick)/call getWorldServer", """
                if (this.player.isFrozen()) return; // CraftBukkit
        """);
        source.replace("before PlayerConnection/a(PacketPlayInWindowClick)/equal_to", "before PlayerConnection/a(PacketPlayInWindowClick)/nonnulllist", """
                if (this.player.activeContainer.windowId == packetplayinwindowclick.b() && this.player.activeContainer.c(this.player) && this.player.activeContainer.canUse(this.player)) { // CraftBukkit
                    boolean cancelled = this.player.isSpectator(); // CraftBukkit - see below if
                    if (false/*this.player.isSpectator()*/) { // CraftBukkit
        """);
        source.replace("PlayerConnection/a(PacketPlayInWindowClick)/call d", """
                        // CraftBukkit start - Call InventoryClickEvent
                        if (packetplayinwindowclick.c() < -1 && packetplayinwindowclick.c() != -999) {
                            return;
                        }
        """);
        source.insert("before PlayerConnection/a(PacketPlayInWindowClick)/call f", """
                        InventoryView inventory = this.player.activeContainer.getBukkitView();
                        SlotType type = inventory.getSlotType(packetplayinwindowclick.c());

                        InventoryClickEvent event;
                        ClickType click = ClickType.UNKNOWN;
                        InventoryAction action = InventoryAction.UNKNOWN;

                        ItemStack itemstack = ItemStack.b;

                        switch (packetplayinwindowclick.g()) {
                            case PICKUP:
                                if (packetplayinwindowclick.d() == 0) {
                                    click = ClickType.LEFT;
                                } else if (packetplayinwindowclick.d() == 1) {
                                    click = ClickType.RIGHT;
                                }
                                if (packetplayinwindowclick.d() == 0 || packetplayinwindowclick.d() == 1) {
                                    action = InventoryAction.NOTHING; // Don't want to repeat ourselves
                                    if (packetplayinwindowclick.c() == -999) {
                                        if (!player.inventory.getCarried().isEmpty()) {
                                            action = packetplayinwindowclick.d() == 0 ? InventoryAction.DROP_ALL_CURSOR : InventoryAction.DROP_ONE_CURSOR;
                                        }
                                    } else if (packetplayinwindowclick.c() < 0)  {
                                        action = InventoryAction.NOTHING;
                                    } else {
                                        Slot slot = this.player.activeContainer.getSlot(packetplayinwindowclick.c());
                                        if (slot != null) {
                                            ItemStack clickedItem = slot.getItem();
                                            ItemStack cursor = player.inventory.getCarried();
                                            if (clickedItem.isEmpty()) {
                                                if (!cursor.isEmpty()) {
                                                    action = packetplayinwindowclick.d() == 0 ? InventoryAction.PLACE_ALL : InventoryAction.PLACE_ONE;
                                                }
                                            } else if (slot.isAllowed(player)) {
                                                if (cursor.isEmpty()) {
                                                    action = packetplayinwindowclick.d() == 0 ? InventoryAction.PICKUP_ALL : InventoryAction.PICKUP_HALF;
                                                } else if (slot.isAllowed(cursor)) {
                                                    if (clickedItem.doMaterialsMatch(cursor) && ItemStack.equals(clickedItem, cursor)) {
                                                        int toPlace = packetplayinwindowclick.d() == 0 ? cursor.getCount() : 1;
                                                        toPlace = Math.min(toPlace, clickedItem.getMaxStackSize() - clickedItem.getCount());
                                                        toPlace = Math.min(toPlace, slot.inventory.getMaxStackSize() - clickedItem.getCount());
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
                                                        action = InventoryAction.SWAP_WITH_CURSOR;
                                                    }
                                                } else if (cursor.getItem() == clickedItem.getItem() && ItemStack.equals(cursor, clickedItem)) {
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
                                if (packetplayinwindowclick.d() == 0) {
                                    click = ClickType.SHIFT_LEFT;
                                } else if (packetplayinwindowclick.d() == 1) {
                                    click = ClickType.SHIFT_RIGHT;
                                }
                                if (packetplayinwindowclick.d() == 0 || packetplayinwindowclick.d() == 1) {
                                    if (packetplayinwindowclick.c() < 0) {
                                        action = InventoryAction.NOTHING;
                                    } else {
                                        Slot slot = this.player.activeContainer.getSlot(packetplayinwindowclick.c());
                                        if (slot != null && slot.isAllowed(this.player) && slot.hasItem()) {
                                            action = InventoryAction.MOVE_TO_OTHER_INVENTORY;
                                        } else {
                                            action = InventoryAction.NOTHING;
                                        }
                                    }
                                }
                                break;
                            case SWAP:
                                if ((packetplayinwindowclick.d() >= 0 && packetplayinwindowclick.d() < 9) || packetplayinwindowclick.d() == 40) {
                                    click = (packetplayinwindowclick.d() == 40) ? ClickType.SWAP_OFFHAND : ClickType.NUMBER_KEY;
                                    Slot clickedSlot = this.player.activeContainer.getSlot(packetplayinwindowclick.c());
                                    if (clickedSlot.isAllowed(player)) {
                                        ItemStack hotbar = this.player.inventory.getItem(packetplayinwindowclick.d());
                                        boolean canCleanSwap = hotbar.isEmpty() || (clickedSlot.inventory == player.inventory && clickedSlot.isAllowed(hotbar)); // the slot will accept the hotbar item
                                        if (clickedSlot.hasItem()) {
                                            if (canCleanSwap) {
                                                action = InventoryAction.HOTBAR_SWAP;
                                            } else {
                                                action = InventoryAction.HOTBAR_MOVE_AND_READD;
                                            }
                                        } else if (!clickedSlot.hasItem() && !hotbar.isEmpty() && clickedSlot.isAllowed(hotbar)) {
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
                                if (packetplayinwindowclick.d() == 2) {
                                    click = ClickType.MIDDLE;
                                    if (packetplayinwindowclick.c() < 0) {
                                        action = InventoryAction.NOTHING;
                                    } else {
                                        Slot slot = this.player.activeContainer.getSlot(packetplayinwindowclick.c());
                                        if (slot != null && slot.hasItem() && player.abilities.canInstantlyBuild && player.inventory.getCarried().isEmpty()) {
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
                                if (packetplayinwindowclick.c() >= 0) {
                                    if (packetplayinwindowclick.d() == 0) {
                                        click = ClickType.DROP;
                                        Slot slot = this.player.activeContainer.getSlot(packetplayinwindowclick.c());
                                        if (slot != null && slot.hasItem() && slot.isAllowed(player) && !slot.getItem().isEmpty() && slot.getItem().getItem() != Item.getItemOf(Blocks.AIR)) {
                                            action = InventoryAction.DROP_ONE_SLOT;
                                        } else {
                                            action = InventoryAction.NOTHING;
                                        }
                                    } else if (packetplayinwindowclick.d() == 1) {
                                        click = ClickType.CONTROL_DROP;
                                        Slot slot = this.player.activeContainer.getSlot(packetplayinwindowclick.c());
                                        if (slot != null && slot.hasItem() && slot.isAllowed(player) && !slot.getItem().isEmpty() && slot.getItem().getItem() != Item.getItemOf(Blocks.AIR)) {
                                            action = InventoryAction.DROP_ALL_SLOT;
                                        } else {
                                            action = InventoryAction.NOTHING;
                                        }
                                    }
                                } else {
                                    // Sane default (because this happens when they are holding nothing. Don't ask why.)
                                    click = ClickType.LEFT;
                                    if (packetplayinwindowclick.d() == 1) {
                                        click = ClickType.RIGHT;
                                    }
                                    action = InventoryAction.NOTHING;
                                }
                                break;
                            case QUICK_CRAFT:
                                itemstack = this.player.activeContainer.a(packetplayinwindowclick.c(), packetplayinwindowclick.d(), packetplayinwindowclick.g(), this.player);
                                break;
                            case PICKUP_ALL:
                                click = ClickType.DOUBLE_CLICK;
                                action = InventoryAction.NOTHING;
                                if (packetplayinwindowclick.c() >= 0 && !this.player.inventory.getCarried().isEmpty()) {
                                    ItemStack cursor = this.player.inventory.getCarried();
                                    action = InventoryAction.NOTHING;
                                    // Quick check for if we have any of the item
                                    if (inventory.getTopInventory().contains(CraftMagicNumbers.getMaterial(cursor.getItem())) || inventory.getBottomInventory().contains(CraftMagicNumbers.getMaterial(cursor.getItem()))) {
                                        action = InventoryAction.COLLECT_TO_CURSOR;
                                    }
                                }
                                break;
                            default:
                                break;
                        }

                        if (packetplayinwindowclick.g() != InventoryClickType.QUICK_CRAFT) {
                            if (click == ClickType.NUMBER_KEY) {
                                event = new InventoryClickEvent(inventory, type, packetplayinwindowclick.c(), click, action, packetplayinwindowclick.d());
                            } else {
                                event = new InventoryClickEvent(inventory, type, packetplayinwindowclick.c(), click, action);
                            }

                            org.bukkit.inventory.Inventory top = inventory.getTopInventory();
                            if (packetplayinwindowclick.c() == 0 && top instanceof CraftingInventory) {
                                org.bukkit.inventory.Recipe recipe = ((CraftingInventory) top).getRecipe();
                                if (recipe != null) {
                                    if (click == ClickType.NUMBER_KEY) {
                                        event = new CraftItemEvent(recipe, inventory, type, packetplayinwindowclick.c(), click, action, packetplayinwindowclick.d());
                                    } else {
                                        event = new CraftItemEvent(recipe, inventory, type, packetplayinwindowclick.c(), click, action);
                                    }
                                }
                            }

                            if (packetplayinwindowclick.c() == 2 && top instanceof SmithingInventory) {
                                org.bukkit.inventory.ItemStack result = ((SmithingInventory) top).getResult();
                                if (result != null) {
                                    if (click == ClickType.NUMBER_KEY) {
                                        event = new SmithItemEvent(inventory, type, packetplayinwindowclick.c(), click, action, packetplayinwindowclick.d());
                                    } else {
                                        event = new SmithItemEvent(inventory, type, packetplayinwindowclick.c(), click, action);
                                    }
                                }
                            }

                            event.setCancelled(cancelled);
                            Container oldContainer = this.player.activeContainer; // SPIGOT-1224
                            server.getPluginManager().callEvent(event);
                            if (this.player.activeContainer != oldContainer) {
                                return;
                            }

                            switch (event.getResult()) {
                                case ALLOW:
                                case DEFAULT:
                                    itemstack = this.player.activeContainer.a(packetplayinwindowclick.c(), packetplayinwindowclick.d(), packetplayinwindowclick.g(), this.player);
                                    break;
                                case DENY:
                                    /* Needs enum constructor in InventoryAction
                                    if (action.modifiesOtherSlots()) {

                                    } else {
                                        if (action.modifiesCursor()) {
                                            this.player.playerConnection.sendPacket(new Packet103SetSlot(-1, -1, this.player.inventory.getCarried()));
                                        }
                                        if (action.modifiesClicked()) {
                                            this.player.playerConnection.sendPacket(new Packet103SetSlot(this.player.activeContainer.windowId, packet102windowclick.slot, this.player.activeContainer.getSlot(packet102windowclick.slot).getItem()));
                                        }
                                    }*/
                                    switch (action) {
                                        // Modified other slots
                                        case PICKUP_ALL:
                                        case MOVE_TO_OTHER_INVENTORY:
                                        case HOTBAR_MOVE_AND_READD:
                                        case HOTBAR_SWAP:
                                        case COLLECT_TO_CURSOR:
                                        case UNKNOWN:
                                            this.player.updateInventory(this.player.activeContainer);
                                            break;
                                        // Modified cursor and clicked
                                        case PICKUP_SOME:
                                        case PICKUP_HALF:
                                        case PICKUP_ONE:
                                        case PLACE_ALL:
                                        case PLACE_SOME:
                                        case PLACE_ONE:
                                        case SWAP_WITH_CURSOR:
                                            this.player.playerConnection.sendPacket(new PacketPlayOutSetSlot(-1, -1, this.player.inventory.getCarried()));
                                            this.player.playerConnection.sendPacket(new PacketPlayOutSetSlot(this.player.activeContainer.windowId, packetplayinwindowclick.c(), this.player.activeContainer.getSlot(packetplayinwindowclick.c()).getItem()));
                                            break;
                                        // Modified clicked only
                                        case DROP_ALL_SLOT:
                                        case DROP_ONE_SLOT:
                                            this.player.playerConnection.sendPacket(new PacketPlayOutSetSlot(this.player.activeContainer.windowId, packetplayinwindowclick.c(), this.player.activeContainer.getSlot(packetplayinwindowclick.c()).getItem()));
                                            break;
                                        // Modified cursor only
                                        case DROP_ALL_CURSOR:
                                        case DROP_ONE_CURSOR:
                                        case CLONE_STACK:
                                            this.player.playerConnection.sendPacket(new PacketPlayOutSetSlot(-1, -1, this.player.inventory.getCarried()));
                                            break;
                                        // Nothing
                                        case NOTHING:
                                            break;
                                    }
                                    return;
                            }

                            if (event instanceof CraftItemEvent || event instanceof SmithItemEvent) {
                                // Need to update the inventory on crafting to
                                // correctly support custom recipes
                                player.updateInventory(player.activeContainer);
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInAutoRecipe)/modifiers", """
                // Paper start
                if (!Bukkit.isPrimaryThread()) {
                    if (recipeSpamPackets.addAndGet(PaperConfig.autoRecipeIncrement) > PaperConfig.autoRecipeLimit) {
                        minecraftServer.scheduleOnMain(() -> this.disconnect(new ChatMessage("disconnect.spam", new Object[0]), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM)); // Paper - kick event cause
                        return;
                    }
                }
                // Paper end
        """);
        source.replace("after PlayerConnection/a(PacketPlayInAutoRecipe)/call b", "after PlayerConnection/a(PacketPlayInAutoRecipe)/call ifPresent", """
                    // Paper start - fire event for clicking recipes in the recipe book
                    com.destroystokyo.paper.event.player.PlayerRecipeBookClickEvent event = new com.destroystokyo.paper.event.player.PlayerRecipeBookClickEvent(
                        player.getBukkitEntity(), org.bukkit.craftbukkit.util.CraftNamespacedKey.fromMinecraft(packetplayinautorecipe.c()), packetplayinautorecipe.d());
                    if (event.callEvent()) {
                        this.minecraftServer.getCraftingManager().getRecipe(org.bukkit.craftbukkit.util.CraftNamespacedKey.toMinecraft(event.getRecipe())).ifPresent((irecipe) -> {
                            ((ContainerRecipeBook) this.player.activeContainer).a(event.isMakeAll(), irecipe, this.player);
                        });
                    }
                    // Paper end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInEnchantItem)/call getWorldServer", """
                if (this.player.isFrozen()) return; // CraftBukkit
        """);
        source.replace("PlayerConnection/a(PacketPlayInSetCreativeSlot)/call hasKey", """
                    if (!itemstack.isEmpty() && nbttagcompound != null && nbttagcompound.hasKey("x") && nbttagcompound.hasKey("y") && nbttagcompound.hasKey("z") && this.player.getBukkitEntity().hasPermission("minecraft.nbt.copy")) { // Spigot
        """);
        source.insert("after PlayerConnection/a(PacketPlayInSetCreativeSlot)/flag2", """
                    if (flag || (flag1 && !ItemStack.matches(this.player.defaultContainer.getSlot(packetplayinsetcreativeslot.b()).getItem(), packetplayinsetcreativeslot.getItemStack()))) { // Insist on valid slot
                        // CraftBukkit start - Call click event
                        InventoryView inventory = this.player.defaultContainer.getBukkitView();
                        org.bukkit.inventory.ItemStack item = CraftItemStack.asBukkitCopy(packetplayinsetcreativeslot.getItemStack());

                        SlotType type = SlotType.QUICKBAR;
                        if (flag) {
                            type = SlotType.OUTSIDE;
                        } else if (packetplayinsetcreativeslot.b() < 36) {
                            if (packetplayinsetcreativeslot.b() >= 5 && packetplayinsetcreativeslot.b() < 9) {
                                type = SlotType.ARMOR;
                            } else {
                                type = SlotType.CONTAINER;
                            }
                        }
                        InventoryCreativeEvent event = new InventoryCreativeEvent(inventory, type, flag ? -999 : packetplayinsetcreativeslot.b(), item);
                        server.getPluginManager().callEvent(event);

                        itemstack = CraftItemStack.asNMSCopy(event.getCursor());

                        switch (event.getResult()) {
                        case ALLOW:
                            // Plugin cleared the id / stacksize checks
                            flag2 = true;
                            break;
                        case DEFAULT:
                            break;
                        case DENY:
                            // Reset the slot
                            if (packetplayinsetcreativeslot.b() >= 0) {
                                this.player.playerConnection.sendPacket(new PacketPlayOutSetSlot(this.player.defaultContainer.windowId, packetplayinsetcreativeslot.b(), this.player.defaultContainer.getSlot(packetplayinsetcreativeslot.b()).getItem()));
                                this.player.playerConnection.sendPacket(new PacketPlayOutSetSlot(-1, -1, ItemStack.b));
                            }
                            return;
                        }
                    }
                    // CraftBukkit end
        """);
        source.insert("before PlayerConnection/a(PacketPlayInTransaction)/i", """
                if (this.player.isFrozen()) return; // CraftBukkit
        """);
        source.insert("head PlayerConnection/a(PacketPlayInUpdateSign, List<String>)", """
                if (this.player.isFrozen()) return; // CraftBukkit
        """);
        source.replace("PlayerConnection/a(PacketPlayInUpdateSign, List<String>)/call d", """
                    if (!tileentitysign.d() || tileentitysign.signEditor == null || !tileentitysign.signEditor.equals(this.player.getUniqueID())) {
        """);
        source.insert("after PlayerConnection/a(PacketPlayInUpdateSign, List<String>)/call warn", """
                        this.sendPacket(tileentity.getUpdatePacket()); // CraftBukkit
        """);
        source.insert("before PlayerConnection/a(PacketPlayInUpdateSign, List<String>)/i", """
                    // CraftBukkit start // Paper start - Adventure
                    List<net.kyori.adventure.text.Component> lines = new java.util.ArrayList<>();

        """);
        source.replace("after PlayerConnection/a(PacketPlayInUpdateSign, List<String>)/i", "after PlayerConnection/a(PacketPlayInUpdateSign, List<String>)/call a", """
                        // Paper start - cap line length - modified clients can send longer data than normal
                        String currentLine = list.get(i);
                        if (MAX_SIGN_LINE_LENGTH > 0 && currentLine.length() > MAX_SIGN_LINE_LENGTH) {
                            // This handles multibyte characters as 1
                            int offset = currentLine.codePoints().limit(MAX_SIGN_LINE_LENGTH).map(Character::charCount).sum();
                            if (offset < currentLine.length()) {
                                list.set(i, currentLine = currentLine.substring(0, offset));
                            }
                        }
                        // Paper end
                        lines.add(net.kyori.adventure.text.Component.text(SharedConstants.filterAllowedChatCharacters(currentLine))); // Paper - Replaced with anvil color stripping method to stop exploits that allow colored signs to be created.
        """);
        source.insert("after PlayerConnection/a(PacketPlayInUpdateSign, List<String>)/for_loop", """
                    SignChangeEvent event = new SignChangeEvent(org.bukkit.craftbukkit.block.CraftBlock.at(worldserver, blockposition), this.getPlayer(), lines);
                    this.server.getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        for (int i = 0; i < 4; i++) {
                            tileentitysign.a(i, PaperAdventure.asVanilla(event.line(i)));
                        }
                        // Paper end
                        tileentitysign.isEditable = false;
                     }
                    // CraftBukkit end
        """);
        source.insert("before PlayerConnection/a(PacketPlayInKeepAlive)/call b", """
                //PlayerConnectionUtils.ensureMainThread(packetplayinkeepalive, this, this.player.getWorldServer()); // CraftBukkit // Paper - This shouldn't be on the main thread
        """);
        source.replace("PlayerConnection/a(PacketPlayInKeepAlive)/string_literal", """
                    // Paper start - This needs to be handled on the main thread for plugins
                    minecraftServer.scheduleOnMain(() -> {
                    this.disconnect(new ChatMessage("disconnect.timeout"), org.bukkit.event.player.PlayerKickEvent.Cause.TIMEOUT); // Paper - kick event cause
                    });
                    // Paper end
        """);
        source.replace("before PlayerConnection/a(PacketPlayInAbilities)/assignment", "tail PlayerConnection/a(PacketPlayInAbilities)", """
                // CraftBukkit start
                if (this.player.abilities.canFly && this.player.abilities.isFlying != packetplayinabilities.isFlying()) {
                    PlayerToggleFlightEvent event = new PlayerToggleFlightEvent(this.server.getPlayer(this.player), packetplayinabilities.isFlying());
                    this.server.getPluginManager().callEvent(event);
                    if (!event.isCancelled()) {
                        this.player.abilities.isFlying = packetplayinabilities.isFlying(); // Actually set the player's flying status
                    } else {
                        this.player.updateAbilities(); // Tell the player their ability was reverted
                    }
                }
                // CraftBukkit end
        """);
        source.insert("before PlayerConnection/a(PacketPlayInCustomPayload)", """
            // CraftBukkit start
            private static final MinecraftKey CUSTOM_REGISTER = new MinecraftKey("register");
            private static final MinecraftKey CUSTOM_UNREGISTER = new MinecraftKey("unregister");

            private static final MinecraftKey MINECRAFT_BRAND = new MinecraftKey("brand"); // Paper - Brand support

        """);
        source.replace("head PlayerConnection/a(PacketPlayInCustomPayload)", "after PlayerConnection/a(PacketPlayInCustomPayload)", """
            public void a(PacketPlayInCustomPayload packetplayincustompayload) {
                PlayerConnectionUtils.ensureMainThread(packetplayincustompayload, this, this.player.getWorldServer());
                if (packetplayincustompayload.tag.equals(CUSTOM_REGISTER)) {
                    try {
                        String channels = packetplayincustompayload.data.toString(com.google.common.base.Charsets.UTF_8);
                        for (String channel : channels.split("\\0")) {
                            getPlayer().addChannel(channel);
                        }
                    } catch (Exception ex) {
                        PlayerConnection.LOGGER.error("Couldn\\'t register custom payload", ex);
                        this.disconnect("Invalid payload REGISTER!", org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PAYLOAD); // Paper - kick event cause
                    }
                } else if (packetplayincustompayload.tag.equals(CUSTOM_UNREGISTER)) {
                    try {
                        String channels = packetplayincustompayload.data.toString(com.google.common.base.Charsets.UTF_8);
                        for (String channel : channels.split("\\0")) {
                            getPlayer().removeChannel(channel);
                        }
                    } catch (Exception ex) {
                        PlayerConnection.LOGGER.error("Couldn\\'t unregister custom payload", ex);
                        this.disconnect("Invalid payload UNREGISTER!", org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PAYLOAD); // Paper - kick event cause
                    }
                } else {
                    try {
                        byte[] data = new byte[packetplayincustompayload.data.readableBytes()];
                        packetplayincustompayload.data.readBytes(data);

                        // Paper start - Brand support
                        if (packetplayincustompayload.tag.equals(MINECRAFT_BRAND)) {
                            try {
                                this.clientBrandName = new PacketDataSerializer(Unpooled.copiedBuffer(data)).readUTF(256);
                            } catch (StringIndexOutOfBoundsException ex) {
                                this.clientBrandName = "illegal";
                            }
                        }
                        // Paper end
                        server.getMessenger().dispatchIncomingMessage(player.getBukkitEntity(), packetplayincustompayload.tag.toString(), data);
                    } catch (Exception ex) {
                        PlayerConnection.LOGGER.error("Couldn\\'t dispatch custom payload", ex);
                        this.disconnect("Invalid custom payload!", org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PAYLOAD); // Paper - kick event cause
                    }
                }

            }

            // Paper start - brand support
            public String getClientBrandName() {
                return clientBrandName;
            }
            // Paper end

            public final boolean isDisconnected() {
                return (!this.player.joining && !this.networkManager.isConnected()) || this.processedDisconnect; // Paper
            }
            // CraftBukkit end
        """);
        source.replace("after PlayerConnection/a(PacketPlayInDifficultyChange)/call k", "after PlayerConnection/a(PacketPlayInDifficultyChange)/call a", """
                    //this.minecraftServer.a(packetplayindifficultychange.b(), false); // Paper - don't allow clients to change this
        """);
    }
}
