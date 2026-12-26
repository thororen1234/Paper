package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHuman implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityHuman", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.Item;
        import org.bukkit.entity.Player;
        import org.bukkit.event.entity.CreatureSpawnEvent;
        import org.bukkit.event.entity.EntityCombustByEntityEvent;
        import org.bukkit.event.player.PlayerBedLeaveEvent;
        import org.bukkit.event.player.PlayerDropItemEvent;
        import org.bukkit.event.player.PlayerVelocityEvent;
        import org.bukkit.util.Vector;
        // CraftBukkit end

        """);
        source.replace("after EntityHuman/inventory", "after EntityHuman/enderChest", """
            protected InventoryEnderChest enderChest = new InventoryEnderChest(this); // CraftBukkit - add "this" to constructor
        """);
        source.replace("before EntityHuman/foodData", "before EntityHuman/bG", """
            protected FoodMetaData foodData = new FoodMetaData(this); // CraftBukkit - add "this" to constructor
        """);
        source.replace("after EntityHuman/g", "after EntityHuman/h", """
            private GameProfile h; public void setProfile(GameProfile profile) { this.h = profile; } // Paper - OBFHELPER
        """);
        source.insert("after EntityHuman/hookedFish", """
            // Paper start
            public boolean affectsSpawning = true;
            // Paper end
            // Paper start - Player view distance API
            private int viewDistance = -1;
            public int getViewDistance() {
                return viewDistance == -1 ? ((WorldServer) world).getPlayerChunkMap().getViewDistance() : viewDistance;
            }
            public void setViewDistance(int viewDistance) {
                this.viewDistance = viewDistance;
            }
            // Paper end

            // CraftBukkit start
            public boolean fauxSleeping;
            public String spawnWorld = "";
            public int oldLevel = -1;

            @Override
            public CraftHumanEntity getBukkitEntity() {
                return (CraftHumanEntity) super.getBukkitEntity();
            }
            // CraftBukkit end
        """);
        source.replace("after EntityHuman/tick()/call canUse", "after EntityHuman/tick()/call closeInventory", """
                    this.closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.CANT_USE); // Paper
        """);
        source.replace("after EntityHuman/l()/call a", "after EntityHuman/l()/int_literal", """
                    this.addEffect(new MobEffect(MobEffects.WATER_BREATHING, 200, 0, false, false, true), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.TURTLE_HELMET); // CraftBukkit
        """);
        source.insert("before EntityHuman/closeInventory()", """
            // Paper start - unused code, but to keep signatures aligned
            public void closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason reason) {
                closeInventory();
                this.activeContainer = this.defaultContainer;
            }
            // Paper end

        """);
        source.replace("EntityHuman/movementTick()/call heal", """
                        // CraftBukkit - added regain reason of "REGEN" for filtering purposes.
                        this.heal(1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.REGEN);
        """);
        source.replace("after EntityHuman/movementTick()/f", "after EntityHuman/movementTick()/f1", """
                float f1 = (float) ( org.bukkit.craftbukkit.TrigMath.atan(-this.motY * 0.20000000298023224D) * 15.0D); // CraftBukkit
        """);
        source.replace("after EntityHuman/movementTick()/call isInWater", "after EntityHuman/movementTick()/call releaseShoulderEntities", """
                    if (!this.world.paperConfig.parrotsHangOnBetter) this.releaseShoulderEntities(); // Paper - Hang on!
        """);
        source.insert("after EntityHuman/a(boolean)/flag", """
                // Called only when dropped by Q or CTRL-Q
        """);
        source.insert("after EntityHuman/a(ItemStack, boolean, boolean)/if [3/5]", """

                    // CraftBukkit start - fire PlayerDropItemEvent
                    Player player = (Player) this.getBukkitEntity();
                    Item drop = (Item) entityitem.getBukkitEntity();

                    PlayerDropItemEvent event = new PlayerDropItemEvent(player, drop);
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        org.bukkit.inventory.ItemStack cur = player.getInventory().getItemInHand();
                        if (flag1 && (cur == null || cur.getAmount() == 0)) {
                            // The complete stack was dropped
                            player.getInventory().setItemInHand(drop.getItemStack());
                        } else if (flag1 && cur.isSimilar(drop.getItemStack()) && cur.getAmount() < cur.getMaxStackSize() && drop.getItemStack().getAmount() == 1) {
                            // Only one item is dropped
                            cur.setAmount(cur.getAmount() + 1);
                            player.getInventory().setItemInHand(cur);
                        } else {
                            // Fallback
                            player.getInventory().addItem(drop.getItemStack());
                        }
                        return null;
                    }
                    // CraftBukkit end
                    // Paper start - remove player from map on drop
                    if (itemstack.getItem() == Items.FILLED_MAP) {
                        WorldMap worldmap = ItemWorldMap.getSavedMap(itemstack, this.world);
                        worldmap.updateSeenPlayers(this, itemstack);
                    }
                    // Paper stop
        """);
        source.insert("before EntityHuman/a(NBTTagCompound)/conditional_and", """
                // CraftBukkit start
                this.spawnWorld = nbttagcompound.getString("SpawnWorld");
                if ("".equals(spawnWorld)) {
                    this.spawnWorld = this.world.getServer().getWorlds().get(0).getName();
                }
                // CraftBukkit end

        """);
        source.insert("after EntityHuman/b(NBTTagCompound)/if [3/3]", """
                nbttagcompound.setString("SpawnWorld", spawnWorld); // CraftBukkit - fixes bed spawns for multiworld worlds
        """);
        source.replace("before EntityHuman/damageEntity(DamageSource, float)/call releaseShoulderEntities", "before EntityHuman/damageEntity(DamageSource, float)/call s", """
                        // this.releaseShoulderEntities(); // CraftBukkit - moved down
        """);
        source.replace("after EntityHuman/damageEntity(DamageSource, float)/access PEACEFUL", "tail EntityHuman/damageEntity(DamageSource, float)/block [9/11]", """
                                return false; // CraftBukkit - f = 0.0f -> return false
        """);
        source.replace("EntityHuman/damageEntity(DamageSource, float)/call damageEntity", """
                        // CraftBukkit start - Don't filter out 0 damage
                        boolean damaged = super.damageEntity(damagesource, f);
                        if (damaged) {
                            this.releaseShoulderEntities();
                        }
                        return damaged;
                        // CraftBukkit end
        """);
        source.replace("head EntityHuman/a(EntityHuman)", "after EntityHuman/a(EntityHuman)/scoreboardteambase1", """
                // CraftBukkit start - Change to check OTHER player's scoreboard team according to API
                // To summarize this method's logic, it's "Can parameter hurt this"
                org.bukkit.scoreboard.Team team;
                if (entityhuman instanceof EntityPlayer) {
                    EntityPlayer thatPlayer = (EntityPlayer) entityhuman;
                    team = thatPlayer.getBukkitEntity().getScoreboard().getPlayerTeam(thatPlayer.getBukkitEntity());
                    if (team == null || team.allowFriendlyFire()) {
                        return true;
                    }
                } else {
                    // This should never be called, but is implemented anyway
                    org.bukkit.OfflinePlayer thisPlayer = entityhuman.world.getServer().getOfflinePlayer(entityhuman.getName());
                    team = entityhuman.world.getServer().getScoreboardManager().getMainScoreboard().getPlayerTeam(thisPlayer);
                    if (team == null || team.allowFriendlyFire()) {
                        return true;
                    }
                }
        """);
        source.replace("before EntityHuman/a(EntityHuman)/return", "tail EntityHuman/a(EntityHuman)", """
                if (this instanceof EntityPlayer) {
                    return !team.hasPlayer(((EntityPlayer) this).getBukkitEntity());
                }
                return !team.hasPlayer(this.world.getServer().getOfflinePlayer(this.getName()));
                // CraftBukkit end
        """);
        source.replace("before EntityHuman/damageEntity0(DamageSource, float)", "head EntityHuman/damageEntity0(DamageSource, float)", """
            // CraftBukkit start
            protected boolean damageEntity0(DamageSource damagesource, float f) { // void -> boolean
                if (true) {
                    return super.damageEntity0(damagesource, f);
                }
                // CraftBukkit end
        """);
        source.insert("tail EntityHuman/damageEntity0(DamageSource, float)", """
                return false; // CraftBukkit
        """);
        source.replace("before EntityHuman/stopRiding()", "before EntityHuman/stopRiding()/assignment", """
            // Paper start
            public void stopRiding() { stopRiding(false); }
            public void stopRiding(boolean suppressCancellation) {
            // Paper end
                super.stopRiding(suppressCancellation); // Paper - suppress
        """);
        source.insert("after EntityHuman/stopRiding()", """

            // Paper start - send SoundEffect to everyone who can see fromEntity
            private static void sendSoundEffect(EntityHuman fromEntity, double x, double y, double z, SoundEffect soundEffect, SoundCategory soundCategory, float volume, float pitch) {
                fromEntity.world.sendSoundEffect(fromEntity, x, y, z, soundEffect, soundCategory, volume, pitch); // This will not send the effect to the entity himself
                if (fromEntity instanceof EntityPlayer) {
                    ((EntityPlayer) fromEntity).playerConnection.sendPacket(new PacketPlayOutNamedSoundEffect(soundEffect, soundCategory, x, y, z, volume, pitch));
                }
            }
            // Paper end
        """);
        source.replace("before EntityHuman/attack(Entity)/access ENTITY_PLAYER_ATTACK_KNOCKBACK", "before EntityHuman/attack(Entity)/prefix_increment", """
                                sendSoundEffect(this, this.locX, this.locY, this.locZ, SoundEffects.ENTITY_PLAYER_ATTACK_KNOCKBACK, this.bV(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.insert("before EntityHuman/attack(Entity)/assignment [4/12]", """
                            flag2 = flag2 && !world.paperConfig.disablePlayerCrits; // Paper
        """);
        source.replace("after EntityHuman/attack(Entity)/call isBurning", "tail EntityHuman/attack(Entity)/block [12/35]", """
                                    // CraftBukkit start - Call a combust event when somebody hits with a fire enchanted item
                                    EntityCombustByEntityEvent combustEvent = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), 1);
                                    org.bukkit.Bukkit.getPluginManager().callEvent(combustEvent);

                                    if (!combustEvent.isCancelled()) {
                                        flag4 = true;
                                        entity.setOnFire(combustEvent.getDuration(), false);
                                    }
                                    // CraftBukkit end
        """);
        source.replace("EntityHuman/attack(Entity)/call setSprinting", """
                                    // Paper start - Configuration option to disable automatic sprint interruption
                                    if (!world.paperConfig.disableSprintInterruptionOnAttack) {
                                        this.setSprinting(false);
                                    }
                                    // Paper end
        """);
        source.insert("after EntityHuman/attack(Entity)/call h", """
                                            // CraftBukkit start - Only apply knockback if the damage hits
                                            if (entityliving.damageEntity(DamageSource.playerAttack(this).sweep(), f4)) {
        """);
        source.replace("EntityHuman/attack(Entity)/use f4", """
                                            }
                                            // CraftBukkit end
        """);
        source.replace("before EntityHuman/attack(Entity)/access ENTITY_PLAYER_ATTACK_SWEEP", "before EntityHuman/attack(Entity)/call dl", """
                                    sendSoundEffect(this, this.locX, this.locY, this.locZ, SoundEffects.ENTITY_PLAYER_ATTACK_SWEEP, this.bV(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.insert("before EntityHuman/attack(Entity)/call sendPacket", """
                                    // CraftBukkit start - Add Velocity Event
                                    boolean cancelled = false;
                                    Player player = (Player) entity.getBukkitEntity();
                                    org.bukkit.util.Vector velocity = new Vector( d1, d2, d3 );

                                    PlayerVelocityEvent event = new PlayerVelocityEvent(player, velocity.clone());
                                    world.getServer().getPluginManager().callEvent(event);

                                    if (event.isCancelled()) {
                                        cancelled = true;
                                    } else if (!velocity.equals(event.getVelocity())) {
                                        player.setVelocity(event.getVelocity());
                                    }

                                    if (!cancelled) {
        """);
        source.insert("after EntityHuman/attack(Entity)/use d3", """
                                    }
                                    // CraftBukkit end
        """);
        source.replace("EntityHuman/attack(Entity)/access ENTITY_PLAYER_ATTACK_CRIT", """
                                    sendSoundEffect(this, this.locX, this.locY, this.locZ, SoundEffects.ENTITY_PLAYER_ATTACK_CRIT, this.bV(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.replace("EntityHuman/attack(Entity)/access ENTITY_PLAYER_ATTACK_STRONG", """
                                        sendSoundEffect(this, this.locX, this.locY, this.locZ, SoundEffects.ENTITY_PLAYER_ATTACK_STRONG, this.bV(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.replace("EntityHuman/attack(Entity)/access ENTITY_PLAYER_ATTACK_WEAK", """
                                        sendSoundEffect(this, this.locX, this.locY, this.locZ, SoundEffects.ENTITY_PLAYER_ATTACK_WEAK, this.bV(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.replace("head EntityHuman/attack(Entity)/block [32/35]", "tail EntityHuman/attack(Entity)/block [32/35]", """
                                        // CraftBukkit start - Call a combust event when somebody hits with a fire enchanted item
                                        EntityCombustByEntityEvent combustEvent = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), j * 4);
                                        org.bukkit.Bukkit.getPluginManager().callEvent(combustEvent);

                                        if (!combustEvent.isCancelled()) {
                                            entity.setOnFire(combustEvent.getDuration());
                                        }
                                        // CraftBukkit end
        """);
        source.replace("EntityHuman/attack(Entity)/call applyExhaustion", """
                                this.applyExhaustion(world.spigotConfig.combatExhaustion); // Spigot - Change to use configurable value
        """);
        source.replace("EntityHuman/attack(Entity)/access ENTITY_PLAYER_ATTACK_NODAMAGE", """
                                sendSoundEffect(this, this.locX, this.locY, this.locZ, SoundEffects.ENTITY_PLAYER_ATTACK_NODAMAGE, this.bV(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.insert("after EntityHuman/attack(Entity)/if [29/29]", """
                                // CraftBukkit start - resync on cancelled event
                                if (this instanceof EntityPlayer) {
                                    ((EntityPlayer) this).getBukkitEntity().updateInventory();
                                }
                                // CraftBukkit end
        """);
        source.replace("before EntityHuman/a(BlockPosition)", "before EntityHuman/a(BlockPosition)/if [1/10]", """
            // CraftBukkit start - moved bed result checks from below into separate method
            private EntityHuman.EnumBedResult getBedResult(BlockPosition blockposition, EnumDirection enumdirection) {
        """);
        source.replace("EntityHuman/a(BlockPosition)/call isOverworld", """
                    // CraftBukkit - moved world and biome check from BlockBed interact handling here
                    if (!world.worldProvider.canRespawn() || world.getBiome(blockposition) == Biomes.NETHER || !this.world.worldProvider.isOverworld()) {
        """);
        source.insert("after EntityHuman/a(BlockPosition)/if [1/10]", """
                return EntityHuman.EnumBedResult.OK;
            }

            public EntityHuman.EnumBedResult a(BlockPosition blockposition) {
                // CraftBukkit start - moved checks into separate method above, add force
                return this.a(blockposition, false);
            }

            public EntityHuman.EnumBedResult a(BlockPosition blockposition, boolean force) {
                EnumDirection enumdirection = (EnumDirection) this.world.getType(blockposition).get(BlockFacingHorizontal.FACING);
                EntityHuman.EnumBedResult bedResult = this.getBedResult(blockposition, enumdirection);

                if (bedResult == EntityHuman.EnumBedResult.OTHER_PROBLEM) {
                    return bedResult; // return immediately if the result is not bypassable by plugins
                }

                if (force) {
                    bedResult = EnumBedResult.OK;
                }

                if (this.getBukkitEntity() instanceof Player) {
                    bedResult = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBedEnterEvent(this, blockposition, bedResult);

                    if (bedResult != EntityHuman.EnumBedResult.OK) {
                        return bedResult;
                    }
                }
                // CraftBukkit end
        """);
        source.insert("before EntityHuman/a(boolean, boolean, boolean)/conditional_expression", """
                // CraftBukkit start - fire PlayerBedLeaveEvent
                if (this.getBukkitEntity() instanceof Player) {
                    Player player = (Player) this.getBukkitEntity();

                    org.bukkit.block.Block bed;
                    BlockPosition blockposition = this.bedPosition;
                    if (blockposition != null) {
                        bed = this.world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                    } else {
                        bed = this.world.getWorld().getBlockAt(player.getLocation());
                    }

                    PlayerBedLeaveEvent event = new PlayerBedLeaveEvent(player, bed, flag2);
                    this.world.getServer().getPluginManager().callEvent(event);
                    flag2 = event.shouldSetSpawnLocation();
                }
                // CraftBukkit end

        """);
        source.insert("after EntityHuman/setRespawnPosition(BlockPosition, boolean)/use flag", """
                    this.spawnWorld = this.world.worldData.getName(); // CraftBukkit
        """);
        source.insert("after EntityHuman/setRespawnPosition(BlockPosition, boolean)/boolean_literal", """
                    this.spawnWorld = ""; // CraftBukkit
        """);
        source.insert("before EntityHuman/cH()", """
            public void jump() { this.cH(); } // Paper - OBFHELPER
        """);
        source.replace("after EntityHuman/cH()/parenthesized", "tail EntityHuman/cH()/block [2/3]", """
                    this.applyExhaustion(world.spigotConfig.jumpSprintExhaustion); // Spigot - Change to use configurable value
        """);
        source.replace("head EntityHuman/cH()/block [3/3]", "tail EntityHuman/cH()/block [3/3]", """
                    this.applyExhaustion(world.spigotConfig.jumpWalkExhaustion); // Spigot - Change to use configurable value
        """);
        source.replace("after EntityHuman/a(float, float, float)/float_literal", "after EntityHuman/a(float, float, float)/call setFlag", """
                    // CraftBukkit start
                    if (getFlag(7) && !org.bukkit.craftbukkit.event.CraftEventFactory.callToggleGlideEvent(this, false).isCancelled()) {
                        this.setFlag(7, false);
                    }
                    // CraftBukkit end
        """);
        source.replace("after EntityHuman/checkMovement(double, double, double)/access WALK_UNDER_WATER_ONE_CM", "tail EntityHuman/checkMovement(double, double, double)/block [6/18]", """
                            this.applyExhaustion(world.spigotConfig.swimMultiplier * (float) i * 0.01F); // Spigot
        """);
        source.replace("after EntityHuman/checkMovement(double, double, double)/access WALK_ON_WATER_ONE_CM", "tail EntityHuman/checkMovement(double, double, double)/block [8/18]", """
                            this.applyExhaustion(world.spigotConfig.swimMultiplier * (float) i * 0.01F); // Spigot
        """);
        source.replace("after EntityHuman/checkMovement(double, double, double)/access SPRINT_ONE_CM", "before EntityHuman/checkMovement(double, double, double)/call isSneaking", """
                                this.applyExhaustion(world.spigotConfig.sprintMultiplier * (float) i * 0.01F); // Spigot
        """);
        source.replace("after EntityHuman/checkMovement(double, double, double)/access CROUCH_ONE_CM", "tail EntityHuman/checkMovement(double, double, double)/block [14/18]", """
                                this.applyExhaustion(world.spigotConfig.otherMultiplier * (float) i * 0.01F); // Spigot
        """);
        source.replace("after EntityHuman/checkMovement(double, double, double)/access WALK_ONE_CM", "tail EntityHuman/checkMovement(double, double, double)/block [15/18]", """
                                this.applyExhaustion(world.spigotConfig.otherMultiplier * (float) i * 0.01F); // Spigot
        """);
        source.replace("head EntityHuman/releaseShoulderEntities()", "tail EntityHuman/releaseShoulderEntities()", """
                // CraftBukkit start
                if (this.spawnEntityFromShoulder(this.getShoulderEntityLeft())) {
                    this.setShoulderEntityLeft(new NBTTagCompound());
                }
                if (this.spawnEntityFromShoulder(this.getShoulderEntityRight())) {
                    this.setShoulderEntityRight(new NBTTagCompound());
                }
                // CraftBukkit end
            }
            // Paper start
            public Entity releaseLeftShoulderEntity() {
                Entity entity = this.spawnEntityFromShoulder0(this.getShoulderEntityLeft());
                if (entity != null) {
                    this.setShoulderEntityLeft(new NBTTagCompound());
                }
                return entity;
        """);
        source.replace("before EntityHuman/spawnEntityFromShoulder(NBTTagCompound)", "before EntityHuman/spawnEntityFromShoulder(NBTTagCompound)/entity", """
            public Entity releaseRightShoulderEntity() {
                Entity entity = this.spawnEntityFromShoulder0(this.getShoulderEntityRight());
                if (entity != null) {
                    this.setShoulderEntityRight(new NBTTagCompound());
                }
                return entity;
            }

            // Paper - incase any plugins used NMS to call this... old method signature to avoid other diff
            private boolean spawnEntityFromShoulder(@Nullable NBTTagCompound nbttagcompound) {
                return spawnEntityFromShoulder0(nbttagcompound) != null;
            }
            // Paper - Moved to new method that now returns entity, and properly null checks
            private Entity spawnEntityFromShoulder0(@Nullable NBTTagCompound nbttagcompound) { // CraftBukkit void->boolean - Paper - return Entity
                if (!this.world.isClientSide && nbttagcompound != null && !nbttagcompound.isEmpty()) { // Paper - null check
        """);
        source.insert("after EntityHuman/spawnEntityFromShoulder(NBTTagCompound)/entity", """
                    if (entity == null) { // Paper - null check
                        return null;
                    }
        """);
        source.replace("after EntityHuman/spawnEntityFromShoulder(NBTTagCompound)/plus", "after EntityHuman/spawnEntityFromShoulder(NBTTagCompound)/call addEntity", """
                    if (this.world.addEntity(entity, CreatureSpawnEvent.SpawnReason.SHOULDER_ENTITY)) { // CraftBukkit
                        return entity;
                    }
        """);
        source.insert("tail EntityHuman/spawnEntityFromShoulder(NBTTagCompound)", """
                return null;
        """);
        source.insert("after EntityHuman/spawnEntityFromShoulder(NBTTagCompound)", """
            // Paper end
        """);
        source.insert("before EntityHuman/dG()", """
            public float getCooldownPeriod() { return dG(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityHuman/r(float)", """
            public float getCooledAttackStrength(float adjustTicks) { return r(adjustTicks); } // Paper - OBFHELPER
        """);
        source.insert("before EntityHuman/dH()", """
            public void resetCooldown() { dH(); } // Paper - OBFHELPER
        """);
    }
}
