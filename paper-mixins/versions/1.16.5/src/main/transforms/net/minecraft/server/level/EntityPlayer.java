package io.papermc.paper.transforms.net.minecraft.server.level;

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
        source.insert("after access DataResult", """
        import java.util.ArrayDeque; // Paper
        """);
        source.insert("before access Iterator", """
        import java.util.Deque; // Paper
        """);
        source.insert("after access NBTTagCompound", """
        import net.minecraft.network.NetworkManager;
        """);
        source.insert("before access MinecraftServer", """
        import net.minecraft.server.MCUtil;
        """);
        source.insert("after access EntityLiving", """
        import net.minecraft.world.entity.EnumCreatureType;
        """);
        source.insert("after access criteria", """
        import io.papermc.paper.event.packet.PlayerChunkLoadEvent; // Paper
        import io.papermc.paper.event.packet.PlayerChunkUnloadEvent; // Paper
        """);
        source.insert("after access Logger", """

        // CraftBukkit start
        import net.minecraft.nbt.NBTBase;
        import net.minecraft.world.damagesource.CombatTracker;
        import net.minecraft.world.food.FoodMetaData;
        import net.minecraft.world.item.enchantment.EnchantmentManager;
        import net.minecraft.world.level.block.BlockChest;
        import net.minecraft.world.level.dimension.DimensionManager;
        import net.minecraft.world.scores.Scoreboard;
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        import org.bukkit.Bukkit;
        import org.bukkit.GameMode;
        import org.bukkit.Location;
        import org.bukkit.WeatherType;
        import org.bukkit.craftbukkit.CraftWorld;
        import org.bukkit.craftbukkit.entity.CraftPlayer;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.event.CraftPortalEvent;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.craftbukkit.util.CraftDimensionUtil;
        import org.bukkit.event.inventory.InventoryType;
        import org.bukkit.event.player.PlayerBedLeaveEvent;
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
        source.insert("after EntityPlayer/LOGGER", """
            public long lastSave = MinecraftServer.currentTick; // Paper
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
        source.replace("after EntityPlayer/bY", "after EntityPlayer/bZ", """
            private boolean bZ = true; public boolean hasChatColorsEnabled() { return this.bZ; } // Paper - OBFHELPER
        """);
        source.replace("EntityPlayer/cd", """
            private boolean cd; private void setHasSeenCredits(boolean has) { this.cd = has; } // Paper - OBFHELPER
        """);
        source.insert("after EntityPlayer/viewingCredits", """
            private int containerUpdateDelay; // Paper
            public long loginTime; // Paper
            public int patrolSpawnDelay; // Paper - per player patrol spawns
            // Paper start - cancellable death event
            public boolean queueHealthUpdatePacket = false;
            public net.minecraft.network.protocol.game.PacketPlayOutUpdateHealth queuedHealthUpdatePacket;
            // Paper end
            // Paper start - mob spawning rework
            public static final int ENUMCREATURETYPE_TOTAL_ENUMS = EnumCreatureType.values().length;
            public final int[] mobCounts = new int[ENUMCREATURETYPE_TOTAL_ENUMS]; // Paper
            public final com.destroystokyo.paper.util.PooledHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> cachedSingleMobDistanceMap;
            // Paper end

            // CraftBukkit start
            public String displayName;
            public net.kyori.adventure.text.Component adventure$displayName; // Paper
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
            public org.bukkit.event.player.PlayerQuitEvent.QuitReason quitReason = null; // Paper - there are a lot of changes to do if we change all methods leading to the event
        """);
        source.replace("EntityPlayer/<init>(MinecraftServer, WorldServer, GameProfile, PlayerInteractManager)/call c", """
                //this.c(worldserver); // Paper - don't move to spawn on login, only first join
        """);
        source.insert("tail EntityPlayer/<init>(MinecraftServer, WorldServer, GameProfile, PlayerInteractManager)", """

                this.cachedSingleHashSet = new com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<>(this); // Paper

                // CraftBukkit start
                this.displayName = this.getName();
                this.adventure$displayName = net.kyori.adventure.text.Component.text(this.getName()); // Paper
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
        source.insert("before EntityPlayer/c(WorldServer)", """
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

                if (worldserver.getDimensionManager().hasSkyLight() && worldserver.worldDataServer.getGameType() != EnumGamemode.ADVENTURE) {
                    int i = Math.max(0, this.server.a(worldserver));
                    int j = MathHelper.floor(worldserver.getWorldBorder().b((double) blockposition.getX(), (double) blockposition.getZ()));

                    if (j < i) {
                        i = j;
                    }

                    if (j <= 1) {
                        i = 1;
                    }

                    long k = (long) (i * 2 + 1);
                    long l = k * k;
                    int i1 = l > 2147483647L ? Integer.MAX_VALUE : (int) l;
                    int j1 = this.u(i1);
                    int k1 = (new Random()).nextInt(i1);

                    for (int l1 = 0; l1 < i1; ++l1) {
                        int i2 = (k1 + j1 * l1) % i1;
                        int j2 = i2 % (i * 2 + 1);
                        int k2 = i2 / (i * 2 + 1);
                        BlockPosition blockposition1 = WorldProviderNormal.a(worldserver, blockposition.getX() + j2 - i, blockposition.getZ() + k2 - i, false);

                        if (blockposition1 != null) {
                            return blockposition1;
                        }
                    }
                }

                return blockposition;
            }
            // CraftBukkit end

            public final void moveToSpawn(WorldServer worldserver) { c(worldserver); } // Paper - OBFHELPER
        """);
        source.replace("before EntityPlayer/c(WorldServer)/call hasSkyLight", "before EntityPlayer/c(WorldServer)/i", """
                if (worldserver.getDimensionManager().hasSkyLight() && worldserver.worldDataServer.getGameType() != EnumGamemode.ADVENTURE) { // CraftBukkit
        """);
        source.insert("after EntityPlayer/loadData(NBTTagCompound)/call loadData", """
                if (this.locY() > 300) this.setPositionRaw(locX(), 257, locZ()); // Paper - bring down to a saner Y level if out of world
        """);
        source.insert("before EntityPlayer/loadData(NBTTagCompound)/call getGamemode", """
                        // Paper start - call PlayerGameModeChangeEvent on join for players that do not have the correct gamemode
                        if (this.getMinecraftServer().getGamemode() != EnumGamemode.getById(nbttagcompound.getInt("playerGameType"))) {
                            if (new org.bukkit.event.player.PlayerGameModeChangeEvent(this.getBukkitEntity(), GameMode.getByValue(this.getMinecraftServer().getGamemode().getId()), org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.DEFAULT_GAMEMODE, null).callEvent()) {
        """);
        source.insert("after EntityPlayer/loadData(NBTTagCompound)/call getGamemode", """
                            } else {
                                this.playerInteractManager.a(EnumGamemode.getById(nbttagcompound.getInt("playerGameType")), nbttagcompound.hasKeyOfType("previousPlayerGameType", 3) ? EnumGamemode.getById(nbttagcompound.getInt("previousPlayerGameType")) : EnumGamemode.NOT_SET); // copied from below; if cancelled, set gamemode normally
                            }
                        } else {
                            this.playerInteractManager.a(EnumGamemode.getById(nbttagcompound.getInt("playerGameType")), nbttagcompound.hasKeyOfType("previousPlayerGameType", 3) ? EnumGamemode.getById(nbttagcompound.getInt("previousPlayerGameType")) : EnumGamemode.NOT_SET); // copied from below; if no change needed, set gamemode normally
                        } // Paper end
        """);
        source.insert("after EntityPlayer/loadData(NBTTagCompound)/if [4/7]", """
                this.getBukkitEntity().readExtraData(nbttagcompound); // CraftBukkit
        """);
        source.insert("after EntityPlayer/loadData(NBTTagCompound)/if [5/7]", """

                // CraftBukkit start
                String spawnWorld = nbttagcompound.getString("SpawnWorld");
                CraftWorld oldWorld = (CraftWorld) Bukkit.getWorld(spawnWorld);
                if (oldWorld != null) {
                    this.spawnDimension = oldWorld.getHandle().getDimensionKey();
                }
                // CraftBukkit end
        """);
        source.replace("EntityPlayer/saveData(NBTTagCompound)/conditional_and", """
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
        source.replace("before EntityPlayer/saveData(NBTTagCompound)/dataresult", "before EntityPlayer/saveData(NBTTagCompound)/logger", """
                    DataResult<NBTBase> dataresult = MinecraftKey.a.encodeStart(DynamicOpsNBT.a, this.spawnDimension.a()); // CraftBukkit - decompile error
        """);
        source.insert("after EntityPlayer/saveData(NBTTagCompound)/if [3/3]", """
                this.getBukkitEntity().setExtraData(nbttagcompound); // CraftBukkit
        """);
        source.insert("after EntityPlayer/saveData(NBTTagCompound)", """

            // CraftBukkit start - World fallback code, either respawn location or global spawn
            public void spawnIn(World world) {
                super.spawnIn(world);
                if (world == null) {
                    this.dead = false;
                    Vec3D position = null;
                    if (this.spawnDimension != null) {
                        world = this.getWorldServer().getServer().getHandle().getServer().getWorldServer(this.spawnDimension);
                        if (world != null && this.getSpawn() != null) {
                            position = EntityHuman.getBed((WorldServer) world, this.getSpawn(), this.getSpawnAngle(), false, false).orElse(null);
                        }
                    }
                    if (world == null || position == null) {
                        world = ((CraftWorld) Bukkit.getServer().getWorlds().get(0)).getHandle();
                        position = Vec3D.a(((WorldServer) world).getSpawn());
                    }
                    this.world = world;
                    this.setPositionRaw(position.getX(), position.getY(), position.getZ()); // Paper - don't register to chunks yet
                }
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
                    if (valid && !this.isSpectator() || this.world.isLoaded(this.getChunkCoordinates())) { // Paper - don't tick dead players that are not in the world currently (pending respawn)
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

                org.bukkit.event.entity.PlayerDeathEvent event = CraftEventFactory.callPlayerDeathEvent(this, loot, PaperAdventure.asAdventure(defaultMessage), defaultMessage.getString(), keepInventory); // Paper - Adventure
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

                net.kyori.adventure.text.Component deathMessage = event.deathMessage() != null ? event.deathMessage() : net.kyori.adventure.text.Component.empty(); // Paper - Adventure

                if (deathMessage != null && deathMessage != net.kyori.adventure.text.Component.empty() && flag) { // Paper - Adventure // TODO: allow plugins to override?
                    IChatBaseComponent ichatbasecomponent = PaperAdventure.asVanilla(deathMessage); // Paper - Adventure
        """);
        source.replace("after EntityPlayer/die(DamageSource)/if [5/7]", "after EntityPlayer/die(DamageSource)/call d", """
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
        source.insert("after EntityPlayer/a(WorldServer)/call a", """
                worldserver = (shapedetectorshape == null) ? worldserver : shapedetectorshape.world; // CraftBukkit
        """);
        source.replace("before EntityPlayer/a(WorldServer)/if", "before EntityPlayer/a(WorldServer)/vec3d", """
                if (shapedetectorshape != null && this.world.getTypeKey() == DimensionManager.OVERWORLD && worldserver != null && worldserver.getTypeKey() == DimensionManager.THE_END) { // CraftBukkit
        """);
        source.replace("EntityPlayer/a(WorldServer)/float_literal", """
                    return new ShapeDetectorShape(vec3d, Vec3D.ORIGIN, 90.0F, 0.0F, worldserver, shapedetectorshape.portalEventInfo); // CraftBukkit
        """);
        source.replace("after EntityPlayer/b(WorldServer)/modifiers", "before EntityPlayer/b(WorldServer)/worldserver1", """
                // CraftBukkit start
                return b(worldserver, TeleportCause.UNKNOWN);
            }

            @Nullable public final Entity changeDimension(WorldServer worldserver, PlayerTeleportEvent.TeleportCause cause) { return this.b(worldserver, cause); } // Paper - OBFHELPER
            @Nullable
            public Entity b(WorldServer worldserver, PlayerTeleportEvent.TeleportCause cause) {
                // CraftBukkit end
                if (this.isSleeping()) return this; // CraftBukkit - SPIGOT-3154
                // this.worldChangeInvuln = true; // CraftBukkit - Moved down and into PlayerList#changeDimension
        """);
        source.replace("after EntityPlayer/b(WorldServer)/worldserver1", "after EntityPlayer/b(WorldServer)/resourcekey", """
                ResourceKey<DimensionManager> resourcekey = worldserver1.getTypeKey(); // CraftBukkit
        """);
        source.replace("before EntityPlayer/b(WorldServer)/if [1/5]", "before EntityPlayer/b(WorldServer)/call decouple", """
                if (resourcekey == DimensionManager.THE_END && worldserver != null && worldserver.getTypeKey() == DimensionManager.OVERWORLD) { // CraftBukkit
                    this.worldChangeInvuln = true; // CraftBukkit - Moved down from above
        """);
        source.insert("after EntityPlayer/b(WorldServer)/logical_complement", """
                        if (world.paperConfig.disableEndCredits) this.setHasSeenCredits(true); // Paper - Toggle to always disable end credits
        """);
        source.insert("before EntityPlayer/b(WorldServer)/worlddata", """
                    // CraftBukkit start
                    /*
        """);
        source.insert("before EntityPlayer/b(WorldServer)/shapedetectorshape", """
                    */
                    // CraftBukkit end
        """);
        source.replace("before EntityPlayer/b(WorldServer)/access THE_NETHER", "before EntityPlayer/b(WorldServer)/call getPositionVector", """
                        worldserver = shapedetectorshape.world; // CraftBukkit
                        if (worldserver == null) { } else // CraftBukkit - empty to fall through to null to event
                        if (resourcekey == DimensionManager.OVERWORLD && worldserver.getTypeKey() == DimensionManager.THE_NETHER) { // CraftBukkit
        """);
        source.replace("after EntityPlayer/b(WorldServer)/call getPositionVector", "before EntityPlayer/b(WorldServer)/new BlockPosition", """
                        } else if (worldserver.getTypeKey() == DimensionManager.THE_END && shapedetectorshape.portalEventInfo != null && shapedetectorshape.portalEventInfo.getCanCreatePortal()) { // CraftBukkit
        """);
        source.insert("after EntityPlayer/b(WorldServer)/if [4/4]", """
                        // CraftBukkit start
                    } else {
                        return null;
                    }
                    Location enter = this.getBukkitEntity().getLocation();
                    Location exit = (worldserver == null) ? null : new Location(worldserver.getWorld(), shapedetectorshape.position.x, shapedetectorshape.position.y, shapedetectorshape.position.z, shapedetectorshape.yaw, shapedetectorshape.pitch);
                    PlayerTeleportEvent tpEvent = new PlayerTeleportEvent(this.getBukkitEntity(), enter, exit, cause);
                    Bukkit.getServer().getPluginManager().callEvent(tpEvent);
                    if (tpEvent.isCancelled() || tpEvent.getTo() == null) {
                        return null;
                    }
                    exit = tpEvent.getTo();
                    worldserver = ((CraftWorld) exit.getWorld()).getHandle();
                    // CraftBukkit end
        """);
        source.replace("before EntityPlayer/b(WorldServer)/call exit [1/2]", "before EntityPlayer/b(WorldServer)/call spawnIn", """
                    worldserver1.getMethodProfiler().exit();
                    worldserver1.getMethodProfiler().enter("placing");
                    if (true) { // CraftBukkit
                        this.worldChangeInvuln = true; // CraftBukkit - Set teleport invulnerability only if player changing worlds

                        this.playerConnection.sendPacket(new PacketPlayOutRespawn(worldserver.getDimensionManager(), worldserver.getDimensionKey(), BiomeManager.a(worldserver.getSeed()), this.playerInteractManager.getGameMode(), this.playerInteractManager.c(), worldserver.isDebugWorld(), worldserver.isFlatWorld(), true));
                        this.playerConnection.sendPacket(new PacketPlayOutServerDifficulty(this.world.getDifficulty(), this.world.getWorldData().isDifficultyLocked()));
                        PlayerList playerlist = this.server.getPlayerList();

                        playerlist.d(this);
                        worldserver1.removePlayer(this);
                        this.dead = false;

                        // CraftBukkit end
        """);
        source.replace("before EntityPlayer/b(WorldServer)/call setYawPitch", "after EntityPlayer/b(WorldServer)/call teleportAndSync", """
                        this.playerConnection.teleport(exit); // CraftBukkit - use internal teleport without event
                        this.playerConnection.syncPosition(); // CraftBukkit - sync position after changing it (from PortalTravelAgent#findAndteleport)
        """);
        source.insert("after EntityPlayer/b(WorldServer)/access lastFoodSent", """

                    setSneaking(false); // Paper - fix MC-10657

                        // CraftBukkit start
                        PlayerChangedWorldEvent changeEvent = new PlayerChangedWorldEvent(this.getBukkitEntity(), worldserver1.getWorld());
                        this.world.getServer().getPluginManager().callEvent(changeEvent);
                        // CraftBukkit end
        """);
        source.insert("after EntityPlayer/b(WorldServer)/if [3/4]", """
                    // Paper start
                    if (this.isBlocking()) {
                        this.clearActiveItem();
                    }
                    // Paper end
        """);
        source.insert("before EntityPlayer/a(WorldServer, BlockPosition)", """
            // CraftBukkit start
            @Override
            protected CraftPortalEvent callPortalEvent(Entity entity, WorldServer exitWorldServer, BlockPosition exitPosition, TeleportCause cause, int searchRadius, int creationRadius) {
                Location enter = this.getBukkitEntity().getLocation();
                Location exit = new Location(exitWorldServer.getWorld(), exitPosition.getX(), exitPosition.getY(), exitPosition.getZ(), yaw, pitch);
                PlayerPortalEvent event = new PlayerPortalEvent(this.getBukkitEntity(), enter, exit, cause, searchRadius, true, creationRadius);
                Bukkit.getServer().getPluginManager().callEvent(event);
                if (event.isCancelled() || event.getTo() == null || event.getTo().getWorld() == null) {
                    return null;
                }
                return new CraftPortalEvent(event);
            }
            // CraftBukkit end

        """);
        source.insert("before EntityPlayer/a(WorldServer, BlockPosition)/i", """
                org.bukkit.craftbukkit.util.BlockStateListPopulator blockList = new org.bukkit.craftbukkit.util.BlockStateListPopulator(worldserver); // Paper
        """);
        source.replace("EntityPlayer/a(WorldServer, BlockPosition)/call e", """
                            blockList.setTypeAndData(blockposition_mutableblockposition.setValues(blockposition).withOffset(j, k, i), iblockdata, 3); // Paper
        """);
        source.insert("after EntityPlayer/a(WorldServer, BlockPosition)/block [2/4]", """
                // Paper start
                if (new org.bukkit.event.world.PortalCreateEvent((List< org.bukkit.block.BlockState>) (List) blockList.getList(), worldserver.getWorld(), this.getBukkitEntity(), org.bukkit.event.world.PortalCreateEvent.CreateReason.END_PLATFORM).callEvent()) {
                    blockList.updateList();
                }
                // Paper end
        """);
        source.replace("head EntityPlayer/findOrCreatePortal(WorldServer, BlockPosition, boolean)", "after EntityPlayer/findOrCreatePortal(WorldServer, BlockPosition, boolean)/optional", """
            protected Optional<BlockUtil.Rectangle> findOrCreatePortal(WorldServer worldserver, BlockPosition blockposition, boolean flag, int searchRadius, boolean canCreatePortal, int createRadius) { // CraftBukkit
                Optional<BlockUtil.Rectangle> optional = super.findOrCreatePortal(worldserver, blockposition, flag, searchRadius, canCreatePortal, createRadius); // CraftBukkit
        """);
        source.replace("before EntityPlayer/findOrCreatePortal(WorldServer, BlockPosition, boolean)/if [1/2]", "head EntityPlayer/findOrCreatePortal(WorldServer, BlockPosition, boolean)/block [2/4]", """
                if (optional.isPresent() || !canCreatePortal) { // CraftBukkit
        """);
        source.replace("after EntityPlayer/findOrCreatePortal(WorldServer, BlockPosition, boolean)/call d", "after EntityPlayer/findOrCreatePortal(WorldServer, BlockPosition, boolean)/optional1", """
                    Optional<BlockUtil.Rectangle> optional1 = worldserver.getTravelAgent().createPortal(blockposition, enumdirection_enumaxis, this, createRadius); // CraftBukkit
        """);
        source.replace("EntityPlayer/findOrCreatePortal(WorldServer, BlockPosition, boolean)/call error", """
                        // EntityPlayer.LOGGER.error("Unable to create a portal, likely target out of worldborder"); // CraftBukkit
        """);
        source.insert("after EntityPlayer/triggerDimensionAdvancements(WorldServer)/resourcekey1", """
                // CraftBukkit start
                ResourceKey<World> maindimensionkey = CraftDimensionUtil.getMainDimensionKey(worldserver);
                ResourceKey<World> maindimensionkey1 = CraftDimensionUtil.getMainDimensionKey(this.world);
        """);
        source.replace("before EntityPlayer/triggerDimensionAdvancements(WorldServer)/access v", "after EntityPlayer/triggerDimensionAdvancements(WorldServer)/equal_to", """
                CriterionTriggers.v.a(this, maindimensionkey, maindimensionkey1);
                if (maindimensionkey != resourcekey || maindimensionkey1 != resourcekey1) {
                    CriterionTriggers.v.a(this, resourcekey, resourcekey1);
                }

                if (maindimensionkey == World.THE_NETHER && maindimensionkey1 == World.OVERWORLD && this.ci != null) {
                    // CraftBukkit end
        """);
        source.replace("before EntityPlayer/triggerDimensionAdvancements(WorldServer)/if [2/2]", "before EntityPlayer/triggerDimensionAdvancements(WorldServer)/assignment", """
                if (maindimensionkey1 != World.THE_NETHER) { // CraftBukkit
        """);
        source.replace("before EntityPlayer/sleep(BlockPosition)", "before EntityPlayer/sleep(BlockPosition)/call isAlive", """
            // CraftBukkit start - moved bed result checks from below into separate method
            private Either<EntityHuman.EnumBedResult, Unit> getBedResult(BlockPosition blockposition, EnumDirection enumdirection) {
        """);
        source.replace("EntityPlayer/sleep(BlockPosition)/unit", """
                            return Either.right(Unit.INSTANCE);
                        }
                    }
                } else {
                    return Either.left(EntityHuman.EnumBedResult.OTHER_PROBLEM);
                }
            }

            @Override
            public Either<EntityHuman.EnumBedResult, Unit> sleep(BlockPosition blockposition, boolean force) {
                EnumDirection enumdirection = (EnumDirection) this.world.getType(blockposition).get(BlockFacingHorizontal.FACING);
                Either<EntityHuman.EnumBedResult, Unit> bedResult = this.getBedResult(blockposition, enumdirection);

                if (bedResult.left().orElse(null) == EntityHuman.EnumBedResult.OTHER_PROBLEM) {
                    return bedResult; // return immediately if the result is not bypassable by plugins
                }

                if (force) {
                    bedResult = Either.right(Unit.INSTANCE);
                }

                bedResult = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBedEnterEvent(this, blockposition, bedResult);
                if (bedResult.left().isPresent()) {
                    return bedResult;
                }

                {
                    {
                        {
                            Either<EntityHuman.EnumBedResult, Unit> either = super.sleep(blockposition, force).ifRight((unit) -> {
        """);
        source.replace("after EntityPlayer/sleep(BlockPosition)/if [2/5]", "after EntityPlayer/sleep(BlockPosition)/access OTHER_PROBLEM", "");
        source.insert("tail EntityPlayer/sleep(BlockPosition)", """
                // CraftBukkit end
        """);
        source.insert("after EntityPlayer/wakeup(boolean, boolean)/flag", """
                if (!this.isSleeping()) return; // CraftBukkit - Can't leave bed if not in one!
                // CraftBukkit start - fire PlayerBedLeaveEvent
                CraftPlayer player = this.getBukkitEntity();
                BlockPosition bedPosition = this.getBedPosition().orElse(null);

                org.bukkit.block.Block bed;
                if (bedPosition != null) {
                    bed = this.world.getWorld().getBlockAt(bedPosition.getX(), bedPosition.getY(), bedPosition.getZ());
                } else {
                    bed = this.world.getWorld().getBlockAt(player.getLocation());
                }

                PlayerBedLeaveEvent event = new PlayerBedLeaveEvent(player, bed, true);
                this.world.getServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return;
                }
                // CraftBukkit end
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
        source.insert("before EntityPlayer/p()/if", """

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
            public void sendMessage(UUID uuid, IChatBaseComponent[] ichatbasecomponent) {
                for (IChatBaseComponent component : ichatbasecomponent) {
                    this.sendMessage(component, (uuid == null) ? SystemUtils.b : uuid);
                }
            }
            // CraftBukkit end
        """);
        source.replace("before EntityPlayer/copyFrom(EntityPlayer, boolean)/type_cast", "after EntityPlayer/copyFrom(EntityPlayer, boolean)/call addAll", """
                // this.recipeBook.a((RecipeBook) entityplayer.recipeBook); // CraftBukkit
                // Paper start - Optimize remove queue - vanilla copies player objects, but CB doesn't. This method currently only
                // Applies to the same player, so we need to not duplicate our removal queue. The rest of this method does "resetting"
                // type logic so it does need to be called, maybe? This is silly.
                // this.removeQueue.addAll(entityplayer.removeQueue);
                if (this.removeQueue != entityplayer.removeQueue) {
                    this.removeQueue.addAll(entityplayer.removeQueue);
                }
                // Paper end
        """);
        source.insert("tail EntityPlayer/copyFrom(EntityPlayer, boolean)", """

        """);
        source.insert("after EntityPlayer/a(EnumGamemode)/modifiers", """
                // Paper start - Add cause and nullable message to event
                setGamemode(enumgamemode, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.UNKNOWN, null);
            }

            public PlayerGameModeChangeEvent setGamemode(EnumGamemode enumgamemode, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause cause, net.kyori.adventure.text.Component message) {
                // Paper end
                // CraftBukkit start
                if (enumgamemode == this.playerInteractManager.getGameMode()) {
                    return null; // Paper
                }

                PlayerGameModeChangeEvent event = new PlayerGameModeChangeEvent(getBukkitEntity(), GameMode.getByValue(enumgamemode.getId()), cause, message); // Paper
                world.getServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return event; // Paper
                }
                // CraftBukkit end

        """);
        source.insert("tail EntityPlayer/a(EnumGamemode)", """
                return event; // Paper
        """);
        source.insert("before EntityPlayer/a(IChatBaseComponent, ChatMessageType, UUID)", """
            public void sendMessage(final IChatBaseComponent message, final ChatMessageType type, final UUID sender) { this.a(message, type, sender); } // Paper - OBFHELPER
        """);
        source.insert("before EntityPlayer/a(PacketPlayInSettings)", """
            public String locale = null; // CraftBukkit - add, lowercase // Paper - default to null
            public java.util.Locale adventure$locale = java.util.Locale.US; // Paper
        """);
        source.insert("head EntityPlayer/a(PacketPlayInSettings)", """
                new PlayerClientOptionsChangeEvent(getBukkitEntity(), packetplayinsettings.locale, packetplayinsettings.viewDistance, com.destroystokyo.paper.ClientOption.ChatVisibility.valueOf(packetplayinsettings.getChatVisibility().name()), packetplayinsettings.hasChatColorsEnabled(), new com.destroystokyo.paper.PaperSkinParts(packetplayinsettings.getSkinParts()), packetplayinsettings.getMainHand() == EnumMainHand.LEFT ? MainHand.LEFT : MainHand.RIGHT).callEvent(); // Paper - settings event
                // CraftBukkit start
                if (getMainHand() != packetplayinsettings.getMainHand()) {
                    PlayerChangedMainHandEvent event = new PlayerChangedMainHandEvent(getBukkitEntity(), getMainHand() == EnumMainHand.LEFT ? MainHand.LEFT : MainHand.RIGHT);
                    this.server.server.getPluginManager().callEvent(event);
                }
                if (this.locale == null || !this.locale.equals(packetplayinsettings.locale)) { // Paper - check for null
                    PlayerLocaleChangeEvent event = new PlayerLocaleChangeEvent(getBukkitEntity(), packetplayinsettings.locale);
                    this.server.server.getPluginManager().callEvent(event);
                    new com.destroystokyo.paper.event.player.PlayerLocaleChangeEvent(this.getBukkitEntity(), this.locale, packetplayinsettings.locale).callEvent(); // Paper
                }
                this.locale = packetplayinsettings.locale;
                // Paper start
                this.adventure$locale = net.kyori.adventure.translation.Translator.parseLocale(this.locale);
                this.playerConnection.networkManager.channel.attr(PaperAdventure.LOCALE_ATTRIBUTE).set(this.adventure$locale);
                // Paper end
                this.clientViewDistance = packetplayinsettings.viewDistance;
                // CraftBukkit end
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
        source.insert("tail EntityPlayer/a(ChunkCoordIntPair, Packet<?>, Packet<?>)", """
                // Paper start
                if(PlayerChunkLoadEvent.getHandlerList().getRegisteredListeners().length > 0){
                    new PlayerChunkLoadEvent(this.getBukkitEntity().getWorld().getChunkAt(chunkcoordintpair.longKey), this.getBukkitEntity()).callEvent();
                }
                // Paper end
        """);
        source.insert("after EntityPlayer/a(ChunkCoordIntPair)/call sendPacket", """
                    // Paper start
                    if(PlayerChunkUnloadEvent.getHandlerList().getRegisteredListeners().length > 0){
                        new PlayerChunkUnloadEvent(this.getBukkitEntity().getWorld().getChunkAt(chunkcoordintpair.longKey), this.getBukkitEntity()).callEvent();
                    }
                    // Paper end
        """);
        source.insert("before EntityPlayer/O()", """
            public final SectionPosition getPlayerMapSection() { return this.O(); } // Paper - OBFHELPER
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
                    this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(PacketPlayOutGameStateChange.c, 0));
                } else {
                    this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(PacketPlayOutGameStateChange.b, 0));
                }
            }

            private float pluginRainPosition;
            private float pluginRainPositionPrevious;

            public void updateWeather(float oldRain, float newRain, float oldThunder, float newThunder) {
                if (this.weather == null) {
                    // Vanilla
                    if (oldRain != newRain) {
                        this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(PacketPlayOutGameStateChange.h, newRain));
                    }
                } else {
                    // Plugin
                    if (pluginRainPositionPrevious != pluginRainPosition) {
                        this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(PacketPlayOutGameStateChange.h, pluginRainPosition));
                    }
                }

                if (oldThunder != newThunder) {
                    if (weather == WeatherType.DOWNFALL || weather == null) {
                        this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(PacketPlayOutGameStateChange.i, newThunder));
                    } else {
                        this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(PacketPlayOutGameStateChange.i, 0));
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
                this.setArrowCount(0, true); // CraftBukkit - ArrowBodyCountChangeEvent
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
