package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHuman implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityHuman", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.craftbukkit.util.CraftVector;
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
        source.replace("after EntityHuman/bp", "after EntityHuman/b", """
            // CraftBukkit - decompile error
            private static final Map<EntityPose, EntitySize> b = ImmutableMap.<EntityPose, EntitySize>builder().put(EntityPose.STANDING, EntityHuman.bp).put(EntityPose.SLEEPING, EntityHuman.ap).put(EntityPose.FALL_FLYING, EntitySize.b(0.6F, 0.6F)).put(EntityPose.SWIMMING, EntitySize.b(0.6F, 0.6F)).put(EntityPose.SPIN_ATTACK, EntitySize.b(0.6F, 0.6F)).put(EntityPose.CROUCHING, EntitySize.b(0.6F, 1.5F)).put(EntityPose.DYING, EntitySize.c(0.2F, 0.2F)).build();
        """);
        source.replace("after EntityHuman/d", "after EntityHuman/bq", """
            protected static final DataWatcherObject<Byte> bq = DataWatcher.a(EntityHuman.class, DataWatcherRegistry.a); public static DataWatcherObject<Byte> getSkinPartsWatcher() { return bq; } // Paper - OBFHELPER
        """);
        source.replace("after EntityHuman/inventory", "after EntityHuman/enderChest", """
            protected InventoryEnderChest enderChest = new InventoryEnderChest(this); // CraftBukkit - add "this" to constructor
        """);
        source.replace("before EntityHuman/foodData", "before EntityHuman/bz", """
            protected FoodMetaData foodData = new FoodMetaData(this); // CraftBukkit - add "this" to constructor
        """);
        source.replace("after EntityHuman/bS", "after EntityHuman/bT", """
            private GameProfile bT; public final void setProfile(final GameProfile profile) { this.bT = profile; } // Paper - OBFHELPER
        """);
        source.insert("after EntityHuman/hookedFish", """
            // Paper start
            public boolean affectsSpawning = true;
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
        source.replace("after EntityHuman/movementTick()/conditional_or", "after EntityHuman/movementTick()/call releaseShoulderEntities", """
                    if (!this.world.paperConfig.parrotsHangOnBetter) this.releaseShoulderEntities(); // Paper - Hang on!
        """);
        source.insert("before EntityHuman/a(ItemStack, boolean, boolean)/return [2/2]", """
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
                    // Paper end

        """);
        source.insert("after EntityHuman/a(NBTTagCompound)/call setScore", """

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
        source.insert("after EntityHuman/damageEntity(DamageSource, float)/conditional_and", """
                    this.forceExplosionKnockback = true; // SPIGOT-5258 - Make invulnerable players get knockback from explosions
        """);
        source.replace("before EntityHuman/damageEntity(DamageSource, float)/call releaseShoulderEntities", "before EntityHuman/damageEntity(DamageSource, float)/call s", """
                        // this.releaseShoulderEntities(); // CraftBukkit - moved down
        """);
        source.replace("after EntityHuman/damageEntity(DamageSource, float)/access PEACEFUL", "tail EntityHuman/damageEntity(DamageSource, float)/block [8/10]", """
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
        source.insert("before EntityHuman/damageEntity0(DamageSource, float)", """
            // CraftBukkit start
        """);
        source.replace("head EntityHuman/damageEntity0(DamageSource, float)", "after EntityHuman/damageEntity0(DamageSource, float)/f", """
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
            @Override public void stopRiding() { stopRiding(false); }
            @Override public void stopRiding(boolean suppressCancellation) {
                // Paper end
                super.stopRiding(suppressCancellation); // Paper - suppress
        """);
        source.replace("head EntityHuman/isFrozen()/block", "tail EntityHuman/isFrozen()", """
                return super.isFrozen() || this.isSleeping() || dead || !valid; // Paper - player's who are dead or not in a world shouldn't move...
        """);
        source.insert("before EntityHuman/attack(Entity)", """
            // Paper start - send SoundEffect to everyone who can see fromEntity
            private static void sendSoundEffect(EntityHuman fromEntity, double x, double y, double z, SoundEffect soundEffect, SoundCategory soundCategory, float volume, float pitch) {
                fromEntity.world.sendSoundEffect(fromEntity, x, y, z, soundEffect, soundCategory, volume, pitch); // This will not send the effect to the entity himself
                if (fromEntity instanceof EntityPlayer) {
                    ((EntityPlayer) fromEntity).playerConnection.sendPacket(new PacketPlayOutNamedSoundEffect(soundEffect, soundCategory, x, y, z, volume, pitch));
                }
            }
            // Paper end

        """);
        source.replace("EntityHuman/attack(Entity)/call ey", """
                        // this.ey(); // CraftBukkit - Moved to EntityLiving to reset the cooldown after the damage is dealt
        """);
        source.replace("before EntityHuman/attack(Entity)/access ENTITY_PLAYER_ATTACK_KNOCKBACK", "before EntityHuman/attack(Entity)/prefix_increment", """
                                sendSoundEffect(this, this.locX(), this.locY(), this.locZ(), SoundEffects.ENTITY_PLAYER_ATTACK_KNOCKBACK, this.getSoundCategory(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.insert("before EntityHuman/attack(Entity)/assignment [4/9]", """
                            flag2 = flag2 && !world.paperConfig.disablePlayerCrits; // Paper
        """);
        source.replace("after EntityHuman/attack(Entity)/call isBurning", "tail EntityHuman/attack(Entity)/block [12/34]", """
                                    // CraftBukkit start - Call a combust event when somebody hits with a fire enchanted item
                                    EntityCombustByEntityEvent combustEvent = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), 1);
                                    org.bukkit.Bukkit.getPluginManager().callEvent(combustEvent);

                                    if (!combustEvent.isCancelled()) {
                                        flag4 = true;
                                        entity.setOnFire(combustEvent.getDuration(), false);
                                    }
                                    // CraftBukkit end
        """);
        source.replace("after EntityHuman/attack(Entity)/call d", "after EntityHuman/attack(Entity)/call setSprinting", """
                                    // Paper start - Configuration option to disable automatic sprint interruption
                                    if (!world.paperConfig.disableSprintInterruptionOnAttack) {
                                        this.setSprinting(false);
                                    }
                                    // Paper end
        """);
        source.insert("after EntityHuman/attack(Entity)/call r", """
                                            // CraftBukkit start - Only apply knockback if the damage hits
                                            if (entityliving.damageEntity(DamageSource.playerAttack(this).sweep(), f4)) {
        """);
        source.replace("EntityHuman/attack(Entity)/use f4", """
                                            }
                                            // CraftBukkit end
        """);
        source.replace("before EntityHuman/attack(Entity)/access ENTITY_PLAYER_ATTACK_SWEEP", "before EntityHuman/attack(Entity)/call ea", """
                                    sendSoundEffect(this, this.locX(), this.locY(), this.locZ(), SoundEffects.ENTITY_PLAYER_ATTACK_SWEEP, this.getSoundCategory(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.insert("before EntityHuman/attack(Entity)/call sendPacket", """
                                    // CraftBukkit start - Add Velocity Event
                                    boolean cancelled = false;
                                    Player player = (Player) entity.getBukkitEntity();
                                    org.bukkit.util.Vector velocity = CraftVector.toBukkit(vec3d);

                                    PlayerVelocityEvent event = new PlayerVelocityEvent(player, velocity.clone());
                                    world.getServer().getPluginManager().callEvent(event);

                                    if (event.isCancelled()) {
                                        cancelled = true;
                                    } else if (!velocity.equals(event.getVelocity())) {
                                        player.setVelocity(event.getVelocity());
                                    }

                                    if (!cancelled) {
        """);
        source.insert("after EntityHuman/attack(Entity)/use vec3d", """
                                    }
                                    // CraftBukkit end
        """);
        source.replace("EntityHuman/attack(Entity)/access ENTITY_PLAYER_ATTACK_CRIT", """
                                    sendSoundEffect(this, this.locX(), this.locY(), this.locZ(), SoundEffects.ENTITY_PLAYER_ATTACK_CRIT, this.getSoundCategory(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.replace("EntityHuman/attack(Entity)/access ENTITY_PLAYER_ATTACK_STRONG", """
                                        sendSoundEffect(this, this.locX(), this.locY(), this.locZ(), SoundEffects.ENTITY_PLAYER_ATTACK_STRONG, this.getSoundCategory(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.replace("EntityHuman/attack(Entity)/access ENTITY_PLAYER_ATTACK_WEAK", """
                                        sendSoundEffect(this, this.locX(), this.locY(), this.locZ(), SoundEffects.ENTITY_PLAYER_ATTACK_WEAK, this.getSoundCategory(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.replace("head EntityHuman/attack(Entity)/block [31/34]", "tail EntityHuman/attack(Entity)/block [31/34]", """
                                        // CraftBukkit start - Call a combust event when somebody hits with a fire enchanted item
                                        EntityCombustByEntityEvent combustEvent = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), j * 4);
                                        org.bukkit.Bukkit.getPluginManager().callEvent(combustEvent);

                                        if (!combustEvent.isCancelled()) {
                                            entity.setOnFire(combustEvent.getDuration(), false);
                                        }
                                        // CraftBukkit end
        """);
        source.replace("EntityHuman/attack(Entity)/call applyExhaustion", """
                                this.applyExhaustion(world.spigotConfig.combatExhaustion); // Spigot - Change to use configurable value
        """);
        source.replace("EntityHuman/attack(Entity)/access ENTITY_PLAYER_ATTACK_NODAMAGE", """
                                sendSoundEffect(this, this.locX(), this.locY(), this.locZ(), SoundEffects.ENTITY_PLAYER_ATTACK_NODAMAGE, this.getSoundCategory(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.insert("after EntityHuman/attack(Entity)/if [28/28]", """
                                // CraftBukkit start - resync on cancelled event
                                if (this instanceof EntityPlayer) {
                                    ((EntityPlayer) this).getBukkitEntity().updateInventory();
                                }
                                // CraftBukkit end
        """);
        source.replace("before EntityHuman/sleep(BlockPosition)", "before EntityHuman/sleep(BlockPosition)/access isClientSide", """
            // CraftBukkit start - moved bed result checks from below into separate method
            private Either<EntityHuman.EnumBedResult, Unit> getBedResult(BlockPosition blockposition, EnumDirection enumdirection) {
        """);
        source.replace("EntityHuman/sleep(BlockPosition)/call isOverworld", """
                    // CraftBukkit - moved world and biome check from BlockBed interact handling here
                    if (!world.worldProvider.canRespawn() || world.getBiome(blockposition) == Biomes.NETHER || !this.world.worldProvider.isOverworld()) {
        """);
        source.insert("after EntityHuman/sleep(BlockPosition)/if [1/9]", """
                return Either.right(Unit.INSTANCE);
            }

            public Either<EntityHuman.EnumBedResult, Unit> sleep(BlockPosition blockposition) {
                // CraftBukkit start - moved checks into separate method above, add force
                return this.sleep(blockposition, false);
            }

            public Either<EntityHuman.EnumBedResult, Unit> sleep(BlockPosition blockposition, boolean force) {
                EnumDirection enumdirection = (EnumDirection) this.world.getType(blockposition).get(BlockFacingHorizontal.FACING);
                Either<EntityHuman.EnumBedResult, Unit> bedResult = this.getBedResult(blockposition, enumdirection);

                if (bedResult.left().orElse(null) == EntityHuman.EnumBedResult.OTHER_PROBLEM) {
                    return bedResult; // return immediately if the result is not bypassable by plugins
                }

                if (force) {
                    bedResult = Either.right(Unit.INSTANCE);
                }

                if (this.getBukkitEntity() instanceof Player) {
                    bedResult = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBedEnterEvent(this, blockposition, bedResult);

                    if (bedResult.left().isPresent()) {
                        return bedResult;
                    }
                }
                // CraftBukkit end
        """);
        source.insert("head EntityHuman/wakeup(boolean, boolean)", """
                BlockPosition bedPosition = this.getBedPosition().orElse(null); // CraftBukkit
        """);
        source.insert("after EntityHuman/wakeup(boolean, boolean)/if", """

                // CraftBukkit start - fire PlayerBedLeaveEvent
                if (this.getBukkitEntity() instanceof Player) {
                    Player player = (Player) this.getBukkitEntity();

                    org.bukkit.block.Block bed;
                    if (bedPosition != null) {
                        bed = this.world.getWorld().getBlockAt(bedPosition.getX(), bedPosition.getY(), bedPosition.getZ());
                    } else {
                        bed = this.world.getWorld().getBlockAt(player.getLocation());
                    }

                    PlayerBedLeaveEvent event = new PlayerBedLeaveEvent(player, bed, true);
                    this.world.getServer().getPluginManager().callEvent(event);
                }
                // CraftBukkit end
        """);
        source.insert("after EntityHuman/setRespawnPosition(BlockPosition, boolean, boolean)/use flag", """
                    this.spawnWorld = this.world.worldData.getName(); // CraftBukkit
        """);
        source.insert("after EntityHuman/setRespawnPosition(BlockPosition, boolean, boolean)/boolean_literal", """
                    this.spawnWorld = ""; // CraftBukkit
        """);
        source.replace("after EntityHuman/jump()/parenthesized", "tail EntityHuman/jump()/block [2/3]", """
                    this.applyExhaustion(world.spigotConfig.jumpSprintExhaustion); // Spigot - Change to use configurable value
        """);
        source.replace("head EntityHuman/jump()/block [3/3]", "tail EntityHuman/jump()/block [3/3]", """
                    this.applyExhaustion(world.spigotConfig.jumpWalkExhaustion); // Spigot - Change to use configurable value
        """);
        source.replace("after EntityHuman/e(Vec3D)/float_literal", "after EntityHuman/e(Vec3D)/call setFlag", """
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
        source.replace("after EntityHuman/checkMovement(double, double, double)/access SPRINT_ONE_CM", "before EntityHuman/checkMovement(double, double, double)/call bo", """
                                this.applyExhaustion(world.spigotConfig.sprintMultiplier * (float) i * 0.01F); // Spigot
        """);
        source.replace("after EntityHuman/checkMovement(double, double, double)/access CROUCH_ONE_CM", "tail EntityHuman/checkMovement(double, double, double)/block [14/18]", """
                                this.applyExhaustion(world.spigotConfig.otherMultiplier * (float) i * 0.01F); // Spigot
        """);
        source.replace("after EntityHuman/checkMovement(double, double, double)/access WALK_ONE_CM", "tail EntityHuman/checkMovement(double, double, double)/block [15/18]", """
                                this.applyExhaustion(world.spigotConfig.otherMultiplier * (float) i * 0.01F); // Spigot
        """);
        source.replace("head EntityHuman/startGliding()", "tail EntityHuman/startGliding()", """
                // CraftBukkit start
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callToggleGlideEvent(this, true).isCancelled()) {
                    this.setFlag(7, true);
                } else {
                    // SPIGOT-5542: must toggle like below
                    this.setFlag(7, true);
                    this.setFlag(7, false);
                }
                // CraftBukkit end
        """);
        source.insert("head EntityHuman/stopGliding()", """
                // CraftBukkit start
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callToggleGlideEvent(this, false).isCancelled()) {
        """);
        source.insert("tail EntityHuman/stopGliding()", """
                }
                // CraftBukkit end
        """);
        source.replace("after EntityHuman/releaseShoulderEntities()/plus", "after EntityHuman/releaseShoulderEntities()/call setShoulderEntityRight", """
                    // CraftBukkit start
                    if (this.spawnEntityFromShoulder(this.getShoulderEntityLeft())) {
                        this.setShoulderEntityLeft(new NBTTagCompound());
                    }
                    if (this.spawnEntityFromShoulder(this.getShoulderEntityRight())) {
                        this.setShoulderEntityRight(new NBTTagCompound());
                    }
                    // CraftBukkit end
        """);
        source.replace("before EntityHuman/spawnEntityFromShoulder(NBTTagCompound)", "after EntityHuman/spawnEntityFromShoulder(NBTTagCompound)/call a", """
            // Paper start
            public Entity releaseLeftShoulderEntity() {
                Entity entity = this.spawnEntityFromShoulder0(this.getShoulderEntityLeft());
                if (entity != null) {
                    this.setShoulderEntityLeft(new NBTTagCompound());
                }
                return entity;
            }

            public Entity releaseRightShoulderEntity() {
                Entity entity = this.spawnEntityFromShoulder0(this.getShoulderEntityRight());
                if (entity != null) {
                    this.setShoulderEntityRight(new NBTTagCompound());
                }
                return entity;
            }
            // Paper - maintain old signature
            private boolean spawnEntityFromShoulder(NBTTagCompound nbttagcompound) { // CraftBukkit void->boolean
                return spawnEntityFromShoulder0(nbttagcompound) != null;
            }

            // Paper - return entity
            private Entity spawnEntityFromShoulder0(@Nullable NBTTagCompound nbttagcompound) {
                if (!this.world.isClientSide && nbttagcompound != null && !nbttagcompound.isEmpty()) {
                    return EntityTypes.a(nbttagcompound, this.world).map((entity) -> { // CraftBukkit
        """);
        source.replace("after EntityHuman/spawnEntityFromShoulder(NBTTagCompound)/plus", "after EntityHuman/spawnEntityFromShoulder(NBTTagCompound)/call ifPresent", """
                        boolean addedToWorld = ((WorldServer) this.world).addEntitySerialized(entity, CreatureSpawnEvent.SpawnReason.SHOULDER_ENTITY); // CraftBukkit
                        return addedToWorld ? entity : null;
                    }).orElse(null); // CraftBukkit // Paper - false -> null
        """);
        source.insert("tail EntityHuman/spawnEntityFromShoulder(NBTTagCompound)", """
                return null; // Paper - return null
        """);
        source.insert("after EntityHuman/spawnEntityFromShoulder(NBTTagCompound)", """
            // Paper end
        """);
        source.insert("before EntityHuman/ex()", """
            public float getCooldownPeriod() { return this.ex(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityHuman/s(float)", """
            public float getCooledAttackStrength(float adjustTicks) { return s(adjustTicks); } // Paper - OBFHELPER
        """);
        source.insert("before EntityHuman/ey()", """
            public void resetCooldown() { this.ey(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityHuman/f(ItemStack)", """
            // Paper start
            protected boolean tryReadyArrow(ItemStack bow, ItemStack itemstack) {
                return !(this instanceof EntityPlayer) ||
                        new com.destroystokyo.paper.event.player.PlayerReadyArrowEvent(
                            ((EntityPlayer) this).getBukkitEntity(),
                            org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(bow),
                            org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack)
                        ).callEvent();
                // Paper end
            }

        """);
        source.replace("EntityHuman/f(ItemStack)/call test", """
                            if (predicate.test(itemstack2) && tryReadyArrow(itemstack, itemstack2)) { // Paper
        """);
    }
}
