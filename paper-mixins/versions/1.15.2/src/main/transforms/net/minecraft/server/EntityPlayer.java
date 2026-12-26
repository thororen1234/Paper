package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPlayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent;
        """);
        source.insert("after access Lists", """
        import com.destroystokyo.paper.event.player.PlayerClientOptionsChangeEvent; // Paper
        """);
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
        import org.bukkit.Location;
        import org.bukkit.WeatherType;
        import org.bukkit.craftbukkit.CraftWorld;
        import org.bukkit.craftbukkit.entity.CraftPlayer;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.inventory.InventoryType;
        import org.bukkit.event.player.PlayerChangedMainHandEvent;
        import org.bukkit.event.player.PlayerChangedWorldEvent;
        import org.bukkit.event.player.PlayerGameModeChangeEvent;
        import org.bukkit.event.player.PlayerLocaleChangeEvent;
        import org.bukkit.event.player.PlayerPortalEvent;
        import org.bukkit.event.player.PlayerTeleportEvent;
        import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
        import org.bukkit.inventory.MainHand;
        // CraftBukkit end

        """);
        source.replace("after EntityPlayer/LOGGER", "after EntityPlayer/locale", """
            public String locale = null; // CraftBukkit - lowercase // Paper - default to null
        """);
        source.insert("before EntityPlayer/server", """
            public NetworkManager networkManager; // Paper
        """);
        source.replace("EntityPlayer/removeQueue", """
            public final Deque<Integer> removeQueue = new ArrayDeque<>(); // Paper
        """);
        source.insert("before EntityPlayer/unary_minus", """
            public long lastHighPriorityChecked; // Paper
            public void forceCheckHighPriority() {
                lastHighPriorityChecked = -1;
                getWorldServer().getChunkProvider().playerChunkMap.checkHighPriorityChunks(this);
            }
            public boolean isRealPlayer; // Paper
        """);
        source.replace("after EntityPlayer/ch", "after EntityPlayer/ci", """
            private boolean ci = true; public boolean hasChatColorsEnabled() { return this.ci; } // Paper - OBFHELPER
        """);
        source.replace("EntityPlayer/cm", """
            private boolean cm; private void setHasSeenCredits(boolean has) { this.cm = has; } // Paper - OBFHELPER
        """);
        source.insert("after EntityPlayer/viewingCredits", """
            private int containerUpdateDelay; // Paper
            public long loginTime; // Paper
            public int patrolSpawnDelay; // Paper - per player patrol spawns
            // Paper start - cancellable death event
            public boolean queueHealthUpdatePacket = false;
            public net.minecraft.server.PacketPlayOutUpdateHealth queuedHealthUpdatePacket;
            // Paper end
            // Paper start - mob spawning rework
            public static final int ENUMCREATURETYPE_TOTAL_ENUMS = EnumCreatureType.values().length;
            public final int[] mobCounts = new int[ENUMCREATURETYPE_TOTAL_ENUMS]; // Paper
            public final com.destroystokyo.paper.util.PooledHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> cachedSingleMobDistanceMap;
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
            public boolean supressTrackerForLogin = false; // Paper
            public boolean didPlayerJoinEvent = false; // Paper
            public Integer clientViewDistance;
            // CraftBukkit end
            public PlayerNaturallySpawnCreaturesEvent playerNaturallySpawnedEvent; // Paper

            public final com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> cachedSingleHashSet; // Paper

            double lastEntitySpawnRadiusSquared; // Paper - optimise isOutsideRange, this field is in blocks

            boolean needsChunkCenterUpdate; // Paper - no-tick view distance
        """);
        source.replace("before EntityPlayer/<init>(MinecraftServer, WorldServer, GameProfile, PlayerInteractManager)/call a", "tail EntityPlayer/<init>(MinecraftServer, WorldServer, GameProfile, PlayerInteractManager)", """
                //this.a(worldserver); // Paper - don't move to spawn on login, only first join

                this.cachedSingleHashSet = new com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<>(this); // Paper

                // CraftBukkit start
                this.displayName = this.getName();
                this.canPickUpLoot = true;
                this.maxHealthCache = this.getMaxHealth();
                this.cachedSingleMobDistanceMap = new com.destroystokyo.paper.util.PooledHashSets.PooledObjectLinkedOpenHashSet<>(this); // Paper
            }
            // Paper start
            public BlockPosition getPointInFront(double inFront) {
                double rads = Math.toRadians(MCUtil.normalizeYaw(this.yaw+90)); // MC rotates yaw 90 for some odd reason
                final double x = locX() + inFront * Math.cos(rads);
                final double z = locZ() + inFront * Math.sin(rads);
                return new BlockPosition(x, locY(), z);
        """);
        source.insert("before EntityPlayer/a(WorldServer)", """
            public ChunkCoordIntPair getChunkInFront(double inFront) {
                double rads = Math.toRadians(MCUtil.normalizeYaw(this.yaw+90)); // MC rotates yaw 90 for some odd reason
                final double x = locX() + (inFront * 16) * Math.cos(rads);
                final double z = locZ() + (inFront * 16) * Math.sin(rads);
                return new ChunkCoordIntPair(MathHelper.floor(x) >> 4, MathHelper.floor(z) >> 4);
            }
            // Paper end

            // Yes, this doesn't match Vanilla, but it's the best we can do for now.
            // If this is an issue, PRs are welcome
            public final BlockPosition getSpawnPoint(WorldServer worldserver) {
                BlockPosition blockposition = worldserver.getSpawn();

                if (worldserver.worldProvider.f() && worldserver.getWorldData().getGameType() != EnumGamemode.ADVENTURE) { // Paper
                    int i = Math.max(0, this.server.a(worldserver));
                    int j = MathHelper.floor(worldserver.getWorldBorder().b((double) blockposition.getX(), (double) blockposition.getZ()));

                    if (j < i) {
                        i = j;
                    }

                    if (j <= 1) {
                        i = 1;
                    }

                    int k = (i * 2 + 1) * (i * 2 + 1);
                    int l = this.u(k);
                    int i1 = (new Random()).nextInt(k);

                    for (int j1 = 0; j1 < k; ++j1) {
                        int k1 = (i1 + l * j1) % k;
                        int l1 = k1 % (i * 2 + 1);
                        int i2 = k1 / (i * 2 + 1);
                        BlockPosition blockposition1 = worldserver.getWorldProvider().a(blockposition.getX() + l1 - i, blockposition.getZ() + i2 - i, false);

                        if (blockposition1 != null) {
                            return blockposition1;
                        }
                    }
                }

                return blockposition;
            }
            // CraftBukkit end

            public void moveToSpawn(WorldServer worldserver) { a(worldserver); } // Paper - OBFHELPER
        """);
        source.insert("after EntityPlayer/a(NBTTagCompound)/use super", """
                if (this.locY() > 300) this.setPositionRaw(locX(), 257, locZ()); // Paper - bring down to a saner Y level if out of world
        """);
        source.insert("after EntityPlayer/a(NBTTagCompound)/if [4/5]", """
                this.getBukkitEntity().readExtraData(nbttagcompound); // CraftBukkit
        """);
        source.replace("EntityPlayer/b(NBTTagCompound)/conditional_and", """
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

                if (persistVehicle && entity1 != null && entity != this && entity.hasSinglePlayerPassenger()) {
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
                    Vec3D position = null;
                    if (this.spawnWorld != null && !this.spawnWorld.equals("")) {
                        CraftWorld cworld = (CraftWorld) Bukkit.getServer().getWorld(this.spawnWorld);
                        if (cworld != null && this.getBed() != null) {
                            world = cworld.getHandle();
                            position = EntityHuman.getBed(cworld.getHandle(), this.getBed(), false).orElse(null);
                        }
                    }
                    if (world == null || position == null) {
                        world = ((CraftWorld) Bukkit.getServer().getWorlds().get(0)).getHandle();
                        position = new Vec3D(world.getSpawn());
                    }
                    this.world = world;
                    this.setPositionRaw(position.getX(), position.getY(), position.getZ()); // Paper - don't register to chunks yet
                }
                this.dimension = ((WorldServer) this.world).getWorldProvider().getDimensionManager();
                this.playerInteractManager.a((WorldServer) world);
            }
            // CraftBukkit end
        """);
        source.insert("after EntityPlayer/tick()/modifiers", """
                // CraftBukkit start
                if (this.joining) {
                    this.joining = false;
                }
                // CraftBukkit end
        """);
        source.replace("before EntityPlayer/tick()/call c", "after EntityPlayer/tick()/call closeInventory", """
                // Paper start - Configurable container update tick rate
                if (--containerUpdateDelay <= 0) {
                    this.activeContainer.c();
                    containerUpdateDelay = world.paperConfig.containerUpdateTickRate;
                }
                // Paper end
                if (!this.world.isClientSide && this.activeContainer != this.defaultContainer && (isFrozen() || !this.activeContainer.canUse(this))) { // Paper - auto close while frozen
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
        source.replace("before EntityPlayer/playerTick()/call isLoaded", "before EntityPlayer/playerTick()/call tick", """
                    if (valid && (!this.isSpectator() || this.world.isLoaded(new BlockPosition(this)))) { // Paper - don't tick dead players that are not in the world currently (pending respawn)
        """);
        source.insert("after EntityPlayer/playerTick()/if [1/12]", """
                    if (valid && isAlive() && playerConnection != null) ((WorldServer)world).getChunkProvider().playerChunkMap.checkHighPriorityChunks(this); // Paper
        """);
        source.replace("EntityPlayer/playerTick()/new PacketPlayOutUpdateHealth", """
                        this.playerConnection.sendPacket(new PacketPlayOutUpdateHealth(this.getBukkitEntity().getScaledHealth(), this.foodData.getFoodLevel(), this.foodData.getSaturationLevel())); // CraftBukkit
        """);
        source.insert("before EntityPlayer/playerTick()/if [10/12]", """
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
                boolean keepInventory = this.world.getGameRules().getBoolean(GameRules.KEEP_INVENTORY) || this.isSpectator();
        """);
        source.replace("before EntityPlayer/die(DamageSource)/use flag", "after EntityPlayer/die(DamageSource)/ichatbasecomponent", """
                if (!keepInventory) {
                    for (ItemStack item : this.inventory.getContents()) {
                        if (!item.isEmpty() && !EnchantmentManager.shouldNotDrop(item)) {
                            loot.add(CraftItemStack.asCraftMirror(item));
                        }
                    }
                }
                // SPIGOT-5071: manually add player loot tables (SPIGOT-5195 - ignores keepInventory rule)
                this.a(damagesource, this.lastDamageByPlayerTime > 0);
                for (org.bukkit.inventory.ItemStack item : this.drops) {
                    loot.add(item);
                }
                this.drops.clear(); // SPIGOT-5188: make sure to clear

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
                    this.closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.DEATH); // Paper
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
        source.replace("before EntityPlayer/die(DamageSource)/call isSpectator", "after EntityPlayer/die(DamageSource)/call d", """
                // SPIGOT-5478 must be called manually now
                if (event.shouldDropExperience()) this.dropExperience(); // Paper - tie to event
                // we clean the player's inventory after the EntityDeathEvent is called so plugins can get the exact state of the inventory.
                if (!event.getKeepInventory()) {
                    // Paper start - replace logic
                    for (NonNullList<ItemStack> inv : this.inventory.getComponents()) {
                        processKeep(event, inv);
                    }
                    processKeep(event, null);
                    // Paper end
        """);
        source.replace("EntityPlayer/die(DamageSource)/call getName", """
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
        source.replace("after EntityPlayer/a(DimensionManager)/modifiers", "before EntityPlayer/a(DimensionManager)/dimensionmanager1", """
                // CraftBukkit start
                return a(dimensionmanager, TeleportCause.UNKNOWN);
            }

            @Nullable
            public Entity a(DimensionManager dimensionmanager, PlayerTeleportEvent.TeleportCause cause) {
                // CraftBukkit end
                if (this.isSleeping()) return this; // CraftBukkit - SPIGOT-3154
                // this.worldChangeInvuln = true; // CraftBukkit - Moved down and into PlayerList#changeDimension
        """);
        source.replace("before EntityPlayer/a(DimensionManager)/if [1/7]", "before EntityPlayer/a(DimensionManager)/call decouple", """
                if (dimensionmanager1.getType() == DimensionManager.THE_END && dimensionmanager.getType() == DimensionManager.OVERWORLD) { // CraftBukkit - getType()
                    this.worldChangeInvuln = true; // CraftBukkit - Moved down from above
        """);
        source.insert("before EntityPlayer/a(DimensionManager)/new PacketPlayOutGameStateChange", """
                        if (world.paperConfig.disableEndCredits) this.setHasSeenCredits(true); // Paper - Toggle to always disable end credits
        """);
        source.replace("before EntityPlayer/a(DimensionManager)/assignment [4/16]", "before EntityPlayer/a(DimensionManager)/worldserver1", """
                    // this.dimension = dimensionmanager; // CraftBukkit
        """);
        source.insert("before EntityPlayer/a(DimensionManager)/worlddata", """
                    // CraftBukkit start
                    /*
        """);
        source.insert("before EntityPlayer/a(DimensionManager)/d0", """
                    */
                    // CraftBukkit end
        """);
        source.insert("before EntityPlayer/a(DimensionManager)/if [3/7]", """
                    if (worldserver1 == null) { } else // CraftBukkit - empty to fall through to null to event
        """);
        source.replace("before EntityPlayer/a(DimensionManager)/expression_statement [24/51]", "before EntityPlayer/a(DimensionManager)/call exit [1/2]", """
                    // CraftBukkit start
                    Location enter = this.getBukkitEntity().getLocation();
                    Location exit = (worldserver1 == null) ? null : new Location(worldserver1.getWorld(), d0, d1, d2, f1, f);
                    int configuredSearchRadius = (worldserver1 == null ? worldserver : worldserver1).paperConfig.portalSearchRadius;
                    int configuredCreateRadius = (worldserver1 == null ? worldserver : worldserver1).paperConfig.portalCreateRadius;
                    PlayerPortalEvent event = new PlayerPortalEvent(this.getBukkitEntity(), enter, exit, cause, configuredSearchRadius, true, dimensionmanager.getType() == DimensionManager.THE_END ? 0 : configuredCreateRadius); // Paper - configurable portal search radius
                    Bukkit.getServer().getPluginManager().callEvent(event);
                    if (event.isCancelled() || event.getTo() == null) {
                        return null;
                    }

                    exit = event.getTo();
                    if (exit == null) {
                        return null;
                    }
                    worldserver1 = ((CraftWorld) exit.getWorld()).getHandle();
                    d0 = exit.getX();
                    d1 = exit.getY();
                    d2 = exit.getZ();
                    // CraftBukkit end

                    // this.setPositionRotation(d0, d1, d2, f1, f); // CraftBukkit - PlayerTeleportEvent handles position changes
        """);
        source.replace("before EntityPlayer/a(DimensionManager)/d4", "after EntityPlayer/a(DimensionManager)/d5", """
                    // Spigot start - SPIGOT-5677, MC-114796: Fix portals generating outside world border
                    double d4 = Math.max(-2.9999872E7D, worldserver1.getWorldBorder().c() + 16.0D);
                    double d5 = Math.max(-2.9999872E7D, worldserver1.getWorldBorder().d() + 16.0D);
                    // Spigot end
        """);
        source.replace("after EntityPlayer/a(DimensionManager)/use d5", "after EntityPlayer/a(DimensionManager)/k", """
                    // this.setPositionRotation(d0, d1, d2, f1, f); // CraftBukkit - PlayerTeleportEvent handles position changes
                    // CraftBukkit start - PlayerPortalEvent implementation
                    Vec3D exitVelocity = Vec3D.a;
                    BlockPosition exitPosition = new BlockPosition(d0, d1, d2);
                    if (dimensionmanager.getType() == DimensionManager.THE_END) { // CraftBukkit - getType()
                        int i = exitPosition.getX();
                        int j = exitPosition.getY() - 1;
                        int k = exitPosition.getZ();
                        if (event.getCanCreatePortal()) {
                        // CraftBukkit end
        """);
        source.insert("after EntityPlayer/a(DimensionManager)/flag1", """
                        org.bukkit.craftbukkit.util.BlockStateListPopulator blockList = new org.bukkit.craftbukkit.util.BlockStateListPopulator(worldserver1); // CraftBukkit - Use BlockStateListPopulator
        """);
        source.replace("EntityPlayer/a(DimensionManager)/new BlockPosition", """
                                    blockList.setTypeAndData(new BlockPosition(k1, l1, i2), flag2 ? Blocks.OBSIDIAN.getBlockData() : Blocks.AIR.getBlockData(), 3); // CraftBukkit
        """);
        source.replace("before EntityPlayer/a(DimensionManager)/type_cast [4/5]", "tail EntityPlayer/a(DimensionManager)/block [12/13]", """
                        // CraftBukkit start
                        org.bukkit.World bworld = worldserver1.getWorld();
                        org.bukkit.event.world.PortalCreateEvent portalEvent = new org.bukkit.event.world.PortalCreateEvent((List<org.bukkit.block.BlockState>) (List) blockList.getList(), bworld, this.getBukkitEntity(), org.bukkit.event.world.PortalCreateEvent.CreateReason.END_PLATFORM);

                        this.world.getServer().getPluginManager().callEvent(portalEvent);
                        if (!portalEvent.isCancelled()) {
                            blockList.updateList();
                        }
                        }
                        // handled below for PlayerTeleportEvent
                        // this.setPositionRotation((double) i, (double) j, (double) k, f1, 0.0F);
                        exit.setX(i);
                        exit.setY(j);
                        exit.setZ(k);
                        // this.setMot(Vec3D.a);
                        exitVelocity = Vec3D.a;
                    } else {
                        ShapeDetector.Shape portalShape = worldserver1.getTravelAgent().findAndTeleport(this, exitPosition, f2, event.getSearchRadius(), true);
                        if (portalShape == null && event.getCanCreatePortal()) {
                            if (worldserver1.getTravelAgent().createPortal(this, exitPosition, event.getCreationRadius())) { // Only check for new portal if creation succeeded
                                portalShape = worldserver1.getTravelAgent().findAndTeleport(this, exitPosition, f2, event.getSearchRadius(), true);
                            }
                        }
                        // Check if portal was found
                        if (portalShape == null) {
                            return null;
                        }
                        // Teleport handling - logic from PortalTravelAgent#findAndTeleport
                        exitVelocity = portalShape.velocity;
                        exit.setX(portalShape.position.getX());
                        exit.setY(portalShape.position.getY());
                        exit.setZ(portalShape.position.getZ());
                        exit.setYaw(f2 + (float) portalShape.yaw);
                        // CraftBukkit end
        """);
        source.insert("before EntityPlayer/a(DimensionManager)/call spawnIn", """
                    // CraftBukkit start - PlayerTeleportEvent
                    PlayerTeleportEvent tpEvent = new PlayerTeleportEvent(this.getBukkitEntity(), enter, exit, cause);
                    Bukkit.getServer().getPluginManager().callEvent(tpEvent);
                    if (tpEvent.isCancelled() || tpEvent.getTo() == null) {
                        return null;
                    }

                    exit = tpEvent.getTo();
                    if (exit == null) {
                        return null;
                    }
                    worldserver1 = ((CraftWorld) exit.getWorld()).getHandle();
                    this.worldChangeInvuln = true; // CraftBukkit - Set teleport invulnerability only if player changing worlds
                    dimensionmanager = worldserver1.getWorldProvider().getDimensionManager();

                    this.dimension = dimensionmanager;

                    this.playerConnection.sendPacket(new PacketPlayOutRespawn(worldserver1.worldProvider.getDimensionManager().getType(), WorldData.c(this.world.getWorldData().getSeed()), this.world.getWorldData().getType(), this.playerInteractManager.getGameMode()));
                    this.playerConnection.sendPacket(new PacketPlayOutServerDifficulty(this.world.getDifficulty(), this.world.getWorldData().isDifficultyLocked()));
                    PlayerList playerlist = this.server.getPlayerList();

                    playerlist.d(this);
                    worldserver.removePlayer(this);
                    this.dead = false;

                    this.setMot(exitVelocity);
                    // CraftBukkit end
        """);
        source.replace("after EntityPlayer/a(DimensionManager)/call triggerDimensionAdvancements", "after EntityPlayer/a(DimensionManager)/call a [3/5]", """
                    this.playerConnection.teleport(exit); // CraftBukkit - use internal teleport without event
                    this.playerConnection.syncPosition(); // CraftBukkit - sync position after changing it (from PortalTravelAgent#findAndteleport)
        """);
        source.insert("after EntityPlayer/a(DimensionManager)/access lastFoodSent", """

                    setSneaking(false); // Paper - fix MC-10657

                    // CraftBukkit start
                    PlayerChangedWorldEvent changeEvent = new PlayerChangedWorldEvent(this.getBukkitEntity(), worldserver.getWorld());
                    this.world.getServer().getPluginManager().callEvent(changeEvent);
                    // CraftBukkit end
        """);
        source.insert("before EntityPlayer/sleep(BlockPosition)", """
                @Override
            public Either<EntityHuman.EnumBedResult, Unit> sleep(BlockPosition blockposition) {
                // CraftBukkit start - add force parameter
                return this.sleep(blockposition, false);
            }

        """);
        source.replace("head EntityPlayer/sleep(BlockPosition)", "after EntityPlayer/sleep(BlockPosition)/unit", """
            public Either<EntityHuman.EnumBedResult, Unit> sleep(BlockPosition blockposition, boolean force) {
                // CraftBukkit end
                return super.sleep(blockposition, force).ifRight((unit) -> {
        """);
        source.insert("after EntityPlayer/wakeup(boolean, boolean)/flag", """
                if (!this.isSleeping()) return; // CraftBukkit - Can't leave bed if not in one!
        """);
        source.replace("before EntityPlayer/stopRiding()", "before EntityPlayer/stopRiding()/entity", """
            // Paper start
            @Override public void stopRiding() { stopRiding(false); }
            @Override public void stopRiding(boolean suppressCancellation) {
                // paper end
        """);
        source.replace("before EntityPlayer/stopRiding()/call stopRiding", "before EntityPlayer/stopRiding()/entity1", """
                super.stopRiding(suppressCancellation); // Paper
        """);
        source.replace("before EntityPlayer/nextContainerCounter()", "head EntityPlayer/nextContainerCounter()", """
            public int nextContainerCounter() { // CraftBukkit - void -> int
        """);
        source.insert("tail EntityPlayer/nextContainerCounter()", """
                return containerCounter; // CraftBukkit
        """);
        source.replace("after EntityPlayer/openContainer(ITileInventory)/not_equal_to", "after EntityPlayer/openContainer(ITileInventory)/call closeInventory", """
                        this.closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.OPEN_NEW); // Paper
        """);
        source.insert("before EntityPlayer/openContainer(ITileInventory)/if [3/4]", """
                    // CraftBukkit start - Inventory open hook
                    if (container != null) {
                        container.setTitle(itileinventory.getScoreboardDisplayName());

                        boolean cancelled = false;
                        container = CraftEventFactory.callInventoryOpenEvent(this, container, cancelled);
                        if (container == null && !cancelled) { // Let pre-cancelled events fall through
                            // SPIGOT-5263 - close chest if cancelled
                            if (itileinventory instanceof IInventory) {
                                ((IInventory) itileinventory).closeContainer(this);
                            } else if (itileinventory instanceof BlockChest.DoubleInventory) {
                                // SPIGOT-5355 - double chests too :(
                                ((BlockChest.DoubleInventory) itileinventory).inventorylargechest.closeContainer(this);
                            }
                            return OptionalInt.empty();
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("EntityPlayer/openContainer(ITileInventory)/call getType", """
                        // CraftBukkit start
                        this.activeContainer = container;
                        if (!isFrozen()) this.playerConnection.sendPacket(new PacketPlayOutOpenWindow(container.windowId, container.getType(), container.getTitle())); // Paper
                        // CraftBukkit end
        """);
        source.replace("before EntityPlayer/openContainer(ITileInventory)/assignment", "before EntityPlayer/openContainer(ITileInventory)/call of", "");
        source.insert("before EntityPlayer/openHorseInventory(EntityHorseAbstract, IInventory)/if", """
                // CraftBukkit start - Inventory open hook
                this.nextContainerCounter();
                Container container = new ContainerHorse(this.containerCounter, this.inventory, iinventory, entityhorseabstract);
                container.setTitle(entityhorseabstract.getScoreboardDisplayName());
                container = CraftEventFactory.callInventoryOpenEvent(this, container);

                if (container == null) {
                    iinventory.closeContainer(this);
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("after EntityPlayer/openHorseInventory(EntityHorseAbstract, IInventory)/not_equal_to", "after EntityPlayer/openHorseInventory(EntityHorseAbstract, IInventory)/call closeInventory", """
                    this.closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.OPEN_NEW); // Paper
        """);
        source.replace("before EntityPlayer/openHorseInventory(EntityHorseAbstract, IInventory)/call nextContainerCounter", "before EntityPlayer/openHorseInventory(EntityHorseAbstract, IInventory)/call getId", """
                // this.nextContainerCounter(); // CraftBukkit - moved up
        """);
        source.replace("after EntityPlayer/openHorseInventory(EntityHorseAbstract, IInventory)/call getId", "after EntityPlayer/openHorseInventory(EntityHorseAbstract, IInventory)/assignment", """
                this.activeContainer = container; // CraftBukkit
        """);
        source.insert("tail EntityPlayer/a(Container, NonNullList<ItemStack>)", """
                // CraftBukkit start - Send a Set Slot to update the crafting result slot
                if (java.util.EnumSet.of(InventoryType.CRAFTING,InventoryType.WORKBENCH).contains(container.getBukkitView().getType())) {
                    this.playerConnection.sendPacket(new PacketPlayOutSetSlot(container.windowId, 0, container.getSlot(0).getItem()));
                }
                // CraftBukkit end
        """);
        source.insert("head EntityPlayer/closeInventory()/block", """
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
        source.insert("tail EntityPlayer/copyFrom(EntityPlayer, boolean)", """

                this.inLava = false; // SPIGOT-4767
        """);
        source.insert("after EntityPlayer/a(EnumGamemode)/modifiers", """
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
                new PlayerClientOptionsChangeEvent(getBukkitEntity(), packetplayinsettings.getLocale(), packetplayinsettings.viewDistance, com.destroystokyo.paper.ClientOption.ChatVisibility.valueOf(packetplayinsettings.getChatVisibility().name()), packetplayinsettings.hasChatColorsEnabled(), new com.destroystokyo.paper.PaperSkinParts(packetplayinsettings.getSkinParts()), packetplayinsettings.getMainHand() == EnumMainHand.LEFT ? MainHand.LEFT : MainHand.RIGHT).callEvent(); // Paper - settings event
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
                // Paper start - Add PlayerStartSpectatingEntityEvent and PlayerStopSpectatingEntity Event and improve implementation
        """);
        source.replace("before EntityPlayer/setSpectatorTarget(Entity)/equal_to", "after EntityPlayer/setSpectatorTarget(Entity)/call locX", """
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
                // Validate
                if (newSpectatorTarget != this) {
                    if (newSpectatorTarget.dead || newSpectatorTarget.shouldBeRemoved || !newSpectatorTarget.valid || newSpectatorTarget.world == null) {
                        MinecraftServer.LOGGER.info("Blocking player " + this.toString() + " from spectating invalid entity " + newSpectatorTarget.toString());
                        return;
                    }
                    if (this.isFrozen()) {
                        // use debug: clients might maliciously spam this
                        MinecraftServer.LOGGER.debug("Blocking frozen player " + this.toString() + " from spectating entity " + newSpectatorTarget.toString());
                        return;
                    }
                }

                this.spectatedEntity = newSpectatorTarget; // only set after validating state

                if (newSpectatorTarget != this) {
                    // Make sure we're in the right place
                    this.ejectPassengers(); // teleport can fail if we have passengers...
                    this.getBukkitEntity().teleport(new Location(newSpectatorTarget.getWorld().getWorld(), newSpectatorTarget.locX(), newSpectatorTarget.locY(), newSpectatorTarget.locZ(), this.yaw, this.pitch), TeleportCause.SPECTATE); // Correctly handle cross-world entities from api calls by using CB teleport

                    // Make sure we're tracking the entity before sending
                    PlayerChunkMap.EntityTracker tracker = ((WorldServer)newSpectatorTarget.world).getChunkProvider().playerChunkMap.trackedEntities.get(newSpectatorTarget.getId());
                    if (tracker != null) { // dumb plugins...
                        tracker.updatePlayer(this);
                    }
                } else {
                    this.playerConnection.teleport(this.spectatedEntity.locX(), this.spectatedEntity.locY(), this.spectatedEntity.locZ(), this.yaw, this.pitch, TeleportCause.SPECTATE); // CraftBukkit
                }
                this.playerConnection.sendPacket(new PacketPlayOutCamera(newSpectatorTarget));
                // Paper end
        """);
        source.replace("head EntityPlayer/getPlayerListName()/block", "tail EntityPlayer/getPlayerListName()", """
                return listName; // CraftBukkit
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
        source.insert("before EntityPlayer/a(WorldServer, double, double, double, float, float)/if", """
                /* CraftBukkit start - replace with bukkit handling for multi-world
        """);
        source.insert("after EntityPlayer/a(WorldServer, double, double, double, float, float)/if", """
                */
                this.getBukkitEntity().teleport(new Location(worldserver.getWorld(), d0, d1, d2, f, f1), cause);
                // CraftBukkit end
        """);
        source.insert("before EntityPlayer/K()", """
            public SectionPosition getPlayerMapSection() { return this.K(); } // Paper - OBFHELPER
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
                return super.toString() + "(" + this.getName() + " at " + this.locX() + "," + this.locY() + "," + this.locZ() + ")";
            }

            // SPIGOT-1903, MC-98153
            public void forceSetPositionRotation(double x, double y, double z, float yaw, float pitch) {
                this.setPositionRotation(x, y, z, yaw, pitch);
                this.playerConnection.syncPosition();
            }

            @Override
            public boolean isFrozen() { // Paper - protected > public
                return super.isFrozen() || (this.playerConnection != null && this.playerConnection.isDisconnected()); // Paper
            }

            @Override
            public Scoreboard getScoreboard() {
                return getBukkitEntity().getScoreboard().getHandle();
            }

            public void reset() {
                float exp = 0;
                boolean keepInventory = this.world.getGameRules().getBoolean(GameRules.KEEP_INVENTORY);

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
