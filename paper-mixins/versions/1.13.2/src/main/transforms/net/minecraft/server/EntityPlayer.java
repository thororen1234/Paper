package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPlayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Future", """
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
        import org.bukkit.Location;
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
        source.replace("after EntityPlayer/cc", "after EntityPlayer/locale", """
            public String locale = null; // CraftBukkit - lowercase // Paper - default to null
            public long lastSave = MinecraftServer.currentTick; // Paper
        """);
        source.replace("after EntityPlayer/e", "before EntityPlayer/cf", """
            public final Deque<Integer> removeQueue = new ArrayDeque<>(); // Paper
        """);
        source.replace("after EntityPlayer/cu", "after EntityPlayer/spectatedEntity", """
            private Entity spectatedEntity; private void setSpectatorTargetField(Entity e) { this.spectatedEntity = e; } // Paper - OBFHELPER
        """);
        source.replace("EntityPlayer/cx", """
            private boolean cx; private void setHasSeenCredits(boolean has) { this.cx = has; } // Paper - OBFHELPER
        """);
        source.insert("after EntityPlayer/viewingCredits", """
            private int containerUpdateDelay; // Paper
            public long loginTime; // Paper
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
            public Integer clientViewDistance;
            // CraftBukkit end
        """);
        source.insert("tail EntityPlayer/<init>(MinecraftServer, WorldServer, GameProfile, PlayerInteractManager)", """

                // CraftBukkit start
                this.displayName = this.getName();
                this.canPickUpLoot = true;
                this.maxHealthCache = this.getMaxHealth();
        """);
        source.insert("after EntityPlayer/<init>(MinecraftServer, WorldServer, GameProfile, PlayerInteractManager)", """

            // Yes, this doesn't match Vanilla, but it's the best we can do for now.
            // If this is an issue, PRs are welcome
            public final BlockPosition getSpawnPoint(WorldServer worldserver) {
                BlockPosition blockposition = worldserver.getSpawn();

                if (worldserver.worldProvider.g() && worldserver.getWorldData().getGameType() != EnumGamemode.ADVENTURE) {
                    int i = Math.max(0, this.server.a(worldserver));
                    int j = MathHelper.floor(worldserver.getWorldBorder().b((double) blockposition.getX(), (double) blockposition.getZ()));

                    if (j < i) {
                        i = j;
                    }

                    if (j <= 1) {
                        i = 1;
                    }

                    int k = (i * 2 + 1) * (i * 2 + 1);
                    int l = this.r(k);
                    int i1 = (new Random()).nextInt(k);

                    for (int j1 = 0; j1 < k; ++j1) {
                        int k1 = (i1 + l * j1) % k;
                        int l1 = k1 % (i * 2 + 1);
                        int i2 = k1 / (i * 2 + 1);
                        BlockPosition blockposition1 = worldserver.o().a(blockposition.getX() + l1 - i, blockposition.getZ() + i2 - i, false);

                        if (blockposition1 != null) {
                            return blockposition1;
                        }
                    }
                }

                return blockposition;
            }
            // CraftBukkit end
        """);
        source.insert("after EntityPlayer/a(NBTTagCompound)/use super", """
                if (this.locY > 300) this.locY = 257; // Paper - bring down to a saner Y level if out of world
        """);
        source.insert("after EntityPlayer/a(NBTTagCompound)/if [4/4]", """
                this.getBukkitEntity().readExtraData(nbttagcompound); // CraftBukkit
        """);
        source.replace("EntityPlayer/b(NBTTagCompound)/call bR", """
                // CraftBukkit start - handle non-persistent vehicles
                boolean persistVehicle = true;
                if (entity1 != null) {
                    Entity vehicle;
                    for (vehicle = entity1; vehicle != null; vehicle = vehicle.getVehicle()) {
                        if (!vehicle.persist) {
                            persistVehicle = false;
                            break;
                        }
                    }
                }

                if (persistVehicle && entity1 != null && entity != this && entity.bR()) {
                    // CraftBukkit end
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
        source.insert("head EntityPlayer/tick()", """
                // CraftBukkit start
                if (this.joining) {
                    this.joining = false;
                }
                // CraftBukkit end
        """);
        source.replace("before EntityPlayer/tick()/call b [1/2]", "before EntityPlayer/tick()/call canUse", """
                // Paper start - Configurable container update tick rate
                if (--containerUpdateDelay <= 0) {
                    this.activeContainer.b();
                    containerUpdateDelay = world.paperConfig.containerUpdateTickRate;
                }
                // Paper end
        """);
        source.replace("after EntityPlayer/tick()/call canUse", "after EntityPlayer/tick()/call closeInventory", """
                    this.closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.CANT_USE); // Paper
        """);
        source.replace("after EntityPlayer/tick()/aint", "before EntityPlayer/tick()/j", """
                    //Iterator<Integer> iterator = this.removeQueue.iterator(); // Paper
        """);
        source.replace("EntityPlayer/tick()/less_than", """
                    // Paper start
                    /* while (iterator.hasNext() && j < i) {
        """);
        source.insert("after EntityPlayer/tick()/call remove", """
                    } */

                    Integer integer;
                    while (j < i && (integer = this.removeQueue.poll()) != null) {
                        aint[j++] = integer.intValue();
        """);
        source.insert("after EntityPlayer/tick()/block [5/10]", """
                    // Paper end
        """);
        source.replace("after EntityPlayer/playerTick()/conditional_or", "after EntityPlayer/playerTick()/new PacketPlayOutUpdateHealth", """
                        this.playerConnection.sendPacket(new PacketPlayOutUpdateHealth(this.getBukkitEntity().getScaledHealth(), this.foodData.getFoodLevel(), this.foodData.getSaturationLevel())); // CraftBukkit
        """);
        source.insert("before EntityPlayer/playerTick()/if [9/11]", """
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
        source.replace("head EntityPlayer/a(IScoreboardCriteria, int)", "after EntityPlayer/a(IScoreboardCriteria, int)/call getName", """
                // CraftBukkit - Use our scores instead
                this.world.getServer().getScoreboardManager().getScoreboardScores(iscoreboardcriteria, this.getName(), (scoreboardscore) -> {
        """);
        source.insert("before EntityPlayer/die(DamageSource)", """
            // Paper start - process inventory
            private static void processKeep(org.bukkit.event.entity.PlayerDeathEvent event, NonNullList<ItemStack> inv) {
                List<org.bukkit.inventory.ItemStack> itemsToKeep = event.getItemsToKeep();
                if (inv == null) {
                    // remainder of items left in toKeep - plugin added stuff on death that wasn't in the initial loot?
                    if (!itemsToKeep.isEmpty()) {
                        for (org.bukkit.inventory.ItemStack itemStack : itemsToKeep) {
                            event.getEntity().getInventory().addItem(itemStack);
                        }
                    }

                    return;
                }

                for (int i = 0; i < inv.size(); ++i) {
                    ItemStack item = inv.get(i);
                    if (EnchantmentManager.shouldNotDrop(item) || itemsToKeep.isEmpty() || item.isEmpty()) {
                        inv.set(i, ItemStack.NULL_ITEM);
                        continue;
                    }

                    final org.bukkit.inventory.ItemStack bukkitStack = item.getBukkitStack();
                    boolean keep = false;
                    final Iterator<org.bukkit.inventory.ItemStack> iterator = itemsToKeep.iterator();
                    while (iterator.hasNext()) {
                        final org.bukkit.inventory.ItemStack itemStack = iterator.next();
                        if (bukkitStack.equals(itemStack)) {
                            iterator.remove();
                            keep = true;
                            break;
                        }
                    }

                    if (!keep) {
                        inv.set(i, ItemStack.NULL_ITEM);
                    }
                }
            }
            // Paper end

        """);
        source.insert("after EntityPlayer/die(DamageSource)/flag", """
                // CraftBukkit start - fire PlayerDeathEvent
                if (this.dead) {
                    return;
                }
                java.util.List<org.bukkit.inventory.ItemStack> loot = new java.util.ArrayList<org.bukkit.inventory.ItemStack>(this.inventory.getSize());
                boolean keepInventory = this.world.getGameRules().getBoolean("keepInventory") || this.isSpectator();
        """);
        source.replace("before EntityPlayer/die(DamageSource)/use flag", "after EntityPlayer/die(DamageSource)/ichatbasecomponent", """
                if (!keepInventory) {
                    for (ItemStack item : this.inventory.getContents()) {
                        if (!item.isEmpty() && !EnchantmentManager.shouldNotDrop(item)) {
                            loot.add(CraftItemStack.asCraftMirror(item));
                        }
                    }
                }

                IChatBaseComponent defaultMessage = this.getCombatTracker().getDeathMessage();

                String deathmessage = defaultMessage.getString();
                org.bukkit.event.entity.PlayerDeathEvent event = CraftEventFactory.callPlayerDeathEvent(this, loot, deathmessage, keepInventory);
                // Paper start - cancellable death event
                if (event.isCancelled()) {
                    // make compatible with plugins that might have already set the health in an event listener
                    if (this.getHealth() <= 0) {
                        this.setHealth((float) event.getReviveHealth());
                    }
                    return;
                }
                // Paper end

                // SPIGOT-943 - only call if they have an inventory open
                if (this.activeContainer != this.defaultContainer) {
                    this.closeInventory();
                }

                String deathMessage = event.getDeathMessage();

                if (deathMessage != null && deathMessage.length() > 0 && flag) { // TODO: allow plugins to override?
                    IChatBaseComponent ichatbasecomponent;
                    if (deathMessage.equals(deathmessage)) {
                        ichatbasecomponent = this.getCombatTracker().getDeathMessage();
                    } else {
                        ichatbasecomponent = org.bukkit.craftbukkit.util.CraftChatMessage.fromStringOrNull(deathMessage);
                    }
        """);
        source.replace("before EntityPlayer/die(DamageSource)/call isSpectator", "after EntityPlayer/die(DamageSource)/call dropContents", """
                // we clean the player's inventory after the EntityDeathEvent is called so plugins can get the exact state of the inventory.
                if (!event.getKeepInventory()) {
                    // Paper start - replace logic
                    for (NonNullList<ItemStack> inv : this.inventory.getComponents()) {
                        processKeep(event, inv);
                    }
                    processKeep(event, null);
                    // Paper end
        """);
        source.replace("before EntityPlayer/die(DamageSource)/call getName", "before EntityPlayer/die(DamageSource)/call cv", """
                this.closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.DEATH); // Paper
                this.setSpectatorTarget(this); // Remove spectated target
                // CraftBukkit end

                // CraftBukkit - Get our scores instead
                this.world.getServer().getScoreboardManager().getScoreboardScores(IScoreboardCriteria.DEATH_COUNT, this.getName(), ScoreboardScore::incrementScore);
        """);
        source.replace("before EntityPlayer/a(Entity, int, DamageSource)/access TOTAL_KILL_COUNT", "before EntityPlayer/a(Entity, int, DamageSource)/instance_of", """
                    // CraftBukkit - Get our scores instead
                    this.world.getServer().getScoreboardManager().getScoreboardScores(IScoreboardCriteria.TOTAL_KILL_COUNT, s, ScoreboardScore::incrementScore);
        """);
        source.replace("after EntityPlayer/a(Entity, int, DamageSource)/access PLAYER_KILLS", "after EntityPlayer/a(Entity, int, DamageSource)/access PLAYER_KILL_COUNT", """
                        // CraftBukkit - Get our scores instead
                        this.world.getServer().getScoreboardManager().getScoreboardScores(IScoreboardCriteria.PLAYER_KILL_COUNT, s, ScoreboardScore::incrementScore);
        """);
        source.replace("after EntityPlayer/a(String, String, IScoreboardCriteria[])/less_than", "after EntityPlayer/a(String, String, IScoreboardCriteria[])/array_access", """
                        // CraftBukkit - Get our scores instead
                        this.world.getServer().getScoreboardManager().getScoreboardScores(aiscoreboardcriteria[i], s, ScoreboardScore::incrementScore);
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
        source.replace("after EntityPlayer/a(DimensionManager)/modifiers", "after EntityPlayer/a(DimensionManager)/access worldChangeInvuln", """
                if (this.isSleeping()) return this; // CraftBukkit - SPIGOT-3154
                // this.worldChangeInvuln = true; // CraftBukkit - Moved down and into PlayerList#changeDimension
        """);
        source.insert("before EntityPlayer/a(DimensionManager)/call kill", """
                    this.worldChangeInvuln = true; // CraftBukkit - Moved down from above
        """);
        source.insert("before EntityPlayer/a(DimensionManager)/conditional_expression", """
                        if (world.paperConfig.disableEndCredits) this.setHasSeenCredits(true); // Paper - Toggle to always disable end credits
        """);
        source.replace("EntityPlayer/a(DimensionManager)/call a", """
                    // CraftBukkit start
                    TeleportCause cause = (this.dimension == DimensionManager.THE_END || dimensionmanager == DimensionManager.THE_END) ? TeleportCause.END_PORTAL : TeleportCause.NETHER_PORTAL;
                    this.server.getPlayerList().changeDimension(this, dimensionmanager, cause); // PAIL: check all this
                    // CraftBukkit end
        """);
        source.replace("head EntityPlayer/a(BlockPosition)", "after EntityPlayer/a(BlockPosition)/entityhuman_enumbedresult", """
                // CraftBukkit start - add force parameter
                return this.a(blockposition, false);
            }

            public EntityHuman.EnumBedResult a(BlockPosition blockposition, boolean force) {
                EntityHuman.EnumBedResult entityhuman_enumbedresult = super.a(blockposition, force);
                // CraftBukkit end
        """);
        source.insert("head EntityPlayer/a(boolean, boolean, boolean)", """
                if (!this.sleeping) return; // CraftBukkit - Can't leave bed if not in one!
        """);
        source.replace("before EntityPlayer/stopRiding()", "head EntityPlayer/stopRiding()", """
            // Paper start
            public void stopRiding() { stopRiding(false); }
            public void stopRiding(boolean suppressCancellation) {
            // paper end
        """);
        source.replace("before EntityPlayer/stopRiding()/call stopRiding", "before EntityPlayer/stopRiding()/entity1", """
                super.stopRiding(suppressCancellation); // Paper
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
        source.replace("head EntityPlayer/openTileEntity(ITileEntityContainer)", "before EntityPlayer/openTileEntity(ITileEntityContainer)/call a", """
                // CraftBukkit start - Inventory open hook
                if (false && itileentitycontainer instanceof ILootable && ((ILootable) itileentitycontainer).getLootTable() != null && this.isSpectator()) {
        """);
        source.insert("before EntityPlayer/openTileEntity(ITileEntityContainer)/call nextContainerCounter", """
                    boolean cancelled = itileentitycontainer instanceof ILootable && ((ILootable) itileentitycontainer).getLootTable()!= null && this.isSpectator();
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
        source.replace("before EntityPlayer/openTrade(IMerchant)/new ContainerMerchant", "before EntityPlayer/openTrade(IMerchant)/call d", """
                this.activeContainer = container; // CraftBukkit
                // CraftBukkit start - moved down (SPIGOT-4619)
                // this.activeContainer.windowId = this.containerCounter;
                // this.activeContainer.addSlotListener(this);
                // CraftBukkit end

        """);
        source.insert("after EntityPlayer/openTrade(IMerchant)/call getSize", """
                // CraftBukkit start
                this.activeContainer.windowId = this.containerCounter;
                this.activeContainer.addSlotListener(this);
                // CraftBukkit end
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
        source.replace("after EntityPlayer/a(Statistic<?>, int)/call b", "after EntityPlayer/a(Statistic<?>, int)/call getName", """
                this.world.getServer().getScoreboardManager().getScoreboardScores(statistic, this.getName(), (scoreboardscore) -> { // CraftBukkit - Get our scores instead
        """);
        source.replace("after EntityPlayer/a(Statistic<?>)/int_literal", "tail EntityPlayer/a(Statistic<?>)", """
                this.world.getServer().getScoreboardManager().getScoreboardScores(statistic, this.getName(), ScoreboardScore::c); // CraftBukkit - Get our scores instead
        """);
        source.insert("before EntityPlayer/n()/if", """

                // Paper start - Workaround an issue where the vehicle doesn't track the passenger disconnection dismount.
                if (this.isPassenger() && this.getVehicle() instanceof EntityPlayer) {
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
                // this.recipeBook.a((RecipeBook) entityplayer.recipeBook); // CraftBukkit
                // Paper start - Optimize remove queue - vanilla copies player objects, but CB doesn't. This method currently only
                // Applies to the same player, so we need to not duplicate our removal queue. The rest of this method does "resetting"
                // type logic so it does need to be called, maybe? This is silly.
                //this.removeQueue.addAll(entityplayer.removeQueue);
                if (this.removeQueue != entityplayer.removeQueue) {
                    this.removeQueue.addAll(entityplayer.removeQueue);
                }
                // Paper end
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
        source.insert("head EntityPlayer/a(PacketPlayInSettings)", """
                // CraftBukkit start
                if (getMainHand() != packetplayinsettings.getMainHand()) {
                    PlayerChangedMainHandEvent event = new PlayerChangedMainHandEvent(getBukkitEntity(), getMainHand() == EnumMainHand.LEFT ? MainHand.LEFT : MainHand.RIGHT);
                    this.server.server.getPluginManager().callEvent(event);
                }
                if (this.locale == null || !this.locale.equals(packetplayinsettings.b())) { // Paper - check for null
                    PlayerLocaleChangeEvent event = new PlayerLocaleChangeEvent(getBukkitEntity(), packetplayinsettings.b());
                    this.server.server.getPluginManager().callEvent(event);
                }
                this.clientViewDistance = packetplayinsettings.viewDistance;
                // CraftBukkit end
                // Paper start - add PlayerLocaleChangeEvent
                // Since the field is initialized to null, this event should always fire the first time the packet is received
                String oldLocale = this.locale;
        """);
        source.insert("after EntityPlayer/a(PacketPlayInSettings)/call b", """
                if (!this.locale.equals(oldLocale)) {
                    new com.destroystokyo.paper.event.player.PlayerLocaleChangeEvent(this.getBukkitEntity(), oldLocale, this.locale).callEvent();
                }
                // Paper end
        """);
        source.replace("EntityPlayer/c(Entity)/call add", """
                    this.removeQueue.add((Integer) entity.getId()); // CraftBukkit - decompile error
        """);
        source.replace("head EntityPlayer/d(Entity)", "tail EntityPlayer/d(Entity)", """
                this.removeQueue.remove((Integer) entity.getId()); // CraftBukkit - decompile error
        """);
        source.replace("before EntityPlayer/setSpectatorTarget(Entity)", "head EntityPlayer/setSpectatorTarget(Entity)", """
            public void setSpectatorTarget(Entity newSpectatorTarget) {
                // Paper start - Add PlayerStartSpectatingEntityEvent and PlayerStopSpectatingEntity Event
        """);
        source.replace("before EntityPlayer/setSpectatorTarget(Entity)/equal_to", "after EntityPlayer/setSpectatorTarget(Entity)/call enderTeleportTo", """
                if (newSpectatorTarget == null) {
                    newSpectatorTarget = this;
        """);
        source.insert("tail EntityPlayer/setSpectatorTarget(Entity)", """
                if (entity1 == newSpectatorTarget) return; // new spec target is the current spec target

                if (newSpectatorTarget == this) {
                    com.destroystokyo.paper.event.player.PlayerStopSpectatingEntityEvent playerStopSpectatingEntityEvent = new com.destroystokyo.paper.event.player.PlayerStopSpectatingEntityEvent(this.getBukkitEntity(), entity1.getBukkitEntity());

                    if (!playerStopSpectatingEntityEvent.callEvent()) {
                        return;
                    }
                } else {
                    com.destroystokyo.paper.event.player.PlayerStartSpectatingEntityEvent playerStartSpectatingEntityEvent = new com.destroystokyo.paper.event.player.PlayerStartSpectatingEntityEvent(this.getBukkitEntity(), entity1.getBukkitEntity(), newSpectatorTarget.getBukkitEntity());

                    if (!playerStartSpectatingEntityEvent.callEvent()) {
                        return;
                    }
                }

                setSpectatorTargetField(newSpectatorTarget);

                this.playerConnection.sendPacket(new PacketPlayOutCamera(newSpectatorTarget));
                this.playerConnection.a(this.spectatedEntity.locX, this.spectatedEntity.locY, this.spectatedEntity.locZ, this.yaw, this.pitch, TeleportCause.SPECTATE); // CraftBukkit
                // Paper end
        """);
        source.replace("head EntityPlayer/getPlayerListName()/block", "tail EntityPlayer/getPlayerListName()", """
                return listName; // CraftBukkit
        """);
        source.insert("head EntityPlayer/J()", """
                if (!CraftEventFactory.callToggleGlideEvent(this, true).isCancelled()) // CraftBukkit
        """);
        source.insert("head EntityPlayer/K()", """
                // CraftBukkit start
                if (!CraftEventFactory.callToggleGlideEvent(this, false).isCancelled()) {
        """);
        source.insert("tail EntityPlayer/K()", """
                }
                // CraftBukkit end
        """);
        source.insert("before EntityPlayer/a(WorldServer, double, double, double, float, float)", """
            // CraftBukkit start
        """);
        source.insert("head EntityPlayer/a(WorldServer, double, double, double, float, float)", """
                this.a(worldserver, d0, d1, d2, f, f1, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.UNKNOWN);
            }

            public void a(WorldServer worldserver, double d0, double d1, double d2, float f, float f1, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause) {
                // CraftBukkit end
        """);
        source.insert("before EntityPlayer/a(WorldServer, double, double, double, float, float)/equal_to", """
                /* CraftBukkit start - replace with bukkit handling for multi-world
        """);
        source.insert("after EntityPlayer/a(WorldServer, double, double, double, float, float)/if [1/2]", """
                */
                this.getBukkitEntity().teleport(new Location(worldserver.getWorld(), d0, d1, d2, f, f1), cause);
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
                this.setAirTicks(this.getMaxAirTicks()); // Paper
                this.fireTicks = 0;
                this.fallDistance = 0;
                this.foodData = new FoodMetaData(this);
                this.expLevel = this.newLevel;
                this.expTotal = this.newTotalExp;
                this.exp = 0;
                this.deathTicks = 0;
                this.setArrowCount(0);
                this.removeAllEffects(org.bukkit.event.entity.EntityPotionEffectEvent.Cause.DEATH);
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
