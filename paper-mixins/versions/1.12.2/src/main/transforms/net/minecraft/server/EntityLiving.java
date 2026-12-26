package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLiving implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access base", """
        import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;
        """);
        source.insert("after access Logger", """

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
        import org.bukkit.event.entity.EntityRegainHealthEvent;
        import org.bukkit.event.entity.EntityResurrectEvent;
        import org.bukkit.event.entity.EntityTeleportEvent;
        import org.bukkit.event.player.PlayerItemConsumeEvent;
        // CraftBukkit end

        import co.aikar.timings.MinecraftTimings; // Paper
        """);
        source.replace("after EntityLiving/killer", "after EntityLiving/aU", """
            public int lastDamageByPlayerTime; // Paper - public
            protected boolean aU; protected void setDying(boolean dying) { this.aU = dying; } protected boolean isDying() { return this.aU; } // Paper - OBFHELPER
        """);
        source.replace("after EntityLiving/ba", "after EntityLiving/bb", """
            protected int bb; protected int getKillCount() { return this.bb; } // Paper - OBFHELPER
        """);
        source.insert("after EntityLiving/bH", """
            // CraftBukkit start
            public int expToDrop;
            public int maxAirTicks = 300;
            boolean forceDrops;
            ArrayList<org.bukkit.inventory.ItemStack> drops = new ArrayList<org.bukkit.inventory.ItemStack>();
            public org.bukkit.craftbukkit.attribute.CraftAttributeMap craftAttributes;
            public boolean collides = true;
            public boolean canPickUpLoot;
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
        source.replace("EntityLiving/<init>(World)/call setHealth", """
                // CraftBukkit - setHealth(getMaxHealth()) inlined and simplified to skip the instanceof check for EntityPlayer, as getBukkitEntity() is not initialized in constructor
                this.datawatcher.set(EntityLiving.HEALTH, (float) this.getAttributeInstance(GenericAttributes.maxHealth).getValue());
        """);
        source.replace("EntityLiving/a(double, boolean, IBlockData, BlockPosition)/new_array", """
                        // CraftBukkit start - visiblity api
                        if (this instanceof EntityPlayer) {
                            ((WorldServer) this.world).sendParticles((EntityPlayer) this, EnumParticle.BLOCK_DUST, false, this.locX, this.locY, this.locZ, i, 0.0D, 0.0D, 0.0D, 0.15000000596046448D, new int[] { Block.getCombinedId(iblockdata)});
                        } else {
                            ((WorldServer) this.world).a(EnumParticle.BLOCK_DUST, this.locX, this.locY, this.locZ, i, 0.0D, 0.0D, 0.0D, 0.15000000596046448D, new int[] { Block.getCombinedId(iblockdata)});
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityLiving/bN()", """
            public boolean canBreatheUnderwater() { return this.bN(); } // Paper - OBFHELPER
        """);
        source.replace("EntityLiving/Y()/call bN", """
                        if (!this.canBreatheUnderwater() && !this.hasEffect(MobEffects.WATER_BREATHING) && !flag1) {
        """);
        source.replace("after EntityLiving/Y()/block [9/26]", "tail EntityLiving/Y()/block [14/26]", """
                        // CraftBukkit start - Only set if needed to work around a DataWatcher inefficiency
                        if (this.getAirTicks() != 300) {
                            this.setAirTicks(maxAirTicks);
                        }
                        // CraftBukkit end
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
        source.replace("before EntityLiving/bO()/equal_to", "before EntityLiving/bO()/i", """
                if (this.deathTicks >= 20 && !this.dead) { // CraftBukkit - (this.deathTicks == 20) -> (this.deathTicks >= 20 && !this.dead)
        """);
        source.replace("before EntityLiving/bO()/conditional_or", "after EntityLiving/bO()/call getExpValue", """
                    // CraftBukkit start - Update getExpReward() above if the removed if() changes!
                    i = this.expToDrop;
                    while (i > 0) {
                        int j = EntityExperienceOrb.getOrbValue(i);
        """);
        source.replace("EntityLiving/bO()/while_loop", """
                        i -= j;
                        EntityLiving attacker = killer != null ? killer : lastDamager; // Paper
                        this.world.addEntity(new EntityExperienceOrb(this.world, this.locX, this.locY, this.locZ, j, this instanceof EntityPlayer ? org.bukkit.entity.ExperienceOrb.SpawnReason.PLAYER_DEATH : org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, attacker, this)); // Paper
        """);
        source.insert("after EntityLiving/bO()/if [2/2]", """
                    this.expToDrop = 0;
                    // CraftBukkit end
        """);
        source.replace("head EntityLiving/a(NBTTagCompound)", "before EntityLiving/a(NBTTagCompound)/conditional_and", """
                // Paper start - jvm keeps optimizing the setter
                float absorptionAmount = nbttagcompound.getFloat("AbsorptionAmount");
                if (Float.isNaN(absorptionAmount)) {
                    absorptionAmount = 0;
                }
                this.setAbsorptionHearts(absorptionAmount);
                // Paper end
        """);
        source.insert("after EntityLiving/a(NBTTagCompound)/if [2/7]", """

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
        source.insert("before EntityLiving/tickPotionEffects()", """
            // CraftBukkit start
            private boolean isTickingEffects = false;
            private List<Object> effectsToProcess = Lists.newArrayList();
            // CraftBukkit end

        """);
        source.insert("before EntityLiving/tickPotionEffects()/try", """
                isTickingEffects = true; // CraftBukkit
        """);
        source.insert("after EntityLiving/tickPotionEffects()/try", """
                // CraftBukkit start
                isTickingEffects = false;
                for (Object e : effectsToProcess) {
                    if (e instanceof MobEffect) {
                        addEffect((MobEffect) e);
                    } else {
                        removeEffect((MobEffectList) e);
                    }
                }
                effectsToProcess.clear();
                // CraftBukkit end
        """);
        source.insert("head EntityLiving/addEffect(MobEffect)", """
                org.spigotmc.AsyncCatcher.catchOp( "effect add"); // Spigot
                // CraftBukkit start
                if (isTickingEffects) {
                    effectsToProcess.add(mobeffect);
                    return;
                }
                // CraftBukkit end
        """);
        source.insert("head EntityLiving/c(MobEffectList)/block", """
                // CraftBukkit start
                if (isTickingEffects) {
                    effectsToProcess.add(mobeffectlist);
                    return null;
                }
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

                    player.updateScaledHealth();
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("EntityLiving/damageEntity(DamageSource, float)/call isEmpty", """
                        // CraftBukkit - Moved into damageEntity0(DamageSource, float)
                        if (false && (damagesource == DamageSource.ANVIL || damagesource == DamageSource.FALLING_BLOCK) && !this.getEquipment(EnumItemSlot.HEAD).isEmpty()) {
        """);
        source.replace("EntityLiving/damageEntity(DamageSource, float)/flag", """
                        boolean flag = f > 0.0F && this.applyBlockingModifier(damagesource); // Copied from below
        """);
        source.replace("before EntityLiving/damageEntity(DamageSource, float)/call applyBlockingModifier", "before EntityLiving/damageEntity(DamageSource, float)/call damageShield", """
                        // CraftBukkit - Moved into damageEntity0(DamageSource, float)
                        if (false && f > 0.0F && this.applyBlockingModifier(damagesource)) {
        """);
        source.insert("head EntityLiving/damageEntity(DamageSource, float)/block [13/37]", """
                                this.forceExplosionKnockback = true; // CraftBukkit - SPIGOT-949 - for vanilla consistency, cooldown does not prevent explosion knockback
        """);
        source.replace("EntityLiving/damageEntity(DamageSource, float)/minus [1/5]", """
                            // CraftBukkit start
                            if (!this.damageEntity0(damagesource, f - this.lastDamage)) {
                                return false;
                            }
                            // CraftBukkit end
        """);
        source.insert("head EntityLiving/damageEntity(DamageSource, float)/block [14/37]", """
                            // CraftBukkit start
                            if (!this.damageEntity0(damagesource, f)) {
                                return false;
                            }
        """);
        source.replace("after EntityLiving/damageEntity(DamageSource, float)/assignment [8/24]", "before EntityLiving/damageEntity(DamageSource, float)/assignment [9/24]", """
                            // this.damageEntity0(damagesource, f);
                            // CraftBukkit end
        """);
        source.insert("after EntityLiving/damageEntity(DamageSource, float)/if [7/24]", """

                        // CraftBukkit start
                        if (this instanceof EntityAnimal) {
                            ((EntityAnimal) this).resetLove();
                            if (this instanceof EntityTameableAnimal) {
                                ((EntityTameableAnimal) this).getGoalSit().setSitting(false);
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityLiving/damageEntity(DamageSource, float)/if [16/29]", """
                        boolean knockbackCancelled = world.paperConfig.disableExplosionKnockback && damagesource.isExplosion() && this instanceof EntityHuman; // Paper - Disable explosion knockback
        """);
        source.insert("before EntityLiving/damageEntity(DamageSource, float)/expression_statement [28/41]", """
                                if (!knockbackCancelled) // Paper - Disable explosion knockback
        """);
        source.insert("before EntityLiving/damageEntity(DamageSource, float)/if [23/29]", """
                        if (knockbackCancelled) this.world.broadcastEntityEffect(this, (byte) 2); // Paper - Disable explosion knockback

        """);
        source.replace("after EntityLiving/damageEntity(DamageSource, float)/call e", "after EntityLiving/damageEntity(DamageSource, float)/call cf", """
                                // Paper start - moved into CraftEventFactory event caller for cancellable death event
                                //SoundEffect soundeffect = this.cf();
        """);
        source.replace("before EntityLiving/damageEntity(DamageSource, float)/if [25/29]", "after EntityLiving/damageEntity(DamageSource, float)/if [20/24]", """
                                //if (flag1 && soundeffect != null) {
                                //    this.a(soundeffect, this.cq(), this.cr());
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
        source.replace("before EntityLiving/e(DamageSource)/return [2/2]", "tail EntityLiving/e(DamageSource)/block [3/7]", """
                    return !event.isCancelled();
        """);
        source.replace("before EntityLiving/die(DamageSource)/greater_than_equal", "after EntityLiving/die(DamageSource)/if [2/6]", """
                    // Paper start - move down to make death event cancellable
                    //if (this.bb >= 0 && entityliving != null) {
                    //    entityliving.a(this, this.bb, damagesource);
                    //}
        """);
        source.replace("EntityLiving/die(DamageSource)/if [3/6]", """
                    //if (entity != null) {
                    //    entity.b(this);
                    //}
        """);
        source.replace("before EntityLiving/die(DamageSource)/boolean_literal", "after EntityLiving/die(DamageSource)/call getCombatTracker", """
                    this.aU = true; // Paper - Always set at start, unset later if cancelled - GH-1432
                    //this.getCombatTracker().g();

                    org.bukkit.event.entity.EntityDeathEvent deathEvent = null;
                    //Paper end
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
        source.insert("before EntityLiving/cf()", """
            @Nullable public SoundEffect getDeathSoundEffect() { return cf();} // Paper - OBFHELPER
        """);
        source.insert("after EntityLiving/e(float, float)/greater_than", """
                    // CraftBukkit start
                    if (!this.damageEntity(DamageSource.FALL, (float) i)) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("before EntityLiving/e(float, float)/call damageEntity", "before EntityLiving/e(float, float)/j", """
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
        source.replace("before EntityLiving/damageEntity0(DamageSource, float)/call max", "before EntityLiving/damageEntity0(DamageSource, float)/f2", """
                            }
                            return -0.0;
                        }
                    };
                    float hardHatModifier = hardHat.apply((double) f).floatValue();
                    f += hardHatModifier;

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
                        this.damageShield((float) -event.getDamage(DamageModifier.BLOCKING));
                        Entity entity = damagesource.i();

                        if (entity instanceof EntityLiving) {
                            this.c((EntityLiving) entity);
                        }
                    }

                    absorptionModifier = (float) -event.getDamage(DamageModifier.ABSORPTION);
                    this.setAbsorptionHearts(Math.max(this.getAbsorptionHearts() - absorptionModifier, 0.0F));
                    if (f > 0 || !human) {
                        if (human) {
                            // PAIL: Be sure to drag all this code from the EntityHuman subclass each update.
                            ((EntityHuman) this).applyExhaustion(damagesource.getExhaustionCost());
                            if (f < 3.4028235E37F) {
                                ((EntityHuman) this).a(StatisticList.z, Math.round(f * 10.0F));
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("after EntityLiving/damageEntity0(DamageSource, float)/call trackDamage", "tail EntityLiving/damageEntity0(DamageSource, float)/block [3/3]", """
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
        source.insert("before EntityLiving/cq()", """
            public float getDeathSoundVolume() { return cq();} // Paper - OBFHELPER
        """);
        source.insert("before EntityLiving/cr()", """
            public float getDeathSoundPitch() { return cr();} // Paper - OBFHELPER
        """);
        source.insert("after EntityLiving/a(float, float, float)/call cP", """
                        if (world.paperConfig.elytraHitWallDamage) { // Paper start - Toggleable Elytra Wall Damage
        """);
        source.insert("after EntityLiving/a(float, float, float)/if [16/30]", """
                        } // Paper end - Elyta Wall Damage if statement
        """);
        source.insert("before EntityLiving/a(float, float, float)/call setFlag", """
                            if (getFlag(7) && !CraftEventFactory.callToggleGlideEvent(this, false).isCancelled()) // CraftBukkit
        """);
        source.insert("before EntityLiving/B_()/call getId", """
                            // Paper start - PlayerArmorChangeEvent
                            if (this instanceof EntityPlayer && enumitemslot.getType() == EnumItemSlot.Function.ARMOR) {
                                final org.bukkit.inventory.ItemStack oldItem = CraftItemStack.asBukkitCopy(itemstack);
                                final org.bukkit.inventory.ItemStack newItem = CraftItemStack.asBukkitCopy(itemstack1);
                                new PlayerArmorChangeEvent((Player) this.getBukkitEntity(), PlayerArmorChangeEvent.SlotType.valueOf(enumitemslot.name()), oldItem, newItem).callEvent();
                            }
                            // Paper end
        """);
        source.replace("after EntityLiving/B_()/if [15/15]", "tail EntityLiving/B_()", "");
        source.insert("before EntityLiving/r()/call setFlag", """
                    if (flag != this.getFlag(7) && !CraftEventFactory.callToggleGlideEvent(this, flag).isCancelled()) // CraftBukkit
        """);
        source.replace("before EntityLiving/cB()/block [7/7]", "before EntityLiving/cB()/entity", """
                    numCollisions = Math.max(0, numCollisions - world.paperConfig.maxCollisionsPerEntity); // Paper
                    for (j = 0; j < list.size() && numCollisions < world.paperConfig.maxCollisionsPerEntity; ++j) { // Paper
        """);
        source.insert("after EntityLiving/cB()/entity", """
                        entity.numCollisions++; // Paper
                        numCollisions++; // Paper
        """);
        source.replace("head EntityLiving/isInteractable()", "tail EntityLiving/isInteractable()", """
                return !this.dead && this.collides; // CraftBukkit
        """);
        source.replace("head EntityLiving/isCollidable()", "tail EntityLiving/isCollidable()", """
                return this.isAlive() && !this.m_() && this.collides; // CraftBukkit
        """);
        source.replace("head EntityLiving/setAbsorptionHearts(float)", "after EntityLiving/setAbsorptionHearts(float)/less_than", """
                if (f < 0.0F || Float.isNaN(f)) { // Paper
        """);
        source.insert("before EntityLiving/v()/call b", """
                    PlayerItemConsumeEvent event = null; // Paper
        """);
        source.replace("after EntityLiving/v()/call b", "after EntityLiving/v()/call a", """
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

                    this.a(this.cH(), itemstack);
                    // CraftBukkit end
        """);
        source.insert("after EntityLiving/v()/call cN", """

                    // Paper start - if the replacement is anything but the default, update the client inventory
                    if (this instanceof EntityPlayer && !com.google.common.base.Objects.equal(defaultReplacement, itemstack)) {
                        ((EntityPlayer) this).getBukkitEntity().updateInventory();
                    }
        """);
        source.insert("before EntityLiving/cJ()", """
            public ItemStack getActiveItem() { return cJ(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityLiving/cK()", """
            public int getItemUseRemainingTime() { return cK(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityLiving/cL()", """
            public int getHandRaisedTime() { return cL(); } // Paper - OBFHELPER
        """);
        source.replace("EntityLiving/isBlocking()/minus", """
                    return item.f(this.activeItem) != EnumAnimation.BLOCK ? false : item.e(this.activeItem) - this.bp >= getShieldBlockingDelay(); // Paper - shieldBlockingDelay
        """);
        source.replace("head EntityLiving/j(double, double, double)/block [6/11]", "tail EntityLiving/j(double, double, double)/block [7/11]", """
                        // CraftBukkit start - Teleport event
                        // this.enderTeleportTo(this.locX, this.locY, this.locZ);
                        EntityTeleportEvent teleport = new EntityTeleportEvent(this.getBukkitEntity(), new Location(this.world.getWorld(), d3, d4, d5), new Location(this.world.getWorld(), this.locX, this.locY, this.locZ));
                        this.world.getServer().getPluginManager().callEvent(teleport);
                        if (!teleport.isCancelled()) {
                            Location to = teleport.getTo();
                            this.enderTeleportTo(to.getX(), to.getY(), to.getZ());
                            if (world.getCubes(this, this.getBoundingBox()).isEmpty() && !world.containsLiquid(this.getBoundingBox())) {
                                flag = true;
                            }
        """);
        source.insert("after EntityLiving/j(double, double, double)/if [4/6]", """
                        // CraftBukkit end
        """);
        source.insert("tail EntityLiving", """

            // Paper start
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
