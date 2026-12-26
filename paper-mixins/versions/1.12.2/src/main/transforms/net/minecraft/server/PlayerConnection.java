package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerConnection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Set", """
        import java.util.List;
        """);
        source.insert("after access Logger", """

        // CraftBukkit start
        import java.util.HashSet;
        import java.util.concurrent.ExecutionException;
        import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.entity.CraftPlayer;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.craftbukkit.util.CraftChatMessage;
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
        import org.bukkit.event.inventory.InventoryCreativeEvent;
        import org.bukkit.event.inventory.InventoryType.SlotType;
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
        import org.bukkit.util.NumberConversions;
        import com.destroystokyo.paper.event.player.IllegalPacketEvent; // Paper
        import com.destroystokyo.paper.event.player.PlayerJumpEvent; // Paper
        import co.aikar.timings.MinecraftTimings; // Paper
        // CraftBukkit end
        """);
        source.replace("after PlayerConnection/e", "before PlayerConnection/j", """
            private long f = getCurrentMillis(); private void setLastPing(long lastPing) { this.f = lastPing;}; private long getLastPing() { return this.f;}; // Paper - OBFHELPER - set ping to delay initial
            private boolean g; private void setPendingPing(boolean isPending) { this.g = isPending;}; private boolean isPendingPing() { return this.g;}; // Paper - OBFHELPER
            private long h; private void setKeepAliveID(long keepAliveID) { this.h = keepAliveID;}; private long getKeepAliveID() {return this.h; };  // Paper - OBFHELPER
            // CraftBukkit start - multithreaded fields
            private volatile int chatThrottle;
            private static final AtomicIntegerFieldUpdater chatSpamField = AtomicIntegerFieldUpdater.newUpdater(PlayerConnection.class, "chatThrottle");
            private final java.util.concurrent.atomic.AtomicInteger tabSpamLimiter = new java.util.concurrent.atomic.AtomicInteger(); // Paper - configurable tab spam limits
            // CraftBukkit end
        """);
        source.insert("after PlayerConnection/H", """
            private static final long KEEPALIVE_LIMIT = Long.getLong("paper.playerconnection.keepalive", 30) * 1000; // Paper - provide property to set keepalive limit
        """);
        source.insert("tail PlayerConnection/<init>(MinecraftServer, NetworkManager, EntityPlayer)", """

                // CraftBukkit start - add fields and methods
                this.server = minecraftserver.server;
        """);
        source.insert("after PlayerConnection/<init>(MinecraftServer, NetworkManager, EntityPlayer)", """

            private final org.bukkit.craftbukkit.CraftServer server;
            private boolean processedDisconnect;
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
            private final static HashSet<Integer> invalidItems = new HashSet<Integer>(java.util.Arrays.asList(8, 9, 10, 11, 26, 34, 36, 43, 51, 55, 59, 62, 63, 64, 68, 71, 74, 75, 83, 90, 92, 93, 94, 104, 105, 115, 117, 118, 119, 125, 127, 132, 140, 141, 142, 144)); // TODO: Check after every update.
            // CraftBukkit end
        """);
        source.replace("after PlayerConnection/e()/call warn [1/2]", "before PlayerConnection/e()/return [1/2]", """
                        this.disconnect(com.destroystokyo.paper.PaperConfig.flyingKickPlayerMessage); // Paper - use configurable kick message
        """);
        source.replace("after PlayerConnection/e()/call warn [2/2]", "before PlayerConnection/e()/return [2/2]", """
                            this.disconnect(com.destroystokyo.paper.PaperConfig.flyingKickVehicleMessage); // Paper - use configurable kick message
        """);
        source.replace("before PlayerConnection/e()/i", "after PlayerConnection/e()/call sendPacket", """
                // Paper Start - give clients a longer time to respond to pings as per pre 1.12.2 timings
                // This should effectively place the keepalive handling back to "as it was" before 1.12.2
                long currentTime = this.getCurrentMillis();
                long elapsedTime = currentTime - this.getLastPing();
                if (this.isPendingPing()) {
                    // We're pending a ping from the client
                    if (!this.processedDisconnect && elapsedTime >= KEEPALIVE_LIMIT) { // check keepalive limit, don't fire if already disconnected
                        PlayerConnection.LOGGER.warn("{} was kicked due to keepalive timeout!", this.player.getName()); // more info
                        this.disconnect(new ChatMessage("disconnect.timeout"));
                    }
                } else {
                    if (elapsedTime >= 15000L) { // 15 seconds
                        this.setPendingPing(true);
                        this.setLastPing(currentTime);
                        this.setKeepAliveID(currentTime);
                        this.sendPacket(new PacketPlayOutKeepAlive(this.getKeepAliveID()));
        """);
        source.insert("after PlayerConnection/e()/if [6/10]", """
                // Paper end
        """);
        source.insert("after PlayerConnection/e()/call b", """
                // CraftBukkit start
                for (int spam; (spam = this.chatThrottle) > 0 && !chatSpamField.compareAndSet(this, spam, spam - 1); ) ;
                if (tabSpamLimiter.get() > 0) tabSpamLimiter.getAndDecrement(); // Paper - split to seperate variable
                /* Use thread-safe field access instead
        """);
        source.insert("after PlayerConnection/e()/if [8/10]", """
                */
                // CraftBukkit end
        """);
        source.insert("after PlayerConnection/e()/call J", """
                    this.player.resetIdleTimer(); // CraftBukkit - SPIGOT-854
        """);
        source.replace("before PlayerConnection/disconnect(IChatBaseComponent)", "tail PlayerConnection/disconnect(IChatBaseComponent)/anonymous/operationComplete(Future<? super Void>)", """
            // CraftBukkit start
            @Deprecated
            public void disconnect(IChatBaseComponent ichatbasecomponent) {
                disconnect(CraftChatMessage.fromComponent(ichatbasecomponent, EnumChatFormat.WHITE));
            }
            // CraftBukkit end

            public void disconnect(String s) {
                // CraftBukkit start - fire PlayerKickEvent
                if (this.processedDisconnect) {
                    return;
                }
                String leaveMessage = EnumChatFormat.YELLOW + this.player.getName() + " left the game.";

                PlayerKickEvent event = new PlayerKickEvent(this.server.getPlayer(this.player), s, leaveMessage);

                if (this.server.getServer().isRunning()) {
                    this.server.getPluginManager().callEvent(event);
                }

                if (event.isCancelled()) {
                    // Do not kick the player
                    return;
                }
                // Send the possibly modified leave message
                s = event.getReason();
                // CraftBukkit end
                final ChatComponentText chatcomponenttext = new ChatComponentText(s);

                this.networkManager.sendPacket(new PacketPlayOutKickDisconnect(chatcomponenttext), new GenericFutureListener() {
                    public void operationComplete(Future future) throws Exception { // CraftBukkit - decompile error
                        PlayerConnection.this.networkManager.close(chatcomponenttext);
        """);
        source.insert("after PlayerConnection/disconnect(IChatBaseComponent)/new_array", """
                this.a(chatcomponenttext); // CraftBukkit - fire quit instantly
        """);
        source.replace("before PlayerConnection/disconnect(IChatBaseComponent)/new Runnable", "before PlayerConnection/disconnect(IChatBaseComponent)/anonymous/run()", """
                // CraftBukkit - Don't wait
                this.minecraftServer.postToMainThread(new Runnable() {
        """);
        source.replace("after PlayerConnection/disconnect(IChatBaseComponent)/anonymous/run()", "tail PlayerConnection/disconnect(IChatBaseComponent)", """
                });
        """);
        source.replace("PlayerConnection/a(PacketPlayInVehicleMove)/call R", """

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
                        float speed;
                        if (player.abilities.isFlying) {
                            speed = player.abilities.flySpeed * 20f;
                        } else {
                            speed = player.abilities.walkSpeed * 10f;
                        }
                        speed *= 2f; // TODO: Get the speed of the vehicle instead of the player

                        // Paper start - Prevent moving into unloaded chunks
                        if (player.world.paperConfig.preventMovingIntoUnloadedChunks && !worldserver.isChunkLoaded((int) Math.floor(packetplayinvehiclemove.getX()) >> 4, (int) Math.floor(packetplayinvehiclemove.getZ()) >> 4, false)) {
                            this.networkManager.sendPacket(new PacketPlayOutVehicleMove(entity));
                            return;
                        }
                        // Paper end

                        if (d10 - d9 > Math.max(100.0D, Math.pow((double) (org.spigotmc.SpigotConfig.movedTooQuicklyMultiplier * (float) i * speed), 2)) && (!this.minecraftServer.R() || !this.minecraftServer.Q().equals(entity.getName()))) { // Spigot
                        // CraftBukkit end
        """);
        source.replace("before PlayerConnection/a(PacketPlayInVehicleMove)/if [5/6]", "head PlayerConnection/a(PacketPlayInVehicleMove)/block [7/8]", """
                        if (d10 > org.spigotmc.SpigotConfig.movedWronglyThreshold) { // Spigot
        """);
        source.replace("before PlayerConnection/a(PacketPlayInVehicleMove)/call warn [2/2]", "tail PlayerConnection/a(PacketPlayInVehicleMove)/block [7/8]", """
                            PlayerConnection.LOGGER.warn(entity.getName() + " (vehicle of " + this.player.getName() + ") moved wrongly!"); // Paper - More informative
        """);
        source.insert("after PlayerConnection/a(PacketPlayInVehicleMove)/if [5/6]", """
                        Location curPos = this.getPlayer().getLocation(); // Spigot
        """);
        source.insert("before PlayerConnection/a(PacketPlayInVehicleMove)/flag2", """
                        player.setLocation(d3, d4, d5, this.player.yaw, this.player.pitch); // CraftBukkit
        """);
        source.insert("before PlayerConnection/a(PacketPlayInVehicleMove)/call sendPacket [2/2]", """
                            player.setLocation(d3, d4, d5, this.player.yaw, this.player.pitch); // CraftBukkit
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
        source.replace("after PlayerConnection/a(PacketPlayInTeleportAccept)/call x", "after PlayerConnection/a(PacketPlayInTeleportAccept)/call a", """
                if (packetplayinteleportaccept.a() == this.teleportAwait && this.teleportPos != null) { // CraftBukkit
        """);
        source.replace("before PlayerConnection/a(PacketPlayInFlying)/access viewingCredits", "before PlayerConnection/a(PacketPlayInFlying)/equal_to", """
                    if (!this.player.viewingCredits && !this.player.isFrozen()) { // CraftBukkit
        """);
        source.replace("after PlayerConnection/a(PacketPlayInFlying)/if [5/16]", "tail PlayerConnection/a(PacketPlayInFlying)/block [6/21]", """
                            this.allowedPlayerTicks = 20; // CraftBukkit
        """);
        source.insert("tail PlayerConnection/a(PacketPlayInFlying)/block [9/21]", """
                                this.allowedPlayerTicks = 20; // CraftBukkit
        """);
        source.insert("before PlayerConnection/a(PacketPlayInFlying)/d0", """
                                // CraftBukkit - Make sure the move is valid but then reset it for plugins to modify
                                double prevX = player.locX;
                                double prevY = player.locY;
                                double prevZ = player.locZ;
                                float prevYaw = player.yaw;
                                float prevPitch = player.pitch;
                                // CraftBukkit end
        """);
        source.replace("after PlayerConnection/a(PacketPlayInFlying)/d3", "after PlayerConnection/a(PacketPlayInFlying)/d4", """
                                double d4 = packetplayinflying.a(this.player.locX); double toX = d4; // Paper - OBFHELPER
        """);
        source.replace("after PlayerConnection/a(PacketPlayInFlying)/d5", "after PlayerConnection/a(PacketPlayInFlying)/d6", """
                                double d6 = packetplayinflying.c(this.player.locZ); double toZ = d6; // Paper - OBFHELPER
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
                                    float speed;
                                    if (player.abilities.isFlying) {
                                        speed = player.abilities.flySpeed * 20f;
                                    } else {
                                        speed = player.abilities.walkSpeed * 10f;
                                    }

                                    // Paper start - Prevent moving into unloaded chunks
                                    if (player.world.paperConfig.preventMovingIntoUnloadedChunks && (this.player.locX != toX || this.player.locZ != toZ) && !worldserver.isChunkLoaded((int) Math.floor(toX) >> 4, (int) Math.floor(toZ) >> 4, false)) {
                                        this.internalTeleport(this.player.locX, this.player.locY, this.player.locZ, this.player.yaw, this.player.pitch, Collections.emptySet());
                                        return;
                                    }
                                    // Paper end

        """);
        source.replace("PlayerConnection/a(PacketPlayInFlying)/call R", """
                                        if (d11 - d10 > Math.max(f2, Math.pow((double) (org.spigotmc.SpigotConfig.movedTooQuicklyMultiplier * (float) i * speed), 2)) && (!this.minecraftServer.R() || !this.minecraftServer.Q().equals(this.player.getName()))) { // Spigot
                                        // CraftBukkit end
        """);
        source.replace("PlayerConnection/a(PacketPlayInFlying)/call cu", """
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

                                        PlayerJumpEvent event = new PlayerJumpEvent(player, from, to);

                                        if (event.callEvent()) {
                                            this.player.jump();
                                        } else {
                                            from = event.getFrom();
                                            this.internalTeleport(from.getX(), from.getY(), from.getZ(), from.getYaw(), from.getPitch(), Collections.emptySet());
                                            return;
                                        }
                                        // Paper end
        """);
        source.replace("PlayerConnection/a(PacketPlayInFlying)/call isCreative", """
                                    if (!this.player.L() && d11 > org.spigotmc.SpigotConfig.movedWronglyThreshold && !this.player.isSleeping() && !this.player.playerInteractManager.isCreative() && this.player.playerInteractManager.getGameMode() != EnumGamemode.SPECTATOR) { // Spigot
        """);
        source.insert("after PlayerConnection/a(PacketPlayInFlying)/if [15/16]", """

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
                                    // CraftBukkit end
        """);
        source.replace("head PlayerConnection/a(double, double, double, float, float)", "tail PlayerConnection/a(double, double, double, float, float)", """
                this.a(d0, d1, d2, f, f1, Collections.<PacketPlayOutPosition.EnumPlayerTeleportFlags>emptySet());
            }

            // CraftBukkit start - Delegate to teleport(Location)
            public void a(double d0, double d1, double d2, float f, float f1, PlayerTeleportEvent.TeleportCause cause) {
                this.a(d0, d1, d2, f, f1, Collections.<PacketPlayOutPosition.EnumPlayerTeleportFlags>emptySet(), cause);
        """);
        source.insert("head PlayerConnection/a(double, double, double, float, float, Set<PacketPlayOutPosition.EnumPlayerTeleportFlags>)", """
                this.a(d0, d1, d2, f, f1, set, PlayerTeleportEvent.TeleportCause.UNKNOWN);
            }

            public void a(double d0, double d1, double d2, float f, float f1, Set<PacketPlayOutPosition.EnumPlayerTeleportFlags> set, PlayerTeleportEvent.TeleportCause cause) {
                Player player = this.getPlayer();
                Location from = player.getLocation();

                double x = d0;
                double y = d1;
                double z = d2;
                float yaw = f;
                float pitch = f1;
                if (set.contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.X)) {
                    x += from.getX();
                }
                if (set.contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.Y)) {
                    y += from.getY();
                }
                if (set.contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.Z)) {
                    z += from.getZ();
                }
                if (set.contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.Y_ROT)) {
                    yaw += from.getYaw();
                }
                if (set.contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.X_ROT)) {
                    pitch += from.getPitch();
                }


                Location to = new Location(this.getPlayer().getWorld(), x, y, z, yaw, pitch);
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
            }

            public void teleport(Location dest) {
                internalTeleport(dest.getX(), dest.getY(), dest.getZ(), dest.getYaw(), dest.getPitch(), Collections.<PacketPlayOutPosition.EnumPlayerTeleportFlags>emptySet());
            }

            private void internalTeleport(double d0, double d1, double d2, float f, float f1, Set<PacketPlayOutPosition.EnumPlayerTeleportFlags> set) {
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
        source.insert("before PlayerConnection/a(double, double, double, float, float, Set<PacketPlayOutPosition.EnumPlayerTeleportFlags>)/equal_to", """
                // CraftBukkit start - update last location
                this.lastPosX = this.teleportPos.x;
                this.lastPosY = this.teleportPos.y;
                this.lastPosZ = this.teleportPos.z;
                this.lastYaw = f2;
                this.lastPitch = f3;
                // CraftBukkit end

        """);
        source.insert("after PlayerConnection/a(PacketPlayInBlockDig)/call x", """
                if (this.player.isFrozen()) return; // CraftBukkit
        """);
        source.replace("before PlayerConnection/a(PacketPlayInBlockDig)/call a [2/8]", "before PlayerConnection/a(PacketPlayInBlockDig)/use itemstack", """
                        // CraftBukkit start
                        PlayerSwapHandItemsEvent swapItemsEvent = new PlayerSwapHandItemsEvent(getPlayer(), CraftItemStack.asBukkitCopy(itemstack), CraftItemStack.asBukkitCopy(this.player.b(EnumHand.MAIN_HAND)));
                        this.server.getPluginManager().callEvent(swapItemsEvent);
                        if (swapItemsEvent.isCancelled()) {
                            return;
                        }
                        itemstack = CraftItemStack.asNMSCopy(swapItemsEvent.getMainHandItem());
                        this.player.a(EnumHand.OFF_HAND, CraftItemStack.asNMSCopy(swapItemsEvent.getOffHandItem()));
                        // CraftBukkit end
        """);
        source.insert("head PlayerConnection/a(PacketPlayInBlockDig)/block [3/14]", """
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
                                this.disconnect("You dropped your items too quickly (Hacking?)");
                                return;
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInBlockDig)/greater_than", """
                        if (worldserver.isChunkLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4, true)) // Paper - Fix block break desync - Don't send for unloaded chunks
                            this.sendPacket(new PacketPlayOutBlockChange(worldserver, blockposition)); // Paper - Fix block break desync
        """);
        source.insert("after PlayerConnection/a(PacketPlayInBlockDig)/block [9/14]", """
                                // CraftBukkit start - fire PlayerInteractEvent
                                CraftEventFactory.callPlayerInteractEvent(this.player, Action.LEFT_CLICK_BLOCK, blockposition, packetplayinblockdig.b(), this.player.inventory.getItemInHand(), EnumHand.MAIN_HAND);
        """);
        source.insert("tail PlayerConnection/a(PacketPlayInBlockDig)/block [10/14]", """
                                // Update any tile entity data for this block
                                TileEntity tileentity = worldserver.getTileEntity(blockposition);
                                if (tileentity != null) {
                                    this.player.playerConnection.sendPacket(tileentity.getUpdatePacket());
                                }
                                // CraftBukkit end
        """);
        source.insert("tail PlayerConnection/a(PacketPlayInBlockDig)", """
                // CraftBukkit end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInBlockDig)", """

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
        source.insert("after PlayerConnection/a(PacketPlayInUseItem)/call x", """
                if (this.player.isFrozen()) return; // CraftBukkit
                if (!checkLimit(packetplayinuseitem.timestamp)) return; // Spigot - check limit
        """);
        source.insert("after PlayerConnection/a(PacketPlayInUseItem)/plus", """
                    // CraftBukkit start - Check if we can actually do something over this large a distance
                    Location eyeLoc = this.getPlayer().getEyeLocation();
                    double reachDistance = NumberConversions.square(eyeLoc.getX() - blockposition.getX()) + NumberConversions.square(eyeLoc.getY() - blockposition.getY()) + NumberConversions.square(eyeLoc.getZ() - blockposition.getZ());
                    if (reachDistance > (this.getPlayer().getGameMode() == org.bukkit.GameMode.CREATIVE ? CREATIVE_PLACE_DISTANCE_SQUARED : SURVIVAL_PLACE_DISTANCE_SQUARED)) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInBlockPlace)/call x", """
                if (this.player.isFrozen()) return; // CraftBukkit
                if (!checkLimit(packetplayinblockplace.timestamp)) return; // Spigot - check limit
        """);
        source.replace("after PlayerConnection/a(PacketPlayInBlockPlace)/call isEmpty", "after PlayerConnection/a(PacketPlayInBlockPlace)/use worldserver", """
                    // CraftBukkit start
                    // Raytrace to look for 'rogue armswings'
                    float f1 = this.player.pitch;
                    float f2 = this.player.yaw;
                    double d0 = this.player.locX;
                    double d1 = this.player.locY + (double) this.player.getHeadHeight();
                    double d2 = this.player.locZ;
                    Vec3D vec3d = new Vec3D(d0, d1, d2);

                    float f3 = MathHelper.cos(-f2 * 0.017453292F - 3.1415927F);
                    float f4 = MathHelper.sin(-f2 * 0.017453292F - 3.1415927F);
                    float f5 = -MathHelper.cos(-f1 * 0.017453292F);
                    float f6 = MathHelper.sin(-f1 * 0.017453292F);
                    float f7 = f4 * f5;
                    float f8 = f3 * f5;
                    double d3 = player.playerInteractManager.getGameMode()== EnumGamemode.CREATIVE ? 5.0D : 4.5D;
                    Vec3D vec3d1 = vec3d.add((double) f7 * d3, (double) f6 * d3, (double) f8 * d3);
                    MovingObjectPosition movingobjectposition = this.player.world.rayTrace(vec3d, vec3d1, false);

                    boolean cancelled;
                    if (movingobjectposition == null || movingobjectposition.type != MovingObjectPosition.EnumMovingObjectType.BLOCK) {
                        org.bukkit.event.player.PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(this.player, Action.RIGHT_CLICK_AIR, itemstack, enumhand);
                        cancelled = event.useItemInHand() == Event.Result.DENY;
                    } else {
                        if (player.playerInteractManager.firedInteract) {
                            player.playerInteractManager.firedInteract = false;
                            cancelled = player.playerInteractManager.interactResult;
                        } else {
                            org.bukkit.event.player.PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, movingobjectposition.a(), movingobjectposition.direction, itemstack, true, enumhand);
                            cancelled = event.useItemInHand() == Event.Result.DENY;
                        }
                    }

                    if (cancelled) {
                        this.player.getBukkitEntity().updateInventory(); // SPIGOT-2524
                    } else {
                        this.player.playerInteractManager.a(this.player, worldserver, itemstack, enumhand);
                    }
                    // CraftBukkit end
        """);
        source.replace("before PlayerConnection/a(PacketPlayInSpectate)/j", "after PlayerConnection/a(PacketPlayInSpectate)/worldserver", """
                    // CraftBukkit - use the worlds array list
                    for (WorldServer worldserver : minecraftServer.worlds) {
        """);
        source.insert("before PlayerConnection/a(PacketPlayInSpectate)/equal_to", """

                        /* CraftBukkit start - replace with bukkit handling for multi-world
        """);
        source.insert("after PlayerConnection/a(PacketPlayInSpectate)/if [5/6]", """
                        */
                        this.player.getBukkitEntity().teleport(entity.getBukkitEntity(), PlayerTeleportEvent.TeleportCause.SPECTATE);
                        // CraftBukkit end
        """);
        source.replace("tail PlayerConnection/a(PacketPlayInResourcePackStatus)", "head PlayerConnection/a(PacketPlayInResourcePackStatus)", """
            // CraftBukkit start
            public void a(PacketPlayInResourcePackStatus packetplayinresourcepackstatus) {
                PlayerConnectionUtils.ensureMainThread(packetplayinresourcepackstatus, this, this.player.x());
                // Paper start
                //this.server.getPluginManager().callEvent(new PlayerResourcePackStatusEvent(getPlayer(), PlayerResourcePackStatusEvent.Status.values()[packetplayinresourcepackstatus.status.ordinal()]));
                final PlayerResourcePackStatusEvent.Status status = PlayerResourcePackStatusEvent.Status.values()[packetplayinresourcepackstatus.status.ordinal()];
                this.getPlayer().setResourcePackStatus(status);
                this.server.getPluginManager().callEvent(new PlayerResourcePackStatusEvent(getPlayer(), status));
                // Paper end
            }
            // CraftBukkit end
        """);
        source.insert("head PlayerConnection/a(IChatBaseComponent)", """
                // CraftBukkit start - Rarely it would send a disconnect line twice
                if (this.processedDisconnect) {
                    return;
                } else {
                    this.processedDisconnect = true;
                }
                // CraftBukkit end
        """);
        source.insert("before PlayerConnection/a(IChatBaseComponent)/call aD", """
                // CraftBukkit start - Replace vanilla quit message handling with our own.
                /*
        """);
        source.insert("before PlayerConnection/a(IChatBaseComponent)/call s", """
                */

        """);
        source.replace("after PlayerConnection/a(IChatBaseComponent)/call s", "before PlayerConnection/a(IChatBaseComponent)/if", """
                String quitMessage = this.minecraftServer.getPlayerList().disconnect(this.player);
                if ((quitMessage != null) && (quitMessage.length() > 0)) {
                    this.minecraftServer.getPlayerList().sendMessage(CraftChatMessage.fromString(quitMessage));
                }
                // CraftBukkit end
        """);
        source.insert("after PlayerConnection/sendPacket(Packet<?>)/if [1/3]", """

                // CraftBukkit start
                if (packet == null || this.processedDisconnect) { // Spigot
                    return;
                } else if (packet instanceof PacketPlayOutSpawnPosition) {
                    PacketPlayOutSpawnPosition packet6 = (PacketPlayOutSpawnPosition) packet;
                    this.player.compassTarget = new Location(this.getPlayer().getWorld(), packet6.position.getX(), packet6.position.getY(), packet6.position.getZ());
                }
                // CraftBukkit end
        """);
        source.insert("before PlayerConnection/a(PacketPlayInHeldItemSlot)/if", """
                if (this.player.isFrozen()) return; // CraftBukkit
        """);
        source.insert("after PlayerConnection/a(PacketPlayInHeldItemSlot)/less_than", """
                    PlayerItemHeldEvent event = new PlayerItemHeldEvent(this.getPlayer(), this.player.inventory.itemInHandIndex, packetplayinhelditemslot.a());
                    this.server.getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        this.sendPacket(new PacketPlayOutHeldItemSlot(this.player.inventory.itemInHandIndex));
                        this.player.resetIdleTimer();
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInHeldItemSlot)/call warn", """
                    this.disconnect("Invalid hotbar selection (Hacking?)"); // CraftBukkit //Spigot "Nope" -> Descriptive reason
        """);
        source.replace("head PlayerConnection/a(PacketPlayInChat)", "after PlayerConnection/a(PacketPlayInChat)/equal_to", """
                // CraftBukkit start - async chat
                // SPIGOT-3638
                if (this.minecraftServer.isStopped()) {
                    return;
                }

                boolean isSync = packetplayinchat.a().startsWith("/");
                if (packetplayinchat.a().startsWith("/")) {
                    PlayerConnectionUtils.ensureMainThread(packetplayinchat, this, this.player.x());
                }
                // CraftBukkit end
                if (this.player.dead || this.player.getChatFlags() == EntityHuman.EnumChatVisibility.HIDDEN) { // CraftBukkit - dead men tell no tales
        """);
        source.replace("after PlayerConnection/a(PacketPlayInChat)/call charAt", "before PlayerConnection/a(PacketPlayInChat)/return", """
                            // CraftBukkit start - threadsafety
                            if (!isSync) {
                                Waitable waitable = new Waitable() {
                                    @Override
                                    protected Object evaluate() {
                                        PlayerConnection.this.disconnect(new ChatMessage("multiplayer.disconnect.illegal_characters", new Object[0]));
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
                                this.disconnect(new ChatMessage("multiplayer.disconnect.illegal_characters", new Object[0]));
                            }
                            // CraftBukkit end
        """);
        source.replace("before PlayerConnection/a(PacketPlayInChat)/call startsWith", "after PlayerConnection/a(PacketPlayInChat)/call handleCommand", """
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
                        // Spigot start
                        final String message = s;
                        this.minecraftServer.processQueue.add( new Waitable()
                        {
                            @Override
                            protected Object evaluate()
                            {
                                getPlayer().acceptConversationInput( message );
                                return null;
                            }
                        } );
                        // Spigot end
                    } else if (this.player.getChatFlags() == EntityHuman.EnumChatVisibility.SYSTEM) { // Re-add "Command Only" flag check
                        ChatMessage chatmessage = new ChatMessage("chat.cannotSend", new Object[0]);

                        chatmessage.getChatModifier().setColor(EnumChatFormat.RED);
                        this.sendPacket(new PacketPlayOutChat(chatmessage));
                    } else if (true) {
                        this.chat(s, true);
                        // CraftBukkit end - the below is for reference. :)
        """);
        source.replace("before PlayerConnection/a(PacketPlayInChat)/plus_assignment", "tail PlayerConnection/a(PacketPlayInChat)/block [8/8]", """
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
                                    PlayerConnection.this.disconnect(new ChatMessage("disconnect.spam", new Object[0]));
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
                            this.disconnect(new ChatMessage("disconnect.spam", new Object[0]));
                        }
                        // CraftBukkit end
        """);
        source.insert("before PlayerConnection/handleCommand(String)", """
            // CraftBukkit start - add method
            public void chat(String s, boolean async) {
                if (s.isEmpty() || this.player.getChatFlags() == EntityHuman.EnumChatVisibility.HIDDEN) {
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
                } else if (this.player.getChatFlags() == EntityHuman.EnumChatVisibility.SYSTEM) {
                    // Do nothing, this is coming from a plugin
                } else {
                    Player player = this.getPlayer();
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
                                    for (Object player : PlayerConnection.this.minecraftServer.getPlayerList().players) {
                                        ((EntityPlayer) player).sendMessage(CraftChatMessage.fromString(message));
                                    }
                                } else {
                                    for (Player player : queueEvent.getRecipients()) {
                                        player.sendMessage(message);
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

                        // Paper Start - (Meh) Support for vanilla world scoreboard name coloring
                        String displayName = event.getPlayer().getDisplayName();
                        if (this.player.getWorld().paperConfig.useVanillaScoreboardColoring) {
                            displayName = ScoreboardTeam.getPlayerDisplayName(this.player.getTeam(), player.getDisplayName());
                        }

                        s = String.format(event.getFormat(), displayName, event.getMessage());
                        // Paper end
                        minecraftServer.console.sendMessage(s);
                        if (((LazyPlayerSet) event.getRecipients()).isLazy()) {
                            for (Object recipient : minecraftServer.getPlayerList().players) {
                                ((EntityPlayer) recipient).sendMessage(CraftChatMessage.fromString(s));
                            }
                        } else {
                            for (Player recipient : event.getRecipients()) {
                                recipient.sendMessage(s);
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
                        MinecraftTimings.playerCommandTimer.stopTiming(); // Paper
                        return;
                    }
                } catch (org.bukkit.command.CommandException ex) {
                    player.sendMessage(org.bukkit.ChatColor.RED + "An internal error occurred while attempting to perform this command");
                    java.util.logging.Logger.getLogger(PlayerConnection.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
                    MinecraftTimings.playerCommandTimer.stopTiming(); // Paper
                    return;
                }
                MinecraftTimings.playerCommandTimer.stopTiming(); // Paper
                // this.minecraftServer.getCommandHandler().a(this.player, s);
                // CraftBukkit end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInArmAnimation)/call x", """
                if (this.player.isFrozen()) return; // CraftBukkit
        """);
        source.insert("before PlayerConnection/a(PacketPlayInArmAnimation)/call a", """
                // CraftBukkit start - Raytrace to look for 'rogue armswings'
                float f1 = this.player.pitch;
                float f2 = this.player.yaw;
                double d0 = this.player.locX;
                double d1 = this.player.locY + (double) this.player.getHeadHeight();
                double d2 = this.player.locZ;
                Vec3D vec3d = new Vec3D(d0, d1, d2);

                float f3 = MathHelper.cos(-f2 * 0.017453292F - 3.1415927F);
                float f4 = MathHelper.sin(-f2 * 0.017453292F - 3.1415927F);
                float f5 = -MathHelper.cos(-f1 * 0.017453292F);
                float f6 = MathHelper.sin(-f1 * 0.017453292F);
                float f7 = f4 * f5;
                float f8 = f3 * f5;
                double d3 = player.playerInteractManager.getGameMode()== EnumGamemode.CREATIVE ? 5.0D : 4.5D;
                Vec3D vec3d1 = vec3d.add((double) f7 * d3, (double) f6 * d3, (double) f8 * d3);
                MovingObjectPosition movingobjectposition = this.player.world.rayTrace(vec3d, vec3d1, false);

                if (movingobjectposition == null || movingobjectposition.type != MovingObjectPosition.EnumMovingObjectType.BLOCK) {
                    CraftEventFactory.callPlayerInteractEvent(this.player, Action.LEFT_CLICK_AIR, this.player.inventory.getItemInHand(), EnumHand.MAIN_HAND);
                }

                // Arm swing animation
                PlayerAnimationEvent event = new PlayerAnimationEvent(this.getPlayer());
                this.server.getPluginManager().callEvent(event);

                if (event.isCancelled()) return;
                // CraftBukkit end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInEntityAction)/call x", """
                // CraftBukkit start
                if (this.player.dead) return;
                switch (packetplayinentityaction.b()) {
                    case START_SNEAKING:
                    case STOP_SNEAKING:
                        PlayerToggleSneakEvent event = new PlayerToggleSneakEvent(this.getPlayer(), packetplayinentityaction.b() == PacketPlayInEntityAction.EnumPlayerAction.START_SNEAKING);
                        this.server.getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return;
                        }
                        break;
                    case START_SPRINTING:
                    case STOP_SPRINTING:
                        PlayerToggleSprintEvent e2 = new PlayerToggleSprintEvent(this.getPlayer(), packetplayinentityaction.b() == PacketPlayInEntityAction.EnumPlayerAction.START_SPRINTING);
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
        source.insert("after PlayerConnection/a(PacketPlayInUseEntity)/call x", """
                if (this.player.isFrozen()) return; // CraftBukkit
        """);
        source.insert("after PlayerConnection/a(PacketPlayInUseEntity)/entity", """
                // Spigot Start
                if ( entity == player && !player.isSpectator() )
                {
                    disconnect( "Cannot interact with self!" );
                    return;
                }
                // Spigot End
        """);
        source.insert("before PlayerConnection/a(PacketPlayInUseEntity)/access INTERACT", """
                        ItemStack itemInHand = this.player.b(packetplayinuseentity.b() == null ? EnumHand.MAIN_HAND : packetplayinuseentity.b()); // CraftBukkit

                        if (packetplayinuseentity.a() == PacketPlayInUseEntity.EnumEntityUseAction.INTERACT
                                || packetplayinuseentity.a() == PacketPlayInUseEntity.EnumEntityUseAction.INTERACT_AT) {
                            // CraftBukkit start
                            boolean triggerLeashUpdate = itemInHand != null && itemInHand.getItem() == Items.LEAD && entity instanceof EntityInsentient;
                            Item origItem = this.player.inventory.getItemInHand() == null ? null : this.player.inventory.getItemInHand().getItem();
                            PlayerInteractEntityEvent event;
                            if (packetplayinuseentity.a() == PacketPlayInUseEntity.EnumEntityUseAction.INTERACT) {
                                event = new PlayerInteractEntityEvent((Player) this.getPlayer(), entity.getBukkitEntity(), (packetplayinuseentity.b() == EnumHand.OFF_HAND) ? EquipmentSlot.OFF_HAND : EquipmentSlot.HAND);
                            } else {
                                Vec3D target = packetplayinuseentity.c();
                                event = new PlayerInteractAtEntityEvent((Player) this.getPlayer(), entity.getBukkitEntity(), new org.bukkit.util.Vector(target.x, target.y, target.z), (packetplayinuseentity.b() == EnumHand.OFF_HAND) ? EquipmentSlot.OFF_HAND : EquipmentSlot.HAND);
                            }
                            this.server.getPluginManager().callEvent(event);

                            if (triggerLeashUpdate && (event.isCancelled() || this.player.inventory.getItemInHand() == null || this.player.inventory.getItemInHand().getItem() != Items.LEAD)) {
                                // Refresh the current leash state
                                this.sendPacket(new PacketPlayOutAttachEntity(entity, ((EntityInsentient) entity).getLeashHolder()));
                            }

                            if (event.isCancelled() || this.player.inventory.getItemInHand() == null || this.player.inventory.getItemInHand().getItem() != origItem) {
                                // Refresh the current entity metadata
                                entity.tracker.broadcast(new PacketPlayOutEntityMetadata(entity.getId(), entity.datawatcher, true)); // Paper - update entity for all players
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
        source.insert("after PlayerConnection/a(PacketPlayInUseEntity)/call c", """
                            // CraftBukkit start
                            if (!itemInHand.isEmpty() && itemInHand.getCount() <= -1) {
                                this.player.updateInventory(this.player.activeContainer);
                            }
                            // CraftBukkit end
        """);
        source.replace("before PlayerConnection/a(PacketPlayInUseEntity)/instance_of", "before PlayerConnection/a(PacketPlayInUseEntity)/new_array", """
                            if (entity instanceof EntityItem || entity instanceof EntityExperienceOrb || entity instanceof EntityArrow || (entity == this.player && !player.isSpectator())) { // CraftBukkit
        """);
        source.insert("after PlayerConnection/a(PacketPlayInUseEntity)/call attack", """

                            // CraftBukkit start
                            if (!itemInHand.isEmpty() && itemInHand.getCount() <= -1) {
                                this.player.updateInventory(this.player.activeContainer);
                            }
                            // CraftBukkit end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInUseEntity)/if [1/5]", """
                // Paper start - fire event
                else {
                    this.server.getPluginManager().callEvent(new com.destroystokyo.paper.event.player.PlayerUseUnknownEntityEvent(
                        this.getPlayer(),
                        packetplayinuseentity.getEntityId(),
                        packetplayinuseentity.a() == PacketPlayInUseEntity.EnumEntityUseAction.ATTACK,
                        packetplayinuseentity.b() == EnumHand.MAIN_HAND ? EquipmentSlot.HAND : EquipmentSlot.OFF_HAND
                    ));
                }
                // Paper end
        """);
        source.replace("after PlayerConnection/a(PacketPlayInClientCommand)/assignment [1/3]", "before PlayerConnection/a(PacketPlayInClientCommand)/access u", """
                        // this.player = this.minecraftServer.getPlayerList().moveToWorld(this.player, 0, true);
                        this.minecraftServer.getPlayerList().changeDimension(this.player, 0, PlayerTeleportEvent.TeleportCause.END_PORTAL); // CraftBukkit - reroute logic through custom portal management
        """);
        source.insert("after PlayerConnection/a(PacketPlayInCloseWindow)/call x", """

                if (this.player.isFrozen()) return; // CraftBukkit
                CraftEventFactory.handleInventoryCloseEvent(this.player, org.bukkit.event.inventory.InventoryCloseEvent.Reason.PLAYER); // CraftBukkit // Paper

        """);
        source.insert("after PlayerConnection/a(PacketPlayInWindowClick)/call x", """
                if (this.player.isFrozen()) return; // CraftBukkit
        """);
        source.replace("before PlayerConnection/a(PacketPlayInWindowClick)/equal_to", "before PlayerConnection/a(PacketPlayInWindowClick)/nonnulllist", """
                if (this.player.activeContainer.windowId == packetplayinwindowclick.a() && this.player.activeContainer.c(this.player) && this.player.activeContainer.canUse(this.player)) { // CraftBukkit
                    boolean cancelled = this.player.isSpectator(); // CraftBukkit - see below if
                    if (false/*this.player.isSpectator()*/) { // CraftBukkit
        """);
        source.replace("PlayerConnection/a(PacketPlayInWindowClick)/call f", """
                        // CraftBukkit start - Call InventoryClickEvent
                        if (packetplayinwindowclick.b() < -1 && packetplayinwindowclick.b() != -999) {
                            return;
                        }
        """);
        source.insert("before PlayerConnection/a(PacketPlayInWindowClick)/call e", """
                        InventoryView inventory = this.player.activeContainer.getBukkitView();
                        SlotType type = CraftInventoryView.getSlotType(inventory, packetplayinwindowclick.b());

                        InventoryClickEvent event;
                        ClickType click = ClickType.UNKNOWN;
                        InventoryAction action = InventoryAction.UNKNOWN;

                        ItemStack itemstack = ItemStack.a;

                        switch (packetplayinwindowclick.f()) {
                            case PICKUP:
                                if (packetplayinwindowclick.c() == 0) {
                                    click = ClickType.LEFT;
                                } else if (packetplayinwindowclick.c() == 1) {
                                    click = ClickType.RIGHT;
                                }
                                if (packetplayinwindowclick.c() == 0 || packetplayinwindowclick.c() == 1) {
                                    action = InventoryAction.NOTHING; // Don't want to repeat ourselves
                                    if (packetplayinwindowclick.b() == -999) {
                                        if (!player.inventory.getCarried().isEmpty()) {
                                            action = packetplayinwindowclick.c() == 0 ? InventoryAction.DROP_ALL_CURSOR : InventoryAction.DROP_ONE_CURSOR;
                                        }
                                    } else if (packetplayinwindowclick.b() < 0)  {
                                        action = InventoryAction.NOTHING;
                                    } else {
                                        Slot slot = this.player.activeContainer.getSlot(packetplayinwindowclick.b());
                                        if (slot != null) {
                                            ItemStack clickedItem = slot.getItem();
                                            ItemStack cursor = player.inventory.getCarried();
                                            if (clickedItem.isEmpty()) {
                                                if (!cursor.isEmpty()) {
                                                    action = packetplayinwindowclick.c() == 0 ? InventoryAction.PLACE_ALL : InventoryAction.PLACE_ONE;
                                                }
                                            } else if (slot.isAllowed(player)) {
                                                if (cursor.isEmpty()) {
                                                    action = packetplayinwindowclick.c() == 0 ? InventoryAction.PICKUP_ALL : InventoryAction.PICKUP_HALF;
                                                } else if (slot.isAllowed(cursor)) {
                                                    if (clickedItem.doMaterialsMatch(cursor) && ItemStack.equals(clickedItem, cursor)) {
                                                        int toPlace = packetplayinwindowclick.c() == 0 ? cursor.getCount() : 1;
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
                                                } else if (cursor.getItem() == clickedItem.getItem() && (!cursor.usesData() || cursor.getData() == clickedItem.getData()) && ItemStack.equals(cursor, clickedItem)) {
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
                                if (packetplayinwindowclick.c() == 0) {
                                    click = ClickType.SHIFT_LEFT;
                                } else if (packetplayinwindowclick.c() == 1) {
                                    click = ClickType.SHIFT_RIGHT;
                                }
                                if (packetplayinwindowclick.c() == 0 || packetplayinwindowclick.c() == 1) {
                                    if (packetplayinwindowclick.b() < 0) {
                                        action = InventoryAction.NOTHING;
                                    } else {
                                        Slot slot = this.player.activeContainer.getSlot(packetplayinwindowclick.b());
                                        if (slot != null && slot.isAllowed(this.player) && slot.hasItem()) {
                                            action = InventoryAction.MOVE_TO_OTHER_INVENTORY;
                                        } else {
                                            action = InventoryAction.NOTHING;
                                        }
                                    }
                                }
                                break;
                            case SWAP:
                                if (packetplayinwindowclick.c() >= 0 && packetplayinwindowclick.c() < 9) {
                                    click = ClickType.NUMBER_KEY;
                                    Slot clickedSlot = this.player.activeContainer.getSlot(packetplayinwindowclick.b());
                                    if (clickedSlot.isAllowed(player)) {
                                        ItemStack hotbar = this.player.inventory.getItem(packetplayinwindowclick.c());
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
                                if (packetplayinwindowclick.c() == 2) {
                                    click = ClickType.MIDDLE;
                                    if (packetplayinwindowclick.b() < 0) { // Paper - GH-404
                                        action = InventoryAction.NOTHING;
                                    } else {
                                        Slot slot = this.player.activeContainer.getSlot(packetplayinwindowclick.b());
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
                                if (packetplayinwindowclick.b() >= 0) {
                                    if (packetplayinwindowclick.c() == 0) {
                                        click = ClickType.DROP;
                                        Slot slot = this.player.activeContainer.getSlot(packetplayinwindowclick.b());
                                        if (slot != null && slot.hasItem() && slot.isAllowed(player) && !slot.getItem().isEmpty() && slot.getItem().getItem() != Item.getItemOf(Blocks.AIR)) {
                                            action = InventoryAction.DROP_ONE_SLOT;
                                        } else {
                                            action = InventoryAction.NOTHING;
                                        }
                                    } else if (packetplayinwindowclick.c() == 1) {
                                        click = ClickType.CONTROL_DROP;
                                        Slot slot = this.player.activeContainer.getSlot(packetplayinwindowclick.b());
                                        if (slot != null && slot.hasItem() && slot.isAllowed(player) && !slot.getItem().isEmpty() && slot.getItem().getItem() != Item.getItemOf(Blocks.AIR)) {
                                            action = InventoryAction.DROP_ALL_SLOT;
                                        } else {
                                            action = InventoryAction.NOTHING;
                                        }
                                    }
                                } else {
                                    // Sane default (because this happens when they are holding nothing. Don't ask why.)
                                    click = ClickType.LEFT;
                                    if (packetplayinwindowclick.c() == 1) {
                                        click = ClickType.RIGHT;
                                    }
                                    action = InventoryAction.NOTHING;
                                }
                                break;
                            case QUICK_CRAFT:
                                itemstack = this.player.activeContainer.a(packetplayinwindowclick.b(), packetplayinwindowclick.c(), packetplayinwindowclick.f(), this.player);
                                break;
                            case PICKUP_ALL:
                                click = ClickType.DOUBLE_CLICK;
                                action = InventoryAction.NOTHING;
                                if (packetplayinwindowclick.b() >= 0 && !this.player.inventory.getCarried().isEmpty()) {
                                    ItemStack cursor = this.player.inventory.getCarried();
                                    action = InventoryAction.NOTHING;
                                    // Quick check for if we have any of the item
                                    if (inventory.getTopInventory().contains(org.bukkit.Material.getMaterial(Item.getId(cursor.getItem()))) || inventory.getBottomInventory().contains(org.bukkit.Material.getMaterial(Item.getId(cursor.getItem())))) {
                                        action = InventoryAction.COLLECT_TO_CURSOR;
                                    }
                                }
                                break;
                            default:
                                break;
                        }

                        if (packetplayinwindowclick.f() != InventoryClickType.QUICK_CRAFT) {
                            if (click == ClickType.NUMBER_KEY) {
                                event = new InventoryClickEvent(inventory, type, packetplayinwindowclick.b(), click, action, packetplayinwindowclick.c());
                            } else {
                                event = new InventoryClickEvent(inventory, type, packetplayinwindowclick.b(), click, action);
                            }

                            org.bukkit.inventory.Inventory top = inventory.getTopInventory();
                            if (packetplayinwindowclick.b() == 0 && top instanceof CraftingInventory) {
                                org.bukkit.inventory.Recipe recipe = ((CraftingInventory) top).getRecipe();
                                if (recipe != null) {
                                    if (click == ClickType.NUMBER_KEY) {
                                        event = new CraftItemEvent(recipe, inventory, type, packetplayinwindowclick.b(), click, action, packetplayinwindowclick.c());
                                    } else {
                                        event = new CraftItemEvent(recipe, inventory, type, packetplayinwindowclick.b(), click, action);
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
                                    itemstack = this.player.activeContainer.a(packetplayinwindowclick.b(), packetplayinwindowclick.c(), packetplayinwindowclick.f(), this.player);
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
                                            this.player.playerConnection.sendPacket(new PacketPlayOutSetSlot(this.player.activeContainer.windowId, packetplayinwindowclick.b(), this.player.activeContainer.getSlot(packetplayinwindowclick.b()).getItem()));
                                            break;
                                        // Modified clicked only
                                        case DROP_ALL_SLOT:
                                        case DROP_ONE_SLOT:
                                            this.player.playerConnection.sendPacket(new PacketPlayOutSetSlot(this.player.activeContainer.windowId, packetplayinwindowclick.b(), this.player.activeContainer.getSlot(packetplayinwindowclick.b()).getItem()));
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

                            if (event instanceof CraftItemEvent) {
                                // Need to update the inventory on crafting to
                                // correctly support custom recipes
                                player.updateInventory(player.activeContainer);
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInEnchantItem)/call x", """
                if (this.player.isFrozen()) return; // CraftBukkit
        """);
        source.replace("after PlayerConnection/a(PacketPlayInSetCreativeSlot)/flag1", "after PlayerConnection/a(PacketPlayInSetCreativeSlot)/flag2", """
                    // CraftBukkit - Add invalidItems check
                    boolean flag2 = itemstack.isEmpty() || itemstack.getData() >= 0 && itemstack.getCount() <= 64 && !itemstack.isEmpty() && (!invalidItems.contains(Item.getId(itemstack.getItem())) || !org.spigotmc.SpigotConfig.filterCreativeItems); // Spigot
                    if (flag || (flag1 && !ItemStack.matches(this.player.defaultContainer.getSlot(packetplayinsetcreativeslot.a()).getItem(), packetplayinsetcreativeslot.getItemStack()))) { // Insist on valid slot
                        // CraftBukkit start - Call click event
                        InventoryView inventory = this.player.defaultContainer.getBukkitView();
                        org.bukkit.inventory.ItemStack item = CraftItemStack.asBukkitCopy(packetplayinsetcreativeslot.getItemStack());

                        SlotType type = SlotType.QUICKBAR;
                        if (flag) {
                            type = SlotType.OUTSIDE;
                        } else if (packetplayinsetcreativeslot.a() < 36) {
                            if (packetplayinsetcreativeslot.a() >= 5 && packetplayinsetcreativeslot.a() < 9) {
                                type = SlotType.ARMOR;
                            } else {
                                type = SlotType.CONTAINER;
                            }
                        }
                        InventoryCreativeEvent event = new InventoryCreativeEvent(inventory, type, flag ? -999 : packetplayinsetcreativeslot.a(), item);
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
                            if (packetplayinsetcreativeslot.a() >= 0) {
                                this.player.playerConnection.sendPacket(new PacketPlayOutSetSlot(this.player.defaultContainer.windowId, packetplayinsetcreativeslot.a(), this.player.defaultContainer.getSlot(packetplayinsetcreativeslot.a()).getItem()));
                                this.player.playerConnection.sendPacket(new PacketPlayOutSetSlot(-1, -1, ItemStack.a));
                            }
                            return;
                        }
                    }
                    // CraftBukkit end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInTransaction)/call x", """
                if (this.player.isFrozen()) return; // CraftBukkit
        """);
        source.insert("after PlayerConnection/a(PacketPlayInUpdateSign)/call x", """
                if (this.player.isFrozen()) return; // CraftBukkit
        """);
        source.replace("before PlayerConnection/a(PacketPlayInUpdateSign)/call e", "before PlayerConnection/a(PacketPlayInUpdateSign)/plus", """
                    if (!tileentitysign.a() || tileentitysign.signEditor == null || !tileentitysign.signEditor.equals(this.player.getUniqueID())) { // Paper
        """);
        source.insert("after PlayerConnection/a(PacketPlayInUpdateSign)/plus", """
                        this.sendPacket(tileentity.getUpdatePacket()); // CraftBukkit
        """);
        source.insert("before PlayerConnection/a(PacketPlayInUpdateSign)/i", """
                    // CraftBukkit start
                    Player player = this.server.getPlayer(this.player);
                    int x = packetplayinupdatesign.a().getX();
                    int y = packetplayinupdatesign.a().getY();
                    int z = packetplayinupdatesign.a().getZ();
                    String[] lines = new String[4];

        """);
        source.replace("after PlayerConnection/a(PacketPlayInUpdateSign)/i", "after PlayerConnection/a(PacketPlayInUpdateSign)/assignment", """
                        // Paper start - cap line length - modified clients can send longer data than normal
                        if (astring[i].length() > TileEntitySign.MAX_SIGN_LINE_LENGTH && TileEntitySign.MAX_SIGN_LINE_LENGTH > 0) {
                            int offset = astring[i].codePoints().limit(TileEntitySign.MAX_SIGN_LINE_LENGTH).map(Character::charCount).sum();
                            if (offset > astring.length) {
                                astring[i] = astring[i].substring(0, offset);
                            }
                        }
                        // Paper end
                        lines[i] = SharedConstants.a(astring[i]); //Paper - Replaced with anvil color stripping method to stop exploits that allow colored signs to be created.
        """);
        source.insert("after PlayerConnection/a(PacketPlayInUpdateSign)/for_loop", """
                    SignChangeEvent event = new SignChangeEvent((org.bukkit.craftbukkit.block.CraftBlock) player.getWorld().getBlockAt(x, y, z), this.server.getPlayer(this.player), lines);
                    this.server.getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        System.arraycopy(org.bukkit.craftbukkit.block.CraftSign.sanitizeLines(event.getLines()), 0, tileentitysign.lines, 0, 4);
                        tileentitysign.isEditable = false;
                     }
                    // CraftBukkit end
        """);
        source.insert("head PlayerConnection/a(PacketPlayInKeepAlive)", """
                //PlayerConnectionUtils.ensureMainThread(packetplayinkeepalive, this, this.player.x()); // CraftBukkit // Paper - This shouldn't be on the main thread
        """);
        source.replace("after PlayerConnection/a(PacketPlayInKeepAlive)/call Q", "after PlayerConnection/a(PacketPlayInKeepAlive)/new_array", """
                    // Paper start - This needs to be handled on the main thread for plugins
                    PlayerConnection.LOGGER.warn("{} sent an invalid keepalive! pending keepalive: {} got id: {} expected id: {}",
                            this.player.getName(), this.isPendingPing(), packetplayinkeepalive.a(), this.getKeepAliveID());
                    minecraftServer.postToMainThread(() -> {
                            this.disconnect(new ChatMessage("disconnect.timeout", new Object[0]));
                    });
                    // Paper end
        """);
        source.insert("before PlayerConnection/d()", """
            private long getCurrentMillis() { return d(); } // Paper - OBFHELPER
        """);
        source.replace("after PlayerConnection/a(PacketPlayInAbilities)/call x", "tail PlayerConnection/a(PacketPlayInAbilities)", """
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
        source.replace("before PlayerConnection/a(PacketPlayInTabComplete)", "after PlayerConnection/a(PacketPlayInTabComplete)/call a", """
            // Paper start - async tab completion
            public void a(PacketPlayInTabComplete packet) {
                // CraftBukkit start
                if (tabSpamLimiter.addAndGet(com.destroystokyo.paper.PaperConfig.tabSpamIncrement) > com.destroystokyo.paper.PaperConfig.tabSpamLimit && !this.minecraftServer.getPlayerList().isOp(this.player.getProfile())) { // Paper start - split and make configurable
                    minecraftServer.postToMainThread(() -> this.disconnect(new ChatMessage("disconnect.spam", new Object[0])));
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("before PlayerConnection/a(PacketPlayInTabComplete)/while_loop", "after PlayerConnection/a(PacketPlayInTabComplete)/s", """
                com.destroystokyo.paper.event.server.AsyncTabCompleteEvent event;
                java.util.List<String> completions = new ArrayList<>();
                BlockPosition blockpos = packet.b();
                String buffer = packet.a();
                boolean isCommand = buffer.startsWith("/") || packet.c();
                event = new com.destroystokyo.paper.event.server.AsyncTabCompleteEvent(this.getPlayer(), completions,
                    buffer, isCommand, blockpos != null ? MCUtil.toLocation(player.world, blockpos) : null);
                event.callEvent();
                completions = event.isCancelled() ? com.google.common.collect.ImmutableList.of() : event.getCompletions();
                if (!event.isHandled()) {
                    // If the event isn't handled, we can assume that we have no completions, and so we'll ask the server
        """);
        source.replace("PlayerConnection/a(PacketPlayInTabComplete)/call add", """
                    Waitable<java.util.List<String>> syncCompletions = new Waitable<java.util.List<String>>() {
                        @Override
                        protected java.util.List<String> evaluate() {
                            return minecraftServer.tabCompleteCommand(player, buffer, blockpos, isCommand);
                        }
                    };
                    server.getServer().processQueue.add(syncCompletions);
                    try {
                        completions = syncCompletions.get();
                    } catch (InterruptedException | ExecutionException e1) {
                        e1.printStackTrace();
                    }

                    this.player.playerConnection.sendPacket(new PacketPlayOutTabComplete(completions.toArray(new String[completions.size()])));
                } else if (!event.isCancelled()) {
                    this.player.playerConnection.sendPacket(new PacketPlayOutTabComplete(completions.toArray(new String[completions.size()])));
        """);
        source.replace("after PlayerConnection/a(PacketPlayInTabComplete)/while_loop", "tail PlayerConnection/a(PacketPlayInTabComplete)", """
                // Paper end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInSettings)", """

            // Paper start
            private boolean validateBook(ItemStack testStack) {
                NBTTagList pageList = testStack.getTag().getList("pages", 8);
                long byteTotal = 0;
                int maxBookPageSize = com.destroystokyo.paper.PaperConfig.maxBookPageSize;
                double multiplier = Math.max(0.3D, Math.min(1D, com.destroystokyo.paper.PaperConfig.maxBookTotalSizeMultiplier));
                long byteAllowed = maxBookPageSize;
                for (int i = 0; i < pageList.size(); ++i) {
                    String testString = pageList.getString(i);
                    int byteLength = testString.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
                    byteTotal += byteLength;

                    int length = testString.length();
                    int multibytes = 0;
                    if (length != byteLength) {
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
                    minecraftServer.postToMainThread(() -> this.disconnect("Book too large!"));
                    return false;
                }

                return true;
            }
            // Paper end
        """);
        source.insert("head PlayerConnection/a(PacketPlayInCustomPayload)/block [2/71]", """
                    // CraftBukkit start
                    if (this.lastBookTick + 20 > MinecraftServer.currentTick) {
                        this.disconnect("Book edited too quickly!");
                        return;
                    }
                    this.lastBookTick = MinecraftServer.currentTick;
                    // CraftBukkit end
        """);
        source.insert("head PlayerConnection/a(PacketPlayInCustomPayload)/block [7/71]", """
                            if (!validateBook(itemstack)) return; // Paper
        """);
        source.insert("tail PlayerConnection/a(PacketPlayInCustomPayload)/block [7/71]", """
                            CraftEventFactory.handleEditBookEvent(player, itemstack1); // CraftBukkit
        """);
        source.replace("after PlayerConnection/a(PacketPlayInCustomPayload)/exception", "after PlayerConnection/a(PacketPlayInCustomPayload)/use exception", """
                        IllegalPacketEvent.process(player.getBukkitEntity(), "InvalidBookEdit", "Invalid book data!", exception); // Paper
        """);
        source.insert("head PlayerConnection/a(PacketPlayInCustomPayload)/block [10/71]", """
                        // CraftBukkit start
                        if (this.lastBookTick + 20 > MinecraftServer.currentTick) {
                            this.disconnect("Book edited too quickly!");
                            return;
                        }
                        this.lastBookTick = MinecraftServer.currentTick;
                        // CraftBukkit end
        """);
        source.insert("before PlayerConnection/a(PacketPlayInCustomPayload)/itemstack2", """
                                if (!validateBook(itemstack)) return; // Paper
        """);
        source.replace("PlayerConnection/a(PacketPlayInCustomPayload)/call setSlot", """
                                CraftEventFactory.handleEditBookEvent(player, itemstack2); // CraftBukkit
        """);
        source.replace("after PlayerConnection/a(PacketPlayInCustomPayload)/exception1", "after PlayerConnection/a(PacketPlayInCustomPayload)/use exception1", """
                            IllegalPacketEvent.process(player.getBukkitEntity(), "InvalidBookSign", "Invalid book data!", exception1); // Paper
        """);
        source.replace("after PlayerConnection/a(PacketPlayInCustomPayload)/exception2", "after PlayerConnection/a(PacketPlayInCustomPayload)/use exception2", """
                            IllegalPacketEvent.process(player.getBukkitEntity(), "InvalidTrade", "Invalid trade data!", exception2); // Paper
        """);
        source.insert("after PlayerConnection/a(PacketPlayInCustomPayload)/use exception3", """
                                this.disconnect("Invalid command data!"); // CraftBukkit
        """);
        source.insert("after PlayerConnection/a(PacketPlayInCustomPayload)/use exception4", """
                                this.disconnect("Invalid command data!"); // CraftBukkit
        """);
        source.replace("after PlayerConnection/a(PacketPlayInCustomPayload)/exception5", "after PlayerConnection/a(PacketPlayInCustomPayload)/use exception5", """
                                        IllegalPacketEvent.process(player.getBukkitEntity(), "InvalidBeacon", "Invalid beacon data!", exception5); // Paper
        """);
        source.insert("after PlayerConnection/a(PacketPlayInCustomPayload)/use exception6", """
                                    this.disconnect("Invalid structure data!"); // CraftBukkit
        """);
        source.replace("after PlayerConnection/a(PacketPlayInCustomPayload)/exception7", "after PlayerConnection/a(PacketPlayInCustomPayload)/use exception7", """
                                    IllegalPacketEvent.process(player.getBukkitEntity(), "InvalidPickItem", "Invalid PickItem", exception7); // Paper
        """);
        source.insert("after PlayerConnection/a(PacketPlayInCustomPayload)/if [29/45]", """
                            // CraftBukkit start
                            else if (packetplayincustompayload.a().equals("REGISTER")) {
                                try {
                                    String channels = packetplayincustompayload.b().toString(com.google.common.base.Charsets.UTF_8);
                                    for (String channel : channels.split("\\0")) {
                                        getPlayer().addChannel(channel);
                                    }
                                } catch (Exception ex) {
                                    PlayerConnection.LOGGER.error("Couldn\\'t register custom payload", ex);
                                    this.disconnect("Invalid payload REGISTER!");
                                }
                            } else if (packetplayincustompayload.a().equals("UNREGISTER")) {
                                try {
                                    String channels = packetplayincustompayload.b().toString(com.google.common.base.Charsets.UTF_8);
                                    for (String channel : channels.split("\\0")) {
                                        getPlayer().removeChannel(channel);
                                    }
                                } catch (Exception ex) {
                                    PlayerConnection.LOGGER.error("Couldn\\'t unregister custom payload", ex);
                                    this.disconnect("Invalid payload UNREGISTER!");
                                }
                            } else {
                                try {
                                    byte[] data = new byte[packetplayincustompayload.b().readableBytes()];
                                    packetplayincustompayload.b().readBytes(data);
                                    server.getMessenger().dispatchIncomingMessage(player.getBukkitEntity(), packetplayincustompayload.a(), data);
                                } catch (Exception ex) {
                                    PlayerConnection.LOGGER.error("Couldn\\'t dispatch custom payload", ex);
                                    this.disconnect("Invalid custom payload!");
                                }
                            }
                            // CraftBukkit end
        """);
        source.insert("tail PlayerConnection", """

            // CraftBukkit start - Add "isDisconnected" method
            public final boolean isDisconnected() {
                return (!this.player.joining && !this.networkManager.isConnected()) || this.processedDisconnect; // Paper
            }
        """);
    }
}
