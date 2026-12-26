package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPlayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use io", """
        import java.util.ArrayDeque; // Paper
        """);
        source.insert("before access Iterator", """
        import java.util.Deque; // Paper
        """);
        source.insert("before EntityPlayer", """
        // CraftBukkit start
        import com.google.common.base.Preconditions;
        import org.bukkit.Bukkit;
        import org.bukkit.GameMode;
        import org.bukkit.WeatherType;
        import org.bukkit.craftbukkit.CraftWorld;
        import org.bukkit.craftbukkit.entity.CraftPlayer;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.inventory.InventoryType;
        import org.bukkit.event.player.PlayerChangedMainHandEvent;
        import org.bukkit.event.player.PlayerGameModeChangeEvent;
        import org.bukkit.event.player.PlayerLocaleChangeEvent;
        import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
        import org.bukkit.inventory.MainHand;
        // CraftBukkit end

        """);
        source.replace("after EntityPlayer/bV", "after EntityPlayer/locale", """
            public String locale = null; // PAIL: private -> public // Paper - default to null
            public long lastSave = MinecraftServer.currentTick; // Paper
        """);
        source.replace("after EntityPlayer/e", "before EntityPlayer/bY", """
            public final Deque<Integer> removeQueue = new ArrayDeque<>(); // Paper
        """);
        source.replace("EntityPlayer/cq", """
            private boolean cq; private void setHasSeenCredits(boolean has) { this.cq = has; } // Paper - OBFHELPER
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
            // Paper start - cancellable death event
            public boolean queueHealthUpdatePacket = false;
            public net.minecraft.server.PacketPlayOutUpdateHealth queuedHealthUpdatePacket;
            // Paper end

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
            public boolean sentListPacket = false;
            // CraftBukkit end
        """);
        source.insert("before EntityPlayer/<init>(MinecraftServer, WorldServer, GameProfile, PlayerInteractManager)/blockposition", """
                // CraftBukkit start
                BlockPosition blockposition = getSpawnPoint(minecraftserver, worldserver);

                this.server = minecraftserver;
                this.bZ = minecraftserver.getPlayerList().getStatisticManager(this);
                this.bY = minecraftserver.getPlayerList().h(this);
                this.P = 1.0F;
                this.setPositionRotation(blockposition, 0.0F, 0.0F);
                // CraftBukkit end

                while (!worldserver.getCubes(this, this.getBoundingBox()).isEmpty() && this.locY < 255.0D) {
                    this.setPosition(this.locX, this.locY + 1.0D, this.locZ);
                }

                // CraftBukkit start
                this.displayName = this.getName();
                this.canPickUpLoot = true;
                this.maxHealthCache = this.getMaxHealth();
                // CraftBukkit end
            }

            public final BlockPosition getSpawnPoint(MinecraftServer minecraftserver, WorldServer worldserver) {
        """);
        source.replace("before EntityPlayer/<init>(MinecraftServer, WorldServer, GameProfile, PlayerInteractManager)/access server", "tail EntityPlayer/<init>(MinecraftServer, WorldServer, GameProfile, PlayerInteractManager)", """
                return blockposition;
        """);
        source.insert("after EntityPlayer/<init>(MinecraftServer, WorldServer, GameProfile, PlayerInteractManager)", """
            // CraftBukkit end
        """);
        source.insert("after EntityPlayer/a(NBTTagCompound)/use super", """
                if (this.locY > 300) this.locY = 257; // Paper - bring down to a saner Y level if out of world
        """);
        source.insert("after EntityPlayer/a(NBTTagCompound)/if [4/4]", """
                this.getBukkitEntity().readExtraData(nbttagcompound); // CraftBukkit
        """);
        source.insert("tail EntityPlayer/b(NBTTagCompound)", """
                this.getBukkitEntity().setExtraData(nbttagcompound); // CraftBukkit
        """);
        source.insert("after EntityPlayer/b(NBTTagCompound)", """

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
            }
            // CraftBukkit end
        """);
        source.insert("head EntityPlayer/B_()", """
                // CraftBukkit start
                if (this.joining) {
                    this.joining = false;
                }
                // CraftBukkit end
        """);
        source.replace("before EntityPlayer/B_()/call b [1/2]", "before EntityPlayer/B_()/call canUse", """
                // Paper start - Configurable container update tick rate
                if (--containerUpdateDelay <= 0) {
                    this.activeContainer.b();
                    containerUpdateDelay = world.paperConfig.containerUpdateTickRate;
                }
                // Paper end
        """);
        source.replace("after EntityPlayer/B_()/call canUse", "after EntityPlayer/B_()/call closeInventory", """
                    this.closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.CANT_USE); // Paper
        """);
        source.replace("EntityPlayer/B_()/less_than", """
                    // Paper start
                    /* while (iterator.hasNext() && j < i) {
        """);
        source.insert("after EntityPlayer/B_()/call remove", """
                    } */

                    Integer integer;
                    while (j < i && (integer = this.removeQueue.poll()) != null) {
                        aint[j++] = integer.intValue();
        """);
        source.insert("after EntityPlayer/B_()/block [5/10]", """
                    // Paper end
        """);
        source.replace("after EntityPlayer/playerTick()/conditional_or", "after EntityPlayer/playerTick()/new PacketPlayOutUpdateHealth", """
                        this.playerConnection.sendPacket(new PacketPlayOutUpdateHealth(this.getBukkitEntity().getScaledHealth(), this.foodData.getFoodLevel(), this.foodData.getSaturationLevel())); // CraftBukkit
        """);
        source.insert("after EntityPlayer/playerTick()/if [6/11]", """

                    // CraftBukkit start - Force max health updates
                    if (this.maxHealthCache != this.getMaxHealth()) {
                        this.getBukkitEntity().updateScaledHealth();
                    }
                    // CraftBukkit end
        """);
        source.insert("before EntityPlayer/playerTick()/catch", """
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
        source.insert("before EntityPlayer/die(DamageSource)/call sendPacket", """
                //this.playerConnection.sendPacket(new PacketPlayOutCombatEvent(this.getCombatTracker(), PacketPlayOutCombatEvent.EnumCombatEventType.ENTITY_DIED, flag)); // Paper - moved down for cancellable death event
                // CraftBukkit start - fire PlayerDeathEvent
                if (this.dead) {
                    this.playerConnection.sendPacket(new PacketPlayOutCombatEvent(this.getCombatTracker(), PacketPlayOutCombatEvent.EnumCombatEventType.ENTITY_DIED, flag)); // Paper - moved down for cancellable death event
                    return;
                }
                java.util.List<org.bukkit.inventory.ItemStack> loot = new java.util.ArrayList<org.bukkit.inventory.ItemStack>(this.inventory.getSize());
                boolean keepInventory = this.world.getGameRules().getBoolean("keepInventory") || this.isSpectator();

                if (!keepInventory) {
                    for (ItemStack item : this.inventory.getContents()) {
                        if (!item.isEmpty() && !EnchantmentManager.shouldNotDrop(item)) {
                            loot.add(CraftItemStack.asCraftMirror(item));
                        }
                    }
                }

                IChatBaseComponent chatmessage = this.getCombatTracker().getDeathMessage();

                String deathmessage = chatmessage.toPlainText();
                org.bukkit.event.entity.PlayerDeathEvent event = CraftEventFactory.callPlayerDeathEvent(this, loot, deathmessage, keepInventory);
                // Paper start - cancellable death event
                if (event.isCancelled()) {
                    // make compatible with plugins that might have already set the health in an event listener
                    if (this.getHealth() <= 0) {
                        this.setHealth((float) event.getReviveHealth());
                    }
                    return;
                }
        """);
        source.replace("after EntityPlayer/die(DamageSource)/call sendPacket", "after EntityPlayer/die(DamageSource)/call aY", """
                // Paper end
        """);
        source.replace("before EntityPlayer/die(DamageSource)/access ALWAYS", "tail EntityPlayer/die(DamageSource)/block [5/10]", """
                String deathMessage = event.getDeathMessage();

                if (deathMessage != null && deathMessage.length() > 0 && flag) { // TODO: allow plugins to override?
                    if (deathMessage.equals(deathmessage)) {
                        ScoreboardTeamBase scoreboardteambase = this.aY();

                        if (scoreboardteambase != null && scoreboardteambase.getDeathMessageVisibility() != ScoreboardTeamBase.EnumNameTagVisibility.ALWAYS) {
                            if (scoreboardteambase.getDeathMessageVisibility() == ScoreboardTeamBase.EnumNameTagVisibility.HIDE_FOR_OTHER_TEAMS) {
                                this.server.getPlayerList().a((EntityHuman) this, chatmessage);
                            } else if (scoreboardteambase.getDeathMessageVisibility() == ScoreboardTeamBase.EnumNameTagVisibility.HIDE_FOR_OWN_TEAM) {
                                this.server.getPlayerList().b((EntityHuman) this, chatmessage);
                            }
                        } else {
                            this.server.getPlayerList().sendMessage(chatmessage);
        """);
        source.replace("EntityPlayer/die(DamageSource)/call sendMessage", """
                        this.server.getPlayerList().sendMessage(org.bukkit.craftbukkit.util.CraftChatMessage.fromString(deathMessage));
        """);
        source.replace("before EntityPlayer/die(DamageSource)/call isSpectator", "after EntityPlayer/die(DamageSource)/call o", """
                // we clean the player's inventory after the EntityDeathEvent is called so plugins can get the exact state of the inventory.
                if (!event.getKeepInventory()) {
                    this.inventory.clear();
        """);
        source.replace("before EntityPlayer/die(DamageSource)/collection", "before EntityPlayer/die(DamageSource)/iterator", """
                this.closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.DEATH); // Paper
                this.setSpectatorTarget(this); // Remove spectated target
                // CraftBukkit end

                // CraftBukkit - Get our scores instead
                Collection collection = this.world.getServer().getScoreboardManager().getScoreboardScores(IScoreboardCriteria.d, this.getName(), new java.util.ArrayList<ScoreboardScore>());
        """);
        source.replace("before EntityPlayer/die(DamageSource)/call next", "after EntityPlayer/die(DamageSource)/call getName", """
                    ScoreboardScore scoreboardscore = (ScoreboardScore) iterator.next(); // CraftBukkit - Use our scores instead
        """);
        source.replace("EntityPlayer/a(Entity, int, DamageSource)/collection", """
                    // CraftBukkit - Get our scores instead
                    Collection<ScoreboardScore> collection = this.world.getServer().getScoreboardManager().getScoreboardScores(IScoreboardCriteria.f, this.getName(), new java.util.ArrayList<ScoreboardScore>());
        """);
        source.replace("after EntityPlayer/a(Entity, int, DamageSource)/access D", "after EntityPlayer/a(Entity, int, DamageSource)/access e", """
                        // CraftBukkit - Get our scores instead
                        this.world.getServer().getScoreboardManager().getScoreboardScores(IScoreboardCriteria.e, this.getName(), collection);
                        // collection.addAll(this.getScoreboard().getObjectivesForCriteria(IScoreboardCriteria.e));
                        // CraftBukkit end
        """);
        source.replace("after EntityPlayer/a(Entity, int, DamageSource)/call E", "after EntityPlayer/a(Entity, int, DamageSource)/iterator", """
                    Iterator<ScoreboardScore> iterator = collection.iterator(); // CraftBukkit
        """);
        source.replace("EntityPlayer/a(Entity, int, DamageSource)/type_cast", """
                        // CraftBukkit start
                        // ScoreboardObjective scoreboardobjective = (ScoreboardObjective) iterator.next();
        """);
        source.replace("EntityPlayer/a(Entity, int, DamageSource)/call getName", """
                        // this.getScoreboard().getPlayerScoreForObjective(this.getName(), scoreboardobjective).incrementScore();
                        iterator.next().incrementScore();
                        // CraftBukkit end
        """);
        source.replace("before EntityPlayer/E(Entity)", "head EntityPlayer/E(Entity)", """
            private Collection<ScoreboardScore> E(Entity entity) { // CraftBukkit
        """);
        source.replace("head EntityPlayer/E(Entity)/block [6/6]", "tail EntityPlayer/E(Entity)/block [6/6]", """
                        // CraftBukkit - Get our scores instead
                        return this.world.getServer().getScoreboardManager().getScoreboardScores(IScoreboardCriteria.m[j], this.getName(), new java.util.ArrayList<ScoreboardScore>());
                        // return this.getScoreboard().getObjectivesForCriteria(IScoreboardCriteria.m[j]);
                        // CraftBukkit end
        """);
        source.replace("after EntityPlayer/damageEntity(DamageSource, float)/if [3/6]", "after EntityPlayer/damageEntity(DamageSource, float)/call damageEntity", """
                        // Paper start - cancellable death events
                        //return super.damageEntity(damagesource, f);
                        this.queueHealthUpdatePacket = true;
                        boolean damaged = super.damageEntity(damagesource, f);
                        this.queueHealthUpdatePacket = false;
                        if (this.queuedHealthUpdatePacket != null) {
                            this.playerConnection.sendPacket(this.queuedHealthUpdatePacket);
                            this.queuedHealthUpdatePacket = null;
                        }
                        return damaged;
                        // Paper end
        """);
        source.replace("head EntityPlayer/canPvP()", "tail EntityPlayer/canPvP()", """
                // CraftBukkit - this.server.getPvP() -> this.world.pvpMode
                return this.world.pvpMode;
        """);
        source.replace("after EntityPlayer/b(int)/i", "after EntityPlayer/b(int)/access worldChangeInvuln", """
                if (this.isSleeping()) return this; // CraftBukkit - SPIGOT-3154
                // this.worldChangeInvuln = true; // CraftBukkit - Moved down and into PlayerList#changeDimension
        """);
        source.insert("before EntityPlayer/b(int)/call kill", """
                    this.worldChangeInvuln = true; // CraftBukkit - Moved down from above
        """);
        source.insert("before EntityPlayer/b(int)/conditional_expression", """
                        if (world.paperConfig.disableEndCredits) this.setHasSeenCredits(true); // Paper - Toggle to always disable end credits
        """);
        source.replace("EntityPlayer/b(int)/call a", """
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
        source.replace("head EntityPlayer/openTileEntity(ITileEntityContainer)", "after EntityPlayer/openTileEntity(ITileEntityContainer)/call b", """
                // CraftBukkit start - Inventory open hook
                if (false && itileentitycontainer instanceof ILootable && ((ILootable) itileentitycontainer).b() != null && this.isSpectator()) {
        """);
        source.insert("before EntityPlayer/openTileEntity(ITileEntityContainer)/call nextContainerCounter", """
                    boolean cancelled = itileentitycontainer instanceof ILootable && ((ILootable) itileentitycontainer).b() != null && this.isSpectator();
                    Container container = CraftEventFactory.callInventoryOpenEvent(this, itileentitycontainer.createContainer(this.inventory, this), cancelled);
                    if (container == null) {
                        return;
                    }
        """);
        source.insert("before EntityPlayer/openTileEntity(ITileEntityContainer)/call sendPacket", """
                    this.activeContainer = container;
        """);
        source.replace("after EntityPlayer/openTileEntity(ITileEntityContainer)/call sendPacket", "after EntityPlayer/openTileEntity(ITileEntityContainer)/call createContainer", """
                    // CraftBukkit end
        """);
        source.insert("head EntityPlayer/openContainer(IInventory)", """
                // CraftBukkit start - Inventory open hook
                // Copied from below
                boolean cancelled = false;
                if (iinventory instanceof ITileInventory) {
                    ITileInventory itileinventory = (ITileInventory) iinventory;
                    cancelled = itileinventory.isLocked() && !this.a(itileinventory.getLock()) && !this.isSpectator();
                }

                Container container;
                if (iinventory instanceof ITileEntityContainer) {
                    if (iinventory instanceof TileEntity) {
                        Preconditions.checkArgument(((TileEntity) iinventory).getWorld() != null, "Container must have world to be opened");
                    }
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
        source.replace("EntityPlayer/openContainer(IInventory)/call closeInventory", """
                        this.closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.OPEN_NEW); // Paper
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
        source.insert("head EntityPlayer/openHorseInventory(EntityHorseAbstract, IInventory)", """
                // CraftBukkit start - Inventory open hook
                Container container = CraftEventFactory.callInventoryOpenEvent(this, new ContainerHorse(this.inventory, iinventory, entityhorseabstract, this));
                if (container == null) {
                    iinventory.closeContainer(this);
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("after EntityPlayer/openHorseInventory(EntityHorseAbstract, IInventory)/not_equal_to", "after EntityPlayer/openHorseInventory(EntityHorseAbstract, IInventory)/call closeInventory", """
                    this.closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.OPEN_NEW); // Paper
        """);
        source.replace("after EntityPlayer/openHorseInventory(EntityHorseAbstract, IInventory)/call getId", "after EntityPlayer/openHorseInventory(EntityHorseAbstract, IInventory)/new ContainerHorse", """
                this.activeContainer = container; // CraftBukkit
        """);
        source.insert("tail EntityPlayer/a(Container, NonNullList<ItemStack>)", """
                // CraftBukkit start - Send a Set Slot to update the crafting result slot
                if (java.util.EnumSet.of(InventoryType.CRAFTING,InventoryType.WORKBENCH).contains(container.getBukkitView().getType())) {
                    this.playerConnection.sendPacket(new PacketPlayOutSetSlot(container.windowId, 0, container.getSlot(0).getItem()));
                }
                // CraftBukkit end
        """);
        source.insert("head EntityPlayer/closeInventory()", """
                // Paper start
                closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNKNOWN);
            }
            public void closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason reason) {
                CraftEventFactory.handleInventoryCloseEvent(this, reason); // CraftBukkit
                // Paper end
        """);
        source.insert("before EntityPlayer/a(MinecraftKey[])/call add", """
                    // CraftBukkit start
                    if (CraftingManager.a(minecraftkey) == null) {
                        Bukkit.getLogger().warning("Ignoring grant of non existent recipe " + minecraftkey);
                        continue;
                    }
                    // CraftBukit end
        """);
        source.replace("before EntityPlayer/a(MinecraftKey[])/type_cast", "tail EntityPlayer/a(MinecraftKey[])", """
                this.a((List<IRecipe>) arraylist); // CraftBukkit - decompile error
        """);
        source.insert("before EntityPlayer/s()/if", """

                // Paper start - "Fixes" an issue where the vehicle doesn't track the passenger disconnection dismount.
                if (this.isPassenger() && this.getVehicleDirect() instanceof EntityPlayer) {
                    this.stopRiding();
                }
                // Paper end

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
        source.replace("before EntityPlayer/copyFrom(EntityPlayer, boolean)/type_cast", "after EntityPlayer/copyFrom(EntityPlayer, boolean)/call addAll", """
                // this.cr.a((RecipeBook) entityplayer.cr); // CraftBukkit
                // Paper start - Optimize remove queue
                //this.removeQueue.addAll(entityplayer.removeQueue);
                if (this.removeQueue != entityplayer.removeQueue) {
                    this.removeQueue.addAll(entityplayer.removeQueue);
                }
        """);
        source.insert("head EntityPlayer/a(EnumGamemode)", """
                // CraftBukkit start
                if (enumgamemode == this.playerInteractManager.getGameMode()) {
                    return;
                }

                PlayerGameModeChangeEvent event = new PlayerGameModeChangeEvent(getBukkitEntity(), GameMode.getByValue(enumgamemode.getId()));
                world.getServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return;
                }
                // CraftBukkit end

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

                // Paper start - add PlayerLocaleChangeEvent
                // Since the field is initialized to null, this event should always fire the first time the packet is received
                String oldLocale = this.locale;
        """);
        source.insert("after EntityPlayer/a(PacketPlayInSettings)/call a", """
                if (!this.locale.equals(oldLocale)) {
                    new com.destroystokyo.paper.event.player.PlayerLocaleChangeEvent(this.getBukkitEntity(), oldLocale, this.locale).callEvent();
                }

                // Compat with Bukkit
                oldLocale = oldLocale != null ? oldLocale : "en_us";
                // Paper end

                if (!oldLocale.equals(packetplayinsettings.a())) {
                    PlayerLocaleChangeEvent event = new PlayerLocaleChangeEvent(getBukkitEntity(), packetplayinsettings.a());
                    this.server.server.getPluginManager().callEvent(event);
                }
                // CraftBukkit end
        """);
        source.replace("after EntityPlayer/setSpectatorTarget(Entity)/call sendPacket", "after EntityPlayer/setSpectatorTarget(Entity)/call enderTeleportTo", """
                    this.playerConnection.a(this.co.locX, this.co.locY, this.co.locZ, this.yaw, this.pitch, TeleportCause.SPECTATE); // CraftBukkit
        """);
        source.replace("head EntityPlayer/getPlayerListName()/block", "tail EntityPlayer/getPlayerListName()", """
                return listName; // CraftBukkit
        """);
        source.insert("head EntityPlayer/N()", """
                if (!CraftEventFactory.callToggleGlideEvent(this, true).isCancelled()) // CraftBukkit
        """);
        source.insert("head EntityPlayer/O()", """
                // CraftBukkit start
                if (!CraftEventFactory.callToggleGlideEvent(this, false).isCancelled()) {
        """);
        source.insert("tail EntityPlayer/O()", """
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
                this.playerConnection.syncPosition();
            }

            @Override
            protected boolean isFrozen() {
                return super.isFrozen() || (this.playerConnection != null && this.playerConnection.isDisconnected()); // Paper
            }

            @Override
            public Scoreboard getScoreboard() {
                return getBukkitEntity().getScoreboard().getHandle();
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
                this.setArrowCount(0);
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
