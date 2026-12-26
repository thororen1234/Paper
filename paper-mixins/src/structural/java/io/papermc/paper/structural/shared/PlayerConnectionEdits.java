package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class PlayerConnectionEdits {

    private PlayerConnectionEdits() {
    }

    public static void checkArmSwing(final Source source) {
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
    }

    public static void dispatchChatCommands(final Source source) {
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
    }

    public static void filterChatSpam(final Source source) {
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
    }

    public static void filterLegacySpam(final Source source) {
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
    }

    public static void fireCreativeClick(final Source source) {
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
                                this.player.playerConnection.sendPacket(new PacketPlayOutSetSlot(-1, -1, ItemStack.a));
                            }
                            return;
                        }
                    }
                    // CraftBukkit end
        """);
    }

    public static void fireFlightEvent(final Source source, final String start, final String end) {
        source.replace(start, end, """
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
    }

    public static void fireInteractionEvent(final Source source) {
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
                                this.sendPacket(new PacketPlayOutEntityMetadata(entity.getId(), entity.datawatcher, true));
                            }

                            if (event.isCancelled()) {
                                return;
                            }
                            // CraftBukkit end
                        }

        """);
    }

    public static void fireJumpEvent(final Source source, final String node) {
        source.replace(node, """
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
    }

    public static void fireLegacyCreativeClick(final Source source) {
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
    }

    public static void firePlayerMoveEvent(final Source source) {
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
    }

    public static void fireSignChangeEvent(final Source source) {
        source.insert("after PlayerConnection/a(PacketPlayInUpdateSign)/for_loop", """
                    SignChangeEvent event = new SignChangeEvent((org.bukkit.craftbukkit.block.CraftBlock) player.getWorld().getBlockAt(x, y, z), this.server.getPlayer(this.player), lines);
                    this.server.getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        System.arraycopy(org.bukkit.craftbukkit.block.CraftSign.sanitizeLines(event.getLines()), 0, tileentitysign.lines, 0, 4);
                        tileentitysign.isEditable = false;
                     }
                    // CraftBukkit end
        """);
    }

    public static void fireToggleEvents(final Source source, final String location) {
        source.insert(location, """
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
    }

    public static void fireVehicleMoveEvent(final Source source) {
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
    }

    public static void handleInventoryClick(final Source source) {
        source.insert("before PlayerConnection/a(PacketPlayInWindowClick)/call f", """
                        InventoryView inventory = this.player.activeContainer.getBukkitView();
                        SlotType type = inventory.getSlotType(packetplayinwindowclick.c());

                        InventoryClickEvent event;
                        ClickType click = ClickType.UNKNOWN;
                        InventoryAction action = InventoryAction.UNKNOWN;

                        ItemStack itemstack = ItemStack.a;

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
                                if (packetplayinwindowclick.d() >= 0 && packetplayinwindowclick.d() < 9) {
                                    click = ClickType.NUMBER_KEY;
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

                            if (event instanceof CraftItemEvent) {
                                // Need to update the inventory on crafting to
                                // correctly support custom recipes
                                player.updateInventory(player.activeContainer);
                            }
                        }
                        // CraftBukkit end
        """);
    }

    public static void handleLegacyInventoryClick(final Source source) {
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
    }

    public static void handleRelativeTeleport(final Source source) {
        source.replace("before PlayerConnection/a(double, double, double, float, float, Set<PacketPlayOutPosition.EnumPlayerTeleportFlags>)/new Vec3D", "before PlayerConnection/a(double, double, double, float, float, Set<PacketPlayOutPosition.EnumPlayerTeleportFlags>)/f2", """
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
                this.teleportPos = new Vec3D(d0, d1, d2);
                if (set.contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.X)) {
                    this.teleportPos = this.teleportPos.add(this.player.locX, 0.0D, 0.0D);
                }

                if (set.contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.Y)) {
                    this.teleportPos = this.teleportPos.add(0.0D, this.player.locY, 0.0D);
                }

                if (set.contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.Z)) {
                    this.teleportPos = this.teleportPos.add(0.0D, 0.0D, this.player.locZ);
                }
                // CraftBukkit end
        """);
    }

    public static void limitInteractions(final Source source) {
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
    }

    public static void limitItemDrops(final Source source, final String location) {
        source.insert(location, """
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
    }

    public static void timeCommands(final Source source) {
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
    }

    public static void validateChat(final Source source) {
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
    }

    public static void validateLegacyChat(final Source source) {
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
    }
}
