package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerConnection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PlayerConnection", """
        // CraftBukkit start
        import java.util.concurrent.ExecutionException;
        import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;
        import java.util.HashSet;

        import org.bukkit.craftbukkit.entity.CraftPlayer;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.craftbukkit.util.CraftChatMessage;
        import org.bukkit.craftbukkit.util.LazyPlayerSet;
        import org.bukkit.craftbukkit.util.Waitable;

        import org.bukkit.Location;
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
        import org.bukkit.event.player.PlayerInteractEntityEvent;
        import org.bukkit.event.player.PlayerInteractAtEntityEvent;
        import org.bukkit.event.player.PlayerItemHeldEvent;
        import org.bukkit.event.player.PlayerKickEvent;
        import org.bukkit.event.player.PlayerMoveEvent;
        import org.bukkit.event.player.PlayerResourcePackStatusEvent;
        import org.bukkit.event.player.PlayerTeleportEvent;
        import org.bukkit.event.player.PlayerToggleFlightEvent;
        import org.bukkit.event.player.PlayerToggleSneakEvent;
        import org.bukkit.event.player.PlayerToggleSprintEvent;
        import org.bukkit.inventory.CraftingInventory;
        import org.bukkit.inventory.InventoryView;
        import org.bukkit.util.NumberConversions;
        import co.aikar.timings.SpigotTimings; // Spigot
        // CraftBukkit end

        import org.github.paperspigot.PaperSpigotConfig; // PaperSpigot

        """);
        source.replace("after PlayerConnection/k", "before PlayerConnection/m", """
            // CraftBukkit start - multithreaded fields
            private volatile int chatThrottle;
            private static final AtomicIntegerFieldUpdater chatSpamField = AtomicIntegerFieldUpdater.newUpdater(PlayerConnection.class, "chatThrottle");
            // CraftBukkit end
        """);
        source.insert("after PlayerConnection/checkMovement", """
            private boolean processedDisconnect; // CraftBukkit - added
        """);
        source.insert("tail PlayerConnection/<init>(MinecraftServer, NetworkManager, EntityPlayer)", """

                // CraftBukkit start - add fields and methods
                this.server = minecraftserver.server;
        """);
        source.insert("after PlayerConnection/<init>(MinecraftServer, NetworkManager, EntityPlayer)", """

            private final org.bukkit.craftbukkit.CraftServer server;
            private int lastTick = MinecraftServer.currentTick;
            private int lastDropTick = MinecraftServer.currentTick;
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
            private final static HashSet<Integer> invalidItems = new HashSet<Integer>(java.util.Arrays.asList(8, 9, 10, 11, 26, 34, 36, 43, 51, 52, 55, 59, 60, 62, 63, 64, 68, 71, 74, 75, 83, 90, 92, 93, 94, 104, 105, 115, 117, 118, 119, 125, 127, 132, 140, 141, 142, 144)); // TODO: Check after every update.
            // CraftBukkit end
        """);
        source.insert("after PlayerConnection/c()/call b", """
                // CraftBukkit start
                for (int spam; (spam = this.chatThrottle) > 0 && !chatSpamField.compareAndSet(this, spam, spam - 1); ) ;
                /* Use thread-safe field access instead
        """);
        source.insert("after PlayerConnection/c()/if [2/4]", """
                */
                // CraftBukkit end
        """);
        source.insert("after PlayerConnection/c()/call D", """
                    this.player.resetIdleTimer(); // CraftBukkit - SPIGOT-854
        """);
        source.insert("head PlayerConnection/disconnect(String)", """
                // CraftBukkit start - fire PlayerKickEvent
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
        """);
        source.replace("after PlayerConnection/disconnect(String)/new PacketPlayOutKickDisconnect", "head PlayerConnection/disconnect(String)/anonymous/operationComplete(Future<? super Void>)", """
                    public void operationComplete(Future future) throws Exception { // CraftBukkit - fix decompile error
        """);
        source.insert("after PlayerConnection/disconnect(String)/call a", """
                this.a(chatcomponenttext); // CraftBukkit - fire quit instantly
        """);
        source.replace("after PlayerConnection/disconnect(String)/call k", "tail PlayerConnection/disconnect(String)/anonymous/run()", """
                // CraftBukkit - Don't wait
                this.minecraftServer.postToMainThread(new Runnable() {
                     public void run() {
                         PlayerConnection.this.networkManager.l();
        """);
        source.replace("after PlayerConnection/disconnect(String)/anonymous/run()", "tail PlayerConnection/disconnect(String)", """
                });
        """);
        source.insert("after PlayerConnection/a(PacketPlayInFlying)/if [3/27]", """
                        // CraftBukkit start - fire PlayerMoveEvent
                        Player player = this.getPlayer();
                        // Spigot Start
                        if ( !hasMoved )
                        {
                            Location curPos = player.getLocation();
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
        """);
        source.replace("before PlayerConnection/a(PacketPlayInFlying)/if [5/27]", "head PlayerConnection/a(PacketPlayInFlying)/block [7/30]", """
                        // If the packet contains movement information then we update the To location with the correct XYZ.
                        if (packetplayinflying.hasPos && !(packetplayinflying.hasPos && packetplayinflying.y == -999.0D)) {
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

                        if ((delta > 1f / 256 || deltaAngle > 10f) && (this.checkMovement && !this.player.dead)) {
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
                                    this.player.playerConnection.sendPacket(new PacketPlayOutPosition(from.getX(), from.getY(), from.getZ(), from.getYaw(), from.getPitch(), Collections.<PacketPlayOutPosition.EnumPlayerTeleportFlags>emptySet()));
                                    return;
                                }

                                /* If a Plugin has changed the To destination then we teleport the Player
                                there to avoid any 'Moved wrongly' or 'Moved too quickly' errors.
                                We only do this if the Event was not cancelled. */
                                if (!oldTo.equals(event.getTo()) && !event.isCancelled()) {
                                    this.player.getBukkitEntity().teleport(event.getTo(), PlayerTeleportEvent.TeleportCause.UNKNOWN);
                                    return;
                                }

                                /* Check to see if the Players Location has some how changed during the call of the event.
                                This can happen due to a plugin teleporting the player instead of using .setTo() */
                                if (!from.equals(this.getPlayer().getLocation()) && this.justTeleported) {
                                    this.justTeleported = false;
                                    return;
                                }
                            }
                        }

                        if (this.checkMovement && !this.player.dead) {
                            // CraftBukkit end
        """);
        source.insert("before PlayerConnection/a(PacketPlayInFlying)/if [10/27]", """
                                    this.player.vehicle.ai = true; // CraftBukkit - moved from below
        """);
        source.replace("PlayerConnection/a(PacketPlayInFlying)/access ai", """
                                    // this.player.vehicle.ai = true; // CraftBukkit - moved up
        """);
        source.replace("PlayerConnection/a(PacketPlayInFlying)/call T", """
                            // Spigot: make "moved too quickly" limit configurable
                            if (d15 - d14 > org.spigotmc.SpigotConfig.movedTooQuicklyThreshold && this.checkMovement && (!this.minecraftServer.T() || !this.minecraftServer.S().equals(this.player.getName()))) { // CraftBukkit - Added this.checkMovement condition to solve this check being triggered by teleports
        """);
        source.replace("PlayerConnection/a(PacketPlayInFlying)/call isCreative", """
                            // Spigot: make "moved wrongly" limit configurable
                            if (d15 > org.spigotmc.SpigotConfig.movedWronglyThreshold && !this.player.isSleeping() && !this.player.playerInteractManager.isCreative()) {
        """);
        source.insert("after PlayerConnection/a(PacketPlayInFlying)/if [5/27]", """
                    }
        """);
        source.replace("tail PlayerConnection/a(PacketPlayInFlying)/block [4/30]", "after PlayerConnection/a(PacketPlayInFlying)/if [2/27]", "");
        source.replace("head PlayerConnection/a(double, double, double, float, float)", "tail PlayerConnection/a(double, double, double, float, float)", """
                this.a(d0, d1, d2, f, f1, Collections.<PacketPlayOutPosition.EnumPlayerTeleportFlags>emptySet()); // CraftBukkit fix decompile errors
        """);
        source.insert("head PlayerConnection/a(double, double, double, float, float, Set<PacketPlayOutPosition.EnumPlayerTeleportFlags>)", """
                // CraftBukkit start - Delegate to teleport(Location)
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
                PlayerTeleportEvent event = new PlayerTeleportEvent(player, from.clone(), to.clone(), PlayerTeleportEvent.TeleportCause.UNKNOWN);
                this.server.getPluginManager().callEvent(event);

                if (event.isCancelled() || to.equals(event.getTo())) {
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
                internalTeleport(dest.getX(), dest.getY(), dest.getZ(), dest.getYaw(), dest.getPitch(), Collections.emptySet());
            }

            private void internalTeleport(double d0, double d1, double d2, float f, float f1, Set set) {
                if (Float.isNaN(f)) {
                    f = 0;
                }

                if (Float.isNaN(f1)) {
                    f1 = 0;
                }
                this.justTeleported = true;
                // CraftBukkit end
        """);
        source.insert("before PlayerConnection/a(double, double, double, float, float, Set<PacketPlayOutPosition.EnumPlayerTeleportFlags>)/call setLocation", """
                // CraftBukkit start - update last location
                this.lastPosX = this.o;
                this.lastPosY = this.p;
                this.lastPosZ = this.q;
                this.lastYaw = f2;
                this.lastPitch = f3;
                // CraftBukkit end

        """);
        source.insert("after PlayerConnection/a(PacketPlayInBlockDig)/call u", """
                if (this.player.dead) return; // CraftBukkit
        """);
        source.insert("before PlayerConnection/a(PacketPlayInBlockDig)/switch", """
                // CraftBukkit start
        """);
        source.replace("after PlayerConnection/a(PacketPlayInBlockDig)/array_access", "before PlayerConnection/a(PacketPlayInBlockDig)/if [1/9]", """
                case 1: // DROP_ITEM
        """);
        source.insert("head PlayerConnection/a(PacketPlayInBlockDig)/block [2/13]", """
                        // limit how quickly items can be dropped
                        // If the ticks aren't the same then the count starts from 0 and we update the lastDropTick.
                        if (this.lastDropTick != MinecraftServer.currentTick) {
                            this.dropCount = 0;
                            this.lastDropTick = MinecraftServer.currentTick;
                        } else {
                            // Else we increment the drop count and check the amount.
                            this.dropCount++;
                            if (this.dropCount >= 20) {
                                this.c.warn(this.player.getName() + " dropped their items too quickly!");
                                this.disconnect("You dropped your items too quickly (Hacking?)");
                                return;
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("before PlayerConnection/a(PacketPlayInBlockDig)/case [2/7]", "before PlayerConnection/a(PacketPlayInBlockDig)/if [2/9]", """
                case 2: // DROP_ALL_ITEMS
        """);
        source.replace("before PlayerConnection/a(PacketPlayInBlockDig)/case [3/7]", "before PlayerConnection/a(PacketPlayInBlockDig)/call bU", """
                case 3: // RELEASE_USE_ITEM
        """);
        source.replace("before PlayerConnection/a(PacketPlayInBlockDig)/case [4/7]", "before PlayerConnection/a(PacketPlayInBlockDig)/d0", """
                case 4: // START_DESTROY_BLOCK
                case 5: // ABORT_DESTROY_BLOCK
                case 6: // STOP_DESTROY_BLOCK
        """);
        source.insert("head PlayerConnection/a(PacketPlayInBlockDig)/block [9/13]", """
                                // CraftBukkit start - fire PlayerInteractEvent
                                CraftEventFactory.callPlayerInteractEvent(this.player, Action.LEFT_CLICK_BLOCK, blockposition, packetplayinblockdig.b(), this.player.inventory.getItemInHand());
        """);
        source.insert("tail PlayerConnection/a(PacketPlayInBlockDig)/block [9/13]", """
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
            private long lastPlace = -1;
            private int packets = 0;
        """);
        source.insert("before PlayerConnection/a(PacketPlayInBlockPlace)/itemstack", """
                boolean throttled = false;
                // PaperSpigot - Allow disabling the player interaction limiter
                if (org.github.paperspigot.PaperSpigotConfig.interactLimitEnabled && lastPlace != -1 && packetplayinblockplace.timestamp - lastPlace < 30 && packets++ >= 4) {
                    throttled = true;
                } else if ( packetplayinblockplace.timestamp - lastPlace >= 30 || lastPlace == -1 )
                {
                    lastPlace = packetplayinblockplace.timestamp;
                    packets = 0;
                }
            // Spigot end

                // CraftBukkit start
                if (this.player.dead) return;

                // CraftBukkit - if rightclick decremented the item, always send the update packet. */
                // this is not here for CraftBukkit's own functionality; rather it is to fix
                // a notch bug where the item doesn't update correctly.
                boolean always = false;
                // CraftBukkit end

        """);
        source.replace("before PlayerConnection/a(PacketPlayInBlockPlace)/call useItem", "before PlayerConnection/a(PacketPlayInBlockPlace)/minus", """
                    // CraftBukkit start
                    int itemstackAmount = itemstack.count;
                    // Spigot start - skip the event if throttled
                    if (!throttled) {\s\s\s\s\s\s\s\s\s\s\s\s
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
                    double d3 = player.playerInteractManager.getGameMode() == WorldSettings.EnumGamemode.CREATIVE ? 5.0D : 4.5D;
                    Vec3D vec3d1 = vec3d.add((double) f7 * d3, (double) f6 * d3, (double) f8 * d3);
                    MovingObjectPosition movingobjectposition = this.player.world.rayTrace(vec3d, vec3d1, false);

                    boolean cancelled = false;
                    if (movingobjectposition == null || movingobjectposition.type != MovingObjectPosition.EnumMovingObjectType.BLOCK) {
                        org.bukkit.event.player.PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(this.player, Action.RIGHT_CLICK_AIR, itemstack);
                        cancelled = event.useItemInHand() == Event.Result.DENY;
                    } else {
                        if (player.playerInteractManager.firedInteract) {
                            player.playerInteractManager.firedInteract = false;
                            cancelled = player.playerInteractManager.interactResult;
                        } else {
                            org.bukkit.event.player.PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, movingobjectposition.a(), movingobjectposition.direction, itemstack, true);
                            cancelled = event.useItemInHand() == Event.Result.DENY;
                        }
                    }

                    if (!cancelled) {
                        this.player.playerInteractManager.useItem(this.player, this.player.world, itemstack);
                    }
                    }
                    // Spigot end

                    // CraftBukkit - notch decrements the counter by 1 in the above method with food,
                    // snowballs and so forth, but he does it in a place that doesn't cause the
                    // inventory update packet to get sent
                    always = (itemstack.count != itemstackAmount) || itemstack.getItem() == Item.getItemOf(Blocks.WATERLILY);
                    // CraftBukkit end
        """);
        source.insert("before PlayerConnection/a(PacketPlayInBlockPlace)/plus", """
                    // CraftBukkit start - Check if we can actually do something over this large a distance
                    Location eyeLoc = this.getPlayer().getEyeLocation();
                    double reachDistance = NumberConversions.square(eyeLoc.getX() - blockposition.getX()) + NumberConversions.square(eyeLoc.getY() - blockposition.getY()) + NumberConversions.square(eyeLoc.getZ() - blockposition.getZ());
                    if (reachDistance > (this.getPlayer().getGameMode() == org.bukkit.GameMode.CREATIVE ? CREATIVE_PLACE_DISTANCE_SQUARED : SURVIVAL_PLACE_DISTANCE_SQUARED)) {
                        return;
                    }

                    if (!worldserver.getWorldBorder().a(blockposition)) {
                        return;
                    }

        """);
        source.replace("after PlayerConnection/a(PacketPlayInBlockPlace)/plus", "after PlayerConnection/a(PacketPlayInBlockPlace)/call d", """
                        always = throttled || !this.player.playerInteractManager.interact(this.player, worldserver, itemstack, blockposition, enumdirection, packetplayinblockplace.d(), packetplayinblockplace.e(), packetplayinblockplace.f());
        """);
        source.replace("PlayerConnection/a(PacketPlayInBlockPlace)/call matches", """
                    // CraftBukkit - TODO CHECK IF NEEDED -- new if structure might not need 'always'. Kept it in for now, but may be able to remove in future
                    if (!ItemStack.matches(this.player.inventory.getItemInHand(), packetplayinblockplace.getItemStack()) || always) {
        """);
        source.replace("before PlayerConnection/a(PacketPlayInSpectate)/j", "after PlayerConnection/a(PacketPlayInSpectate)/worldserver", """
                    // CraftBukkit - use the worlds array list
                    for (WorldServer worldserver : minecraftServer.worlds) {
        """);
        source.insert("after PlayerConnection/a(PacketPlayInSpectate)/call mount", """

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
                this.server.getPluginManager().callEvent(new PlayerResourcePackStatusEvent(getPlayer(), PlayerResourcePackStatusEvent.Status.values()[packetplayinresourcepackstatus.b.ordinal()]));
            }
            // CraftBukkit end
        """);
        source.replace("head PlayerConnection/a(IChatBaseComponent)", "after PlayerConnection/a(IChatBaseComponent)/plus", """
                // CraftBukkit start - Rarely it would send a disconnect line twice
                if (this.processedDisconnect) {
                    return;
                } else {
                    this.processedDisconnect = true;
                }
                // CraftBukkit end
                PlayerConnection.c.info(this.player.getName() + " lost connection: " + ichatbasecomponent.c()); // CraftBukkit: Don't toString(). // PAIL: Rename
                // CraftBukkit start - Replace vanilla quit message handling with our own.
                /*
        """);
        source.insert("before PlayerConnection/a(IChatBaseComponent)/call q", """
                */

        """);
        source.replace("after PlayerConnection/a(IChatBaseComponent)/call q", "before PlayerConnection/a(IChatBaseComponent)/if", """
                String quitMessage = this.minecraftServer.getPlayerList().disconnect(this.player);
                if ((quitMessage != null) && (quitMessage.length() > 0)) {
                    this.minecraftServer.getPlayerList().sendMessage(CraftChatMessage.fromString(quitMessage));
                }
                // CraftBukkit end
        """);
        source.insert("before PlayerConnection/sendPacket(Packet)/try", """
                // CraftBukkit start
                if (packet == null || this.processedDisconnect) { // Spigot
                    return;
                } else if (packet instanceof PacketPlayOutSpawnPosition) {
                    PacketPlayOutSpawnPosition packet6 = (PacketPlayOutSpawnPosition) packet;
                    this.player.compassTarget = new Location(this.getPlayer().getWorld(), packet6.position.getX(), packet6.position.getY(), packet6.position.getZ());
                }
                // CraftBukkit end

        """);
        source.insert("head PlayerConnection/a(PacketPlayInHeldItemSlot)", """
                // CraftBukkit start
                if (this.player.dead) return;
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
        source.insert("after PlayerConnection/a(PacketPlayInHeldItemSlot)/plus", """
                    this.disconnect("Invalid hotbar selection (Hacking?)"); // CraftBukkit //Spigot "Nope" -> Descriptive reason
        """);
        source.replace("head PlayerConnection/a(PacketPlayInChat)", "after PlayerConnection/a(PacketPlayInChat)/equal_to", """
                // CraftBukkit start - async chat
                boolean isSync = packetplayinchat.a().startsWith("/");
                if (packetplayinchat.a().startsWith("/")) {
                    PlayerConnectionUtils.ensureMainThread(packetplayinchat, this, this.player.u());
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
                                        PlayerConnection.this.disconnect("Illegal characters in chat");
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
                                this.disconnect("Illegal characters in chat");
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
                        c.warn(this.player.getName() + " tried to send an empty message");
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
                                    PlayerConnection.this.disconnect("disconnect.spam");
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
                            this.disconnect("disconnect.spam");
                        }
                        // CraftBukkit end
        """);
        source.replace("before PlayerConnection/handleCommand(String)", "tail PlayerConnection/handleCommand(String)", """
            // CraftBukkit start - add method
            public void chat(String s, boolean async) {
                if (s.isEmpty() || this.player.getChatFlags() == EntityHuman.EnumChatVisibility.HIDDEN) {
                    return;
                }

                if (!async && s.startsWith("/")) {
                    // PaperSpigot Start
                    if (!org.bukkit.Bukkit.isPrimaryThread()) {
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
                    // PaperSpigot End
                    this.handleCommand(s);
                } else if (this.player.getChatFlags() == EntityHuman.EnumChatVisibility.SYSTEM) {
                    // Do nothing, this is coming from a plugin
                } else {
                    Player player = this.getPlayer();
                    AsyncPlayerChatEvent event = new AsyncPlayerChatEvent(async, player, s, new LazyPlayerSet());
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

                        s = String.format(event.getFormat(), event.getPlayer().getDisplayName(), event.getMessage());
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

           private void handleCommand(String s) {
                SpigotTimings.playerCommandTimer.startTiming(); // Spigot
               // CraftBukkit start - whole method
                if ( org.spigotmc.SpigotConfig.logCommands ) // Spigot
                this.c.info(this.player.getName() + " issued server command: " + s);

                CraftPlayer player = this.getPlayer();

                PlayerCommandPreprocessEvent event = new PlayerCommandPreprocessEvent(player, s, new LazyPlayerSet());
                this.server.getPluginManager().callEvent(event);

                if (event.isCancelled()) {
                    SpigotTimings.playerCommandTimer.stopTiming(); // Spigot
                    return;
                }

                try {
                    if (this.server.dispatchCommand(event.getPlayer(), event.getMessage().substring(1))) {
                        SpigotTimings.playerCommandTimer.stopTiming(); // Spigot
                        return;
                    }
                } catch (org.bukkit.command.CommandException ex) {
                    player.sendMessage(org.bukkit.ChatColor.RED + "An internal error occurred while attempting to perform this command");
                    java.util.logging.Logger.getLogger(PlayerConnection.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
                    SpigotTimings.playerCommandTimer.stopTiming(); // Spigot
                    return;
                }
                SpigotTimings.playerCommandTimer.stopTiming(); // Spigot
                // this.minecraftServer.getCommandHandler().a(this.player, s);
                // CraftBukkit end
        """);
        source.insert("head PlayerConnection/a(PacketPlayInArmAnimation)", """
                if (this.player.dead) return; // CraftBukkit
        """);
        source.insert("before PlayerConnection/a(PacketPlayInArmAnimation)/call bw", """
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
                double d3 = player.playerInteractManager.getGameMode() == WorldSettings.EnumGamemode.CREATIVE ? 5.0D : 4.5D;
                Vec3D vec3d1 = vec3d.add((double) f7 * d3, (double) f6 * d3, (double) f8 * d3);
                MovingObjectPosition movingobjectposition = this.player.world.rayTrace(vec3d, vec3d1, false);

                if (movingobjectposition == null || movingobjectposition.type != MovingObjectPosition.EnumMovingObjectType.BLOCK) {
                    CraftEventFactory.callPlayerInteractEvent(this.player, Action.LEFT_CLICK_AIR, this.player.inventory.getItemInHand());
                }

                // Arm swing animation
                PlayerAnimationEvent event = new PlayerAnimationEvent(this.getPlayer());
                this.server.getPluginManager().callEvent(event);

                if (event.isCancelled()) return;
                // CraftBukkit end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInEntityAction)/call u", """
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
        source.replace("after PlayerConnection/a(PacketPlayInEntityAction)/call a", "after PlayerConnection/a(PacketPlayInEntityAction)/assignment", """
                    // this.checkMovement = false; // CraftBukkit - this is handled in teleport
        """);
        source.insert("head PlayerConnection/a(PacketPlayInUseEntity)", """
                if (this.player.dead) return; // CraftBukkit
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
        source.insert("after PlayerConnection/a(PacketPlayInUseEntity)/call h", """
                        ItemStack itemInHand = this.player.inventory.getItemInHand(); // CraftBukkit

                        if (packetplayinuseentity.a() == PacketPlayInUseEntity.EnumEntityUseAction.INTERACT
                                || packetplayinuseentity.a() == PacketPlayInUseEntity.EnumEntityUseAction.INTERACT_AT) {
                            // CraftBukkit start
                            boolean triggerLeashUpdate = itemInHand != null && itemInHand.getItem() == Items.LEAD && entity instanceof EntityInsentient;
                            Item origItem = this.player.inventory.getItemInHand() == null ? null : this.player.inventory.getItemInHand().getItem();
                            PlayerInteractEntityEvent event;
                            if (packetplayinuseentity.a() == PacketPlayInUseEntity.EnumEntityUseAction.INTERACT) {
                                event = new PlayerInteractEntityEvent((Player) this.getPlayer(), entity.getBukkitEntity());
                            } else {
                                Vec3D target = packetplayinuseentity.b();
                                event = new PlayerInteractAtEntityEvent((Player) this.getPlayer(), entity.getBukkitEntity(), new org.bukkit.util.Vector(target.a, target.b, target.c));
                            }
                            this.server.getPluginManager().callEvent(event);

                            if (triggerLeashUpdate && (event.isCancelled() || this.player.inventory.getItemInHand() == null || this.player.inventory.getItemInHand().getItem() != Items.LEAD)) {
                                // Refresh the current leash state
                                this.sendPacket(new PacketPlayOutAttachEntity(1, entity, ((EntityInsentient) entity).getLeashHolder()));
                            }

                            if (event.isCancelled() || this.player.inventory.getItemInHand() == null || this.player.inventory.getItemInHand().getItem() != origItem) {
                                // Refresh the current entity metadata
                                this.sendPacket(new PacketPlayOutEntityMetadata(entity.getId(), entity.datawatcher, true));
                            }

                            if (event.isCancelled()) {
                                return;
                            }
                            // CraftBukkit end
                        }
        """);
        source.insert("before PlayerConnection/a(PacketPlayInUseEntity)/access INTERACT_AT", """

                            // CraftBukkit start
                            if (itemInHand != null && itemInHand.count <= -1) {
                                this.player.updateInventory(this.player.activeContainer);
                            }
                            // CraftBukkit end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInUseEntity)/call b", """

                            // CraftBukkit start
                            if (itemInHand != null && itemInHand.count <= -1) {
                                this.player.updateInventory(this.player.activeContainer);
                            }
                            // CraftBukkit end
        """);
        source.replace("PlayerConnection/a(PacketPlayInUseEntity)/instance_of", """
                            if (entity instanceof EntityItem || entity instanceof EntityExperienceOrb || entity instanceof EntityArrow || (entity == this.player && !player.isSpectator())) { // CraftBukkit
        """);
        source.insert("after PlayerConnection/a(PacketPlayInUseEntity)/call attack", """

                            // CraftBukkit start
                            if (itemInHand != null && itemInHand.count <= -1) {
                                this.player.updateInventory(this.player.activeContainer);
                            }
                            // CraftBukkit end
        """);
        source.replace("after PlayerConnection/a(PacketPlayInClientCommand)/access viewingCredits", "before PlayerConnection/a(PacketPlayInClientCommand)/call isHardcore", """
                        // this.player = this.minecraftServer.getPlayerList().moveToWorld(this.player, 0, true);
                        this.minecraftServer.getPlayerList().changeDimension(this.player, 0, PlayerTeleportEvent.TeleportCause.END_PORTAL); // CraftBukkit - reroute logic through custom portal management
        """);
        source.insert("head PlayerConnection/a(PacketPlayInCloseWindow)", """
                if (this.player.dead) return; // CraftBukkit
        """);
        source.insert("after PlayerConnection/a(PacketPlayInCloseWindow)/call u", """

                CraftEventFactory.handleInventoryCloseEvent(this.player); // CraftBukkit

        """);
        source.insert("head PlayerConnection/a(PacketPlayInWindowClick)", """
                if (this.player.dead) return; // CraftBukkit
        """);
        source.replace("after PlayerConnection/a(PacketPlayInWindowClick)/equal_to", "before PlayerConnection/a(PacketPlayInWindowClick)/arraylist", """
                    boolean cancelled = this.player.isSpectator(); // CraftBukkit - see below if
                    if (false) { // this.player.isSpectator()) {
        """);
        source.replace("PlayerConnection/a(PacketPlayInWindowClick)/call f", """
                        // ItemStack itemstack = this.player.activeContainer.clickItem(packetplayinwindowclick.b(), packetplayinwindowclick.c(), packetplayinwindowclick.f(), this.player);
                        // CraftBukkit start - Call InventoryClickEvent
                        if (packetplayinwindowclick.b() < -1 && packetplayinwindowclick.b() != -999) {
                            return;
                        }

                        InventoryView inventory = this.player.activeContainer.getBukkitView();
                        SlotType type = CraftInventoryView.getSlotType(inventory, packetplayinwindowclick.b());

                        InventoryClickEvent event = null;
                        ClickType click = ClickType.UNKNOWN;
                        InventoryAction action = InventoryAction.UNKNOWN;

                        ItemStack itemstack = null;

                        if (packetplayinwindowclick.b() == -1) {
                            type = SlotType.OUTSIDE; // override
                            click = packetplayinwindowclick.c() == 0 ? ClickType.WINDOW_BORDER_LEFT : ClickType.WINDOW_BORDER_RIGHT;
                            action = InventoryAction.NOTHING;
                        } else if (packetplayinwindowclick.f() == 0) {
                            if (packetplayinwindowclick.c() == 0) {
                                click = ClickType.LEFT;
                            } else if (packetplayinwindowclick.c() == 1) {
                                click = ClickType.RIGHT;
                            }
                            if (packetplayinwindowclick.c() == 0 || packetplayinwindowclick.c() == 1) {
                                action = InventoryAction.NOTHING; // Don't want to repeat ourselves
                                if (packetplayinwindowclick.b() == -999) {
                                    if (player.inventory.getCarried() != null) {
                                        action = packetplayinwindowclick.c() == 0 ? InventoryAction.DROP_ALL_CURSOR : InventoryAction.DROP_ONE_CURSOR;
                                    }
                                } else {
                                    Slot slot = this.player.activeContainer.getSlot(packetplayinwindowclick.b());
                                    if (slot != null) {
                                        ItemStack clickedItem = slot.getItem();
                                        ItemStack cursor = player.inventory.getCarried();
                                        if (clickedItem == null) {
                                            if (cursor != null) {
                                                action = packetplayinwindowclick.c() == 0 ? InventoryAction.PLACE_ALL : InventoryAction.PLACE_ONE;
                                            }
                                        } else if (slot.isAllowed(player)) {
                                            if (cursor == null) {
                                                action = packetplayinwindowclick.c() == 0 ? InventoryAction.PICKUP_ALL : InventoryAction.PICKUP_HALF;
                                            } else if (slot.isAllowed(cursor)) {
                                                if (clickedItem.doMaterialsMatch(cursor) && ItemStack.equals(clickedItem, cursor)) {
                                                    int toPlace = packetplayinwindowclick.c() == 0 ? cursor.count : 1;
                                                    toPlace = Math.min(toPlace, clickedItem.getMaxStackSize() - clickedItem.count);
                                                    toPlace = Math.min(toPlace, slot.inventory.getMaxStackSize() - clickedItem.count);
                                                    if (toPlace == 1) {
                                                        action = InventoryAction.PLACE_ONE;
                                                    } else if (toPlace == cursor.count) {
                                                        action = InventoryAction.PLACE_ALL;
                                                    } else if (toPlace < 0) {
                                                        action = toPlace != -1 ? InventoryAction.PICKUP_SOME : InventoryAction.PICKUP_ONE; // this happens with oversized stacks
                                                    } else if (toPlace != 0) {
                                                        action = InventoryAction.PLACE_SOME;
                                                    }
                                                } else if (cursor.count <= slot.getMaxStackSize()) {
                                                    action = InventoryAction.SWAP_WITH_CURSOR;
                                                }
                                            } else if (cursor.getItem() == clickedItem.getItem() && (!cursor.usesData() || cursor.getData() == clickedItem.getData()) && ItemStack.equals(cursor, clickedItem)) {
                                                if (clickedItem.count >= 0) {
                                                    if (clickedItem.count + cursor.count <= cursor.getMaxStackSize()) {
                                                        // As of 1.5, this is result slots only
                                                        action = InventoryAction.PICKUP_ALL;
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else if (packetplayinwindowclick.f() == 1) {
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
                        } else if (packetplayinwindowclick.f() == 2) {
                            if (packetplayinwindowclick.c() >= 0 && packetplayinwindowclick.c() < 9) {
                                click = ClickType.NUMBER_KEY;
                                Slot clickedSlot = this.player.activeContainer.getSlot(packetplayinwindowclick.b());
                                if (clickedSlot.isAllowed(player)) {
                                    ItemStack hotbar = this.player.inventory.getItem(packetplayinwindowclick.c());
                                    boolean canCleanSwap = hotbar == null || (clickedSlot.inventory == player.inventory && clickedSlot.isAllowed(hotbar)); // the slot will accept the hotbar item
                                    if (clickedSlot.hasItem()) {
                                        if (canCleanSwap) {
                                            action = InventoryAction.HOTBAR_SWAP;
                                        } else {
                                            int firstEmptySlot = player.inventory.getFirstEmptySlotIndex();
                                            if (firstEmptySlot > -1) {
                                                action = InventoryAction.HOTBAR_MOVE_AND_READD;
                                            } else {
                                                action = InventoryAction.NOTHING; // This is not sane! Mojang: You should test for other slots of same type
                                            }
                                        }
                                    } else if (!clickedSlot.hasItem() && hotbar != null && clickedSlot.isAllowed(hotbar)) {
                                        action = InventoryAction.HOTBAR_SWAP;
                                    } else {
                                        action = InventoryAction.NOTHING;
                                    }
                                } else {
                                    action = InventoryAction.NOTHING;
                                }
                                // Special constructor for number key
                                event = new InventoryClickEvent(inventory, type, packetplayinwindowclick.b(), click, action, packetplayinwindowclick.c());
                            }
                        } else if (packetplayinwindowclick.f() == 3) {
                            if (packetplayinwindowclick.c() == 2) {
                                click = ClickType.MIDDLE;
                                if (packetplayinwindowclick.b() == -999) {
                                    action = InventoryAction.NOTHING;
                                } else {
                                    Slot slot = this.player.activeContainer.getSlot(packetplayinwindowclick.b());
                                    if (slot != null && slot.hasItem() && player.abilities.canInstantlyBuild && player.inventory.getCarried() == null) {
                                        action = InventoryAction.CLONE_STACK;
                                    } else {
                                        action = InventoryAction.NOTHING;
                                    }
                                }
                            } else {
                                click = ClickType.UNKNOWN;
                                action = InventoryAction.UNKNOWN;
                            }
                        } else if (packetplayinwindowclick.f() == 4) {
                            if (packetplayinwindowclick.b() >= 0) {
                                if (packetplayinwindowclick.c() == 0) {
                                    click = ClickType.DROP;
                                    Slot slot = this.player.activeContainer.getSlot(packetplayinwindowclick.b());
                                    if (slot != null && slot.hasItem() && slot.isAllowed(player) && slot.getItem() != null && slot.getItem().getItem() != Item.getItemOf(Blocks.AIR)) {
                                        action = InventoryAction.DROP_ONE_SLOT;
                                    } else {
                                        action = InventoryAction.NOTHING;
                                    }
                                } else if (packetplayinwindowclick.c() == 1) {
                                    click = ClickType.CONTROL_DROP;
                                    Slot slot = this.player.activeContainer.getSlot(packetplayinwindowclick.b());
                                    if (slot != null && slot.hasItem() && slot.isAllowed(player) && slot.getItem() != null && slot.getItem().getItem() != Item.getItemOf(Blocks.AIR)) {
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
                        } else if (packetplayinwindowclick.f() == 5) {
                            itemstack = this.player.activeContainer.clickItem(packetplayinwindowclick.b(), packetplayinwindowclick.c(), 5, this.player);
                        } else if (packetplayinwindowclick.f() == 6) {
                            click = ClickType.DOUBLE_CLICK;
                            action = InventoryAction.NOTHING;
                            if (packetplayinwindowclick.b() >= 0 && this.player.inventory.getCarried() != null) {
                                ItemStack cursor = this.player.inventory.getCarried();
                                action = InventoryAction.NOTHING;
                                // Quick check for if we have any of the item
                                if (inventory.getTopInventory().contains(org.bukkit.Material.getMaterial(Item.getId(cursor.getItem()))) || inventory.getBottomInventory().contains(org.bukkit.Material.getMaterial(Item.getId(cursor.getItem())))) {
                                    action = InventoryAction.COLLECT_TO_CURSOR;
                                }
                            }
                        }
                        // TODO check on updates

                        if (packetplayinwindowclick.f() != 5) {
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
                            server.getPluginManager().callEvent(event);

                            switch (event.getResult()) {
                                case ALLOW:
                                case DEFAULT:
                                    itemstack = this.player.activeContainer.clickItem(packetplayinwindowclick.b(), packetplayinwindowclick.c(), packetplayinwindowclick.f(), this.player);
                                    // PaperSpigot start - Stackable Buckets
                                    if (itemstack != null &&
                                            ((itemstack.getItem() == Items.LAVA_BUCKET && PaperSpigotConfig.stackableLavaBuckets) ||
                                                    (itemstack.getItem() == Items.WATER_BUCKET && PaperSpigotConfig.stackableWaterBuckets) ||
                                                    (itemstack.getItem() == Items.MILK_BUCKET && PaperSpigotConfig.stackableMilkBuckets))) {
                                        if (action == InventoryAction.MOVE_TO_OTHER_INVENTORY) {
                                            this.player.updateInventory(this.player.activeContainer);
                                        } else {
                                            this.player.playerConnection.sendPacket(new PacketPlayOutSetSlot(-1, -1, this.player.inventory.getCarried()));
                                            this.player.playerConnection.sendPacket(new PacketPlayOutSetSlot(this.player.activeContainer.windowId, packetplayinwindowclick.b(), this.player.activeContainer.getSlot(packetplayinwindowclick.b()).getItem()));
                                        }
                                    }
                                    // PaperSpigot end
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
        source.replace("after PlayerConnection/a(PacketPlayInSetCreativeSlot)/plus", "after PlayerConnection/a(PacketPlayInSetCreativeSlot)/flag2", """
                    // CraftBukkit - Add invalidItems check
                    boolean flag2 = itemstack == null || itemstack.getItem() != null && (!invalidItems.contains(Item.getId(itemstack.getItem())) || !org.spigotmc.SpigotConfig.filterCreativeItems); // Spigot
        """);
        source.insert("after PlayerConnection/a(PacketPlayInSetCreativeSlot)/flag3", """
                    // CraftBukkit start - Call click event
                    if (flag || (flag1 && !ItemStack.matches(this.player.defaultContainer.getSlot(packetplayinsetcreativeslot.a()).getItem(), packetplayinsetcreativeslot.getItemStack()))) { // Insist on valid slot

                        org.bukkit.entity.HumanEntity player = this.player.getBukkitEntity();
                        InventoryView inventory = new CraftInventoryView(player, player.getInventory(), this.player.defaultContainer);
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
                            flag2 = flag3 = true;
                            break;
                        case DEFAULT:
                            break;
                        case DENY:
                            // Reset the slot
                            if (packetplayinsetcreativeslot.a() >= 0) {
                                this.player.playerConnection.sendPacket(new PacketPlayOutSetSlot(this.player.defaultContainer.windowId, packetplayinsetcreativeslot.a(), this.player.defaultContainer.getSlot(packetplayinsetcreativeslot.a()).getItem()));
                                this.player.playerConnection.sendPacket(new PacketPlayOutSetSlot(-1, -1, null));
                            }
                            return;
                        }
                    }
                    // CraftBukkit end
        """);
        source.insert("head PlayerConnection/a(PacketPlayInTransaction)", """
                if (this.player.dead) return; // CraftBukkit
        """);
        source.insert("head PlayerConnection/a(PacketPlayInUpdateSign)", """
                if (this.player.dead) return; // CraftBukkit
        """);
        source.insert("after PlayerConnection/a(PacketPlayInUpdateSign)/plus", """
                        this.sendPacket(new PacketPlayOutUpdateSign(tileentity.world, packetplayinupdatesign.a(), tileentitysign.lines)); // CraftBukkit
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
                        lines[i] = EnumChatFormat.a(aichatbasecomponent[i].c());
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
        source.replace("after PlayerConnection/a(PacketPlayInAbilities)/call u", "tail PlayerConnection/a(PacketPlayInAbilities)", """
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
        source.insert("after PlayerConnection/a(PacketPlayInTabComplete)/call u", """
                // CraftBukkit start
                if (chatSpamField.addAndGet(this, 10) > 500 && !this.minecraftServer.getPlayerList().isOp(this.player.getProfile())) {
                    this.disconnect("disconnect.spam");
                    return;
                }
                // CraftBukkit end
        """);
        source.insert("before PlayerConnection/a(PacketPlayInCustomPayload)/if [1/27]", """
                try { // CraftBukkit
        """);
        source.insert("head PlayerConnection/a(PacketPlayInCustomPayload)/block [7/43]", """
                                itemstack1 = new ItemStack(Items.WRITABLE_BOOK); // CraftBukkit
        """);
        source.insert("tail PlayerConnection/a(PacketPlayInCustomPayload)/block [7/43]", """
                                CraftEventFactory.handleEditBookEvent(player, itemstack1); // CraftBukkit
        """);
        source.insert("after PlayerConnection/a(PacketPlayInCustomPayload)/use exception", """
                        this.disconnect("Invalid book data!"); // CraftBukkit
        """);
        source.insert("before PlayerConnection/a(PacketPlayInCustomPayload)/call getName", """
                                // CraftBukkit start
                                itemstack1 = new ItemStack(Items.WRITTEN_BOOK);
        """);
        source.insert("after PlayerConnection/a(PacketPlayInCustomPayload)/call setItem", """
                                CraftEventFactory.handleEditBookEvent(player, itemstack1);
                                // CraftBukkit end
        """);
        source.insert("after PlayerConnection/a(PacketPlayInCustomPayload)/use exception1", """
                        this.disconnect("Invalid book data!"); // CraftBukkit
        """);
        source.insert("after PlayerConnection/a(PacketPlayInCustomPayload)/use exception2", """
                        this.disconnect("Invalid trade data!"); // CraftBukkit
        """);
        source.replace("PlayerConnection/a(PacketPlayInCustomPayload)/access abilities", """
                    } else if (this.player.getBukkitEntity().isOp() && this.player.abilities.canInstantlyBuild) { // CraftBukkit - Change to Bukkit OP versus Vanilla OP
        """);
        source.insert("after PlayerConnection/a(PacketPlayInCustomPayload)/use exception3", """
                            this.disconnect("Invalid CommandBlock data!"); // CraftBukkit
        """);
        source.insert("after PlayerConnection/a(PacketPlayInCustomPayload)/use exception4", """
                            this.disconnect("Invalid beacon data!"); // CraftBukkit
        """);
        source.insert("after PlayerConnection/a(PacketPlayInCustomPayload)/if [1/26]", """
                // CraftBukkit start
                else if (packetplayincustompayload.a().equals("REGISTER")) {
                    String channels = packetplayincustompayload.b().toString(com.google.common.base.Charsets.UTF_8);
                    for (String channel : channels.split("\\0")) {
                        getPlayer().addChannel(channel);
                    }
                } else if (packetplayincustompayload.a().equals("UNREGISTER")) {
                    String channels = packetplayincustompayload.b().toString(com.google.common.base.Charsets.UTF_8);
                    for (String channel : channels.split("\\0")) {
                        getPlayer().removeChannel(channel);
                    }
                } else {
                    byte[] data = new byte[packetplayincustompayload.b().readableBytes()];
                    packetplayincustompayload.b().readBytes(data);
                    server.getMessenger().dispatchIncomingMessage(player.getBukkitEntity(), packetplayincustompayload.a(), data);
                }
                // CraftBukkit end
                // CraftBukkit start
                } finally {
                    if (packetplayincustompayload.b().refCnt() > 0) {
                        packetplayincustompayload.b().release();
                    }
                }
                // CraftBukkit end
            }
        """);
        source.insert("tail PlayerConnection/a(PacketPlayInCustomPayload)", """
            // CraftBukkit start - Add "isDisconnected" method
            public boolean isDisconnected() { // Spigot
                return !this.player.joining && !this.networkManager.channel.config().isAutoRead();
        """);
    }
}
