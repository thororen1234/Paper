package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLiving implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access base", """
        import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;
        """);
        source.insert("after access Maps", """

        import java.util.Arrays;
        """);
        source.insert("after access Logger", """

        // CraftBukkit start
        import java.util.ArrayList;
        import java.util.stream.Collectors;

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
        source.replace("after EntityLiving/killer", "after EntityLiving/killed", """
            public int lastDamageByPlayerTime; // Paper - public
            protected boolean killed; protected void setDying(boolean dying) { this.killed = dying; } protected boolean isDying() { return this.killed; } // Paper - OBFHELPER
        """);
        source.replace("after EntityLiving/bd", "after EntityLiving/be", """
            protected int be; protected int getKillCount() { return this.be; } // Paper - OBFHELPER
        """);
        source.replace("after EntityLiving/bK", "before EntityLiving/bu", """
            public ItemStack activeItem; // Paper - public
        """);
        source.insert("after EntityLiving/bP", """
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
        source.replace("EntityLiving/<init>(EntityTypes<?>, World)/call setHealth", """
                // CraftBukkit - setHealth(getMaxHealth()) inlined and simplified to skip the instanceof check for EntityPlayer, as getBukkitEntity() is not initialized in constructor
                this.datawatcher.set(EntityLiving.HEALTH, (float) this.getAttributeInstance(GenericAttributes.maxHealth).getValue());
        """);
        source.replace("EntityLiving/a(double, boolean, IBlockData, BlockPosition)/new ParticleParamBlock", """
                        // CraftBukkit start - visiblity api
                        if (this instanceof EntityPlayer) {
                            ((WorldServer) this.world).sendParticles((EntityPlayer) this, new ParticleParamBlock(Particles.d, iblockdata), this.locX, this.locY, this.locZ, i, 0.0D, 0.0D, 0.0D, 0.15000000596046448D, false);
                        } else {
                            ((WorldServer) this.world).a(new ParticleParamBlock(Particles.d, iblockdata), this.locX, this.locY, this.locZ, i, 0.0D, 0.0D, 0.0D, 0.15000000596046448D);
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityLiving/ca()", """
            public boolean canBreatheUnderwater() { return this.ca(); } // Paper - OBFHELPER
        """);
        source.replace("EntityLiving/W()/call c", """
                        if (!this.canBreatheUnderwater() && !MobEffectUtil.c(this) && !flag1) { // Paper - use OBFHELPER so it can be overridden
        """);
        source.insert("before EntityLiving/b(BlockPosition)", """
            // CraftBukkit start
            public int getExpReward() {
                int exp = this.getExpValue(this.killer);

                if (!this.world.isClientSide && (this.lastDamageByPlayerTime > 0 || this.alwaysGivesExp()) && this.isDropExperience() && this.world.getGameRules().getBoolean("doMobLoot")) {
                    return exp;
                } else {
                    return 0;
                }
            }
            // CraftBukkit end

        """);
        source.replace("before EntityLiving/cb()/equal_to", "before EntityLiving/cb()/i", """
                if (this.deathTicks >= 20 && !this.dead) { // CraftBukkit - (this.deathTicks == 20) -> (this.deathTicks >= 20 && !this.dead)
        """);
        source.replace("before EntityLiving/cb()/conditional_or", "after EntityLiving/cb()/call getExpValue", """
                    // CraftBukkit start - Update getExpReward() above if the removed if() changes!
                    i = this.expToDrop;
                    while (i > 0) {
                        int j = EntityExperienceOrb.getOrbValue(i);
        """);
        source.replace("EntityLiving/cb()/while_loop", """
                        i -= j;
                        EntityLiving attacker = killer != null ? killer : lastDamager; // Paper
                        this.world.addEntity(new EntityExperienceOrb(this.world, this.locX, this.locY, this.locZ, j, this instanceof EntityPlayer ? org.bukkit.entity.ExperienceOrb.SpawnReason.PLAYER_DEATH : org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, attacker, this)); // Paper
        """);
        source.insert("after EntityLiving/cb()/if [2/2]", """
                    this.expToDrop = 0;
                    // CraftBukkit end
        """);
        source.replace("head EntityLiving/a(NBTTagCompound)", "after EntityLiving/a(NBTTagCompound)/call setAbsorptionHearts", """
                // Paper start - jvm keeps optimizing the setter
                float absorptionAmount = nbttagcompound.getFloat("AbsorptionAmount");
                if (Float.isNaN(absorptionAmount)) {
                    absorptionAmount = 0;
                }
                this.setAbsorptionHearts(absorptionAmount);
                // Paper end
        """);
        source.insert("before EntityLiving/a(NBTTagCompound)/if [4/7]", """
                // CraftBukkit start
                if (nbttagcompound.hasKey("Bukkit.MaxHealth")) {
                    NBTBase nbtbase = nbttagcompound.get("Bukkit.MaxHealth");
                    if (nbtbase.getTypeId() == 5) {
                        this.getAttributeInstance(GenericAttributes.maxHealth).setValue(((NBTTagFloat) nbtbase).asDouble());
                    } else if (nbtbase.getTypeId() == 3) {
                        this.getAttributeInstance(GenericAttributes.maxHealth).setValue(((NBTTagInt) nbtbase).asDouble());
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
                org.spigotmc.AsyncCatcher.catchOp( "effect add"); // Spigot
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
                        override = new MobEffect(mobeffect1).a(mobeffect);
                    }

                    EntityPotionEffectEvent event = CraftEventFactory.callEntityPotionEffectChangeEvent(this, mobeffect1, mobeffect, cause, override);
                    if (event.isCancelled()) {
                        return false;
                    }
                    // CraftBukkit end

        """);
        source.replace("before EntityLiving/addEffect(MobEffect)/if [3/3]", "head EntityLiving/addEffect(MobEffect)/block [5/6]", """
                        // CraftBukkit start
                    } else if (event.isOverride()) {
                        mobeffect1.a(mobeffect);
        """);
        source.insert("after EntityLiving/addEffect(MobEffect)/call a [3/3]", """
                        // CraftBukkit end
        """);
        source.insert("after EntityLiving/cp()", """
        \s\s\s\s
            // CraftBukkit start
            @Nullable
            public MobEffect c(@Nullable MobEffectList mobeffectlist) {
                return c(mobeffectlist, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }
        """);
        source.replace("head EntityLiving/c(MobEffectList)", "head EntityLiving/c(MobEffectList)/block", """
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
                    EntityRegainHealthEvent event = new EntityRegainHealthEvent(this.getBukkitEntity(), f, regainReason, isFastRegen); // Paper - Add isFastRegen
                    this.world.getServer().getPluginManager().callEvent(event);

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
        source.replace("before EntityLiving/damageEntity(DamageSource, float)/if [3/30]", "head EntityLiving/damageEntity(DamageSource, float)/block [4/37]", """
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
        source.insert("head EntityLiving/damageEntity(DamageSource, float)/block [12/37]", """
                            this.forceExplosionKnockback = true; // CraftBukkit - SPIGOT-949 - for vanilla consistency, cooldown does not prevent explosion knockback
        """);
        source.replace("EntityLiving/damageEntity(DamageSource, float)/minus [1/5]", """
                        // CraftBukkit start
                        if (!this.damageEntity0(damagesource, f - this.lastDamage)) {
                            return false;
                        }
                        // CraftBukkit end
        """);
        source.insert("head EntityLiving/damageEntity(DamageSource, float)/block [13/37]", """
                        // CraftBukkit start
                        if (!this.damageEntity0(damagesource, f)) {
                            return false;
                        }
        """);
        source.replace("after EntityLiving/damageEntity(DamageSource, float)/assignment [9/25]", "before EntityLiving/damageEntity(DamageSource, float)/assignment [10/25]", """
                        // this.damageEntity0(damagesource, f);
                        // CraftBukkit end
        """);
        source.insert("after EntityLiving/damageEntity(DamageSource, float)/if [6/24]", """

                    // CraftBukkit start
                    if (this instanceof EntityAnimal) {
                        ((EntityAnimal) this).resetLove();
                        if (this instanceof EntityTameableAnimal) {
                            ((EntityTameableAnimal) this).getGoalSit().setSitting(false);
                        }
                    }
                    // CraftBukkit end
        """);
        source.insert("before EntityLiving/damageEntity(DamageSource, float)/if [16/30]", """
                        boolean knockbackCancelled = world.paperConfig.disableExplosionKnockback && damagesource.isExplosion() && this instanceof EntityHuman; // Paper - Disable explosion knockback
        """);
        source.insert("before EntityLiving/damageEntity(DamageSource, float)/expression_statement [29/43]", """
                                if (!knockbackCancelled) // Paper - Disable explosion knockback
        """);
        source.insert("before EntityLiving/damageEntity(DamageSource, float)/if [23/30]", """
                        if (knockbackCancelled) this.world.broadcastEntityEffect(this, (byte) 2); // Paper - Disable explosion knockback

        """);
        source.replace("after EntityLiving/damageEntity(DamageSource, float)/call e", "after EntityLiving/damageEntity(DamageSource, float)/call cs", """
                            // Paper start - moved into CraftEventFactory event caller for cancellable death event
                            //SoundEffect soundeffect = this.cs();
        """);
        source.replace("before EntityLiving/damageEntity(DamageSource, float)/if [25/30]", "after EntityLiving/damageEntity(DamageSource, float)/if [19/24]", """
                            //if (flag1 && soundeffect != null) {
                            //    this.a(soundeffect, this.cD(), this.cE());
                            //}
                            this.silentDeath = !flag1; // mark entity as dying silently
                            // Paper end
        """);
        source.insert("after EntityLiving/damageEntity(DamageSource, float)/call die", """
                            this.silentDeath = false; // Paper - cancellable death event - reset to default
        """);
        source.insert("before EntityLiving/e(DamageSource)/j", """
                    // CraftBukkit start
                    ItemStack itemstack1 = ItemStack.a;
        """);
        source.replace("after EntityLiving/e(DamageSource)/enumhand", "after EntityLiving/e(DamageSource)/itemstack1", """
                        itemstack1 = this.b(enumhand);
        """);
        source.replace("after EntityLiving/e(DamageSource)/assignment", "before EntityLiving/e(DamageSource)/break", """
                            // itemstack1.subtract(1); // CraftBukkit
        """);
        source.replace("before EntityLiving/e(DamageSource)/if [3/4]", "after EntityLiving/e(DamageSource)/instance_of", """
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
        source.replace("after EntityLiving/e(DamageSource)/float_literal", "before EntityLiving/e(DamageSource)/call broadcastEntityEffect", """
                        // CraftBukkit start
                        this.removeAllEffects(org.bukkit.event.entity.EntityPotionEffectEvent.Cause.TOTEM);
                        this.addEffect(new MobEffect(MobEffects.REGENERATION, 900, 1), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.TOTEM);
                        this.addEffect(new MobEffect(MobEffects.ABSORBTION, 100, 1), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.TOTEM);
                        // CraftBukkit end
        """);
        source.replace("before EntityLiving/e(DamageSource)/return [2/2]", "tail EntityLiving/e(DamageSource)/block [3/7]", """
                    return !event.isCancelled();
        """);
        source.replace("before EntityLiving/die(DamageSource)/greater_than_equal", "after EntityLiving/die(DamageSource)/if [2/6]", """
                    // Paper start - move down to make death event cancellable
                    //if (this.be >= 0 && entityliving != null) {
                    //    entityliving.a(this, this.be, damagesource);
                    //}
        """);
        source.replace("EntityLiving/die(DamageSource)/if [3/6]", """
                    //if (entity != null) {
                    //    entity.b(this);
                    //}
        """);
        source.replace("after EntityLiving/die(DamageSource)/boolean_literal", "after EntityLiving/die(DamageSource)/call getCombatTracker", """
                    //this.getCombatTracker().g();

                    org.bukkit.event.entity.EntityDeathEvent deathEvent = null;
                    // Paper end
        """);
        source.insert("after EntityLiving/die(DamageSource)/use flag", """
                            // CraftBukkit start - Call death event
                            deathEvent = CraftEventFactory.callEntityDeathEvent(this, this.drops); // Paper - cancellable death event
                            this.drops = new ArrayList<org.bukkit.inventory.ItemStack>();
                        } else {
                            deathEvent = CraftEventFactory.callEntityDeathEvent(this); // Paper - cancellable death event
                            // CraftBukkit end
        """);
        source.replace("EntityLiving/die(DamageSource)/call broadcastEntityEffect", """
                    // Paper start - cancellable death event
                    if (deathEvent == null || !deathEvent.isCancelled()) {
                        // triggers and stats got moved down
                        if (this.getKillCount() >= 0 && entityliving != null) {
                            entityliving.runKillTrigger(this, this.getKillCount(), damagesource);
                        }

                        if (entity != null) {
                            entity.onKill(this);
                        }

                        this.getCombatTracker().reset();
                        this.setDying(true);
                        this.world.broadcastEntityEffect(this, (byte) 3);
                    } else {
                        this.setDying(false); // Paper - reset if cancelled
                        this.setHealth((float) deathEvent.getReviveHealth());
                    }
                    // Paper end
        """);
        source.insert("before EntityLiving/a(Entity, float, double, double)/double_literal [1/5]", """
                    // Paper start - preserve old velocity
                    double oldMotX = this.motX;
                    double oldMotY = this.motY;
                    double oldMotZ = this.motZ;
                    // Paper end

        """);
        source.insert("tail EntityLiving/a(Entity, float, double, double)/block [2/4]", """
                    // Paper start - call EntityKnockbackByEntityEvent
                    org.bukkit.util.Vector delta = new org.bukkit.util.Vector(this.motX - oldMotX, this.motY - oldMotY, this.motZ - oldMotZ);
                    // Restore old velocity to be able to access it in the event
                    this.motX = oldMotX;
                    this.motY = oldMotY;
                    this.motZ = oldMotZ;
                    if (entity == null || new com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent((LivingEntity) getBukkitEntity(), entity.getBukkitEntity(), f, delta).callEvent()) {
                        this.motX += delta.getX();
                        this.motY += delta.getY();
                        this.motZ += delta.getZ();
                    }
                    // Paper end
        """);
        source.insert("before EntityLiving/cs()", """
            @Nullable public SoundEffect getDeathSoundEffect() { return cs();} // Paper - OBFHELPER
        """);
        source.insert("before EntityLiving/c(float, float)/call m", """
                    // CraftBukkit start
                    if (!this.damageEntity(DamageSource.FALL, (float) i)) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("after EntityLiving/c(float, float)/call m", "before EntityLiving/c(float, float)/j", """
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
                        this.getEquipment(EnumItemSlot.HEAD).damage((int) (event.getDamage() * 4.0F + this.random.nextFloat() * event.getDamage() * 2.0F), this);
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
                            this.c((EntityLiving) entity);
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
        source.insert("before EntityLiving/cD()", """
            public float getDeathSoundVolume() { return cD();} // Paper - OBFHELPER
        """);
        source.insert("before EntityLiving/cE()", """
            public float getDeathSoundPitch() { return cE();} // Paper - OBFHELPER
        """);
        source.insert("before EntityLiving/a(float, float, float)/call setFlag", """
                            if (getFlag(7) && !CraftEventFactory.callToggleGlideEvent(this, false).isCancelled()) // CraftBukkit
        """);
        source.replace("before EntityLiving/tick()/array_type", "after EntityLiving/tick()/for_loop", """
                    updateEntityEquipment(); // Paper - split into own method
        """);
        source.insert("after EntityLiving/tick()/if [15/15]", """
            }
        """);
        source.insert("tail EntityLiving/tick()", """
            // Paper start - split into own method from above
            public void updateEntityEquipment() {
                EnumItemSlot[] aenumitemslot = EnumItemSlot.values();
                int j = aenumitemslot.length;

                for (int k = 0; k < j; ++k) {
                    EnumItemSlot enumitemslot = aenumitemslot[k];
                    ItemStack itemstack;

                    switch (enumitemslot.a()) {
                        case HAND:
                            itemstack = (ItemStack) this.bB.get(enumitemslot.b());
                            break;
                        case ARMOR:
                            itemstack = (ItemStack) this.bC.get(enumitemslot.b());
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
                        ((WorldServer) this.world).getTracker().a((Entity) this, (Packet) (new PacketPlayOutEntityEquipment(this.getId(), enumitemslot, itemstack1)));
                        if (!itemstack.isEmpty()) {
                            this.getAttributeMap().a(itemstack.a(enumitemslot));
                        }

                        if (!itemstack1.isEmpty()) {
                            this.getAttributeMap().b(itemstack1.a(enumitemslot));
                        }

                        switch (enumitemslot.a()) {
                            case HAND:
                                this.bB.set(enumitemslot.b(), itemstack1.isEmpty() ? ItemStack.a : itemstack1.cloneItemStack());
                                break;
                            case ARMOR:
                                this.bC.set(enumitemslot.b(), itemstack1.isEmpty() ? ItemStack.a : itemstack1.cloneItemStack());
                        }
                    }
                }
        """);
        source.insert("after EntityLiving/tick()", """
            // Paper end
        """);
        source.insert("before EntityLiving/n()/call setFlag", """
                    if (flag != this.getFlag(7) && !CraftEventFactory.callToggleGlideEvent(this, flag).isCancelled()) // CraftBukkit
        """);
        source.replace("before EntityLiving/cN()/block [7/7]", "before EntityLiving/cN()/entity", """
                    numCollisions = Math.max(0, numCollisions - world.paperConfig.maxCollisionsPerEntity); // Paper
                    for (j = 0; j < list.size() && numCollisions < world.paperConfig.maxCollisionsPerEntity; ++j) { // Paper
        """);
        source.insert("after EntityLiving/cN()/entity", """
                        entity.numCollisions++; // Paper
                        numCollisions++; // Paper
        """);
        source.replace("before EntityLiving/stopRiding()", "head EntityLiving/stopRiding()", """
            // Paper start
            public void stopRiding() { stopRiding(false); }
            public void stopRiding(boolean suppressCancellation) {
                // Paper end
        """);
        source.replace("before EntityLiving/stopRiding()/call stopRiding", "before EntityLiving/stopRiding()/if", """
                super.stopRiding(suppressCancellation); // Paper - suppress
        """);
        source.replace("head EntityLiving/isInteractable()", "tail EntityLiving/isInteractable()", """
                return !this.dead && this.collides; // CraftBukkit
        """);
        source.replace("head EntityLiving/isCollidable()", "tail EntityLiving/isCollidable()", """
                return this.isAlive() && !this.z_() && this.collides; // CraftBukkit
        """);
        source.replace("head EntityLiving/setAbsorptionHearts(float)", "after EntityLiving/setAbsorptionHearts(float)/less_than", """
                if (f < 0.0F || Float.isNaN(f)) { // Paper
        """);
        source.insert("before EntityLiving/q()/call b", """
                    PlayerItemConsumeEvent event = null; // Paper
        """);
        source.replace("after EntityLiving/q()/call b", "after EntityLiving/q()/call a", """
                    // CraftBukkit start - fire PlayerItemConsumeEvent
                    ItemStack itemstack;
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
                    this.a(this.cU(), itemstack);
                    // CraftBukkit end
        """);
        source.insert("after EntityLiving/q()/call da", """
                    // Paper start - if the replacement is anything but the default, update the client inventory
                    if (this instanceof EntityPlayer && !com.google.common.base.Objects.equal(defaultReplacement, itemstack)) {
                        ((EntityPlayer) this).getBukkitEntity().updateInventory();
                    }
                    // Paper end
        """);
        source.insert("before EntityLiving/cX()", """
            public int getItemUseRemainingTime() { return cX(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityLiving/cY()", """
            public int getHandRaisedTime() { return cY(); } // Paper - OBFHELPER
        """);
        source.replace("EntityLiving/isBlocking()/minus", """
                    return item.d(this.activeItem) != EnumAnimation.BLOCK ? false : item.c(this.activeItem) - this.bu >= getShieldBlockingDelay(); // Paper - shieldBlockingDelay
        """);
        source.replace("head EntityLiving/j(double, double, double)/block [6/11]", "tail EntityLiving/j(double, double, double)/block [7/11]", """
                        // CraftBukkit start - Teleport event
                        // this.enderTeleportTo(this.locX, this.locY, this.locZ);
                        EntityTeleportEvent teleport = new EntityTeleportEvent(this.getBukkitEntity(), new Location(this.world.getWorld(), d3, d4, d5), new Location(this.world.getWorld(), this.locX, this.locY, this.locZ));
                        this.world.getServer().getPluginManager().callEvent(teleport);
                        if (!teleport.isCancelled()) {
                            Location to = teleport.getTo();
                            this.enderTeleportTo(to.getX(), to.getY(), to.getZ());
                            if (world.getCubes((Entity) this, this.getBoundingBox()) && !world.containsLiquid(this.getBoundingBox())) {
                                flag = true;
                            }
        """);
        source.insert("after EntityLiving/j(double, double, double)/if [4/6]", """
                        // CraftBukkit end
        """);
        source.insert("tail EntityLiving", """

            // Paper start
            public MovingObjectPosition getRayTrace(int maxDistance) {
                return getRayTrace(maxDistance, FluidCollisionOption.NEVER);
            }

            public MovingObjectPosition getRayTrace(int maxDistance, FluidCollisionOption fluidCollisionOption) {
                if (maxDistance < 1 || maxDistance > 120) {
                    throw new IllegalArgumentException("maxDistance must be between 1-120");
                }

                Vec3D start = new Vec3D(locX, locY + getHeadHeight(), locZ);
                org.bukkit.util.Vector dir = getBukkitEntity().getLocation().getDirection().multiply(maxDistance);
                Vec3D end = new Vec3D(start.x + dir.getX(), start.y + dir.getY(), start.z + dir.getZ());

                return world.rayTrace(start, end, fluidCollisionOption);
            }

            public MovingObjectPosition getTargetEntity(int maxDistance) {
                if (maxDistance < 1 || maxDistance > 120) {
                    throw new IllegalArgumentException("maxDistance must be between 1-120");
                }

                Vec3D start = getEyePosition(1.0F);
                Vec3D direction = getLookVec();
                Vec3D end = start.add(direction.x * maxDistance, direction.y * maxDistance, direction.z * maxDistance);

                List<Entity> entityList = world.getEntities(this, getBoundingBox().expand(direction.x * maxDistance, direction.y * maxDistance, direction.z * maxDistance).grow(1.0D, 1.0D, 1.0D), IEntitySelector.notSpectator().and(Entity::isInteractable));

                double distance = 0.0D;
                MovingObjectPosition rayTraceResult = null;

                for (Entity entity : entityList) {
                    AxisAlignedBB aabb = entity.getBoundingBox().grow((double) entity.getCollisionBorderSize());
                    MovingObjectPosition rayTrace = aabb.calculateIntercept(start, end);

                    if (rayTrace != null) {
                        double distanceTo = start.distanceSquared(rayTrace.pos);
                        if (distanceTo < distance || distance == 0.0D) {
                            rayTraceResult = new MovingObjectPosition(entity, rayTrace.pos);
                            distance = distanceTo;
                        }
                    }
                }

                return rayTraceResult;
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
