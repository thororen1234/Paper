package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLiving implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access base", """
        import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;
        """);
        source.insert("after use org", """

        // CraftBukkit start
        import java.util.ArrayList;
        import com.google.common.base.Function;
        import com.google.common.collect.Lists;
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.attribute.CraftAttributeMap;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.entity.LivingEntity;
        import org.bukkit.entity.Player;
        import org.bukkit.event.entity.EntityDamageEvent;
        import org.bukkit.event.entity.EntityDamageEvent.DamageModifier;
        import org.bukkit.event.entity.EntityPotionEffectEvent;
        import org.bukkit.event.entity.EntityRegainHealthEvent;
        import org.bukkit.event.entity.EntityResurrectEvent;
        import org.bukkit.event.entity.EntityTeleportEvent;
        import org.bukkit.event.player.PlayerItemConsumeEvent;
        // CraftBukkit end

        import co.aikar.timings.MinecraftTimings; // Paper
        """);
        source.replace("after EntityLiving/killer", "before EntityLiving/killed", """
            public int lastDamageByPlayerTime; // Paper - protected -> public
        """);
        source.replace("after EntityLiving/aV", "after EntityLiving/aW", """
            protected int aW; protected int getKillCount() { return this.aW; } // Paper - OBFHELPER
        """);
        source.replace("before EntityLiving/jumping", "before EntityLiving/aZ", """
            public boolean jumping; // Paper
        """);
        source.replace("after EntityLiving/bD", "after EntityLiving/bl", """
            public ItemStack activeItem; // Paper - public
            protected int bl; protected final int getEatTimeTicks() { return this.bl; } protected final void setEatTimeTicks(int value) { this.bl = value; } // Paper - OBFHELPER
        """);
        source.insert("after EntityLiving/bo", """
            // CraftBukkit start
            public int expToDrop;
            public int maxAirTicks = 300;
            boolean forceDrops;
            ArrayList<org.bukkit.inventory.ItemStack> drops = new ArrayList<org.bukkit.inventory.ItemStack>();
            public org.bukkit.craftbukkit.attribute.CraftAttributeMap craftAttributes;
            public boolean collides = true;
            public boolean canPickUpLoot;
            public org.bukkit.craftbukkit.entity.CraftLivingEntity getBukkitLivingEntity() { return (org.bukkit.craftbukkit.entity.CraftLivingEntity) super.getBukkitEntity(); } // Paper
            public boolean silentDeath = false; // Paper - mark entity as dying silently for cancellable death event

            @Override
            public float getBukkitYaw() {
                return getHeadRotation();
            }
            // CraftBukkit end
            // Spigot start
            public void inactiveTick()
            {
                super.inactiveTick();
                ++this.ticksFarFromPlayer; // Above all the floats
            }
            // Spigot end
        """);
        source.replace("EntityLiving/<init>(EntityTypes<? extends EntityLiving>, World)/call setHealth", """
                // CraftBukkit - setHealth(getMaxHealth()) inlined and simplified to skip the instanceof check for EntityPlayer, as getBukkitEntity() is not initialized in constructor
                this.datawatcher.set(EntityLiving.HEALTH, (float) this.getAttributeInstance(GenericAttributes.MAX_HEALTH).getValue());
        """);
        source.replace("EntityLiving/a(double, boolean, IBlockData, BlockPosition)/call locX", """
                        // CraftBukkit start - visiblity api
                        if (this instanceof EntityPlayer) {
                            ((WorldServer) this.world).sendParticles((EntityPlayer) this, new ParticleParamBlock(Particles.BLOCK, iblockdata), this.locX(), this.locY(), this.locZ(), i, 0.0D, 0.0D, 0.0D, 0.15000000596046448D, false);
                        } else {
                            ((WorldServer) this.world).a(new ParticleParamBlock(Particles.BLOCK, iblockdata), this.locX(), this.locY(), this.locZ(), i, 0.0D, 0.0D, 0.0D, 0.15000000596046448D);
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityLiving/cB()", """
            public boolean canBreatheUnderwater() { return this.cB(); } // Paper - OBFHELPER
        """);
        source.replace("EntityLiving/entityBaseTick()/call c", """
                        if (!this.canBreatheUnderwater() && !MobEffectUtil.c(this) && !flag1) {  // Paper - use OBFHELPER so it can be overridden
        """);
        source.replace("before EntityLiving/cD()/if", "after EntityLiving/cD()/equal_to", """
                if (this.deathTicks >= 20 && !this.dead) { // CraftBukkit - (this.deathTicks == 20) -> (this.deathTicks >= 20 && !this.dead)
        """);
        source.replace("after EntityLiving/a(NBTTagCompound)/modifiers", "after EntityLiving/a(NBTTagCompound)/call setAbsorptionHearts", """
                // Paper start - jvm keeps optimizing the setter
                float absorptionAmount = nbttagcompound.getFloat("AbsorptionAmount");
                if (Float.isNaN(absorptionAmount)) {
                    absorptionAmount = 0;
                }
                this.setAbsorptionHearts(absorptionAmount);
                // Paper end
        """);
        source.insert("before EntityLiving/a(NBTTagCompound)/if [4/10]", """
                // CraftBukkit start
                if (nbttagcompound.hasKey("Bukkit.MaxHealth")) {
                    NBTBase nbtbase = nbttagcompound.get("Bukkit.MaxHealth");
                    if (nbtbase.getTypeId() == 5) {
                        this.getAttributeInstance(GenericAttributes.MAX_HEALTH).setValue(((NBTTagFloat) nbtbase).asDouble());
                    } else if (nbtbase.getTypeId() == 3) {
                        this.getAttributeInstance(GenericAttributes.MAX_HEALTH).setValue(((NBTTagInt) nbtbase).asDouble());
                    }
                }
                // CraftBukkit end

        """);
        source.insert("before EntityLiving/a(NBTTagCompound)/flag", """
                    if (!world.paperConfig.nonPlayerEntitiesOnScoreboards && !(this instanceof EntityHuman)) { scoreboardteam = null; } // Paper
        """);
        source.insert("before EntityLiving/tickPotionEffects()", """
            // CraftBukkit start
            private boolean isTickingEffects = false;
            private List<ProcessableEffect> effectsToProcess = Lists.newArrayList();

            private static class ProcessableEffect {

                private MobEffectList type;
                private MobEffect effect;
                private final EntityPotionEffectEvent.Cause cause;

                private ProcessableEffect(MobEffect effect, EntityPotionEffectEvent.Cause cause) {
                    this.effect = effect;
                    this.cause = cause;
                }

                private ProcessableEffect(MobEffectList type, EntityPotionEffectEvent.Cause cause) {
                    this.type = type;
                    this.cause = cause;
                }
            }
            // CraftBukkit end

        """);
        source.insert("before EntityLiving/tickPotionEffects()/try", """
                isTickingEffects = true; // CraftBukkit
        """);
        source.insert("before EntityLiving/tickPotionEffects()/call remove", """
                                // CraftBukkit start
                                EntityPotionEffectEvent event = CraftEventFactory.callEntityPotionEffectChangeEvent(this, mobeffect, null, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.EXPIRATION);
                                if (event.isCancelled()) {
                                    continue;
                                }
                                // CraftBukkit end
        """);
        source.insert("after EntityLiving/tickPotionEffects()/try", """
                // CraftBukkit start
                isTickingEffects = false;
                for (ProcessableEffect e : effectsToProcess) {
                    if (e.effect != null) {
                        addEffect(e.effect, e.cause);
                    } else {
                        removeEffect(e.type, e.cause);
                    }
                }
                effectsToProcess.clear();
                // CraftBukkit end
        """);
        source.insert("before EntityLiving/removeAllEffects()", """
            // CraftBukkit start
        """);
        source.insert("head EntityLiving/removeAllEffects()", """
                return removeAllEffects(org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }

            public boolean removeAllEffects(EntityPotionEffectEvent.Cause cause) {
                // CraftBukkit end
        """);
        source.replace("EntityLiving/removeAllEffects()/call b", """
                        // CraftBukkit start
                        MobEffect effect = (MobEffect) iterator.next();
                        EntityPotionEffectEvent event = CraftEventFactory.callEntityPotionEffectChangeEvent(this, effect, null, cause, EntityPotionEffectEvent.Action.CLEARED);
                        if (event.isCancelled()) {
                            continue;
                        }
                        this.b(effect);
                        // CraftBukkit end
        """);
        source.insert("before EntityLiving/addEffect(MobEffect)", """
            // CraftBukkit start
        """);
        source.insert("head EntityLiving/addEffect(MobEffect)", """
                return addEffect(mobeffect, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }

            public boolean addEffect(MobEffect mobeffect, EntityPotionEffectEvent.Cause cause) {
                org.spigotmc.AsyncCatcher.catchOp("effect add"); // Spigot
                if (isTickingEffects) {
                    effectsToProcess.add(new ProcessableEffect(mobeffect, cause));
                    return true;
                }
                // CraftBukkit end

        """);
        source.insert("before EntityLiving/addEffect(MobEffect)/equal_to", """
                    // CraftBukkit start
                    boolean override = false;
                    if (mobeffect1 != null) {
                        override = new MobEffect(mobeffect1).b(mobeffect);
                    }

                    EntityPotionEffectEvent event = CraftEventFactory.callEntityPotionEffectChangeEvent(this, mobeffect1, mobeffect, cause, override);
                    if (event.isCancelled()) {
                        return false;
                    }
                    // CraftBukkit end

        """);
        source.replace("EntityLiving/addEffect(MobEffect)/call b", """
                        // CraftBukkit start
                    } else if (event.isOverride()) {
                        mobeffect1.b(mobeffect);
        """);
        source.insert("after EntityLiving/addEffect(MobEffect)/call a [2/2]", """
                        // CraftBukkit end
        """);
        source.insert("before EntityLiving/c(MobEffectList)", """
            // CraftBukkit start
        """);
        source.insert("head EntityLiving/c(MobEffectList)/block", """
                return c(mobeffectlist, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }

            @Nullable
            public MobEffect c(@Nullable MobEffectList mobeffectlist, EntityPotionEffectEvent.Cause cause) {
                if (isTickingEffects) {
                    effectsToProcess.add(new ProcessableEffect(mobeffectlist, cause));
                    return null;
                }

                MobEffect effect = this.effects.get(mobeffectlist);
                if (effect == null) {
                    return null;
                }

                EntityPotionEffectEvent event = CraftEventFactory.callEntityPotionEffectChangeEvent(this, effect, null, cause);
                if (event.isCancelled()) {
                    return null;
                }

        """);
        source.replace("head EntityLiving/removeEffect(MobEffectList)", "after EntityLiving/removeEffect(MobEffectList)/call c", """
                return removeEffect(mobeffectlist, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }

            public boolean removeEffect(MobEffectList mobeffectlist, EntityPotionEffectEvent.Cause cause) {
                MobEffect mobeffect = this.c(mobeffectlist, cause);
                // CraftBukkit end
        """);
        source.insert("before EntityLiving/heal(float)", """
            // CraftBukkit start - Delegate so we can handle providing a reason for health being regained
        """);
        source.insert("head EntityLiving/heal(float)", """
                heal(f, EntityRegainHealthEvent.RegainReason.CUSTOM);
            }

            public void heal(float f, EntityRegainHealthEvent.RegainReason regainReason) {
                // Paper start - Forward
                heal(f, regainReason, false);
            }

            public void heal(float f, EntityRegainHealthEvent.RegainReason regainReason, boolean isFastRegen) {
                // Paper end
        """);
        source.replace("EntityLiving/heal(float)/plus", """
                    EntityRegainHealthEvent event = new EntityRegainHealthEvent(this.getBukkitEntity(), f, regainReason, isFastRegen); // Paper
                    // Suppress during worldgen
                    if (this.valid) {
                        this.world.getServer().getPluginManager().callEvent(event);
                    }

                    if (!event.isCancelled()) {
                        this.setHealth((float) (this.getHealth() + event.getAmount()));
                    }
                    // CraftBukkit end
        """);
        source.insert("head EntityLiving/getHealth()", """
                // CraftBukkit start - Use unscaled health
                if (this instanceof EntityPlayer) {
                    return (float) ((EntityPlayer) this).getBukkitEntity().getHealth();
                }
                // CraftBukkit end
        """);
        source.insert("head EntityLiving/setHealth(float)", """
                // Paper start
                if (Float.isNaN(f)) { f = getMaxHealth(); if (this.valid) {
                    System.err.println("[NAN-HEALTH] " + getName() + " had NaN health set");
                } } // Paper end
                // CraftBukkit start - Handle scaled health
                if (this instanceof EntityPlayer) {
                    org.bukkit.craftbukkit.entity.CraftPlayer player = ((EntityPlayer) this).getBukkitEntity();
                    // Squeeze
                    if (f < 0.0F) {
                        player.setRealHealth(0.0D);
                    } else if (f > player.getMaxHealth()) {
                        player.setRealHealth(player.getMaxHealth());
                    } else {
                        player.setRealHealth(f);
                    }

                    player.updateScaledHealth(false);
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("before EntityLiving/damageEntity(DamageSource, float)/if [3/33]", "head EntityLiving/damageEntity(DamageSource, float)/block [4/42]", """
                } else if (this.dead || this.killed || this.getHealth() <= 0.0F) { // CraftBukkit - Don't allow entities that got set to dead/killed elsewhere to get damaged and die
        """);
        source.replace("EntityLiving/damageEntity(DamageSource, float)/call isEmpty", """
                    // CraftBukkit - Moved into damageEntity0(DamageSource, float)
                    if (false && (damagesource == DamageSource.ANVIL || damagesource == DamageSource.FALLING_BLOCK) && !this.getEquipment(EnumItemSlot.HEAD).isEmpty()) {
        """);
        source.replace("before EntityLiving/damageEntity(DamageSource, float)/flag", "before EntityLiving/damageEntity(DamageSource, float)/f2", """
                    boolean flag = f > 0.0F && this.applyBlockingModifier(damagesource); // Copied from below
        """);
        source.replace("before EntityLiving/damageEntity(DamageSource, float)/call applyBlockingModifier", "before EntityLiving/damageEntity(DamageSource, float)/call damageShield", """
                    // CraftBukkit - Moved into damageEntity0(DamageSource, float)
                    if (false && f > 0.0F && this.applyBlockingModifier(damagesource)) {
        """);
        source.insert("head EntityLiving/damageEntity(DamageSource, float)/block [14/42]", """
                            this.forceExplosionKnockback = true; // CraftBukkit - SPIGOT-949 - for vanilla consistency, cooldown does not prevent explosion knockback
        """);
        source.replace("EntityLiving/damageEntity(DamageSource, float)/minus [1/5]", """
                        // CraftBukkit start
                        if (!this.damageEntity0(damagesource, f - this.lastDamage)) {
                            return false;
                        }
                        // CraftBukkit end
        """);
        source.insert("head EntityLiving/damageEntity(DamageSource, float)/block [15/42]", """
                        // CraftBukkit start
                        if (!this.damageEntity0(damagesource, f)) {
                            return false;
                        }
        """);
        source.replace("after EntityLiving/damageEntity(DamageSource, float)/assignment [9/27]", "before EntityLiving/damageEntity(DamageSource, float)/assignment [10/27]", """
                        // this.damageEntity0(damagesource, f);
                        // CraftBukkit end
        """);
        source.insert("after EntityLiving/damageEntity(DamageSource, float)/if [7/26]", """

                    // CraftBukkit start
                    if (this instanceof EntityAnimal) {
                        ((EntityAnimal) this).resetLove();
                        if (this instanceof EntityTameableAnimal) {
                            ((EntityTameableAnimal) this).getGoalSit().setSitting(false);
                        }
                    }
                    // CraftBukkit end
        """);
        source.insert("before EntityLiving/damageEntity(DamageSource, float)/if [18/33]", """
                        boolean knockbackCancelled = world.paperConfig.disableExplosionKnockback && damagesource.isExplosion() && this instanceof EntityHuman; // Paper - Disable explosion knockback
        """);
        source.insert("before EntityLiving/damageEntity(DamageSource, float)/expression_statement [33/47]", """
                                if (!knockbackCancelled) // Paper - Disable explosion knockback
        """);
        source.insert("before EntityLiving/damageEntity(DamageSource, float)/if [26/33]", """
                        if (knockbackCancelled) this.world.broadcastEntityEffect(this, (byte) 2); // Paper - Disable explosion knockback

        """);
        source.replace("after EntityLiving/damageEntity(DamageSource, float)/call f", "after EntityLiving/damageEntity(DamageSource, float)/soundeffect", """
                            // Paper start - moved into CraftEventFactory event caller for cancellable death event
                            //SoundEffect soundeffect = this.getSoundDeath();
        """);
        source.replace("before EntityLiving/damageEntity(DamageSource, float)/if [28/33]", "after EntityLiving/damageEntity(DamageSource, float)/if [21/26]", """
        //                    if (flag1 && soundeffect != null) {
        //                        this.a(soundeffect, this.getSoundVolume(), this.dn());
        //                    }
                            this.silentDeath = !flag1; // mark entity as dying silently
                            // Paper end
        """);
        source.insert("after EntityLiving/damageEntity(DamageSource, float)/call die", """
                            this.silentDeath = false; // Paper - cancellable death event - reset to default
        """);
        source.insert("before EntityLiving/f(DamageSource)/j", """
                    // CraftBukkit start
                    ItemStack itemstack1 = ItemStack.a;
        """);
        source.replace("after EntityLiving/f(DamageSource)/enumhand", "after EntityLiving/f(DamageSource)/itemstack1", """
                        itemstack1 = this.b(enumhand);
        """);
        source.replace("after EntityLiving/f(DamageSource)/assignment", "before EntityLiving/f(DamageSource)/break", """
                            // itemstack1.subtract(1); // CraftBukkit
        """);
        source.replace("before EntityLiving/f(DamageSource)/if [3/4]", "after EntityLiving/f(DamageSource)/instance_of", """
                    EntityResurrectEvent event = new EntityResurrectEvent((LivingEntity) this.getBukkitEntity());
                    event.setCancelled(itemstack == null);
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        if (!itemstack1.isEmpty()) {
                            itemstack1.subtract(1);
                        }
                        if (itemstack != null && this instanceof EntityPlayer) {
                            // CraftBukkit end
        """);
        source.replace("after EntityLiving/f(DamageSource)/float_literal", "before EntityLiving/f(DamageSource)/call broadcastEntityEffect", """
                        // CraftBukkit start
                        this.removeAllEffects(org.bukkit.event.entity.EntityPotionEffectEvent.Cause.TOTEM);
                        this.addEffect(new MobEffect(MobEffects.REGENERATION, 900, 1), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.TOTEM);
                        this.addEffect(new MobEffect(MobEffects.ABSORBTION, 100, 1), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.TOTEM);
                        // CraftBukkit end
        """);
        source.replace("before EntityLiving/f(DamageSource)/return [2/2]", "tail EntityLiving/f(DamageSource)/block [3/7]", """
                    return !event.isCancelled();
        """);
        source.insert("before EntityLiving/die(DamageSource)/greater_than_equal", """
                    /* // Paper - move down to make death event cancellable
        """);
        source.insert("after EntityLiving/die(DamageSource)/if [4/5]", """
                    */ // Paper
        """);
        source.replace("EntityLiving/die(DamageSource)/call g", """
                    //this.getCombatTracker().g();
        """);
        source.replace("EntityLiving/die(DamageSource)/call d", """
                        org.bukkit.event.entity.EntityDeathEvent deathEvent = this.d(damagesource);
                        if (deathEvent == null || !deathEvent.isCancelled()) {
                            if (this.getKillCount() >= 0 && entityliving != null) {
                                entityliving.runKillTrigger(this, this.getKillCount(), damagesource);
                            }
                            if (entity != null) {
                                entity.onKill(this);
                            }
                            if (this.isSleeping()) {
                                this.entityWakeup();
                            }
                            this.getCombatTracker().reset();
                        } else {
                            this.killed = false;
                            this.setHealth((float) deathEvent.getReviveHealth());
                        }
                        // Paper end

        """);
        source.insert("before EntityLiving/die(DamageSource)/type_cast", """
                    if (this.killed) { // Paper
        """);
        source.insert("after EntityLiving/die(DamageSource)/call setPose", """
                    } // Paper
        """);
        source.replace("EntityLiving/f(EntityLiving)/instance_of", """
                    if (this.killed && entityliving instanceof EntityWither) { // Paper
        """);
        source.replace("before EntityLiving/d(DamageSource)", "head EntityLiving/d(DamageSource)", """
            protected org.bukkit.event.entity.EntityDeathEvent processDeath(DamageSource damagesource) { return d(damagesource); } // Paper - OBFHELPER
            protected org.bukkit.event.entity.EntityDeathEvent d(DamageSource damagesource) { // Paper
        """);
        source.insert("before EntityLiving/d(DamageSource)/conditional_and", """
                this.dropInventory(); // CraftBukkit - from below
                org.bukkit.event.entity.EntityDeathEvent deathEvent; // Paper
        """);
        source.insert("after EntityLiving/d(DamageSource)/call dropDeathLoot", """
                    // CraftBukkit start - Call death event
                    deathEvent = CraftEventFactory.callEntityDeathEvent(this, this.drops); // Paper
                } else {
                    deathEvent = CraftEventFactory.callEntityDeathEvent(this); // Paper
                    // CraftBukkit end
        """);
        source.insert("after EntityLiving/d(DamageSource)/if [2/2]", """
                this.postDeathDropItems(deathEvent); // Paper
                this.drops = new ArrayList<>(); // Paper
        """);
        source.replace("EntityLiving/d(DamageSource)/call dropInventory", """
                // this.dropInventory();// CraftBukkit - moved up
        """);
        source.insert("tail EntityLiving/d(DamageSource)", """
                return deathEvent; // Paper
        """);
        source.insert("head EntityLiving/dropInventory()", """
            protected void postDeathDropItems(org.bukkit.event.entity.EntityDeathEvent event) {} // Paper - method for post death logic that cannot be ran before the event is potentially cancelled

            // CraftBukkit start
            public int getExpReward() {
                if (!this.world.isClientSide && (this.alwaysGivesExp() || this.lastDamageByPlayerTime > 0 && this.isDropExperience() && this.world.getGameRules().getBoolean(GameRules.DO_MOB_LOOT))) {
                    int i = this.getExpValue(this.killer);
                    return i;
                } else {
                    return 0;
                }
            }
            // CraftBukkit end
        """);
        source.replace("head EntityLiving/dropExperience()", "before EntityLiving/dropExperience()/while_loop", """
                // CraftBukkit start - Update getExpReward() above if the removed if() changes!
                if (true) {
                    int i = this.expToDrop;
        """);
        source.replace("EntityLiving/dropExperience()/call locX", """
                        EntityLiving attacker = killer != null ? killer : lastDamager; // Paper
                        this.world.addEntity(new EntityExperienceOrb(this.world, this.locX(), this.locY(), this.locZ(), j, this instanceof EntityPlayer ? org.bukkit.entity.ExperienceOrb.SpawnReason.PLAYER_DEATH : org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, attacker, this)); // Paper
        """);
        source.insert("after EntityLiving/dropExperience()/while_loop", """
                    this.expToDrop = 0;
        """);
        source.insert("after EntityLiving/dropExperience()/if", """
                // CraftBukkit end
        """);
        source.insert("after EntityLiving/a(Entity, float, double, double)/plus", """

                    // Paper start - call EntityKnockbackByEntityEvent
                    Vec3D currentMot = this.getMot();
                    org.bukkit.util.Vector delta = new org.bukkit.util.Vector(currentMot.x - vec3d.x, currentMot.y - vec3d.y, currentMot.z - vec3d.z);
                    // Restore old velocity to be able to access it in the event
                    this.setMot(vec3d);
                    if (entity == null || new com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent((LivingEntity) getBukkitEntity(), entity.getBukkitEntity(), f, delta).callEvent()) {
                        this.setMot(vec3d.x + delta.getX(), vec3d.y + delta.getY(), vec3d.z + delta.getZ());
                    }
                    // Paper end
        """);
        source.insert("before EntityLiving/getSoundDeath()", """
            public final SoundEffect getDeathSoundEffect() { return this.getSoundDeath(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityLiving/b(float, float)/call a", """
                    // CraftBukkit start
                    if (!this.damageEntity(DamageSource.FALL, (float) i)) {
                        return true;
                    }
                    // CraftBukkit end
        """);
        source.replace("after EntityLiving/b(float, float)/call cZ", "after EntityLiving/b(float, float)/type_cast", """
                    // this.damageEntity(DamageSource.FALL, (float) i); // CraftBukkit - moved up
        """);
        source.replace("after EntityLiving/applyArmorModifier(DamageSource, float)/parenthesized", "before EntityLiving/applyArmorModifier(DamageSource, float)/call a", """
                    // this.damageArmor(f); // CraftBukkit - Moved into damageEntity0(DamageSource, float)
        """);
        source.replace("before EntityLiving/applyMagicModifier(DamageSource, float)/not_equal_to", "before EntityLiving/applyMagicModifier(DamageSource, float)/plus", """
                    // CraftBukkit - Moved to damageEntity0(DamageSource, float)
                    if (false && this.hasEffect(MobEffects.RESISTANCE) && damagesource != DamageSource.OUT_OF_WORLD) {
        """);
        source.replace("before EntityLiving/damageEntity0(DamageSource, float)", "after EntityLiving/damageEntity0(DamageSource, float)/f1", """
            // CraftBukkit start
            protected boolean damageEntity0(final DamageSource damagesource, float f) { // void -> boolean, add final
               if (!this.isInvulnerable(damagesource)) {
                    final boolean human = this instanceof EntityHuman;
                    float originalDamage = f;
                    Function<Double, Double> hardHat = new Function<Double, Double>() {
                        @Override
                        public Double apply(Double f) {
                            if ((damagesource == DamageSource.ANVIL || damagesource == DamageSource.FALLING_BLOCK) && !EntityLiving.this.getEquipment(EnumItemSlot.HEAD).isEmpty()) {
                                return -(f - (f * 0.75F));
        """);
        source.replace("before EntityLiving/damageEntity0(DamageSource, float)/call max", "after EntityLiving/damageEntity0(DamageSource, float)/f2", """
                            }
                            return -0.0;
                        }
                    };
                    float hardHatModifier = hardHat.apply((double) f).floatValue();
                    f += hardHatModifier;
        """);
        source.insert("before EntityLiving/damageEntity0(DamageSource, float)/less_than", """
                    Function<Double, Double> blocking = new Function<Double, Double>() {
                        @Override
                        public Double apply(Double f) {
                            return -((EntityLiving.this.applyBlockingModifier(damagesource)) ? f : 0.0);
                        }
                    };
                    float blockingModifier = blocking.apply((double) f).floatValue();
                    f += blockingModifier;

                    Function<Double, Double> armor = new Function<Double, Double>() {
                        @Override
                        public Double apply(Double f) {
                            return -(f - EntityLiving.this.applyArmorModifier(damagesource, f.floatValue()));
                        }
                    };
                    float armorModifier = armor.apply((double) f).floatValue();
                    f += armorModifier;

                    Function<Double, Double> resistance = new Function<Double, Double>() {
                        @Override
                        public Double apply(Double f) {
                            if (!damagesource.isStarvation() && EntityLiving.this.hasEffect(MobEffects.RESISTANCE) && damagesource != DamageSource.OUT_OF_WORLD) {
                                int i = (EntityLiving.this.getEffect(MobEffects.RESISTANCE).getAmplifier() + 1) * 5;
                                int j = 25 - i;
                                float f1 = f.floatValue() * (float) j;
                                return -(f - (f1 / 25.0F));
                            }
                            return -0.0;
                        }
                    };
                    float resistanceModifier = resistance.apply((double) f).floatValue();
                    f += resistanceModifier;

                    Function<Double, Double> magic = new Function<Double, Double>() {
                        @Override
                        public Double apply(Double f) {
                            return -(f - EntityLiving.this.applyMagicModifier(damagesource, f.floatValue()));
                        }
                    };
                    float magicModifier = magic.apply((double) f).floatValue();
                    f += magicModifier;

                    Function<Double, Double> absorption = new Function<Double, Double>() {
                        @Override
                        public Double apply(Double f) {
                            return -(Math.max(f - Math.max(f - EntityLiving.this.getAbsorptionHearts(), 0.0F), 0.0F));
                        }
                    };
                    float absorptionModifier = absorption.apply((double) f).floatValue();

                    EntityDamageEvent event = CraftEventFactory.handleLivingEntityDamageEvent(this, damagesource, originalDamage, hardHatModifier, blockingModifier, armorModifier, resistanceModifier, magicModifier, absorptionModifier, hardHat, blocking, armor, resistance, magic, absorption);
                    if (damagesource.getEntity() instanceof EntityHuman) {
                        // Paper start - PlayerAttackEntityCooldownResetEvent
                        if (damagesource.getEntity() instanceof EntityPlayer) {
                            EntityPlayer player = (EntityPlayer) damagesource.getEntity();
                            if (new com.destroystokyo.paper.event.player.PlayerAttackEntityCooldownResetEvent(player.getBukkitEntity(), this.getBukkitEntity(), player.getCooledAttackStrength(0F)).callEvent()) {
                                player.resetCooldown();
                            }
                        } else {
                            ((EntityHuman) damagesource.getEntity()).resetCooldown();
                        }
                        // Paper end

                    }
                    if (event.isCancelled()) {
                        return false;
                    }

                    f = (float) event.getFinalDamage();

                    // Resistance
                    if (event.getDamage(DamageModifier.RESISTANCE) < 0) {
                        float f3 = (float) -event.getDamage(DamageModifier.RESISTANCE);
                        if (f3 > 0.0F && f3 < 3.4028235E37F) {
                            if (this instanceof EntityPlayer) {
                                ((EntityPlayer) this).a(StatisticList.DAMAGE_RESISTED, Math.round(f3 * 10.0F));
                            } else if (damagesource.getEntity() instanceof EntityPlayer) {
                                ((EntityPlayer) damagesource.getEntity()).a(StatisticList.DAMAGE_DEALT_RESISTED, Math.round(f3 * 10.0F));
                            }
                        }
                    }

                    // Apply damage to helmet
                    if ((damagesource == DamageSource.ANVIL || damagesource == DamageSource.FALLING_BLOCK) && this.getEquipment(EnumItemSlot.HEAD) != null) {
                        this.getEquipment(EnumItemSlot.HEAD).damage((int) (event.getDamage() * 4.0F + this.random.nextFloat() * event.getDamage() * 2.0F), this, (entityliving) -> {
                            entityliving.broadcastItemBreak(EnumItemSlot.HEAD);
                        });
                    }

                    // Apply damage to armor
                    if (!damagesource.ignoresArmor()) {
                        float armorDamage = (float) (event.getDamage() + event.getDamage(DamageModifier.BLOCKING) + event.getDamage(DamageModifier.HARD_HAT));
                        this.damageArmor(armorDamage);
                    }

                    // Apply blocking code // PAIL: steal from above
                    if (event.getDamage(DamageModifier.BLOCKING) < 0) {
                        this.world.broadcastEntityEffect(this, (byte) 29); // SPIGOT-4635 - shield damage sound
                        this.damageShield((float) -event.getDamage(DamageModifier.BLOCKING));
                        Entity entity = damagesource.j();

                        if (entity instanceof EntityLiving) {
                            this.shieldBlock((EntityLiving) entity);
                        }
                    }

                    absorptionModifier = (float) -event.getDamage(DamageModifier.ABSORPTION);
                    this.setAbsorptionHearts(Math.max(this.getAbsorptionHearts() - absorptionModifier, 0.0F));
                    float f2 = absorptionModifier;

                    if (f2 > 0.0F && f2 < 3.4028235E37F && this instanceof EntityHuman) {
                        ((EntityHuman) this).a(StatisticList.DAMAGE_ABSORBED, Math.round(f2 * 10.0F));
                    }
        """);
        source.replace("before EntityLiving/damageEntity0(DamageSource, float)/not_equal_to", "before EntityLiving/damageEntity0(DamageSource, float)/f3", """
                    if (f > 0 || !human) {
                        if (human) {
                            // PAIL: Be sure to drag all this code from the EntityHuman subclass each update.
                            ((EntityHuman) this).applyExhaustion(damagesource.getExhaustionCost());
                            if (f < 3.4028235E37F) {
                                ((EntityHuman) this).a(StatisticList.DAMAGE_TAKEN, Math.round(f * 10.0F));
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("after EntityLiving/damageEntity0(DamageSource, float)/call trackDamage", "tail EntityLiving/damageEntity0(DamageSource, float)/block [4/4]", """
                        // CraftBukkit start
                        if (!human) {
                            this.setAbsorptionHearts(this.getAbsorptionHearts() - f);
                        }

                        return true;
                    } else {
                        // Duplicate triggers if blocking
                        if (event.getDamage(DamageModifier.BLOCKING) < 0) {
                            if (this instanceof EntityPlayer) {
                                CriterionTriggers.h.a((EntityPlayer) this, damagesource, f, originalDamage, true);
                                f2 = (float) -event.getDamage(DamageModifier.BLOCKING);
                                if (f2 > 0.0F && f2 < 3.4028235E37F) {
                                    ((EntityPlayer) this).a(StatisticList.DAMAGE_BLOCKED_BY_SHIELD, Math.round(originalDamage * 10.0F));
                                }
                            }

                            if (damagesource.getEntity() instanceof EntityPlayer) {
                                CriterionTriggers.g.a((EntityPlayer) damagesource.getEntity(), this, damagesource, f, originalDamage, true);
                            }

                            return false;
                        } else {
                            return originalDamage > 0;
                        }
                        // CraftBukkit end
        """);
        source.insert("tail EntityLiving/damageEntity0(DamageSource, float)", """
                return false; // CraftBukkit
        """);
        source.insert("after EntityLiving/getAttributeMap()/assignment", """
                    this.craftAttributes = new CraftAttributeMap(attributeMap); // CraftBukkit
        """);
        source.insert("before EntityLiving/b(EnumHand)", """
            public ItemStack getItemInHand(EnumHand enumhand) { return this.b(enumhand); } // Paper - OBFHELPER
        """);
        source.insert("before EntityLiving/getSoundVolume()", """
            public final float getDeathSoundVolume() { return this.getSoundVolume(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityLiving/dn()", """
            public float getSoundPitch() { return dn();} // Paper - OBFHELPER
        """);
        source.insert("before EntityLiving/e(Vec3D)/call setFlag", """
                            if (getFlag(7) && !CraftEventFactory.callToggleGlideEvent(this, false).isCancelled()) // CraftBukkit
        """);
        source.replace("before EntityLiving/tick()/array_type", "after EntityLiving/tick()/for_loop", """
                    updateEntityEquipment(); // Paper - split into own method
        """);
        source.insert("after EntityLiving/tick()/if [20/20]", """
            }
        """);
        source.insert("tail EntityLiving/tick()", """
            // Paper start - split into own method from above
            public void updateEntityEquipment() {
                EnumItemSlot[] aenumitemslot = EnumItemSlot.values();
                int k = aenumitemslot.length;
                for (int l = 0; l < k; ++l) {
                    EnumItemSlot enumitemslot = aenumitemslot[l];
                    ItemStack itemstack;

                    switch (enumitemslot.a()) {
                        case HAND:
                            itemstack = (ItemStack) this.bu.get(enumitemslot.b());
                            break;
                        case ARMOR:
                            itemstack = (ItemStack) this.bv.get(enumitemslot.b());
                            break;
                        default:
                            continue;
                    }

                    ItemStack itemstack1 = this.getEquipment(enumitemslot);

                    if (!ItemStack.matches(itemstack1, itemstack)) {
                        // Paper start - PlayerArmorChangeEvent
                        if (this instanceof EntityPlayer && enumitemslot.getType() == EnumItemSlot.Function.ARMOR) {
                            final org.bukkit.inventory.ItemStack oldItem = CraftItemStack.asBukkitCopy(itemstack);
                            final org.bukkit.inventory.ItemStack newItem = CraftItemStack.asBukkitCopy(itemstack1);
                            new PlayerArmorChangeEvent((Player) this.getBukkitEntity(), PlayerArmorChangeEvent.SlotType.valueOf(enumitemslot.name()), oldItem, newItem).callEvent();
                        }
                        // Paper end
                        ((WorldServer) this.world).getChunkProvider().broadcast(this, new PacketPlayOutEntityEquipment(this.getId(), enumitemslot, itemstack1));
                        if (!itemstack.isEmpty()) {
                            this.getAttributeMap().a(itemstack.a(enumitemslot));
                        }

                        if (!itemstack1.isEmpty()) {
                            this.getAttributeMap().b(itemstack1.a(enumitemslot));
                        }

                        switch (enumitemslot.a()) {
                            case HAND:
                                this.bu.set(enumitemslot.b(), itemstack1.cloneItemStack());
                                break;
                            case ARMOR:
                                this.bv.set(enumitemslot.b(), itemstack1.cloneItemStack());
                        }
                    }
                }
        """);
        source.insert("after EntityLiving/movementTick()/equal_to", """
                        if (new com.destroystokyo.paper.event.entity.EntityJumpEvent(getBukkitLivingEntity()).callEvent()) { // Paper
        """);
        source.insert("tail EntityLiving/movementTick()/block [15/17]", """
                        } else { this.setJumping(false); } // Paper - setJumping(false) stops a potential loop
        """);
        source.insert("before EntityLiving/n()/call setFlag", """
                    if (flag != this.getFlag(7) && !CraftEventFactory.callToggleGlideEvent(this, flag).isCancelled()) // CraftBukkit
        """);
        source.insert("head EntityLiving/collideNearby()", """
                // Paper - start don't run getEntities if we're not going to use its result
                int i = this.world.getGameRules().getInt(GameRules.MAX_ENTITY_CRAMMING);
                if (i <= 0 && world.paperConfig.maxCollisionsPerEntity <= 0) {
                    return;
                }
                // Paper - end don't run getEntities if we're not going to use its result
        """);
        source.replace("EntityLiving/collideNearby()/i", """
                    // Paper - move up
        """);
        source.replace("before EntityLiving/collideNearby()/block [7/7]", "before EntityLiving/collideNearby()/entity", """
                    numCollisions = Math.max(0, numCollisions - world.paperConfig.maxCollisionsPerEntity); // Paper
                    for (j = 0; j < list.size() && numCollisions < world.paperConfig.maxCollisionsPerEntity; ++j) { // Paper
        """);
        source.insert("after EntityLiving/collideNearby()/entity", """
                        entity.numCollisions++; // Paper
                        numCollisions++; // Paper
        """);
        source.replace("before EntityLiving/stopRiding()", "before EntityLiving/stopRiding()/entity", """
            // Paper start
            @Override public void stopRiding() { stopRiding(false); }
            @Override public void stopRiding(boolean suppressCancellation) {
                // Paper end
        """);
        source.replace("before EntityLiving/stopRiding()/call stopRiding", "before EntityLiving/stopRiding()/if", """
                super.stopRiding(suppressCancellation); // Paper - suppress
        """);
        source.insert("head EntityLiving/hasLineOfSight(Entity)", """
                if (this.world != entity.world) return false; // CraftBukkit - SPIGOT-5675, SPIGOT-5798, MC-149563
        """);
        source.replace("head EntityLiving/isInteractable()/block", "tail EntityLiving/isInteractable()", """
                return !this.dead && this.collides; // CraftBukkit
        """);
        source.replace("head EntityLiving/isCollidable()/block", "tail EntityLiving/isCollidable()", """
                return this.isAlive() && !this.isClimbing() && this.collides; // CraftBukkit
        """);
        source.replace("head EntityLiving/setAbsorptionHearts(float)", "after EntityLiving/setAbsorptionHearts(float)/less_than", """
                if (f < 0.0F || Float.isNaN(f)) { // Paper
        """);
        source.insert("before EntityLiving/o()", """
            // Paper start - lag compensate eating
            protected long eatStartTime;
            protected int totalEatTimeTicks;
            // Paper end
        """);
        source.replace("EntityLiving/o()/call m", """

                        // Paper start - lag compensate eating
                        // we add 1 to the expected time to avoid lag compensating when we should not
                        boolean shouldLagCompensate
                            = this.activeItem.getItem().isFood() && this.eatStartTime != -1 && (System.nanoTime() - this.eatStartTime) > ((1 + this.totalEatTimeTicks) * 50 * (1000 * 1000));
                        if ((--this.bl == 0 || shouldLagCompensate) && !this.world.isClientSide && !this.activeItem.m()) {
                            this.setEatTimeTicks(0);
                            // Paper end
        """);
        source.replace("before EntityLiving/c(EnumHand)", "head EntityLiving/c(EnumHand)", """
            // Paper start -- OBFHELPER and forwarder to method with forceUpdate parameter
            public void c(EnumHand enumhand) { this.updateActiveItem(enumhand, false); }
            public void updateActiveItem(EnumHand enumhand, boolean forceUpdate) {
            // Paper end
        """);
        source.replace("EntityLiving/c(EnumHand)/call isEmpty", """
                if (!itemstack.isEmpty() && !this.isHandRaised() || forceUpdate) { // Paper use override flag
        """);
        source.replace("EntityLiving/c(EnumHand)/call k", """
                    // Paper start - lag compensate eating
                    this.bl = this.totalEatTimeTicks = itemstack.k();
                    this.eatStartTime = System.nanoTime();
                    // Paper end
        """);
        source.replace("EntityLiving/a(DataWatcherObject<?>)/int_literal", """
                        // Paper start - lag compensate eating
                        this.bl = this.totalEatTimeTicks = 0;
                        this.eatStartTime = -1L;
                        // Paper end
        """);
        source.insert("after EntityLiving/q()/call isEmpty", """
                        this.updateActiveItem(this.getRaisedHand(), true); // Paper
        """);
        source.replace("EntityLiving/q()/call a", """
                        // CraftBukkit start - fire PlayerItemConsumeEvent
                        ItemStack itemstack;
                        PlayerItemConsumeEvent event = null; // Paper
                        if (this instanceof EntityPlayer) {
                            org.bukkit.inventory.ItemStack craftItem = CraftItemStack.asBukkitCopy(this.activeItem);
                            event = new PlayerItemConsumeEvent((Player) this.getBukkitEntity(), craftItem); // Paper
                            world.getServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                // Update client
                                ((EntityPlayer) this).getBukkitEntity().updateInventory();
                                ((EntityPlayer) this).getBukkitEntity().updateScaledHealth();
                                return;
                            }

                            itemstack = (craftItem.equals(event.getItem())) ? this.activeItem.a(this.world, this) : CraftItemStack.asNMSCopy(event.getItem()).a(world, this);
                        } else {
                            itemstack = this.activeItem.a(this.world, this);
                        }

                        // Paper start - save the default replacement item and change it if necessary
                        final ItemStack defaultReplacement = itemstack;
                        if (event != null && event.getReplacement() != null) {
                            itemstack = CraftItemStack.asNMSCopy(event.getReplacement());
                        }
                        // Paper end
                        this.a(this.getRaisedHand(), itemstack);
                        // CraftBukkit end
        """);
        source.insert("after EntityLiving/q()/call dH", """
                        // Paper start
                        if (this instanceof EntityPlayer) {
                            ((EntityPlayer) this).getBukkitEntity().updateInventory();
                        }
                        // Paper end
        """);
        source.insert("before EntityLiving/dE()", """
            public int getItemUseRemainingTime() { return this.dE(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityLiving/dF()", """
            public int getHandRaisedTime() { return this.dF(); } // Paper - OBFHELPER
        """);
        source.replace("after EntityLiving/dH()/access a", "tail EntityLiving/dH()", """
                // Paper start - lag compensate eating
                this.bl = this.totalEatTimeTicks = 0;
                this.eatStartTime = -1L;
                // Paper end
        """);
        source.replace("EntityLiving/isBlocking()/minus", """
                    return item.e_(this.activeItem) != EnumAnimation.BLOCK ? false : item.f_(this.activeItem) - this.bl >= getShieldBlockingDelay(); // Paper - shieldBlockingDelay
        """);
        source.replace("head EntityLiving/a(double, double, double, boolean)/block [6/11]", "tail EntityLiving/a(double, double, double, boolean)/block [7/11]", """
                        // CraftBukkit start - Teleport event
                        // this.enderTeleportTo(d0, d6, d2);
                        EntityTeleportEvent teleport = new EntityTeleportEvent(this.getBukkitEntity(), new Location(this.world.getWorld(), d3, d4, d5), new Location(this.world.getWorld(), d0, d6, d2));
                        this.world.getServer().getPluginManager().callEvent(teleport);
                        if (!teleport.isCancelled()) {
                            Location to = teleport.getTo();
                            this.enderTeleportTo(to.getX(), to.getY(), to.getZ());
                            if (world.getCubes(this) && !world.containsLiquid(this.getBoundingBox())) {
                                flag1 = true;
                            }
        """);
        source.insert("after EntityLiving/a(double, double, double, boolean)/if [4/7]", """
                        // CraftBukkit end
        """);
        source.replace("head EntityLiving/entityWakeup()", "before EntityLiving/entityWakeup()/world", """
                Optional<BlockPosition> optional = this.getBedPosition(); // CraftBukkit - decompile error
        """);
        source.replace("after EntityLiving/a(ItemStack, World, EntityLiving)/less_than", "after EntityLiving/a(ItemStack, World, EntityLiving)/new MobEffect", """
                            entityliving.addEffect(new MobEffect((MobEffect) pair.getLeft()), EntityPotionEffectEvent.Cause.FOOD); // CraftBukkit
        """);
        source.insert("tail EntityLiving", """
            // Paper start
            public MovingObjectPosition getRayTrace(int maxDistance) {
                return getRayTrace(maxDistance, RayTrace.FluidCollisionOption.NONE);
            }

            public MovingObjectPosition getRayTrace(int maxDistance, RayTrace.FluidCollisionOption fluidCollisionOption) {
                if (maxDistance < 1 || maxDistance > 120) {
                    throw new IllegalArgumentException("maxDistance must be between 1-120");
                }

                Vec3D start = new Vec3D(locX(), locY() + getHeadHeight(), locZ());
                org.bukkit.util.Vector dir = getBukkitEntity().getLocation().getDirection().multiply(maxDistance);
                Vec3D end = new Vec3D(start.x + dir.getX(), start.y + dir.getY(), start.z + dir.getZ());
                RayTrace raytrace = new RayTrace(start, end, RayTrace.BlockCollisionOption.OUTLINE, fluidCollisionOption, this);

                return world.rayTrace(raytrace);
            }

            public MovingObjectPositionEntity getTargetEntity(int maxDistance) {
                if (maxDistance < 1 || maxDistance > 120) {
                    throw new IllegalArgumentException("maxDistance must be between 1-120");
                }

                Vec3D start = this.getEyePosition(1.0F);
                Vec3D direction = this.getLookDirection();
                Vec3D end = start.add(direction.x * maxDistance, direction.y * maxDistance, direction.z * maxDistance);

                List<Entity> entityList = world.getEntities(this, getBoundingBox().expand(direction.x * maxDistance, direction.y * maxDistance, direction.z * maxDistance).grow(1.0D, 1.0D, 1.0D), IEntitySelector.notSpectator().and(Entity::isInteractable));

                double distance = 0.0D;
                MovingObjectPositionEntity result = null;

                for (Entity entity : entityList) {
                    AxisAlignedBB aabb = entity.getBoundingBox().grow((double) entity.getCollisionBorderSize());
                    Optional<Vec3D> rayTraceResult = aabb.calculateIntercept(start, end);

                    if (rayTraceResult.isPresent()) {
                        Vec3D rayTrace = rayTraceResult.get();
                        double distanceTo = start.distanceSquared(rayTrace);
                        if (distanceTo < distance || distance == 0.0D) {
                            result = new MovingObjectPositionEntity(entity, rayTrace);
                            distance = distanceTo;
                        }
                    }
                }

                return result;
            }

            public int shieldBlockingDelay = world.paperConfig.shieldBlockingDelay;

            public int getShieldBlockingDelay() {
                return shieldBlockingDelay;
            }

            public void setShieldBlockingDelay(int shieldBlockingDelay) {
                this.shieldBlockingDelay = shieldBlockingDelay;
            }
            // Paper end
        """);
    }
}
