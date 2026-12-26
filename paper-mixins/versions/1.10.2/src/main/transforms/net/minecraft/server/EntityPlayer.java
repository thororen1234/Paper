package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPlayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityPlayer", """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.WeatherType;
        import org.bukkit.craftbukkit.CraftWorld;
        import org.bukkit.craftbukkit.entity.CraftPlayer;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.inventory.InventoryType;
        import org.bukkit.event.player.PlayerChangedMainHandEvent;
        import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
        import org.bukkit.inventory.MainHand;
        // CraftBukkit end

        """);
        source.replace("after EntityPlayer/bS", "after EntityPlayer/locale", """
            public String locale = null; // Spigot private -> public // Paper - default to null
        """);
        source.insert("after EntityPlayer/viewingCredits", """
            // Paper start - Player view distance API
            private int viewDistance = -1;
            public int getViewDistance() {
                return viewDistance == -1 ? ((WorldServer) world).getPlayerChunkMap().getViewDistance() : viewDistance;
            }
            public void setViewDistance(int viewDistance) {
                this.viewDistance = viewDistance;
            }
            // Paper end
            private int containerUpdateDelay; // Paper

            // CraftBukkit start
            public String displayName;
            public IChatBaseComponent listName;
            public org.bukkit.Location compassTarget;
            public int newExp = 0;
            public int newLevel = 0;
            public int newTotalExp = 0;
            public boolean keepLevel = false;
            public double maxHealthCache;
            public boolean joining = true;
            // CraftBukkit end
        """);
        source.insert("tail EntityPlayer/<init>(MinecraftServer, WorldServer, GameProfile, PlayerInteractManager)", """
                // CraftBukkit start
                this.displayName = this.getName();
                // this.canPickUpLoot = true; TODO
                this.maxHealthCache = this.getMaxHealth();
                // CraftBukkit end
        """);
        source.insert("tail EntityPlayer/a(NBTTagCompound)", """
                if (this.locY > 300) this.locY = 257; // Paper - bring down to a saner Y level if out of world
                this.getBukkitEntity().readExtraData(nbttagcompound); // CraftBukkit
        """);
        source.insert("after EntityPlayer/b(NBTTagCompound)/if", """
                this.getBukkitEntity().setExtraData(nbttagcompound); // CraftBukkit
            }
        """);
        source.insert("tail EntityPlayer/b(NBTTagCompound)", """
            // CraftBukkit start - World fallback code, either respawn location or global spawn
            public void spawnIn(World world) {
                super.spawnIn(world);
                if (world == null) {
                    this.dead = false;
                    BlockPosition position = null;
                    if (this.spawnWorld != null && !this.spawnWorld.equals("")) {
                        CraftWorld cworld = (CraftWorld) Bukkit.getServer().getWorld(this.spawnWorld);
                        if (cworld != null && this.getBed() != null) {
                            world = cworld.getHandle();
                            position = EntityHuman.getBed(cworld.getHandle(), this.getBed(), false);
                        }
                    }
                    if (world == null || position == null) {
                        world = ((CraftWorld) Bukkit.getServer().getWorlds().get(0)).getHandle();
                        position = world.getSpawn();
                    }
                    this.world = world;
                    this.setPosition(position.getX() + 0.5, position.getY(), position.getZ() + 0.5);
                }
                this.dimension = ((WorldServer) this.world).dimension;
                this.playerInteractManager.a((WorldServer) world);
        """);
        source.insert("after EntityPlayer/b(NBTTagCompound)", """
            // CraftBukkit end
        """);
        source.insert("head EntityPlayer/m()", """
                // CraftBukkit start
                if (this.joining) {
                    this.joining = false;
                }
                // CraftBukkit end
        """);
        source.replace("EntityPlayer/m()/call b", """
                // Paper start - Configurable container update tick rate
                if (--containerUpdateDelay <= 0) {
                    this.activeContainer.b();
                    containerUpdateDelay = world.paperConfig.containerUpdateTickRate;
                }
                // Paper end
        """);
        source.replace("after EntityPlayer/k_()/conditional_or", "after EntityPlayer/k_()/new PacketPlayOutUpdateHealth", """
                        this.playerConnection.sendPacket(new PacketPlayOutUpdateHealth(this.getBukkitEntity().getScaledHealth(), this.foodData.getFoodLevel(), this.foodData.getSaturationLevel())); // CraftBukkit
        """);
        source.insert("after EntityPlayer/k_()/if [6/11]", """

                    // CraftBukkit start - Force max health updates
                    if (this.maxHealthCache != this.getMaxHealth()) {
                        this.getBukkitEntity().updateScaledHealth();
                    }
                    // CraftBukkit end
        """);
        source.insert("before EntityPlayer/k_()/catch", """
                    // CraftBukkit start - initialize oldLevel and fire PlayerLevelChangeEvent
                    if (this.oldLevel == -1) {
                        this.oldLevel = this.expLevel;
                    }

                    if (this.oldLevel != this.expLevel) {
                        CraftEventFactory.callPlayerLevelChangeEvent(this.world.getServer().getPlayer((EntityPlayer) this), this.oldLevel, this.expLevel);
                        this.oldLevel = this.expLevel;
                    }
                    // CraftBukkit end
        """);
        source.replace("head EntityPlayer/a(IScoreboardCriteria, int)", "before EntityPlayer/a(IScoreboardCriteria, int)/iterator", """
                Collection collection = this.world.getServer().getScoreboardManager().getScoreboardScores(iscoreboardcriteria, this.getName(), new java.util.ArrayList<ScoreboardScore>()); // CraftBukkit - Use our scores instead
        """);
        source.replace("before EntityPlayer/a(IScoreboardCriteria, int)/type_cast", "after EntityPlayer/a(IScoreboardCriteria, int)/call getName", """
                    ScoreboardScore scoreboardscore = (ScoreboardScore) iterator.next(); // CraftBukkit - Use our scores instead
        """);
        source.replace("after EntityPlayer/die(DamageSource)/call sendPacket", "after EntityPlayer/die(DamageSource)/call aQ", """
                // CraftBukkit start - fire PlayerDeathEvent
                if (this.dead) {
                    return;
                }
                java.util.List<org.bukkit.inventory.ItemStack> loot = new java.util.ArrayList<org.bukkit.inventory.ItemStack>();
                boolean keepInventory = this.world.getGameRules().getBoolean("keepInventory");
        """);
        source.replace("before EntityPlayer/die(DamageSource)/access ALWAYS", "tail EntityPlayer/die(DamageSource)/block [5/10]", """
                if (!keepInventory) {
                    for (int i = 0; i < this.inventory.items.length; ++i) {
                        if (this.inventory.items[i] != null) {
                            loot.add(CraftItemStack.asCraftMirror(this.inventory.items[i]));
        """);
        source.replace("after EntityPlayer/die(DamageSource)/if [3/6]", "after EntityPlayer/die(DamageSource)/call sendMessage", """
                    }
                    for (int i = 0; i < this.inventory.armor.length; ++i) {
                        if (this.inventory.armor[i] != null) {
                            loot.add(CraftItemStack.asCraftMirror(this.inventory.armor[i]));
                        }
                    }
                    for (int i = 0; i < this.inventory.extraSlots.length; ++i) {
                        if (this.inventory.extraSlots[i] != null) {
                            loot.add(CraftItemStack.asCraftMirror(this.inventory.extraSlots[i]));
                        }
        """);
        source.replace("before EntityPlayer/die(DamageSource)/call isSpectator", "after EntityPlayer/die(DamageSource)/call n", """
                IChatBaseComponent chatmessage = this.getCombatTracker().getDeathMessage();

                String deathmessage = chatmessage.toPlainText();
                org.bukkit.event.entity.PlayerDeathEvent event = CraftEventFactory.callPlayerDeathEvent(this, loot, deathmessage, keepInventory);

                String deathMessage = event.getDeathMessage();

                if (deathMessage != null && deathMessage.length() > 0 && flag) { // TODO: allow plugins to override?
                    if (deathMessage.equals(deathmessage)) {
                        ScoreboardTeamBase scoreboardteambase = this.aQ();

                        if (scoreboardteambase != null && scoreboardteambase.getDeathMessageVisibility() != ScoreboardTeamBase.EnumNameTagVisibility.ALWAYS) {
                            if (scoreboardteambase.getDeathMessageVisibility() == ScoreboardTeamBase.EnumNameTagVisibility.HIDE_FOR_OTHER_TEAMS) {
                                this.server.getPlayerList().a((EntityHuman) this, chatmessage);
                            } else if (scoreboardteambase.getDeathMessageVisibility() == ScoreboardTeamBase.EnumNameTagVisibility.HIDE_FOR_OWN_TEAM) {
                                this.server.getPlayerList().b((EntityHuman) this, chatmessage);
                            }
                        } else {
                            this.server.getPlayerList().sendMessage(chatmessage);
                        }
                    } else {
                        this.server.getPlayerList().sendMessage(org.bukkit.craftbukkit.util.CraftChatMessage.fromString(deathMessage));
                    }
        """);
        source.replace("before EntityPlayer/die(DamageSource)/collection", "before EntityPlayer/die(DamageSource)/iterator", """
                // we clean the player's inventory after the EntityDeathEvent is called so plugins can get the exact state of the inventory.
                if (!event.getKeepInventory()) {
                    for (int i = 0; i < this.inventory.items.length; ++i) {
                        this.inventory.items[i] = null;
                    }
                    for (int i = 0; i < this.inventory.armor.length; ++i) {
                        this.inventory.armor[i] = null;
                    }
                    for (int i = 0; i < this.inventory.extraSlots.length; ++i) {
                        this.inventory.extraSlots[i] = null;
                    }
                }

                this.closeInventory();
                this.setSpectatorTarget(this); // Remove spectated target
                // CraftBukkit end

                // CraftBukkit - Get our scores instead
                Collection collection = this.world.getServer().getScoreboardManager().getScoreboardScores(IScoreboardCriteria.d, this.getName(), new java.util.ArrayList<ScoreboardScore>());
        """);
        source.replace("before EntityPlayer/die(DamageSource)/call next", "after EntityPlayer/die(DamageSource)/call getName", """
                    ScoreboardScore scoreboardscore = (ScoreboardScore) iterator.next(); // CraftBukkit - Use our scores instead
        """);
        source.replace("head EntityPlayer/canPvP()", "tail EntityPlayer/canPvP()", """
                // CraftBukkit - this.server.getPvP() -> this.world.pvpMode
                return this.world.pvpMode;
        """);
        source.insert("after EntityPlayer/canPvP()", """


            // Paper start - Give "theEnd2" achievement if the player doesn't already have it
            private void giveTheEnd2() {
                if (!this.a(AchievementList.D)) {
                    this.b(AchievementList.D);
                }
            }
            // Paper end
        """);
        source.replace("after EntityPlayer/c(int)/i", "after EntityPlayer/c(int)/access worldChangeInvuln", """
                // this.worldChangeInvuln = true; // CraftBukkit - Moved down and into PlayerList#changeDimension
        """);
        source.insert("before EntityPlayer/c(int)/call kill", """
                    this.worldChangeInvuln = true; // CraftBukkit - Moved down from above
        """);
        source.replace("before EntityPlayer/c(int)/if [3/4]", "head EntityPlayer/c(int)/block [4/8]", """
                        // Paper start - Allow configurable end portal credits
                        if (world.paperConfig.disableEndCredits || this.a(AchievementList.D)) {
                            this.giveTheEnd2();
                            // Paper end
        """);
        source.replace("EntityPlayer/c(int)/call getPlayerList", """
                    // CraftBukkit start
                    TeleportCause cause = (this.dimension == 1 || i == 1) ? TeleportCause.END_PORTAL : TeleportCause.NETHER_PORTAL;
                    this.server.getPlayerList().changeDimension(this, i, cause); // PAIL: check all this
                    // CraftBukkit end
        """);
        source.insert("head EntityPlayer/a(boolean, boolean, boolean)", """
                if (!this.sleeping) return; // CraftBukkit - Can't leave bed if not in one!
        """);
        source.insert("after EntityPlayer/stopRiding()/if", """
                // Paper start - "Fixes" an issue in which the vehicle player would not be notified that the passenger dismounted
                if (entity instanceof EntityPlayer) {
                    WorldServer worldServer = (WorldServer) entity.getWorld();
                    worldServer.tracker.untrackEntity(this);
                    worldServer.tracker.track(this);
                }
                // Paper end
        """);
        source.replace("before EntityPlayer/nextContainerCounter()", "head EntityPlayer/nextContainerCounter()", """
            public int nextContainerCounter() { // CraftBukkit - void -> int
        """);
        source.insert("tail EntityPlayer/nextContainerCounter()", """
                return containerCounter; // CraftBukkit
        """);
        source.replace("head EntityPlayer/openTileEntity(ITileEntityContainer)", "after EntityPlayer/openTileEntity(ITileEntityContainer)/call addSlotListener", """
                // CraftBukkit start - Inventory open hook
                Container container = CraftEventFactory.callInventoryOpenEvent(this, itileentitycontainer.createContainer(this.inventory, this));
                if (container == null) {
                    return;
        """);
        source.insert("tail EntityPlayer/openTileEntity(ITileEntityContainer)", """

                this.nextContainerCounter();
                this.activeContainer = container;
                this.playerConnection.sendPacket(new PacketPlayOutOpenWindow(this.containerCounter, itileentitycontainer.getContainerName(), itileentitycontainer.getScoreboardDisplayName()));
                // CraftBukkit end
                this.activeContainer.windowId = this.containerCounter;
                this.activeContainer.addSlotListener(this);
        """);
        source.insert("head EntityPlayer/openContainer(IInventory)", """
                // CraftBukkit start - Inventory open hook
                // Copied from below
                boolean cancelled = false;
                if (iinventory instanceof ITileInventory) {
                    ITileInventory itileinventory = (ITileInventory) iinventory;
                    cancelled = itileinventory.x_() && !this.a(itileinventory.y_()) && !this.isSpectator(); // PAIL: rename
                }

                Container container;
                if (iinventory instanceof ITileEntityContainer) {
                    container = ((ITileEntityContainer) iinventory).createContainer(this.inventory, this);
                } else {
                    container = new ContainerChest(this.inventory, iinventory, this);
                }
                container = CraftEventFactory.callInventoryOpenEvent(this, container, cancelled);
                if (container == null && !cancelled) { // Let pre-cancelled events fall through
                    iinventory.closeContainer(this);
                    return;
                }
                // CraftBukkit end

        """);
        source.insert("before EntityPlayer/openContainer(IInventory)/return", """
                            iinventory.closeContainer(this); // CraftBukkit
        """);
        source.insert("after EntityPlayer/openContainer(IInventory)/call nextContainerCounter", """
                    // CraftBukkit start
        """);
        source.insert("before EntityPlayer/openContainer(IInventory)/call getContainerName", """
                        this.activeContainer = container;
        """);
        source.replace("after EntityPlayer/openContainer(IInventory)/call getContainerName", "after EntityPlayer/openContainer(IInventory)/call createContainer", "");
        source.insert("head EntityPlayer/openContainer(IInventory)/block [8/8]", """
                        this.activeContainer = container;
        """);
        source.replace("EntityPlayer/openContainer(IInventory)/new ContainerChest", "");
        source.insert("after EntityPlayer/openContainer(IInventory)/if [5/5]", """
                    // CraftBukkit end
        """);
        source.insert("head EntityPlayer/openTrade(IMerchant)", """
                // CraftBukkit start - Inventory open hook
                Container container = CraftEventFactory.callInventoryOpenEvent(this, new ContainerMerchant(this.inventory, imerchant, this.world));
                if (container == null) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("EntityPlayer/openTrade(IMerchant)/new ContainerMerchant", """
                this.activeContainer = container; // CraftBukkit
        """);
        source.replace("before EntityPlayer/openHorseInventory(EntityHorse, IInventory)", "head EntityPlayer/openHorseInventory(EntityHorse, IInventory)", """
            public void a(EntityHorse entityhorse, IInventory iinventory) {
                // CraftBukkit start - Inventory open hook
                Container container = CraftEventFactory.callInventoryOpenEvent(this, new ContainerHorse(this.inventory, iinventory, entityhorse, this));
                if (container == null) {
                    iinventory.closeContainer(this);
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("after EntityPlayer/openHorseInventory(EntityHorse, IInventory)/call getId", "after EntityPlayer/openHorseInventory(EntityHorse, IInventory)/new ContainerHorse", """
                this.activeContainer = container;
        """);
        source.insert("tail EntityPlayer/a(Container, List<ItemStack>)", """
                // CraftBukkit start - Send a Set Slot to update the crafting result slot
                if (java.util.EnumSet.of(InventoryType.CRAFTING,InventoryType.WORKBENCH).contains(container.getBukkitView().getType())) {
                    this.playerConnection.sendPacket(new PacketPlayOutSetSlot(container.windowId, 0, container.getSlot(0).getItem()));
                }
                // CraftBukkit end
        """);
        source.insert("head EntityPlayer/closeInventory()", """
                CraftEventFactory.handleInventoryCloseEvent(this); // CraftBukkit
        """);
        source.insert("tail EntityPlayer/triggerHealthUpdate()", """
                this.lastSentExp = -1; // CraftBukkit - Added to reset
        """);
        source.insert("after EntityPlayer/triggerHealthUpdate()", """

            // CraftBukkit start - Support multi-line messages
            public void sendMessage(IChatBaseComponent[] ichatbasecomponent) {
                for (IChatBaseComponent component : ichatbasecomponent) {
                    this.sendMessage(component);
                }
            }
            // CraftBukkit end
        """);
        source.insert("head EntityPlayer/a(EnumGamemode)", """
                getBukkitEntity().setGameMode(org.bukkit.GameMode.getByValue(enumgamemode.getId()));
                /* CraftBukkit start - defer to our setGameMode
        """);
        source.insert("tail EntityPlayer/a(EnumGamemode)", """
                // CraftBukkit end */
        """);
        source.insert("head EntityPlayer/a(int, String)", """
                /* CraftBukkit start
        """);
        source.insert("tail EntityPlayer/a(int, String)", """
                */
                if ("@".equals(s)) {
                    return getBukkitEntity().hasPermission("minecraft.command.selector");
                }
                if ("".equals(s)) {
                    return getBukkitEntity().isOp();
                }
                return getBukkitEntity().hasPermission("minecraft.command." + s);
                // CraftBukkit end
        """);
        source.insert("head EntityPlayer/a(PacketPlayInSettings)", """
                // CraftBukkit start
                if (getMainHand() != packetplayinsettings.getMainHand()) {
                    PlayerChangedMainHandEvent event = new PlayerChangedMainHandEvent(getBukkitEntity(), getMainHand() == EnumMainHand.LEFT ? MainHand.LEFT : MainHand.RIGHT);
                    this.server.server.getPluginManager().callEvent(event);
                }
                // CraftBukkit end

                // Paper start - add PlayerLocaleChangeEvent
                // Since the field is initialized to null, this event should always fire the first time the packet is received
                String oldLocale = this.locale;
        """);
        source.insert("after EntityPlayer/a(PacketPlayInSettings)/call a", """
                if (!this.locale.equals(oldLocale)) {
                    new com.destroystokyo.paper.event.player.PlayerLocaleChangeEvent(this.getBukkitEntity(), oldLocale, this.locale).callEvent();
                }
                // Paper end
        """);
        source.replace("head EntityPlayer/getPlayerListName()/block", "tail EntityPlayer/getPlayerListName()", """
                return listName; // CraftBukkit
        """);
        source.insert("head EntityPlayer/M()", """
                if (!CraftEventFactory.callToggleGlideEvent(this, true).isCancelled()) // CraftBukkit
        """);
        source.replace("head EntityPlayer/N()", "tail EntityPlayer/N()", """
                // CraftBukkit start
                if (!CraftEventFactory.callToggleGlideEvent(this, false).isCancelled()) {
                    this.setFlag(7, true);
                    this.setFlag(7, false);
                }
                // CraftBukkit end
        """);
        source.insert("tail EntityPlayer", """

            // CraftBukkit start - Add per-player time and weather.
            public long timeOffset = 0;
            public boolean relativeTime = true;

            public long getPlayerTime() {
                if (this.relativeTime) {
                    // Adds timeOffset to the current server time.
                    return this.world.getDayTime() + this.timeOffset;
                } else {
                    // Adds timeOffset to the beginning of this day.
                    return this.world.getDayTime() - (this.world.getDayTime() % 24000) + this.timeOffset;
                }
            }

            public WeatherType weather = null;

            public WeatherType getPlayerWeather() {
                return this.weather;
            }

            public void setPlayerWeather(WeatherType type, boolean plugin) {
                if (!plugin && this.weather != null) {
                    return;
                }

                if (plugin) {
                    this.weather = type;
                }

                if (type == WeatherType.DOWNFALL) {
                    this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(2, 0));
                } else {
                    this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(1, 0));
                }
            }

            private float pluginRainPosition;
            private float pluginRainPositionPrevious;

            public void updateWeather(float oldRain, float newRain, float oldThunder, float newThunder) {
                if (this.weather == null) {
                    // Vanilla
                    if (oldRain != newRain) {
                        this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(7, newRain));
                    }
                } else {
                    // Plugin
                    if (pluginRainPositionPrevious != pluginRainPosition) {
                        this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(7, pluginRainPosition));
                    }
                }

                if (oldThunder != newThunder) {
                    if (weather == WeatherType.DOWNFALL || weather == null) {
                        this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(8, newThunder));
                    } else {
                        this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(8, 0));
                    }
                }
            }

            public void tickWeather() {
                if (this.weather == null) return;

                pluginRainPositionPrevious = pluginRainPosition;
                if (weather == WeatherType.DOWNFALL) {
                    pluginRainPosition += 0.01;
                } else {
                    pluginRainPosition -= 0.01;
                }

                pluginRainPosition = MathHelper.a(pluginRainPosition, 0.0F, 1.0F);
            }

            public void resetPlayerWeather() {
                this.weather = null;
                this.setPlayerWeather(this.world.getWorldData().hasStorm() ? WeatherType.DOWNFALL : WeatherType.CLEAR, false);
            }

            @Override
            public String toString() {
                return super.toString() + "(" + this.getName() + " at " + this.locX + "," + this.locY + "," + this.locZ + ")";
            }

            // SPIGOT-1903, MC-98153
            public void forceSetPositionRotation(double x, double y, double z, float yaw, float pitch) {
                this.setPositionRotation(x, y, z, yaw, pitch);
                this.playerConnection.d();
            }

            public void reset() {
                float exp = 0;
                boolean keepInventory = this.world.getGameRules().getBoolean("keepInventory");

                if (this.keepLevel || keepInventory) {
                    exp = this.exp;
                    this.newTotalExp = this.expTotal;
                    this.newLevel = this.expLevel;
                }

                this.setHealth(this.getMaxHealth());
                this.fireTicks = 0;
                this.fallDistance = 0;
                this.foodData = new FoodMetaData(this);
                this.expLevel = this.newLevel;
                this.expTotal = this.newTotalExp;
                this.exp = 0;
                this.deathTicks = 0;
                this.removeAllEffects();
                this.updateEffects = true;
                this.activeContainer = this.defaultContainer;
                this.killer = null;
                this.lastDamager = null;
                this.combatTracker = new CombatTracker(this);
                this.lastSentExp = -1;
                if (this.keepLevel || keepInventory) {
                    this.exp = exp;
                } else {
                    this.giveExp(this.newExp);
                }
                this.keepLevel = false;
            }

            @Override
            public CraftPlayer getBukkitEntity() {
                return (CraftPlayer) super.getBukkitEntity();
            }
            // CraftBukkit end
        """);
    }
}
